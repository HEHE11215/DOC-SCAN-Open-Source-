package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.RotateRight
import android.speech.tts.TextToSpeech
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ScannedPageEntity
import com.example.domain.model.PageNumberFormat
import com.example.domain.model.PageNumberPosition
import com.example.domain.model.PdfQuality
import com.example.domain.model.ScanFilter
import com.example.ui.theme.DynamicRgbChip
import com.example.ui.theme.ElectricTeal
import com.example.ui.theme.FrostedGlassCard
import com.example.ui.theme.GlassActionButton
import com.example.ui.theme.GlassScreenBackground
import com.example.ui.theme.GlassTabItem
import com.example.ui.theme.GlassTabs
import com.example.ui.theme.LiquidGlassDialogShape
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.liquidGlassAssistChipColors
import com.example.ui.theme.liquidGlassDialogContainerColor
import com.example.ui.theme.liquidGlassFilterChipBorder
import com.example.ui.viewmodel.DocuScanViewModel
import com.example.utils.ImageProcessor
import com.example.utils.LocalHaptics
import com.example.utils.OcrAndBarcodeEngine
import com.example.utils.PdfEngine
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.utils.SavedSignatureItem
import com.example.utils.ShareExportHelper
import com.example.utils.SignatureVaultManager
import kotlinx.coroutines.launch
import java.io.File

import androidx.compose.material.icons.filled.EditNote

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailScreen(
    documentId: String,
    viewModel: DocuScanViewModel,
    onBack: () -> Unit,
    onOpenDirectPdfEditor: (Int) -> Unit = {},
    onOpenAiStudio: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val doc by viewModel.documentRepository.observeDocumentById(documentId)
        .collectAsStateWithLifecycle(initialValue = null)
    val pages by viewModel.documentRepository.observePagesForDocument(documentId)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val unlockedIds by viewModel.unlockedDocIds.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    var showWatermarkDialog by remember { mutableStateOf(false) }
    var showSignatureDialog by remember { mutableStateOf(false) }
    var showStampDialog by remember { mutableStateOf(false) }
    var showPasswordManageDialog by remember { mutableStateOf(false) }
    var showCompressDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showInsertPageDialog by remember { mutableStateOf(false) }
    var insertPageAtStart by remember { mutableStateOf(false) }

    var editableOcrText by remember(doc?.ocrText) { mutableStateOf(doc?.ocrText ?: "") }

    // Android Text-To-Speech (Read Aloud) Engine
    var isSpeaking by remember { mutableStateOf(false) }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = java.util.Locale.getDefault()
            }
        }
        ttsEngine = engine
        onDispose {
            runCatching {
                engine?.stop()
                engine?.shutdown()
            }
        }
    }

    fun toggleReadAloud() {
        val engine = ttsEngine ?: return
        if (isSpeaking) {
            engine.stop()
            isSpeaking = false
            viewModel.showStatus("Stopped voice reader")
        } else {
            val textToRead = editableOcrText.ifBlank {
                doc?.ocrText?.ifBlank { "" } ?: ""
            }
            if (textToRead.isBlank()) {
                viewModel.showStatus("No OCR text yet. Tap 'Scan OCR' first to read aloud.")
                selectedTab = 1
                return
            }
            engine.setSpeechRate(speechRate)
            engine.speak(textToRead.take(3900), TextToSpeech.QUEUE_FLUSH, null, "doc_tts_${doc?.id}")
            isSpeaking = true
            viewModel.showStatus("Reading document aloud (${speechRate}x)...")
        }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        val currentDoc = doc ?: return@rememberLauncherForActivityResult
        if (destUri != null) {
            val ok = ShareExportHelper.copyFileToUri(context, File(currentDoc.pdfFilePath), destUri)
            viewModel.showStatus(if (ok) "PDF exported to device storage" else "Failed to export PDF")
        }
    }

    val saveTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { destUri ->
        if (destUri != null) {
            val ok = ShareExportHelper.writeTextToUri(context, editableOcrText, destUri)
            viewModel.showStatus(if (ok) "TXT exported to device storage" else "Failed to export TXT")
        }
    }

    val insertGalleryPageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val currentDoc = doc ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            viewModel.insertPhotoUriIntoDocument(
                docId = currentDoc.id,
                uri = uri,
                insertAtStart = insertPageAtStart
            )
        }
    }

    val insertCameraPageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        val currentDoc = doc ?: return@rememberLauncherForActivityResult
        if (bitmap != null) {
            viewModel.insertPhotoPageIntoDocument(
                docId = currentDoc.id,
                bitmap = bitmap,
                insertAtStart = insertPageAtStart
            )
        }
    }

    val cameraPermissionForInsertLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            insertCameraPageLauncher.launch(null)
        } else {
            viewModel.showStatus("Camera permission is needed to capture a photo page")
        }
    }

    val currentDoc = doc
    if (currentDoc == null) {
        GlassScreenBackground {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    val isLocked = currentDoc.isPasswordProtected && (currentDoc.id !in unlockedIds)

    GlassScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Frosted Glass Top Bar
            FrostedGlassCard(
                cornerRadius = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentDoc.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentDoc.pageCount}p • ${ShareExportHelper.formatFileSize(currentDoc.fileSizeBytes)} • ${currentDoc.pageSize}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!isLocked) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DynamicRgbChip(
                                text = "Edit PDF",
                                onClick = { onOpenDirectPdfEditor(0) },
                                icon = Icons.Default.EditNote,
                                badgeText = "RGB",
                                testTag = "detail_direct_edit_pdf_button"
                            )
                            IconButton(
                                onClick = {
                                    viewModel.shareDocumentPageAsPicture(currentDoc, 0)
                                },
                                modifier = Modifier.testTag("share_picture_button")
                            ) {
                                Icon(
                                    Icons.Default.Image,
                                    contentDescription = "Share Picture (Status)",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    ShareExportHelper.sharePdfFile(
                                        context = context,
                                        pdfFile = File(currentDoc.pdfFilePath),
                                        title = currentDoc.title
                                    )
                                },
                                modifier = Modifier.testTag("share_pdf_button")
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = "Share PDF",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    savePdfLauncher.launch("${currentDoc.title.replace(" ", "_")}.pdf")
                                },
                                modifier = Modifier.testTag("export_pdf_saf_button")
                            ) {
                                Icon(
                                    Icons.Default.Download,
                                    contentDescription = "Save PDF to Device",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FrostedGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked PDF",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Password Protected PDF",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Enter the password configured for \"${currentDoc.title}\" to view, edit, or export its pages.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = {
                                    passwordInput = it
                                    passwordError = null
                                },
                                label = { Text("Document Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("unlock_pdf_password_input")
                            )
                            if (passwordError != null) {
                                Text(
                                    text = passwordError!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            GlassActionButton(
                                text = "Unlock PDF",
                                icon = Icons.Default.LockOpen,
                                isPrimary = true,
                                height = 46.dp,
                                onClick = {
                                    val ok = viewModel.verifyDocumentPassword(currentDoc, passwordInput)
                                    if (!ok) {
                                        passwordError = "Incorrect password. Please try again."
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("unlock_pdf_submit_button")
                            )
                        }
                    }
                }
            } else {
                GlassTabs(
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    items = listOf(
                        GlassTabItem(
                            label = "PDF & Pages (${pages.size})",
                            icon = Icons.Default.PictureAsPdf,
                            testTag = "detail_tab_pdf"
                        ),
                        GlassTabItem(
                            label = "OCR Text",
                            icon = Icons.Default.TextFields,
                            testTag = "detail_tab_ocr"
                        )
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )

                when (selectedTab) {
                    0 -> PdfPagesViewerTab(
                        doc = currentDoc,
                        pages = pages,
                        viewModel = viewModel,
                        isSpeaking = isSpeaking,
                        onOpenDirectPdfEditor = onOpenDirectPdfEditor,
                        onOpenAiStudio = onOpenAiStudio,
                        onToggleReadAloud = { toggleReadAloud() },
                        onOpenStampDialog = { showStampDialog = true },
                        onOpenWatermarkDialog = { showWatermarkDialog = true },
                        onOpenSignatureDialog = { showSignatureDialog = true },
                        onOpenPasswordDialog = { showPasswordManageDialog = true },
                        onOpenCompressDialog = { showCompressDialog = true },
                        onOpenReminderDialog = { showReminderDialog = true },
                        onOpenInsertPageDialog = { showInsertPageDialog = true }
                    )

                    1 -> OcrTextDetailTab(
                        doc = currentDoc,
                        editableText = editableOcrText,
                        isSpeaking = isSpeaking,
                        speechRate = speechRate,
                        onSpeechRateChange = { newRate ->
                            speechRate = newRate
                            ttsEngine?.setSpeechRate(newRate)
                        },
                        onToggleReadAloud = { toggleReadAloud() },
                        onTextChange = { editableOcrText = it },
                        onRunOcrAllPages = {
                            scope.launch {
                                val settings = viewModel.settings.value
                                val sb = StringBuilder()
                                pages.forEachIndexed { idx, pageEntity ->
                                    val bmp = ImageProcessor.loadBitmapFromPath(pageEntity.processedImagePath)
                                    if (bmp != null) {
                                        val res = OcrAndBarcodeEngine.recognizeText(bmp, settings.defaultOcrScript)
                                        viewModel.documentRepository.updatePageOcr(
                                            docId = currentDoc.id,
                                            page = pageEntity,
                                            ocrText = res.fullText,
                                            blocksJson = OcrAndBarcodeEngine.encodeBlocksToJson(res.blocks)
                                        )
                                        if (res.fullText.isNotBlank()) {
                                            if (sb.isNotEmpty()) sb.append("\n\n")
                                            sb.append("--- Page ${idx + 1} ---\n").append(res.fullText.trim())
                                        }
                                    }
                                }
                                if (sb.isNotEmpty()) {
                                    editableOcrText = sb.toString()
                                }
                                viewModel.showStatus("Completed OCR across ${pages.size} page(s)")
                            }
                        },
                        onSaveText = {
                            scope.launch {
                                viewModel.documentRepository.updateDocumentMetadata(
                                    currentDoc.copy(ocrText = editableOcrText)
                                )
                                viewModel.showStatus("Saved updated OCR text")
                            }
                        },
                        onCopyText = {
                            clipboard.setText(AnnotatedString(editableOcrText))
                            viewModel.showStatus("Copied OCR text to clipboard")
                        },
                        onShareTxt = {
                            val txtFile = ShareExportHelper.exportTextToCacheFile(
                                context = context,
                                text = editableOcrText,
                                fileNameWithoutExt = currentDoc.title.replace(" ", "_")
                            )
                            ShareExportHelper.shareTextFile(context, txtFile, currentDoc.title)
                        },
                        onSaveTxtSaf = {
                            saveTxtLauncher.launch("${currentDoc.title.replace(" ", "_")}.txt")
                        },
                        onShareMarkdown = {
                            val md = ShareExportHelper.buildDocumentMarkdown(
                                title = currentDoc.title,
                                category = currentDoc.category,
                                aiSummary = currentDoc.aiSummary,
                                ocrText = editableOcrText,
                                reminderNote = currentDoc.reminderNote
                            )
                            ShareExportHelper.shareMarkdownFile(context, currentDoc.title, md)
                        },
                        onCopyEntity = { kind, entityText ->
                            clipboard.setText(AnnotatedString(entityText))
                            viewModel.showStatus("Copied $kind: \"$entityText\"")
                        }
                    )
                }
            }
        }
    }

    if (showWatermarkDialog) {
        WatermarkAndNumberingDialog(
            initialWatermark = currentDoc.watermarkText,
            onDismiss = { showWatermarkDialog = false },
            onConfirm = { watermark, format, pos ->
                showWatermarkDialog = false
                viewModel.applyWatermarkOrPageNumbers(
                    docId = currentDoc.id,
                    watermarkText = watermark,
                    pageNumberFormat = format,
                    pageNumberPosition = pos
                )
            }
        )
    }

    if (showStampDialog) {
        OfficialStampDialog(
            pageCount = pages.size.coerceAtLeast(1),
            onDismiss = { showStampDialog = false },
            onStampImposed = { stampText, subText, inkColor, targetPageIdx, normX, normY, scale ->
                showStampDialog = false
                viewModel.applyOfficialStampToDocument(
                    docId = currentDoc.id,
                    stampText = stampText,
                    subText = subText,
                    inkColor = inkColor,
                    pageIndex = targetPageIdx,
                    normX = normX,
                    normY = normY,
                    scale = scale
                )
            }
        )
    }

    if (showSignatureDialog) {
        var firstPageBmp by remember { mutableStateOf<Bitmap?>(null) }
        LaunchedEffect(pages) {
            firstPageBmp = pages.firstOrNull()?.let { ImageProcessor.loadBitmapFromPath(it.processedImagePath) }
        }
        SignaturePadDialog(
            onDismiss = { showSignatureDialog = false },
            pagePreviewBitmap = firstPageBmp,
            pageCount = pages.size.coerceAtLeast(1),
            onSignatureImposed = { signatureBmp, targetPageIdx, normX, normY, scale ->
                showSignatureDialog = false
                viewModel.applySignatureToDocument(
                    docId = currentDoc.id,
                    signatureBitmap = signatureBmp,
                    pageIndex = targetPageIdx,
                    normX = normX,
                    normY = normY,
                    scale = scale
                )
            }
        )
    }

    if (showPasswordManageDialog) {
        PasswordManageDialog(
            isCurrentlyProtected = currentDoc.isPasswordProtected,
            onDismiss = { showPasswordManageDialog = false },
            onSavePassword = { newPass ->
                showPasswordManageDialog = false
                viewModel.setDocumentPassword(currentDoc, newPass)
            }
        )
    }

    if (showCompressDialog) {
        CompressPdfDialog(
            currentSizeBytes = currentDoc.fileSizeBytes,
            onDismiss = { showCompressDialog = false },
            onCompress = { quality ->
                showCompressDialog = false
                viewModel.compressDocument(currentDoc.id, quality)
            }
        )
    }

    if (showReminderDialog) {
        ReminderExpiryDialog(
            initialExpiryMillis = currentDoc.expiryDateMillis,
            initialNote = currentDoc.reminderNote,
            onDismiss = { showReminderDialog = false },
            onSave = { millis, note ->
                showReminderDialog = false
                viewModel.updateDocumentReminder(currentDoc, millis, note)
            }
        )
    }

    if (showInsertPageDialog) {
        InsertPageDialog(
            pageCount = pages.size,
            insertAtStart = insertPageAtStart,
            onPositionChange = { insertPageAtStart = it },
            onDismiss = { showInsertPageDialog = false },
            onInsertBlank = {
                showInsertPageDialog = false
                viewModel.insertBlankOrLinedPageIntoDocument(
                    docId = currentDoc.id,
                    isLined = false,
                    insertAtStart = insertPageAtStart
                )
            },
            onInsertLined = {
                showInsertPageDialog = false
                viewModel.insertBlankOrLinedPageIntoDocument(
                    docId = currentDoc.id,
                    isLined = true,
                    insertAtStart = insertPageAtStart
                )
            },
            onCaptureCamera = {
                showInsertPageDialog = false
                val hasCam = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCam) {
                    insertCameraPageLauncher.launch(null)
                } else {
                    cameraPermissionForInsertLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onPickGallery = {
                showInsertPageDialog = false
                insertGalleryPageLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        )
    }
}

@Composable
private fun PdfPagesViewerTab(
    doc: com.example.data.local.ScannedDocumentEntity,
    pages: List<ScannedPageEntity>,
    viewModel: DocuScanViewModel,
    isSpeaking: Boolean,
    onOpenDirectPdfEditor: (Int) -> Unit,
    onOpenAiStudio: () -> Unit,
    onToggleReadAloud: () -> Unit,
    onOpenStampDialog: () -> Unit,
    onOpenWatermarkDialog: () -> Unit,
    onOpenSignatureDialog: () -> Unit,
    onOpenPasswordDialog: () -> Unit,
    onOpenCompressDialog: () -> Unit,
    onOpenReminderDialog: () -> Unit,
    onOpenInsertPageDialog: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHaptics.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var draggingPageIndex by remember { mutableStateOf<Int?>(null) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var isDarkInvertReading by remember { mutableStateOf(false) }

    val nightInvertColorFilter = remember {
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    -0.86f, 0f, 0f, 0f, 240f,
                    0f, -0.86f, 0f, 0f, 244f,
                    0f, 0f, -0.84f, 0f, 249f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    var renderedBitmaps by remember(doc.pdfFilePath, doc.updatedAt, pages.size) {
        mutableStateOf<List<Bitmap>>(emptyList())
    }

    LaunchedEffect(doc.pdfFilePath, doc.updatedAt, pages) {
        val pdfFile = File(doc.pdfFilePath)
        val list = PdfEngine.renderPdfPages(pdfFile, scaleFactor = 1.9f).toMutableList()
        if (list.isEmpty()) {
            for (p in pages) {
                val bmp = ImageProcessor.loadBitmapFromPath(p.processedImagePath)
                if (bmp != null) list.add(bmp)
            }
        }
        renderedBitmaps = list
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal Action Strip with Direct PDF Editor (FREE), Share Picture (Status), Clear Scan, Convert to B&W, Sign, Stamp, etc.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { onOpenDirectPdfEditor(0) },
                label = { Text("Direct PDF Editor (FREE)", fontWeight = FontWeight.Bold) },
                colors = liquidGlassAssistChipColors(),
                border = liquidGlassFilterChipBorder(true),
                leadingIcon = {
                    Icon(
                        Icons.Default.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_direct_pdf_editor_chip")
            )
            AssistChip(
                onClick = onOpenAiStudio,
                label = { Text("AI Studio", fontWeight = FontWeight.SemiBold) },
                colors = liquidGlassAssistChipColors(),
                border = liquidGlassFilterChipBorder(false),
                leadingIcon = {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_ai_studio_chip")
            )
            AssistChip(
                onClick = onOpenInsertPageDialog,
                label = { Text("Insert Page", fontWeight = FontWeight.SemiBold) },
                colors = liquidGlassAssistChipColors(),
                border = liquidGlassFilterChipBorder(false),
                leadingIcon = {
                    Icon(
                        Icons.Default.NoteAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_insert_page_button")
            )
            AssistChip(
                onClick = {
                    haptics.tick()
                    isDarkInvertReading = !isDarkInvertReading
                },
                label = {
                    Text(
                        if (isDarkInvertReading) "Night Read: On" else "Night Read",
                        fontWeight = if (isDarkInvertReading) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = liquidGlassAssistChipColors(),
                border = liquidGlassFilterChipBorder(isDarkInvertReading),
                leadingIcon = {
                    Icon(
                        if (isDarkInvertReading) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = null,
                        tint = if (isDarkInvertReading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_dark_invert_button")
            )
            AssistChip(
                onClick = {
                    val pdfFile = File(doc.pdfFilePath)
                    if (!ShareExportHelper.printPdfFile(context, pdfFile, doc.title)) {
                        viewModel.showStatus("Unable to launch Print dialog for this PDF")
                    }
                },
                label = { Text("Print PDF") },
                colors = liquidGlassAssistChipColors(),
                border = liquidGlassFilterChipBorder(false),
                leadingIcon = {
                    Icon(
                        Icons.Default.Print,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_print_pdf_chip")
            )
            AssistChip(
                onClick = { viewModel.duplicateDocument(doc.id) },
                label = { Text("Duplicate") },
                colors = liquidGlassAssistChipColors(),
                border = liquidGlassFilterChipBorder(false),
                leadingIcon = {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_duplicate_chip")
            )
            AssistChip(
                onClick = { viewModel.shareDocumentPageAsPicture(doc, 0) },
                label = { Text("Share Picture (Status)") },
                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_share_picture_chip")
            )
            AssistChip(
                onClick = { viewModel.convertDocumentFilter(doc.id, ScanFilter.CLEAR) },
                label = { Text("Clear Scan") },
                leadingIcon = { Icon(Icons.Default.Contrast, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_convert_clear_button")
            )
            AssistChip(
                onClick = { viewModel.convertDocumentFilter(doc.id, ScanFilter.BW) },
                label = { Text("Convert to B&W") },
                leadingIcon = { Icon(Icons.Default.Contrast, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_convert_bw_button")
            )
            AssistChip(
                onClick = { viewModel.convertDocumentFilter(doc.id, ScanFilter.MAGIC_COLOR) },
                label = { Text("Magic Color") },
                leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            AssistChip(
                onClick = onOpenSignatureDialog,
                label = { Text("Sign PDF") },
                leadingIcon = { Icon(Icons.Default.Draw, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_sign_button")
            )
            AssistChip(
                onClick = onOpenStampDialog,
                label = { Text("Stamp PDF") },
                leadingIcon = { Icon(Icons.Default.Approval, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_stamp_button")
            )
            AssistChip(
                onClick = onToggleReadAloud,
                label = { Text(if (isSpeaking) "Stop Audio" else "Read Aloud") },
                leadingIcon = {
                    Icon(
                        if (isSpeaking) Icons.Default.StopCircle else Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_read_aloud_button")
            )
            AssistChip(
                onClick = onOpenWatermarkDialog,
                label = { Text("Watermark & #") },
                leadingIcon = { Icon(Icons.Default.FormatListNumbered, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_watermark_button")
            )
            AssistChip(
                onClick = onOpenCompressDialog,
                label = { Text("Compress") },
                leadingIcon = { Icon(Icons.Default.Compress, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_compress_button")
            )
            AssistChip(
                onClick = onOpenPasswordDialog,
                label = { Text(if (doc.isPasswordProtected) "Password (On)" else "Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_password_button")
            )
            AssistChip(
                onClick = { viewModel.exportDocumentAsImages(doc, asPng = false) },
                label = { Text("Export JPG") },
                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_export_jpg_button")
            )
            AssistChip(
                onClick = { viewModel.exportDocumentAsImages(doc, asPng = true) },
                label = { Text("Export PNG") },
                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("doc_export_png_button")
            )
            AssistChip(
                onClick = { viewModel.togglePin(doc) },
                label = { Text(if (doc.isPinned) "Pinned" else "Pin") },
                leadingIcon = {
                    Icon(
                        Icons.Default.BookmarkAdd,
                        contentDescription = null,
                        tint = if (doc.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_pin_button")
            )
            AssistChip(
                onClick = onOpenReminderDialog,
                label = {
                    Text(
                        if (doc.expiryDateMillis > 0L || doc.reminderNote.isNotBlank()) "Reminder (On)" else "Reminder"
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (doc.expiryDateMillis > 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("doc_reminder_button")
            )
        }

        // Compact Drag-to-Reorder Page Strip when document has 2+ pages
        if (pages.size > 1 && renderedBitmaps.isNotEmpty()) {
            FrostedGlassCard(
                cornerRadius = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragIndicator,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Drag any page card sideways to reorder • Tap rotate below to turn 90°",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pages.forEachIndexed { idx, pageEntity ->
                            val thumb = renderedBitmaps.getOrNull(idx)
                            val isDragging = draggingPageIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(56.dp, 74.dp)
                                    .offset {
                                        if (isDragging) {
                                            androidx.compose.ui.unit.IntOffset(dragAccumX.toInt(), -6)
                                        } else {
                                            androidx.compose.ui.unit.IntOffset.Zero
                                        }
                                    }
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (isDragging) 2.5.dp else 1.dp,
                                        color = if (isDragging) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .background(Color.White)
                                    .pointerInput(pages.size, idx) {
                                        val swapThresholdPx = 56.dp.toPx()
                                        detectDragGestures(
                                            onDragStart = {
                                                haptics.heavy()
                                                draggingPageIndex = idx
                                                dragAccumX = 0f
                                            },
                                            onDragEnd = {
                                                val deltaSteps = (dragAccumX / swapThresholdPx).toInt()
                                                if (deltaSteps != 0) {
                                                    val targetIdx = (idx + deltaSteps).coerceIn(0, pages.lastIndex)
                                                    if (targetIdx != idx) {
                                                        scope.launch {
                                                            val reordered = pages.toMutableList()
                                                            val item = reordered.removeAt(idx)
                                                            reordered.add(targetIdx, item)
                                                            viewModel.documentRepository.reorderOrModifyPages(doc.id, reordered)
                                                            haptics.tick()
                                                            viewModel.showStatus("Moved Page ${idx + 1} to position ${targetIdx + 1}")
                                                        }
                                                    }
                                                }
                                                draggingPageIndex = null
                                                dragAccumX = 0f
                                            },
                                            onDragCancel = {
                                                draggingPageIndex = null
                                                dragAccumX = 0f
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragAccumX += dragAmount.x
                                            }
                                        )
                                    }
                                    .testTag("reorder_page_thumb_$idx")
                            ) {
                                if (thumb != null) {
                                    Image(
                                        bitmap = thumb.asImageBitmap(),
                                        contentDescription = "Drag Page ${idx + 1} to reorder",
                                        contentScale = ContentScale.Crop,
                                        colorFilter = if (isDarkInvertReading) nightInvertColorFilter else null,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(bottomEnd = 6.dp),
                                    color = Color(0xCC0F172A),
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                                // Quick one-tap rotate directly on the thumbnail corner
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .background(Color(0xB80F172A), CircleShape)
                                        .clickable {
                                            scope.launch {
                                                haptics.tick()
                                                viewModel.documentRepository.rotateSinglePage(doc.id, pageEntity.id)
                                                viewModel.showStatus("Rotated Page ${idx + 1} 90°")
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.RotateRight,
                                        contentDescription = "Rotate Page ${idx + 1}",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(1f, 3f)
                        if (zoomScale > 1f) {
                            panOffset += pan
                        } else {
                            panOffset = Offset.Zero
                        }
                    }
                },
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(renderedBitmaps) { index, bitmap ->
                val pageEntity = pages.getOrNull(index)
                FrostedGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            translationX = panOffset.x
                            translationY = panOffset.y
                        },
                    cornerRadius = 18.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Page ${index + 1} of ${renderedBitmaps.size}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            if (pageEntity != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Surface(
                                        onClick = { onOpenDirectPdfEditor(index) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.padding(end = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.EditNote,
                                                contentDescription = "Direct Edit Page",
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Edit Page",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            ShareExportHelper.shareBitmapAsJpg(
                                                context = context,
                                                bitmap = bitmap,
                                                fileNameWithoutExt = "${doc.title}_Page_${index + 1}"
                                            )
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Image,
                                            contentDescription = "Share Page as Picture",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (index > 0) {
                                                scope.launch {
                                                    val reordered = pages.toMutableList()
                                                    val item = reordered.removeAt(index)
                                                    reordered.add(index - 1, item)
                                                    viewModel.documentRepository.reorderOrModifyPages(doc.id, reordered)
                                                    viewModel.showStatus("Moved Page ${index + 1} up")
                                                }
                                            }
                                        },
                                        enabled = index > 0
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Page Up")
                                    }
                                    IconButton(
                                        onClick = {
                                            if (index < pages.lastIndex) {
                                                scope.launch {
                                                    val reordered = pages.toMutableList()
                                                    val item = reordered.removeAt(index)
                                                    reordered.add(index + 1, item)
                                                    viewModel.documentRepository.reorderOrModifyPages(doc.id, reordered)
                                                    viewModel.showStatus("Moved Page ${index + 1} down")
                                                }
                                            }
                                        },
                                        enabled = index < pages.lastIndex
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Page Down")
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                viewModel.documentRepository.rotateSinglePage(doc.id, pageEntity.id)
                                                viewModel.showStatus("Rotated Page ${index + 1}")
                                            }
                                        }
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = "Rotate Page 90°")
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                val pageBmp = ImageProcessor.loadBitmapFromPath(pageEntity.processedImagePath)
                                                    ?: bitmap
                                                val res = OcrAndBarcodeEngine.recognizeText(pageBmp, settings.defaultOcrScript)
                                                viewModel.documentRepository.updatePageOcr(
                                                    docId = doc.id,
                                                    page = pageEntity,
                                                    ocrText = res.fullText,
                                                    blocksJson = OcrAndBarcodeEngine.encodeBlocksToJson(res.blocks)
                                                )
                                                viewModel.showStatus("OCR updated for Page ${index + 1}")
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.TextFields, contentDescription = "Run OCR on Page")
                                    }
                                    if (pages.size > 1) {
                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    val remaining = pages.filterIndexed { idx, _ -> idx != index }
                                                    viewModel.documentRepository.reorderOrModifyPages(doc.id, remaining)
                                                    viewModel.showStatus("Removed Page ${index + 1}")
                                                }
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete Page",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Rendered PDF Page ${index + 1}",
                            contentScale = ContentScale.FillWidth,
                            colorFilter = if (isDarkInvertReading) nightInvertColorFilter else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isDarkInvertReading) Color(0xFF151923) else Color.White)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OcrTextDetailTab(
    doc: com.example.data.local.ScannedDocumentEntity,
    editableText: String,
    isSpeaking: Boolean,
    speechRate: Float,
    onSpeechRateChange: (Float) -> Unit,
    onToggleReadAloud: () -> Unit,
    onTextChange: (String) -> Unit,
    onRunOcrAllPages: () -> Unit,
    onSaveText: () -> Unit,
    onCopyText: () -> Unit,
    onCopyEntity: (String, String) -> Unit,
    onShareTxt: () -> Unit,
    onSaveTxtSaf: () -> Unit,
    onShareMarkdown: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeMatchIndex by remember { mutableIntStateOf(0) }

    val matchRanges = remember(editableText, searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2 || editableText.isBlank()) {
            emptyList()
        } else {
            val found = mutableListOf<IntRange>()
            var startIdx = 0
            val lowerText = editableText.lowercase()
            val lowerQ = q.lowercase()
            while (startIdx < lowerText.length) {
                val hit = lowerText.indexOf(lowerQ, startIdx)
                if (hit == -1) break
                found.add(hit until (hit + lowerQ.length))
                startIdx = hit + lowerQ.length
                if (found.size >= 100) break
            }
            found
        }
    }

    LaunchedEffect(searchQuery) {
        activeMatchIndex = 0
    }

    val wordCount = remember(editableText) {
        if (editableText.isBlank()) 0 else editableText.trim().split(Regex("\\s+")).size
    }
    val charCount = remember(editableText) { editableText.length }
    val readingTimeMin = remember(wordCount) { (wordCount / 180f).coerceAtLeast(if (wordCount > 0) 0.5f else 0f) }

    val extractedEntities = remember(editableText) {
        if (editableText.isBlank()) emptyList()
        else {
            val results = mutableListOf<Pair<String, String>>()
            Regex("(?:\\$|€|£|₹|USD|EUR)\\s?\\d{1,3}(?:,\\d{3})*(?:\\.\\d{2})?").findAll(editableText).take(3).forEach {
                results.add("Amount" to it.value.trim())
            }
            Regex("\\b(?:\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}|\\d{4}-\\d{2}-\\d{2})\\b").findAll(editableText).take(2).forEach {
                results.add("Date" to it.value.trim())
            }
            Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}").findAll(editableText).take(2).forEach {
                results.add("Email" to it.value.trim())
            }
            results.distinctBy { it.second }.take(6)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FrostedGlassCard(
            cornerRadius = 20.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassActionButton(
                        text = "Scan OCR",
                        icon = Icons.Default.TextFields,
                        isPrimary = true,
                        height = 40.dp,
                        onClick = onRunOcrAllPages,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ocr_detail_run_button")
                    )
                    GlassActionButton(
                        text = if (isSpeaking) "Stop Voice" else "Read Aloud",
                        icon = if (isSpeaking) Icons.Default.StopCircle else Icons.Default.RecordVoiceOver,
                        isPrimary = isSpeaking,
                        height = 40.dp,
                        onClick = onToggleReadAloud,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ocr_read_aloud_button")
                    )
                    GlassActionButton(
                        text = "Copy",
                        icon = Icons.Default.ContentCopy,
                        height = 40.dp,
                        onClick = onCopyText,
                        modifier = Modifier
                            .weight(0.85f)
                            .testTag("ocr_copy_button")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassActionButton(
                        text = "TXT",
                        icon = Icons.Default.Share,
                        height = 38.dp,
                        onClick = onShareTxt,
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("ocr_share_txt_button")
                    )
                    GlassActionButton(
                        text = "Markdown",
                        icon = Icons.Default.Description,
                        height = 38.dp,
                        onClick = onShareMarkdown,
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("ocr_share_md_button")
                    )
                    GlassActionButton(
                        text = "Save",
                        icon = Icons.Default.Download,
                        height = 38.dp,
                        onClick = onSaveTxtSaf,
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("ocr_export_txt_button")
                    )
                    // Voice Speed Selector Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(0.75f to "0.75x", 1.0f to "1x", 1.25f to "1.25x", 1.5f to "1.5x").forEach { (rate, label) ->
                            val selected = kotlin.math.abs(speechRate - rate) < 0.05f
                            Surface(
                                onClick = { onSpeechRateChange(rate) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Smart Document Insights & Extracted Entities Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = "$wordCount words • $charCount chars • ${if (readingTimeMin < 1f && wordCount > 0) "<1 min" else "${readingTimeMin.toInt()} min"} read",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    extractedEntities.forEach { (kind, value) ->
                        AssistChip(
                            onClick = { onCopyEntity(kind, value) },
                            label = {
                                Text(
                                    text = "$kind: $value",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = kind,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }
                }
            }
        }

        // In-Document OCR Search Bar with Match Count & Highlighted Snippet Preview
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search inside this document...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search OCR") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (matchRanges.isNotEmpty()) {
                            Text(
                                text = "${activeMatchIndex + 1}/${matchRanges.size}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = {
                                    activeMatchIndex = if (activeMatchIndex <= 0) matchRanges.lastIndex else activeMatchIndex - 1
                                }
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Previous Match", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = {
                                    activeMatchIndex = (activeMatchIndex + 1) % matchRanges.size
                                }
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Next Match", modifier = Modifier.size(18.dp))
                            }
                        }
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear Search", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ocr_in_doc_search_input")
        )

        if (searchQuery.trim().length >= 2) {
            if (matchRanges.isEmpty()) {
                Text(
                    text = "No matches found for \"$searchQuery\".",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            } else {
                val range = matchRanges[activeMatchIndex.coerceIn(0, matchRanges.lastIndex)]
                val snippetStart = (range.first - 40).coerceAtLeast(0)
                val snippetEnd = (range.last + 55).coerceAtMost(editableText.length)
                val snippet = editableText.substring(snippetStart, snippetEnd).replace('\n', ' ')
                val relStart = (range.first - snippetStart).coerceIn(0, snippet.length)
                val relEnd = (range.last + 1 - snippetStart).coerceIn(relStart, snippet.length)
                val annotated = buildAnnotatedString {
                    if (snippetStart > 0) append("…")
                    append(snippet.substring(0, relStart))
                    withStyle(
                        SpanStyle(
                            background = Color(0xFFFDE047),
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(snippet.substring(relStart, relEnd))
                    }
                    append(snippet.substring(relEnd))
                    if (snippetEnd < editableText.length) append("…")
                }
                FrostedGlassCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Match ${activeMatchIndex + 1} of ${matchRanges.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = annotated, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        OutlinedTextField(
            value = editableText,
            onValueChange = onTextChange,
            label = {
                Text(
                    "OCR Text (${doc.title})",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            placeholder = {
                Text(
                    "No OCR text extracted yet. Tap 'Scan OCR' above to extract text from all pages.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("ocr_detail_text_input")
        )

        GlassActionButton(
            text = "Save Edited OCR Text",
            icon = Icons.Default.Save,
            isPrimary = true,
            height = 46.dp,
            onClick = onSaveText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .testTag("ocr_save_changes_button")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WatermarkAndNumberingDialog(
    initialWatermark: String,
    onDismiss: () -> Unit,
    onConfirm: (String, PageNumberFormat?, PageNumberPosition) -> Unit
) {
    var watermark by remember { mutableStateOf(initialWatermark) }
    var enablePageNumbers by remember { mutableStateOf(true) }
    var selectedFormat by remember { mutableStateOf(PageNumberFormat.PAGE_X_OF_Y) }
    var selectedPosition by remember { mutableStateOf(PageNumberPosition.BOTTOM_RIGHT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.LiquidGlassDialogShape,
        containerColor = com.example.ui.theme.liquidGlassDialogContainerColor(),
        title = { Text("Watermark & Page Numbers") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = watermark,
                    onValueChange = { watermark = it },
                    label = { Text("Diagonal Watermark Text (leave blank for none)") },
                    placeholder = { Text("CONFIDENTIAL / DRAFT") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Page Number Format", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !enablePageNumbers,
                        onClick = { enablePageNumbers = false },
                        label = { Text("None") }
                    )
                    PageNumberFormat.entries.forEach { fmt ->
                        FilterChip(
                            selected = enablePageNumbers && selectedFormat == fmt,
                            onClick = {
                                enablePageNumbers = true
                                selectedFormat = fmt
                            },
                            label = { Text(fmt.label) }
                        )
                    }
                }
                if (enablePageNumbers) {
                    Text("Position", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PageNumberPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = selectedPosition == pos,
                                onClick = { selectedPosition = pos },
                                label = { Text(pos.label) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        watermark.trim(),
                        if (enablePageNumbers) selectedFormat else null,
                        selectedPosition
                    )
                }
            ) {
                Text("Apply to PDF")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SignaturePadDialog(
    onDismiss: () -> Unit,
    pagePreviewBitmap: Bitmap? = null,
    pageCount: Int = 1,
    initialPageIndex: Int = -1,
    onSignatureImposed: ((signatureBitmap: Bitmap, targetPageIndex: Int, normX: Float, normY: Float, scale: Float) -> Unit)? = null,
    onSignatureCaptured: (Bitmap) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Normalized strokes (x and y in 0f..1f relative to the signature pad box)
    val normStrokes = remember { mutableStateListOf<List<Offset>>() }
    var currentNormStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var importedSignatureBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedInkColor by remember { mutableIntStateOf(AndroidColor.rgb(15, 36, 96)) }
    var savedSignatures by remember { mutableStateOf<List<SavedSignatureItem>>(emptyList()) }
    var savedThumbnails by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }
    var saveToVault by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val items = SignatureVaultManager.listSignatures(context)
        savedSignatures = items
        val thumbs = mutableMapOf<String, Bitmap>()
        items.forEach { item ->
            SignatureVaultManager.loadBitmap(item.file)?.let { thumbs[item.id] = it }
        }
        savedThumbnails = thumbs
    }

    // Interactive Imposition Coordinates on the Document Page (0f..1f)
    var sigNormX by remember { mutableFloatStateOf(0.62f) }
    var sigNormY by remember { mutableFloatStateOf(0.78f) }
    var sigScale by remember { mutableFloatStateOf(0.32f) }
    var targetPageIndex by remember { mutableIntStateOf(initialPageIndex) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = ImageProcessor.loadBitmapFromUri(context, uri, maxDim = 900)
                if (bmp != null) {
                    importedSignatureBitmap = ImageProcessor.makeSignatureTransparentIfWhite(bmp)
                    normStrokes.clear()
                    currentNormStroke = emptyList()
                }
            }
        }
    }

    val hasSignature = normStrokes.isNotEmpty() || importedSignatureBitmap != null

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.LiquidGlassDialogShape,
        containerColor = com.example.ui.theme.liquidGlassDialogContainerColor(),
        title = {
            Text(
                text = "Sign & Impose on Page",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (savedSignatures.isNotEmpty()) {
                    Text(
                        text = "Saved Signatures (tap to reuse):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        savedSignatures.forEach { item ->
                            val thumb = savedThumbnails[item.id]
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (thumb != null) {
                                            importedSignatureBitmap = thumb
                                            normStrokes.clear()
                                            currentNormStroke = emptyList()
                                        }
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    if (thumb != null) {
                                        Image(
                                            bitmap = thumb.asImageBitmap(),
                                            contentDescription = item.label,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(64.dp, 30.dp)
                                        )
                                    } else {
                                        Text(item.label, style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                SignatureVaultManager.deleteSignature(item.file)
                                                savedSignatures = savedSignatures.filterNot { it.id == item.id }
                                            }
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete saved signature",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "1. Draw your signature or import an image:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    importedSignatureBitmap = null
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    currentNormStroke = listOf(
                                        Offset(
                                            (offset.x / w).coerceIn(0f, 1f),
                                            (offset.y / h).coerceIn(0f, 1f)
                                        )
                                    )
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    currentNormStroke = currentNormStroke + Offset(
                                        (change.position.x / w).coerceIn(0f, 1f),
                                        (change.position.y / h).coerceIn(0f, 1f)
                                    )
                                },
                                onDragEnd = {
                                    if (currentNormStroke.size > 1) {
                                        normStrokes.add(currentNormStroke)
                                    }
                                    currentNormStroke = emptyList()
                                }
                            )
                        }
                ) {
                    val importedBmp = importedSignatureBitmap
                    if (importedBmp != null) {
                        Image(
                            bitmap = importedBmp.asImageBitmap(),
                            contentDescription = "Imported Signature",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                        )
                    } else {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            // Subtle signature baseline guide
                            drawLine(
                                color = Color(0xFFCBD5E1),
                                start = Offset(w * 0.08f, h * 0.78f),
                                end = Offset(w * 0.92f, h * 0.78f),
                                strokeWidth = 2f
                            )
                            val allStrokes = normStrokes + listOf(currentNormStroke)
                            for (pts in allStrokes) {
                                if (pts.size > 1) {
                                    val path = Path().apply {
                                        moveTo(pts.first().x * w, pts.first().y * h)
                                        for (i in 1 until pts.size) {
                                            lineTo(pts[i].x * w, pts[i].y * h)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = Color(selectedInkColor),
                                        style = Stroke(width = 6.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            AndroidColor.rgb(15, 36, 96) to "Navy",
                            AndroidColor.BLACK to "Black",
                            AndroidColor.rgb(10, 102, 204) to "Blue",
                            AndroidColor.rgb(180, 24, 24) to "Red"
                        ).forEach { (col, _) ->
                            Surface(
                                shape = CircleShape,
                                color = Color(col),
                                modifier = Modifier
                                    .size(26.dp)
                                    .border(
                                        width = if (selectedInkColor == col) 2.5.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape
                                    ),
                                onClick = { selectedInkColor = col }
                            ) {}
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = {
                                normStrokes.clear()
                                currentNormStroke = emptyList()
                                importedSignatureBitmap = null
                            }
                        ) {
                            Text("Clear")
                        }
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Import")
                        }
                    }
                }

                FilterChip(
                    selected = saveToVault,
                    onClick = { saveToVault = !saveToVault },
                    leadingIcon = {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Save signature locally for reuse") },
                    modifier = Modifier.testTag("signature_save_to_vault_chip")
                )

                // Step 2: Interactive Page Imposition Preview
                Text(
                    text = "2. Where to Impose Signature (Drag on Page):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                // Quick Position Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple("Bottom Right", 0.62f, 0.78f),
                        Triple("Bottom Left", 0.08f, 0.78f),
                        Triple("Bottom Center", 0.35f, 0.78f),
                        Triple("Center", 0.35f, 0.45f),
                        Triple("Top Right", 0.62f, 0.12f)
                    ).forEach { (label, px, py) ->
                        val isPresetSelected = kotlin.math.abs(sigNormX - px) < 0.06f && kotlin.math.abs(sigNormY - py) < 0.06f
                        FilterChip(
                            selected = isPresetSelected,
                            onClick = {
                                sigNormX = px
                                sigNormY = py
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                // Interactive Page Preview Canvas where user drags where the signature is imposed
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFE2E8F0))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        .pointerInput(sigScale) {
                            detectTapGestures { tap ->
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val boxW = w * sigScale
                                val boxH = boxW * 0.4f
                                val maxL = (w - boxW).coerceAtLeast(1f)
                                val maxT = (h - boxH).coerceAtLeast(1f)
                                sigNormX = ((tap.x - boxW / 2f) / maxL).coerceIn(0f, 1f)
                                sigNormY = ((tap.y - boxH / 2f) / maxT).coerceIn(0f, 1f)
                            }
                        }
                        .pointerInput(sigScale) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val boxW = w * sigScale
                                val boxH = boxW * 0.4f
                                val maxL = (w - boxW).coerceAtLeast(1f)
                                val maxT = (h - boxH).coerceAtLeast(1f)
                                sigNormX = ((change.position.x - boxW / 2f) / maxL).coerceIn(0f, 1f)
                                sigNormY = ((change.position.y - boxH / 2f) / maxT).coerceIn(0f, 1f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (pagePreviewBitmap != null) {
                        Image(
                            bitmap = pagePreviewBitmap.asImageBitmap(),
                            contentDescription = "Document Page Imposition Preview",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                        )
                    } else {
                        // Clean simulated document sheet lines when no bitmap is provided
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                        ) {
                            val pw = size.width
                            val ph = size.height
                            for (lineIdx in 1..6) {
                                val ly = ph * (0.12f * lineIdx)
                                drawLine(
                                    color = Color(0xFFE2E8F0),
                                    start = Offset(pw * 0.1f, ly),
                                    end = Offset(pw * (if (lineIdx == 6) 0.55f else 0.9f), ly),
                                    strokeWidth = 4f
                                )
                            }
                        }
                    }

                    // Live Signature Imposition Overlay Box
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val boxW = w * sigScale
                        val boxH = boxW * 0.40f
                        val maxL = (w - boxW).coerceAtLeast(1f)
                        val maxT = (h - boxH).coerceAtLeast(1f)
                        val left = sigNormX.coerceIn(0f, 1f) * maxL
                        val top = sigNormY.coerceIn(0f, 1f) * maxT

                        drawRoundRect(
                            color = LuminousCyan.copy(alpha = 0.22f),
                            topLeft = Offset(left, top),
                            size = Size(boxW, boxH),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRoundRect(
                            color = ElectricTeal,
                            topLeft = Offset(left, top),
                            size = Size(boxW, boxH),
                            cornerRadius = CornerRadius(8f, 8f),
                            style = Stroke(
                                width = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                        )

                        // Render live drawn strokes inside the target imposition box!
                        val allStrokes = normStrokes + listOf(currentNormStroke)
                        for (pts in allStrokes) {
                            if (pts.size > 1) {
                                val path = Path().apply {
                                    moveTo(left + pts.first().x * boxW, top + pts.first().y * boxH)
                                    for (i in 1 until pts.size) {
                                        lineTo(left + pts[i].x * boxW, top + pts[i].y * boxH)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = Color(selectedInkColor),
                                    style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }
                }

                // Signature Size Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Size: ${(sigScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(68.dp)
                    )
                    Slider(
                        value = sigScale,
                        onValueChange = { sigScale = it },
                        valueRange = 0.18f..0.52f,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Target Page Selector if document has multiple pages
                if (pageCount > 1) {
                    Text(
                        text = "Apply to Page:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = targetPageIndex == -1,
                            onClick = { targetPageIndex = -1 },
                            label = { Text("All Pages") }
                        )
                        for (idx in 0 until pageCount) {
                            FilterChip(
                                selected = targetPageIndex == idx,
                                onClick = { targetPageIndex = idx },
                                label = { Text("Page ${idx + 1}") }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalBmp = importedSignatureBitmap ?: run {
                        val outW = 800
                        val outH = 320
                        val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                        val canvas = AndroidCanvas(bmp)
                        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                            color = selectedInkColor
                            style = AndroidPaint.Style.STROKE
                            strokeWidth = 9f
                            strokeCap = AndroidPaint.Cap.ROUND
                            strokeJoin = AndroidPaint.Join.ROUND
                        }
                        for (pts in normStrokes) {
                            for (i in 0 until pts.size - 1) {
                                canvas.drawLine(
                                    pts[i].x * outW,
                                    pts[i].y * outH,
                                    pts[i + 1].x * outW,
                                    pts[i + 1].y * outH,
                                    paint
                                )
                            }
                        }
                        bmp
                    }
                    if (saveToVault) {
                        scope.launch {
                            SignatureVaultManager.saveSignature(context, finalBmp, "Signature")
                        }
                    }
                    if (onSignatureImposed != null) {
                        onSignatureImposed(finalBmp, targetPageIndex, sigNormX, sigNormY, sigScale)
                    } else {
                        onSignatureCaptured(finalBmp)
                    }
                },
                enabled = hasSignature,
                modifier = Modifier.testTag("confirm_impose_signature_button")
            ) {
                Text("Impose Signature")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PasswordManageDialog(
    isCurrentlyProtected: Boolean,
    onDismiss: () -> Unit,
    onSavePassword: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.LiquidGlassDialogShape,
        containerColor = com.example.ui.theme.liquidGlassDialogContainerColor(),
        title = { Text(if (isCurrentlyProtected) "Manage or Remove Password" else "Add PDF Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isCurrentlyProtected) {
                        "Enter a new password to update protection, or leave empty and tap Remove Password."
                    } else {
                        "Set a password required to open, view, or export this PDF inside DocuScan."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSavePassword(password.trim()) }) {
                Text(if (password.isBlank() && isCurrentlyProtected) "Remove Password" else "Save Password")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CompressPdfDialog(
    currentSizeBytes: Long,
    onDismiss: () -> Unit,
    onCompress: (PdfQuality) -> Unit
) {
    var selectedQuality by remember { mutableStateOf(PdfQuality.LOW) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.LiquidGlassDialogShape,
        containerColor = com.example.ui.theme.liquidGlassDialogContainerColor(),
        title = { Text("Compress PDF Size") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Current size: ${ShareExportHelper.formatFileSize(currentSizeBytes)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                PdfQuality.entries.forEach { quality ->
                    FilterChip(
                        selected = selectedQuality == quality,
                        onClick = { selectedQuality = quality },
                        label = { Text("${quality.label} (JPEG ${quality.jpegQuality}%)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCompress(selectedQuality) }) {
                Text("Rebuild & Compress")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficialStampDialog(
    onDismiss: () -> Unit,
    pagePreviewBitmap: Bitmap? = null,
    pageCount: Int = 1,
    initialPageIndex: Int = -1,
    onStampImposed: (stampText: String, subText: String, colorArgb: Int, targetPageIndex: Int, normX: Float, normY: Float, scale: Float) -> Unit
) {
    val todayDate = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    }
    val presets = remember {
        listOf(
            Triple("APPROVED", AndroidColor.rgb(16, 142, 72), "DATE: $todayDate"),
            Triple("PAID", AndroidColor.rgb(14, 116, 204), "PAID ON $todayDate"),
            Triple("CONFIDENTIAL", AndroidColor.rgb(200, 30, 45), "DO NOT DISTRIBUTE"),
            Triple("URGENT", AndroidColor.rgb(217, 70, 15), "PRIORITY ACTION"),
            Triple("FINAL", AndroidColor.rgb(99, 60, 212), "VERIFIED $todayDate"),
            Triple("VOID", AndroidColor.rgb(190, 24, 24), "CANCELLED $todayDate")
        )
    }

    var stampText by remember { mutableStateOf("APPROVED") }
    var subText by remember { mutableStateOf("DATE: $todayDate") }
    var selectedColor by remember { mutableIntStateOf(AndroidColor.rgb(16, 142, 72)) }
    var stampNormX by remember { mutableFloatStateOf(0.58f) }
    var stampNormY by remember { mutableFloatStateOf(0.14f) }
    var stampScale by remember { mutableFloatStateOf(0.36f) }
    var targetPageIndex by remember { mutableIntStateOf(initialPageIndex) }

    val liveStampPreviewBitmap = remember(stampText, subText, selectedColor) {
        ImageProcessor.createOfficialStampBitmap(
            stampText = stampText.ifBlank { "APPROVED" },
            subText = subText,
            inkColor = selectedColor
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.LiquidGlassDialogShape,
        containerColor = com.example.ui.theme.liquidGlassDialogContainerColor(),
        title = {
            Text(
                text = "Official Rubber Stamp Maker",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. Choose Preset or Customize Stamp:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (label, col, defaultSub) ->
                        FilterChip(
                            selected = stampText.equals(label, ignoreCase = true),
                            onClick = {
                                stampText = label
                                selectedColor = col
                                subText = defaultSub
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = stampText,
                    onValueChange = { stampText = it.take(18) },
                    label = { Text("Main Stamp Banner") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = subText,
                    onValueChange = { subText = it.take(28) },
                    label = { Text("Sub-banner (Date / Department)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Ink Color Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ink Color:", style = MaterialTheme.typography.labelMedium)
                    listOf(
                        AndroidColor.rgb(16, 142, 72),
                        AndroidColor.rgb(200, 30, 45),
                        AndroidColor.rgb(14, 116, 204),
                        AndroidColor.rgb(217, 70, 15),
                        AndroidColor.rgb(99, 60, 212)
                    ).forEach { col ->
                        Surface(
                            shape = CircleShape,
                            color = Color(col),
                            modifier = Modifier
                                .size(28.dp)
                                .border(
                                    width = if (selectedColor == col) 2.5.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape
                                ),
                            onClick = { selectedColor = col }
                        ) {}
                    }
                }

                Text(
                    text = "2. Drag Stamp on Page Preview:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFE2E8F0))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        .pointerInput(stampScale) {
                            detectTapGestures { tap ->
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val boxW = w * stampScale
                                val boxH = boxW * 0.42f
                                val maxL = (w - boxW).coerceAtLeast(1f)
                                val maxT = (h - boxH).coerceAtLeast(1f)
                                stampNormX = ((tap.x - boxW / 2f) / maxL).coerceIn(0f, 1f)
                                stampNormY = ((tap.y - boxH / 2f) / maxT).coerceIn(0f, 1f)
                            }
                        }
                        .pointerInput(stampScale) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val boxW = w * stampScale
                                val boxH = boxW * 0.42f
                                val maxL = (w - boxW).coerceAtLeast(1f)
                                val maxT = (h - boxH).coerceAtLeast(1f)
                                stampNormX = ((change.position.x - boxW / 2f) / maxL).coerceIn(0f, 1f)
                                stampNormY = ((change.position.y - boxH / 2f) / maxT).coerceIn(0f, 1f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (pagePreviewBitmap != null) {
                        Image(
                            bitmap = pagePreviewBitmap.asImageBitmap(),
                            contentDescription = "Stamp Imposition Preview",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                        )
                    } else {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                        ) {
                            val pw = size.width
                            val ph = size.height
                            for (lineIdx in 1..6) {
                                val ly = ph * (0.12f * lineIdx)
                                drawLine(
                                    color = Color(0xFFE2E8F0),
                                    start = Offset(pw * 0.1f, ly),
                                    end = Offset(pw * 0.9f, ly),
                                    strokeWidth = 4f
                                )
                            }
                        }
                    }

                    // Live Stamp Preview Box
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    ) {
                        val boxW = maxWidth * stampScale
                        val boxH = boxW * 0.42f
                        val maxL = (maxWidth - boxW).coerceAtLeast(1.dp)
                        val maxT = (maxHeight - boxH).coerceAtLeast(1.dp)
                        Image(
                            bitmap = liveStampPreviewBitmap.asImageBitmap(),
                            contentDescription = "Stamp Preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(width = boxW, height = boxH)
                                .offset(
                                    x = maxL * stampNormX.coerceIn(0f, 1f),
                                    y = maxT * stampNormY.coerceIn(0f, 1f)
                                )
                        )
                    }
                }

                // Size slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Size: ${(stampScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(68.dp)
                    )
                    Slider(
                        value = stampScale,
                        onValueChange = { stampScale = it },
                        valueRange = 0.22f..0.58f,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (pageCount > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = targetPageIndex == -1,
                            onClick = { targetPageIndex = -1 },
                            label = { Text("All Pages") }
                        )
                        for (idx in 0 until pageCount) {
                            FilterChip(
                                selected = targetPageIndex == idx,
                                onClick = { targetPageIndex = idx },
                                label = { Text("Page ${idx + 1}") }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onStampImposed(
                        stampText.ifBlank { "APPROVED" },
                        subText,
                        selectedColor,
                        targetPageIndex,
                        stampNormX,
                        stampNormY,
                        stampScale
                    )
                },
                modifier = Modifier.testTag("confirm_impose_stamp_button")
            ) {
                Text("Stamp PDF")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderExpiryDialog(
    initialExpiryMillis: Long,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (Long, String) -> Unit
) {
    var selectedExpiry by remember { mutableStateOf(initialExpiryMillis) }
    var noteText by remember { mutableStateOf(initialNote) }
    val dayMs = 86_400_000L
    val dateFmt = remember { java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.LiquidGlassDialogShape,
        containerColor = com.example.ui.theme.liquidGlassDialogContainerColor(),
        title = { Text("Expiry & Bill Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (selectedExpiry > 0L) {
                        "Due date: ${dateFmt.format(java.util.Date(selectedExpiry))}"
                    } else {
                        "Pick a due or expiry date for IDs, warranties, or bills."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(7L to "+7d", 30L to "+30d", 90L to "+90d", 365L to "+1 yr").forEach { (days, label) ->
                        val target = remember(days) { System.currentTimeMillis() + days * dayMs }
                        FilterChip(
                            selected = selectedExpiry > 0L && kotlin.math.abs(selectedExpiry - target) < dayMs,
                            onClick = { selectedExpiry = System.currentTimeMillis() + days * dayMs },
                            label = { Text(label) }
                        )
                    }
                    if (selectedExpiry > 0L) {
                        FilterChip(
                            selected = false,
                            onClick = { selectedExpiry = 0L },
                            label = { Text("Clear") }
                        )
                    }
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Short note (e.g. Electricity bill)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reminder_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedExpiry, noteText) },
                modifier = Modifier.testTag("save_reminder_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun InsertPageDialog(
    pageCount: Int,
    insertAtStart: Boolean,
    onPositionChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onInsertBlank: () -> Unit,
    onInsertLined: () -> Unit,
    onCaptureCamera: () -> Unit,
    onPickGallery: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = LiquidGlassDialogShape,
        containerColor = liquidGlassDialogContainerColor(),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.NoteAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Insert Page into PDF", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Add a fresh page to this $pageCount-page PDF and rebuild automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !insertAtStart,
                        onClick = { onPositionChange(false) },
                        label = { Text("Add at End") },
                        modifier = Modifier.weight(1f).testTag("insert_page_end_chip")
                    )
                    FilterChip(
                        selected = insertAtStart,
                        onClick = { onPositionChange(true) },
                        label = { Text("Insert as Page 1") },
                        modifier = Modifier.weight(1f).testTag("insert_page_start_chip")
                    )
                }

                FilledTonalButton(
                    onClick = onInsertBlank,
                    modifier = Modifier.fillMaxWidth().testTag("insert_blank_page_button")
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Blank White Page (A4)")
                }

                FilledTonalButton(
                    onClick = onInsertLined,
                    modifier = Modifier.fillMaxWidth().testTag("insert_lined_page_button")
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lined Notebook Page (A4)")
                }

                Button(
                    onClick = onCaptureCamera,
                    modifier = Modifier.fillMaxWidth().testTag("insert_camera_page_button")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Take Camera Photo")
                }

                OutlinedButton(
                    onClick = onPickGallery,
                    modifier = Modifier.fillMaxWidth().testTag("insert_gallery_page_button")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pick Photo from Gallery")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}



