package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.data.local.DocumentDao
import com.example.data.local.FolderEntity
import com.example.data.local.ScannedDocumentEntity
import com.example.data.local.ScannedPageEntity
import com.example.data.remote.CloudDocument
import com.example.data.remote.CloudFolder
import com.example.data.remote.CloudSyncRepository
import com.example.domain.model.OcrBlockItem
import com.example.domain.model.PageNumberFormat
import com.example.domain.model.PageNumberPosition
import com.example.domain.model.PdfPageSize
import com.example.domain.model.PdfQuality
import com.example.domain.model.ScanFilter
import com.example.utils.ImageProcessor
import com.example.utils.OcrAndBarcodeEngine
import com.example.utils.PdfEngine
import com.example.utils.PdfPageInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class DraftScannedPage(
    val id: String = UUID.randomUUID().toString(),
    val originalBitmap: Bitmap,
    val croppedBitmap: Bitmap,
    val enhancedBitmap: Bitmap,
    val filter: ScanFilter = ScanFilter.CLEAR,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val rotationDegrees: Int = 0,
    val ocrText: String = "",
    val ocrBlocks: List<OcrBlockItem> = emptyList()
)

class DocumentRepository(
    private val context: Context,
    private val documentDao: DocumentDao,
    private val cloudSyncRepository: CloudSyncRepository
) {
    val allDocuments: Flow<List<ScannedDocumentEntity>> = documentDao.observeAllDocuments()
    val trashedDocuments: Flow<List<ScannedDocumentEntity>> = documentDao.observeTrashedDocuments()
    val allFolders: Flow<List<FolderEntity>> = documentDao.observeAllFolders()

    fun observeDocumentById(docId: String): Flow<ScannedDocumentEntity?> = documentDao.observeDocumentById(docId)
    fun observePagesForDocument(docId: String): Flow<List<ScannedPageEntity>> = documentDao.observePagesForDocument(docId)
    fun observeCloudDocuments(userId: String): Flow<List<CloudDocument>> = cloudSyncRepository.observeDocuments(userId)
    fun observeCloudFolders(userId: String): Flow<List<CloudFolder>> = cloudSyncRepository.observeFolders(userId)

    suspend fun getDocumentById(docId: String): ScannedDocumentEntity? = documentDao.getDocumentById(docId)
    suspend fun getPagesForDocument(docId: String): List<ScannedPageEntity> = documentDao.getPagesForDocument(docId)

    /**
     * Seeds default folders and a sample multi-feature invoice scan on first launch if library is empty.
     */
    suspend fun ensureStarterDataIfEmpty(autoSyncToCloud: Boolean = true) = withContext(Dispatchers.IO) {
        val currentFolders = documentDao.observeAllFolders().first()
        if (currentFolders.isEmpty()) {
            val defaultFolders = listOf(
                FolderEntity(id = "folder_receipts", name = "Receipts & Tax", colorHex = "#0EA5E9"),
                FolderEntity(id = "folder_contracts", name = "Legal & Contracts", colorHex = "#6366F1"),
                FolderEntity(id = "folder_ids", name = "ID & Cards", colorHex = "#10B981")
            )
            defaultFolders.forEach { folder ->
                documentDao.upsertFolder(folder)
                if (autoSyncToCloud) {
                    cloudSyncRepository.upsertFolder(folder.id, folder.name, folder.colorHex)
                }
            }
        }

        val currentDocs = documentDao.observeAllDocuments().first()
        if (currentDocs.isEmpty()) {
            val sampleBmp = ImageProcessor.generateSampleInvoiceBitmap()
            val sampleOcr = """
                APEX CLOUD SYSTEMS INC.
                INVOICE #INV-2026-0842 • DATE: OCT 21, 2026
                Bill To: Horizon Design Studio, 740 Market St, San Francisco, CA
                1. Enterprise OCR & Document Pipeline License (Annual) - $1,200.00
                2. Cloud Vault Multi-Device Encrypted Sync (5 Seats) - $450.00
                3. High-Precision PDF Archival Module - $290.00
                TOTAL DUE (USD): $1,940.00
                Payment Terms: Net 30 • Status: PAID IN FULL
                Authorized Signature: A. Vance, VP Finance
            """.trimIndent()
            val sampleBlocks = OcrAndBarcodeEngine.getExactSampleInvoiceBlocks()
            val draft = DraftScannedPage(
                originalBitmap = sampleBmp,
                croppedBitmap = sampleBmp,
                enhancedBitmap = sampleBmp,
                filter = ScanFilter.CLEAR,
                ocrText = sampleOcr,
                ocrBlocks = sampleBlocks
            )
            saveDraftDocument(
                title = "Apex Cloud Invoice #0842",
                category = "Receipts & Invoices",
                folderId = "folder_receipts",
                pages = listOf(draft),
                pageSize = PdfPageSize.A4,
                quality = PdfQuality.HIGH,
                isSearchable = true,
                aiSummary = "Paid annual invoice #INV-2026-0842 from Apex Cloud Systems Inc. to Horizon Design Studio totaling $1,940.00.",
                tags = listOf("invoice", "paid", "cloud", "tax"),
                syncToCloud = autoSyncToCloud
            )
        }
    }

    /**
     * Saves a multi-page scanned document to internal files, generates a searchable PDF, records in Room,
     * and syncs metadata + OCR + AI summary to Cloud Firestore.
     */
    suspend fun saveDraftDocument(
        existingDocId: String? = null,
        title: String,
        category: String = "Scans",
        folderId: String = "",
        pages: List<DraftScannedPage>,
        pageSize: PdfPageSize = PdfPageSize.A4,
        quality: PdfQuality = PdfQuality.HIGH,
        isSearchable: Boolean = true,
        watermarkText: String = "",
        pageNumberFormat: PageNumberFormat? = null,
        pageNumberPosition: PageNumberPosition = PageNumberPosition.BOTTOM_RIGHT,
        signatureBitmap: Bitmap? = null,
        aiSummary: String = "",
        tags: List<String> = emptyList(),
        password: String = "",
        syncToCloud: Boolean = true
    ): ScannedDocumentEntity = withContext(Dispatchers.IO) {
        val docId = existingDocId ?: "doc_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val now = System.currentTimeMillis()

        val pageEntities = mutableListOf<ScannedPageEntity>()
        val pdfInputs = mutableListOf<PdfPageInput>()

        pages.forEachIndexed { index, draft ->
            val origFile = ImageProcessor.saveBitmapToInternalFile(context, draft.originalBitmap, "${docId}_orig_$index", 90)
            val procFile = ImageProcessor.saveBitmapToInternalFile(context, draft.enhancedBitmap, "${docId}_proc_$index", quality.jpegQuality)

            pageEntities.add(
                ScannedPageEntity(
                    id = draft.id,
                    documentId = docId,
                    pageIndex = index,
                    originalImagePath = origFile.absolutePath,
                    processedImagePath = procFile.absolutePath,
                    filterName = draft.filter.name,
                    brightness = draft.brightness,
                    contrast = draft.contrast,
                    rotationDegrees = draft.rotationDegrees,
                    ocrText = draft.ocrText,
                    ocrBlocksJson = OcrAndBarcodeEngine.encodeBlocksToJson(draft.ocrBlocks),
                    createdAt = now
                )
            )
            pdfInputs.add(
                PdfPageInput(
                    bitmap = draft.enhancedBitmap,
                    ocrBlocks = draft.ocrBlocks,
                    fullOcrText = draft.ocrText
                )
            )
        }

        val pdfFile = PdfEngine.generatePdfFromPages(
            context = context,
            outputFileName = title.ifBlank { "DocuScan_$docId" },
            pages = pdfInputs,
            pageSize = pageSize,
            quality = quality,
            isSearchable = isSearchable,
            watermarkText = watermarkText,
            pageNumberFormat = pageNumberFormat,
            pageNumberPosition = pageNumberPosition,
            signatureBitmap = signatureBitmap
        )

        val combinedOcr = pages.mapIndexedNotNull { idx, p ->
            if (p.ocrText.isBlank()) null else "--- Page ${idx + 1} ---\n${p.ocrText.trim()}"
        }.joinToString("\n\n")

        val passHash = PdfEngine.hashPassword(password)
        val thumbPath = pageEntities.firstOrNull()?.processedImagePath ?: ""

        var synced = false
        if (syncToCloud) {
            val cloudResult = cloudSyncRepository.upsertDocument(
                docId = docId,
                title = title.ifBlank { "Scanned Document" },
                folderId = folderId,
                category = category,
                pageCount = pages.size.coerceAtLeast(1),
                fileSizeBytes = pdfFile.length(),
                ocrText = combinedOcr,
                aiSummary = aiSummary,
                tags = tags,
                isFavorite = false,
                isPasswordProtected = passHash.isNotEmpty(),
                pageSize = pageSize.name
            )
            synced = cloudResult.isSuccess
        }

        val docEntity = ScannedDocumentEntity(
            id = docId,
            title = title.ifBlank { "Scanned Document" },
            category = category,
            folderId = folderId,
            pdfFilePath = pdfFile.absolutePath,
            thumbnailPath = thumbPath,
            pageCount = pages.size.coerceAtLeast(1),
            fileSizeBytes = pdfFile.length(),
            ocrText = combinedOcr,
            aiSummary = aiSummary,
            tagsCsv = tags.joinToString(","),
            pageSize = pageSize.name,
            quality = quality.name,
            isSearchablePdf = isSearchable,
            isFavorite = false,
            isPasswordProtected = passHash.isNotEmpty(),
            passwordHash = passHash,
            watermarkText = watermarkText,
            isCloudSynced = synced,
            createdAt = now,
            updatedAt = now
        )

        documentDao.saveDocumentWithPages(docEntity, pageEntities)
        docEntity
    }

    suspend fun updateDocumentMetadata(
        doc: ScannedDocumentEntity,
        syncToCloud: Boolean = true
    ) = withContext(Dispatchers.IO) {
        val updated = doc.copy(updatedAt = System.currentTimeMillis())
        documentDao.updateDocument(updated)
        if (syncToCloud) {
            val res = cloudSyncRepository.upsertDocument(
                docId = updated.id,
                title = updated.title,
                folderId = updated.folderId,
                category = updated.category,
                pageCount = updated.pageCount,
                fileSizeBytes = updated.fileSizeBytes,
                ocrText = updated.ocrText,
                aiSummary = updated.aiSummary,
                tags = updated.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                isFavorite = updated.isFavorite,
                isPasswordProtected = updated.isPasswordProtected,
                pageSize = updated.pageSize
            )
            if (res.isSuccess && !updated.isCloudSynced) {
                documentDao.updateDocument(updated.copy(isCloudSynced = true))
            }
        }
    }

    /**
     * Rebuilds a document's PDF after page reordering, rotation, deletion, watermarking, signature, or compression.
     */
    suspend fun rebuildDocumentPdf(
        docId: String,
        newTitle: String? = null,
        quality: PdfQuality? = null,
        pageSize: PdfPageSize? = null,
        watermarkText: String? = null,
        pageNumberFormat: PageNumberFormat? = null,
        pageNumberPosition: PageNumberPosition = PageNumberPosition.BOTTOM_RIGHT,
        signatureBitmap: Bitmap? = null,
        signaturePageIndex: Int = -1,
        signatureNormX: Float = 0.65f,
        signatureNormY: Float = 0.80f,
        signatureScale: Float = 0.30f
    ): ScannedDocumentEntity? = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(docId) ?: return@withContext null
        val pages = documentDao.getPagesForDocument(docId).sortedBy { it.pageIndex }.toMutableList()
        if (pages.isEmpty()) return@withContext doc

        val inputs = pages.mapIndexedNotNull { idx, pageEntity ->
            val rawBmp = ImageProcessor.loadBitmapFromPath(pageEntity.processedImagePath) ?: return@mapIndexedNotNull null
            val finalBmp = if (signatureBitmap != null && (signaturePageIndex == -1 || signaturePageIndex == idx)) {
                val signedBmp = ImageProcessor.imposeSignatureOnBitmap(
                    pageBitmap = rawBmp,
                    signatureBitmap = signatureBitmap,
                    normX = signatureNormX,
                    normY = signatureNormY,
                    scale = signatureScale
                )
                val newFile = ImageProcessor.saveBitmapToInternalFile(
                    context = context,
                    bitmap = signedBmp,
                    prefix = "signed_${docId}_p${idx}",
                    quality = 92
                )
                val updatedEntity = pageEntity.copy(processedImagePath = newFile.absolutePath)
                documentDao.upsertPage(updatedEntity)
                pages[idx] = updatedEntity
                signedBmp
            } else {
                rawBmp
            }
            PdfPageInput(
                bitmap = finalBmp,
                ocrBlocks = OcrAndBarcodeEngine.decodeBlocksFromJson(pageEntity.ocrBlocksJson),
                fullOcrText = pageEntity.ocrText
            )
        }
        val targetQuality = quality ?: runCatching { PdfQuality.valueOf(doc.quality) }.getOrDefault(PdfQuality.HIGH)
        val targetPageSize = pageSize ?: runCatching { PdfPageSize.valueOf(doc.pageSize) }.getOrDefault(PdfPageSize.A4)
        val targetTitle = newTitle ?: doc.title
        val targetWatermark = watermarkText ?: doc.watermarkText

        val newPdf = PdfEngine.generatePdfFromPages(
            context = context,
            outputFileName = targetTitle,
            pages = inputs,
            pageSize = targetPageSize,
            quality = targetQuality,
            isSearchable = doc.isSearchablePdf,
            watermarkText = targetWatermark,
            pageNumberFormat = pageNumberFormat,
            pageNumberPosition = pageNumberPosition,
            signatureBitmap = null,
            signaturePageIndex = -1
        )

        val combinedOcr = pages.mapIndexedNotNull { idx, p ->
            if (p.ocrText.isBlank()) null else "--- Page ${idx + 1} ---\n${p.ocrText.trim()}"
        }.joinToString("\n\n")

        val updatedDoc = doc.copy(
            title = targetTitle,
            pdfFilePath = newPdf.absolutePath,
            thumbnailPath = pages.first().processedImagePath,
            pageCount = pages.size,
            fileSizeBytes = newPdf.length(),
            ocrText = combinedOcr,
            quality = targetQuality.name,
            pageSize = targetPageSize.name,
            watermarkText = targetWatermark,
            updatedAt = System.currentTimeMillis()
        )
        updateDocumentMetadata(updatedDoc)
        updatedDoc
    }

    suspend fun reorderOrModifyPages(
        docId: String,
        updatedPages: List<ScannedPageEntity>
    ) = withContext(Dispatchers.IO) {
        val reindexed = updatedPages.mapIndexed { idx, p -> p.copy(pageIndex = idx) }
        documentDao.deletePagesForDocument(docId)
        documentDao.upsertPages(reindexed)
        rebuildDocumentPdf(docId)
    }

    suspend fun rotateSinglePage(docId: String, pageId: String) = withContext(Dispatchers.IO) {
        val page = documentDao.getPageById(pageId) ?: return@withContext
        val bmp = ImageProcessor.loadBitmapFromPath(page.processedImagePath) ?: return@withContext
        val rotatedBmp = ImageProcessor.rotateBitmap(bmp, 90)
        val newFile = ImageProcessor.saveBitmapToInternalFile(context, rotatedBmp, "${docId}_rot_${page.pageIndex}", 92)
        documentDao.upsertPage(
            page.copy(
                processedImagePath = newFile.absolutePath,
                rotationDegrees = (page.rotationDegrees + 90) % 360
            )
        )
        rebuildDocumentPdf(docId)
    }

    suspend fun updatePageOcr(
        docId: String,
        page: ScannedPageEntity,
        ocrText: String,
        blocksJson: String
    ) = withContext(Dispatchers.IO) {
        documentDao.upsertPage(
            page.copy(
                ocrText = ocrText,
                ocrBlocksJson = blocksJson
            )
        )
        rebuildDocumentPdf(docId)
    }

    /**
     * Saves a directly edited page bitmap (with replaced names/text, comments, highlights, or whiteout)
     * back to the document, updates its OCR text, OCR blocks & title, and rebuilds the main PDF file in-place.
     */
    suspend fun saveDirectEditedPage(
        docId: String,
        pageIndex: Int,
        editedBitmap: Bitmap,
        newTitle: String? = null,
        updatedPageOcrText: String? = null,
        updatedBlocks: List<OcrBlockItem>? = null
    ): ScannedDocumentEntity? = withContext(Dispatchers.IO) {
        val pages = documentDao.getPagesForDocument(docId).sortedBy { it.pageIndex }
        val targetPage = pages.getOrNull(pageIndex) ?: pages.firstOrNull() ?: return@withContext null
        val newFile = ImageProcessor.saveBitmapToInternalFile(
            context = context,
            bitmap = editedBitmap,
            prefix = "direct_edit_${docId}_p${targetPage.pageIndex}_${System.currentTimeMillis() % 10000}",
            quality = 96
        )
        val mergedOcr = updatedPageOcrText ?: targetPage.ocrText
        val mergedBlocksJson = if (updatedBlocks != null) {
            OcrAndBarcodeEngine.encodeBlocksToJson(updatedBlocks)
        } else {
            targetPage.ocrBlocksJson
        }
        documentDao.upsertPage(
            targetPage.copy(
                originalImagePath = newFile.absolutePath,
                processedImagePath = newFile.absolutePath,
                ocrText = mergedOcr,
                ocrBlocksJson = mergedBlocksJson
            )
        )
        rebuildDocumentPdf(
            docId = docId,
            newTitle = newTitle?.takeIf { it.isNotBlank() }
        )
    }

    /**
     * Inserts a new page bitmap (blank, lined, camera, or gallery photo) into an existing document
     * at either the beginning (Page 1) or end, then rebuilds the PDF and updates metadata.
     */
    suspend fun insertPageIntoDocument(
        docId: String,
        pageBitmap: Bitmap,
        insertAtStart: Boolean = false
    ): ScannedDocumentEntity? = withContext(Dispatchers.IO) {
        val existingPages = documentDao.getPagesForDocument(docId).sortedBy { it.pageIndex }
        val savedFile = ImageProcessor.saveBitmapToInternalFile(
            context = context,
            bitmap = pageBitmap,
            prefix = "inserted_${docId}_${System.currentTimeMillis() % 100000}",
            quality = 94
        )
        val newPage = ScannedPageEntity(
            id = "page_${UUID.randomUUID().toString().replace("-", "").take(14)}",
            documentId = docId,
            pageIndex = if (insertAtStart) 0 else existingPages.size,
            originalImagePath = savedFile.absolutePath,
            processedImagePath = savedFile.absolutePath,
            filterName = ScanFilter.ORIGINAL.name,
            brightness = 0f,
            contrast = 1f,
            rotationDegrees = 0,
            ocrText = "",
            ocrBlocksJson = "[]",
            createdAt = System.currentTimeMillis()
        )
        val combined = if (insertAtStart) {
            listOf(newPage) + existingPages
        } else {
            existingPages + newPage
        }.mapIndexed { idx, p -> p.copy(pageIndex = idx) }

        documentDao.deletePagesForDocument(docId)
        documentDao.upsertPages(combined)
        rebuildDocumentPdf(docId)
    }

    suspend fun applyFilterToSavedDocument(
        docId: String,
        targetFilter: ScanFilter
    ) = withContext(Dispatchers.IO) {
        val pages = documentDao.getPagesForDocument(docId).sortedBy { it.pageIndex }
        for (page in pages) {
            val baseBmp = ImageProcessor.loadBitmapFromPath(page.originalImagePath)
                ?: ImageProcessor.loadBitmapFromPath(page.processedImagePath)
                ?: continue
            val enhanced = ImageProcessor.applyEnhancement(
                source = baseBmp,
                filter = targetFilter,
                brightness = page.brightness,
                contrast = page.contrast,
                rotationDegrees = page.rotationDegrees
            )
            val newFile = ImageProcessor.saveBitmapToInternalFile(
                context = context,
                bitmap = enhanced,
                prefix = "${docId}_${targetFilter.name.lowercase()}_${page.pageIndex}",
                quality = 92
            )
            documentDao.upsertPage(
                page.copy(
                    processedImagePath = newFile.absolutePath,
                    filterName = targetFilter.name
                )
            )
        }
        rebuildDocumentPdf(docId)
    }

    suspend fun moveToTrash(docId: String) = withContext(Dispatchers.IO) {
        documentDao.moveDocumentToTrash(docId, System.currentTimeMillis())
    }

    suspend fun moveMultipleToTrash(docIds: List<String>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        docIds.forEach { documentDao.moveDocumentToTrash(it, now) }
    }

    suspend fun restoreFromTrash(docId: String) = withContext(Dispatchers.IO) {
        documentDao.restoreDocumentFromTrash(docId, System.currentTimeMillis())
    }

    suspend fun emptyTrash(): Int = withContext(Dispatchers.IO) {
        val trashed = documentDao.getTrashedDocuments()
        trashed.forEach { deleteDocument(it.id) }
        trashed.size
    }

    suspend fun purgeExpiredTrash(retentionDays: Int = 30): Int = withContext(Dispatchers.IO) {
        val cutoff = System.currentTimeMillis() - retentionDays.toLong() * 24L * 60L * 60L * 1000L
        val expired = documentDao.getTrashedDocuments().filter { it.trashedAt in 1..cutoff }
        expired.forEach { deleteDocument(it.id) }
        expired.size
    }

    suspend fun upsertRestoredFolder(folder: FolderEntity) = withContext(Dispatchers.IO) {
        documentDao.upsertFolder(folder)
    }

    suspend fun upsertRestoredDocument(doc: ScannedDocumentEntity, thumbFile: File?) = withContext(Dispatchers.IO) {
        val pageEntities = if (thumbFile != null && thumbFile.exists()) {
            val pages = PdfEngine.renderPdfPages(File(doc.pdfFilePath), scaleFactor = 1.6f)
            if (pages.isNotEmpty()) {
                val pagesDir = File(context.filesDir, "pages").apply { if (!exists()) mkdirs() }
                pages.mapIndexed { idx, bmp ->
                    val imgFile = File(pagesDir, "${doc.id}_restored_p$idx.jpg")
                    java.io.FileOutputStream(imgFile).use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
                    ScannedPageEntity(
                        id = "${doc.id}_p$idx",
                        documentId = doc.id,
                        pageIndex = idx,
                        originalImagePath = imgFile.absolutePath,
                        processedImagePath = imgFile.absolutePath,
                        ocrText = if (idx == 0) doc.ocrText else ""
                    )
                }
            } else {
                listOf(
                    ScannedPageEntity(
                        id = "${doc.id}_p0",
                        documentId = doc.id,
                        pageIndex = 0,
                        originalImagePath = thumbFile.absolutePath,
                        processedImagePath = thumbFile.absolutePath,
                        ocrText = doc.ocrText
                    )
                )
            }
        } else {
            emptyList()
        }
        documentDao.saveDocumentWithPages(doc.copy(pageCount = pageEntities.size.coerceAtLeast(doc.pageCount)), pageEntities)
    }

    suspend fun deleteDocument(docId: String) = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(docId)
        val pages = documentDao.getPagesForDocument(docId)
        pages.forEach {
            runCatching { File(it.originalImagePath).delete() }
            runCatching { File(it.processedImagePath).delete() }
        }
        doc?.let { runCatching { File(it.pdfFilePath).delete() } }
        documentDao.deleteDocumentById(docId)
        cloudSyncRepository.deleteDocument(docId)
    }

    suspend fun deleteMultipleDocuments(docIds: List<String>) = withContext(Dispatchers.IO) {
        docIds.forEach { deleteDocument(it) }
    }

    /**
     * Creates an independent copy of an existing document, including its PDF and page image files.
     */
    suspend fun duplicateDocument(docId: String): ScannedDocumentEntity? = withContext(Dispatchers.IO) {
        val source = documentDao.getDocumentById(docId) ?: return@withContext null
        val sourcePages = documentDao.getPagesForDocument(docId).sortedBy { it.pageIndex }
        val newDocId = "doc_${UUID.randomUUID().toString().take(12)}"
        val now = System.currentTimeMillis()

        val copiedPdfPath = if (source.pdfFilePath.isNotBlank() && File(source.pdfFilePath).exists()) {
            val srcPdf = File(source.pdfFilePath)
            val dstPdf = File(srcPdf.parentFile ?: context.filesDir, "${newDocId}.pdf")
            runCatching { srcPdf.copyTo(dstPdf, overwrite = true).absolutePath }.getOrDefault(source.pdfFilePath)
        } else {
            source.pdfFilePath
        }

        val newPages = sourcePages.mapIndexed { idx, p ->
            val newPageId = "${newDocId}_p${idx}_${UUID.randomUUID().toString().take(4)}"
            val origPath = if (p.originalImagePath.isNotBlank() && File(p.originalImagePath).exists()) {
                val srcFile = File(p.originalImagePath)
                val dstFile = File(srcFile.parentFile ?: context.filesDir, "${newPageId}_orig.jpg")
                runCatching { srcFile.copyTo(dstFile, overwrite = true).absolutePath }.getOrDefault(p.originalImagePath)
            } else {
                p.originalImagePath
            }
            val procPath = if (p.processedImagePath.isNotBlank() && File(p.processedImagePath).exists()) {
                val srcFile = File(p.processedImagePath)
                val dstFile = File(srcFile.parentFile ?: context.filesDir, "${newPageId}_proc.jpg")
                runCatching { srcFile.copyTo(dstFile, overwrite = true).absolutePath }.getOrDefault(p.processedImagePath)
            } else {
                p.processedImagePath
            }
            p.copy(
                id = newPageId,
                documentId = newDocId,
                pageIndex = idx,
                originalImagePath = origPath,
                processedImagePath = procPath,
                createdAt = now
            )
        }

        val newDoc = source.copy(
            id = newDocId,
            title = "${source.title} (Copy)",
            pdfFilePath = copiedPdfPath,
            thumbnailPath = newPages.firstOrNull()?.processedImagePath ?: source.thumbnailPath,
            isFavorite = false,
            isCloudSynced = false,
            isTrashed = false,
            trashedAt = 0L,
            createdAt = now,
            updatedAt = now
        )
        documentDao.saveDocumentWithPages(newDoc, newPages)
        newDoc
    }

    suspend fun createFolder(name: String, colorHex: String = "#2563EB"): FolderEntity = withContext(Dispatchers.IO) {
        val id = "folder_${UUID.randomUUID().toString().take(8)}"
        val folder = FolderEntity(id = id, name = name.trim(), colorHex = colorHex)
        documentDao.upsertFolder(folder)
        cloudSyncRepository.upsertFolder(id, folder.name, folder.colorHex)
        folder
    }

    suspend fun renameFolder(folder: FolderEntity, newName: String) = withContext(Dispatchers.IO) {
        val clean = newName.trim()
        if (clean.isEmpty()) return@withContext
        val now = System.currentTimeMillis()
        documentDao.renameFolder(folder.id, clean, now)
        cloudSyncRepository.upsertFolder(folder.id, clean, folder.colorHex)
    }

    suspend fun setFolderLocked(folder: FolderEntity, isLocked: Boolean) = withContext(Dispatchers.IO) {
        documentDao.setFolderLocked(folder.id, isLocked, System.currentTimeMillis())
    }

    suspend fun setDocumentPinned(docId: String, isPinned: Boolean) = withContext(Dispatchers.IO) {
        documentDao.setDocumentPinned(docId, isPinned, System.currentTimeMillis())
    }

    suspend fun setDocumentsFavorite(docIds: List<String>, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        if (docIds.isEmpty()) return@withContext
        documentDao.setDocumentsFavorite(docIds, isFavorite, System.currentTimeMillis())
    }

    suspend fun deleteFolder(folderId: String) = withContext(Dispatchers.IO) {
        documentDao.clearFolderFromDocuments(folderId)
        documentDao.deleteFolderById(folderId)
        cloudSyncRepository.deleteFolder(folderId)
    }

    /**
     * Pulls any cloud-only documents/folders from Firestore into local Room database so multi-device sync is bidirectional.
     */
    suspend fun syncFromCloudToLocal(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val cloudDocs = cloudSyncRepository.getUserDocuments().getOrThrow()
            var importedCount = 0
            for (cDoc in cloudDocs) {
                val local = documentDao.getDocumentById(cDoc.id)
                if (local == null) {
                    val bmp = ImageProcessor.generateSampleInvoiceBitmap()
                    val draft = DraftScannedPage(
                        originalBitmap = bmp,
                        croppedBitmap = bmp,
                        enhancedBitmap = bmp,
                        ocrText = cDoc.ocrText
                    )
                    saveDraftDocument(
                        existingDocId = cDoc.id,
                        title = cDoc.title,
                        category = cDoc.category,
                        folderId = cDoc.folderId,
                        pages = listOf(draft),
                        pageSize = runCatching { PdfPageSize.valueOf(cDoc.pageSize) }.getOrDefault(PdfPageSize.A4),
                        aiSummary = cDoc.aiSummary,
                        tags = cDoc.tags,
                        syncToCloud = false
                    )
                    importedCount++
                }
            }
            importedCount
        }
    }
}
