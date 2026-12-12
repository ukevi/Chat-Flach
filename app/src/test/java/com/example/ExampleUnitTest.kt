package com.example

import com.example.data.db.MemoryDao
import com.example.data.db.MemoryEntity
import com.example.data.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testMemoryExtractionAndContext() = runBlocking {
        val memoryStore = mutableListOf<MemoryEntity>()
        var idCounter = 1L

        val fakeDao = object : MemoryDao {
            override fun getAllMemories(): Flow<List<MemoryEntity>> = flowOf(memoryStore)
            override fun getActiveMemories(): Flow<List<MemoryEntity>> = flowOf(memoryStore.filter { it.isEnabled })
            override suspend fun getActiveMemoriesSync(): List<MemoryEntity> = memoryStore.filter { it.isEnabled }
            override suspend fun getMemoryById(id: Long): MemoryEntity? = memoryStore.find { it.id == id }
            override suspend fun findMemoryByContent(content: String): MemoryEntity? =
                memoryStore.find { it.content.equals(content, ignoreCase = true) }
            override suspend fun insertMemory(memory: MemoryEntity): Long {
                val newId = idCounter++
                memoryStore.add(memory.copy(id = newId))
                return newId
            }
            override suspend fun updateMemory(memory: MemoryEntity) {
                val idx = memoryStore.indexOfFirst { it.id == memory.id }
                if (idx != -1) memoryStore[idx] = memory
            }
            override suspend fun toggleMemory(id: Long, isEnabled: Boolean) {
                val idx = memoryStore.indexOfFirst { it.id == id }
                if (idx != -1) memoryStore[idx] = memoryStore[idx].copy(isEnabled = isEnabled)
            }
            override suspend fun deleteMemoryById(id: Long) {
                memoryStore.removeAll { it.id == id }
            }
            override suspend fun deleteAllMemories() {
                memoryStore.clear()
            }
        }

        val repository = MemoryRepository(fakeDao)

        // Test auto extraction from Arabic prompt: "تذكر أن تفضيلي هو استخدام لغة Kotlin"
        val prompt = "تذكر أن تفضيلي هو استخدام لغة Kotlin دائماً"
        val extracted = repository.extractAndSaveAutoMemories(prompt)

        assertTrue(extracted.isNotEmpty())
        assertEquals(1, memoryStore.size)

        // Test context prompt builder
        val context = repository.buildMemoryContext()
        assertTrue(context.contains("<USER_PERSISTENT_MEMORY>"))
        assertTrue(context.contains("Kotlin"))
    }

    @Test
    fun testThemeModeEnum() {
        val dark = com.example.ui.theme.ThemeMode.valueOf("DARK")
        val light = com.example.ui.theme.ThemeMode.valueOf("LIGHT")
        val system = com.example.ui.theme.ThemeMode.valueOf("SYSTEM")

        assertEquals("الوضع الداكن", dark.title)
        assertEquals("الوضع الفاتح", light.title)
        assertEquals("تلقائي (حسب النظام)", system.title)
    }

    @Test
    fun testShareExportTypeEnum() {
        val respOnly = com.example.ui.components.ShareExportType.valueOf("RESPONSE_ONLY")
        val conversation = com.example.ui.components.ShareExportType.valueOf("CONVERSATION")

        assertNotNull(respOnly)
        assertNotNull(conversation)
    }

    @Test
    fun testAttachmentMediaTypeEnum() {
        val image = com.example.util.AttachmentMediaType.IMAGE
        val video = com.example.util.AttachmentMediaType.VIDEO
        val pdf = com.example.util.AttachmentMediaType.PDF
        val audio = com.example.util.AttachmentMediaType.AUDIO

        assertNotNull(image)
        assertNotNull(video)
        assertNotNull(pdf)
        assertNotNull(audio)
    }

    @Test
    fun testAiCreationModeEnum() {
        val imageMode = com.example.ui.components.AiCreationMode.IMAGE
        assertEquals("توليد صورة", imageMode.title)
    }

    @Test
    fun testWebSearchDetection() {
        assertTrue(com.example.util.WebSearchHelper.isSearchQuery("ابحث عن آخر أخبار التكنولوجيا"))
        assertTrue(com.example.util.WebSearchHelper.isSearchQuery("ما هو سعر الذهب اليوم"))
        assertTrue(com.example.util.WebSearchHelper.isSearchQuery("حالة الطقس ودرجات الحرارة"))
        assertTrue(com.example.util.WebSearchHelper.isSearchQuery("search for latest Kotlin news"))
    }

    @Test
    fun testWebSearchGroundingDataSerialization() {
        val page = com.example.data.model.WebPageSource(
            title = "أخبار Google",
            url = "https://news.google.com",
            snippet = "تغطية إخبارية شاملة"
        )
        val data = com.example.data.model.WebSearchGroundingData(
            queries = listOf("أخبار اليوم"),
            sources = listOf(page)
        )
        val json = com.example.util.WebSearchHelper.toJson(data)
        assertNotNull(json)
        val deserialized = com.example.util.WebSearchHelper.fromJson(json)
        assertNotNull(deserialized)
        assertEquals(1, deserialized?.sources?.size)
        assertEquals("أخبار Google", deserialized?.sources?.first()?.title)
        assertEquals("news.google.com", deserialized?.sources?.first()?.domain)
    }

    @Test
    fun testNotificationChannelsConstants() {
        assertEquals("channel_ai_media_v1", com.example.util.NotificationHelper.CHANNEL_AI_MEDIA)
        assertEquals("channel_chat_responses_v1", com.example.util.NotificationHelper.CHANNEL_CHAT_RESPONSES)
        assertEquals("channel_daily_tips_v1", com.example.util.NotificationHelper.CHANNEL_DAILY_TIPS)
    }
}
