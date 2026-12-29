package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object ShareExportHelper {

    fun formatFileSize(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format("%.1f KB", kb)
        val mb = kb / 1024.0
        return String.format("%.2f MB", mb)
    }

    fun getUriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String = "Share Document") {
        if (!file.exists()) return
        val uri = getUriForFile(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun sharePdfFile(context: Context, pdfFile: File, title: String = "Share PDF") {
        shareFile(context, pdfFile, "application/pdf", title)
    }

    /**
     * Launches the native Android wireless Print framework dialog for the given PDF file.
     */
    fun printPdfFile(context: Context, pdfFile: File, jobName: String = "DocScan PDF"): Boolean {
        if (!pdfFile.exists()) return false
        return try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
            val safeName = jobName.ifBlank { "DocScan PDF" }
            val adapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$safeName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                        .build()
                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    if (destination == null) {
                        callback?.onWriteFailed("Unable to open print destination")
                        return
                    }
                    try {
                        FileInputStream(pdfFile).use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                val buffer = ByteArray(16 * 1024)
                                var bytesRead: Int
                                while (input.read(buffer).also { bytesRead = it } >= 0) {
                                    if (cancellationSignal?.isCanceled == true) {
                                        callback?.onWriteCancelled()
                                        return
                                    }
                                    output.write(buffer, 0, bytesRead)
                                }
                            }
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message ?: "Print write error")
                    }
                }
            }
            printManager.print(safeName, adapter, PrintAttributes.Builder().build())
            true
        } catch (e: Throwable) {
            android.util.Log.w("ShareExportHelper", "Print failed: ${e.message}")
            false
        }
    }

    fun shareImageFile(context: Context, imageFile: File, title: String = "Share Picture (Status / App)") {
        if (!imageFile.exists()) return
        val mime = if (imageFile.name.endsWith(".png", ignoreCase = true)) "image/png" else "image/jpeg"
        shareFile(context, imageFile, mime, title)
    }

    fun shareBitmapAsJpg(
        context: Context,
        bitmap: android.graphics.Bitmap,
        fileNameWithoutExt: String = "DocScan_Page"
    ) {
        val clean = fileNameWithoutExt.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "DocScan_Page" }
        val outDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val file = File(outDir, "$clean.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 95, out)
        }
        shareImageFile(context, file, "Share Picture to Status / Apps")
    }

    fun shareBitmapAsPng(
        context: Context,
        bitmap: android.graphics.Bitmap,
        fileNameWithoutExt: String = "DocScan_QR"
    ) {
        val clean = fileNameWithoutExt.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "DocScan_QR" }
        val outDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val file = File(outDir, "$clean.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
        shareImageFile(context, file, "Share QR / Image")
    }

    fun shareCsvContent(
        context: Context,
        csvContent: String,
        fileNameWithoutExt: String = "Receipt_Table_Export"
    ) {
        val clean = fileNameWithoutExt.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "Receipt_Table_Export" }
        val file = File(context.cacheDir, "$clean.csv")
        FileOutputStream(file).use { out ->
            out.write(csvContent.toByteArray(Charsets.UTF_8))
        }
        shareFile(context, file, "text/csv", "Export CSV Spreadsheet")
    }

    fun shareTextFile(context: Context, txtFile: File, title: String = "Share Text File") {
        shareFile(context, txtFile, "text/plain", title)
    }

    fun shareMultipleFiles(context: Context, files: List<File>, mimeType: String, chooserTitle: String = "Share Files") {
        val existing = files.filter { it.exists() }
        if (existing.isEmpty()) return
        if (existing.size == 1) {
            shareFile(context, existing.first(), mimeType, chooserTitle)
            return
        }
        val uris = ArrayList(existing.map { getUriForFile(context, it) })
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = mimeType
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun sharePlainText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Share Extracted Text").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun exportTextToCacheFile(context: Context, text: String, fileNameWithoutExt: String): File {
        val clean = fileNameWithoutExt.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "ocr_export" }
        val file = File(context.cacheDir, "$clean.txt")
        FileOutputStream(file).use { out ->
            out.write(text.toByteArray(Charsets.UTF_8))
        }
        return file
    }

    suspend fun createTempTxtFile(context: Context, fileName: String, content: String): File = withContext(Dispatchers.IO) {
        exportTextToCacheFile(context, content, fileName)
    }

    fun buildDocumentMarkdown(
        title: String,
        category: String,
        aiSummary: String,
        ocrText: String,
        reminderNote: String = ""
    ): String = buildString {
        appendLine("# $title")
        appendLine()
        appendLine("- **Category:** $category")
        if (reminderNote.isNotBlank()) {
            appendLine("- **Reminder:** $reminderNote")
        }
        if (aiSummary.isNotBlank()) {
            appendLine()
            appendLine("## Summary & Notes")
            appendLine(aiSummary.trim())
        }
        if (ocrText.isNotBlank()) {
            appendLine()
            appendLine("## Extracted OCR Text")
            appendLine(ocrText.trim())
        }
    }.trim()

    fun shareMarkdownFile(
        context: Context,
        title: String,
        markdownContent: String
    ) {
        val clean = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "DocScan_Notes" }
        val file = File(context.cacheDir, "$clean.md")
        FileOutputStream(file).use { out ->
            out.write(markdownContent.toByteArray(Charsets.UTF_8))
        }
        shareFile(context, file, "text/markdown", "Share Markdown Notes")
    }

    fun copyFileToUri(context: Context, sourceFile: File, destUri: Uri): Boolean {
        return try {
            context.contentResolver.openOutputStream(destUri)?.use { output ->
                FileInputStream(sourceFile).use { input ->
                    input.copyTo(output)
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun copyFileToSafUri(context: Context, sourceFile: File, destUri: Uri): Boolean = withContext(Dispatchers.IO) {
        copyFileToUri(context, sourceFile, destUri)
    }

    fun writeTextToUri(context: Context, text: String, destUri: Uri): Boolean {
        return try {
            context.contentResolver.openOutputStream(destUri)?.use { output ->
                output.write(text.toByteArray(Charsets.UTF_8))
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun writeTextToSafUri(context: Context, text: String, destUri: Uri): Boolean = withContext(Dispatchers.IO) {
        writeTextToUri(context, text, destUri)
    }
}
