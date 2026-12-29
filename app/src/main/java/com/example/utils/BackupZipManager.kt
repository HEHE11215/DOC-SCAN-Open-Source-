package com.example.utils

import android.content.Context
import android.net.Uri
import com.example.data.local.FolderEntity
import com.example.data.local.ScannedDocumentEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class BackupExportResult(
    val documentCount: Int,
    val folderCount: Int
)

data class BackupRestoreResult(
    val foldersRestored: Int,
    val documentsRestored: Int
)

/**
 * Real Library ZIP backup export and restore with metadata.json so folders,
 * document titles, categories, OCR text, tags, and AI summaries restore cleanly.
 */
object BackupZipManager {
    private const val METADATA_ENTRY = "metadata.json"

    suspend fun exportBackupToUri(
        context: Context,
        destUri: Uri,
        folders: List<FolderEntity>,
        documents: List<ScannedDocumentEntity>
    ): BackupExportResult = withContext(Dispatchers.IO) {
        val metaRoot = JSONObject().apply {
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())

            val foldersJson = JSONArray()
            folders.forEach { f ->
                foldersJson.put(
                    JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("colorHex", f.colorHex)
                        put("isLocked", f.isLocked)
                        put("createdAt", f.createdAt)
                        put("updatedAt", f.updatedAt)
                    }
                )
            }
            put("folders", foldersJson)

            val docsJson = JSONArray()
            documents.forEach { d ->
                docsJson.put(
                    JSONObject().apply {
                        put("id", d.id)
                        put("title", d.title)
                        put("category", d.category)
                        put("folderId", d.folderId)
                        put("pdfEntry", "pdfs/${d.id}.pdf")
                        put("thumbEntry", "thumbs/${d.id}.jpg")
                        put("pageCount", d.pageCount)
                        put("fileSizeBytes", d.fileSizeBytes)
                        put("ocrText", d.ocrText)
                        put("aiSummary", d.aiSummary)
                        put("tagsCsv", d.tagsCsv)
                        put("pageSize", d.pageSize)
                        put("quality", d.quality)
                        put("isFavorite", d.isFavorite)
                        put("isPinned", d.isPinned)
                        put("expiryDateMillis", d.expiryDateMillis)
                        put("reminderNote", d.reminderNote)
                        put("isSearchablePdf", d.isSearchablePdf)
                        put("watermarkText", d.watermarkText)
                        put("createdAt", d.createdAt)
                        put("updatedAt", d.updatedAt)
                    }
                )
            }
            put("documents", docsJson)
        }

        val outStream = context.contentResolver.openOutputStream(destUri)
            ?: throw IllegalStateException("Cannot open destination URI for ZIP backup")

        ZipOutputStream(BufferedOutputStream(outStream)).use { zos ->
            // Write metadata.json
            zos.putNextEntry(ZipEntry(METADATA_ENTRY))
            zos.write(metaRoot.toString(2).toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // Write each PDF & thumbnail
            documents.forEach { doc ->
                val pdfFile = File(doc.pdfFilePath)
                if (pdfFile.exists() && pdfFile.isFile) {
                    zos.putNextEntry(ZipEntry("pdfs/${doc.id}.pdf"))
                    FileInputStream(pdfFile).use { it.copyTo(zos) }
                    zos.closeEntry()
                }
                val thumbFile = File(doc.thumbnailPath)
                if (doc.thumbnailPath.isNotBlank() && thumbFile.exists() && thumbFile.isFile) {
                    zos.putNextEntry(ZipEntry("thumbs/${doc.id}.jpg"))
                    FileInputStream(thumbFile).use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }

        BackupExportResult(documentCount = documents.size, folderCount = folders.size)
    }

    suspend fun restoreBackupFromUri(
        context: Context,
        srcUri: Uri,
        onRestoreFolder: suspend (FolderEntity) -> Unit,
        onRestoreDocument: suspend (ScannedDocumentEntity, File?) -> Unit
    ): BackupRestoreResult = withContext(Dispatchers.IO) {
        val tempDir = File(context.cacheDir, "restore_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val inStream = context.contentResolver.openInputStream(srcUri)
                ?: throw IllegalStateException("Cannot open selected backup archive")

            val canonicalTemp = tempDir.canonicalPath + File.separator
            ZipInputStream(BufferedInputStream(inStream)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val outFile = File(tempDir, entry.name)
                        // Zip-Slip path traversal protection
                        if (outFile.canonicalPath.startsWith(canonicalTemp)) {
                            outFile.parentFile?.mkdirs()
                            FileOutputStream(outFile).use { fos -> zis.copyTo(fos) }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            val metaFile = File(tempDir, METADATA_ENTRY)
            if (!metaFile.exists()) {
                throw IllegalStateException("Invalid backup archive: metadata.json not found")
            }

            val root = JSONObject(metaFile.readText(Charsets.UTF_8))
            var folderCount = 0
            val folderIdMap = mutableMapOf<String, String>()

            val foldersArr = root.optJSONArray("folders") ?: JSONArray()
            for (i in 0 until foldersArr.length()) {
                val obj = foldersArr.getJSONObject(i)
                val oldId = obj.optString("id")
                val name = obj.optString("name").trim()
                if (name.isBlank()) continue
                val mappedId = oldId.ifBlank { UUID.randomUUID().toString() }
                folderIdMap[oldId] = mappedId
                onRestoreFolder(
                    FolderEntity(
                        id = mappedId,
                        name = name,
                        colorHex = obj.optString("colorHex", "#007AFF"),
                        isLocked = obj.optBoolean("isLocked", false),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                folderCount++
            }

            val pdfDestDir = File(context.filesDir, "pdfs").apply { if (!exists()) mkdirs() }
            val thumbDestDir = File(context.filesDir, "pages").apply { if (!exists()) mkdirs() }

            var docCount = 0
            val docsArr = root.optJSONArray("documents") ?: JSONArray()
            for (i in 0 until docsArr.length()) {
                val obj = docsArr.getJSONObject(i)
                val pdfEntryPath = obj.optString("pdfEntry")
                val srcPdf = if (pdfEntryPath.isNotBlank()) File(tempDir, pdfEntryPath) else null
                if (srcPdf == null || !srcPdf.exists()) continue

                val newDocId = UUID.randomUUID().toString()
                val destPdf = File(pdfDestDir, "Restored_${newDocId}.pdf")
                srcPdf.copyTo(destPdf, overwrite = true)

                val thumbEntryPath = obj.optString("thumbEntry")
                val srcThumb = if (thumbEntryPath.isNotBlank()) File(tempDir, thumbEntryPath) else null
                val destThumb = if (srcThumb != null && srcThumb.exists()) {
                    File(thumbDestDir, "thumb_${newDocId}.jpg").also { srcThumb.copyTo(it, overwrite = true) }
                } else null

                val oldFolderId = obj.optString("folderId")
                val mappedFolderId = folderIdMap[oldFolderId] ?: ""

                val restoredDoc = ScannedDocumentEntity(
                    id = newDocId,
                    title = obj.optString("title", "Restored Document"),
                    category = obj.optString("category", "Scans"),
                    folderId = mappedFolderId,
                    pdfFilePath = destPdf.absolutePath,
                    thumbnailPath = destThumb?.absolutePath ?: "",
                    pageCount = obj.optInt("pageCount", 1).coerceAtLeast(1),
                    fileSizeBytes = destPdf.length(),
                    ocrText = obj.optString("ocrText", ""),
                    aiSummary = obj.optString("aiSummary", ""),
                    tagsCsv = obj.optString("tagsCsv", ""),
                    pageSize = obj.optString("pageSize", "A4"),
                    quality = obj.optString("quality", "HIGH"),
                    isFavorite = obj.optBoolean("isFavorite", false),
                    isPinned = obj.optBoolean("isPinned", false),
                    expiryDateMillis = obj.optLong("expiryDateMillis", 0L),
                    reminderNote = obj.optString("reminderNote", ""),
                    isSearchablePdf = obj.optBoolean("isSearchablePdf", true),
                    watermarkText = obj.optString("watermarkText", ""),
                    isCloudSynced = false,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = System.currentTimeMillis()
                )

                onRestoreDocument(restoredDoc, destThumb)
                docCount++
            }

            BackupRestoreResult(foldersRestored = folderCount, documentsRestored = docCount)
        } finally {
            runCatching { tempDir.deleteRecursively() }
        }
    }
}
