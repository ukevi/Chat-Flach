package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM conversations WHERE userEmail = :userEmail OR (:userEmail != '' AND userEmail = '') OR (:userEmail = '' AND (userEmail = '' OR userEmail IS NULL)) ORDER BY updatedAt DESC")
    fun getConversationsForUser(userEmail: String): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE userEmail = :userEmail ORDER BY updatedAt DESC")
    suspend fun getConversationsForUserSync(userEmail: String): List<ConversationEntity>

    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC")
    fun getAllConversations(): Flow<List<ConversationEntity>>

    @Query("UPDATE conversations SET userEmail = :userEmail WHERE userEmail = '' OR userEmail IS NULL")
    suspend fun claimUnassignedConversations(userEmail: String)

    @Query("UPDATE conversations SET userEmail = :userEmail WHERE userEmail = 'guest@chatflash.local'")
    suspend fun claimGuestConversations(userEmail: String)

    @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
    suspend fun getConversationById(id: Long): ConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity): Long

    @Update
    suspend fun updateConversation(conversation: ConversationEntity)

    @Query("UPDATE conversations SET updatedAt = :timestamp WHERE id = :id")
    suspend fun updateConversationTimestamp(id: Long, timestamp: Long)

    @Query("UPDATE conversations SET title = :title WHERE id = :id")
    suspend fun updateConversationTitle(id: Long, title: String)

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun deleteConversationById(id: Long)

    @Query("DELETE FROM conversations")
    suspend fun deleteAllConversations()

    @Query("DELETE FROM chat_messages WHERE conversationId IN (SELECT id FROM conversations WHERE userEmail = :userEmail)")
    suspend fun deleteMessagesForUser(userEmail: String)

    @Query("DELETE FROM conversations WHERE userEmail = :userEmail")
    suspend fun deleteConversationsForUser(userEmail: String)

    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesForConversation(conversationId: Long): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    suspend fun getMessagesForConversationSync(conversationId: Long): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET thumbsUp = :thumbsUp WHERE id = :messageId")
    suspend fun updateMessageFeedback(messageId: Long, thumbsUp: Boolean?)

    @Query("DELETE FROM chat_messages WHERE id = :id")
    suspend fun deleteMessageById(id: Long)
}
