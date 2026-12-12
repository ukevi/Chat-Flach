package com.example.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val modelUsed: String = "gemini-3.8-flash",
    val userEmail: String = ""
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["conversationId"])]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val conversationId: Long,
    val sender: String, // "user" or "model"
    val text: String,
    val imageUri: String? = null,
    val mediaUri: String? = null,
    val mediaType: String? = null, // "audio", "pdf", "video", "image"
    val mediaName: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false,
    val thumbsUp: Boolean? = null,
    val webSearchSourcesJson: String? = null,
    val webSearchQueriesJson: String? = null,
    val isWebSearchUsed: Boolean = false
)

@Entity(tableName = "ai_memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val category: String = "PREFERENCE", // PREFERENCE, FACT, INSTRUCTION, CONTEXT
    val source: String = "AUTO", // AUTO or MANUAL
    val isEnabled: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
    val userEmail: String = ""
)

