package com.example.data.repository

import com.example.data.db.ChatDao
import com.example.data.db.ChatMessageEntity
import com.example.data.db.ConversationEntity
import com.example.data.sync.FirestoreSyncManager
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val chatDao: ChatDao,
    private val syncManager: FirestoreSyncManager? = null
) {
    val allConversations: Flow<List<ConversationEntity>> = chatDao.getAllConversations()

    fun getConversationsForUser(userEmail: String): Flow<List<ConversationEntity>> {
        return chatDao.getConversationsForUser(userEmail)
    }

    suspend fun claimUnassigned(userEmail: String) {
        if (userEmail.isNotBlank()) {
            chatDao.claimUnassignedConversations(userEmail)
            chatDao.claimGuestConversations(userEmail)
            // Backup all newly claimed conversations to cloud
            val list = chatDao.getConversationsForUserSync(userEmail)
            for (conv in list) {
                syncManager?.syncConversationToCloud(conv)
            }
        }
    }

    suspend fun restoreFromCloud(userEmail: String): Int {
        return syncManager?.restoreAllFromCloud(userEmail) ?: 0
    }

    fun getMessages(conversationId: Long): Flow<List<ChatMessageEntity>> {
        return chatDao.getMessagesForConversation(conversationId)
    }

    suspend fun getMessagesSync(conversationId: Long): List<ChatMessageEntity> {
        return chatDao.getMessagesForConversationSync(conversationId)
    }

    suspend fun getConversation(id: Long): ConversationEntity? {
        return chatDao.getConversationById(id)
    }

    suspend fun createConversation(title: String, modelUsed: String, userEmail: String = ""): Long {
        val conv = ConversationEntity(
            title = title,
            modelUsed = modelUsed,
            userEmail = userEmail,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val id = chatDao.insertConversation(conv)
        syncManager?.syncConversationToCloud(conv.copy(id = id))
        return id
    }

    suspend fun updateConversationTimestamp(id: Long) {
        chatDao.updateConversationTimestamp(id, System.currentTimeMillis())
        val conv = chatDao.getConversationById(id)
        if (conv != null) {
            syncManager?.syncConversationToCloud(conv)
        }
    }

    suspend fun updateConversationTitle(id: Long, title: String) {
        chatDao.updateConversationTitle(id, title)
        val conv = chatDao.getConversationById(id)
        if (conv != null) {
            syncManager?.syncConversationToCloud(conv)
        }
    }

    suspend fun deleteConversation(id: Long) {
        val conv = chatDao.getConversationById(id)
        if (conv != null && conv.userEmail.isNotBlank()) {
            syncManager?.deleteConversationFromCloud(conv.userEmail, id)
        }
        chatDao.deleteConversationById(id)
    }

    suspend fun deleteAllConversations() {
        chatDao.deleteAllConversations()
    }

    suspend fun saveMessage(message: ChatMessageEntity): Long {
        val id = chatDao.insertMessage(message)
        chatDao.updateConversationTimestamp(message.conversationId, System.currentTimeMillis())
        val conv = chatDao.getConversationById(message.conversationId)
        if (conv != null && conv.userEmail.isNotBlank()) {
            syncManager?.syncMessageToCloud(conv.userEmail, message.copy(id = id))
        }
        return id
    }

    suspend fun updateFeedback(messageId: Long, thumbsUp: Boolean?) {
        chatDao.updateMessageFeedback(messageId, thumbsUp)
    }

    suspend fun deleteConversationsForUser(userEmail: String) {
        if (userEmail.isNotBlank()) {
            chatDao.deleteMessagesForUser(userEmail)
            chatDao.deleteConversationsForUser(userEmail)
        }
    }
}
