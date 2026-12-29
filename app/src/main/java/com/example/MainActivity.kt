package com.example

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.preferences.UserSettings
import com.example.di.AppContainer
import com.example.domain.model.AppThemeMode
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AppLockGateScreen
import com.example.ui.screens.CameraAndEdgeScreen
import com.example.ui.screens.DirectPdfEditorScreen
import com.example.ui.screens.DocumentDetailScreen
import com.example.ui.screens.EnhanceAndOcrScreen
import com.example.ui.screens.GeminiAiStudioScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PdfToolsAndConvertScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DocuScanTheme
import com.example.ui.theme.FrostedGlassCard
import com.example.ui.theme.GlassScreenBackground
import com.example.ui.theme.LiquidGlassBottomBar
import com.example.ui.theme.LiquidGlassNavTab
import com.example.ui.theme.LocalIsDarkGlass
import com.example.ui.theme.StartupMotionGraphicOverlay
import com.example.ui.viewmodel.DocuScanViewModel
import com.example.ui.viewmodel.ScannerCaptureMode
import com.example.utils.LocalHaptics
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import android.content.Intent
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object LibraryRoute

@Serializable
object CameraScanRoute

@Serializable
object EnhanceOcrRoute

@Serializable
object PdfToolsRoute

@Serializable
object SettingsRoute

@Serializable
data class DocumentDetailRoute(val documentId: String)

@Serializable
data class DirectPdfEditorRoute(val documentId: String, val initialPageIndex: Int = 0)

@Serializable
data class AiStudioRoute(val documentId: String? = null)

class MainActivity : FragmentActivity() {

    private lateinit var appContainer: AppContainer
    private val pendingIncomingIntent = MutableStateFlow<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (e: Throwable) {
            android.util.Log.w("MainActivity", "FirebaseApp init fallback: ${e.message}")
        }

        appContainer = AppContainer(applicationContext)

        if (savedInstanceState == null && intent != null) {
            try {
                val act = intent.action
                if (act == Intent.ACTION_SEND ||
                    act == Intent.ACTION_SEND_MULTIPLE ||
                    act == Intent.ACTION_VIEW ||
                    act == "com.example.ACTION_QUICK_SCAN" ||
                    act == "com.example.ACTION_QUICK_QR" ||
                    act == "com.example.ACTION_QUICK_TOOLS"
                ) {
                    pendingIncomingIntent.value = intent
                }
            } catch (e: Throwable) {
                android.util.Log.w("MainActivity", "Error parsing initial intent: ${e.message}")
            }
        }

        setContent {
            val scope = rememberCoroutineScope()
            val authInstance = remember {
                try {
                    FirebaseAuth.getInstance()
                } catch (e: Throwable) {
                    android.util.Log.w("MainActivity", "FirebaseAuth not available: ${e.message}")
                    null
                }
            }
            val currentUser by remember(authInstance) {
                authInstance?.authStateFlow() ?: flowOf(null)
            }.collectAsStateWithLifecycle(initialValue = authInstance?.currentUser)
            val rootSettings by appContainer.settingsRepository.settingsFlow
                .collectAsStateWithLifecycle(initialValue = UserSettings())
            val incomingIntent by pendingIncomingIntent.collectAsStateWithLifecycle()

            // If user shares an image or PDF from another app while in unauthenticated state, automatically enable Guest Mode so it opens immediately
            LaunchedEffect(incomingIntent) {
                if (incomingIntent != null && currentUser == null && !rootSettings.isGuestMode) {
                    appContainer.settingsRepository.setGuestMode(true)
                }
            }

            DocuScanTheme(
                themeMode = rootSettings.themeMode,
                smoothPerformanceMode = rootSettings.smoothPerformanceMode
            ) {
                val isDark = LocalIsDarkGlass.current
                var showStartupMotion by rememberSaveable { mutableStateOf(true) }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (currentUser == null && !rootSettings.isGuestMode) {
                        AuthScreen(
                            onContinueAsGuest = {
                                scope.launch {
                                    appContainer.settingsRepository.setGuestMode(true)
                                }
                            },
                            onAuthSuccess = {
                                scope.launch {
                                    appContainer.settingsRepository.setGuestMode(false)
                                }
                            },
                            onToggleTheme = {
                                scope.launch {
                                    appContainer.settingsRepository.setThemeMode(
                                        if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK
                                    )
                                }
                            },
                            onReplayStartupMotion = { showStartupMotion = true }
                        )
                    } else {
                        val activeUserId = currentUser?.uid ?: "guest"
                        val viewModel: DocuScanViewModel = viewModel(
                            key = "docuscan_vm_$activeUserId",
                            factory = DocuScanViewModel.provideFactory(
                                appContainer = appContainer,
                                appContext = applicationContext,
                                currentUserId = activeUserId
                            )
                        )
                        val settings by viewModel.settings.collectAsStateWithLifecycle()
                        val isAppUnlocked by viewModel.isAppUnlocked.collectAsStateWithLifecycle()

                        if (settings.biometricLockEnabled && !isAppUnlocked) {
                            AppLockGateScreen(
                                expectedPin = settings.appLockPin,
                                onUnlocked = { viewModel.markAppUnlocked() }
                            )
                        } else {
                            DocuScanMainShell(
                                viewModel = viewModel,
                                incomingShareIntent = incomingIntent,
                                onConsumeIncomingIntent = { pendingIncomingIntent.value = null },
                                onReplayStartupMotion = { showStartupMotion = true }
                            )
                        }
                    }

                    // Startup Motion Graphic Overlay featuring "Developed by Ashir ❤️"
                    StartupMotionGraphicOverlay(
                        visible = showStartupMotion,
                        onFinished = { showStartupMotion = false }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val act = intent.action
        if (act == Intent.ACTION_SEND ||
            act == Intent.ACTION_SEND_MULTIPLE ||
            act == Intent.ACTION_VIEW ||
            act == "com.example.ACTION_QUICK_SCAN" ||
            act == "com.example.ACTION_QUICK_QR" ||
            act == "com.example.ACTION_QUICK_TOOLS"
        ) {
            pendingIncomingIntent.value = intent
        }
    }
}

@Suppress("DEPRECATION")
private fun extractSingleUriFromIntent(intent: Intent): Uri? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java) ?: intent.data
    } else {
        (intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri) ?: intent.data
    }
}

@Suppress("DEPRECATION")
private fun extractMultipleUrisFromIntent(intent: Intent): List<Uri> {
    val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
    } else {
        intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
    }
    return list?.filterNotNull() ?: emptyList()
}

@Composable
fun DocuScanMainShell(
    viewModel: DocuScanViewModel,
    incomingShareIntent: Intent? = null,
    onConsumeIncomingIntent: () -> Unit = {},
    onReplayStartupMotion: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHaptics.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val scanSession by viewModel.scanSession.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    // 4-Tab HorizontalPager state: 0 = Library, 1 = Scan, 2 = Tools, 3 = Settings
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    var lastHapticPage by rememberSaveable { mutableIntStateOf(0) }

    // Handle incoming shared Picture(s), PDF, or Launcher Shortcuts
    LaunchedEffect(incomingShareIntent) {
        val intent = incomingShareIntent ?: return@LaunchedEffect
        val action = intent.action
        val mime = intent.type ?: ""
        onConsumeIncomingIntent()

        try {
            when (action) {
                "com.example.ACTION_QUICK_SCAN" -> {
                    viewModel.startNewScanSession(ScannerCaptureMode.STANDARD_BATCH)
                    navController.popBackStack(LibraryRoute, inclusive = false)
                    pagerState.animateScrollToPage(1)
                }

                "com.example.ACTION_QUICK_QR" -> {
                    viewModel.startNewScanSession(ScannerCaptureMode.QR_BARCODE)
                    navController.popBackStack(LibraryRoute, inclusive = false)
                    pagerState.animateScrollToPage(1)
                }

                "com.example.ACTION_QUICK_TOOLS" -> {
                    navController.popBackStack(LibraryRoute, inclusive = false)
                    pagerState.animateScrollToPage(2)
                }

                Intent.ACTION_SEND -> {
                    val uri = extractSingleUriFromIntent(intent) ?: return@LaunchedEffect
                    if (mime.contains("pdf", ignoreCase = true) || uri.toString().endsWith(".pdf", ignoreCase = true)) {
                        viewModel.importExternalPdf(
                            uri = uri,
                            title = "Shared_PDF_${System.currentTimeMillis() / 1000}",
                            onImported = { docId ->
                                navController.navigate(DirectPdfEditorRoute(docId, 0))
                            }
                        )
                    } else {
                        viewModel.importImagesForDirectPdfEditor(
                            uris = listOf(uri),
                            defaultTitle = "Shared_Doc_${System.currentTimeMillis() / 1000}",
                            onCreated = { docId ->
                                navController.navigate(DirectPdfEditorRoute(docId, 0))
                            }
                        )
                    }
                }

                Intent.ACTION_SEND_MULTIPLE -> {
                    val uris = extractMultipleUrisFromIntent(intent)
                    if (uris.isNotEmpty()) {
                        viewModel.importImagesForDirectPdfEditor(
                            uris = uris,
                            defaultTitle = "Shared_Pages_${System.currentTimeMillis() / 1000}",
                            onCreated = { docId ->
                                navController.navigate(DirectPdfEditorRoute(docId, 0))
                            }
                        )
                    }
                }

                Intent.ACTION_VIEW -> {
                    val uri = intent.data ?: extractSingleUriFromIntent(intent) ?: return@LaunchedEffect
                    if (mime.contains("pdf", ignoreCase = true) || uri.toString().endsWith(".pdf", ignoreCase = true)) {
                        viewModel.importExternalPdf(
                            uri = uri,
                            title = "Opened_PDF_${System.currentTimeMillis() / 1000}",
                            onImported = { docId ->
                                navController.navigate(DirectPdfEditorRoute(docId, 0))
                            }
                        )
                    } else {
                        viewModel.importImagesForDirectPdfEditor(
                            uris = listOf(uri),
                            defaultTitle = "Opened_Image_${System.currentTimeMillis() / 1000}",
                            onCreated = { docId ->
                                navController.navigate(DirectPdfEditorRoute(docId, 0))
                            }
                        )
                    }
                }
            }
        } catch (e: Throwable) {
            android.util.Log.e("MainActivity", "Failed to process shared document", e)
            viewModel.showStatus("Unable to open shared file.")
        }
    }

    // Trigger subtle tactile vibration haptic when swiping left/right settles on a new tab
    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != lastHapticPage) {
            lastHapticPage = pagerState.settledPage
            haptics.tick()
        }
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(3500L)
            viewModel.clearStatus()
        }
    }

    fun switchToPagerTab(targetPage: Int) {
        scope.launch {
            if (currentDestination?.hasRoute<LibraryRoute>() != true) {
                navController.popBackStack(LibraryRoute, inclusive = false)
            }
            pagerState.animateScrollToPage(
                page = targetPage,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val multiGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 25)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.startNewScanSession(ScannerCaptureMode.STANDARD_BATCH)
            viewModel.onMultipleGalleryUrisSelected(
                uris = uris,
                onReadyForCrop = {
                    switchToPagerTab(1)
                },
                onReadyForEnhance = {
                    navController.navigate(EnhanceOcrRoute)
                }
            )
        }
    }

    val isOnMainPager = currentDestination?.let { dest ->
        dest.hasRoute<LibraryRoute>() ||
            dest.hasRoute<CameraScanRoute>() ||
            dest.hasRoute<PdfToolsRoute>() ||
            dest.hasRoute<SettingsRoute>()
    } ?: true

    val showBottomBar = isOnMainPager &&
        !(pagerState.currentPage == 1 && scanSession.isCroppingStage)

    val isLibraryDestination = currentDestination?.hasRoute<LibraryRoute>() == true
    val activeTabIndex = when {
        currentDestination?.hasRoute<CameraScanRoute>() == true -> 1
        currentDestination?.hasRoute<PdfToolsRoute>() == true -> 2
        currentDestination?.hasRoute<SettingsRoute>() == true -> 3
        else -> pagerState.currentPage
    }

    // Root full-bleed GlassScreenBackground so content and floating glass nav bar blend 100% seamlessly
    GlassScreenBackground(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedScreen = maxWidth >= 840.dp
            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpandedScreen && showBottomBar) {
                    FrostedGlassCard(
                        cornerRadius = 0.dp,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(88.dp)
                    ) {
                        NavigationRail(
                            containerColor = Color.Transparent,
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(vertical = 12.dp)
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            val railItems = listOf(
                                Triple("Library", Icons.Outlined.Folder to Icons.Filled.Folder, 0),
                                Triple("Scan", Icons.Outlined.DocumentScanner to Icons.Filled.DocumentScanner, 1),
                                Triple("Tools", Icons.Outlined.Build to Icons.Filled.Build, 2),
                                Triple("Settings", Icons.Outlined.Settings to Icons.Filled.Settings, 3)
                            )
                            railItems.forEach { (label, icons, tabIdx) ->
                                val selected = activeTabIndex == tabIdx
                                val tag = when (tabIdx) {
                                    0 -> "nav_tab_library"
                                    1 -> "nav_tab_scan"
                                    2 -> "nav_tab_pdf_tools"
                                    else -> "nav_tab_settings"
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (tabIdx == 1 && activeTabIndex != 1) {
                                            viewModel.startNewScanSession(ScannerCaptureMode.STANDARD_BATCH)
                                        }
                                        switchToPagerTab(tabIdx)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.second else icons.first,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            softWrap = false,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tag)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                navController = navController,
                startDestination = LibraryRoute,
                enterTransition = {
                    fadeIn(animationSpec = tween(220)) +
                        slideInHorizontally(animationSpec = tween(260)) { it / 10 }
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(180)) +
                        slideOutHorizontally(animationSpec = tween(220)) { -it / 16 }
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(200)) +
                        slideInHorizontally(animationSpec = tween(240)) { -it / 14 }
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(180)) +
                        slideOutHorizontally(animationSpec = tween(220)) { it / 10 }
                },
                modifier = Modifier.fillMaxSize()
            ) {
                composable<LibraryRoute> {
                    // Back handler when on Scan, Tools, or Settings tab returns smoothly to Library tab
                    BackHandler(enabled = pagerState.currentPage != 0 && !scanSession.isCroppingStage) {
                        haptics.tick()
                        switchToPagerTab(0)
                    }

                    HorizontalPager(
                        state = pagerState,
                        // Disable horizontal page swipe while dragging 4-corner perspective crop handles
                        userScrollEnabled = !(pagerState.currentPage == 1 && scanSession.isCroppingStage),
                        beyondViewportPageCount = 0,
                        key = { it },
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        when (page) {
                            0 -> LibraryScreen(
                                viewModel = viewModel,
                                onLaunchScanner = { mode ->
                                    viewModel.startNewScanSession(mode)
                                    switchToPagerTab(1)
                                },
                                onPickGalleryImages = {
                                    multiGalleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onOpenDocument = { docId ->
                                    navController.navigate(DocumentDetailRoute(docId))
                                },
                                onOpenDirectPdfEditor = { docId, pageIdx ->
                                    navController.navigate(DirectPdfEditorRoute(docId, pageIdx))
                                }
                            )

                            1 -> CameraAndEdgeScreen(
                                viewModel = viewModel,
                                isActiveTab = pagerState.settledPage == 1,
                                showBottomNavClearance = !scanSession.isCroppingStage,
                                onBack = {
                                    switchToPagerTab(0)
                                },
                                onProceedToEnhance = {
                                    navController.navigate(EnhanceOcrRoute)
                                }
                            )

                            2 -> PdfToolsAndConvertScreen(
                                viewModel = viewModel,
                                onOpenDocument = { docId ->
                                    navController.navigate(DocumentDetailRoute(docId))
                                },
                                onOpenDirectPdfEditor = { docId, pageIdx ->
                                    navController.navigate(DirectPdfEditorRoute(docId, pageIdx))
                                },
                                onStartSpecializedScan = { mode ->
                                    viewModel.startNewScanSession(mode)
                                    switchToPagerTab(1)
                                },
                                onNavigateToCrop = {
                                    switchToPagerTab(1)
                                },
                                onNavigateToEnhance = {
                                    navController.navigate(EnhanceOcrRoute)
                                },
                                onOpenAiStudio = {
                                    navController.navigate(AiStudioRoute(null))
                                }
                            )

                            3 -> SettingsScreen(
                                viewModel = viewModel,
                                onSignOut = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        onSignOutComplete = {
                                            viewModel.setGuestMode(false)
                                        },
                                        scope = scope
                                    )
                                },
                                onSwitchToWelcomeScreen = {
                                    viewModel.setGuestMode(false)
                                },
                                onReplayStartupMotion = onReplayStartupMotion
                            )
                        }
                    }
                }

                composable<CameraScanRoute> {
                    CameraAndEdgeScreen(
                        viewModel = viewModel,
                        isActiveTab = true,
                        showBottomNavClearance = !scanSession.isCroppingStage,
                        onBack = { navController.popBackStack() },
                        onProceedToEnhance = {
                            navController.navigate(EnhanceOcrRoute)
                        }
                    )
                }

                composable<EnhanceOcrRoute> {
                    EnhanceAndOcrScreen(
                        viewModel = viewModel,
                        onAddMorePages = {
                            navController.popBackStack()
                            switchToPagerTab(1)
                        },
                        onSavedDocument = { savedDocId ->
                            navController.navigate(DocumentDetailRoute(savedDocId)) {
                                popUpTo(LibraryRoute) { inclusive = false }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<PdfToolsRoute> {
                    PdfToolsAndConvertScreen(
                        viewModel = viewModel,
                        onOpenDocument = { docId ->
                            navController.navigate(DocumentDetailRoute(docId))
                        },
                        onOpenDirectPdfEditor = { docId, pageIdx ->
                            navController.navigate(DirectPdfEditorRoute(docId, pageIdx))
                        },
                        onStartSpecializedScan = { mode ->
                            viewModel.startNewScanSession(mode)
                            switchToPagerTab(1)
                        },
                        onNavigateToCrop = {
                            switchToPagerTab(1)
                        },
                        onNavigateToEnhance = {
                            navController.navigate(EnhanceOcrRoute)
                        },
                        onOpenAiStudio = {
                            navController.navigate(AiStudioRoute(null))
                        }
                    )
                }

                composable<SettingsRoute> {
                    SettingsScreen(
                        viewModel = viewModel,
                        onSignOut = {
                            signOutUser(
                                credentialManager = credentialManager,
                                onSignOutComplete = {
                                    viewModel.setGuestMode(false)
                                },
                                scope = scope
                            )
                        },
                        onSwitchToWelcomeScreen = {
                            viewModel.setGuestMode(false)
                        },
                        onReplayStartupMotion = onReplayStartupMotion
                    )
                }

                composable<DocumentDetailRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<DocumentDetailRoute>()
                    DocumentDetailScreen(
                        documentId = route.documentId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenDirectPdfEditor = { pageIdx ->
                            navController.navigate(DirectPdfEditorRoute(route.documentId, pageIdx))
                        },
                        onOpenAiStudio = {
                            navController.navigate(AiStudioRoute(route.documentId))
                        }
                    )
                }

                composable<DirectPdfEditorRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<DirectPdfEditorRoute>()
                    DirectPdfEditorScreen(
                        documentId = route.documentId,
                        initialPageIndex = route.initialPageIndex,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onSwitchDocument = { newDocId ->
                            navController.navigate(DirectPdfEditorRoute(newDocId, 0)) {
                                popUpTo<DirectPdfEditorRoute> { inclusive = true }
                            }
                        }
                    )
                }

                composable<AiStudioRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<AiStudioRoute>()
                    GeminiAiStudioScreen(
                        viewModel = viewModel,
                        initialDocumentId = route.documentId,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // Floating Glass Status Pill positioned cleanly above the Liquid Glass Bottom Bar
            androidx.compose.animation.AnimatedVisibility(
                visible = statusBanner != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = if (showBottomBar) 84.dp else 14.dp
                    )
            ) {
                FrostedGlassCard(
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusBanner ?: "",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                haptics.click()
                                viewModel.clearStatus()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

                    // Seamless Floating Liquid Glass Navigation Bar (phone / compact screens only)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showBottomBar && !isExpandedScreen,
                        enter = fadeIn() + slideInVertically { it },
                        exit = fadeOut() + slideOutVertically { it },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        LiquidGlassBottomBar(
                            selectedProgressProvider = {
                                if (isLibraryDestination) {
                                    (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 3f)
                                } else {
                                    activeTabIndex.toFloat()
                                }
                            },
                            tabs = listOf(
                                LiquidGlassNavTab(
                                    label = "Library",
                                    icon = Icons.Outlined.Folder,
                                    selectedIcon = Icons.Filled.Folder,
                                    selected = activeTabIndex == 0,
                                    testTag = "nav_tab_library",
                                    onClick = { switchToPagerTab(0) }
                                ),
                                LiquidGlassNavTab(
                                    label = "Scan",
                                    icon = Icons.Outlined.DocumentScanner,
                                    selectedIcon = Icons.Filled.DocumentScanner,
                                    selected = activeTabIndex == 1,
                                    testTag = "nav_tab_scan",
                                    onClick = {
                                        if (activeTabIndex != 1) {
                                            viewModel.startNewScanSession(ScannerCaptureMode.STANDARD_BATCH)
                                        }
                                        switchToPagerTab(1)
                                    }
                                ),
                                LiquidGlassNavTab(
                                    label = "Tools",
                                    icon = Icons.Outlined.Build,
                                    selectedIcon = Icons.Filled.Build,
                                    selected = activeTabIndex == 2,
                                    testTag = "nav_tab_pdf_tools",
                                    onClick = { switchToPagerTab(2) }
                                ),
                                LiquidGlassNavTab(
                                    label = "Settings",
                                    icon = Icons.Outlined.Settings,
                                    selectedIcon = Icons.Filled.Settings,
                                    selected = activeTabIndex == 3,
                                    testTag = "nav_tab_settings",
                                    onClick = { switchToPagerTab(3) }
                                )
                            )
                        )
                    }
                }
            }
        }
    }
}
