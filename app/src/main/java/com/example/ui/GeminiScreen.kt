package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbDownAlt
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbUpAlt
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.ChatMessageEntity
import com.example.data.db.ConversationEntity
import com.example.data.repository.GoogleUser
import com.example.ui.components.AppShareDownloadDialog
import com.example.ui.components.AttachmentPreviewBox
import com.example.ui.components.AttachmentSelectionSheet
import com.example.ui.components.AudioMessageCard
import com.example.ui.components.DocumentMessageCard
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.components.FullscreenVideoPlayerDialog
import com.example.ui.components.GeminiImageStudioDialog
import com.example.ui.components.GeminiLiveDialog
import com.example.ui.components.GeminiMemoryDialog
import com.example.ui.components.GeminiVideoStudioDialog
import com.example.ui.components.NativeVideoPlayerView
import com.example.ui.components.GeminiSparkleIcon
import com.example.ui.components.GoogleSignInDialog
import com.example.ui.components.MarkdownContent
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WifiOff
import com.example.data.model.LanguageDialect
import com.example.data.model.LanguageRepository
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppStrings
import com.example.localization.LocalizedSuggestion
import com.example.ui.components.AppLanguageDialog
import com.example.ui.components.LanguageDialectDialog
import com.example.ui.components.WebSearchSourcesCard
import com.example.ui.components.ModelSelectorDialog
import com.example.ui.components.NotificationSettingsDialog
import com.example.ui.components.RainbowTriangleLogo
import com.example.ui.components.ShareExportDialog
import com.example.ui.components.ShareExportType
import com.example.ui.components.SuggestionChipsGrid
import com.example.ui.components.ThemeSelectionDialog
import com.example.ui.components.VideoMessageCard
import com.example.ui.components.availableModels
import com.example.ui.theme.GeminiBlue
import com.example.ui.theme.GeminiPink
import com.example.ui.theme.GeminiPurple
import com.example.ui.viewmodel.LiveCallState
import com.example.util.AiMediaEngine
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.ChatViewModel
import com.example.util.AttachmentItem
import com.example.util.AttachmentMediaType
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val conversations by viewModel.filteredConversations.collectAsStateWithLifecycle()
    val currentConvId by viewModel.currentConversationId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val selectedModelId by viewModel.selectedModelId.collectAsStateWithLifecycle()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val selectedImageUri by viewModel.selectedImageUri.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isWebSearching by viewModel.isWebSearching.collectAsStateWithLifecycle()
    val isWebSearchEnabled by viewModel.isWebSearchEnabled.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val recognizedText by viewModel.recognizedText.collectAsStateWithLifecycle()
    val speakingMessageId by viewModel.speakingMessageId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val activeMemoriesCount by viewModel.activeMemoriesCount.collectAsStateWithLifecycle()
    val memoryNotification by viewModel.memoryNotification.collectAsStateWithLifecycle()

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val savedAccounts by viewModel.savedAccounts.collectAsStateWithLifecycle()
    val cancelNotification by viewModel.cancelNotification.collectAsStateWithLifecycle()
    val lastLoginTimestamp by viewModel.lastLoginTimestamp.collectAsStateWithLifecycle()
    val isSigningIn by viewModel.isSigningIn.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    LaunchedEffect(cancelNotification) {
        cancelNotification?.let { msg ->
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearCancelNotification()
        }
    }

    // Smooth fade-in animation for the chat screen when it loads after the user logs in
    val chatFadeInAlpha = remember { Animatable(if (currentUser != null) 0f else 1f) }
    val chatFadeInOffsetY = remember { Animatable(if (currentUser != null) 20f else 0f) }

    LaunchedEffect(lastLoginTimestamp, currentUser?.id) {
        if (currentUser != null && lastLoginTimestamp > 0L) {
            chatFadeInAlpha.snapTo(0f)
            chatFadeInOffsetY.snapTo(20f)
            launch {
                chatFadeInAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 650,
                        easing = FastOutSlowInEasing
                    )
                )
            }
            launch {
                chatFadeInOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = 650,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        } else {
            chatFadeInAlpha.snapTo(1f)
            chatFadeInOffsetY.snapTo(0f)
        }
    }

    val selectedAttachment by viewModel.selectedAttachment.collectAsStateWithLifecycle()
    val isRecordingVoice by viewModel.isRecordingVoice.collectAsStateWithLifecycle()
    val recordingDuration by viewModel.recordingDuration.collectAsStateWithLifecycle()
    val isAudioPlaying by viewModel.isAudioPlaying.collectAsStateWithLifecycle()
    val currentPlayingAudioUri by viewModel.currentPlayingAudioUri.collectAsStateWithLifecycle()
    val audioPlaybackProgress by viewModel.audioPlaybackProgress.collectAsStateWithLifecycle()

    var showModelDialog by remember { mutableStateOf(false) }
    var showLiveDialog by remember { mutableStateOf(false) }
    var showMemoryDialog by remember { mutableStateOf(false) }
    var showGoogleSignInDialog by remember { mutableStateOf(!viewModel.hasChosenAuth) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showClearAllConfirmDialog by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showVideoStudioDialog by remember { mutableStateOf(false) }
    var videoStudioInitialPrompt by remember { mutableStateOf("") }
    var showImageStudioDialog by remember { mutableStateOf(false) }
    var imageStudioInitialPrompt by remember { mutableStateOf("") }
    var shareDialogData by remember { mutableStateOf<ShareDialogData?>(null) }
    var showNotificationSettingsDialog by remember { mutableStateOf(false) }
    var showAppShareDownloadDialog by remember { mutableStateOf(false) }
    var showLanguageDialectDialog by remember { mutableStateOf(false) }
    var showAppLanguageDialog by remember { mutableStateOf(false) }
    var unregisteredAccountFromPicker by remember { mutableStateOf<String?>(null) }

    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val selectedDialect by viewModel.selectedDialect.collectAsStateWithLifecycle()
    val isNetworkConnected by viewModel.isNetworkConnected.collectAsStateWithLifecycle()

    val liveCallState by viewModel.liveCallState.collectAsStateWithLifecycle()
    val liveCurrentText by viewModel.liveCurrentText.collectAsStateWithLifecycle()
    val liveSoundLevel by viewModel.liveSoundLevel.collectAsStateWithLifecycle()

    // System Notification Permission Launcher (Android 13+)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(context, strings.notifPermissionGrantedToast, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, strings.notifPermissionOptionalToast, Toast.LENGTH_SHORT).show()
        }
    }

    val isGeneratingMedia by viewModel.isGeneratingMedia.collectAsStateWithLifecycle()
    val generatingMediaStatus by viewModel.generatingMediaStatus.collectAsStateWithLifecycle()
    val generatingMediaProgress by viewModel.generatingMediaProgress.collectAsStateWithLifecycle()

    var showDeleteCurrentConvDialog by remember { mutableStateOf(false) }
    var showSearchConversationsDialog by remember { mutableStateOf(false) }
    var dialogSearchQuery by remember { mutableStateOf("") }
    var fullscreenImageUri by remember { mutableStateOf<String?>(null) }
    var fullscreenVideoUri by remember { mutableStateOf<String?>(null) }
    var fullscreenVideoThumb by remember { mutableStateOf<String?>(null) }
    var fullscreenVideoText by remember { mutableStateOf<String?>(null) }

    // Media Picker for images
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.selectAttachment(uri)
        }
    }

    // Android Native System Account Chooser Launcher (Google Accounts on this Phone)
    val systemAccountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val email = result.data?.getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_NAME)
            if (!email.isNullOrBlank()) {
                val displayName = email.substringBefore("@")
                    .replace(".", " ")
                    .split(" ")
                    .joinToString(" ") { part ->
                        part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    }
                scope.launch {
                    val isRegistered = viewModel.verifyAccountRegistered(email)
                    if (isRegistered) {
                        viewModel.addDeviceAccount(email, displayName)
                        Toast.makeText(context, strings.signedInGoogleToast(email), Toast.LENGTH_SHORT).show()
                        showGoogleSignInDialog = false
                    } else {
                        unregisteredAccountFromPicker = email
                    }
                }
            }
        }
    }

    fun launchSystemAccountPicker() {
        try {
            val intent = android.accounts.AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                null,
                null,
                null,
                null
            )
            systemAccountPickerLauncher.launch(intent)
        } catch (e: Exception) {
            viewModel.signInWithGoogle(context)
        }
    }

    // Live Voice Audio Permission Launcher
    val liveAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showLiveDialog = true
            viewModel.startLiveSession()
        } else {
            Toast.makeText(context, strings.micPermissionLiveToast, Toast.LENGTH_SHORT).show()
        }
    }

    fun launchLiveVoiceSession() {
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasAudioPermission) {
            showLiveDialog = true
            viewModel.startLiveSession()
        } else {
            liveAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        }
    }

    // Media Picker for videos
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.selectAttachment(uri)
        }
    }

    // Document / PDF Picker
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            viewModel.selectAttachment(uri)
        }
    }

    // Audio Permission Request for Speech-to-text
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startListening()
        } else {
            Toast.makeText(context, strings.micPermissionDictationToast, Toast.LENGTH_SHORT).show()
        }
    }

    // Audio Permission Request for Voice Note Recording
    val voiceRecordingPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startVoiceRecording()
        } else {
            Toast.makeText(context, strings.micPermissionVoiceNoteToast, Toast.LENGTH_SHORT).show()
        }
    }

    // زر الرجوع: إغلاق القائمة، أو إلغاء التفكير (كانسل)، أو العودة للمحادثة القديمة
    BackHandler(enabled = drawerState.isOpen || isLoading || (currentConvId == null && conversations.isNotEmpty())) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (isLoading) {
            viewModel.cancelOngoingResponse()
        } else if (currentConvId == null && conversations.isNotEmpty()) {
            viewModel.revertToPreviousConversation()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.widthIn(max = 320.dp)
            ) {
                DrawerContent(
                    conversations = conversations,
                    currentConversationId = currentConvId,
                    searchQuery = searchQuery,
                    currentUser = currentUser,
                    themeMode = themeMode,
                    onSearchQueryChanged = viewModel::onSearchQueryChanged,
                    onSelectConversation = { id ->
                        viewModel.selectConversation(id)
                        scope.launch { drawerState.close() }
                    },
                    onNewChat = {
                        viewModel.startNewConversation()
                        scope.launch { drawerState.close() }
                    },
                    onDeleteConversation = viewModel::deleteConversation,
                    onClearAll = { showClearAllConfirmDialog = true },
                    selectedModelId = selectedModelId,
                    activeMemoriesCount = activeMemoriesCount,
                    onOpenMemory = {
                        showMemoryDialog = true
                        scope.launch { drawerState.close() }
                    },
                    onSummarizeCurrentConversation = {
                        viewModel.summarizeCurrentConversationToMemory()
                        scope.launch { drawerState.close() }
                    },
                    onOpenGoogleSignIn = {
                        showGoogleSignInDialog = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenThemeSelector = {
                        showThemeDialog = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenNotificationSettings = {
                        showNotificationSettingsDialog = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenAppShareDownload = {
                        showAppShareDownloadDialog = true
                        scope.launch { drawerState.close() }
                    },
                    selectedDialect = selectedDialect,
                    onOpenLanguageDialect = {
                        showLanguageDialectDialog = true
                        scope.launch { drawerState.close() }
                    },
                    currentLanguage = currentLanguage,
                    onOpenAppLanguage = {
                        showAppLanguageDialog = true
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            RainbowTriangleLogo(size = 24.dp, animated = false)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Chat Flash",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            // Model Picker Pill
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { showModelDialog = true }
                                    .testTag("model_selector_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    val currentModel = availableModels.find { it.id == selectedModelId }
                                    Text(
                                        text = currentModel?.name?.replace("Chat Flash ", "")?.replace("Gemini ", "") ?: "Flash",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = strings.chooseModelDesc,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("drawer_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = strings.drawerMenuDesc
                            )
                        }
                    },
                    actions = {
                        // Cancel button in top bar while thinking
                        if (isLoading) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.cancelOngoingResponse() }
                                    .testTag("topbar_cancel_thinking_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = strings.cancel,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = strings.cancelThinkingTopbar,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }

                        // Direct AI Video Studio (Omni 1.2 • 1080p • 15s) Action Button
                        IconButton(
                            onClick = {
                                viewModel.selectModel(AiMediaEngine.GEMINI_OMNI_MODEL_ID)
                                videoStudioInitialPrompt = inputText
                                showVideoStudioDialog = true
                            },
                            modifier = Modifier.testTag("topbar_video_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = strings.videoStudioDesc,
                                tint = Color(0xFFEA4335)
                            )
                        }

                        // Instant App Language Toggle Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showAppLanguageDialog = true }
                                .testTag("topbar_language_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = strings.switchLanguage,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = currentLanguage.code.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Google One-Tap Sign-In / Account Action Button
                        IconButton(
                            onClick = { showGoogleSignInDialog = true },
                            modifier = Modifier.testTag("google_auth_action_button")
                        ) {
                            if (currentUser != null) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.sweepGradient(
                                                listOf(
                                                    Color(0xFF4285F4),
                                                    Color(0xFF34A853),
                                                    Color(0xFFFBBC05),
                                                    Color(0xFFEA4335),
                                                    Color(0xFF4285F4)
                                                )
                                            )
                                        )
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = currentUser?.displayName?.take(1)?.uppercase() ?: "G",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, Color(0xFF4285F4).copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_google_logo),
                                            contentDescription = strings.googleSignInDesc,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = strings.signInShort,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // Persistent Memory Button
                        IconButton(
                            onClick = { showMemoryDialog = true },
                            modifier = Modifier.testTag("gemini_memory_action_button")
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = strings.memoryIconDesc,
                                    tint = if (activeMemoriesCount > 0) GeminiPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (activeMemoriesCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(GeminiPink),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (activeMemoriesCount > 9) "9+" else activeMemoriesCount.toString(),
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Gemini Live Button
                        IconButton(
                            onClick = {
                                launchLiveVoiceSession()
                            },
                            modifier = Modifier.testTag("gemini_live_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = strings.liveVoiceDesc,
                                tint = GeminiPurple
                            )
                        }

                        // AI Image Studio Action Button
                        IconButton(
                            onClick = {
                                imageStudioInitialPrompt = ""
                                showImageStudioDialog = true
                            },
                            modifier = Modifier.testTag("topbar_image_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = strings.imageStudioDesc,
                                tint = GeminiBlue
                            )
                        }

                        // Search Conversations Action Button
                        IconButton(
                            onClick = { showSearchConversationsDialog = true },
                            modifier = Modifier.testTag("search_conversations_topbar_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = strings.searchChatsDesc,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Delete / Cancel Current Conversation Button
                        if (currentConvId != null || messages.isNotEmpty()) {
                            IconButton(
                                onClick = { showDeleteCurrentConvDialog = true },
                                modifier = Modifier.testTag("delete_current_conversation_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = strings.deleteCurrentChatDesc,
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.9f)
                                )
                            }
                        }

                        // Export / Share Full Conversation Button
                        if (messages.isNotEmpty()) {
                            val currentConv = conversations.firstOrNull { it.id == currentConvId }
                            IconButton(
                                onClick = {
                                    shareDialogData = ShareDialogData(
                                        title = strings.exportFullChatTitle,
                                        responseText = formatConversationTranscript(currentConv?.title, messages, strings),
                                        exportType = ShareExportType.CONVERSATION
                                    )
                                },
                                modifier = Modifier.testTag("export_chat_action_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = strings.shareChatDesc,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Theme Mode Action Button
                        IconButton(
                            onClick = { showThemeDialog = true },
                            modifier = Modifier.testTag("theme_mode_action_button")
                        ) {
                            Icon(
                                imageVector = when (themeMode) {
                                    ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                                    ThemeMode.DARK -> Icons.Default.DarkMode
                                    ThemeMode.LIGHT -> Icons.Default.LightMode
                                },
                                contentDescription = strings.appThemeDesc,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Notification Settings Action Button
                        IconButton(
                            onClick = { showNotificationSettingsDialog = true },
                            modifier = Modifier.testTag("notifications_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = strings.notificationsDesc,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // New Chat Button
                        IconButton(
                            onClick = { viewModel.startNewConversation() },
                            modifier = Modifier.testTag("new_chat_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = strings.newChat
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                ChatInputBar(
                    inputText = inputText,
                    onInputTextChanged = viewModel::onInputTextChanged,
                    selectedAttachment = selectedAttachment,
                    onClearAttachment = viewModel::clearAttachment,
                    onOpenAttachmentMenu = { showAttachmentSheet = true },
                    isListening = isListening,
                    onToggleVoice = {
                        if (isListening) {
                            viewModel.stopListening()
                        } else {
                            recordAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    isRecordingVoice = isRecordingVoice,
                    recordingDuration = recordingDuration,
                    onStopAndAttachVoice = viewModel::stopVoiceRecordingAndAttach,
                    onCancelVoiceRecording = viewModel::cancelVoiceRecording,
                    onSendMessage = {
                        viewModel.sendMessage()
                    },
                    isLoading = isLoading || isGeneratingMedia,
                    onCancelResponse = { viewModel.cancelOngoingResponse() },
                    isWebSearchEnabled = isWebSearchEnabled,
                    onToggleWebSearch = viewModel::toggleWebSearch,
                    onOpenImageStudio = {
                        imageStudioInitialPrompt = inputText
                        showImageStudioDialog = true
                    },
                    onOpenVideoStudio = {
                        videoStudioInitialPrompt = inputText
                        showVideoStudioDialog = true
                    }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .graphicsLayer {
                        alpha = chatFadeInAlpha.value
                        translationY = chatFadeInOffsetY.value
                    }
                    .testTag("chat_screen_content_box")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Direct Top Quick Strip for Gemini Omni 1.2 Flash (1080p • 15s) & Studios
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("topbar_direct_quick_strip"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Direct Omni 1.2 Flash Video (1080p • 15s) Pill
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    viewModel.selectModel(AiMediaEngine.GEMINI_OMNI_MODEL_ID)
                                    videoStudioInitialPrompt = inputText
                                    showVideoStudioDialog = true
                                }
                                .testTag("topbar_omni_video_direct_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFEA4335).copy(alpha = 0.13f),
                                border = BorderStroke(1.1.dp, Color(0xFFEA4335).copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Movie,
                                        contentDescription = strings.videoStudioDesc,
                                        tint = Color(0xFFEA4335),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.topbarDirectOmniVideo,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFEA4335)
                                    )
                                }
                            }
                        }

                        // Direct Switch to Gemini Omni 1.2 Flash Mode
                        val isOmniSelected = selectedModelId == AiMediaEngine.GEMINI_OMNI_MODEL_ID
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    if (isOmniSelected) {
                                        viewModel.selectModel("gemini-3.8-flash")
                                    } else {
                                        viewModel.selectModel(AiMediaEngine.GEMINI_OMNI_MODEL_ID)
                                    }
                                }
                                .testTag("topbar_select_omni_mode_chip"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isOmniSelected) {
                                    GeminiPurple.copy(alpha = 0.18f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isOmniSelected) GeminiPurple else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isOmniSelected) Icons.Default.Check else Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (isOmniSelected) GeminiPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = strings.topbarOmniModeChip,
                                        fontSize = 12.sp,
                                        fontWeight = if (isOmniSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isOmniSelected) GeminiPurple else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Direct AI Image Studio Chip
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    imageStudioInitialPrompt = inputText
                                    showImageStudioDialog = true
                                }
                                .testTag("topbar_direct_image_chip"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = GeminiBlue.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, GeminiBlue.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = strings.imageStudioDesc,
                                        tint = GeminiBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = strings.topbarImageChip,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GeminiBlue
                                    )
                                }
                            }
                        }
                    }

                    // Offline Network Warning Banner
                    AnimatedVisibility(visible = !isNetworkConnected) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFD32F2F).copy(alpha = 0.14f),
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFD32F2F).copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .testTag("offline_warning_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFD32F2F).copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WifiOff,
                                        contentDescription = strings.noConnectionDesc,
                                        tint = Color(0xFFD32F2F),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = strings.noInternetMessage,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD32F2F)
                                )
                            }
                        }
                    }

                    // Guest Mode Warning Banner
                    AnimatedVisibility(visible = currentUser?.isGuest == true) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showGoogleSignInDialog = true }
                                .testTag("guest_warning_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.guestBannerText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF10B981)
                                ) {
                                    Text(
                                        text = strings.createAccountShort,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Memory Notification Banner (if any)
                    AnimatedVisibility(visible = memoryNotification != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GeminiPurple.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GeminiPurple.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = GeminiPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = memoryNotification ?: "",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(
                                        onClick = {
                                            viewModel.clearMemoryNotification()
                                            showMemoryDialog = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) {
                                        Text(strings.manage, fontSize = 12.sp, color = GeminiPurple, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { viewModel.clearMemoryNotification() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = strings.close,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Main chat or empty view
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        if (messages.isEmpty() && !isLoading && !isGeneratingMedia) {
                            EmptyChatWelcomeView(
                                currentUser = currentUser,
                                conversations = conversations,
                                onSelectConversation = { id ->
                                    viewModel.selectConversation(id)
                                },
                                onOpenDrawer = {
                                    scope.launch { drawerState.open() }
                                },
                                onOpenGoogleSignIn = { showGoogleSignInDialog = true },
                                onSuggestionClick = { suggestion ->
                                    when (suggestion.actionType) {
                                        "video" -> {
                                            videoStudioInitialPrompt = suggestion.prompt
                                            showVideoStudioDialog = true
                                        }
                                        "image" -> {
                                            imageStudioInitialPrompt = suggestion.prompt
                                            showImageStudioDialog = true
                                        }
                                        else -> {
                                            viewModel.sendMessage(customPrompt = suggestion.prompt)
                                        }
                                    }
                                }
                            )
                        } else {
                            val listState = rememberLazyListState()
                            val coroutineScope = rememberCoroutineScope()
                            LaunchedEffect(messages.size, isLoading, isGeneratingMedia) {
                                if (messages.isNotEmpty()) {
                                    val totalCount = messages.size + (if (activeMemoriesCount > 0) 1 else 0) + (if (isLoading || isGeneratingMedia) 1 else 0)
                                    listState.animateScrollToItem(maxOf(0, totalCount - 1))
                                }
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(top = 8.dp, bottom = 64.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Persistent Memory Active Pill
                                if (activeMemoriesCount > 0) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { showMemoryDialog = true }
                                                .padding(bottom = 4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Psychology,
                                                    contentDescription = null,
                                                    tint = GeminiPurple,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = strings.activeMemoryPill(activeMemoriesCount),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                items(messages, key = { it.id }) { message ->
                                    val msgIndex = messages.indexOf(message)
                                    val precedingQuestion = if (message.sender != "user" && msgIndex > 0) {
                                        messages.subList(0, msgIndex).lastOrNull { it.sender == "user" }?.text
                                    } else null

                                    ChatMessageItem(
                                        message = message,
                                        isSpeaking = speakingMessageId == message.id,
                                        onSpeak = { viewModel.speakMessage(message.id, message.text) },
                                        onCopy = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Chat Flash", message.text))
                                            Toast.makeText(context, strings.copiedResponseToast, Toast.LENGTH_SHORT).show()
                                        },
                                        onShare = {
                                            shareDialogData = ShareDialogData(
                                                title = strings.shareExportResponseTitle,
                                                responseText = message.text,
                                                questionText = precedingQuestion,
                                                exportType = ShareExportType.RESPONSE_ONLY
                                            )
                                        },
                                        onRegenerate = { viewModel.regenerateLastResponse() },
                                        onFeedback = { thumbsUp ->
                                            val newValue = if (message.thumbsUp == thumbsUp) null else thumbsUp
                                            viewModel.updateFeedback(message.id, newValue)
                                        },
                                        isAudioPlaying = isAudioPlaying,
                                        currentPlayingAudioUri = currentPlayingAudioUri,
                                        audioPlaybackProgress = audioPlaybackProgress,
                                        onPlayAudio = viewModel::playAudio,
                                        onPauseAudio = viewModel::pauseAudio,
                                        onImageClick = { fullscreenImageUri = it },
                                        onVideoClick = { uri, thumb ->
                                            fullscreenVideoUri = uri
                                            fullscreenVideoThumb = thumb
                                            fullscreenVideoText = message.text
                                        }
                                    )
                                }

                                if (isLoading) {
                                    item {
                                        GeminiThinkingIndicator(
                                            isWebSearching = isWebSearching,
                                            onCancel = { viewModel.cancelOngoingResponse() }
                                        )
                                    }
                                }

                                if (isGeneratingMedia) {
                                    item {
                                        AiMediaGeneratingIndicator(
                                            status = generatingMediaStatus,
                                            progress = generatingMediaProgress
                                        )
                                    }
                                }
                            }

                            // Quick scroll to bottom button if user scrolled up
                            val showScrollToBottom by remember {
                                derivedStateOf {
                                    val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                    val totalItems = listState.layoutInfo.totalItemsCount
                                    totalItems > 3 && lastVisible < totalItems - 2
                                }
                            }

                            if (showScrollToBottom) {
                                FloatingActionButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(maxOf(0, listState.layoutInfo.totalItemsCount - 1))
                                        }
                                    },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp)
                                        .size(40.dp),
                                    shape = CircleShape,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = strings.scrollToBottomDesc,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Attachment Selection Modal Sheet
    if (showAttachmentSheet) {
        AttachmentSelectionSheet(
            onDismiss = { showAttachmentSheet = false },
            onPickImage = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onPickVideo = {
                videoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            },
            onPickDocument = {
                documentPickerLauncher.launch(
                    arrayOf(
                        "application/pdf",
                        "text/plain",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "*/*"
                    )
                )
            },
            onRecordVoice = {
                voiceRecordingPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
            },
            onOpenAiImageGenerator = {
                imageStudioInitialPrompt = inputText
                showImageStudioDialog = true
            },
            onOpenAiVideoGenerator = {
                videoStudioInitialPrompt = inputText
                showVideoStudioDialog = true
            }
        )
    }

    // Dedicated AI Image Studio Dialog
    if (showImageStudioDialog) {
        GeminiImageStudioDialog(
            initialPrompt = imageStudioInitialPrompt,
            onDismiss = { showImageStudioDialog = false },
            onSendImageToChat = { imageUri, prompt ->
                viewModel.sendGeneratedImageMessage(imageUri, prompt)
            }
        )
    }

    // Dedicated AI Video Studio Dialog
    if (showVideoStudioDialog) {
        GeminiVideoStudioDialog(
            initialPrompt = videoStudioInitialPrompt,
            onDismiss = { showVideoStudioDialog = false },
            onSendVideoToChat = { videoUri, thumbUri, prompt ->
                viewModel.sendGeneratedVideoMessage(videoUri, thumbUri, prompt)
            }
        )
    }

    // Fullscreen Image Viewer
    fullscreenImageUri?.let { uri ->
        FullscreenImageViewerDialog(
            imageUri = uri,
            title = strings.aiGeneratedImageTitle,
            onDismiss = { fullscreenImageUri = null }
        )
    }

    // Fullscreen Video Player
    fullscreenVideoUri?.let { uri ->
        FullscreenVideoPlayerDialog(
            videoUri = uri,
            thumbnailUri = fullscreenVideoThumb,
            title = strings.aiVideoTitle,
            dialogueText = fullscreenVideoText,
            onSpeakDialogue = { textToSpeak ->
                viewModel.speakMessage(-999L, textToSpeak)
            },
            onDismiss = {
                fullscreenVideoUri = null
                fullscreenVideoThumb = null
                fullscreenVideoText = null
            }
        )
    }

    // Model Selector Dialog
    if (showModelDialog) {
        ModelSelectorDialog(
            selectedModelId = selectedModelId,
            onModelSelected = viewModel::selectModel,
            onDismiss = { showModelDialog = false }
        )
    }

    // Gemini Live Voice Dialog
    if (showLiveDialog) {
        GeminiLiveDialog(
            callState = liveCallState,
            currentText = liveCurrentText,
            soundLevel = liveSoundLevel,
            onToggleMic = { viewModel.toggleLiveMic() },
            onDismiss = {
                viewModel.endLiveSession()
                showLiveDialog = false
            }
        )
    }

    // Persistent Memory Dialog
    if (showMemoryDialog) {
        GeminiMemoryDialog(
            memories = memories,
            onAddMemory = { text, category -> viewModel.addMemory(text, category) },
            onToggleMemory = { id, enabled -> viewModel.toggleMemory(id, enabled) },
            onDeleteMemory = { id -> viewModel.deleteMemory(id) },
            onClearAll = { viewModel.clearAllMemories() },
            onDismiss = { showMemoryDialog = false }
        )
    }

    // Delete Current Active Conversation Dialog
    if (showDeleteCurrentConvDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteCurrentConvDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = strings.deleteConvDialogTitle,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = strings.deleteConvDialogBody,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        currentConvId?.let { id ->
                            viewModel.deleteConversation(id)
                        }
                        viewModel.startNewConversation()
                        showDeleteCurrentConvDialog = false
                        Toast.makeText(context, strings.chatDeletedToast, Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text(strings.deleteConvConfirmButton, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCurrentConvDialog = false }) {
                    Text(strings.back)
                }
            }
        )
    }

    // Search Conversations Dialog
    if (showSearchConversationsDialog) {
        val filteredList = remember(dialogSearchQuery, conversations) {
            if (dialogSearchQuery.isBlank()) conversations
            else conversations.filter { it.title.contains(dialogSearchQuery, ignoreCase = true) }
        }

        AlertDialog(
            onDismissRequest = {
                showSearchConversationsDialog = false
                dialogSearchQuery = ""
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.searchChatsDialogTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = strings.chatsCountLabel(conversations.size),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = dialogSearchQuery,
                        onValueChange = { dialogSearchQuery = it },
                        placeholder = { Text(strings.searchKeywordPlaceholder, fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (dialogSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { dialogSearchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = strings.clear,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (dialogSearchQuery.isBlank()) strings.totalChatsSavedText(conversations.size) else strings.searchResultsCountText(filteredList.size, conversations.size),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (filteredList.isEmpty()) {
                            item {
                                Text(
                                    text = if (dialogSearchQuery.isNotBlank()) strings.noMatchingResultsInSearch else strings.noPreviousChats,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            items(filteredList, key = { it.id }) { conv ->
                                val isSelected = conv.id == currentConvId
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            viewModel.selectConversation(conv.id)
                                            showSearchConversationsDialog = false
                                            dialogSearchQuery = ""
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ChatBubbleOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = conv.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val dateLocale = Locale.forLanguageTag(currentLanguage.bcp47Tag)
                                                val dateStr = SimpleDateFormat("dd MMM, hh:mm a", dateLocale).format(Date(conv.updatedAt))
                                                Text(
                                                    text = dateStr,
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { viewModel.deleteConversation(conv.id) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = strings.deleteChat,
                                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSearchConversationsDialog = false
                        dialogSearchQuery = ""
                    }
                ) {
                    Text(strings.close)
                }
            }
        )
    }

    // Clear All Chats Confirmation Dialog
    if (showClearAllConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirmDialog = false },
            title = { Text(strings.clearAllChatsTitle) },
            text = { Text(strings.clearAllChatsConfirmText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllConversations()
                        showClearAllConfirmDialog = false
                    }
                ) {
                    Text(strings.deleteAllButton, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllConfirmDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Google One-Tap Sign-In / Account Chooser Dialog
    if (showGoogleSignInDialog) {
        GoogleSignInDialog(
            currentUser = currentUser,
            savedAccounts = savedAccounts,
            isSigningIn = isSigningIn,
            currentLanguage = currentLanguage,
            onSelectAppLanguage = viewModel::setAppLanguage,
            onSelectAccount = { user ->
                viewModel.selectAccount(user)
                showGoogleSignInDialog = false
            },
            onAddAccount = { name, email, avatarIndex ->
                viewModel.addAccount(name, email, avatarIndex)
                showGoogleSignInDialog = false
            },
            onSignInAsGuest = {
                viewModel.signInAsGuest()
                showGoogleSignInDialog = false
            },
            onRemoveAccount = { email ->
                viewModel.removeAccount(email)
            },
            onOneTapSignIn = {
                launchSystemAccountPicker()
            },
            onSignOut = {
                viewModel.signOut(context)
            },
            onVerifyAccountRegistered = { email ->
                viewModel.verifyAccountRegistered(email)
            },
            onDismiss = { showGoogleSignInDialog = false }
        )
    }

    // Modal when chosen account from phone system picker is not registered
    if (unregisteredAccountFromPicker != null) {
        val targetEmail = unregisteredAccountFromPicker ?: ""
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { unregisteredAccountFromPicker = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = strings.unregisteredAccountTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = strings.unregisteredAccountDesc(targetEmail),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        unregisteredAccountFromPicker = null
                        val displayName = targetEmail.substringBefore("@")
                            .replace(".", " ")
                            .split(" ")
                            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                        viewModel.createPermanentAccount(displayName, targetEmail)
                        Toast.makeText(context, strings.accountCreatedCloudToast, Toast.LENGTH_SHORT).show()
                        showGoogleSignInDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.createAccountShort, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { unregisteredAccountFromPicker = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Theme Mode Selection Dialog
    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = themeMode,
            onSelectTheme = { selectedMode ->
                viewModel.setThemeMode(selectedMode)
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    // Share & Export Dialog
    shareDialogData?.let { data ->
        ShareExportDialog(
            title = data.title,
            responseText = data.responseText,
            questionText = data.questionText,
            exportType = data.exportType,
            onDismiss = { shareDialogData = null }
        )
    }

    // Notification Settings Dialog
    if (showNotificationSettingsDialog) {
        NotificationSettingsDialog(
            notificationHelper = viewModel.notificationHelper,
            hasPermission = viewModel.notificationHelper.hasNotificationPermission(),
            onRequestPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    Toast.makeText(context, strings.notifPermissionSystemEnabledToast, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showNotificationSettingsDialog = false }
        )
    }

    // App Download & Share Dialog
    if (showAppShareDownloadDialog) {
        AppShareDownloadDialog(
            onDismiss = { showAppShareDownloadDialog = false }
        )
    }

    // Language & World Dialect Selection Dialog
    if (showLanguageDialectDialog) {
        LanguageDialectDialog(
            currentDialect = selectedDialect,
            onSelectDialect = { dialect ->
                viewModel.setDialect(dialect)
                Toast.makeText(context, strings.dialectSetToast(dialect.displayName(strings)), Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showLanguageDialectDialog = false }
        )
    }

    // App Interface Language Selection Dialog (Arabic RTL / English LTR)
    if (showAppLanguageDialog) {
        AppLanguageDialog(
            currentLanguage = currentLanguage,
            onLanguageSelected = viewModel::setAppLanguage,
            onDismiss = { showAppLanguageDialog = false }
        )
    }

}

private data class ShareDialogData(
    val title: String,
    val responseText: String,
    val questionText: String? = null,
    val exportType: ShareExportType = ShareExportType.RESPONSE_ONLY
)

private fun formatConversationTranscript(
    title: String?,
    messages: List<ChatMessageEntity>,
    strings: AppStrings
): String {
    val sb = StringBuilder()
    sb.append("📋 ")
    sb.append(if (!title.isNullOrBlank()) title else strings.defaultConversationTitle)
    sb.append("\n──────────────────────\n\n")
    for (msg in messages) {
        val senderLabel = if (msg.sender == "user") strings.questionSenderLabel else "✨ Chat Flash"
        sb.append("$senderLabel:\n")
        sb.append(msg.text.trim())
        sb.append("\n\n")
    }
    sb.append("──────────────────────\n")
    sb.append(strings.exportedFromLabel)
    return sb.toString()
}

@Composable
fun EmptyChatWelcomeView(
    currentUser: GoogleUser? = null,
    conversations: List<ConversationEntity> = emptyList(),
    onSelectConversation: (Long) -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onOpenGoogleSignIn: () -> Unit = {},
    onSuggestionClick: (LocalizedSuggestion) -> Unit
) {
    val strings = LocalAppStrings.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))

            // Gemini Servers Connection Status Indicator Pill (Online/Offline)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF10B981).copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                modifier = Modifier
                    .padding(bottom = 14.dp)
                    .testTag("gemini_server_status_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.serverOnlineBadge,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
            }

            // Prismatic Multicolored Triangle Logo (Chat Flash Icon)
            RainbowTriangleLogo(
                size = 80.dp,
                animated = true,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Greeting text with vibrant prismatic gradient
            val greetingName = if (currentUser?.isGuest == true) {
                strings.guestTab
            } else {
                currentUser?.displayName?.takeIf { it.isNotBlank() }
            }
            Text(
                text = if (greetingName != null) strings.welcomeGreetingUser(greetingName) else strings.welcomeGreetingDefault,
                fontSize = if (greetingName != null) 28.sp else 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF4285F4),
                            Color(0xFF34A853),
                            Color(0xFFFBBC05),
                            Color(0xFFEA4335)
                        )
                    )
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = strings.welcomeTaglineDesc,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Quick One-Tap Google Sign-In Banner if not signed in
            if (currentUser == null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.2.dp, Color(0xFF4285F4).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenGoogleSignIn() }
                        .testTag("welcome_google_sign_in_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_google_logo),
                                contentDescription = "Google",
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.welcomeGoogleBannerTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.welcomeGoogleBannerSubtitle,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF4285F4),
                            contentColor = Color.White
                        ) {
                            Text(
                                text = strings.signInShort,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            } else {
                // Active Logged-in Google Account Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenGoogleSignIn() }
                        .testTag("welcome_active_user_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentUser.displayName.take(1).uppercase(),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (currentUser.isGuest) strings.guestTab else currentUser.displayName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = strings.loggedInDesc,
                                        tint = Color(0xFF34A853),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (currentUser.isGuest) strings.guestModeSubtitle else currentUser.email,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = strings.onlineBadge,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Recent Conversations History Card
            if (conversations.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("welcome_recent_conversations_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.recentChatsCount(conversations.size),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            TextButton(
                                onClick = onOpenDrawer,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(strings.viewAll, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        conversations.take(4).forEach { conv ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectConversation(conv.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = conv.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = strings.open,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Suggestions grid
            SuggestionChipsGrid(onSuggestionClick = onSuggestionClick)

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ChatMessageItem(
    message: ChatMessageEntity,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onRegenerate: () -> Unit,
    onFeedback: (Boolean) -> Unit,
    isAudioPlaying: Boolean = false,
    currentPlayingAudioUri: String? = null,
    audioPlaybackProgress: Float = 0f,
    onPlayAudio: (String) -> Unit = {},
    onPauseAudio: () -> Unit = {},
    onImageClick: (String) -> Unit = {},
    onVideoClick: (String, String?) -> Unit = { _, _ -> }
) {
    val isUser = message.sender == "user"
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_message_${message.id}"),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (!isUser) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .padding(top = 4.dp, end = 8.dp)
                        .size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        RainbowTriangleLogo(size = 20.dp)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        )
                    )
                    .background(
                        if (isUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // Attached Media preview (Video, PDF, Audio, Image)
                if (message.mediaType == "video" || (message.mediaUri != null && message.mediaType == "video")) {
                    VideoMessageCard(
                        uriString = message.mediaUri,
                        name = message.mediaName,
                        thumbnailUri = message.imageUri,
                        captionText = message.text,
                        onPlayVideoClick = {
                            message.mediaUri?.let { onVideoClick(it, message.imageUri) }
                        }
                    )
                } else if (message.mediaType == "pdf" || message.mediaType == "document") {
                    DocumentMessageCard(
                        uriString = message.mediaUri,
                        name = message.mediaName
                    )
                } else if (message.mediaType == "audio") {
                    AudioMessageCard(
                        uriString = message.mediaUri,
                        name = message.mediaName,
                        isPlaying = isAudioPlaying && currentPlayingAudioUri == message.mediaUri,
                        progress = if (currentPlayingAudioUri == message.mediaUri) audioPlaybackProgress else 0f,
                        onPlayPause = {
                            if (isAudioPlaying && currentPlayingAudioUri == message.mediaUri) {
                                onPauseAudio()
                            } else if (message.mediaUri != null) {
                                onPlayAudio(message.mediaUri)
                            }
                        }
                    )
                } else if (message.imageUri != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Column {
                            AsyncImage(
                                model = message.imageUri,
                                contentDescription = strings.aiGeneratedImageTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 180.dp, max = 260.dp)
                                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                    .clickable { onImageClick(message.imageUri) }
                            )

                            // Quick actions: Save to gallery, Fullscreen, Share
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Save to device gallery
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            val ok = com.example.util.MediaUtils.saveImageToGallery(context, Uri.parse(message.imageUri))
                                            if (ok) {
                                                Toast.makeText(context, strings.imageSavedGalleryToast, Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, strings.imageSavedFolderToast, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = strings.saveToGalleryButton,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = strings.saveToGalleryButton,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    // Zoom / Fullscreen
                                    IconButton(
                                        onClick = { onImageClick(message.imageUri) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ZoomIn,
                                            contentDescription = strings.zoomFullscreenDesc,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Share
                                    IconButton(
                                        onClick = {
                                            try {
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "image/*"
                                                    putExtra(Intent.EXTRA_STREAM, Uri.parse(message.imageUri))
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, strings.shareImageVia))
                                            } catch (_: Exception) {
                                                val textIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, strings.imageSharedPromo)
                                                }
                                                context.startActivity(Intent.createChooser(textIntent, strings.share))
                                            }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = strings.share,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Message Text
                if (isUser) {
                    Text(
                        text = message.text,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else {
                    MarkdownContent(
                        text = message.text,
                        textColor = MaterialTheme.colorScheme.onSurface
                    )

                    // Web Search Grounding Card
                    if (message.isWebSearchUsed || !message.webSearchSourcesJson.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        WebSearchSourcesCard(
                            sourcesJson = message.webSearchSourcesJson,
                            queriesJson = message.webSearchQueriesJson
                        )
                    }
                }
            }

            if (isUser) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp, start = 8.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = strings.youLabel,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Action Toolbar for Gemini response
        if (!isUser && !message.isError) {
            Row(
                modifier = Modifier
                    .padding(start = 32.dp, top = 4.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Copy Action
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(32.dp).testTag("action_copy_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = strings.copy,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Read aloud Action
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.size(32.dp).testTag("action_speak_${message.id}")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                        contentDescription = if (isSpeaking) strings.stopAudio else strings.readAloud,
                        tint = if (isSpeaking) GeminiBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }

                // Thumbs Up
                IconButton(
                    onClick = { onFeedback(true) },
                    modifier = Modifier.size(32.dp).testTag("action_thumbs_up_${message.id}")
                ) {
                    Icon(
                        imageVector = if (message.thumbsUp == true) Icons.Default.ThumbUp else Icons.Default.ThumbUpAlt,
                        contentDescription = strings.likeDesc,
                        tint = if (message.thumbsUp == true) GeminiBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Thumbs Down
                IconButton(
                    onClick = { onFeedback(false) },
                    modifier = Modifier.size(32.dp).testTag("action_thumbs_down_${message.id}")
                ) {
                    Icon(
                        imageVector = if (message.thumbsUp == false) Icons.Default.ThumbDown else Icons.Default.ThumbDownAlt,
                        contentDescription = strings.dislikeDesc,
                        tint = if (message.thumbsUp == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Share
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(32.dp).testTag("action_share_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = strings.share,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Regenerate
                IconButton(
                    onClick = onRegenerate,
                    modifier = Modifier.size(32.dp).testTag("action_regenerate_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = strings.regenerate,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GeminiThinkingIndicator(
    isWebSearching: Boolean = false,
    onCancel: () -> Unit = {}
) {
    val strings = LocalAppStrings.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("gemini_thinking_indicator"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isWebSearching) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF1A73E8).copy(alpha = 0.15f),
                border = BorderStroke(1.2.dp, Color(0xFF1A73E8).copy(alpha = 0.45f))
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = strings.searchingWeb,
                    tint = Color(0xFF1A73E8),
                    modifier = Modifier.padding(6.dp).size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1A73E8).copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color(0xFF1A73E8).copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "search_pulse")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.35f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(500),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "search_alpha"
                    )

                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1A73E8).copy(alpha = pulseAlpha))
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = strings.searchingShort,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A73E8)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Cancel button during web search
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onCancel() }
                    .testTag("cancel_search_thinking_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = strings.cancel,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.cancelThinkingTopbar,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        } else {
            GeminiSparkleIcon(size = 24.dp, animated = true)

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.aiThinking,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Cancel thinking button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onCancel() }
                    .testTag("cancel_thinking_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = strings.cancel,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.cancelThinkingButton,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
fun AiMediaGeneratingIndicator(status: String?, progress: Float? = null) {
    val strings = LocalAppStrings.current
    val infiniteTransition = rememberInfiniteTransition(label = "generating_progress")
    val fallbackAnimation by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress_val"
    )
    val displayProgress = (progress ?: fallbackAnimation).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("ai_media_generating_indicator")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RainbowTriangleLogo(size = 26.dp, animated = true)
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.2.dp, Color(0xFFEA4335).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = null,
                                tint = Color(0xFFEA4335),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.generatingVideoMagicHourTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Text(
                            text = "${(displayProgress * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEA4335)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { displayProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFFEA4335),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = status ?: strings.generatingVideoDefaultStatus,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ChatInputBar(
    inputText: String,
    onInputTextChanged: (String) -> Unit,
    selectedAttachment: AttachmentItem?,
    onClearAttachment: () -> Unit,
    onOpenAttachmentMenu: () -> Unit,
    isListening: Boolean,
    onToggleVoice: () -> Unit,
    isRecordingVoice: Boolean,
    recordingDuration: Int,
    onStopAndAttachVoice: () -> Unit,
    onCancelVoiceRecording: () -> Unit,
    onSendMessage: () -> Unit,
    isLoading: Boolean,
    onCancelResponse: () -> Unit = {},
    isWebSearchEnabled: Boolean = false,
    onToggleWebSearch: () -> Unit = {},
    onOpenImageStudio: () -> Unit = {},
    onOpenVideoStudio: () -> Unit = {}
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val strings = LocalAppStrings.current

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Attached media preview box
            AnimatedVisibility(visible = selectedAttachment != null) {
                selectedAttachment?.let { attachment ->
                    AttachmentPreviewBox(
                        attachment = attachment,
                        onClear = onClearAttachment
                    )
                }
            }

            if (isRecordingVoice) {
                // In-flight Voice Recording Bar
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, GeminiPink.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("voice_recording_dock")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Pulsing red recording dot
                            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                            val alpha by infiniteTransition.animateFloat(
                                initialValue = 0.3f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(600),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse_alpha"
                            )

                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEA4335).copy(alpha = alpha))
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            val minutes = recordingDuration / 60
                            val seconds = recordingDuration % 60
                            Text(
                                text = String.format(Locale.US, "%02d:%02d", minutes, seconds),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFFEA4335)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = strings.recordingVoiceLabel,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Cancel recording button
                            IconButton(
                                onClick = onCancelVoiceRecording,
                                modifier = Modifier.size(36.dp).testTag("cancel_voice_record_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = strings.cancelRecordingDesc,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // Finish & attach recording button
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(GeminiBlue)
                                    .clickable {
                                        onStopAndAttachVoice()
                                    }
                                    .testTag("finish_voice_record_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = strings.sendVoiceDesc,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Active Web Search Banner
                AnimatedVisibility(visible = isWebSearchEnabled) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1A73E8).copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, Color(0xFF1A73E8).copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .clickable { onToggleWebSearch() }
                            .testTag("active_web_search_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = Color(0xFF1A73E8),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.webSearchBannerActive,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1A73E8)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = strings.cancel,
                                tint = Color(0xFF1A73E8),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Floating Input Dock
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(
                        1.dp,
                        if (isListening) GeminiBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Multi-attachment button (Image, Video, PDF, Voice)
                        IconButton(
                            onClick = onOpenAttachmentMenu,
                            modifier = Modifier.size(38.dp).testTag("attach_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = strings.attachMediaDesc,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // AI Image Studio Launcher Button
                        IconButton(
                            onClick = onOpenImageStudio,
                            modifier = Modifier.size(38.dp).testTag("chat_input_image_studio_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(GeminiBlue.copy(alpha = 0.15f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = strings.imageStudioDesc,
                                    tint = GeminiBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // AI Video Studio Launcher Button
                        IconButton(
                            onClick = onOpenVideoStudio,
                            modifier = Modifier.size(38.dp).testTag("chat_input_video_studio_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEA4335).copy(alpha = 0.15f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = strings.mediaStudio,
                                    tint = Color(0xFFEA4335),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }



                        // Web Search Toggle Button (Google Search Grounding)
                        IconButton(
                            onClick = onToggleWebSearch,
                            modifier = Modifier.size(38.dp).testTag("web_search_toggle_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isWebSearchEnabled) Color(0xFF1A73E8).copy(alpha = 0.2f)
                                        else Color.Transparent
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = if (isWebSearchEnabled) strings.disableWebSearchDesc else strings.enableWebSearchDesc,
                                    tint = if (isWebSearchEnabled) Color(0xFF1A73E8) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Text Field
                        BasicTextField(
                            value = inputText,
                            onValueChange = onInputTextChanged,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp, vertical = 8.dp)
                                .testTag("chat_input_text_field"),
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                lineHeight = 20.sp
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (inputText.isNotBlank() || selectedAttachment != null) {
                                        onSendMessage()
                                        keyboard?.hide()
                                    }
                                }
                            ),
                            decorationBox = { innerTextField ->
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = if (isListening) strings.listeningNowPlaceholder else strings.askPlaceholder,
                                        color = if (isListening) GeminiBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        fontSize = 15.sp
                                    )
                                }
                                innerTextField()
                            }
                        )

                        // Voice Dictation Button
                        IconButton(
                            onClick = onToggleVoice,
                            modifier = Modifier.size(40.dp).testTag("mic_voice_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = strings.voiceInput,
                                tint = if (isListening) GeminiPink else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Send / Cancel Button
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .border(1.5.dp, MaterialTheme.colorScheme.error, CircleShape)
                                    .clickable { onCancelResponse() }
                                    .testTag("cancel_generation_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = strings.cancelThinkingButton,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            val canSend = (inputText.isNotBlank() || selectedAttachment != null)
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (canSend) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable(enabled = canSend) {
                                        onSendMessage()
                                        keyboard?.hide()
                                    }
                                    .testTag("send_message_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = strings.send,
                                    tint = if (canSend) MaterialTheme.colorScheme.onPrimary
                                           else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DrawerContent(
    conversations: List<ConversationEntity>,
    currentConversationId: Long?,
    searchQuery: String,
    currentUser: GoogleUser?,
    themeMode: ThemeMode,
    onSearchQueryChanged: (String) -> Unit,
    onSelectConversation: (Long) -> Unit,
    onNewChat: () -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onClearAll: () -> Unit,
    selectedModelId: String,
    activeMemoriesCount: Int,
    onOpenMemory: () -> Unit,
    onSummarizeCurrentConversation: () -> Unit,
    onOpenGoogleSignIn: () -> Unit,
    onOpenThemeSelector: () -> Unit,
    onOpenNotificationSettings: () -> Unit = {},
    onOpenAppShareDownload: () -> Unit = {},
    selectedDialect: LanguageDialect = LanguageRepository.ALL_DIALECTS.first(),
    onOpenLanguageDialect: () -> Unit = {},
    currentLanguage: AppLanguage = AppLanguage.ARABIC,
    onOpenAppLanguage: () -> Unit = {}
) {
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("drawer_content")
    ) {
        // App header in drawer
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            RainbowTriangleLogo(size = 32.dp, animated = true)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Chat Flash",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = strings.drawerSubtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // User Profile & Account Card in Drawer
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onOpenGoogleSignIn() }
                .testTag("drawer_user_profile_card")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF6366F1),
                                        Color(0xFFA855F7),
                                        Color(0xFFEC4899)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (currentUser?.displayName?.take(1) ?: "C").uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (currentUser?.isGuest == true) strings.guestModeTitle else (currentUser?.displayName?.takeIf { it.isNotBlank() } ?: strings.personalProfileTitle),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (currentUser?.isGuest == true)
                                strings.guestModeSubtitle
                            else if (currentUser != null && currentUser.email.isNotBlank() && !currentUser.email.contains("gmail", ignoreCase = true))
                                currentUser.email
                            else
                                strings.personalAccountSavedSubtitle,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (currentUser?.isGuest == true) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (currentUser?.isGuest == true) Color(0xFF10B981) else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (currentUser?.isGuest == true) Color.White else MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = if (currentUser?.isGuest == true) strings.createAccountShort else if (currentUser != null) strings.manage else strings.signInShort,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // New Chat Button
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onNewChat() }
                .testTag("drawer_new_chat_button")
        ) {
            Row(
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = strings.newChat,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search conversations bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = { Text(strings.searchConversationsPlaceholder, fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChanged("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = strings.clear,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("drawer_search_input_top")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Conversations Header with count badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.previousChats,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Text(
                    text = if (searchQuery.isNotBlank())
                        strings.chatsFoundCountLabel(conversations.size)
                    else
                        strings.chatsCountLabel(conversations.size),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Gemini Persistent Memory entry card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onOpenMemory() }
                .testTag("drawer_memory_button")
        ) {
            Row(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = GeminiPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.smartMemory,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.memoryCardSubtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GeminiPurple.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = strings.activeCountBadge(activeMemoriesCount),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GeminiPurple,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Quick action: Summarize current conversation to memory
        if (currentConversationId != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSummarizeCurrentConversation() }
                    .testTag("drawer_save_context_to_memory_button")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = GeminiBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.saveContextToMemory,
                        fontSize = 11.sp,
                        color = GeminiBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // App Interface Language Card in Drawer (Arabic RTL / English LTR)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenAppLanguage() }
                .testTag("drawer_app_language_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentLanguage.flag,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.appLanguageSetting,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentLanguage.nativeName,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = strings.changeLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // App Theme Mode Card in Drawer
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenThemeSelector() }
                .testTag("drawer_theme_mode_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (themeMode) {
                                ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                                ThemeMode.DARK -> Icons.Default.DarkMode
                                ThemeMode.LIGHT -> Icons.Default.LightMode
                            },
                            contentDescription = strings.appThemeDesc,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.themeSetting,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = themeMode.localizedTitle(strings),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = strings.switchLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Language & Dialects of the World Card in Drawer
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenLanguageDialect() }
                .testTag("drawer_language_dialect_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00C853).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = selectedDialect.flag,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.worldDialects,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = selectedDialect.displayName(strings),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = strings.changeLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00C853),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Notifications Settings Card in Drawer
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenNotificationSettings() }
                .testTag("drawer_notifications_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4285F4).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = strings.notifTitle,
                            tint = Color(0xFF4285F4),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.notifTitle,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.notifDrawerSubtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = strings.configureLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4285F4),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // App Download & Share Card in Drawer
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenAppShareDownload() }
                .testTag("drawer_app_share_download_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF059669).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = strings.shareDownloadApp,
                            tint = Color(0xFF059669),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.shareDownloadApp,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.shareDownloadSubtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = strings.share,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF059669),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))



        // Conversation history list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (conversations.isEmpty()) {
                item {
                    Text(
                        text = if (searchQuery.isNotBlank()) strings.noMatchingResults else strings.noPreviousChats,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(conversations, key = { it.id }) { conv ->
                    val isSelected = conv.id == currentConversationId

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant
                        else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectConversation(conv.id) }
                            .testTag("drawer_conversation_${conv.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = conv.title,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val dateLocale = Locale.forLanguageTag(currentLanguage.bcp47Tag)
                                    val dateStr = SimpleDateFormat("dd MMM, hh:mm a", dateLocale)
                                        .format(Date(conv.updatedAt))
                                    Text(
                                        text = dateStr,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onDeleteConversation(conv.id) },
                                modifier = Modifier.size(28.dp).testTag("delete_conversation_${conv.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = strings.deleteChat,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // Drawer Footer
        if (conversations.isNotEmpty()) {
            TextButton(
                onClick = onClearAll,
                modifier = Modifier.fillMaxWidth().testTag("drawer_clear_all_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.clearAllChats,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
        }
    }
}
