package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.domain.model.DocumentCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class SavedSignatureItem(
    val id: String,
    val label: String,
    val file: File,
    val createdAt: Long
)

data class StorageUsageStats(
    val pdfBytes: Long = 0L,
    val imagesBytes: Long = 0L,
    val signaturesBytes: Long = 0L,
    val cacheBytes: Long = 0L
) {
    val totalBytes: Long get() = pdfBytes + imagesBytes + signaturesBytes + cacheBytes
}

/**
 * Local persistent vault for reusable handwritten/imported signatures & initials.
 * Files are stored privately in filesDir/signatures/ as transparent PNGs.
 */
object SignatureVaultManager {
    private const val DIR_NAME = "signatures"

    private fun vaultDir(context: Context): File {
        return File(context.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }
    }

    suspend fun listSignatures(context: Context): List<SavedSignatureItem> = withContext(Dispatchers.IO) {
        val dir = vaultDir(context)
        dir.listFiles()
            ?.filter { it.isFile && it.extension.equals("png", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?.mapIndexed { idx, file ->
                val rawName = file.nameWithoutExtension
                val parts = rawName.split("__", limit = 2)
                val label = if (parts.size == 2 && parts[1].isNotBlank()) {
                    parts[1].replace("_", " ")
                } else {
                    "Signature ${idx + 1}"
                }
                SavedSignatureItem(
                    id = file.name,
                    label = label,
                    file = file,
                    createdAt = file.lastModified()
                )
            } ?: emptyList()
    }

    suspend fun saveSignature(
        context: Context,
        bitmap: Bitmap,
        label: String = "Signature"
    ): SavedSignatureItem = withContext(Dispatchers.IO) {
        val dir = vaultDir(context)
        val safeLabel = label.trim().ifBlank { "Signature" }
            .replace(Regex("[^A-Za-z0-9 ]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(20)
            .ifBlank { "Signature" }
        val file = File(dir, "${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}__$safeLabel.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        SavedSignatureItem(
            id = file.name,
            label = safeLabel.replace("_", " "),
            file = file,
            createdAt = file.lastModified()
        )
    }

    suspend fun deleteSignature(file: File): Boolean = withContext(Dispatchers.IO) {
        runCatching { if (file.exists()) file.delete() else false }.getOrDefault(false)
    }

    suspend fun loadBitmap(file: File): Bitmap? = withContext(Dispatchers.IO) {
        runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }
}

/**
 * Heuristic smart document naming & category detector from OCR text.
 */
object SmartDocumentHelper {
    data class Suggestion(
        val title: String,
        val category: DocumentCategory
    )

    fun suggestTitleAndCategory(ocrText: String, fallbackPrefix: String = "Scan"): Suggestion {
        val dateTag = SimpleDateFormat("MMM_d", Locale.getDefault()).format(Date())
        val trimmed = ocrText.trim()
        if (trimmed.length < 8) {
            return Suggestion("${fallbackPrefix}_$dateTag", DocumentCategory.SCAN)
        }

        val lower = trimmed.lowercase(Locale.getDefault())
        val category = when {
            listOf("passport", "driver license", "driver's license", "national id", "identity card", "dob", "date of birth")
                .any { it in lower } -> DocumentCategory.ID_CARD
            listOf("invoice", "receipt", "subtotal", "tax", "total due", "amount paid", "order #", "payment", "change due", "cashier")
                .any { it in lower } -> DocumentCategory.RECEIPT
            listOf("agreement", "contract", "hereby", "terms and conditions", "signed", "signature", "nda", "lease", "clause")
                .any { it in lower } -> DocumentCategory.CONTRACT
            listOf("certificate", "transcript", "university", "diploma", "exam", "chapter", "abstract", "assignment")
                .any { it in lower } -> DocumentCategory.CONTRACT
            else -> DocumentCategory.SCAN
        }

        // Pick first meaningful heading line (skip pure numbers / punctuation)
        val candidateLine = trimmed.lines()
            .map { it.trim() }
            .firstOrNull { line ->
                line.length in 4..48 &&
                    line.count { it.isLetter() } >= 3 &&
                    !line.startsWith("---")
            }

        val cleanHeading = candidateLine
            ?.replace(Regex("[^A-Za-z0-9\\s&-]"), "")
            ?.trim()
            ?.replace(Regex("\\s+"), "_")
            ?.take(26)
            ?.trim('_', '-')

        val prefix = when (category) {
            DocumentCategory.RECEIPT -> "Receipt"
            DocumentCategory.ID_CARD -> "ID_Doc"
            DocumentCategory.CONTRACT -> "Contract"
            else -> fallbackPrefix
        }

        val finalTitle = if (!cleanHeading.isNullOrBlank()) {
            "${cleanHeading}_$dateTag"
        } else {
            "${prefix}_$dateTag"
        }

        return Suggestion(title = finalTitle, category = category)
    }

    fun applyFilenameTemplate(
        template: String,
        title: String,
        category: String = "Scan",
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val date = Date(nowMillis)
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
        val timeStr = SimpleDateFormat("HHmm", Locale.getDefault()).format(date)
        val cleanTitle = title.trim().replace(Regex("[^A-Za-z0-9_\\- ]"), "").replace(Regex("\\s+"), "_").ifBlank { "DocScan" }
        val cleanCat = category.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "Scan" }
        return template
            .replace("{title}", cleanTitle)
            .replace("{category}", cleanCat)
            .replace("{date}", dateStr)
            .replace("{time}", timeStr)
            .trim('_', '-', ' ')
            .ifBlank { "DocScan_$dateStr" }
    }

    fun formatExpiryStatus(expiryDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): Pair<String, Int>? {
        if (expiryDateMillis <= 0L) return null
        val dayMs = 86_400_000L
        val daysLeft = ((expiryDateMillis - nowMillis) / dayMs).toInt()
        val label = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(expiryDateMillis))
        return when {
            daysLeft < 0 -> "Expired $label" to -1
            daysLeft == 0 -> "Due today" to 0
            daysLeft <= 7 -> "Due in ${daysLeft}d" to 1
            else -> "Due $label" to 2
        }
    }

    private fun dirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return dir.listFiles()?.sumOf { dirSize(it) } ?: 0L
    }

    suspend fun computeStorageStats(context: Context): StorageUsageStats = withContext(Dispatchers.IO) {
        val pdfDir = File(context.filesDir, "pdfs")
        val pagesDir = File(context.filesDir, "pages")
        val sigDir = File(context.filesDir, "signatures")
        val otherFiles = context.filesDir.listFiles()
            ?.filter { it.name != "pdfs" && it.name != "pages" && it.name != "signatures" && !it.name.endsWith(".db") }
            ?.sumOf { dirSize(it) } ?: 0L

        val pdfBytes = dirSize(pdfDir) + (context.filesDir.listFiles()?.filter { it.extension.equals("pdf", true) }?.sumOf { it.length() } ?: 0L)
        val imagesBytes = dirSize(pagesDir) + otherFiles
        val sigBytes = dirSize(sigDir)
        val cacheBytes = dirSize(context.cacheDir) + dirSize(context.externalCacheDir)

        StorageUsageStats(
            pdfBytes = pdfBytes,
            imagesBytes = imagesBytes,
            signaturesBytes = sigBytes,
            cacheBytes = cacheBytes
        )
    }

    suspend fun cleanTempCache(context: Context): Long = withContext(Dispatchers.IO) {
        val before = dirSize(context.cacheDir) + dirSize(context.externalCacheDir)
        context.cacheDir?.listFiles()?.forEach { runCatching { it.deleteRecursively() } }
        context.externalCacheDir?.listFiles()?.forEach { runCatching { it.deleteRecursively() } }
        val after = dirSize(context.cacheDir) + dirSize(context.externalCacheDir)
        (before - after).coerceAtLeast(0L)
    }
}
