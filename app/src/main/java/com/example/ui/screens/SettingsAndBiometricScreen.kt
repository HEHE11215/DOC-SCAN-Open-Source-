package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import kotlinx.coroutines.launch
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.AppThemeMode
import com.example.domain.model.OcrScript
import com.example.domain.model.PdfPageSize
import com.example.domain.model.PdfQuality
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.launchSignInWithGoogleSheet
import com.example.ui.theme.AshirCreditsBadge
import com.example.ui.theme.AshirCreditsDialog
import com.example.ui.theme.FrostedGlassCard
import com.example.ui.theme.GlassActionButton
import com.example.ui.theme.GlassScreenBackground
import com.example.ui.theme.GlassSlideToConfirm
import com.example.ui.theme.GlassThemeTogglePill
import com.example.ui.theme.LocalIsDarkGlass
import com.example.ui.theme.ShadcnBrandLogo
import com.example.ui.theme.liquidGlassFilterChipBorder
import com.example.ui.theme.liquidGlassFilterChipColors
import com.example.ui.viewmodel.DocuScanViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: DocuScanViewModel,
    onSignOut: () -> Unit,
    onSwitchToWelcomeScreen: () -> Unit = {},
    onReplayStartupMotion: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = LocalIsDarkGlass.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val authInstance = remember {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Throwable) {
            null
        }
    }
    val currentUser by remember(authInstance) {
        authInstance?.authStateFlow() ?: kotlinx.coroutines.flow.flowOf(null)
    }.collectAsStateWithLifecycle(initialValue = authInstance?.currentUser)
    var showPinDialog by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var storageStats by remember { mutableStateOf(com.example.utils.StorageUsageStats()) }
    var isCleaningCache by remember { mutableStateOf(false) }

    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            viewModel.exportLibraryBackup(uri)
        }
    }
    val restoreZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.restoreLibraryBackup(uri) {
                scope.launch {
                    storageStats = com.example.utils.SmartDocumentHelper.computeStorageStats(context)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        storageStats = com.example.utils.SmartDocumentHelper.computeStorageStats(context)
    }

    GlassScreenBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter)
            ) {
                // Clean iOS Glass Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShadcnBrandLogo(size = 28.dp)
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    GlassThemeTogglePill(
                        isDark = isDark,
                        onToggle = {
                            viewModel.setThemeMode(
                                if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK
                            )
                        }
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 2-Mode Glass Theme Card (Light Mode vs Dark Mode)
                    SettingsCard(
                        title = "Glass Theme",
                        icon = Icons.Default.Palette
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassActionButton(
                                text = "Light Glass",
                                icon = Icons.Default.LightMode,
                                isPrimary = !isDark,
                                onClick = { viewModel.setThemeMode(AppThemeMode.LIGHT) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_chip_light")
                            )
                            GlassActionButton(
                                text = "Dark Glass",
                                icon = Icons.Default.DarkMode,
                                isPrimary = isDark,
                                onClick = { viewModel.setThemeMode(AppThemeMode.DARK) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_chip_dark")
                            )
                        }
                    }

                    // Account & Guest Mode Card
                    SettingsCard(
                        title = if (currentUser != null) "Google Account" else "Guest Mode",
                        icon = if (currentUser != null) Icons.Default.CloudSync else Icons.Default.PersonOutline
                    ) {
                        if (currentUser != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Cloud Backup",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = currentUser?.email ?: currentUser?.displayName ?: "Signed In",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = settings.autoCloudSync,
                                    onCheckedChange = { viewModel.setAutoCloudSync(it) },
                                    modifier = Modifier.testTag("settings_cloud_sync_switch")
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GlassActionButton(
                                    text = "Sync",
                                    icon = Icons.Default.CloudSync,
                                    isPrimary = true,
                                    onClick = { viewModel.syncLibraryWithCloud() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_sync_now_button")
                                )
                                GlassActionButton(
                                    text = "Sign Out",
                                    icon = Icons.AutoMirrored.Filled.Logout,
                                    isPrimary = false,
                                    onClick = onSignOut,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_sign_out_button")
                                )
                            }
                        } else {
                            if (authError != null) {
                                Text(
                                    text = authError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GlassActionButton(
                                    text = "Google Login",
                                    icon = Icons.AutoMirrored.Filled.Login,
                                    isPrimary = true,
                                    onClick = {
                                        authError = null
                                        launchSignInWithGoogleSheet(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                viewModel.setGuestMode(false)
                                            },
                                            onAuthError = { msg -> authError = msg },
                                            scope = scope
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_google_login_button")
                                )
                                GlassActionButton(
                                    text = "Welcome",
                                    isPrimary = false,
                                    onClick = onSwitchToWelcomeScreen,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_welcome_screen_button")
                                )
                            }
                        }
                    }

                    // Default PDF Export Settings
                    val settingsChipColors = liquidGlassFilterChipColors()
                    SettingsCard(
                        title = "PDF Defaults",
                        icon = Icons.Default.PictureAsPdf
                    ) {
                        Text("Page Size", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PdfPageSize.entries.forEach { size ->
                                val selected = settings.defaultPageSize == size
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setDefaultPageSize(size) },
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    colors = settingsChipColors,
                                    border = liquidGlassFilterChipBorder(selected),
                                    label = { Text(size.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Quality", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PdfQuality.entries.forEach { quality ->
                                val selected = settings.defaultPdfQuality == quality
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setDefaultPdfQuality(quality) },
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    colors = settingsChipColors,
                                    border = liquidGlassFilterChipBorder(selected),
                                    label = { Text(quality.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Default Scan Filter", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            com.example.domain.model.ScanFilter.entries.forEach { filter ->
                                val selected = settings.defaultScanFilter == filter
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setDefaultScanFilter(filter) },
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    colors = settingsChipColors,
                                    border = liquidGlassFilterChipBorder(selected),
                                    label = { Text(filter.label) },
                                    modifier = Modifier.testTag("settings_filter_${filter.name.lowercase()}")
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Filename Template", style = MaterialTheme.typography.labelMedium)
                        val templates = listOf(
                            "{title}_{date}" to "Title + Date",
                            "DocScan_{date}_{time}" to "DocScan + Time",
                            "{category}_{date}" to "Category + Date",
                            "{title}" to "Title Only"
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            templates.forEach { (pattern, label) ->
                                val selected = settings.filenameTemplate == pattern
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setFilenameTemplate(pattern) },
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    colors = settingsChipColors,
                                    border = liquidGlassFilterChipBorder(selected),
                                    label = { Text(label) }
                                )
                            }
                        }
                        Text(
                            text = "Preview: ${
                                com.example.utils.SmartDocumentHelper.applyFilenameTemplate(
                                    template = settings.filenameTemplate,
                                    title = "Invoice",
                                    category = "Receipts"
                                )
                            }.pdf",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Searchable OCR Layer",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Switch(
                                checked = settings.defaultSearchablePdf,
                                onCheckedChange = { viewModel.setDefaultSearchablePdf(it) },
                                modifier = Modifier.testTag("settings_searchable_pdf_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Auto-copy OCR after scan",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Copies extracted text to clipboard on save",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.autoCopyOcrAfterScan,
                                onCheckedChange = { viewModel.setAutoCopyOcrAfterScan(it) },
                                modifier = Modifier.testTag("settings_auto_copy_ocr_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Smooth Mode (Older Devices)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Lighter glass layers for faster scrolling & battery life",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.smoothPerformanceMode,
                                onCheckedChange = { viewModel.setSmoothPerformanceMode(it) },
                                modifier = Modifier.testTag("settings_smooth_mode_switch")
                            )
                        }
                    }

                    // Default OCR Script
                    SettingsCard(
                        title = "OCR Language",
                        icon = Icons.Default.Translate
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OcrScript.entries.forEach { script ->
                                val selected = settings.defaultOcrScript == script
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setDefaultOcrScript(script) },
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    colors = settingsChipColors,
                                    border = liquidGlassFilterChipBorder(selected),
                                    label = { Text(script.label) },
                                    modifier = Modifier.testTag("settings_ocr_${script.name.lowercase()}")
                                )
                            }
                        }
                    }

                    // Biometric App Lock Section
                    SettingsCard(
                        title = "App Lock",
                        icon = Icons.Default.Fingerprint
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Biometric / PIN Lock",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Switch(
                                checked = settings.biometricLockEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled) {
                                        showPinDialog = true
                                    } else {
                                        viewModel.setBiometricLock(false, "")
                                    }
                                },
                                modifier = Modifier.testTag("settings_biometric_lock_switch")
                            )
                        }
                    }

                    // Storage Usage Meter & Temp Cache Cleanup Card
                    SettingsCard(
                        title = "Storage & Cache",
                        icon = Icons.Default.Storage
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val totalBytes = storageStats.totalBytes.coerceAtLeast(1L)
                            val cacheRatio = (storageStats.cacheBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total App Storage",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = com.example.utils.ShareExportHelper.formatFileSize(storageStats.totalBytes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (1f - cacheRatio).coerceIn(0.05f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "PDFs: ${com.example.utils.ShareExportHelper.formatFileSize(storageStats.pdfBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Pages: ${com.example.utils.ShareExportHelper.formatFileSize(storageStats.imagesBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Cache: ${com.example.utils.ShareExportHelper.formatFileSize(storageStats.cacheBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "Saved Signatures: ${com.example.utils.ShareExportHelper.formatFileSize(storageStats.signaturesBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            GlassActionButton(
                                text = if (isCleaningCache) "Cleaning..." else "Clean Temp Cache",
                                icon = Icons.Default.CleaningServices,
                                isPrimary = false,
                                onClick = {
                                    if (!isCleaningCache) {
                                        isCleaningCache = true
                                        scope.launch {
                                            val freed = com.example.utils.SmartDocumentHelper.cleanTempCache(context)
                                            storageStats = com.example.utils.SmartDocumentHelper.computeStorageStats(context)
                                            isCleaningCache = false
                                            viewModel.showStatus("Freed ${com.example.utils.ShareExportHelper.formatFileSize(freed)} of temp cache")
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_clean_cache_button")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlassActionButton(
                                    text = "Export ZIP",
                                    icon = Icons.Default.CloudSync,
                                    isPrimary = true,
                                    onClick = {
                                        exportZipLauncher.launch("DocScan_Backup_${System.currentTimeMillis() / 1000}.zip")
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_export_zip_button")
                                )
                                GlassActionButton(
                                    text = "Restore ZIP",
                                    icon = Icons.Default.Storage,
                                    isPrimary = false,
                                    onClick = {
                                        restoreZipLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_restore_zip_button")
                                )
                            }
                        }
                    }

                    // Release & GitHub Build Info Card
                    SettingsCard(
                        title = "Doc Scan Release",
                        icon = Icons.Default.CloudSync
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Version",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE} • Release Ready)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "🚀 GitHub Actions CI/CD (.github/workflows/build-apk.yml) automatically bumps version numbers and publishes a brand-new emoji-rich GitHub Release with signed Release & Debug APKs on every push.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Credits & Developer Card ("Developed by Ashir ❤️")
                    SettingsCard(
                        title = "Credits & Developer",
                        icon = Icons.Default.Favorite
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Developed by Ashir ❤️",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Lead Architect, UI Designer & Creator",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AshirCreditsBadge(
                                    onClick = { showCreditsDialog = true }
                                )
                            }

                            Text(
                                text = "Crafted with optical Liquid Glass UI inspired by liquidglass.onemorethink.dev — spring physics, zero idle overhead, crisp Clear B&W print engine, Direct PDF Editor & smart OCR.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // "Drag" verb: Slide liquid glass thumb to launch Startup Motion Graphic
                            GlassSlideToConfirm(
                                label = "Slide to replay startup intro",
                                completedLabel = "Launching intro...",
                                onConfirmed = onReplayStartupMotion,
                                height = 52.dp,
                                testTag = "settings_slide_replay_startup"
                            )

                            GlassActionButton(
                                text = "View Full Credits",
                                icon = Icons.Default.Code,
                                isPrimary = false,
                                onClick = { showCreditsDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_full_credits_button")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(108.dp))
                }
            }
        }
    }

    if (showCreditsDialog) {
        AshirCreditsDialog(
            onDismiss = { showCreditsDialog = false },
            onReplayStartupMotion = onReplayStartupMotion
        )
    }

    if (showPinDialog) {
        var pinInput by remember { mutableStateOf("1234") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            shape = com.example.ui.theme.LiquidGlassDialogShape,
            containerColor = com.example.ui.theme.liquidGlassDialogContainerColor(),
            title = { Text("Set Backup PIN") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it.take(8) },
                    label = { Text("4-Digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPinDialog = false
                        viewModel.setBiometricLock(true, pinInput.ifBlank { "1234" })
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    FrostedGlassCard(
        cornerRadius = 22.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

/**
 * Full-screen Biometric & PIN Gate shown when App Lock is enabled in Settings.
 */
@Composable
fun AppLockGateScreen(
    expectedPin: String,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    var pinEntry by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun triggerBiometricPrompt() {
        val activity = context as? FragmentActivity ?: return
        val biometricManager = BiometricManager.from(context)
        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        if (canAuth == BiometricManager.BIOMETRIC_SUCCESS) {
            val executor = ContextCompat.getMainExecutor(context)
            val prompt = BiometricPrompt(
                activity,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        onUnlocked()
                    }
                }
            )
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock Doc Scan")
                .setSubtitle("Authenticate with Biometrics or PIN")
                .setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
                .build()
            prompt.authenticate(info)
        } else {
            errorText = "Enter Backup PIN below."
        }
    }

    LaunchedEffect(Unit) {
        triggerBiometricPrompt()
    }

    GlassScreenBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            FrostedGlassCard(
                cornerRadius = 26.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Doc Scan Locked",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = pinEntry,
                        onValueChange = {
                            pinEntry = it
                            errorText = null
                        },
                        label = { Text("Backup PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_lock_pin_input")
                    )

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassActionButton(
                            text = "Biometrics",
                            icon = Icons.Default.Fingerprint,
                            isPrimary = false,
                            onClick = { triggerBiometricPrompt() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("app_lock_biometric_button")
                        )
                        GlassActionButton(
                            text = "Unlock",
                            isPrimary = true,
                            onClick = {
                                if (pinEntry == expectedPin || expectedPin.isBlank()) {
                                    onUnlocked()
                                } else {
                                    errorText = "Incorrect PIN"
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("app_lock_unlock_button")
                        )
                    }
                }
            }
        }
    }
}
