package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.ChatMessageEntity
import com.example.data.db.ConversationEntity
import com.example.data.db.MemoryEntity
import com.example.data.model.WebSearchGroundingData
import com.example.data.repository.AuthRepository
import com.example.data.repository.ChatRepository
import com.example.data.repository.GoogleUser
import com.example.data.model.LanguageDialect
import com.example.data.model.LanguageRepository
import com.example.data.repository.MemoryRepository
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalizationManager
import com.example.ui.theme.ThemeMode
import com.example.util.AiMediaEngine
import com.example.util.AttachmentItem
import com.example.util.AttachmentMediaType
import com.example.util.AudioPlayerHelper
import com.example.util.AudioRecorderHelper
import com.example.util.MediaUtils
import com.example.util.NetworkMonitor
import com.example.util.NotificationHelper
import com.example.util.SpeechHelper
import com.example.util.TtsHelper
import com.example.util.WebSearchHelper
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

enum class LiveCallState {
    LISTENING,
    PROCESSING,
    SPEAKING,
    PAUSED
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository
    private val memoryRepository: MemoryRepository
    private val authRepository: AuthRepository
    val speechHelper = SpeechHelper(application.applicationContext)
    val ttsHelper = TtsHelper(application.applicationContext)
    val audioRecorderHelper = AudioRecorderHelper(application.applicationContext)
    val audioPlayerHelper = AudioPlayerHelper(application.applicationContext)
    val notificationHelper = NotificationHelper(application.applicationContext)

    private val prefs = application.getSharedPreferences("chat_flach_settings", Context.MODE_PRIVATE)

    // App UI Language (RTL for Arabic, LTR for English)
    private val _currentLanguage = MutableStateFlow(
        AppLanguage.fromCode(prefs.getString("selected_app_language", "ar"))
    )
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val strings: AppStrings
        get() = LocalizationManager.getStrings(_currentLanguage.value)

    // Language and Dialects of the World
    private val _selectedDialect = MutableStateFlow(
        LanguageRepository.getById(prefs.getString("selected_dialect_id", "auto") ?: "auto")
    )
    val selectedDialect: StateFlow<LanguageDialect> = _selectedDialect.asStateFlow()

    private fun resolveVoiceLocaleTag(): String {
        val dialect = _selectedDialect.value
        return if (dialect.id == "auto") {
            _currentLanguage.value.voiceLocaleTag
        } else {
            dialect.localeTag
        }
    }

    val networkMonitor = NetworkMonitor(
        context = application.applicationContext,
        scope = viewModelScope,
        onNetworkRestored = {
            notificationHelper.showInternetRestoredNotification()
            _memoryNotification.value = strings.backOnlineNotification
        },
        onNetworkLost = {
            _errorMessage.value = strings.noInternetMessage
        }
    )
    val isNetworkConnected: StateFlow<Boolean> = networkMonitor.isConnected

    private var hasInitiallyRestored = false
    private var currentJob: Job? = null
    private var previousConversationId: Long? = null
    private var lastPromptBeforeSend: String = ""
    private var wasCreatedForCurrentSend: Boolean = false
    private var lastCreatedConvId: Long? = null
    val syncManager: com.example.data.sync.FirestoreSyncManager

    init {
        notificationHelper.setLanguage(_currentLanguage.value.code)
        val database = AppDatabase.getDatabase(application.applicationContext)
        syncManager = com.example.data.sync.FirestoreSyncManager(
            application.applicationContext,
            database.chatDao(),
            database.memoryDao()
        )
        repository = ChatRepository(database.chatDao(), syncManager)
        memoryRepository = MemoryRepository(database.memoryDao(), syncManager)
        authRepository = AuthRepository(application.applicationContext)
        val activeEmail = authRepository.currentUser.value?.email ?: ""
        if (activeEmail.isNotBlank()) {
            viewModelScope.launch {
                repository.claimUnassigned(activeEmail)
                memoryRepository.claimUnassigned(activeEmail)
                if (authRepository.currentUser.value?.isGuest == false) {
                    val restored = repository.restoreFromCloud(activeEmail)
                    if (restored > 0) {
                        _memoryNotification.value = strings.chatsRestoredCloudNotification
                    }
                }
            }
        }
        ttsHelper.setLocale(resolveVoiceLocaleTag())

        // Automatically restore the last active conversation on app launch so conversations appear immediately
        viewModelScope.launch {
            try {
                val list = repository.allConversations.first()
                if (!hasInitiallyRestored && list.isNotEmpty() && _currentConversationId.value == null) {
                    hasInitiallyRestored = true
                    val lastActiveId = prefs.getLong("last_active_conversation_id", -1L)
                    val lastSavedId = prefs.getLong("last_conversation_id", -1L)
                    val target = list.find { it.id == lastActiveId }
                        ?: list.find { it.id == lastSavedId }
                        ?: list.first()
                    _currentConversationId.value = target.id
                    previousConversationId = target.id
                    prefs.edit().putLong("last_conversation_id", target.id).apply()
                }
            } catch (_: Exception) {}
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        prefs.edit().putString("selected_app_language", language.code).apply()
        notificationHelper.setLanguage(language.code)
        ttsHelper.setLocale(resolveVoiceLocaleTag())
        if (_liveCallState.value == LiveCallState.PAUSED) {
            _liveCurrentText.value = LocalizationManager.getStrings(language).liveWelcomeGreeting
        }
    }

    fun setDialect(dialect: LanguageDialect) {
        _selectedDialect.value = dialect
        prefs.edit().putString("selected_dialect_id", dialect.id).apply()
        ttsHelper.setLocale(resolveVoiceLocaleTag())
    }

    // Auto-read response aloud with voice as soon as Gemini replies
    private val _isAutoReadEnabled = MutableStateFlow(
        prefs.getBoolean("auto_read_responses", true)
    )
    val isAutoReadEnabled: StateFlow<Boolean> = _isAutoReadEnabled.asStateFlow()

    fun toggleAutoRead() {
        val next = !_isAutoReadEnabled.value
        _isAutoReadEnabled.value = next
        prefs.edit().putBoolean("auto_read_responses", next).apply()
    }

    private val _themeMode = MutableStateFlow(
        try {
            ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    val currentUser: StateFlow<GoogleUser?> = authRepository.currentUser
    val savedAccounts: StateFlow<List<GoogleUser>> = authRepository.savedAccounts
    val lastLoginTimestamp: StateFlow<Long> = authRepository.lastLoginTimestamp
    val isSigningIn: StateFlow<Boolean> = authRepository.isSigningIn
    val authError: StateFlow<String?> = authRepository.authError

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val conversations: StateFlow<List<ConversationEntity>> = currentUser
        .flatMapLatest { user ->
            repository.getConversationsForUser(user?.email ?: "")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val memories: StateFlow<List<MemoryEntity>> = currentUser
        .flatMapLatest { user ->
            memoryRepository.getMemoriesForUser(user?.email ?: "")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeMemoriesCount: StateFlow<Int> = currentUser
        .flatMapLatest { user ->
            memoryRepository.getActiveMemoriesForUser(user?.email ?: "").map { it.size }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val hasChosenAuth: Boolean
        get() = authRepository.hasChosenAuth

    fun signInAsGuest() {
        authRepository.signInAsGuest(strings.guestDisplayName)
        _currentConversationId.value = null
    }

    fun selectAccount(user: GoogleUser) {
        authRepository.switchAccount(user)
        _currentConversationId.value = null
        viewModelScope.launch {
            repository.claimUnassigned(user.email)
            memoryRepository.claimUnassigned(user.email)
            if (!user.isGuest && user.email.isNotBlank()) {
                val restored = repository.restoreFromCloud(user.email)
                if (restored > 0) {
                    _memoryNotification.value = strings.chatsRestoredCloudNotification
                }
            }
        }
    }

    fun createPermanentAccount(name: String, email: String, avatarIndex: Int = 0) {
        val user = authRepository.createPermanentAccount(name, email, avatarIndex)
        _currentConversationId.value = null
        viewModelScope.launch {
            syncManager.markAccountRegisteredInCloud(user.email)
            repository.claimUnassigned(user.email)
            memoryRepository.claimUnassigned(user.email)
            if (!user.isGuest && user.email.isNotBlank()) {
                val restored = repository.restoreFromCloud(user.email)
                if (restored > 0) {
                    _memoryNotification.value = strings.chatsRestoredCloudNotification
                }
            }
        }
    }

    private val defaultAiModel by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private var lastVideoInteractionId: String? = null

    private fun resolveGeminiModelName(modelId: String): String = when (modelId) {
        "gemini-3.8-flash", "gemini-4-argon", "gemini-3.5-flash-lite" -> modelId
        "gemini-3.1-pro-preview" -> "gemini-4-argon"
        AiMediaEngine.GEMINI_OMNI_MODEL_ID -> "gemini-3.8-flash"
        else -> "gemini-3.8-flash"
    }

    private class ResponseTimeoutException(message: String) : Exception(message)

    private suspend fun tryStreamingWithFirstTokenTimeout(
        model: GenerativeModel,
        contents: List<Content>,
        firstTokenTimeoutMs: Long = 18_000L,
        totalTimeoutMs: Long = 45_000L
    ): Pair<String?, Exception?> = withContext(Dispatchers.IO) {
        val accumulated = StringBuilder()
        val gotFirstToken = java.util.concurrent.atomic.AtomicBoolean(false)
        var caughtError: Exception? = null
        try {
            withTimeout(totalTimeoutMs) {
                coroutineScope {
                    val streamJob = launch(Dispatchers.IO) {
                        model.generateContentStream(contents).collect { chunk ->
                            val chunkText = chunk.text.orEmpty()
                            if (chunkText.isNotEmpty()) {
                                gotFirstToken.set(true)
                                accumulated.append(chunkText)
                            }
                        }
                    }
                    val watchdog = launch {
                        delay(firstTokenTimeoutMs)
                        if (!gotFirstToken.get() && streamJob.isActive) {
                            streamJob.cancel(CancellationException("First-token timeout"))
                        }
                    }
                    streamJob.join()
                    watchdog.cancel()
                }
            }
            if (!gotFirstToken.get() && caughtError == null) {
                caughtError = ResponseTimeoutException("Streaming produced no tokens within ${firstTokenTimeoutMs}ms")
            }
        } catch (e: TimeoutCancellationException) {
            caughtError = e
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            caughtError = ResponseTimeoutException("Stream timed out")
        } catch (e: Exception) {
            Log.w("ChatViewModel", "Streaming attempt failed: ${e.message}", e)
            caughtError = e
        }
        val text = accumulated.toString().takeIf { it.isNotBlank() }
        text to caughtError
    }

    private suspend fun tryUnaryGenerate(
        model: GenerativeModel,
        contents: List<Content>,
        timeoutMs: Long = 20_000L
    ): Pair<String?, Exception?> = withContext(Dispatchers.IO) {
        try {
            val response = withTimeout(timeoutMs) {
                model.generateContent(contents)
            }
            val text = response.text?.takeIf { it.isNotBlank() }
            text to null
        } catch (e: TimeoutCancellationException) {
            null to e
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            null to ResponseTimeoutException("Unary generation timed out")
        } catch (e: Exception) {
            Log.w("ChatViewModel", "Unary attempt failed: ${e.message}", e)
            null to e
        }
    }

    suspend fun verifyAccountRegistered(email: String): Boolean {
        val trimmed = email.trim().lowercase()
        if (authRepository.isAccountRegisteredLocally(trimmed)) return true
        val inCloud = syncManager.isAccountRegisteredInCloud(trimmed)
        if (inCloud) {
            authRepository.markAccountRegistered(trimmed)
            return true
        }
        return false
    }

    fun addAccount(name: String, email: String, avatarIndex: Int = 0) {
        createPermanentAccount(name, email, avatarIndex)
    }

    fun addDeviceAccount(email: String, name: String? = null) {
        val user = authRepository.addDeviceAccount(email, name)
        _currentConversationId.value = null
        viewModelScope.launch {
            repository.claimUnassigned(user.email)
            memoryRepository.claimUnassigned(user.email)
            if (!user.isGuest && user.email.isNotBlank()) {
                val restored = repository.restoreFromCloud(user.email)
                if (restored > 0) {
                    _memoryNotification.value = strings.chatsRestoredCloudNotification
                }
            }
        }
    }

    fun removeAccount(email: String) {
        authRepository.removeAccount(email)
        _currentConversationId.value = null
    }

    private val _currentConversationId = MutableStateFlow<Long?>(null)
    val currentConversationId: StateFlow<Long?> = _currentConversationId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredConversations: StateFlow<List<ConversationEntity>> = combine(
        conversations,
        _searchQuery
    ) { list, query ->
        if (query.isBlank()) list
        else list.filter { it.title.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<ChatMessageEntity>> = _currentConversationId
        .flatMapLatest { id ->
            if (id != null) repository.getMessages(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedModelId = MutableStateFlow("gemini-3.8-flash")
    val selectedModelId: StateFlow<String> = _selectedModelId.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _selectedAttachment = MutableStateFlow<AttachmentItem?>(null)
    val selectedAttachment: StateFlow<AttachmentItem?> = _selectedAttachment.asStateFlow()

    val isRecordingVoice: StateFlow<Boolean> = audioRecorderHelper.isRecording
    val recordingDuration: StateFlow<Int> = audioRecorderHelper.durationSeconds
    val recordingAmplitude: StateFlow<Int> = audioRecorderHelper.amplitude

    val isAudioPlaying: StateFlow<Boolean> = audioPlayerHelper.isPlaying
    val currentPlayingAudioUri: StateFlow<String?> = audioPlayerHelper.currentPlayingUri
    val audioPlaybackProgress: StateFlow<Float> = audioPlayerHelper.progress

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isGeneratingMedia = MutableStateFlow(false)
    val isGeneratingMedia: StateFlow<Boolean> = _isGeneratingMedia.asStateFlow()

    private val _generatingMediaStatus = MutableStateFlow<String?>(null)
    val generatingMediaStatus: StateFlow<String?> = _generatingMediaStatus.asStateFlow()

    private val _generatingMediaProgress = MutableStateFlow<Float?>(null)
    val generatingMediaProgress: StateFlow<Float?> = _generatingMediaProgress.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _memoryNotification = MutableStateFlow<String?>(null)
    val memoryNotification: StateFlow<String?> = _memoryNotification.asStateFlow()

    private val _cancelNotification = MutableStateFlow<String?>(null)
    val cancelNotification: StateFlow<String?> = _cancelNotification.asStateFlow()

    fun clearCancelNotification() {
        _cancelNotification.value = null
    }

    val isListening: StateFlow<Boolean> = speechHelper.isListening
    val recognizedText: StateFlow<String> = speechHelper.recognizedText
    val speakingMessageId: StateFlow<Long?> = ttsHelper.speakingMessageId

    private val _isWebSearchEnabled = MutableStateFlow(false)
    val isWebSearchEnabled: StateFlow<Boolean> = _isWebSearchEnabled.asStateFlow()

    private val _isWebSearching = MutableStateFlow(false)
    val isWebSearching: StateFlow<Boolean> = _isWebSearching.asStateFlow()

    fun toggleWebSearch() {
        _isWebSearchEnabled.value = !_isWebSearchEnabled.value
    }

    fun setWebSearchEnabled(enabled: Boolean) {
        _isWebSearchEnabled.value = enabled
    }

    fun clearMemoryNotification() {
        _memoryNotification.value = null
    }

    fun onInputTextChanged(text: String) {
        _inputText.value = text
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onImageSelected(uri: Uri?) {
        if (uri != null) {
            selectAttachment(uri)
        } else {
            clearAttachment()
        }
    }

    fun selectAttachment(uri: Uri) {
        viewModelScope.launch {
            val mime = getApplication<Application>().contentResolver.getType(uri)
            val type = MediaUtils.getMediaType(mime)
            val fileName = MediaUtils.getFileName(getApplication(), uri)
            val fileSize = MediaUtils.getFileSize(getApplication(), uri)
            val sizeText = MediaUtils.formatFileSize(fileSize)
            val mimeType = mime ?: when (type) {
                AttachmentMediaType.PDF -> "application/pdf"
                AttachmentMediaType.VIDEO -> "video/mp4"
                AttachmentMediaType.AUDIO -> "audio/mp4"
                AttachmentMediaType.IMAGE -> "image/jpeg"
                else -> "application/octet-stream"
            }
            val attachment = AttachmentItem(
                uri = uri,
                type = type,
                mimeType = mimeType,
                name = fileName,
                sizeText = sizeText
            )
            _selectedAttachment.value = attachment
            if (type == AttachmentMediaType.IMAGE) {
                _selectedImageUri.value = uri
            } else {
                _selectedImageUri.value = null
            }
        }
    }

    fun clearAttachment() {
        _selectedAttachment.value = null
        _selectedImageUri.value = null
    }

    fun clearSelectedImage() {
        clearAttachment()
    }

    fun startVoiceRecording(): Boolean {
        return audioRecorderHelper.startRecording()
    }

    fun stopVoiceRecordingAndAttach() {
        val duration = audioRecorderHelper.durationSeconds.value
        val file = audioRecorderHelper.stopRecording()
        if (file != null && file.exists()) {
            val uri = Uri.fromFile(file)
            _selectedAttachment.value = AttachmentItem(
                uri = uri,
                type = AttachmentMediaType.AUDIO,
                mimeType = "audio/mp4",
                name = strings.voiceNoteAttachmentName(duration),
                sizeText = MediaUtils.formatFileSize(file.length()),
                durationSeconds = duration
            )
            _selectedImageUri.value = null
        }
    }

    fun cancelVoiceRecording() {
        audioRecorderHelper.cancelRecording()
    }

    fun playAudio(uriString: String) {
        audioPlayerHelper.playAudio(uriString)
    }

    fun pauseAudio() {
        audioPlayerHelper.pauseAudio()
    }

    fun stopAudio() {
        audioPlayerHelper.stopAudio()
    }

    fun selectModel(modelId: String) {
        val safeModelId = when (modelId) {
            "imagen-3.0-generate-002",
            "gemini-3.5-flash",
            "gemini-2.5-flash-image",
            "gemini-flash-latest" -> "gemini-3.8-flash"
            "gemini-3.1-pro-preview" -> "gemini-4-argon"
            "veo-2.0-generate-001" -> AiMediaEngine.GEMINI_OMNI_MODEL_ID
            else -> modelId
        }
        _selectedModelId.value = safeModelId
    }

    fun selectConversation(id: Long) {
        val currentId = _currentConversationId.value
        if (currentId != null && currentId != id) {
            previousConversationId = currentId
            prefs.edit().putLong("previous_conversation_id", currentId).apply()
        }
        _currentConversationId.value = id
        lastVideoInteractionId = null
        _errorMessage.value = null
        ttsHelper.stop()
        cancelOngoingResponse(revertToPrevious = false)
        prefs.edit().putLong("last_conversation_id", id).apply()
        prefs.edit().putLong("last_active_conversation_id", id).apply()
    }

    fun startNewConversation() {
        val currentId = _currentConversationId.value
        if (currentId != null) {
            previousConversationId = currentId
            prefs.edit().putLong("previous_conversation_id", currentId).apply()
            prefs.edit().putLong("last_active_conversation_id", currentId).apply()
        }
        cancelOngoingResponse(revertToPrevious = false)
        _currentConversationId.value = null
        lastVideoInteractionId = null
        _inputText.value = ""
        _selectedImageUri.value = null
        _errorMessage.value = null
        ttsHelper.stop()
        prefs.edit().remove("last_conversation_id").apply()
    }

    /**
     * زر الكانسل - إلغاء التفكير وإيقاف توليد الرد فوراً
     */
    fun cancelOngoingResponse(revertToPrevious: Boolean = true) {
        val wasActive = currentJob != null || _isLoading.value
        if (wasActive) {
            currentJob?.cancel()
            currentJob = null
            _isLoading.value = false
            _isWebSearching.value = false
            ttsHelper.stop()

            _cancelNotification.value = strings.cancelledSuccessNotification

            // Restore user prompt to input text so they can re-edit without losing their words
            if (lastPromptBeforeSend.isNotBlank() && _inputText.value.isBlank()) {
                _inputText.value = lastPromptBeforeSend
            }

            // If this was a new conversation created for this message, revert back to the previous conversation
            if (revertToPrevious && wasCreatedForCurrentSend && lastCreatedConvId != null) {
                val orphanId = lastCreatedConvId
                wasCreatedForCurrentSend = false
                lastCreatedConvId = null

                viewModelScope.launch {
                    if (orphanId != null) {
                        repository.deleteConversation(orphanId)
                    }
                    val restoreId = previousConversationId
                        ?: prefs.getLong("previous_conversation_id", -1L).takeIf { it > 0 }
                        ?: prefs.getLong("last_active_conversation_id", -1L).takeIf { it > 0 }
                    if (restoreId != null) {
                        _currentConversationId.value = restoreId
                        prefs.edit().putLong("last_conversation_id", restoreId).apply()
                    }
                }
            }
        }
    }

    /**
     * العودة للمحادثة القديمة/السابقة
     */
    fun revertToPreviousConversation() {
        cancelOngoingResponse(revertToPrevious = false)
        val targetId = previousConversationId
            ?: prefs.getLong("previous_conversation_id", -1L).takeIf { it > 0 }
            ?: prefs.getLong("last_active_conversation_id", -1L).takeIf { it > 0 }
        if (targetId != null) {
            _currentConversationId.value = targetId
            prefs.edit().putLong("last_conversation_id", targetId).apply()
        }
    }

    /**
     * حفظ واسترجاع المحادثة القديمة عند الخروج من التطبيق
     */
    fun onAppExitOrBackground() {
        val isNewUnsaved = wasCreatedForCurrentSend && _isLoading.value
        cancelOngoingResponse(revertToPrevious = isNewUnsaved)
        val targetId = previousConversationId
            ?: prefs.getLong("last_active_conversation_id", -1L).takeIf { it > 0 }
            ?: _currentConversationId.value
        if (targetId != null && targetId > 0) {
            prefs.edit().putLong("last_conversation_id", targetId).apply()
            prefs.edit().putLong("last_active_conversation_id", targetId).apply()
        }
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            if (_currentConversationId.value == id) {
                startNewConversation()
            }
            repository.deleteConversation(id)
        }
    }

    fun deleteAllConversations() {
        viewModelScope.launch {
            startNewConversation()
            repository.deleteAllConversations()
        }
    }

    // Memory Module Operations
    fun addMemory(content: String, category: String = "PREFERENCE") {
        viewModelScope.launch {
            memoryRepository.addMemory(
                content = content,
                category = category,
                source = "MANUAL",
                userEmail = currentUser.value?.email ?: ""
            )
            _memoryNotification.value = strings.savedToMemoryNotification
        }
    }

    fun toggleMemory(id: Long, isEnabled: Boolean) {
        viewModelScope.launch {
            memoryRepository.toggleMemory(id, isEnabled)
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            memoryRepository.deleteMemory(id)
        }
    }

    fun clearAllMemories() {
        viewModelScope.launch {
            memoryRepository.clearAll()
            _memoryNotification.value = strings.clearedMemoriesNotification
        }
    }

    fun summarizeCurrentConversationToMemory() {
        val convId = _currentConversationId.value ?: return
        viewModelScope.launch {
            val list = repository.getMessagesSync(convId)
            if (list.size >= 2) {
                val userPrompts = list.filter { it.sender == "user" }.joinToString("; ") { it.text }
                val summaryFact = userPrompts.take(140)
                memoryRepository.addMemory(
                    summaryFact,
                    category = "CONTEXT",
                    source = "AUTO",
                    userEmail = currentUser.value?.email ?: ""
                )
                _memoryNotification.value = strings.addedContextToMemoryNotification
            }
        }
    }

    fun sendMessage(customPrompt: String? = null, customAttachment: AttachmentItem? = null) {
        val prompt = (customPrompt ?: _inputText.value).trim()
        val attachment = customAttachment ?: _selectedAttachment.value

        if (prompt.isBlank() && attachment == null) return
        if (_isLoading.value || _isGeneratingMedia.value) return

        if (!networkMonitor.checkCurrentConnection() || !isNetworkConnected.value) {
            val noNetMsg = strings.noInternetMessage
            _errorMessage.value = noNetMsg
            val convId = _currentConversationId.value
            if (convId != null) {
                viewModelScope.launch {
                    repository.saveMessage(
                        ChatMessageEntity(
                            conversationId = convId,
                            sender = "user",
                            text = prompt,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    repository.saveMessage(
                        ChatMessageEntity(
                            conversationId = convId,
                            sender = "model",
                            text = "⚠️ $noNetMsg",
                            isError = true,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            }
            return
        }

        val isOmniFollowUpEdit = _selectedModelId.value == AiMediaEngine.GEMINI_OMNI_MODEL_ID &&
            !lastVideoInteractionId.isNullOrBlank() &&
            !prompt.trim().endsWith("?") &&
            !prompt.trim().endsWith("؟")

        if (attachment == null && (
                AiMediaEngine.isVideoGenerationRequest(prompt) ||
                    _selectedModelId.value == "magic-hour-text-to-video" ||
                    isOmniFollowUpEdit
                )
        ) {
            generateAiVideo(prompt)
            _inputText.value = ""
            return
        }

        if (attachment == null && (AiMediaEngine.isImageGenerationRequest(prompt) || _selectedModelId.value == "magic-hour-ai-image")) {
            generateAiImage(prompt)
            _inputText.value = ""
            return
        }

        val isSearchIntent = _isWebSearchEnabled.value || WebSearchHelper.isSearchQuery(prompt)
        if (isSearchIntent) {
            _isWebSearching.value = true
        }

        val currentConv = _currentConversationId.value
        if (currentConv != null) {
            previousConversationId = currentConv
            prefs.edit().putLong("previous_conversation_id", currentConv).apply()
            prefs.edit().putLong("last_active_conversation_id", currentConv).apply()
        }
        wasCreatedForCurrentSend = (currentConv == null)
        lastPromptBeforeSend = prompt

        _isLoading.value = true
        _errorMessage.value = null
        _inputText.value = ""
        _selectedAttachment.value = null
        _selectedImageUri.value = null

        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            val s = strings
            val activeLang = _currentLanguage.value
            try {
                // 1. Persistent Memory extraction from user input
                if (prompt.isNotBlank()) {
                    val learned = memoryRepository.extractAndSaveAutoMemories(prompt, strings = s)
                    if (learned.isNotEmpty()) {
                        _memoryNotification.value = s.memoryRememberedNotification(learned.first().content)
                    }
                }

                var convId = _currentConversationId.value
                if (convId == null) {
                    val title = if (prompt.isNotBlank()) {
                        if (prompt.length > 30) prompt.take(30) + "..." else prompt
                    } else when (attachment?.type) {
                        AttachmentMediaType.VIDEO -> s.convTitleVideoAnalysis
                        AttachmentMediaType.PDF -> s.convTitlePdfAnalysis
                        AttachmentMediaType.AUDIO -> s.convTitleVoiceNote
                        AttachmentMediaType.IMAGE -> s.convTitleImageAnalysis
                        else -> s.convTitleAttachmentAnalysis
                    }
                    convId = repository.createConversation(title, _selectedModelId.value, currentUser.value?.email ?: "")
                    _currentConversationId.value = convId
                    lastCreatedConvId = convId
                    prefs.edit().putLong("last_conversation_id", convId).apply()
                } else {
                    prefs.edit().putLong("last_active_conversation_id", convId).apply()
                }

                // 2. Save user message locally
                val userMessage = ChatMessageEntity(
                    conversationId = convId,
                    sender = "user",
                    text = prompt,
                    imageUri = if (attachment?.type == AttachmentMediaType.IMAGE) attachment.uri.toString() else null,
                    mediaUri = attachment?.uri?.toString(),
                    mediaType = attachment?.type?.name?.lowercase(),
                    mediaName = attachment?.name,
                    timestamp = System.currentTimeMillis()
                )
                repository.saveMessage(userMessage)

                // 3. Prepare Firebase AI Logic Multimodal Payload on IO dispatcher
                val validHistory = withContext(Dispatchers.IO) {
                    repository.getMessagesSync(convId)
                        .filter { !it.isError && it.text != s.regeneratingPlaceholder }
                        .takeLast(24)
                }
                val contents = withContext(Dispatchers.IO) {
                    val built = mutableListOf<Content>()
                    val mediaCutoffIdx = (validHistory.size - 4).coerceAtLeast(0)
                    for ((idx, msg) in validHistory.withIndex()) {
                        val role = if (msg.sender == "user") "user" else "model"
                        var mediaBytes: ByteArray? = null
                        var mediaMimeType: String? = null

                        val targetMediaUri = if (idx >= mediaCutoffIdx) (msg.mediaUri ?: msg.imageUri) else null
                        if (targetMediaUri != null) {
                            try {
                                val uri = Uri.parse(targetMediaUri)
                                val base64Data = MediaUtils.uriToBase64(getApplication(), uri)
                                if (base64Data != null) {
                                    val decoded = Base64.decode(base64Data.first, Base64.DEFAULT)
                                    if (decoded.size <= 15 * 1024 * 1024) {
                                        mediaBytes = decoded
                                        mediaMimeType = base64Data.second
                                    }
                                }
                            } catch (_: Exception) {}
                        }

                        val textToSend = if (msg.text.isNotBlank()) {
                            msg.text
                        } else if (mediaBytes != null && msg.sender == "user") {
                            when (msg.mediaType) {
                                "video" -> s.attachmentPromptVideo
                                "pdf" -> s.attachmentPromptPdf
                                "audio" -> s.attachmentPromptAudio
                                else -> s.attachmentPromptDefault
                            }
                        } else ""

                        if (mediaBytes != null || textToSend.isNotBlank()) {
                            built.add(
                                content(role = role) {
                                    if (mediaBytes != null && mediaMimeType != null) {
                                        inlineData(mediaBytes, mediaMimeType)
                                    }
                                    if (textToSend.isNotBlank()) {
                                        text(textToSend)
                                    }
                                }
                            )
                        }
                    }
                    built
                }

                // 4. Inject Persistent Memory into System Instructions
                val activeUser = authRepository.currentUser.value
                val memoryContext = withContext(Dispatchers.IO) {
                    memoryRepository.buildMemoryContext(activeUser?.email ?: "")
                }
                val displayNameForPrompt = if (activeUser?.isGuest == true) s.guestDisplayName else activeUser?.displayName.orEmpty()
                val userContextPrompt = if (activeUser != null) {
                    "\n\nActive User Profile: Name: $displayNameForPrompt, Email: ${activeUser.email}. " +
                        "Address the user warmly by their name ($displayNameForPrompt) in ${activeLang.englishName} when greeting or speaking with them."
                } else ""

                val baseSystemPrompt = "You are Chat Flash, a fast, helpful, highly intelligent, polite, and comprehensive AI assistant. " +
                        "You can understand text, images, videos, audio, voice notes, and documents (PDFs). " +
                        "Answer accurately, creatively, and clearly. Format your answers elegantly using markdown headers, bullet points, " +
                        "and code snippets where appropriate. The user's active app language is ${activeLang.englishName} (${activeLang.bcp47Tag})." + userContextPrompt

                val dialectInstruction = if (_selectedDialect.value.id == "auto") {
                    "\n\nLanguage Directive: The user's active app language is ${activeLang.englishName} (${activeLang.bcp47Tag}). " +
                        "Respond naturally, fluently, and warmly in ${activeLang.englishName} unless the user explicitly writes in another language."
                } else {
                    "\n\nLanguage and Dialect Directives: " + _selectedDialect.value.systemInstruction
                }

                val promptEngineeringMasterRule = "\n\nCRITICAL EXPERT PROMPT ENGINEERING & VISUAL DIRECTOR MISSION:\n" +
                    "You are an advanced AI assistant and world-class expert in Prompt Engineering and high-quality image/video creative direction.\n" +
                    "When the user asks for an image or video prompt idea, structure it with the 5 golden pillars (Subject, Details & Background, Lighting & Cinematography, Style & Aesthetics, Camera & Motion), place the final copy-ready English prompt inside a ```prompt ... ``` code block, and explain it in ${activeLang.englishName}.\n" +
                    "- You also have native AI image and video generation capabilities when the user requests creating an image or video."

                val voiceAndSpeechStandards = "\n\nVoice & Tone Standard: Communicate with a warm, calm, natural, and articulate human tone in ${activeLang.englishName}."

                val fullSystemPrompt = baseSystemPrompt + promptEngineeringMasterRule + dialectInstruction + voiceAndSpeechStandards + memoryContext

                val targetModelName = resolveGeminiModelName(_selectedModelId.value)
                val genConfig = generationConfig {
                    temperature = 0.7f
                    topP = 0.95f
                }
                val sysInstructionContent = content { text(fullSystemPrompt) }

                val aiModel = Firebase.ai.generativeModel(
                    modelName = targetModelName,
                    generationConfig = genConfig,
                    systemInstruction = sysInstructionContent,
                    tools = if (isSearchIntent) listOf(Tool.googleSearch()) else null
                )

                // Step 1: Streaming with 18s first-token watchdog
                var (generatedText, lastError) = tryStreamingWithFirstTokenTimeout(
                    model = aiModel,
                    contents = contents,
                    firstTokenTimeoutMs = 18_000L,
                    totalTimeoutMs = 45_000L
                )

                // Step 2: Unary HTTPS fallback on primary model (bypasses SSE stall / search tool latency)
                if (generatedText.isNullOrBlank()) {
                    Log.w("ChatViewModel", "Streaming returned no result, falling back to unary $targetModelName")
                    val unaryPrimaryModel = if (isSearchIntent) {
                        Firebase.ai.generativeModel(
                            modelName = targetModelName,
                            generationConfig = genConfig,
                            systemInstruction = sysInstructionContent
                        )
                    } else {
                        aiModel
                    }
                    val (unaryText, unaryErr) = tryUnaryGenerate(
                        model = unaryPrimaryModel,
                        contents = contents,
                        timeoutMs = 20_000L
                    )
                    if (!unaryText.isNullOrBlank()) {
                        generatedText = unaryText
                    } else if (unaryErr != null) {
                        lastError = unaryErr
                    }
                }

                // Step 3: Fast Flash-Lite unary fallback if primary model timed out or failed
                if (generatedText.isNullOrBlank()) {
                    Log.w("ChatViewModel", "Primary unary failed, falling back to gemini-3.5-flash-lite")
                    val liteModel = Firebase.ai.generativeModel(
                        modelName = "gemini-3.5-flash-lite",
                        generationConfig = genConfig,
                        systemInstruction = sysInstructionContent
                    )
                    val (liteText, liteErr) = tryUnaryGenerate(
                        model = liteModel,
                        contents = contents,
                        timeoutMs = 18_000L
                    )
                    if (!liteText.isNullOrBlank()) {
                        generatedText = liteText
                    } else if (liteErr != null) {
                        lastError = liteErr
                    }
                }

                if (generatedText.isNullOrBlank() && lastError != null) {
                    throw lastError
                }

                val replyText = generatedText?.takeIf { it.isNotBlank() } ?: s.noModelResponseError
                val isError = generatedText.isNullOrBlank()

                val groundingData: WebSearchGroundingData? = if (isSearchIntent) {
                    WebSearchHelper.generateFallbackSources(prompt, strings = s)
                } else null

                val savedMsgId = repository.saveMessage(
                    ChatMessageEntity(
                        conversationId = convId,
                        sender = "model",
                        text = replyText,
                        isError = isError,
                        timestamp = System.currentTimeMillis(),
                        webSearchSourcesJson = groundingData?.let { WebSearchHelper.toJson(it) },
                        webSearchQueriesJson = groundingData?.queries?.let { WebSearchHelper.queriesToJson(it) },
                        isWebSearchUsed = isSearchIntent
                    )
                )

                if (!isError && _isAutoReadEnabled.value && replyText.isNotBlank()) {
                    ttsHelper.speak(savedMsgId, replyText)
                }

                if (!isError) {
                    val conv = repository.getConversation(convId)
                    val title = conv?.title ?: "Chat Flash"
                    notificationHelper.showAiResponseNotification(title, replyText, convId)

                    wasCreatedForCurrentSend = false
                    lastCreatedConvId = null
                    lastPromptBeforeSend = ""
                    prefs.edit().putLong("last_active_conversation_id", convId).apply()
                }

            } catch (e: TimeoutCancellationException) {
                Log.e("ChatViewModel", "Firebase AI generation timed out", e)
                val convId = _currentConversationId.value
                val errText = s.timeout60sError
                _errorMessage.value = errText
                if (convId != null) {
                    repository.saveMessage(
                        ChatMessageEntity(
                            conversationId = convId,
                            sender = "model",
                            text = "⚠️ $errText",
                            isError = true,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            } catch (e: ResponseTimeoutException) {
                Log.e("ChatViewModel", "Firebase AI generation timed out across fallbacks", e)
                val convId = _currentConversationId.value
                val errText = s.timeout60sError
                _errorMessage.value = errText
                if (convId != null) {
                    repository.saveMessage(
                        ChatMessageEntity(
                            conversationId = convId,
                            sender = "model",
                            text = "⚠️ $errText",
                            isError = true,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Firebase AI generation failed", e)
                val convId = _currentConversationId.value
                val isNetworkError = !isNetworkConnected.value ||
                        !networkMonitor.checkCurrentConnection() ||
                        e is java.net.UnknownHostException ||
                        e is java.net.ConnectException ||
                        e is java.net.SocketTimeoutException ||
                        e is java.net.SocketException ||
                        e.message?.contains("Unable to resolve host") == true ||
                        e.message?.contains("Failed to connect") == true ||
                        e.message?.contains("Network is unreachable") == true

                val errorDesc = when {
                    isNetworkError -> s.noInternetMessage
                    e.message?.contains("403") == true -> s.appCheckError(e.localizedMessage.orEmpty())
                    e.message?.contains("429") == true -> s.rateLimitError
                    else -> s.aiServiceError(e.localizedMessage.orEmpty())
                }
                _errorMessage.value = errorDesc

                if (convId != null) {
                    repository.saveMessage(
                        ChatMessageEntity(
                            conversationId = convId,
                            sender = "model",
                            text = "⚠️ $errorDesc",
                            isError = true,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            } finally {
                _isLoading.value = false
                _isWebSearching.value = false
                currentJob = null
            }
        }
    }

    fun regenerateLastResponse() {
        val convId = _currentConversationId.value ?: return
        viewModelScope.launch {
            val list = repository.getMessagesSync(convId)
            val lastUserMessage = list.lastOrNull { it.sender == "user" }
            if (lastUserMessage != null) {
                val lastMsg = list.lastOrNull()
                if (lastMsg?.sender == "model") {
                    repository.saveMessage(
                        lastMsg.copy(
                            text = strings.regeneratingPlaceholder,
                            isError = false
                        )
                    )
                }
                val attachment = if (lastUserMessage.mediaUri != null || lastUserMessage.imageUri != null) {
                    val uri = Uri.parse(lastUserMessage.mediaUri ?: lastUserMessage.imageUri)
                    val type = when (lastUserMessage.mediaType) {
                        "video" -> AttachmentMediaType.VIDEO
                        "pdf" -> AttachmentMediaType.PDF
                        "audio" -> AttachmentMediaType.AUDIO
                        else -> AttachmentMediaType.IMAGE
                    }
                    AttachmentItem(
                        uri = uri,
                        type = type,
                        mimeType = when (type) {
                            AttachmentMediaType.PDF -> "application/pdf"
                            AttachmentMediaType.VIDEO -> "video/mp4"
                            AttachmentMediaType.AUDIO -> "audio/mp4"
                            else -> "image/jpeg"
                        },
                        name = lastUserMessage.mediaName ?: strings.defaultAttachmentName,
                        sizeText = ""
                    )
                } else null

                sendMessage(
                    customPrompt = lastUserMessage.text,
                    customAttachment = attachment
                )
            }
        }
    }

    fun updateFeedback(messageId: Long, thumbsUp: Boolean?) {
        viewModelScope.launch {
            repository.updateFeedback(messageId, thumbsUp)
        }
    }

    fun startListening() {
        speechHelper.startListening(
            languageTag = resolveVoiceLocaleTag(),
            strings = strings,
            onResult = { text ->
                if (text.isNotBlank()) {
                    _inputText.value = text
                }
            },
            onError = { err ->
                _errorMessage.value = err
            }
        )
    }

    fun stopListening() {
        speechHelper.stopListening()
    }

    fun speakMessage(messageId: Long, text: String) {
        ttsHelper.speak(messageId, text)
    }

    // Live Voice Call Session
    private val _liveCallState = MutableStateFlow(LiveCallState.PAUSED)
    val liveCallState: StateFlow<LiveCallState> = _liveCallState.asStateFlow()

    private val _liveCurrentText = MutableStateFlow(strings.liveWelcomeGreeting)
    val liveCurrentText: StateFlow<String> = _liveCurrentText.asStateFlow()

    val liveSoundLevel: StateFlow<Float> = speechHelper.soundLevel

    fun startLiveSession() {
        ttsHelper.setLocale(resolveVoiceLocaleTag())
        _liveCallState.value = LiveCallState.LISTENING
        _liveCurrentText.value = strings.liveListeningStatusPrompt
        runSpeechRecognitionForLive()
    }

    private fun runSpeechRecognitionForLive() {
        if (_liveCallState.value == LiveCallState.PAUSED) return

        _liveCallState.value = LiveCallState.LISTENING
        speechHelper.clearRecognizedText()

        speechHelper.startListening(
            languageTag = resolveVoiceLocaleTag(),
            strings = strings,
            onResult = { recognizedText ->
                if (recognizedText.isNotBlank()) {
                    handleLiveUserQuery(recognizedText)
                } else {
                    if (_liveCallState.value != LiveCallState.PAUSED) {
                        runSpeechRecognitionForLive()
                    }
                }
            },
            onError = { _ ->
                if (_liveCallState.value != LiveCallState.PAUSED) {
                    _liveCurrentText.value = strings.liveMissedAudioPrompt
                    viewModelScope.launch {
                        delay(1000)
                        if (_liveCallState.value == LiveCallState.LISTENING) {
                            runSpeechRecognitionForLive()
                        }
                    }
                }
            },
            onPartialResult = { partial ->
                if (partial.isNotBlank() && _liveCallState.value == LiveCallState.LISTENING) {
                    _liveCurrentText.value = partial
                }
            }
        )
    }

    private fun handleLiveUserQuery(query: String) {
        _liveCurrentText.value = query
        _liveCallState.value = LiveCallState.PROCESSING

        viewModelScope.launch {
            val s = strings
            val activeLang = _currentLanguage.value
            try {
                var convId = _currentConversationId.value
                if (convId == null) {
                    convId = repository.createConversation(
                        s.liveVoiceCallTitle,
                        _selectedModelId.value,
                        currentUser.value?.email ?: ""
                    )
                    _currentConversationId.value = convId
                }

                repository.saveMessage(
                    ChatMessageEntity(
                        conversationId = convId,
                        sender = "user",
                        text = query,
                        isError = false,
                        timestamp = System.currentTimeMillis()
                    )
                )

                val dialectNote = if (_selectedDialect.value.id != "auto") {
                    " Follow this dialect instruction: ${_selectedDialect.value.systemInstruction}"
                } else ""
                val liveSystemPrompt = "You are Chat Flash, a warm, natural, friendly real-time voice assistant. " +
                    "The user is speaking with you on a live voice call. Respond concisely in 2-3 clear, natural spoken sentences " +
                    "in ${activeLang.englishName} (${activeLang.bcp47Tag}) without markdown or code syntax.$dialectNote"

                val livePrompt = "$liveSystemPrompt\n\nUser: $query"
                val replyText = withContext(Dispatchers.IO) {
                    try {
                        withTimeout(25_000L) {
                            defaultAiModel.generateContent(livePrompt).text
                        }
                    } catch (e: CancellationException) {
                        currentCoroutineContext().ensureActive()
                        null
                    } catch (_: Exception) {
                        null
                    } ?: withTimeout(20_000L) {
                        Firebase.ai.generativeModel("gemini-3.5-flash-lite").generateContent(livePrompt).text
                    }
                }?.takeIf { it.isNotBlank() } ?: s.liveFallbackReply

                repository.saveMessage(
                    ChatMessageEntity(
                        conversationId = convId,
                        sender = "model",
                        text = replyText,
                        isError = false,
                        timestamp = System.currentTimeMillis()
                    )
                )

                _liveCurrentText.value = replyText
                _liveCallState.value = LiveCallState.SPEAKING

                ttsHelper.speakLive(replyText) {
                    if (_liveCallState.value != LiveCallState.PAUSED) {
                        _liveCurrentText.value = s.liveListeningNextPrompt
                        runSpeechRecognitionForLive()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Live voice Firebase AI call failed", e)
                val errText = s.liveAiError(e.localizedMessage.orEmpty())
                _liveCurrentText.value = errText
                _liveCallState.value = LiveCallState.SPEAKING
                ttsHelper.speakLive(errText) {
                    if (_liveCallState.value != LiveCallState.PAUSED) {
                        runSpeechRecognitionForLive()
                    }
                }
            }
        }
    }

    fun toggleLiveMic() {
        if (_liveCallState.value == LiveCallState.PAUSED) {
            startLiveSession()
        } else {
            _liveCallState.value = LiveCallState.PAUSED
            speechHelper.stopListening()
            ttsHelper.stop()
            _liveCurrentText.value = strings.liveMicPausedStatus
        }
    }

    fun endLiveSession() {
        _liveCallState.value = LiveCallState.PAUSED
        speechHelper.stopListening()
        ttsHelper.stop()
        _liveCurrentText.value = strings.liveCallEndedStatus
    }

    // Google Sign-In (One-Tap)
    fun signInWithGoogle(activityContext: Context) {
        val s = strings
        viewModelScope.launch {
            authRepository.signInWithGoogle(
                activityContext = activityContext,
                cancelledMessage = s.signInCancelledMsg,
                unavailableMessage = s.signInUnavailableMsg,
                onSuccess = { user ->
                    _currentConversationId.value = null
                    viewModelScope.launch {
                        repository.claimUnassigned(user.email)
                        memoryRepository.claimUnassigned(user.email)
                        val restored = repository.restoreFromCloud(user.email)
                        if (restored > 0) {
                            _memoryNotification.value = s.chatsRestoredCloudNotification
                        } else {
                            _memoryNotification.value = s.signedInGoogleUserMsg(user.displayName)
                        }
                    }
                    sendLoginConfirmationEmail(user.email, user.displayName)
                },
                onError = { err ->
                    _errorMessage.value = err
                }
            )
        }
    }

    fun signInDirectly(name: String, email: String, photoUrl: String? = null) {
        val s = strings
        authRepository.signInDirectly(name, email, photoUrl)
        val finalName = if (name.isNotBlank()) name else s.defaultUserName
        _memoryNotification.value = s.welcomeUserMsg(finalName)
        sendLoginConfirmationEmail(email, finalName)
    }

    fun sendLoginConfirmationEmail(email: String, displayName: String) {
        val targetEmail = email.trim()
        if (!targetEmail.contains("@") || targetEmail.contains("guest", ignoreCase = true)) return
        val s = strings
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val nowStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.ENGLISH).format(java.util.Date())
                val subject = s.loginEmailSubject
                val message = s.loginEmailBody(displayName, nowStr)
                val jsonBody = """
                    {
                        "name": "Chat Flash Security",
                        "email": "$targetEmail",
                        "subject": "$subject",
                        "message": "$message"
                    }
                """.trimIndent()
                val request = Request.Builder()
                    .url("https://formsubmit.co/ajax/$targetEmail")
                    .post(jsonBody.toRequestBody("application/json".toMediaType()))
                    .addHeader("Referer", "https://chatflash.app")
                    .addHeader("Origin", "https://chatflash.app")
                    .addHeader("User-Agent", "ChatFlash-App/2.0")
                    .build()
                OkHttpClient().newCall(request).execute().close()
            } catch (_: Exception) {}
            withContext(Dispatchers.Main) {
                notificationHelper.showLoginConfirmationNotification(targetEmail, displayName)
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            authRepository.signOut(context)
        }
    }

    fun generateAiImage(
        prompt: String,
        imageCount: Int = 1,
        tool: String = "ai-photo-generator",
        aspectRatio: String = "1:1",
        model: String = "default",
        name: String = "My Realistic Image",
        resolution: String = "640px",
        displayPrompt: String? = null
    ) {
        if (prompt.isBlank() || _isGeneratingMedia.value) return
        val s = strings

        if (!networkMonitor.checkCurrentConnection() || !isNetworkConnected.value) {
            _errorMessage.value = s.noInternetMessage
            return
        }

        _isGeneratingMedia.value = true
        _generatingMediaStatus.value = s.generatingImageStatus
        _errorMessage.value = null

        viewModelScope.launch {
            var convId = _currentConversationId.value
            try {
                if (convId == null) {
                    val title = if (prompt.length > 25) prompt.take(25) + "..." else prompt
                    convId = repository.createConversation(title, "magic-hour-ai-image", currentUser.value?.email ?: "")
                    _currentConversationId.value = convId
                }

                val userDisplayText = displayPrompt ?: prompt
                repository.saveMessage(
                    ChatMessageEntity(
                        conversationId = convId,
                        sender = "user",
                        text = userDisplayText,
                        timestamp = System.currentTimeMillis()
                    )
                )

                val result = AiMediaEngine.generateImage(
                    context = getApplication(),
                    rawPrompt = prompt,
                    imageCount = imageCount,
                    tool = tool,
                    aspectRatio = aspectRatio,
                    model = model,
                    name = name,
                    resolution = resolution,
                    strings = s,
                    onStatusUpdate = { status -> _generatingMediaStatus.value = status }
                )

                repository.saveMessage(
                    ChatMessageEntity(
                        conversationId = convId,
                        sender = "model",
                        text = s.imageSentSuccessText,
                        imageUri = result.mediaUri,
                        mediaUri = result.mediaUri,
                        mediaType = "image",
                        mediaName = s.aiImageMediaName,
                        timestamp = System.currentTimeMillis()
                    )
                )
                _memoryNotification.value = s.imageDoneNotif
                notificationHelper.showAiImageReadyNotification(prompt, result.mediaUri)
            } catch (e: Exception) {
                val isNetworkError = !isNetworkConnected.value ||
                        !networkMonitor.checkCurrentConnection() ||
                        e is java.net.UnknownHostException ||
                        e is java.net.ConnectException ||
                        e is java.net.SocketTimeoutException ||
                        (e is java.io.IOException && (
                            e.message == s.noInternetMessage ||
                            e.message?.contains("اتصال بالإنترنت") == true ||
                            e.message?.contains("internet connection", ignoreCase = true) == true
                        )) ||
                        e.message?.contains("Unable to resolve host") == true
                val errText = if (isNetworkError) {
                    s.noInternetMessage
                } else {
                    s.imageGenFailedError(e.message ?: e.localizedMessage ?: "")
                }
                _errorMessage.value = errText
                if (convId != null) {
                    repository.saveMessage(
                        ChatMessageEntity(
                            conversationId = convId,
                            sender = "model",
                            text = "⚠️ $errText",
                            isError = true,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            } finally {
                _isGeneratingMedia.value = false
                _generatingMediaStatus.value = null
            }
        }
    }

    fun generateAiVideo(
        prompt: String,
        aspectRatio: String = "16:9",
        resolution: String = "1080p",
        endSeconds: Double = 15.0,
        displayPrompt: String? = null
    ) {
        if (prompt.isBlank() || _isGeneratingMedia.value) return
        val s = strings

        if (!networkMonitor.checkCurrentConnection() || !isNetworkConnected.value) {
            _errorMessage.value = s.noInternetMessage
            return
        }

        _isGeneratingMedia.value = true
        _generatingMediaStatus.value = s.generatingVideoStatus
        _generatingMediaProgress.value = 0.05f
        _errorMessage.value = null

        viewModelScope.launch {
            var convId = _currentConversationId.value
            try {
                if (convId == null) {
                    val title = if (prompt.length > 25) prompt.take(25) + "..." else prompt
                    convId = repository.createConversation(title, AiMediaEngine.GEMINI_OMNI_MODEL_ID, currentUser.value?.email ?: "")
                    _currentConversationId.value = convId
                }

                // Save user request
                val userDisplayText = displayPrompt ?: prompt
                repository.saveMessage(
                    ChatMessageEntity(
                        conversationId = convId,
                        sender = "user",
                        text = userDisplayText,
                        timestamp = System.currentTimeMillis()
                    )
                )

                val result = withTimeout(130_000L) {
                    AiMediaEngine.generateVideo(
                        context = getApplication(),
                        rawPrompt = prompt,
                        aspectRatio = aspectRatio,
                        resolution = resolution,
                        endSeconds = endSeconds,
                        name = "Gemini Omni 1.2 Video",
                        strings = s,
                        previousInteractionId = lastVideoInteractionId,
                        preferredModel = AiMediaEngine.GEMINI_OMNI_MODEL_ID,
                        onStatusUpdate = { status -> _generatingMediaStatus.value = status },
                        onProgressUpdate = { prog ->
                            val cur = _generatingMediaProgress.value ?: 0f
                            if (prog > cur) _generatingMediaProgress.value = prog.coerceIn(0f, 0.99f)
                        }
                    )
                }
                _generatingMediaProgress.value = 1.0f
                if (!result.interactionId.isNullOrBlank()) {
                    lastVideoInteractionId = result.interactionId
                }

                repository.saveMessage(
                    ChatMessageEntity(
                        conversationId = convId,
                        sender = "model",
                        text = s.videoSentSuccessText,
                        imageUri = result.thumbnailUri,
                        mediaUri = result.mediaUri,
                        mediaType = "video",
                        mediaName = s.aiVideoMediaName,
                        timestamp = System.currentTimeMillis()
                    )
                )
                _memoryNotification.value = s.videoDoneNotif
                notificationHelper.showAiVideoReadyNotification(prompt, result.mediaUri)
            } catch (e: TimeoutCancellationException) {
                val errText = s.mediaVideoTimedOut
                _errorMessage.value = errText
                if (convId != null) {
                    repository.saveMessage(
                        ChatMessageEntity(
                            conversationId = convId,
                            sender = "model",
                            text = "⚠️ $errText",
                            isError = true,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val isNetworkError = !isNetworkConnected.value ||
                        !networkMonitor.checkCurrentConnection() ||
                        e is java.net.UnknownHostException ||
                        e is java.net.ConnectException ||
                        e is java.net.SocketTimeoutException ||
                        (e is java.io.IOException && (
                            e.message == s.noInternetMessage ||
                            e.message?.contains("اتصال بالإنترنت") == true ||
                            e.message?.contains("internet connection", ignoreCase = true) == true
                        )) ||
                        e.message?.contains("Unable to resolve host") == true
                val errText = if (isNetworkError) {
                    s.noInternetMessage
                } else {
                    s.videoGenFailedError(e.message ?: e.localizedMessage ?: "")
                }
                _errorMessage.value = errText
                if (convId != null) {
                    repository.saveMessage(
                        ChatMessageEntity(
                            conversationId = convId,
                            sender = "model",
                            text = "⚠️ $errText",
                            isError = true,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            } finally {
                _isGeneratingMedia.value = false
                _generatingMediaStatus.value = null
                _generatingMediaProgress.value = null
            }
        }
    }

    fun triggerDailyInspirationNotification() {
        val sampleTips = strings.dailyInspirationTips
        if (sampleTips.isNotEmpty()) {
            val selected = sampleTips.random()
            notificationHelper.showDailyInspirationNotification(selected.first, selected.second)
        }
    }

    fun sendGeneratedVideoMessage(videoUri: String, thumbUri: String, prompt: String) {
        val s = strings
        viewModelScope.launch {
            var convId = _currentConversationId.value
            if (convId == null) {
                val title = if (prompt.length > 25) prompt.take(25) + "..." else prompt
                convId = repository.createConversation(title, AiMediaEngine.GEMINI_OMNI_MODEL_ID, currentUser.value?.email ?: "")
                _currentConversationId.value = convId
            }

            // Save user request
            repository.saveMessage(
                ChatMessageEntity(
                    conversationId = convId,
                    sender = "user",
                    text = s.userVideoPromptMsg(prompt),
                    timestamp = System.currentTimeMillis()
                )
            )

            // Save video response
            repository.saveMessage(
                ChatMessageEntity(
                    conversationId = convId,
                    sender = "model",
                    text = s.videoSentSuccessText,
                    imageUri = thumbUri,
                    mediaUri = videoUri,
                    mediaType = "video",
                    mediaName = s.aiVideoMediaName,
                    timestamp = System.currentTimeMillis()
                )
            )
            _memoryNotification.value = s.videoInsertedNotif
        }
    }

    fun sendGeneratedImageMessage(imageUri: String, prompt: String) {
        val s = strings
        viewModelScope.launch {
            var convId = _currentConversationId.value
            if (convId == null) {
                val title = if (prompt.length > 25) prompt.take(25) + "..." else prompt
                convId = repository.createConversation(title, "magic-hour-ai-image", currentUser.value?.email ?: "")
                _currentConversationId.value = convId
            }

            repository.saveMessage(
                ChatMessageEntity(
                    conversationId = convId,
                    sender = "user",
                    text = s.userImagePromptMsg(prompt),
                    timestamp = System.currentTimeMillis()
                )
            )

            repository.saveMessage(
                ChatMessageEntity(
                    conversationId = convId,
                    sender = "model",
                    text = s.imageSentSuccessText,
                    imageUri = imageUri,
                    mediaUri = imageUri,
                    mediaType = "image",
                    mediaName = s.aiImageMediaName,
                    timestamp = System.currentTimeMillis()
                )
            )
            _memoryNotification.value = s.imageInsertedNotif
        }
    }

    fun clearAuthError() {
        authRepository.clearError()
    }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.unregister()
        speechHelper.stopListening()
        ttsHelper.shutdown()
        audioRecorderHelper.cancelRecording()
        audioPlayerHelper.release()
    }
}
