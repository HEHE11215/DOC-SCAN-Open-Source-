package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.FrostedGlassCard
import com.example.ui.theme.GlassActionButton
import com.example.ui.theme.GlassBadge
import com.example.ui.theme.GlassScreenBackground
import com.example.ui.theme.liquidGlassFilterChipBorder
import com.example.ui.theme.liquidGlassFilterChipColors
import com.example.ui.theme.liquidGlassTextFieldColors
import com.example.ui.viewmodel.DocuScanViewModel
import com.example.utils.ImageProcessor
import com.example.utils.ShareExportHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GeminiAiStudioScreen(
    viewModel: DocuScanViewModel,
    initialDocumentId: String? = null,
    onBack: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val documents by viewModel.allDocuments.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()

    var selectedDocId by remember(initialDocumentId) { mutableStateOf(initialDocumentId) }
    LaunchedEffect(initialDocumentId, documents) {
        if (selectedDocId == null && documents.isNotEmpty()) {
            selectedDocId = documents.first().id
        } else if (initialDocumentId != null && documents.any { it.id == initialDocumentId }) {
            selectedDocId = initialDocumentId
        }
    }
    val activeDoc = documents.firstOrNull { it.id == selectedDocId } ?: documents.firstOrNull()

    var customPrompt by remember {
        mutableStateOf("Analyze this document thoroughly: summarize key clauses, verify any numbers or totals, and highlight action items.")
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = ImageProcessor.loadBitmapFromUri(context, uri, maxDim = 1800)
                if (bmp != null) {
                    viewModel.setAiUploadedBitmap(bmp)
                    viewModel.showStatus("Loaded photo for Gemini Vision")
                }
            }
        }
    }

    GlassScreenBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("ai_studio_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    title = {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "AI Document Studio",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                GlassBadge(text = "GEMINI")
                            }
                            Text(
                                text = "OCR cleanup, vision analysis & deep summaries",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Document & Image Source Selector Card
                val chipColors = liquidGlassFilterChipColors()
                FrostedGlassCard(
                    cornerRadius = 20.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "1. Select Source Document or Upload Photo",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        if (documents.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                documents.take(8).forEach { doc ->
                                    val selected = activeDoc?.id == doc.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedDocId = doc.id },
                                        shape = CircleShape,
                                        colors = chipColors,
                                        border = liquidGlassFilterChipBorder(selected),
                                        label = { Text(doc.title, maxLines = 1) }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassActionButton(
                                text = "Upload Photo",
                                icon = Icons.Default.PhotoLibrary,
                                isPrimary = false,
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_upload_image_button")
                            )

                            if (activeDoc != null) {
                                GlassActionButton(
                                    text = "Use Thumbnail",
                                    icon = Icons.Default.ImageSearch,
                                    isPrimary = false,
                                    onClick = {
                                        scope.launch {
                                            val bmp = ImageProcessor.loadBitmapFromPath(activeDoc.thumbnailPath)
                                            if (bmp != null) {
                                                viewModel.setAiUploadedBitmap(bmp)
                                                viewModel.showStatus("Loaded page image from \"${activeDoc.title}\"")
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (aiState.uploadedBitmap != null) {
                            Image(
                                bitmap = aiState.uploadedBitmap!!.asImageBitmap(),
                                contentDescription = "Uploaded image for Gemini Vision",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }

                // Custom Prompt Input
                OutlinedTextField(
                    value = customPrompt,
                    onValueChange = { customPrompt = it },
                    label = { Text("Prompt / Task Instruction") },
                    shape = RoundedCornerShape(16.dp),
                    colors = liquidGlassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_studio_prompt_input"),
                    minLines = 2,
                    maxLines = 4
                )

                // One-Tap Translate OCR Shortcuts
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quick Translate OCR",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Spanish", "French", "Urdu", "Arabic", "Hindi", "German", "Chinese").forEach { lang ->
                            androidx.compose.material3.AssistChip(
                                onClick = {
                                    val docText = activeDoc?.ocrText?.ifBlank { activeDoc.title } ?: customPrompt
                                    viewModel.runGeneralDocumentTask(
                                        doc = activeDoc,
                                        text = docText,
                                        instruction = "Translate the following document text accurately into $lang, preserving layout and line breaks."
                                    )
                                },
                                label = { Text(lang) },
                                modifier = Modifier.testTag("ai_translate_${lang.lowercase()}")
                            )
                        }
                    }
                }

            // 4 Model Mode Buttons
            Text(
                text = "2. Choose Gemini Model Engine",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassActionButton(
                    text = "Analyze Image & Layout (Vision)",
                    icon = Icons.Default.ImageSearch,
                    isPrimary = true,
                    height = 48.dp,
                    onClick = {
                        scope.launch {
                            val bmp = aiState.uploadedBitmap
                                ?: activeDoc?.thumbnailPath?.let { ImageProcessor.loadBitmapFromPath(it) }
                            if (bmp != null) {
                                viewModel.runImageAnalysisWithArgon(bmp, customPrompt)
                            } else {
                                viewModel.showStatus("Please upload a photo or select a document with a page image first.")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_run_argon_vision_button")
                )

                GlassActionButton(
                    text = "Deep Reasoning & Q&A",
                    icon = Icons.Default.Psychology,
                    isPrimary = false,
                    height = 48.dp,
                    onClick = {
                        scope.launch {
                            val docText = activeDoc?.ocrText?.ifBlank { activeDoc.title } ?: customPrompt
                            val bmp = aiState.uploadedBitmap
                                ?: activeDoc?.thumbnailPath?.let { ImageProcessor.loadBitmapFromPath(it) }
                            viewModel.runHighThinkingQuery(
                                documentText = docText,
                                complexQuery = customPrompt,
                                optionalBitmap = bmp,
                                docToUpdate = activeDoc
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_run_high_thinking_button")
                )

                GlassActionButton(
                    text = "Executive Summary & Rewrite",
                    icon = Icons.Default.Summarize,
                    isPrimary = false,
                    height = 48.dp,
                    onClick = {
                        val docText = activeDoc?.ocrText?.ifBlank { activeDoc.title } ?: customPrompt
                        viewModel.runGeneralDocumentTask(
                            doc = activeDoc,
                            text = docText,
                            instruction = customPrompt
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_run_general_flash_button")
                )

                GlassActionButton(
                    text = "Instant OCR Cleanup & Tags",
                    icon = Icons.Default.Bolt,
                    isPrimary = false,
                    height = 48.dp,
                    onClick = {
                        val docText = activeDoc?.ocrText?.ifBlank { activeDoc.title } ?: customPrompt
                        viewModel.runFastLowLatencyCleanup(
                            text = docText,
                            taskPrompt = "Clean up OCR artifacts, organize into clear sections, and suggest 4 tags."
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_run_fast_lite_button")
                )
            }

            if (aiState.isAnalyzing) {
                FrostedGlassCard(
                    cornerRadius = 20.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                        Column {
                            Text(
                                text = "Running AI Analysis...",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = aiState.activeModelBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (aiState.errorMessage != null) {
                FrostedGlassCard(
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (aiState.outputText.isNotBlank()) {
                FrostedGlassCard(
                    cornerRadius = 20.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                GlassBadge(
                                    text = aiState.activeModelBadge.ifBlank { "AI OUTPUT" }
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(aiState.outputText))
                                        viewModel.showStatus("Copied AI response")
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy AI Output")
                                }
                                IconButton(
                                    onClick = {
                                        ShareExportHelper.sharePlainText(
                                            context = context,
                                            title = "DocuScan AI Analysis",
                                            text = aiState.outputText
                                        )
                                    }
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share AI Output")
                                }
                            }
                        }

                        Text(
                            text = aiState.outputText,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (activeDoc != null) {
                                GlassActionButton(
                                    text = "Save to Notes",
                                    icon = Icons.Default.Summarize,
                                    isPrimary = true,
                                    height = 40.dp,
                                    onClick = {
                                        viewModel.saveAiOutputToDocumentNotes(activeDoc, aiState.outputText)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ai_save_to_notes_button")
                                )
                            }
                            GlassActionButton(
                                text = "Save as PDF",
                                icon = Icons.Default.AutoAwesome,
                                isPrimary = activeDoc == null,
                                height = 40.dp,
                                onClick = {
                                    val baseTitle = activeDoc?.title ?: "AI_Result"
                                    viewModel.createPdfFromTextNote(
                                        title = "${baseTitle}_AI",
                                        bodyText = aiState.outputText,
                                        onCreated = { }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_save_as_pdf_button")
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    }
}
