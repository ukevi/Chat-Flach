package com.example.data.repository

import com.example.data.db.MemoryDao
import com.example.data.db.MemoryEntity
import com.example.data.sync.FirestoreSyncManager
import com.example.localization.AppStrings
import com.example.localization.ArabicAppStrings
import kotlinx.coroutines.flow.Flow

class MemoryRepository(
    private val memoryDao: MemoryDao,
    private val syncManager: FirestoreSyncManager? = null
) {

    val allMemories: Flow<List<MemoryEntity>> = memoryDao.getAllMemories()
    val activeMemories: Flow<List<MemoryEntity>> = memoryDao.getActiveMemories()

    fun getMemoriesForUser(userEmail: String): Flow<List<MemoryEntity>> {
        return memoryDao.getMemoriesForUser(userEmail)
    }

    fun getActiveMemoriesForUser(userEmail: String): Flow<List<MemoryEntity>> {
        return memoryDao.getActiveMemoriesForUser(userEmail)
    }

    suspend fun claimUnassigned(userEmail: String) {
        if (userEmail.isNotBlank()) {
            memoryDao.claimUnassignedMemories(userEmail)
            memoryDao.claimGuestMemories(userEmail)
            val list = memoryDao.getActiveMemoriesForUserSync(userEmail)
            for (mem in list) {
                syncManager?.syncMemoryToCloud(mem)
            }
        }
    }

    suspend fun getActiveMemoriesSync(userEmail: String = ""): List<MemoryEntity> {
        return if (userEmail.isNotBlank()) {
            memoryDao.getActiveMemoriesForUserSync(userEmail)
        } else {
            memoryDao.getActiveMemoriesSync()
        }
    }

    suspend fun addMemory(
        content: String,
        category: String = "PREFERENCE",
        source: String = "MANUAL",
        userEmail: String = ""
    ): Long {
        val trimmed = content.trim()
        if (trimmed.isBlank()) return -1L

        val existing = memoryDao.findMemoryByContent(trimmed)
        if (existing != null) {
            if (!existing.isEnabled) {
                memoryDao.toggleMemory(existing.id, true)
                syncManager?.syncMemoryToCloud(existing.copy(isEnabled = true))
            }
            return existing.id
        }

        val entity = MemoryEntity(
            content = trimmed,
            category = category,
            source = source,
            isEnabled = true,
            userEmail = userEmail,
            timestamp = System.currentTimeMillis()
        )
        val id = memoryDao.insertMemory(entity)
        syncManager?.syncMemoryToCloud(entity.copy(id = id))
        return id
    }

    suspend fun toggleMemory(id: Long, isEnabled: Boolean) {
        memoryDao.toggleMemory(id, isEnabled)
        val mem = memoryDao.getMemoryById(id)
        if (mem != null) {
            syncManager?.syncMemoryToCloud(mem.copy(isEnabled = isEnabled))
        }
    }

    suspend fun deleteMemory(id: Long) {
        val mem = memoryDao.getMemoryById(id)
        if (mem != null && mem.userEmail.isNotBlank()) {
            syncManager?.deleteMemoryFromCloud(mem.userEmail, id)
        }
        memoryDao.deleteMemoryById(id)
    }

    suspend fun clearAll() {
        memoryDao.deleteAllMemories()
    }

    suspend fun deleteMemoriesForUser(userEmail: String) {
        if (userEmail.isNotBlank()) {
            memoryDao.deleteMemoriesForUser(userEmail)
        }
    }

    suspend fun buildMemoryContext(userEmail: String = ""): String {
        val active = if (userEmail.isNotBlank()) {
            memoryDao.getActiveMemoriesForUserSync(userEmail)
        } else {
            memoryDao.getActiveMemoriesSync()
        }
        if (active.isEmpty()) return ""

        val sb = StringBuilder()
        sb.append("\n\n<USER_PERSISTENT_MEMORY>\n")
        sb.append("You possess long-term persistent memory about this user learned from previous conversations and direct preferences.\n")
        sb.append("Always incorporate these preferences, facts, and context naturally into your answers without needing the user to repeat them:\n")

        for (item in active) {
            val label = when (item.category.uppercase()) {
                "PREFERENCE" -> "تفضيل/Preference"
                "FACT" -> "حقيقة/Fact"
                "INSTRUCTION" -> "تعليمات/Instruction"
                else -> "سياق/Context"
            }
            sb.append("• [$label] ${item.content}\n")
        }
        sb.append("</USER_PERSISTENT_MEMORY>\n")

        return sb.toString()
    }

    /**
     * Inspects user prompt to automatically extract facts or preferences
     * e.g., "تذكر أن اسمي أحمد", "أنا شغال مهندس برمجيات", "أنا أفضل الإجابات المختصرة"
     */
    suspend fun extractAndSaveAutoMemories(
        prompt: String,
        strings: AppStrings = ArabicAppStrings
    ): List<MemoryEntity> {
        val text = prompt.trim()
        val extracted = mutableListOf<MemoryEntity>()

        // 1. Explicit remember patterns (Arabic & English)
        val rememberTriggers = listOf(
            Regex("(?:تذكر|احفظ|خليك فاكر|افتكر)\\s+(?:أن|ان|دائما|دايما)?\\s*(.+)", RegexOption.IGNORE_CASE),
            Regex("(?:remember that|please remember|keep in mind that)\\s+(.+)", RegexOption.IGNORE_CASE)
        )

        for (trigger in rememberTriggers) {
            val match = trigger.find(text)
            if (match != null) {
                val fact = match.groupValues[1].trim().trimEnd('.', '!', '،')
                if (fact.length in 4..120) {
                    val id = addMemory(fact, category = "INSTRUCTION", source = "AUTO")
                    if (id > 0) {
                        extracted.add(MemoryEntity(id = id, content = fact, category = "INSTRUCTION", source = "AUTO"))
                    }
                }
            }
        }

        // 2. Preference patterns
        val preferenceTriggers = listOf(
            Regex("(?:أنا أفضل|افضل|أحب أن|احب ان)\\s+(.+)", RegexOption.IGNORE_CASE),
            Regex("(?:i prefer|i like to have|my preference is)\\s+(.+)", RegexOption.IGNORE_CASE)
        )

        for (trigger in preferenceTriggers) {
            val match = trigger.find(text)
            if (match != null) {
                val pref = match.groupValues[1].trim().trimEnd('.', '!', '،')
                if (pref.length in 5..100) {
                    val formatted = strings.memoryPrefersFormat(pref)
                    val id = addMemory(formatted, category = "PREFERENCE", source = "AUTO")
                    if (id > 0) {
                        extracted.add(MemoryEntity(id = id, content = formatted, category = "PREFERENCE", source = "AUTO"))
                    }
                }
            }
        }

        // 3. Occupation / Identity patterns
        val identityTriggers = listOf(
            Regex("(?:أنا أعمل كـ|انا شغال|أنا مبرمج|أنا مطور|مهنتي هي|وظيفتي)\\s*(.+)", RegexOption.IGNORE_CASE),
            Regex("(?:i work as|my job is|i am a)\\s+(.+)", RegexOption.IGNORE_CASE)
        )

        for (trigger in identityTriggers) {
            val match = trigger.find(text)
            if (match != null) {
                val job = match.groupValues[1].trim().trimEnd('.', '!', '،')
                if (job.length in 4..80) {
                    val formatted = strings.memoryWorksAsFormat(job)
                    val id = addMemory(formatted, category = "FACT", source = "AUTO")
                    if (id > 0) {
                        extracted.add(MemoryEntity(id = id, content = formatted, category = "FACT", source = "AUTO"))
                    }
                }
            }
        }

        return extracted
    }
}
