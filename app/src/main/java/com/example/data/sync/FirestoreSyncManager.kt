package com.example.data.sync

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.db.ChatDao
import com.example.data.db.ChatMessageEntity
import com.example.data.db.ConversationEntity
import com.example.data.db.MemoryDao
import com.example.data.db.MemoryEntity
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Cloud persistence manager for Chat Flash via Firebase Firestore.
 * Ensures user conversations, messages, and memories are permanently backed up
 * and automatically restored when logging in, even across app uninstalls or device changes.
 */
class FirestoreSyncManager(
    private val context: Context,
    private val chatDao: ChatDao,
    private val memoryDao: MemoryDao
) {
    private val db: FirebaseFirestore by lazy {
        val dbId = context.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), dbId)
    }

    private fun normalizeUserId(email: String): String {
        return email.trim().lowercase().replace(".", "_").replace("@", "_at_")
    }

    private fun isGuest(email: String): Boolean {
        return email.isBlank() || email.contains("guest", ignoreCase = true)
    }

    suspend fun isAccountRegisteredInCloud(email: String): Boolean {
        val trimmed = email.trim().lowercase()
        if (trimmed.isBlank() || trimmed.contains("guest")) return false
        return withContext(Dispatchers.IO) {
            try {
                val emailHash = normalizeUserId(trimmed)
                val doc = db.collection("registered_emails").document(emailHash).get().await()
                if (doc.exists() && doc.getBoolean("registered") == true) {
                    return@withContext true
                }
                // Check if user has an existing conversations collection
                val convs = db.collection("users").document(emailHash).collection("conversations").limit(1).get().await()
                if (!convs.isEmpty) {
                    markAccountRegisteredInCloud(trimmed)
                    return@withContext true
                }
                false
            } catch (e: Exception) {
                Log.w("FirestoreSyncManager", "Error checking registration in cloud: ${e.message}")
                false
            }
        }
    }

    suspend fun markAccountRegisteredInCloud(email: String) {
        val trimmed = email.trim().lowercase()
        if (trimmed.isBlank() || trimmed.contains("guest")) return
        withContext(Dispatchers.IO) {
            try {
                val emailHash = normalizeUserId(trimmed)
                db.collection("registered_emails")
                    .document(emailHash)
                    .set(mapOf("registered" to true, "email" to trimmed), SetOptions.merge())
                    .await()
            } catch (e: Exception) {
                Log.w("FirestoreSyncManager", "Failed to mark email registered in cloud: ${e.message}")
            }
        }
    }

    /**
     * Uploads a conversation and its messages to Firestore
     */
    suspend fun syncConversationToCloud(conversation: ConversationEntity) {
        if (isGuest(conversation.userEmail)) return
        withContext(Dispatchers.IO) {
            try {
                val userId = normalizeUserId(conversation.userEmail)
                val convDoc = db.collection("users")
                    .document(userId)
                    .collection("conversations")
                    .document(conversation.id.toString())

                val data = hashMapOf(
                    "id" to conversation.id.toString(),
                    "userId" to userId,
                    "userEmail" to conversation.userEmail,
                    "title" to conversation.title,
                    "model" to conversation.modelUsed,
                    "createdAt" to conversation.createdAt,
                    "updatedAt" to conversation.updatedAt
                )
                convDoc.set(data, SetOptions.merge()).await()

                // Also sync its messages
                val messages = chatDao.getMessagesForConversationSync(conversation.id)
                for (msg in messages) {
                    syncMessageToCloud(conversation.userEmail, msg)
                }
            } catch (e: Exception) {
                Log.w("FirestoreSyncManager", "Failed to sync conversation to cloud: ${e.message}")
            }
        }
    }

    suspend fun syncMessageToCloud(userEmail: String, message: ChatMessageEntity) {
        if (isGuest(userEmail)) return
        withContext(Dispatchers.IO) {
            try {
                val userId = normalizeUserId(userEmail)
                val msgDoc = db.collection("users")
                    .document(userId)
                    .collection("conversations")
                    .document(message.conversationId.toString())
                    .collection("messages")
                    .document(message.id.toString())

                val data = hashMapOf<String, Any?>(
                    "id" to message.id.toString(),
                    "conversationId" to message.conversationId.toString(),
                    "sender" to message.sender,
                    "text" to message.text,
                    "timestamp" to message.timestamp,
                    "isError" to message.isError,
                    "isWebSearchUsed" to message.isWebSearchUsed
                )
                message.imageUri?.let { data["imageUri"] = it }
                message.mediaType?.let { data["mediaType"] = it }
                message.mediaName?.let { data["mediaName"] = it }
                message.thumbsUp?.let { data["thumbsUp"] = it }
                message.webSearchSourcesJson?.let { data["webSearchSourcesJson"] = it }
                message.webSearchQueriesJson?.let { data["webSearchQueriesJson"] = it }

                msgDoc.set(data, SetOptions.merge()).await()
            } catch (e: Exception) {
                Log.w("FirestoreSyncManager", "Failed to sync message to cloud: ${e.message}")
            }
        }
    }

    suspend fun syncMemoryToCloud(memory: MemoryEntity) {
        if (isGuest(memory.userEmail)) return
        withContext(Dispatchers.IO) {
            try {
                val userId = normalizeUserId(memory.userEmail)
                val memoryDoc = db.collection("users")
                    .document(userId)
                    .collection("memories")
                    .document(memory.id.toString())

                val data = hashMapOf<String, Any?>(
                    "id" to memory.id.toString(),
                    "userId" to userId,
                    "userEmail" to memory.userEmail,
                    "content" to memory.content,
                    "category" to memory.category,
                    "source" to memory.source,
                    "isEnabled" to memory.isEnabled,
                    "createdAt" to memory.timestamp
                )
                memoryDoc.set(data, SetOptions.merge()).await()
            } catch (e: Exception) {
                Log.w("FirestoreSyncManager", "Failed to sync memory to cloud: ${e.message}")
            }
        }
    }

    suspend fun deleteConversationFromCloud(userEmail: String, conversationId: Long) {
        if (isGuest(userEmail)) return
        withContext(Dispatchers.IO) {
            try {
                val userId = normalizeUserId(userEmail)
                val convDoc = db.collection("users")
                    .document(userId)
                    .collection("conversations")
                    .document(conversationId.toString())

                // Delete messages subcollection
                val msgs = convDoc.collection("messages").get().await()
                for (doc in msgs.documents) {
                    doc.reference.delete().await()
                }
                convDoc.delete().await()
            } catch (e: Exception) {
                Log.w("FirestoreSyncManager", "Failed to delete conversation from cloud: ${e.message}")
            }
        }
    }

    suspend fun deleteMemoryFromCloud(userEmail: String, memoryId: Long) {
        if (isGuest(userEmail)) return
        withContext(Dispatchers.IO) {
            try {
                val userId = normalizeUserId(userEmail)
                db.collection("users")
                    .document(userId)
                    .collection("memories")
                    .document(memoryId.toString())
                    .delete()
                    .await()
            } catch (e: Exception) {
                Log.w("FirestoreSyncManager", "Failed to delete memory from cloud: ${e.message}")
            }
        }
    }

    /**
     * Restores all conversations, messages, and memories from Firestore into Room.
     * Called when a user logs in (e.g. after fresh app install or clearing app data).
     */
    suspend fun restoreAllFromCloud(userEmail: String, defaultTitle: String = "Previous Chat"): Int {
        if (isGuest(userEmail)) return 0
        return withContext(Dispatchers.IO) {
            var restoredCount = 0
            try {
                val userId = normalizeUserId(userEmail)
                val convsSnapshot = db.collection("users")
                    .document(userId)
                    .collection("conversations")
                    .get()
                    .await()

                val localConvs = chatDao.getConversationsForUserSync(userEmail)

                for (doc in convsSnapshot.documents) {
                    val title = doc.getString("title") ?: defaultTitle
                    val model = doc.getString("model") ?: "gemini-3.8-flash"
                    val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                    val updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()

                    var targetLocalId = localConvs.find { it.title == title && Math.abs(it.createdAt - createdAt) < 5000 }?.id

                    if (targetLocalId == null) {
                        val newConv = ConversationEntity(
                            title = title,
                            modelUsed = model,
                            userEmail = userEmail,
                            createdAt = createdAt,
                            updatedAt = updatedAt
                        )
                        targetLocalId = chatDao.insertConversation(newConv)
                        restoredCount++
                    }

                    // Restore messages
                    val msgsSnapshot = doc.reference.collection("messages").get().await()
                    val existingMsgs = chatDao.getMessagesForConversationSync(targetLocalId)

                    for (mDoc in msgsSnapshot.documents) {
                        val sender = mDoc.getString("sender") ?: "user"
                        val text = mDoc.getString("text") ?: ""
                        val timestamp = mDoc.getLong("timestamp") ?: System.currentTimeMillis()
                        val isError = mDoc.getBoolean("isError") ?: false
                        val isWebSearch = mDoc.getBoolean("isWebSearchUsed") ?: false

                        val alreadyExists = existingMsgs.any { it.text == text && it.sender == sender }
                        if (!alreadyExists) {
                            val msgEntity = ChatMessageEntity(
                                conversationId = targetLocalId,
                                sender = sender,
                                text = text,
                                timestamp = timestamp,
                                imageUri = mDoc.getString("imageUri"),
                                mediaType = mDoc.getString("mediaType"),
                                mediaName = mDoc.getString("mediaName"),
                                isError = isError,
                                thumbsUp = mDoc.getBoolean("thumbsUp"),
                                webSearchSourcesJson = mDoc.getString("webSearchSourcesJson"),
                                webSearchQueriesJson = mDoc.getString("webSearchQueriesJson"),
                                isWebSearchUsed = isWebSearch
                            )
                            chatDao.insertMessage(msgEntity)
                        }
                    }
                }

                // Restore memories
                val memoriesSnapshot = db.collection("users")
                    .document(userId)
                    .collection("memories")
                    .get()
                    .await()

                for (memDoc in memoriesSnapshot.documents) {
                    val content = memDoc.getString("content") ?: ""
                    if (content.isNotBlank()) {
                        val existing = memoryDao.findMemoryByContent(content)
                        if (existing == null) {
                            val memEntity = MemoryEntity(
                                content = content,
                                category = memDoc.getString("category") ?: "PREFERENCE",
                                source = memDoc.getString("source") ?: "AUTO",
                                isEnabled = memDoc.getBoolean("isEnabled") ?: true,
                                userEmail = userEmail,
                                timestamp = memDoc.getLong("createdAt") ?: System.currentTimeMillis()
                            )
                            memoryDao.insertMemory(memEntity)
                            restoredCount++
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("FirestoreSyncManager", "Error restoring from cloud: ${e.message}", e)
            }
            restoredCount
        }
    }
}
