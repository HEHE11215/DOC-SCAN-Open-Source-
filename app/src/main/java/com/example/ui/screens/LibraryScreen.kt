package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.utils.SmartDocumentHelper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.FolderEntity
import com.example.data.local.ScannedDocumentEntity
import com.example.domain.model.AppThemeMode
import com.example.domain.model.DocumentCategory
import com.example.domain.model.SortOption
import com.example.ui.theme.DynamicRgbActionButton
import com.example.ui.theme.DynamicRgbChip
import com.example.ui.theme.DynamicRgbGlowCard
import com.example.ui.theme.FrostedGlassCard
import com.example.ui.theme.GlassActionButton
import com.example.ui.theme.GlassBadge
import com.example.ui.theme.GlassButtonGroup
import com.example.ui.theme.GlassGroupAction
import com.example.ui.theme.GlassMergeActionButton
import com.example.ui.theme.GlassScreenBackground
import com.example.ui.theme.GlassThemeTogglePill
import com.example.ui.theme.LiquidGlassIconPill
import com.example.ui.theme.LocalIsDarkGlass
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.ShadcnBrandLogo
import com.example.ui.theme.Zinc200
import com.example.ui.theme.Zinc800
import com.example.ui.theme.Zinc900
import com.example.ui.theme.LiquidGlassDialogShape
import com.example.ui.theme.liquidGlassAssistChipColors
import com.example.ui.theme.liquidGlassDialogContainerColor
import com.example.ui.theme.liquidGlassFilterChipBorder
import com.example.ui.theme.liquidGlassFilterChipColors
import com.example.ui.theme.liquidGlassTextFieldColors
import com.example.ui.viewmodel.DocuScanViewModel
import com.example.ui.viewmodel.ScannerCaptureMode
import com.example.utils.LocalHaptics
import com.example.utils.ShareExportHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Image

@Composable
fun LibraryScreen(
    viewModel: DocuScanViewModel,
    onLaunchScanner: (ScannerCaptureMode) -> Unit,
    onPickGalleryImages: () -> Unit,
    onOpenDocument: (String) -> Unit,
    onOpenDirectPdfEditor: (String, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val haptics = LocalHaptics.current
    val isDark = LocalIsDarkGlass.current
    val allDocuments by viewModel.allDocuments.collectAsStateWithLifecycle()
    val trashedDocuments by viewModel.trashedDocuments.collectAsStateWithLifecycle()
    val documents by viewModel.filteredDocuments.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val unlockedFolderIds by viewModel.unlockedFolderIds.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedFolderId by viewModel.selectedFolderId.collectAsStateWithLifecycle()
    val onlyFavorites by viewModel.onlyFavorites.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val selectedDocIds by viewModel.selectedDocIds.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var showSortMenu by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showManageFoldersDialog by remember { mutableStateOf(false) }
    var showTrashDialog by remember { mutableStateOf(false) }
    var showMoveFolderDialog by remember { mutableStateOf(false) }
    var showMergeDialog by remember { mutableStateOf(false) }
    var showPickDocForDirectEdit by remember { mutableStateOf(false) }
    var pendingUnlockFolder by remember { mutableStateOf<FolderEntity?>(null) }
    var previewDocId by remember { mutableStateOf<String?>(null) }
    var showExpandedQuickBars by rememberSaveable { mutableStateOf(false) }

    val directEditImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 15)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importImagesForDirectPdfEditor(
                uris = uris,
                defaultTitle = "Edited_Doc_${System.currentTimeMillis() / 1000}",
                onCreated = { newDocId ->
                    onOpenDirectPdfEditor(newDocId, 0)
                }
            )
        }
    }

    val directEditPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importExternalPdf(
                uri = uri,
                title = "Edited_PDF_${System.currentTimeMillis() / 1000}",
                onImported = { newDocId ->
                    onOpenDirectPdfEditor(newDocId, 0)
                }
            )
        }
    }

    GlassScreenBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            val isExpandedLayout = maxWidth >= 840.dp
            val activePreviewDoc = documents.firstOrNull { it.id == previewDocId } ?: documents.firstOrNull()

            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = if (isExpandedLayout) {
                        Modifier.weight(1.18f).fillMaxHeight()
                    } else {
                        Modifier.fillMaxSize()
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (isExpandedLayout) Modifier else Modifier.widthIn(max = 720.dp).align(Alignment.TopCenter))
                    ) {
                // Multi-Select Action Bar when items are selected
                AnimatedVisibility(visible = selectedDocIds.isNotEmpty()) {
                    FrostedGlassCard(
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.clearDocSelection() },
                                    modifier = Modifier.testTag("clear_selection_button")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear selection")
                                }
                                Text(
                                    text = "${selectedDocIds.size} selected",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                IconButton(
                                    onClick = { viewModel.favoriteSelectedDocuments(true) },
                                    modifier = Modifier.testTag("batch_favorite_button")
                                ) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = "Favorite selected",
                                        tint = AmberWarning
                                    )
                                }
                                if (selectedDocIds.size >= 2) {
                                    IconButton(
                                        onClick = { showMergeDialog = true },
                                        modifier = Modifier.testTag("batch_merge_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MergeType, contentDescription = "Merge PDFs")
                                    }
                                }
                                IconButton(
                                    onClick = { showMoveFolderDialog = true },
                                    modifier = Modifier.testTag("batch_move_folder_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = "Move to folder")
                                }
                                IconButton(
                                    onClick = {
                                        val files = documents.filter { it.id in selectedDocIds }
                                            .map { File(it.pdfFilePath) }
                                        ShareExportHelper.shareMultipleFiles(
                                            context,
                                            files,
                                            "application/pdf",
                                            "Share PDFs"
                                        )
                                    },
                                    modifier = Modifier.testTag("batch_share_button")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share selected")
                                }
                                IconButton(
                                    onClick = { viewModel.deleteSelectedDocuments() },
                                    modifier = Modifier.testTag("batch_delete_button")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete selected",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                // Minimalist shadcn/ui Top Header with Geometric Brand Logo & 1-Tap Dark/Light Mode Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShadcnBrandLogo(size = 32.dp)
                        Column {
                            Text(
                                text = "Doc Scan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Developed by Ashir ❤️",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        GlassThemeTogglePill(
                            isDark = isDark,
                            onToggle = {
                                viewModel.setThemeMode(
                                    if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK
                                )
                            },
                            modifier = Modifier.testTag("header_theme_toggle")
                        )
                        IconButton(
                            onClick = {
                                haptics.tick()
                                viewModel.toggleFavoritesOnly()
                            },
                            modifier = Modifier.testTag("favorites_filter_button")
                        ) {
                            Icon(
                                imageVector = if (onlyFavorites) Icons.Default.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Favorites",
                                tint = if (onlyFavorites) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.tick()
                                viewModel.toggleGridView()
                            },
                            modifier = Modifier.testTag("grid_list_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (settings.isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                contentDescription = "Toggle grid or list view"
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showSortMenu = true },
                                modifier = Modifier.testTag("sort_menu_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort")
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.label,
                                                fontWeight = if (option == sortOption) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            viewModel.setSortOption(option)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Clean Compact Single-Row Action Bar with 1-tap expand for Studio & Tools
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DynamicRgbChip(
                        text = "Edit PDF",
                        icon = Icons.Default.EditNote,
                        height = 38.dp,
                        testTag = "compact_edit_pdf_button",
                        onClick = {
                            if (documents.size == 1) {
                                onOpenDirectPdfEditor(documents.first().id, 0)
                            } else if (documents.isNotEmpty()) {
                                showPickDocForDirectEdit = true
                            } else {
                                directEditPdfLauncher.launch(arrayOf("application/pdf"))
                            }
                        }
                    )
                    AssistChip(
                        onClick = { onLaunchScanner(ScannerCaptureMode.STANDARD_BATCH) },
                        label = { Text("Scan", fontWeight = FontWeight.SemiBold) },
                        shape = CircleShape,
                        colors = liquidGlassAssistChipColors(),
                        border = liquidGlassFilterChipBorder(false),
                        leadingIcon = {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("compact_scan_button")
                    )
                    AssistChip(
                        onClick = onPickGalleryImages,
                        label = { Text("Import") },
                        shape = CircleShape,
                        colors = liquidGlassAssistChipColors(),
                        border = liquidGlassFilterChipBorder(false),
                        leadingIcon = {
                            Icon(
                                Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("compact_import_button")
                    )
                    AssistChip(
                        onClick = {
                            haptics.tick()
                            showExpandedQuickBars = !showExpandedQuickBars
                        },
                        label = {
                            Text(
                                if (showExpandedQuickBars) "Less" else "Tools",
                                fontWeight = FontWeight.Medium
                            )
                        },
                        shape = CircleShape,
                        colors = liquidGlassAssistChipColors(),
                        border = liquidGlassFilterChipBorder(showExpandedQuickBars),
                        trailingIcon = {
                            Icon(
                                if (showExpandedQuickBars) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (showExpandedQuickBars) "Collapse quick bars" else "Expand quick bars",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("library_toggle_compact_bars")
                    )
                }

                // Collapsible Full Studio Hero Card & Quick Tools Bar
                AnimatedVisibility(
                    visible = showExpandedQuickBars,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Liquid Glass Hero Card: Direct PDF Editor
                        DynamicRgbGlowCard(
                            cornerRadius = 20.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .testTag("hero_direct_pdf_editor_banner")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        LiquidGlassIconPill(
                                            icon = Icons.Default.EditNote,
                                            contentDescription = "Direct PDF Editor",
                                            size = 38.dp,
                                            tinted = true
                                        )
                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Text(
                                                    text = "Direct PDF Editor",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                GlassBadge(text = "STUDIO")
                                            }
                                            Text(
                                                text = "Edit text, names, signatures & annotations directly on any PDF",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlassMergeActionButton(
                                        text = "Edit PDF Studio",
                                        icon = Icons.Default.EditNote,
                                        height = 42.dp,
                                        testTag = "hero_direct_edit_pdf_button",
                                        onClick = {
                                            if (documents.size == 1) {
                                                onOpenDirectPdfEditor(documents.first().id, 0)
                                            } else if (documents.isNotEmpty()) {
                                                showPickDocForDirectEdit = true
                                            } else {
                                                directEditPdfLauncher.launch(arrayOf("application/pdf"))
                                            }
                                        },
                                        modifier = Modifier.weight(1.32f)
                                    )
                                    GlassActionButton(
                                        text = "Import PDF",
                                        icon = Icons.Default.FileUpload,
                                        isPrimary = false,
                                        height = 42.dp,
                                        onClick = {
                                            directEditPdfLauncher.launch(arrayOf("application/pdf"))
                                        },
                                        modifier = Modifier
                                            .weight(0.88f)
                                            .testTag("hero_direct_open_pdf_button")
                                    )
                                }
                            }
                        }

                        // Unified Liquid Glass Action Bar (Scan | Import | ID | QR)
                        GlassButtonGroup(
                            height = 42.dp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                            actions = listOf(
                                GlassGroupAction(
                                    label = "Scan",
                                    icon = Icons.Default.CameraAlt,
                                    isPrimary = true,
                                    testTag = "hero_camera_scan_button",
                                    onClick = { onLaunchScanner(ScannerCaptureMode.STANDARD_BATCH) }
                                ),
                                GlassGroupAction(
                                    label = "Import",
                                    icon = Icons.Default.PhotoLibrary,
                                    testTag = "hero_import_images_button",
                                    onClick = onPickGalleryImages
                                ),
                                GlassGroupAction(
                                    label = "ID Card",
                                    icon = Icons.Default.Badge,
                                    onClick = { onLaunchScanner(ScannerCaptureMode.ID_CARD) }
                                ),
                                GlassGroupAction(
                                    label = "QR",
                                    icon = Icons.Default.QrCodeScanner,
                                    onClick = { onLaunchScanner(ScannerCaptureMode.QR_BARCODE) }
                                )
                            )
                        )
                    }
                }

                // Frosted Liquid Glass Search Pill
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = {
                        Text(
                            text = "Search documents, OCR text & tags...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = liquidGlassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("library_search_input")
                )

                // Folders & Categories Strip with live document counts
                val chipColors = liquidGlassFilterChipColors()
                val folderCounts = remember(allDocuments) {
                    allDocuments.groupingBy { it.folderId }.eachCount()
                }
                val categoryCounts = remember(allDocuments) {
                    allDocuments.groupingBy { it.category.lowercase() }.eachCount()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val allSelected = selectedFolderId == null && selectedCategory == DocumentCategory.ALL
                    FilterChip(
                        selected = allSelected,
                        onClick = {
                            viewModel.setFolderFilter(null)
                            viewModel.setCategory(DocumentCategory.ALL)
                        },
                        shape = CircleShape,
                        colors = chipColors,
                        border = liquidGlassFilterChipBorder(allSelected),
                        label = { Text("All (${allDocuments.size})") }
                    )
                    folders.forEach { folder ->
                        val isFolderSelected = selectedFolderId == folder.id
                        val isLockedAndSealed = folder.isLocked && folder.id !in unlockedFolderIds
                        val count = folderCounts[folder.id] ?: 0
                        FilterChip(
                            selected = isFolderSelected,
                            onClick = {
                                if (isFolderSelected) {
                                    if (folder.isLocked) {
                                        viewModel.lockFolderAgain(folder.id)
                                    } else {
                                        viewModel.setFolderFilter(null)
                                    }
                                } else if (isLockedAndSealed) {
                                    pendingUnlockFolder = folder
                                } else {
                                    viewModel.setFolderFilter(folder.id)
                                }
                            },
                            shape = CircleShape,
                            colors = chipColors,
                            border = liquidGlassFilterChipBorder(isFolderSelected),
                            label = {
                                Text(if (isLockedAndSealed) folder.name else "${folder.name} ($count)")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = when {
                                        isLockedAndSealed -> Icons.Default.Lock
                                        folder.isLocked -> Icons.Default.LockOpen
                                        else -> Icons.Default.Folder
                                    },
                                    contentDescription = if (folder.isLocked) "Private folder" else null,
                                    tint = if (folder.isLocked) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        runCatching { Color(android.graphics.Color.parseColor(folder.colorHex)) }
                                            .getOrDefault(MaterialTheme.colorScheme.primary)
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                    DocumentCategory.entries.filter { it != DocumentCategory.ALL }.forEach { category ->
                        val isCatSelected = selectedCategory == category
                        val count = categoryCounts[category.label.lowercase()] ?: 0
                        FilterChip(
                            selected = isCatSelected,
                            onClick = { viewModel.setCategory(category) },
                            shape = CircleShape,
                            colors = chipColors,
                            border = liquidGlassFilterChipBorder(isCatSelected),
                            label = { Text("${category.label} ($count)") }
                        )
                    }
                    AssistChip(
                        onClick = { showNewFolderDialog = true },
                        shape = CircleShape,
                        colors = liquidGlassAssistChipColors(),
                        border = liquidGlassFilterChipBorder(false),
                        label = { Text("+ Folder") },
                        leadingIcon = {
                            Icon(Icons.Default.CreateNewFolder, contentDescription = "New Folder", modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("new_folder_chip")
                    )
                    if (folders.isNotEmpty()) {
                        AssistChip(
                            onClick = { showManageFoldersDialog = true },
                            shape = CircleShape,
                            colors = liquidGlassAssistChipColors(),
                            border = liquidGlassFilterChipBorder(false),
                            label = { Text("Folders (${folders.size})") },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, contentDescription = "Manage Folders", modifier = Modifier.size(15.dp))
                            },
                            modifier = Modifier.testTag("manage_folders_chip")
                        )
                    }
                    AssistChip(
                        onClick = { showTrashDialog = true },
                        shape = CircleShape,
                        colors = liquidGlassAssistChipColors(),
                        border = liquidGlassFilterChipBorder(trashedDocuments.isNotEmpty()),
                        label = {
                            Text(if (trashedDocuments.isEmpty()) "Trash" else "Trash (${trashedDocuments.size})")
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Recently Deleted",
                                tint = if (trashedDocuments.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("trash_bin_chip")
                    )
                }

                // Compact Horizontal Recents Strip (hidden while searching)
                val recentDocs = remember(allDocuments) {
                    allDocuments.sortedByDescending { it.updatedAt.coerceAtLeast(it.createdAt) }.take(6)
                }
                if (searchQuery.isBlank() && recentDocs.size >= 2) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Recents",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${documents.size} shown",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            recentDocs.forEach { recent ->
                                FrostedGlassCard(
                                    cornerRadius = 14.dp,
                                    modifier = Modifier
                                        .width(142.dp)
                                        .clickable {
                                            haptics.click()
                                            onOpenDocument(recent.id)
                                        }
                                        .testTag("recent_doc_chip_${recent.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp, 38.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (recent.thumbnailPath.isNotBlank()) {
                                                val req = remember(recent.thumbnailPath) {
                                                    ImageRequest.Builder(context)
                                                        .data(File(recent.thumbnailPath))
                                                        .size(96)
                                                        .crossfade(false)
                                                        .build()
                                                }
                                                AsyncImage(
                                                    model = req,
                                                    contentDescription = recent.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(
                                                    Icons.Default.PictureAsPdf,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = recent.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${recent.pageCount}p • ${ShareExportHelper.formatFileSize(recent.fileSizeBytes)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Document List / Grid
                if (documents.isEmpty()) {
                    EmptyLibraryPlaceholder(
                        onStartScan = { onLaunchScanner(ScannerCaptureMode.STANDARD_BATCH) },
                        onImportGallery = onPickGalleryImages
                    )
                } else if (settings.isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 128.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(documents, key = { it.id }) { doc ->
                            DocumentGridCard(
                                doc = doc,
                                isSelected = doc.id in selectedDocIds,
                                onClick = {
                                    haptics.click()
                                    if (selectedDocIds.isNotEmpty()) {
                                        viewModel.toggleDocSelection(doc.id)
                                    } else if (isExpandedLayout) {
                                        previewDocId = doc.id
                                    } else {
                                        onOpenDocument(doc.id)
                                    }
                                },
                                onLongClick = {
                                    haptics.heavy()
                                    viewModel.toggleDocSelection(doc.id)
                                },
                                onDirectEditPdf = {
                                    haptics.click()
                                    onOpenDirectPdfEditor(doc.id, 0)
                                },
                                onToggleFavorite = {
                                    haptics.tick()
                                    viewModel.toggleFavorite(doc)
                                },
                                onTogglePin = {
                                    haptics.tick()
                                    viewModel.togglePin(doc)
                                },
                                onRename = { newTitle -> viewModel.renameDocument(doc, newTitle) },
                                onDuplicate = { viewModel.duplicateDocument(doc.id) },
                                onPrintPdf = {
                                    if (!ShareExportHelper.printPdfFile(context, File(doc.pdfFilePath), doc.title)) {
                                        viewModel.showStatus("Unable to open Print dialog")
                                    }
                                },
                                onDelete = { viewModel.deleteDocument(doc.id) },
                                onSharePdf = {
                                    ShareExportHelper.sharePdfFile(
                                        context = context,
                                        pdfFile = File(doc.pdfFilePath),
                                        title = doc.title
                                    )
                                },
                                onSharePicture = {
                                    viewModel.shareDocumentPageAsPicture(doc, 0)
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 128.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(documents, key = { it.id }) { doc ->
                            DocumentListRowCard(
                                doc = doc,
                                isSelected = doc.id in selectedDocIds,
                                onClick = {
                                    haptics.click()
                                    if (selectedDocIds.isNotEmpty()) {
                                        viewModel.toggleDocSelection(doc.id)
                                    } else if (isExpandedLayout) {
                                        previewDocId = doc.id
                                    } else {
                                        onOpenDocument(doc.id)
                                    }
                                },
                                onLongClick = {
                                    haptics.heavy()
                                    viewModel.toggleDocSelection(doc.id)
                                },
                                onDirectEditPdf = {
                                    haptics.click()
                                    onOpenDirectPdfEditor(doc.id, 0)
                                },
                                onToggleFavorite = {
                                    haptics.tick()
                                    viewModel.toggleFavorite(doc)
                                },
                                onTogglePin = {
                                    haptics.tick()
                                    viewModel.togglePin(doc)
                                },
                                onRename = { newTitle -> viewModel.renameDocument(doc, newTitle) },
                                onDuplicate = { viewModel.duplicateDocument(doc.id) },
                                onPrintPdf = {
                                    if (!ShareExportHelper.printPdfFile(context, File(doc.pdfFilePath), doc.title)) {
                                        viewModel.showStatus("Unable to open Print dialog")
                                    }
                                },
                                onDelete = { viewModel.deleteDocument(doc.id) },
                                onSharePdf = {
                                    ShareExportHelper.sharePdfFile(
                                        context = context,
                                        pdfFile = File(doc.pdfFilePath),
                                        title = doc.title
                                    )
                                },
                                onSharePicture = {
                                    viewModel.shareDocumentPageAsPicture(doc, 0)
                                }
                            )
                        }
                    }
                }
                    }
                }

                // Side-by-side Detail Preview Pane on tablets and unfolded foldables (>= 840.dp)
                if (isExpandedLayout) {
                    TabletDocumentPreviewPane(
                        doc = activePreviewDoc,
                        onOpenFull = { id -> onOpenDocument(id) },
                        onDirectEditPdf = { id -> onOpenDirectPdfEditor(id, 0) },
                        onDuplicate = { id -> viewModel.duplicateDocument(id) },
                        onPrintPdf = { doc ->
                            if (!ShareExportHelper.printPdfFile(context, File(doc.pdfFilePath), doc.title)) {
                                viewModel.showStatus("Unable to open Print dialog")
                            }
                        },
                        onSharePdf = { doc ->
                            ShareExportHelper.sharePdfFile(context, File(doc.pdfFilePath), doc.title)
                        },
                        onMoveToTrash = { id -> viewModel.deleteDocument(id) },
                        modifier = Modifier
                            .weight(0.82f)
                            .fillMaxHeight()
                            .padding(top = 12.dp, end = 16.dp, bottom = 16.dp)
                    )
                }
            }
        }
    }

    if (showPickDocForDirectEdit) {
        AlertDialog(
            onDismissRequest = { showPickDocForDirectEdit = false },
            shape = LiquidGlassDialogShape,
            containerColor = liquidGlassDialogContainerColor(),
            title = {
                Text(
                    text = "Direct PDF Editor (FREE)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select a document below to directly change Names, Letter text, or Comments — or import a new Picture / PDF:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(documents, key = { it.id }) { itemDoc ->
                            Surface(
                                onClick = {
                                    showPickDocForDirectEdit = false
                                    onOpenDirectPdfEditor(itemDoc.id, 0)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = itemDoc.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${itemDoc.pageCount}p • Tap to directly edit PDF",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Icon(
                                        Icons.Default.EditNote,
                                        contentDescription = "Edit",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPickDocForDirectEdit = false
                        directEditImagesLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text("Import Picture to Edit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPickDocForDirectEdit = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showNewFolderDialog) {
        NewFolderDialog(
            onDismiss = { showNewFolderDialog = false },
            onCreate = { name, colorHex ->
                showNewFolderDialog = false
                viewModel.createNewFolder(name, colorHex)
            }
        )
    }

    if (showManageFoldersDialog) {
        ManageFoldersDialog(
            folders = folders,
            onDismiss = { showManageFoldersDialog = false },
            onRenameFolder = { folder, newName -> viewModel.renameFolder(folder, newName) },
            onToggleLock = { folder -> viewModel.toggleFolderLocked(folder) },
            onDeleteFolder = { folderId -> viewModel.deleteFolder(folderId) }
        )
    }

    pendingUnlockFolder?.let { lockedFolder ->
        FolderUnlockPinDialog(
            folderName = lockedFolder.name,
            expectedPin = settings.appLockPin,
            onDismiss = { pendingUnlockFolder = null },
            onUnlock = { newPinIfSet ->
                if (!newPinIfSet.isNullOrBlank()) {
                    viewModel.setBiometricLock(settings.biometricLockEnabled, newPinIfSet)
                }
                viewModel.markFolderUnlocked(lockedFolder.id)
                pendingUnlockFolder = null
            }
        )
    }

    if (showTrashDialog) {
        TrashBinDialog(
            trashedDocs = trashedDocuments,
            onDismiss = { showTrashDialog = false },
            onRestore = { id -> viewModel.restoreFromTrash(id) },
            onDeleteForever = { id -> viewModel.permanentlyDeleteDocument(id) },
            onEmptyTrash = { viewModel.emptyTrash() }
        )
    }

    if (showMoveFolderDialog) {
        MoveToFolderDialog(
            folders = folders,
            onDismiss = { showMoveFolderDialog = false },
            onSelectFolder = { folderId ->
                showMoveFolderDialog = false
                viewModel.moveSelectedDocsToFolder(folderId)
            }
        )
    }

    if (showMergeDialog) {
        var mergedName by remember { mutableStateOf("Merged_${System.currentTimeMillis() / 1000}") }
        AlertDialog(
            onDismissRequest = { showMergeDialog = false },
            shape = LiquidGlassDialogShape,
            containerColor = liquidGlassDialogContainerColor(),
            title = { Text("Merge ${selectedDocIds.size} PDFs") },
            text = {
                OutlinedTextField(
                    value = mergedName,
                    onValueChange = { mergedName = it },
                    label = { Text("PDF Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMergeDialog = false
                        viewModel.mergeDocumentsByIds(
                            docIds = selectedDocIds.toList(),
                            mergedTitle = mergedName,
                            onComplete = onOpenDocument
                        )
                    }
                ) {
                    Text("Merge")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMergeDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DocumentGridCard(
    doc: ScannedDocumentEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDirectEditPdf: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: (String) -> Unit,
    onDuplicate: () -> Unit,
    onPrintPdf: () -> Unit,
    onDelete: () -> Unit,
    onSharePdf: () -> Unit,
    onSharePicture: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }

    FrostedGlassCard(
        cornerRadius = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.5.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("doc_card_${doc.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .background(Color.White)
            ) {
                val context = LocalContext.current
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                )
                if (doc.thumbnailPath.isNotBlank()) {
                    val imageRequest = remember(doc.thumbnailPath) {
                        ImageRequest.Builder(context)
                            .data(File(doc.thumbnailPath))
                            .size(280)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = doc.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Page count pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC0F172A),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${doc.pageCount}p • ${ShareExportHelper.formatFileSize(doc.fileSizeBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (doc.isPinned || doc.isPasswordProtected) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (doc.isPinned) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Pinned",
                                    tint = Color.White,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                        if (doc.isPasswordProtected) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xCC0F172A),
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }
                }

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(26.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box {
                        IconButton(
                            onClick = { showMenu = true }
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", modifier = Modifier.size(20.dp))
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Direct Edit PDF (FREE)", fontWeight = FontWeight.Bold) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.EditNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onDirectEditPdf()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Share Picture (Status / JPG)") },
                                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onSharePicture()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Share PDF") },
                                leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onSharePdf()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Print PDF") },
                                leadingIcon = { Icon(Icons.Default.Print, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onPrintPdf()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Duplicate Document") },
                                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onDuplicate()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Rename Document") },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    showRenameDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (doc.isPinned) "Unpin from Top" else "Pin to Top") },
                                leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onTogglePin()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (doc.isFavorite) "Unfavorite" else "Favorite") },
                                leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onToggleFavorite()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Move to Trash") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }

                // Direct 1-Tap Action Strip on Grid Card: Edit PDF, Share Picture (Status), Share PDF
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DynamicRgbChip(
                        text = "Edit PDF",
                        onClick = onDirectEditPdf,
                        icon = Icons.Default.EditNote,
                        height = 30.dp,
                        testTag = "grid_direct_edit_${doc.id}"
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                        IconButton(
                            onClick = onSharePicture,
                            modifier = Modifier.testTag("grid_share_pic_${doc.id}")
                        ) {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = "Share Picture to Status",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onSharePdf,
                            modifier = Modifier.testTag("grid_share_pdf_${doc.id}")
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Share PDF",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        RenameDocumentDialog(
            currentTitle = doc.title,
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                showRenameDialog = false
                onRename(newName)
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun DocumentListRowCard(
    doc: ScannedDocumentEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDirectEditPdf: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: (String) -> Unit,
    onDuplicate: () -> Unit,
    onPrintPdf: () -> Unit,
    onDelete: () -> Unit,
    onSharePdf: () -> Unit,
    onSharePicture: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val haptics = LocalHaptics.current
    val expiryInfo = remember(doc.expiryDateMillis) {
        SmartDocumentHelper.formatExpiryStatus(doc.expiryDateMillis)
    }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptics.tick()
                    onTogglePin()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptics.heavy()
                    onDelete()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primary
                SwipeToDismissBoxValue.EndToStart -> CrimsonError
                else -> Color.Transparent
            }
            val align = if (direction == SwipeToDismissBoxValue.StartToEnd) {
                Alignment.CenterStart
            } else {
                Alignment.CenterEnd
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = align
            ) {
                if (direction == SwipeToDismissBoxValue.StartToEnd) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.PushPin, contentDescription = "Pin", tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(if (doc.isPinned) "Unpin" else "Pin", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Trash", color = Color.White, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.Delete, contentDescription = "Trash", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    ) {
    FrostedGlassCard(
        cornerRadius = 18.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(18.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp, 64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                val context = LocalContext.current
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                if (doc.thumbnailPath.isNotBlank()) {
                    val imageRequest = remember(doc.thumbnailPath) {
                        ImageRequest.Builder(context)
                            .data(File(doc.thumbnailPath))
                            .size(160)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = doc.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (doc.isPinned) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "${doc.pageCount}p • ${ShareExportHelper.formatFileSize(doc.fileSizeBytes)} • ${dateFormat.format(Date(doc.createdAt))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                if (expiryInfo != null) {
                    val (label, urgency) = expiryInfo
                    val chipColor = when {
                        urgency <= 0 -> CrimsonError
                        urgency == 1 -> AmberWarning
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = chipColor, modifier = Modifier.size(12.dp))
                        Text(
                            text = if (doc.reminderNote.isNotBlank()) "$label • ${doc.reminderNote}" else label,
                            style = MaterialTheme.typography.labelSmall,
                            color = chipColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DynamicRgbChip(
                        text = "Edit PDF",
                        onClick = onDirectEditPdf,
                        icon = Icons.Default.EditNote,
                        badgeText = "RGB",
                        height = 30.dp
                    )

                    Surface(
                        onClick = onSharePdf,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Share PDF",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Share PDF",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    IconButton(
                        onClick = onSharePicture
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Share Picture",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Box {
                IconButton(
                    onClick = { showMenu = true }
                ) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", modifier = Modifier.size(20.dp))
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Direct Edit PDF (FREE)", fontWeight = FontWeight.Bold) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        onClick = {
                            showMenu = false
                            onDirectEditPdf()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Share Picture (Status / JPG)") },
                        leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onSharePicture()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Share PDF") },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onSharePdf()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Print PDF") },
                        leadingIcon = { Icon(Icons.Default.Print, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onPrintPdf()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Duplicate Document") },
                        leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onDuplicate()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (doc.isPinned) "Unpin from Top" else "Pin to Top") },
                        leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onTogglePin()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (doc.isFavorite) "Unfavorite" else "Favorite") },
                        leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onToggleFavorite()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Rename Document") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            showRenameDialog = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Move to Trash") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
    }

    if (showRenameDialog) {
        RenameDocumentDialog(
            currentTitle = doc.title,
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                showRenameDialog = false
                onRename(newName)
            }
        )
    }
}

@Composable
private fun EmptyLibraryPlaceholder(
    onStartScan: () -> Unit,
    onImportGallery: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        FrostedGlassCard(
            cornerRadius = 26.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassIconPill(
                    icon = Icons.Default.PictureAsPdf,
                    contentDescription = "No Documents",
                    size = 64.dp,
                    tinted = true
                )
                GlassBadge(text = "READY TO SCAN")
                Text(
                    text = "No matching PDFs yet",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Scan a multi-page document or import photos from your gallery to start editing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassActionButton(
                        text = "Scan",
                        icon = Icons.Default.CameraAlt,
                        isPrimary = true,
                        onClick = onStartScan,
                        modifier = Modifier.weight(1f)
                    )
                    GlassActionButton(
                        text = "Import",
                        icon = Icons.Default.PhotoLibrary,
                        isPrimary = false,
                        onClick = onImportGallery,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RenameDocumentDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf(currentTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = LiquidGlassDialogShape,
        containerColor = liquidGlassDialogContainerColor(),
        title = { Text("Rename") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = liquidGlassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(title) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NewFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var folderName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = LiquidGlassDialogShape,
        containerColor = liquidGlassDialogContainerColor(),
        title = { Text("New Folder") },
        text = {
            OutlinedTextField(
                value = folderName,
                onValueChange = { folderName = it },
                label = { Text("Folder Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = liquidGlassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(folderName, "#007AFF") },
                enabled = folderName.isNotBlank()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun MoveToFolderDialog(
    folders: List<FolderEntity>,
    onDismiss: () -> Unit,
    onSelectFolder: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = LiquidGlassDialogShape,
        containerColor = liquidGlassDialogContainerColor(),
        title = { Text("Move to Folder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                folders.forEach { folder ->
                    OutlinedButton(
                        onClick = { onSelectFolder(folder.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(folder.name)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun TabletDocumentPreviewPane(
    doc: ScannedDocumentEntity?,
    onOpenFull: (String) -> Unit,
    onDirectEditPdf: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onPrintPdf: (ScannedDocumentEntity) -> Unit,
    onSharePdf: (ScannedDocumentEntity) -> Unit,
    onMoveToTrash: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    FrostedGlassCard(
        cornerRadius = 24.dp,
        modifier = modifier
    ) {
        if (doc == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                    Text("Select a document to preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .clickable { onOpenFull(doc.id) },
                    contentAlignment = Alignment.Center
                ) {
                    if (doc.thumbnailPath.isNotBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(File(doc.thumbnailPath))
                                .size(640)
                                .crossfade(true)
                                .build(),
                            contentDescription = doc.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                        )
                    } else {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(doc.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${doc.category} • ${doc.pageCount} page(s) • ${ShareExportHelper.formatFileSize(doc.fileSizeBytes)} • ${dateFormat.format(Date(doc.createdAt))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DynamicRgbActionButton(
                    text = "Edit PDF Directly",
                    icon = Icons.Default.EditNote,
                    badgeText = "FREE",
                    onClick = { onDirectEditPdf(doc.id) },
                    modifier = Modifier.fillMaxWidth().testTag("tablet_preview_edit_pdf")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { onOpenFull(doc.id) }, modifier = Modifier.weight(1f)) {
                        Text("Open Full")
                    }
                    OutlinedButton(onClick = { onPrintPdf(doc) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Print")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onDuplicate(doc.id) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Duplicate")
                    }
                    OutlinedButton(onClick = { onSharePdf(doc) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }

                if (doc.ocrText.isNotBlank()) {
                    FrostedGlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("OCR Preview", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(
                                doc.ocrText.take(280),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 6,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                TextButton(
                    onClick = { onMoveToTrash(doc.id) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Move to Trash", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ManageFoldersDialog(
    folders: List<FolderEntity>,
    onDismiss: () -> Unit,
    onRenameFolder: (FolderEntity, String) -> Unit,
    onToggleLock: (FolderEntity) -> Unit,
    onDeleteFolder: (String) -> Unit
) {
    var editingFolder by remember { mutableStateOf<FolderEntity?>(null) }
    var renameText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = LiquidGlassDialogShape,
        containerColor = liquidGlassDialogContainerColor(),
        title = { Text("Manage Folders") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Lock a folder to hide its scans from All Docs until unlocked with your PIN.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (folders.isEmpty()) {
                    Text("No custom folders yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    folders.forEach { folder ->
                        if (editingFolder?.id == folder.id) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = renameText,
                                    onValueChange = { renameText = it },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = liquidGlassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        onRenameFolder(folder, renameText)
                                        editingFolder = null
                                    },
                                    enabled = renameText.isNotBlank()
                                ) {
                                    Text("Save")
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = if (folder.isLocked) Icons.Default.Lock else Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(folder.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Row {
                                    IconButton(onClick = { onToggleLock(folder) }) {
                                        Icon(
                                            imageVector = if (folder.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                            contentDescription = if (folder.isLocked) "Unlock Folder" else "Lock Private Folder",
                                            tint = if (folder.isLocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingFolder = folder
                                        renameText = folder.name
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Rename Folder", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteFolder(folder.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Folder", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
private fun FolderUnlockPinDialog(
    folderName: String,
    expectedPin: String,
    onDismiss: () -> Unit,
    onUnlock: (String?) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val needsNewPin = expectedPin.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = LiquidGlassDialogShape,
        containerColor = liquidGlassDialogContainerColor(),
        title = { Text(if (needsNewPin) "Set Folder PIN" else "Unlock \"$folderName\"") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (needsNewPin) {
                        "Create a 4-digit PIN to protect private folders like \"$folderName\"."
                    } else {
                        "Enter your 4-digit PIN to view documents in \"$folderName\"."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        if (it.length <= 6) {
                            pinInput = it.filter { ch -> ch.isDigit() }
                            errorMsg = null
                        }
                    },
                    label = { Text("4-Digit PIN") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = liquidGlassTextFieldColors(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("folder_pin_input")
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (needsNewPin) {
                        if (pinInput.length < 4) {
                            errorMsg = "Enter at least 4 digits"
                        } else {
                            onUnlock(pinInput)
                        }
                    } else {
                        if (pinInput == expectedPin) {
                            onUnlock(null)
                        } else {
                            errorMsg = "Incorrect PIN"
                        }
                    }
                },
                modifier = Modifier.testTag("folder_pin_unlock_button")
            ) {
                Text(if (needsNewPin) "Save & Open" else "Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun TrashBinDialog(
    trashedDocs: List<ScannedDocumentEntity>,
    onDismiss: () -> Unit,
    onRestore: (String) -> Unit,
    onDeleteForever: (String) -> Unit,
    onEmptyTrash: () -> Unit
) {
    val now = remember { System.currentTimeMillis() }
    val dayMs = 24L * 60L * 60L * 1000L

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = LiquidGlassDialogShape,
        containerColor = liquidGlassDialogContainerColor(),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text("Recently Deleted")
            }
        },
        text = {
            if (trashedDocs.isEmpty()) {
                Text(
                    "Trash is empty. Deleted scans stay here for 30 days so you can restore them anytime.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Items are automatically removed after 30 days.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    trashedDocs.forEach { doc ->
                        val elapsedDays = ((now - doc.trashedAt).coerceAtLeast(0L) / dayMs).toInt()
                        val daysLeft = (30 - elapsedDays).coerceIn(1, 30)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${doc.pageCount}p • $daysLeft day(s) left",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = { onRestore(doc.id) }) {
                                    Icon(Icons.Default.RestoreFromTrash, contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteForever(doc.id) }) {
                                    Icon(Icons.Default.DeleteForever, contentDescription = "Delete Forever", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (trashedDocs.isNotEmpty()) {
                TextButton(onClick = onEmptyTrash) {
                    Text("Empty Trash", color = MaterialTheme.colorScheme.error)
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            if (trashedDocs.isNotEmpty()) {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

