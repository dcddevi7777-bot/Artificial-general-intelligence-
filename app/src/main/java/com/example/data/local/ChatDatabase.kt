package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val previewText: String = "",
    val messageCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val text: String,
    val isFromUser: Boolean,
    val imagePath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    fun observeSessions(): Flow<List<ChatSessionEntity>>

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC, id ASC")
    fun observeMessages(sessionId: Long): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC, id ASC")
    suspend fun getMessagesForSession(sessionId: Long): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("UPDATE chat_sessions SET title = :title, previewText = :previewText, messageCount = :messageCount, updatedAt = :updatedAt WHERE id = :sessionId")
    suspend fun updateSessionMetadata(
        sessionId: Long,
        title: String,
        previewText: String,
        messageCount: Int,
        updatedAt: Long
    )

    @Query("SELECT * FROM chat_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: Long): ChatSessionEntity?

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("DELETE FROM chat_sessions")
    suspend fun deleteAllSessions()
}

@Database(
    entities = [ChatSessionEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_nexus_x_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class ChatHistoryRepository(
    private val context: Context,
    private val chatDao: ChatDao
) {
    val sessions: Flow<List<ChatSessionEntity>> = chatDao.observeSessions()

    fun observeMessages(sessionId: Long): Flow<List<ChatMessageEntity>> =
        chatDao.observeMessages(sessionId)

    suspend fun getMessages(sessionId: Long): List<ChatMessageEntity> =
        chatDao.getMessagesForSession(sessionId)

    suspend fun createSession(title: String): Long =
        chatDao.insertSession(ChatSessionEntity(title = title))

    suspend fun addMessage(
        sessionId: Long,
        text: String,
        isFromUser: Boolean,
        imagePath: String? = null
    ) {
        val now = System.currentTimeMillis()
        chatDao.insertMessage(
            ChatMessageEntity(
                sessionId = sessionId,
                text = text,
                isFromUser = isFromUser,
                imagePath = imagePath,
                timestamp = now
            )
        )
        val existing = chatDao.getSessionById(sessionId)
        val currentMessages = chatDao.getMessagesForSession(sessionId)
        val firstUserText = currentMessages.firstOrNull { it.isFromUser }?.text
        val resolvedTitle = if (existing == null || existing.title == DEFAULT_SESSION_TITLE) {
            firstUserText?.trim()?.take(42)?.ifBlank { DEFAULT_SESSION_TITLE } ?: DEFAULT_SESSION_TITLE
        } else {
            existing.title
        }
        chatDao.updateSessionMetadata(
            sessionId = sessionId,
            title = resolvedTitle,
            previewText = text.replace("\n", " ").trim().take(90),
            messageCount = currentMessages.size,
            updatedAt = now
        )
    }

    suspend fun deleteSession(sessionId: Long) {
        val messages = chatDao.getMessagesForSession(sessionId)
        withContext(Dispatchers.IO) {
            messages.mapNotNull { it.imagePath }.forEach { path ->
                runCatching { File(path).delete() }
            }
        }
        chatDao.deleteSession(sessionId)
    }

    suspend fun clearAllSessions() {
        withContext(Dispatchers.IO) {
            val imageDir = File(context.filesDir, "chat_images")
            if (imageDir.exists()) {
                imageDir.deleteRecursively()
            }
        }
        chatDao.deleteAllSessions()
    }

    suspend fun persistAndDecodeImage(uri: Uri): Pair<String, Bitmap>? = withContext(Dispatchers.IO) {
        try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext null
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOptions)

            val maxDim = 1024
            var sampleSize = 1
            while (boundsOptions.outWidth / sampleSize > maxDim ||
                boundsOptions.outHeight / sampleSize > maxDim
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions)
                ?: return@withContext null

            val imageDir = File(context.filesDir, "chat_images").apply { mkdirs() }
            val destFile = File(imageDir, "img_${System.currentTimeMillis()}.jpg")
            FileOutputStream(destFile).use { out ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 86, out)
            }
            destFile.absolutePath to decoded
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        const val DEFAULT_SESSION_TITLE = "New Conversation"
    }
}
