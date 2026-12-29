package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: String = "#2563EB",
    val isLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "documents",
    indices = [Index("folderId"), Index("createdAt"), Index("isFavorite")]
)
data class ScannedDocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String = "Scans",
    val folderId: String = "",
    val pdfFilePath: String = "",
    val thumbnailPath: String = "",
    val pageCount: Int = 1,
    val fileSizeBytes: Long = 0L,
    val ocrText: String = "",
    val aiSummary: String = "",
    val tagsCsv: String = "",
    val pageSize: String = "A4",
    val quality: String = "HIGH",
    val isSearchablePdf: Boolean = true,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val expiryDateMillis: Long = 0L,
    val reminderNote: String = "",
    val isPasswordProtected: Boolean = false,
    val passwordHash: String = "",
    val watermarkText: String = "",
    val isCloudSynced: Boolean = false,
    val isTrashed: Boolean = false,
    val trashedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "pages",
    foreignKeys = [
        ForeignKey(
            entity = ScannedDocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("documentId"), Index("pageIndex")]
)
data class ScannedPageEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val pageIndex: Int,
    val originalImagePath: String,
    val processedImagePath: String,
    val filterName: String = "AUTO",
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val rotationDegrees: Int = 0,
    val ocrText: String = "",
    val ocrBlocksJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE isTrashed = 0 ORDER BY isPinned DESC, createdAt DESC")
    fun observeAllDocuments(): Flow<List<ScannedDocumentEntity>>

    @Query("SELECT * FROM documents WHERE isTrashed = 1 ORDER BY trashedAt DESC")
    fun observeTrashedDocuments(): Flow<List<ScannedDocumentEntity>>

    @Query("SELECT * FROM documents WHERE isTrashed = 1")
    suspend fun getTrashedDocuments(): List<ScannedDocumentEntity>

    @Query("UPDATE documents SET isTrashed = 1, trashedAt = :trashedAt, updatedAt = :trashedAt WHERE id = :docId")
    suspend fun moveDocumentToTrash(docId: String, trashedAt: Long)

    @Query("UPDATE documents SET isTrashed = 1, trashedAt = :trashedAt, updatedAt = :trashedAt WHERE id IN (:docIds)")
    suspend fun moveDocumentsToTrash(docIds: List<String>, trashedAt: Long)

    @Query("UPDATE documents SET isTrashed = 0, trashedAt = 0, updatedAt = :now WHERE id = :docId")
    suspend fun restoreDocumentFromTrash(docId: String, now: Long)

    @Query("UPDATE documents SET isFavorite = :isFavorite, updatedAt = :now WHERE id IN (:docIds)")
    suspend fun setDocumentsFavorite(docIds: List<String>, isFavorite: Boolean, now: Long)

    @Query("UPDATE documents SET isPinned = :isPinned, updatedAt = :now WHERE id = :docId")
    suspend fun setDocumentPinned(docId: String, isPinned: Boolean, now: Long)

    @Query("SELECT * FROM documents WHERE id = :docId LIMIT 1")
    fun observeDocumentById(docId: String): Flow<ScannedDocumentEntity?>

    @Query("SELECT * FROM documents WHERE id = :docId LIMIT 1")
    suspend fun getDocumentById(docId: String): ScannedDocumentEntity?

    @Query("SELECT * FROM pages WHERE documentId = :docId ORDER BY pageIndex ASC")
    fun observePagesForDocument(docId: String): Flow<List<ScannedPageEntity>>

    @Query("SELECT * FROM pages WHERE documentId = :docId ORDER BY pageIndex ASC")
    suspend fun getPagesForDocument(docId: String): List<ScannedPageEntity>

    @Query("SELECT * FROM pages WHERE id = :pageId LIMIT 1")
    suspend fun getPageById(pageId: String): ScannedPageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocument(document: ScannedDocumentEntity)

    @Update
    suspend fun updateDocument(document: ScannedDocumentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPages(pages: List<ScannedPageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPage(page: ScannedPageEntity)

    @Query("DELETE FROM pages WHERE id = :pageId")
    suspend fun deletePageById(pageId: String)

    @Query("DELETE FROM pages WHERE documentId = :docId")
    suspend fun deletePagesForDocument(docId: String)

    @Query("DELETE FROM documents WHERE id = :docId")
    suspend fun deleteDocumentById(docId: String)

    @Query("DELETE FROM documents WHERE id IN (:docIds)")
    suspend fun deleteDocumentsByIds(docIds: List<String>)

    @Query("SELECT * FROM folders ORDER BY name ASC")
    fun observeAllFolders(): Flow<List<FolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: FolderEntity)

    @Query("UPDATE folders SET name = :newName, updatedAt = :updatedAt WHERE id = :folderId")
    suspend fun renameFolder(folderId: String, newName: String, updatedAt: Long)

    @Query("UPDATE folders SET isLocked = :isLocked, updatedAt = :updatedAt WHERE id = :folderId")
    suspend fun setFolderLocked(folderId: String, isLocked: Boolean, updatedAt: Long)

    @Query("DELETE FROM folders WHERE id = :folderId")
    suspend fun deleteFolderById(folderId: String)

    @Query("UPDATE documents SET folderId = '' WHERE folderId = :folderId")
    suspend fun clearFolderFromDocuments(folderId: String)

    @Transaction
    suspend fun saveDocumentWithPages(
        document: ScannedDocumentEntity,
        pages: List<ScannedPageEntity>
    ) {
        upsertDocument(document)
        deletePagesForDocument(document.id)
        upsertPages(pages)
    }
}

@Database(
    entities = [ScannedDocumentEntity::class, ScannedPageEntity::class, FolderEntity::class],
    version = 3,
    exportSchema = false
)
abstract class DocuScanDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE documents ADD COLUMN isTrashed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE documents ADD COLUMN trashedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE folders ADD COLUMN isLocked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE documents ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE documents ADD COLUMN expiryDateMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE documents ADD COLUMN reminderNote TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
