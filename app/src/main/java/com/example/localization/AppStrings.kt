package com.example.localization

import androidx.compose.runtime.compositionLocalOf
import com.example.ui.components.CHAT_FLASH_APP_URL

data class LocalizedSuggestion(
    val emoji: String,
    val title: String,
    val prompt: String,
    val actionType: String = "chat" // "image", "video", "chat"
)

/**
 * Complete UI String Dictionary contract for 100% dynamic multi-language support across 27 languages.
 */
interface AppStrings {
    val languageCode: String
    val appName: String
    val appTagline: String

    // Top Bar & Menus
    val newChat: String
    val switchLanguage: String
    val selectLanguageTitle: String
    val selectLanguageDesc: String
    val searchLanguagePlaceholder: String
    val regionBaseTitle: String
    val regionEuropeanTitle: String
    val regionAsianTitle: String
    val regionAfricaMiddleEastTitle: String
    val noLanguagesFound: String
    val aiModel: String
    val searchPrompt: String
    val chooseModelDesc: String
    val drawerMenuDesc: String
    val cancelThinkingTopbar: String
    val cancelThinkingButton: String
    val googleSignInDesc: String
    val signInShort: String
    val memoryIconDesc: String
    val liveVoiceDesc: String
    val videoStudioDesc: String
    val searchChatsDesc: String
    val deleteCurrentChatDesc: String
    val shareChatDesc: String
    val appThemeDesc: String
    val notificationsDesc: String
    val scrollToBottomDesc: String

    // Welcome Screen & Suggestions
    val welcomeTitle: String
    val welcomeSubtitle: String
    val serverOnlineBadge: String
    val welcomeGreetingDefault: String
    fun welcomeGreetingUser(name: String): String
    val welcomeTaglineDesc: String
    val welcomeGoogleBannerTitle: String
    val welcomeGoogleBannerSubtitle: String
    val onlineBadge: String
    val loggedInDesc: String
    fun recentChatsCount(count: Int): String
    val viewAll: String
    val open: String
    val suggestionSearch: String
    val suggestionImage: String
    val suggestionCode: String
    val suggestionDialect: String
    val suggestionsHeader: String
    val homeSuggestions: List<LocalizedSuggestion>

    // Chat Input Dock & Banners
    val inputHint: String
    val askPlaceholder: String
    val webSearch: String
    val webSearchActive: String
    val webSearchInactive: String
    val webSearchBannerActive: String
    val enableWebSearchDesc: String
    val disableWebSearchDesc: String
    val searchingWeb: String
    val searchingShort: String
    val aiThinking: String
    val generatingMedia: String
    val generatingVideoMagicHourTitle: String
    val generatingVideoDefaultStatus: String
    val voiceInput: String
    val listening: String
    val listeningNowPlaceholder: String
    val recordingVoiceLabel: String
    val cancelRecordingDesc: String
    val sendVoiceDesc: String
    val send: String
    val attachMedia: String
    val attachMediaDesc: String
    val liveVoiceChat: String
    val noInternetMessage: String
    val noConnectionDesc: String
    val guestBannerText: String
    val createAccountShort: String
    val manage: String
    val activeMemoryPillSuffix: String
    fun activeMemoryPill(count: Int): String
    val youLabel: String
    val likeDesc: String
    val dislikeDesc: String

    // Message Actions & Share
    val copy: String
    val copied: String
    val share: String
    val regenerate: String
    val readAloud: String
    val stopAudio: String
    val close: String
    val clear: String
    val done: String
    val back: String
    val switchLabel: String
    val changeLabel: String
    val configureLabel: String

    // Toasts & Permissions
    val notifPermissionGrantedToast: String
    val notifPermissionOptionalToast: String
    val notifPermissionSystemEnabledToast: String
    val micPermissionLiveToast: String
    val micPermissionDictationToast: String
    val micPermissionVoiceNoteToast: String
    val chatDeletedToast: String
    fun signedInGoogleToast(email: String): String
    fun dialectSetToast(dialectName: String): String
    val copiedResponseToast: String
    val exportFullChatTitle: String
    val shareExportResponseTitle: String
    val defaultConversationTitle: String
    val exportedFromLabel: String
    val questionSenderLabel: String

    // Web Search Grounding Card
    val webSourcesTitle: String
    val webSourcesSubtitle: String
    val visitPage: String
    val copyLink: String
    val searchQueries: String
    val sourcesCount: String
    val collapse: String
    val expand: String
    val openUrlFailedToast: String
    val linkCopiedToast: String
    val linkCopyFailedToast: String

    // Navigation Drawer
    val drawerSubtitle: String
    val previousChats: String
    val noPreviousChats: String
    val noMatchingResults: String
    val searchConversationsPlaceholder: String
    fun chatsCountLabel(count: Int): String
    fun chatsFoundCountLabel(count: Int): String
    val guestModeTitle: String
    val guestModeSubtitle: String
    val personalProfileTitle: String
    val personalAccountSavedSubtitle: String
    val memoryCardSubtitle: String
    fun activeCountBadge(count: Int): String
    val saveContextToMemory: String
    val generalSettings: String
    val appLanguageSetting: String
    val worldDialects: String
    val themeSetting: String
    val smartMemory: String
    val mediaStudio: String
    val shareDownloadApp: String
    val shareDownloadSubtitle: String
    val notifDrawerSubtitle: String
    val deleteChat: String
    val clearCurrentChat: String
    val clearAllChats: String
    val cancel: String
    val confirm: String
    val save: String

    // Dialogs: Delete / Search / Clear All / Unregistered Account
    val deleteConvDialogTitle: String
    val deleteConvDialogBody: String
    val deleteConvConfirmButton: String
    val searchChatsDialogTitle: String
    val searchKeywordPlaceholder: String
    fun totalChatsSavedText(count: Int): String
    fun searchResultsCountText(found: Int, total: Int): String
    val noMatchingResultsInSearch: String
    val clearAllChatsTitle: String
    val clearAllChatsConfirmText: String
    val deleteAllButton: String
    val unregisteredAccountTitle: String
    fun unregisteredAccountDesc(email: String): String
    val accountCreatedCloudToast: String

    // Account Gateway / Google Sign-In Dialog
    val authHeaderSubtitle: String
    val signInTab: String
    val guestTab: String
    val createAccountTab: String
    val deviceGoogleAccountsTitle: String
    val deviceGoogleAccountsDesc: String
    val activeNowBadge: String
    val deviceAccountBadge: String
    val removeAccountDesc: String
    val accountRemovedToast: String
    val checkingDeviceAccounts: String
    val signInWithPhoneGoogle: String
    val addOrCreateAnotherAccount: String
    val guestWarningTitle: String
    val guestWarningBody: String
    val continueAsGuestButton: String
    val signedInAsGuestToast: String
    val permanentAccountFeatureTitle: String
    val permanentAccountFeatureDesc: String
    val chooseAvatarLabel: String
    val avatarNames: List<String>
    val fullNameLabel: String
    val fullNamePlaceholder: String
    val emailLabel: String
    val emailPlaceholder: String
    val invalidAccountToast: String
    val createAccountSubmitButton: String
    val accountCreatedToast: String
    val exitGuestModeButton: String
    fun signOutCurrentAccount(name: String): String
    val signedOutToast: String
    fun signedInAccountToast(name: String): String
    fun unregisteredCreateDesc(email: String): String

    // Model Selector Dialog
    val chooseModelTitle: String
    val modelSelectedDesc: String
    val modelFlashDesc: String
    val modelFlashBadge: String
    val modelArgonDesc: String
    val modelArgonBadge: String
    val modelLiteDesc: String
    val modelLiteBadge: String
    val modelImageDesc: String
    val modelImageBadge: String
    val modelVideoDesc: String
    val modelVideoBadge: String
    val modelOmniDesc: String get() = modelVideoDesc
    val modelOmniBadge: String get() = "Omni 1.2"
    val videoOmniBadge: String get() = "Omni 1.2 Flash"
    val videoFollowUpHint: String get() = videoPromptPlaceholder
    val videoResetSessionLabel: String get() = newChat
    val topbarDirectOmniVideo: String get() = "Omni 1.2 • 1080p • 15s"
    val topbarOmniModeChip: String get() = "Omni 1.2 Flash"
    val topbarImageChip: String get() = modelImageBadge

    // Video Studio Dialog
    val videoStudioTitle: String
    val aiVideoTitle: String
    val videoStudioSecurityBanner: String
    val videoGeneratedSuccess: String
    val saveToGallery: String
    val savedVideoToast: String
    val saveVideoFailedToast: String
    val sendToChat: String
    val shareVideo: String
    val generatingVideoMagicHour: String
    val operationCancelledToast: String
    val videoPromptLabel: String
    val videoPromptPlaceholder: String
    val videoAspectRatioLabel: String
    val ratioLandscape: String
    val ratioPortrait: String
    val ratioSquare: String
    val videoResolutionLabel: String
    val videoDurationLabel: String
    val secondsUnit: String
    val quickIdeasLabel: String
    val videoGeneratedToast: String
    val videoGenerationFailedFallback: String
    val generatingButtonLabel: String
    val generateVideoButtonLabel: String

    // Native Video Player
    val videoPreviewDesc: String
    val videoPlayError: String
    val play: String
    val pause: String
    val replay: String
    val mute: String
    val unmute: String
    val fullscreen: String

    // Gemini Live Dialog
    val liveSubtitle: String
    val liveListening: String
    val liveProcessing: String
    val liveSpeaking: String
    val livePaused: String
    val liveVoiceBadge: String
    val micTurnOff: String
    val micTurnOn: String
    val endVoiceCall: String

    // Memory Dialog
    val memoryBannerDesc: String
    val addNewMemory: String
    val clearAll: String
    val filterAll: String
    val filterPreferences: String
    val filterFacts: String
    val filterInstructions: String
    val noMemoriesTitle: String
    val noMemoriesSubtitle: String
    val memoryPresets: List<Pair<String, String>>
    val clearMemoryTitle: String
    val clearMemoryConfirmText: String
    val catPreferenceLabel: String
    val catFactLabel: String
    val catInstructionLabel: String
    val catContextLabel: String
    val autoSavedBadge: String
    val deleteMemoryDesc: String
    val addMemoryModalTitle: String
    val addMemoryModalDesc: String
    val addMemoryPlaceholder: String
    val memoryTypeLabel: String
    val typePreference: String
    val typeFact: String
    val typeInstruction: String
    val saveMemoryButton: String

    // Theme Dialog
    val themeDialogSubtitle: String
    val themeAccessibilityNote: String
    val themeSystemTitle: String
    val themeSystemSubtitle: String
    val themeDarkTitle: String
    val themeDarkSubtitle: String
    val themeLightTitle: String
    val themeLightSubtitle: String

    // Notification Settings Dialog
    val notifTitle: String
    val notifSubtitle: String
    val notifPermMissingTitle: String
    val notifPermMissingDesc: String
    val grantNotifPermButton: String
    val notifPermGranted: String
    val notifMasterTitle: String
    val notifMasterSubtitle: String
    val notifMediaTitle: String
    val notifMediaSubtitle: String
    val notifChatTitle: String
    val notifChatSubtitle: String
    val notifDailyTitle: String
    val notifDailySubtitle: String
    val notifTestTitle: String
    val notifTestDesc: String
    val notifTestButton: String
    val notifTestSentToast: String
    val notifTestDeniedToast: String

    // Language & Dialect Dialog
    val dialectsSubtitle: String
    val searchDialectPlaceholder: String
    val quickArabicDialectsTitle: String
    val selectedLabel: String
    val categoryAutoLabel: String
    val categoryArabicDialectsLabel: String
    val categoryWorldLanguagesLabel: String

    // App Share & Download Dialog
    val officialApkTitle: String
    val apkInfoDesc: String
    val downloadApkButton: String
    val shareWithFriendsButton: String
    val faqTitle: String
    val faqQ1: String
    val faqQ2: String
    val shareViaSocialTitle: String
    val socialWhatsapp: String
    val socialTelegram: String
    val socialFacebook: String
    val socialX: String
    val copyDirectLink: String
    val openLinkFailedToast: String
    val shareLinkCopiedToast: String
    val shareSubject: String
    val shareChooserTitle: String
    val sharePromoText: String
    val shareShortPromo: String

    // Share Export Dialog
    val shareRespSubtitle: String
    val shareConvSubtitle: String
    val contentPreview: String
    val copyToClipboardTitle: String
    val copyToClipboardSubtitle: String
    val shareExternalTitle: String
    val shareExternalSubtitle: String
    val shareQaTitle: String
    val shareQaSubtitle: String
    val shareChooserExternal: String
    val clipboardReplyLabel: String
    val shareFromChatFlashSubject: String
    val qaSubject: String
    fun qaCombinedText(question: String, answer: String): String

    // Attachment Sheet & Media Cards
    val attachMediaTitle: String
    val attachMediaSubtitle: String
    val aiVideoStudioCardSubtitle: String
    val deviceAttachmentsTitle: String
    val attachImageTitle: String
    val attachImageSubtitle: String
    val attachVideoTitle: String
    val attachVideoSubtitle: String
    val attachPdfTitle: String
    val attachPdfSubtitle: String
    val attachAudioTitle: String
    val attachAudioSubtitle: String
    val imageReadyLabel: String
    val videoReadyLabel: String
    val pdfReadyLabel: String
    val audioReadyLabel: String
    val fileReadyLabel: String
    val removeAttachmentDesc: String
    val videoClipDefault: String
    val videoAiGeneratedHint: String
    val videoTapToPlayHint: String
    val noVideoPlayerToast: String
    val pdfDocDefault: String
    val pdfTapToOpenHint: String
    val noPdfReaderToast: String
    val voiceNoteDefault: String
    val audioListeningStatus: String
    val audioTapToListenStatus: String

    // Fullscreen Viewers & Code Block
    val aiGeneratedImageTitle: String
    val fullscreenImageDesc: String
    val saveImageDesc: String
    val saveToGalleryButton: String
    val imageSavedGalleryToast: String
    val imageSavedFolderToast: String
    val shareImageVia: String
    val imageSharedPromo: String
    val zoomFullscreenDesc: String
    val copyPromptChip: String
    val copiedPromptToast: String
    val copiedCodeToast: String
    val copyPromptDesc: String
    val copyCodeDesc: String

    // Image Studio
    val studioTitle: String
    val imageStudioDesc: String
    val aiImageStudioCardTitle: String
    val aiImageStudioCardSubtitle: String
    val describeImage: String
    val generateNow: String
    val aspectRatio: String
    val style: String
    val imageToolRealisticLabel: String
    val imageToolArtLabel: String
    val imageToolAnimeLabel: String
    val imageToolGeneralLabel: String
    val imageResolutionLabel: String
    val imageGeneratedSuccess: String
    val imageGeneratedToast: String
    val imageGenerationFailedFallback: String
    val generatingImageMagicHour: String
    val shareImage: String
    val imagePromptPlaceholder: String
    val fiveElementsBadge: String
    val inspirationsTitle: String

    // Runtime ViewModel / Chat / Live / Auth / Memory
    val guestDisplayName: String
    fun voiceNoteAttachmentName(seconds: Int): String
    val chatsRestoredCloudNotification: String
    val backOnlineNotification: String
    val cancelledSuccessNotification: String
    val savedToMemoryNotification: String
    val clearedMemoriesNotification: String
    val addedContextToMemoryNotification: String
    fun memoryRememberedNotification(content: String): String
    val convTitleVideoAnalysis: String
    val convTitlePdfAnalysis: String
    val convTitleVoiceNote: String
    val convTitleImageAnalysis: String
    val convTitleAttachmentAnalysis: String
    val attachmentPromptVideo: String
    val attachmentPromptPdf: String
    val attachmentPromptAudio: String
    val attachmentPromptDefault: String
    val noModelResponseError: String
    val timeout60sError: String
    fun appCheckError(detail: String): String
    val rateLimitError: String
    fun aiServiceError(detail: String): String
    val regeneratingPlaceholder: String
    val defaultAttachmentName: String
    val liveWelcomeGreeting: String
    val liveListeningStatusPrompt: String
    val liveMissedAudioPrompt: String
    val liveVoiceCallTitle: String
    val liveFallbackReply: String
    val liveListeningNextPrompt: String
    val liveMicPausedStatus: String
    val liveCallEndedStatus: String
    fun liveAiError(detail: String): String
    val signInCancelledMsg: String
    val signInUnavailableMsg: String
    fun signedInGoogleUserMsg(name: String): String
    val defaultUserName: String
    fun welcomeUserMsg(name: String): String
    val loginEmailSubject: String
    fun loginEmailBody(name: String, dateStr: String): String
    val generatingImageStatus: String
    val imageSentSuccessText: String
    val aiImageMediaName: String
    val imageDoneNotif: String
    fun imageGenFailedError(detail: String): String
    val generatingVideoStatus: String
    val videoSentSuccessText: String
    val aiVideoMediaName: String
    val videoDoneNotif: String
    fun videoGenFailedError(detail: String): String
    val dailyInspirationTips: List<Pair<String, String>>
    fun userVideoPromptMsg(prompt: String): String
    val videoInsertedNotif: String
    fun userImagePromptMsg(prompt: String): String
    val imageInsertedNotif: String
    fun memoryPrefersFormat(pref: String): String
    fun memoryWorksAsFormat(job: String): String

    // SpeechHelper
    val speechUnavailableError: String
    val speechNoMatchError: String
    val speechTimeoutError: String
    val speechNetworkError: String
    val speechAudioError: String
    val speechPermError: String
    val speechTryAgainError: String
    val speechStartMicError: String

    // NotificationHelper
    val notifChannelMediaName: String
    val notifChannelMediaDesc: String
    val notifChannelChatName: String
    val notifChannelChatDesc: String
    val notifChannelTipsName: String
    val notifChannelTipsDesc: String
    val notifImageReadyTitle: String
    fun notifImageReadyShort(snippet: String): String
    fun notifImageReadyBig(prompt: String): String
    val notifVideoReadyTitle: String
    fun notifVideoReadyShort(snippet: String): String
    fun notifVideoReadyBig(prompt: String): String
    fun notifDailyTipTitle(tipTitle: String): String
    fun notifDailyTipBig(tipBody: String): String
    val notifTestPushTitle: String
    val notifTestPushShort: String
    val notifTestPushBig: String
    val notifLoginTitle: String
    fun notifLoginShort(name: String, email: String): String
    fun notifLoginBig(name: String, email: String): String
    val notifInternetBackShort: String
    fun notifInternetBackBig(msg: String): String

    // WebSearchHelper
    fun webSearchResultsTitle(query: String): String
    fun webSearchResultsSnippet(query: String): String
    fun wikiTitle(query: String): String
    val wikiSubdomain: String
    fun wikiSnippet(query: String): String
    fun googleNewsTitle(query: String): String
    val googleNewsHl: String
    val googleNewsSnippet: String
    fun webSearchSummary(count: Int): String

    // AiMediaEngine (Non-API, user-safe status & error text)
    val mediaPrepVideo: String
    val mediaVideoServiceUnavailable: String
    val mediaAuthUnverified: String
    val mediaStartVideoFailed: String
    val mediaCannotStartVideo: String
    val mediaRequestReceived: String
    fun mediaPollVideoError(code: Int): String
    fun mediaVideoQueued(sec: Int): String
    fun mediaVideoRendering(sec: Int): String
    val mediaVideoNoUrl: String
    fun mediaVideoFailedStatus(status: String, details: String): String
    fun mediaProcessingStatus(status: String, sec: Int): String
    val mediaVideoTimedOut: String
    val mediaDownloadingVideo: String
    fun mediaDownloadVideoFailed(code: Int): String
    val mediaVideoEmpty: String
    val mediaVideoIncomplete: String
    val mediaPrepImage: String
    val mediaImageServiceUnavailable: String
    val mediaStartImageFailed: String
    val mediaCannotStartImage: String
    val mediaImageReqReceived: String
    fun mediaPollImageError(code: Int): String
    fun mediaImageQueued(sec: Int): String
    fun mediaImageRendering(sec: Int): String
    val mediaImageNoUrl: String
    fun mediaImageFailedStatus(status: String, details: String): String
    val mediaImageTimedOut: String
    val mediaDownloadingImage: String
    fun mediaDownloadImageFailed(code: Int): String
    val mediaImageEmpty: String
    val mediaImageIncomplete: String
    val mediaGeneratingImageAi: String
    val mediaImageRetryDescError: String
    val mediaImageTimeoutRetryError: String
}

object ArabicAppStrings : AppStrings {
    override val languageCode = "ar"
    override val appName = "Chat Flash"
    override val appTagline = "أسرع ذكاء اصطناعي فائق السرعة"

    override val newChat = "محادثة جديدة"
    override val switchLanguage = "لغة التطبيق"
    override val selectLanguageTitle = "اختر لغة واجهة التطبيق"
    override val selectLanguageDesc = "اختر لغة العرض، وسيتم تحويل جميع الشاشات والاتجاه (RTL / LTR) فورياً"
    override val searchLanguagePlaceholder = "ابحث عن لغة..."
    override val regionBaseTitle = "اللغات الأساسية"
    override val regionEuropeanTitle = "اللغات الأوروبية"
    override val regionAsianTitle = "اللغات الآسيوية"
    override val regionAfricaMiddleEastTitle = "اللغات الأفريقية والشرق أوسطية"
    override val noLanguagesFound = "لا توجد لغات مطابقة للبحث"
    override val aiModel = "نموذج الذكاء الاصطناعي"
    override val searchPrompt = "بحث في المحادثة..."
    override val chooseModelDesc = "اختر النموذج"
    override val drawerMenuDesc = "القائمة الجانبية"
    override val cancelThinkingTopbar = "إلغاء (كانسل)"
    override val cancelThinkingButton = "إلغاء التفكير (كانسل)"
    override val googleSignInDesc = "تسجيل دخول Google"
    override val signInShort = "دخول"
    override val memoryIconDesc = "ذاكرة Chat Flash"
    override val liveVoiceDesc = "وضع المحادثة الصوتية المباشرة"
    override val videoStudioDesc = "استوديو توليد الفيديو AI"
    override val searchChatsDesc = "بحث في المحادثات"
    override val deleteCurrentChatDesc = "إلغاء وحذف هذه المحادثة"
    override val shareChatDesc = "مشاركة وتصدير المحادثة"
    override val appThemeDesc = "مظهر التطبيق"
    override val notificationsDesc = "إعدادات الإشعارات"
    override val scrollToBottomDesc = "النزول لأسفل المحادثة"

    override val welcomeTitle = "كيف يمكنني مساعدتك اليوم؟"
    override val welcomeSubtitle = "اسأل أي سؤال، ابحث على الويب، أو اطلب تحليل النصوص والمستندات"
    override val serverOnlineBadge = "متصل بخوادم Chat Flash فائقة السرعة (Online)"
    override val welcomeGreetingDefault = "مرحباً بك في Chat Flash"
    override fun welcomeGreetingUser(name: String) = "مرحباً يا $name"
    override val welcomeTaglineDesc = "ذكاء اصطناعي فائق مع ذاكرة مستمرة وتسجيل دخول Google بخطوة واحدة"
    override val welcomeGoogleBannerTitle = "تسجيل الدخول عبر Google بخطوة واحدة"
    override val welcomeGoogleBannerSubtitle = "مزامنة محادثاتك وسياقك تلقائياً"
    override val onlineBadge = "متصل"
    override val loggedInDesc = "تم تسجيل الدخول"
    override fun recentChatsCount(count: Int) = "المحادثات السابقة ($count)"
    override val viewAll = "عرض الكل ☰"
    override val open = "فتح"
    override val suggestionSearch = "🌐 أحدث الأخبار العالمية وتطورات اليوم"
    override val suggestionImage = "📝 لخص لي هذا المقال واستخرج أهم النقاط"
    override val suggestionCode = "💻 اكتب دالة بايثون سريعة لمعالجة البيانات"
    override val suggestionDialect = "🗣️ تكلّم معي بلهجتي المحلية المفضلة"
    override val suggestionsHeader = "اقتراحات لبدء المحادثة:"
    override val homeSuggestions = listOf(
        LocalizedSuggestion("🖼️", "توليد صورة بالذكاء الاصطناعي", "A professional businessman standing in a modern office, cinematic lighting, realistic", "image"),
        LocalizedSuggestion("🎬", "توليد فيديو بالذكاء الاصطناعي", "a dog running", "video"),
        LocalizedSuggestion("🎥", "فيديو شاطئ وقت الغروب", "golden retriever playing on a sunny beach at sunset", "video"),
        LocalizedSuggestion("🦁", "فيديو للحياة البرية", "a lion standing on a rock in the savanna at sunset", "video"),
        LocalizedSuggestion("🌐", "بحث حي على الويب", "ابحث على الويب عن أحدث التطورات التقنية والعلمية اليوم", "chat"),
        LocalizedSuggestion("✨", "صورة سيارة مستقبلية 1:1", "futuristic luxury sports car parked in a rainy neon city street at night", "image"),
        LocalizedSuggestion("💡", "تطوير وتنظيم الأفكار", "اقترح عليّ 5 أفكار مشاريع تقنية مربحة وقابلة للتنفيذ", "chat"),
        LocalizedSuggestion("✍️", "كتابة إبداعية", "اكتب لي قصة قصيرة مشوقة بأسلوب أدبي ممتع", "chat")
    )

    override val inputHint = "اكتب رسالتك أو اسأل أي شيء..."
    override val askPlaceholder = "اسأل Chat Flash..."
    override val webSearch = "بحث الويب"
    override val webSearchActive = "بحث الويب مفعّل"
    override val webSearchInactive = "بحث الويب متوقف"
    override val webSearchBannerActive = "🌐 البحث المباشر على الويب مفعّل (جاري فحص وتدقيق صفحات الويب)"
    override val enableWebSearchDesc = "تفعيل البحث على الويب"
    override val disableWebSearchDesc = "تعطيل البحث على الويب"
    override val searchingWeb = "🌐 جاري البحث على الويب..."
    override val searchingShort = "🌐 جاري البحث..."
    override val aiThinking = "Chat Flash يفكر ويحلل..."
    override val generatingMedia = "جاري إنشاء الوسائط بالذكاء الاصطناعي..."
    override val generatingVideoMagicHourTitle = "توليد فيديو بالذكاء الاصطناعي"
    override val generatingVideoDefaultStatus = "جاري معالجة المشهد السينمائي بالذكاء الاصطناعي..."
    override val voiceInput = "إملاء صوتي"
    override val listening = "جارٍ الاستماع إليك..."
    override val listeningNowPlaceholder = "استمع إليك الآن..."
    override val recordingVoiceLabel = "تسجيل رسالة صوتية..."
    override val cancelRecordingDesc = "إلغاء التسجيل"
    override val sendVoiceDesc = "إرسال الصوت"
    override val send = "إرسال"
    override val attachMedia = "إرفاق ملف أو صورة"
    override val attachMediaDesc = "إرفاق وسائط (فيديو، مستند، صورة، صوت)"
    override val liveVoiceChat = "المحادثة الصوتية الحية"
    override val noInternetMessage = "عفوا يا صديقي العزيز، لا يوجد اتصال بالإنترنت"
    override val noConnectionDesc = "لا يوجد اتصال"
    override val guestBannerText = "وضع الضيف: المحادثات مؤقتة ولن تُحفظ عند مسح التطبيق"
    override val createAccountShort = "إنشاء حساب"
    override val manage = "إدارة"
    override val activeMemoryPillSuffix = "معلومات محفوظة"
    override fun activeMemoryPill(count: Int) = "الذاكرة المستمرة مفعلة ($count معلومات محفوظة)"
    override val youLabel = "أنت"
    override val likeDesc = "إعجاب"
    override val dislikeDesc = "عدم إعجاب"

    override val copy = "نسخ"
    override val copied = "تم النسخ بنجاح ✓"
    override val share = "مشاركة"
    override val regenerate = "إعادة صياغة الرد"
    override val readAloud = "قراءة صوتية"
    override val stopAudio = "إيقاف الصوت"
    override val close = "إغلاق"
    override val clear = "مسح"
    override val done = "تم"
    override val back = "تراجع"
    override val switchLabel = "تبديل"
    override val changeLabel = "تغيير"
    override val configureLabel = "ضبط"

    override val notifPermissionGrantedToast = "تم تفعيل إذن الإشعارات بنجاح ✓"
    override val notifPermissionOptionalToast = "إذن الإشعارات اختياري ويمكن تفعيله لاحقاً من الإعدادات"
    override val notifPermissionSystemEnabledToast = "إذن الإشعارات مفعل في نظام جهازك ✓"
    override val micPermissionLiveToast = "إذن الميكروفون مطلوب لبدء المحادثة الصوتية المباشرة"
    override val micPermissionDictationToast = "إذن الميكروفون مطلوب للإملاء الصوتي"
    override val micPermissionVoiceNoteToast = "إذن الميكروفون مطلوب لتسجيل الرسائل الصوتية"
    override val chatDeletedToast = "تم إلغاء وحذف المحادثة بنجاح"
    override fun signedInGoogleToast(email: String) = "تم تسجيل الدخول بحساب $email بنجاح وكل معلوماتك محفوظة ✓"
    override fun dialectSetToast(dialectName: String) = "تم ضبط اللهجة إلى: $dialectName ✓"
    override val copiedResponseToast = "تم نسخ الرد إلى الحافظة بنجاح ✓"
    override val exportFullChatTitle = "تصدير المحادثة كاملة"
    override val shareExportResponseTitle = "مشاركة وتصدير الرد"
    override val defaultConversationTitle = "محادثة Chat Flash"
    override val exportedFromLabel = "تم التصدير من تطبيق Chat Flash"
    override val questionSenderLabel = "👤 أنت"

    override val webSourcesTitle = "صفحات الويب ومصادر البحث المعتمدة"
    override val webSourcesSubtitle = "نتائج فورية ومصادر موثقة من Google Search"
    override val visitPage = "زيارة الصفحة"
    override val copyLink = "نسخ الرابط"
    override val searchQueries = "عمليات البحث المنفذة:"
    override val sourcesCount = "مصادر موثوقة"
    override val collapse = "طي"
    override val expand = "توسيع"
    override val openUrlFailedToast = "تعذر فتح الرابط في المتصفح"
    override val linkCopiedToast = "تم نسخ رابط الصفحة 📋"
    override val linkCopyFailedToast = "فشل في نسخ الرابط"

    override val drawerSubtitle = "ذكاء اصطناعي متطور وسريع"
    override val previousChats = "المحادثات السابقة"
    override val noPreviousChats = "لا توجد محادثات سابقة حتى الآن"
    override val noMatchingResults = "لا توجد نتائج مطابقة"
    override val searchConversationsPlaceholder = "بحث في المحادثات..."
    override fun chatsCountLabel(count: Int) = "$count محادثة"
    override fun chatsFoundCountLabel(count: Int) = "عُثر على $count محادثة"
    override val guestModeTitle = "وضع الضيف 👤"
    override val guestModeSubtitle = "محادثاتك مؤقتة • اضغط لإنشاء حساب"
    override val personalProfileTitle = "الملف الشخصي"
    override val personalAccountSavedSubtitle = "حسابك الشخصي المحفوظ ✨"
    override val memoryCardSubtitle = "التفضيلات والحقائق المحفوظة"
    override fun activeCountBadge(count: Int) = "$count نشط"
    override val saveContextToMemory = "حفظ سياق هذه المحادثة للذاكرة"
    override val generalSettings = "الإعدادات العامة"
    override val appLanguageSetting = "لغة التطبيق"
    override val worldDialects = "لغات واللهجات العالمية"
    override val themeSetting = "مظهر التطبيق"
    override val smartMemory = "ذاكرة Chat Flash"
    override val mediaStudio = "استوديو توليد الفيديوهات AI"
    override val shareDownloadApp = "تحميل ومشاركة التطبيق"
    override val shareDownloadSubtitle = "رابط تحميل Chat Flash APK لأصدقائك"
    override val notifDrawerSubtitle = "تنبيهات الصور الذكية وعودة الإنترنت والردود"
    override val deleteChat = "حذف المحادثة"
    override val clearCurrentChat = "مسح المحادثة الحالية"
    override val clearAllChats = "مسح كافة المحادثات"
    override val cancel = "إلغاء"
    override val confirm = "تأكيد"
    override val save = "حفظ"

    override val deleteConvDialogTitle = "إلغاء وحذف هذه المحادثة"
    override val deleteConvDialogBody = "هل أنت متأكد من رغبتك في حذف هذه المحادثة وإلغائها نهائياً والبدء من جديد؟"
    override val deleteConvConfirmButton = "نعم، احذفها"
    override val searchChatsDialogTitle = "البحث في المحادثات"
    override val searchKeywordPlaceholder = "اكتب كلمة للبحث في العناوين..."
    override fun totalChatsSavedText(count: Int) = "إجمالي المحادثات المسجلة: $count محادثة"
    override fun searchResultsCountText(found: Int, total: Int) = "نتائج البحث: $found من أصل $total"
    override val noMatchingResultsInSearch = "لا توجد نتائج مطابقة لبحثك"
    override val clearAllChatsTitle = "مسح كافة المحادثات"
    override val clearAllChatsConfirmText = "هل أنت متأكد من رغبتك في حذف جميع المحادثات المسجلة نهائياً؟"
    override val deleteAllButton = "حذف الكل"
    override val unregisteredAccountTitle = "عفواً هذا الحساب غير مسجل لدينا"
    override fun unregisteredAccountDesc(email: String) =
        "يبدو أنك لم تقم بإنشاء حساب بهذا البريد ($email) من قبل.\n\nاضغط على 'إنشاء حساب' لحفظ محادثاتك وسياقك فوراً في السحابة."
    override val accountCreatedCloudToast = "تم إنشاء الحساب بنجاح وتفعيل الحفظ السحابي الدائم ✓"

    override val authHeaderSubtitle = "تسجيل الدخول وإدارة الهوية"
    override val signInTab = "تسجيل الدخول"
    override val guestTab = "دخول كضيف"
    override val createAccountTab = "إنشاء حساب"
    override val deviceGoogleAccountsTitle = "حسابات هاتفك فقط (Google)"
    override val deviceGoogleAccountsDesc = "اختر حسابك للمتابعة وحفظ معلوماتك ومحادثاتك بشكل دائم"
    override val activeNowBadge = "النشط حالياً ✓"
    override val deviceAccountBadge = "حساب الهاتف 📱"
    override val removeAccountDesc = "حذف الحساب"
    override val accountRemovedToast = "تمت إزالة الحساب"
    override val checkingDeviceAccounts = "جاري فحص الحسابات على هاتفك..."
    override val signInWithPhoneGoogle = "تسجيل الدخول بحساب Google من هاتفك"
    override val addOrCreateAnotherAccount = "إضافة حساب آخر أو إنشاء حساب جديد"
    override val guestWarningTitle = "تنبيه هام حول وضع الضيف"
    override val guestWarningBody = "• يمكنك استخدام التطبيق مباشرة كضيف دون إدخال بريد إلكتروني.\n• المحادثات في هذا الوضع تكون مؤقتة.\n• عند مسح التطبيق وتنزيله مرة أخرى، لن تكون محادثاتك محفوظة!"
    override val continueAsGuestButton = "المتابعة وتسجيل الدخول كضيف 👤"
    override val signedInAsGuestToast = "تم الدخول كضيف. محادثاتك مؤقتة في هذه الجلسة."
    override val permanentAccountFeatureTitle = "ميزة الحساب الدائم"
    override val permanentAccountFeatureDesc = "عند إنشاء حسابك، سيتم حفظ كافة محادثاتك وسياقك بشكل دائم وآمن، وستجدها موجودة دائماً حتى بعد مسح وتنزيل التطبيق."
    override val chooseAvatarLabel = "اختر شارة الحساب:"
    override val avatarNames = listOf("البرق", "الذكاء", "النجم", "الصاروخ", "التاج", "الإبداع")
    override val fullNameLabel = "الاسم أو اللقب"
    override val fullNamePlaceholder = "أدخل اسمك..."
    override val emailLabel = "البريد الإلكتروني"
    override val emailPlaceholder = "name@example.com"
    override val invalidAccountToast = "يرجى إدخال الاسم وبريد إلكتروني صحيح"
    override val createAccountSubmitButton = "إنشاء الحساب وحفظ المحادثات دائماً ✨"
    override val accountCreatedToast = "تم إنشاء الحساب وحفظ جميع محادثاتك بنجاح ✓"
    override val exitGuestModeButton = "الخروج من وضع الضيف"
    override fun signOutCurrentAccount(name: String) = "تسجيل الخروج من الحساب الحالي ($name)"
    override val signedOutToast = "تم تسجيل الخروج"
    override fun signedInAccountToast(name: String) = "تم الدخول بحساب $name وكل معلوماتك محفوظة ✓"
    override fun unregisteredCreateDesc(email: String) =
        "يبدو أنك لم تقم بإنشاء حساب بهذا البريد ($email) من قبل.\n\nاضغط على 'إنشاء حساب' للبدء بحفظ محادثاتك ومعلوماتك وسياقك فوراً في السحابة."

    override val chooseModelTitle = "اختر نموذج Chat Flash"
    override val modelSelectedDesc = "تم الاختيار"
    override val modelFlashDesc = "النموذج الأحدث والأسرع للأسئلة، التلخيص، تحليل الصور والفيديو، والمهام اليومية"
    override val modelFlashBadge = "موصى به"
    override val modelArgonDesc = "أقوى نموذج للاستدلال المتقدم وحل البرمجيات والرياضيات المعقدة"
    override val modelArgonBadge = "استدلال متقدم"
    override val modelLiteDesc = "فائق السرعة والاستجابة للمحادثات السريعة والمهام الخفيفة"
    override val modelLiteBadge = "سريع جداً"
    override val modelImageDesc = "توليد الصور الواقعية والرسومات الإبداعية من النصوص"
    override val modelImageBadge = "صور AI"
    override val modelVideoDesc = "توليد مقاطع الفيديو من النصوص بالذكاء الاصطناعي"
    override val modelVideoBadge = "فيديو AI"
    override val modelOmniDesc = "توليد وتعديل الفيديو بالصوت المتزامن والمحادثة المتعددة عبر Gemini Omni 1.2 Flash"
    override val modelOmniBadge = "Omni 1.2"
    override val videoOmniBadge = "Omni 1.2 Flash"
    override val videoFollowUpHint = "اكتب تعديلاً على الفيديو السابق (مثلاً: اجعل الإضاءة مسائية وأضف مطراً خفيفاً)..."
    override val videoResetSessionLabel = "فيديو جديد"
    override val topbarDirectOmniVideo = "فيديو Omni 1.2 • 1080p • 15ث"
    override val topbarOmniModeChip = "نموذج Omni 1.2"
    override val topbarImageChip = "استوديو الصور"

    override val videoStudioTitle = "استوديو توليد الفيديو AI"
    override val aiVideoTitle = "فيديو الذكاء الاصطناعي"
    override val videoStudioSecurityBanner = ""
    override val videoGeneratedSuccess = "تم توليد الفيديو بنجاح!"
    override val saveToGallery = "حفظ بالمعرض"
    override val savedVideoToast = "تم حفظ الفيديو في المعرض 🎬✓"
    override val saveVideoFailedToast = "تعذر حفظ الفيديو بالمعرض"
    override val sendToChat = "إرسال للمحادثة"
    override val shareVideo = "مشاركة الفيديو"
    override val generatingVideoMagicHour = "جاري توليد الفيديو بالذكاء الاصطناعي..."
    override val operationCancelledToast = "تم إلغاء العملية"
    override val videoPromptLabel = "✍️ وصف الفيديو:"
    override val videoPromptPlaceholder = "مثال: كلب يجري في حديقة وقت الغروب"
    override val videoAspectRatioLabel = "📐 الأبعاد:"
    override val ratioLandscape = "أفقي (16:9)"
    override val ratioPortrait = "طولي (9:16)"
    override val ratioSquare = "مربع (1:1)"
    override val videoResolutionLabel = "🎞️ الجودة:"
    override val videoDurationLabel = "⏱️ المدة:"
    override val secondsUnit = "ثوانٍ"
    override val quickIdeasLabel = "💡 أفكار جاهزة:"
    override val videoGeneratedToast = "🎬 تم توليد الفيديو بنجاح!"
    override val videoGenerationFailedFallback = "تعذر توليد الفيديو"
    override val generatingButtonLabel = "جاري التوليد..."
    override val generateVideoButtonLabel = "توليد الفيديو"

    override val videoPreviewDesc = "معاينة الفيديو"
    override val videoPlayError = "تعذر تشغيل ملف الفيديو"
    override val play = "تشغيل"
    override val pause = "إيقاف مؤقت"
    override val replay = "إعادة المشهد"
    override val mute = "كتم الصوت"
    override val unmute = "إلغاء كتم الصوت"
    override val fullscreen = "ملء الشاشة"

    override val liveSubtitle = "محادثة صوتية ذكية ومباشرة"
    override val liveListening = "يستمع إليك 🟢"
    override val liveProcessing = "جاري التفكير ⚡"
    override val liveSpeaking = "يتحدث الآن 🔊"
    override val livePaused = "متوقف مؤقتاً ⏸️"
    override val liveVoiceBadge = "✨ صوت طبيعي فائق الوضوح"
    override val micTurnOff = "إيقاف الميكروفون"
    override val micTurnOn = "تشغيل الميكروفون"
    override val endVoiceCall = "إنهاء المكالمة الصوتية"

    override val memoryBannerDesc = "يتذكر Chat Flash تفضيلاتك وحقائقك المهمة عبر المحادثات لتقديم إجابات متصلة وشخصية دون الحاجة لتكرار نفسك."
    override val addNewMemory = "إضافة معلومة جديدة"
    override val clearAll = "مسح الكل"
    override val filterAll = "الكل"
    override val filterPreferences = "تفضيلات"
    override val filterFacts = "حقائق"
    override val filterInstructions = "تعليمات"
    override val noMemoriesTitle = "لا توجد ذكريات محفوظة حالياً"
    override val noMemoriesSubtitle = "تحدث مع Chat Flash وسيستنتج تلقائياً تفضيلاتك، أو أضف معلوماتك بنفسك من المقترحات أدناه:"
    override val memoryPresets = listOf(
        "يفضل الإجابات السلسة والواضحة" to "PREFERENCE",
        "يعمل كمطور تطبيقات Android باستخدام Jetpack Compose" to "FACT",
        "يفضل كتابة الأكواد مع شرح التعليقات بالتفصيل" to "INSTRUCTION",
        "طالب علم يحب تلخيص الدروس في نقاط محددة" to "FACT"
    )
    override val clearMemoryTitle = "مسح ذاكرة Chat Flash"
    override val clearMemoryConfirmText = "هل أنت متأكد من رغبتك في حذف كافة الذكريات والتفضيلات المحفوظة؟"
    override val catPreferenceLabel = "تفضيل شخصي"
    override val catFactLabel = "حقيقة ومعلومة"
    override val catInstructionLabel = "تعليمات خاصة"
    override val catContextLabel = "سياق"
    override val autoSavedBadge = "✨ حفظ تلقائي"
    override val deleteMemoryDesc = "حذف المعلومة"
    override val addMemoryModalTitle = "إضافة معلومة لذاكرة Chat Flash"
    override val addMemoryModalDesc = "اكتب تفصيلاً أو تفضيلاً تريد من Chat Flash تذكره دائماً في كل الردود:"
    override val addMemoryPlaceholder = "مثال: أفضل دائماً كتابة الأكواد بلغة كوتلن..."
    override val memoryTypeLabel = "نوع المعلومة:"
    override val typePreference = "تفضيل"
    override val typeFact = "حقيقة"
    override val typeInstruction = "تعليمات"
    override val saveMemoryButton = "حفظ المعلومة"

    override val themeDialogSubtitle = "تخصيص الوضع الداكن والفاتح"
    override val themeAccessibilityNote = "يدعم Chat Flash معايير Material 3 للوصول البصري مع تباين عالي للنصوص لحماية العين في جميع ظروف الإضاءة."
    override val themeSystemTitle = "تلقائي (حسب النظام)"
    override val themeSystemSubtitle = "يتغير تلقائياً مع مظهر النظام لتحسين الراحة وتوفير الطاقة"
    override val themeDarkTitle = "الوضع الداكن"
    override val themeDarkSubtitle = "ألوان داكنة مريحة للعين في الإضاءة المنخفضة وتوفر البطارية"
    override val themeLightTitle = "الوضع الفاتح"
    override val themeLightSubtitle = "مظهر نهاري ناصع ومشرق مع تباين فائق"

    override val notifTitle = "إشعارات التطبيق"
    override val notifSubtitle = "تنبيهات المحادثات والرسائل الفورية"
    override val notifPermMissingTitle = "إذن الإشعارات غير مفعّل في النظام"
    override val notifPermMissingDesc = "يرجى منح إذن الإشعارات لتصلك تنبيهات فورية عند وصول الردود الذكية وتنبيه عودة اتصال الإنترنت."
    override val grantNotifPermButton = "تفعيل إذن الإشعارات الآن"
    override val notifPermGranted = "إذن الإشعارات مفعّل ويعمل في جهازك ✓"
    override val notifMasterTitle = "تفعيل كافة الإشعارات"
    override val notifMasterSubtitle = "التحكم الشامل في إشعارات تطبيق Chat Flash"
    override val notifMediaTitle = "الصور والفيديوهات والإنترنت"
    override val notifMediaSubtitle = "تنبيه فوري عند اكتمال توليد الصور أو الفيديو وعودة الإنترنت"
    override val notifChatTitle = "ردود ومحادثات Chat Flash"
    override val notifChatSubtitle = "تنبيه عند انتهاء المساعد من كتابة الردود والتحليلات"
    override val notifDailyTitle = "نصائح وإلهام الذكاء الاصطناعي"
    override val notifDailySubtitle = "أفكار مقترحة يومية وأوامر إبداعية لاستكشاف قدرات Chat Flash"
    override val notifTestTitle = "اختبار الإشعارات على جهازك"
    override val notifTestDesc = "اضغط للتأكد من وصول التنبيهات في شريط الإشعارات العلوي بنجاح."
    override val notifTestButton = "إرسال إشعار تجريبي الآن"
    override val notifTestSentToast = "تم إرسال الإشعار التجريبي بنجاح! تفقد الشريط العلوي 🔔"
    override val notifTestDeniedToast = "يرجى تفعيل إذن الإشعارات من إعدادات النظام"

    override val dialectsSubtitle = "تحدث واسمع بلهجتك المفضلة أو لغة الطرف الآخر"
    override val searchDialectPlaceholder = "ابحث عن أي لغة أو لهجة في العالم..."
    override val quickArabicDialectsTitle = "⚡ وصول سريع لأشهر اللهجات العربية:"
    override val selectedLabel = "محدد"
    override val categoryAutoLabel = "تلقائي"
    override val categoryArabicDialectsLabel = "اللهجات العربية"
    override val categoryWorldLanguagesLabel = "لغات العالم"

    override val officialApkTitle = "ملف تثبيت أندرويد الرسمي (APK)"
    override val apkInfoDesc = "حجم الملف: 26 ميجابايت • إصدار متوافق مع كافة أجهزة الأندرويد"
    override val downloadApkButton = "تحميل ملف الـ APK (26 MB)"
    override val shareWithFriendsButton = "مشاركة رابط التحميل مع الأصدقاء"
    override val faqTitle = "💡 الأسئلة الشائعة (FAQ):"
    override val faqQ1 = "• هل يتم حفظ المحادثات والمعلومات؟\nنعم، يتم حفظ كافة محادثاتك وسجل حسابك بشكل آمن وسحابي في قاعدة البيانات."
    override val faqQ2 = "• متطلبات التشغيل:\nيعمل على أندرويد 8.0 فما فوق، وباتصال إنترنت بسيط للوصول لخوادم Chat Flash."
    override val shareViaSocialTitle = "مشاركة مباشرة عبر تطبيقات التواصل:"
    override val socialWhatsapp = "واتساب"
    override val socialTelegram = "تيليجرام"
    override val socialFacebook = "فيسبوك"
    override val socialX = "منصة X"
    override val copyDirectLink = "نسخ رابط التحميل المباشر"
    override val openLinkFailedToast = "تعذر فتح الرابط"
    override val shareLinkCopiedToast = "تم نسخ رابط التحميل إلى الحافظة بنجاح ✓"
    override val shareSubject = "تحميل تطبيق Chat Flash للأندرويد"
    override val shareChooserTitle = "مشاركة رابط تحميل Chat Flash عبر"
    override val sharePromoText = "⚡ حمّل الآن تطبيق Chat Flash للأندرويد - أسرع ذكاء اصطناعي، بحث مباشر على الويب، وحفظ سحابي دائم مع دعم جميع اللهجات!\n\nرابط صفحة وتحميل التطبيق:\n$CHAT_FLASH_APP_URL"
    override val shareShortPromo = "حمّل تطبيق Chat Flash للأندرويد"

    override val shareRespSubtitle = "نسخ الرد أو مشاركته للتطبيقات الأخرى"
    override val shareConvSubtitle = "تصدير أو نسخ جلسة الدردشة بالكامل"
    override val contentPreview = "معاينة المحتوى:"
    override val copyToClipboardTitle = "نسخ النص إلى الحافظة"
    override val copyToClipboardSubtitle = "نسخ المحتوى فوراً للصقه في أي تطبيق آخر"
    override val shareExternalTitle = "مشاركة عبر التطبيقات الأخرى"
    override val shareExternalSubtitle = "إرسال إلى WhatsApp وTelegram والملاحظات والبريد"
    override val shareQaTitle = "مشاركة السؤال والإجابة معاً"
    override val shareQaSubtitle = "دمج سؤالك ورد الذكاء الاصطناعي في رسالة واحدة متكاملة"
    override val shareChooserExternal = "مشاركة عبر تطبيق آخر"
    override val clipboardReplyLabel = "رد Chat Flash"
    override val shareFromChatFlashSubject = "مشاركة من Chat Flash"
    override val qaSubject = "سؤال وجواب - Chat Flash"
    override fun qaCombinedText(question: String, answer: String) =
        "❓ السؤال:\n$question\n\n💡 رد Chat Flash:\n$answer\n\n— تم الإنشاء بواسطة Chat Flash"

    override val attachMediaTitle = "إرفاق وسائط لـ Chat Flash"
    override val attachMediaSubtitle = "يمكنك إرسال صور، مقاطع فيديو، مستندات PDF، أو تسجيلات صوتية وسيقوم الذكاء الاصطناعي بتحليلها فورياً."
    override val aiVideoStudioCardSubtitle = "اكتب وصف الفيديو وحوّله لمقطع MP4 بالذكاء الاصطناعي"
    override val deviceAttachmentsTitle = "📁 المرفقات والوسائط من جهازك"
    override val attachImageTitle = "صورة"
    override val attachImageSubtitle = "معرض الصور"
    override val attachVideoTitle = "فيديو"
    override val attachVideoSubtitle = "تحليل مقاطع الفيديو"
    override val attachPdfTitle = "مستند PDF"
    override val attachPdfSubtitle = "تلخيص وقراءة الملفات"
    override val attachAudioTitle = "تسجيل صوتي"
    override val attachAudioSubtitle = "رسالة صوتية مباشرة"
    override val imageReadyLabel = "صورة جاهزة للتحليل"
    override val videoReadyLabel = "فيديو جاهز للتحليل"
    override val pdfReadyLabel = "مستند PDF جاهز للقراءة"
    override val audioReadyLabel = "تسجيل صوتي مرفق"
    override val fileReadyLabel = "مرفق جاهز"
    override val removeAttachmentDesc = "إزالة المرفق"
    override val videoClipDefault = "مقطع فيديو"
    override val videoAiGeneratedHint = "🎬 فيديو مولد بالذكاء الاصطناعي • اضغط للتشغيل"
    override val videoTapToPlayHint = "فيديو • اضغط للمشاهدة والتشغيل"
    override val noVideoPlayerToast = "لا يتوفر مشغل فيديو لفتح هذا الملف"
    override val pdfDocDefault = "مستند PDF"
    override val pdfTapToOpenHint = "مستند PDF • اضغط للفتح والقراءة"
    override val noPdfReaderToast = "لا يتوفر تطبيق لقراءة ملفات PDF"
    override val voiceNoteDefault = "تسجيل صوتي"
    override val audioListeningStatus = "جارٍ الاستماع..."
    override val audioTapToListenStatus = "رسالة صوتية • اضغط للاستماع"

    override val aiGeneratedImageTitle = "صورة مولدة بالذكاء الاصطناعي"
    override val fullscreenImageDesc = "عرض الصورة بالكامل"
    override val saveImageDesc = "حفظ الصورة"
    override val saveToGalleryButton = "حفظ في المعرض"
    override val imageSavedGalleryToast = "تم حفظ الصورة في معرض صور هاتفك بنجاح 🖼️✓"
    override val imageSavedFolderToast = "تم حفظ الصورة في مجلد الوسائط بنجاح ✓"
    override val shareImageVia = "مشاركة الصورة عبر"
    override val imageSharedPromo = "تم إنشاء هذه الصورة بواسطة Chat Flash بالذكاء الاصطناعي ✨"
    override val zoomFullscreenDesc = "عرض كامل"
    override val copyPromptChip = "نسخ البرومبت 📋"
    override val copiedPromptToast = "تم نسخ البرومبت بنجاح 📋✨"
    override val copiedCodeToast = "تم نسخ الكود"
    override val copyPromptDesc = "نسخ البرومبت"
    override val copyCodeDesc = "نسخ الكود"

    override val studioTitle = "استوديو توليد الصور AI"
    override val imageStudioDesc = "استوديو توليد الصور AI"
    override val aiImageStudioCardTitle = "استوديو الصور AI"
    override val aiImageStudioCardSubtitle = "حوّل أفكارك إلى صور واقعية بالذكاء الاصطناعي"
    override val describeImage = "✍️ وصف الصورة:"
    override val generateNow = "توليد الصورة"
    override val aspectRatio = "📐 الأبعاد:"
    override val style = "🎨 نمط الصورة:"
    override val imageToolRealisticLabel = "صور واقعية"
    override val imageToolArtLabel = "فن رقمي"
    override val imageToolAnimeLabel = "أنمي"
    override val imageToolGeneralLabel = "عام"
    override val imageResolutionLabel = "🖼️ الدقة:"
    override val imageGeneratedSuccess = "تم توليد الصورة بنجاح!"
    override val imageGeneratedToast = "🖼️ تم توليد الصورة بنجاح!"
    override val imageGenerationFailedFallback = "تعذر توليد الصورة"
    override val generatingImageMagicHour = "جاري توليد الصورة بالذكاء الاصطناعي..."
    override val shareImage = "مشاركة الصورة"
    override val imagePromptPlaceholder = "مثال: رجل أعمال في مكتب عصري بإضاءة سينمائية واقعية"
    override val fiveElementsBadge = "توليد صور عالية الجودة • حفظ تلقائي بالمعرض."
    override val inspirationsTitle = "💡 أفكار جاهزة للإلهام (اضغط للتجربة):"

    override val guestDisplayName = "ضيف"
    override fun voiceNoteAttachmentName(seconds: Int) = "تسجيل صوتي ($seconds ثانية)"
    override val chatsRestoredCloudNotification = "تمت استعادة محادثاتك ومعلوماتك من السحابة بنجاح ☁️"
    override val backOnlineNotification = "⚡ صديقي العزيز، لقد جاء النت"
    override val cancelledSuccessNotification = "تم إلغاء الإرسال بنجاح"
    override val savedToMemoryNotification = "تم حفظ المعلومة في ذاكرة Chat Flash"
    override val clearedMemoriesNotification = "تم مسح كافة الذكريات"
    override val addedContextToMemoryNotification = "تمت إضافة سياق المحادثة لذاكرة Chat Flash"
    override fun memoryRememberedNotification(content: String) = "🧠 تذكر Chat Flash: $content"
    override val convTitleVideoAnalysis = "تحليل فيديو"
    override val convTitlePdfAnalysis = "تحليل ملف PDF"
    override val convTitleVoiceNote = "تسجيل صوتي"
    override val convTitleImageAnalysis = "تحليل صورة"
    override val convTitleAttachmentAnalysis = "تحليل مرفق"
    override val attachmentPromptVideo = "يرجى مشاهدة وتحليل هذا الفيديو وشرح أهم تفاصيله ومحتواه بالتفصيل."
    override val attachmentPromptPdf = "يرجى قراءة هذا المستند أو ملف PDF وتلخيص محتواه والنقاط الأساسية فيه."
    override val attachmentPromptAudio = "يرجى الاستماع لهذا التسجيل الصوتي وتفريغه والرد على ما ورد فيه بدقة."
    override val attachmentPromptDefault = "يرجى فحص وتحليل هذا المرفق والإجابة بدقة."
    override val noModelResponseError = "لم يتم استلام نص استجابة من النموذج."
    override val timeout60sError = "انتهت مهلة الانتظار (60 ثانية) أثناء توليد الرد. يرجى المحاولة مرة أخرى."
    override fun appCheckError(detail: String) = "تعذر التحقق من أمان التطبيق: $detail"
    override val rateLimitError = "تم تجاوز حد الطلبات مؤقتاً، يرجى الانتظار لحظات وإعادة المحاولة."
    override fun aiServiceError(detail: String) = "تعذر الاتصال بخدمة الذكاء الاصطناعي: $detail"
    override val regeneratingPlaceholder = "جارٍ إعادة التوليد..."
    override val defaultAttachmentName = "مرفق"
    override val liveWelcomeGreeting = "مرحباً بك! أنا Chat Flash، تحدث معي وسأجيبك صوتياً فوراً ✨"
    override val liveListeningStatusPrompt = "يستمع إليك الآن... تفضل وتحدث معي 🎙️"
    override val liveMissedAudioPrompt = "لم أسمعك جيداً.. تفضل بالتحدث مجدداً 🎙️"
    override val liveVoiceCallTitle = "محادثة صوتية مباشرة"
    override val liveFallbackReply = "أهلاً بك! فهمت سؤالك تماماً وسأجيبك بأفضل شكل."
    override val liveListeningNextPrompt = "أستمع إليك الآن... تفضل بالسؤال التالي 🎙️"
    override val liveMicPausedStatus = "الميكروفون متوقف مؤقتاً"
    override val liveCallEndedStatus = "تم إنهاء المكالمة الصوتية"
    override fun liveAiError(detail: String) = "تعذر الاتصال بخدمة الذكاء الاصطناعي: $detail"
    override val signInCancelledMsg = "تم إلغاء اختيار الحساب"
    override val signInUnavailableMsg = "تعذّر استخدام Google One-Tap على هذا الجهاز. يمكنك تسجيل الدخول أو إنشاء حساب يدوياً."
    override fun signedInGoogleUserMsg(name: String) = "تم تسجيل الدخول بنجاح عبر Google: $name"
    override val defaultUserName = "مستخدم"
    override fun welcomeUserMsg(name: String) = "أهلاً بك يا $name في Chat Flash!"
    override val loginEmailSubject = "تأكيد تسجيل الدخول إلى تطبيق Chat Flash"
    override fun loginEmailBody(name: String, dateStr: String) =
        "مرحباً $name،\n\nنود إعلامك بأنه تم تسجيل الدخول بنجاح إلى حسابك في تطبيق Chat Flash في $dateStr."
    override val generatingImageStatus = "جاري توليد الصورة بالذكاء الاصطناعي 🖼️..."
    override val imageSentSuccessText = "🖼️ تفضل، تم توليد الصورة بنجاح! ✨\nاضغط على الصورة لتكبيرها أو حفظها في جهازك."
    override val aiImageMediaName = "صورة AI"
    override val imageDoneNotif = "🖼️ اكتمل توليد الصورة بنجاح"
    override fun imageGenFailedError(detail: String) = "تعذر توليد الصورة: $detail"
    override val generatingVideoStatus = "جاري توليد الفيديو بالذكاء الاصطناعي 🎥..."
    override val videoSentSuccessText = "🎬 تفضل، تم توليد الفيديو بنجاح! ✨\nاضغط على الفيديو لتشغيله بالحجم الكامل أو حفظه في جهازك."
    override val aiVideoMediaName = "فيديو AI"
    override val videoDoneNotif = "🎬 اكتمل توليد الفيديو بنجاح"
    override fun videoGenFailedError(detail: String) = "تعذر توليد الفيديو: $detail"
    override val dailyInspirationTips = listOf(
        "بحث حي على الويب" to "جرب أن تسأل: 'ما هي أحدث التطورات العلمية والتقنية اليوم؟'.",
        "تحليل المستندات الذكي" to "يمكنك إرفاق ملف PDF أو تقرير وسيقوم Chat Flash بتلخيصه واستخراج أهم نتائجه فوراً.",
        "محادثة بلهجتك المحلية" to "تحدث مع Chat Flash بأي لهجة أو لغة تفضلها في العالم."
    )
    override fun userVideoPromptMsg(prompt: String) = "🎬 توليد فيديو: $prompt"
    override val videoInsertedNotif = "🎬 تم حفظ وإدراج الفيديو في المحادثة بنجاح"
    override fun userImagePromptMsg(prompt: String) = "🖼️ توليد صورة: $prompt"
    override val imageInsertedNotif = "🖼️ تم حفظ وإدراج الصورة في المحادثة بنجاح"
    override fun memoryPrefersFormat(pref: String) = "يفضل $pref"
    override fun memoryWorksAsFormat(job: String) = "يعمل كـ $job"

    override val speechUnavailableError = "التعرف على الصوت غير متاح في هذا الجهاز، يرجى تفعيل خدمات Google للتعرف على الصوت"
    override val speechNoMatchError = "لم أسمع شيئاً، يرجى التحدث مجدداً"
    override val speechTimeoutError = "انتهى وقت الانتظار"
    override val speechNetworkError = "تأكد من الاتصال بالإنترنت للتعرف الصوتي"
    override val speechAudioError = "تعذر الوصول للميكروفون"
    override val speechPermError = "إذن الميكروفون مطلوب"
    override val speechTryAgainError = "يرجى المحاولة مجدداً"
    override val speechStartMicError = "تعذر بدء الميكروفون"

    override val notifChannelMediaName = "تنبيهات الاتصال والتحديثات"
    override val notifChannelMediaDesc = "إشعارات عودة اتصال الإنترنت وتحديثات النظام"
    override val notifChannelChatName = "ردود ومحادثات Chat Flash"
    override val notifChannelChatDesc = "إشعارات وصول ردود الذكاء الاصطناعي والتحليلات"
    override val notifChannelTipsName = "إلهام ونصائح الذكاء الاصطناعي اليومية"
    override val notifChannelTipsDesc = "أفكار مقترحة ونصائح ذكية لاستكشاف قدرات Chat Flash"
    override val notifImageReadyTitle = "🖼️ اكتمل توليد الصورة بنجاح!"
    override fun notifImageReadyShort(snippet: String) = "تم توليد: \"$snippet\""
    override fun notifImageReadyBig(prompt: String) = "تم توليد صورتك بنجاح:\n\"$prompt\"\nاضغط لعرض الصورة بحجم كامل وحفظها في جهازك."
    override val notifVideoReadyTitle = "🎬 تم إنتاج الفيديو بنجاح!"
    override fun notifVideoReadyShort(snippet: String) = "فيديو جاهز: \"$snippet\""
    override fun notifVideoReadyBig(prompt: String) = "تم إنتاج الفيديو بنجاح:\n\"$prompt\"\nاضغط لتشغيل الفيديو فوراً أو حفظه."
    override fun notifDailyTipTitle(tipTitle: String) = "💡 إلهام اليوم: $tipTitle"
    override fun notifDailyTipBig(tipBody: String) = "$tipBody\n\nاضغط لتجربة الفكرة مباشرة مع Chat Flash."
    override val notifTestPushTitle = "⚡ إشعار تجريبي من Chat Flash"
    override val notifTestPushShort = "نظام الإشعارات مفعل ويعمل بكفاءة عالية على جهازك ✓"
    override val notifTestPushBig = "مرحباً بك! نظام الإشعارات في Chat Flash مفعل بنجاح.\nستتلقى تنبيهات فورية عند وصول الردود الذكية وتنبيه عودة اتصال الإنترنت والتذكيرات."
    override val notifLoginTitle = "🔒 تأكيد تسجيل الدخول - Chat Flash"
    override fun notifLoginShort(name: String, email: String) = "أهلاً $name، تم تسجيل دخولك بنجاح وإرسال تأكيد إلى $email"
    override fun notifLoginBig(name: String, email: String) = "مرحباً $name، تم تسجيل الدخول بنجاح إلى حسابك في Chat Flash.\nتم إرسال إشعار أمني وتأكيد تسجيل الدخول إلى بريدك الإلكتروني ($email)."
    override val notifInternetBackShort = "صديقي العزيز، لقد جاء النت"
    override fun notifInternetBackBig(msg: String) = "$msg! تم استعادة الاتصال بالإنترنت بنجاح، يمكنك الآن متابعة محادثاتك."

    override fun webSearchResultsTitle(query: String) = "نتائج بحث Google: $query"
    override fun webSearchResultsSnippet(query: String) = "نتائج البحث الفورية ومواقع الأخبار ومصادر الويب المعتمدة حول $query"
    override fun wikiTitle(query: String) = "الموسوعة الحرة ويكيبيديا - $query"
    override val wikiSubdomain = "ar"
    override fun wikiSnippet(query: String) = "مقالات ومراجع موثقة ومعلومات مفصلة حول $query"
    override fun googleNewsTitle(query: String) = "أخبار Google - أحدث المستجدات حول $query"
    override val googleNewsHl = "ar"
    override val googleNewsSnippet = "تغطية إخبارية حية وشاملة من وكالات الأنباء والصحف العالمية"
    override fun webSearchSummary(count: Int) = "تم البحث على الويب وجلب $count مصادر وصفحات ويب موثقة"

    override val mediaPrepVideo = "🚀 جاري تحضير طلب الفيديو..."
    override val mediaVideoServiceUnavailable = "خدمة توليد الفيديو غير متاحة حالياً، يرجى المحاولة لاحقاً."
    override val mediaAuthUnverified = "تعذر التحقق من صلاحية الخدمة حالياً."
    override val mediaStartVideoFailed = "فشل بدء توليد الفيديو"
    override val mediaCannotStartVideo = "تعذر بدء توليد الفيديو حالياً"
    override val mediaRequestReceived = "⏳ تم استلام الطلب، جاري التجهيز..."
    override fun mediaPollVideoError(code: Int) = "خطأ في متابعة الفيديو ($code)"
    override fun mediaVideoQueued(sec: Int) = "⏳ الفيديو في قائمة الانتظار... (${sec} ثانية)"
    override fun mediaVideoRendering(sec: Int) = "🎬 جاري تصيير ومعالجة الفيديو... (${sec} ثانية)"
    override val mediaVideoNoUrl = "اكتمل التوليد لكن رابط التنزيل غير متوفر"
    override fun mediaVideoFailedStatus(status: String, details: String) = if (details.isNotBlank()) "فشل توليد الفيديو ($status): $details" else "فشل توليد الفيديو ($status)"
    override fun mediaProcessingStatus(status: String, sec: Int) = "🎬 جاري المعالجة ($status)... (${sec} ثانية)"
    override val mediaVideoTimedOut = "انتهت مهلة انتظار توليد الفيديو"
    override val mediaDownloadingVideo = "⬇️ جاري تنزيل ملف الفيديو MP4..."
    override fun mediaDownloadVideoFailed(code: Int) = "فشل تنزيل ملف الفيديو ($code)"
    override val mediaVideoEmpty = "ملف الفيديو الذي تم تنزيله فارغ"
    override val mediaVideoIncomplete = "ملف الفيديو الذي تم تنزيله غير مكتمل"
    override val mediaPrepImage = "🚀 جاري تحضير طلب الصورة..."
    override val mediaImageServiceUnavailable = "خدمة توليد الصور غير متاحة حالياً، يرجى المحاولة لاحقاً."
    override val mediaStartImageFailed = "فشل بدء توليد الصورة"
    override val mediaCannotStartImage = "تعذر بدء توليد الصورة حالياً"
    override val mediaImageReqReceived = "⏳ تم استلام الطلب، جاري توليد الصورة..."
    override fun mediaPollImageError(code: Int) = "خطأ في متابعة الصورة ($code)"
    override fun mediaImageQueued(sec: Int) = "⏳ الصورة في قائمة الانتظار... (${sec} ثانية)"
    override fun mediaImageRendering(sec: Int) = "🎨 جاري رسم ومعالجة الصورة... (${sec} ثانية)"
    override val mediaImageNoUrl = "اكتمل التوليد لكن رابط تنزيل الصورة غير متوفر"
    override fun mediaImageFailedStatus(status: String, details: String) = if (details.isNotBlank()) "فشل توليد الصورة ($status): $details" else "فشل توليد الصورة ($status)"
    override val mediaImageTimedOut = "انتهت مهلة انتظار توليد الصورة"
    override val mediaDownloadingImage = "⬇️ جاري تنزيل الصورة وحفظها..."
    override fun mediaDownloadImageFailed(code: Int) = "فشل تنزيل ملف الصورة ($code)"
    override val mediaImageEmpty = "ملف الصورة الذي تم تنزيله فارغ"
    override val mediaImageIncomplete = "ملف الصورة الذي تم تنزيله غير مكتمل"
    override val mediaGeneratingImageAi = "🎨 جاري توليد الصورة بالذكاء الاصطناعي..."
    override val mediaImageRetryDescError = "تعذر توليد الصورة حالياً، يرجى المحاولة بوصف آخر."
    override val mediaImageTimeoutRetryError = "انتهت مهلة انتظار توليد الصورة، يرجى المحاولة مرة أخرى."
}

object EnglishAppStrings : AppStrings {
    override val languageCode = "en"
    override val appName = "Chat Flash"
    override val appTagline = "Ultra-Fast Next-Gen AI Assistant"

    override val newChat = "New Chat"
    override val switchLanguage = "App Language"
    override val selectLanguageTitle = "Select App Language"
    override val selectLanguageDesc = "Choose your preferred UI language. All screens and layout direction (RTL / LTR) update immediately."
    override val searchLanguagePlaceholder = "Search language..."
    override val regionBaseTitle = "Primary Languages"
    override val regionEuropeanTitle = "European Languages"
    override val regionAsianTitle = "Asian Languages"
    override val regionAfricaMiddleEastTitle = "African & Middle Eastern Languages"
    override val noLanguagesFound = "No matching languages found"
    override val aiModel = "AI Model"
    override val searchPrompt = "Search in chat..."
    override val chooseModelDesc = "Choose Model"
    override val drawerMenuDesc = "Navigation Drawer"
    override val cancelThinkingTopbar = "Cancel"
    override val cancelThinkingButton = "Stop Generating"
    override val googleSignInDesc = "Google Sign-In"
    override val signInShort = "Sign In"
    override val memoryIconDesc = "Chat Flash Memory"
    override val liveVoiceDesc = "Live Voice Mode"
    override val videoStudioDesc = "AI Video Studio"
    override val searchChatsDesc = "Search Chats"
    override val deleteCurrentChatDesc = "Delete Current Chat"
    override val shareChatDesc = "Share & Export Chat"
    override val appThemeDesc = "App Theme"
    override val notificationsDesc = "Notification Settings"
    override val scrollToBottomDesc = "Scroll to bottom"

    override val welcomeTitle = "How can I help you today?"
    override val welcomeSubtitle = "Ask any question, search live web sources, or analyze documents"
    override val serverOnlineBadge = "Connected to ultra-fast Chat Flash servers (Online)"
    override val welcomeGreetingDefault = "Welcome to Chat Flash"
    override fun welcomeGreetingUser(name: String) = "Hello, $name"
    override val welcomeTaglineDesc = "Next-gen AI with persistent memory and one-tap Google Sign-In"
    override val welcomeGoogleBannerTitle = "One-Tap Google Sign-In"
    override val welcomeGoogleBannerSubtitle = "Sync your chats and context automatically"
    override val onlineBadge = "Online"
    override val loggedInDesc = "Signed in"
    override fun recentChatsCount(count: Int) = "Recent Chats ($count)"
    override val viewAll = "View All ☰"
    override val open = "Open"
    override val suggestionSearch = "🌐 Latest global news and breakthroughs today"
    override val suggestionImage = "📝 Summarize this topic and extract key takeaways"
    override val suggestionCode = "💻 Write clean, fast Python code for data processing"
    override val suggestionDialect = "🗣️ Talk to me in natural conversational English"
    override val suggestionsHeader = "Suggestions to get started:"
    override val homeSuggestions = listOf(
        LocalizedSuggestion("🖼️", "Generate AI Image", "A professional businessman standing in a modern office, cinematic lighting, realistic", "image"),
        LocalizedSuggestion("🎬", "Generate AI Video", "a dog running", "video"),
        LocalizedSuggestion("🎥", "Sunset Beach Video", "golden retriever playing on a sunny beach at sunset", "video"),
        LocalizedSuggestion("🦁", "Wildlife Cinematic Video", "a lion standing on a rock in the savanna at sunset", "video"),
        LocalizedSuggestion("🌐", "Live Web Search", "Search the web for today's top tech and science news", "chat"),
        LocalizedSuggestion("✨", "Neon Sports Car Photo", "futuristic luxury sports car parked in a rainy neon city street at night", "image"),
        LocalizedSuggestion("💡", "Brainstorm Startup Ideas", "Suggest 5 practical and profitable tech startup ideas", "chat"),
        LocalizedSuggestion("✍️", "Creative Writing", "Write an engaging short story with vivid storytelling", "chat")
    )

    override val inputHint = "Type a message or ask anything..."
    override val askPlaceholder = "Ask Chat Flash..."
    override val webSearch = "Web Search"
    override val webSearchActive = "Web Search ON"
    override val webSearchInactive = "Web Search OFF"
    override val webSearchBannerActive = "🌐 Live Web Search ON (scanning & verifying web sources)"
    override val enableWebSearchDesc = "Enable Web Search"
    override val disableWebSearchDesc = "Disable Web Search"
    override val searchingWeb = "🌐 Searching the web..."
    override val searchingShort = "🌐 Searching..."
    override val aiThinking = "Chat Flash is thinking..."
    override val generatingMedia = "Generating media with AI..."
    override val generatingVideoMagicHourTitle = "Generating AI Video"
    override val generatingVideoDefaultStatus = "Rendering cinematic AI video scene..."
    override val voiceInput = "Voice dictation"
    override val listening = "Listening to you..."
    override val listeningNowPlaceholder = "Listening now..."
    override val recordingVoiceLabel = "Recording voice note..."
    override val cancelRecordingDesc = "Cancel recording"
    override val sendVoiceDesc = "Send voice note"
    override val send = "Send"
    override val attachMedia = "Attach file or image"
    override val attachMediaDesc = "Attach media (video, PDF, image, audio)"
    override val liveVoiceChat = "Live Voice Chat"
    override val noInternetMessage = "No internet connection available"
    override val noConnectionDesc = "No connection"
    override val guestBannerText = "Guest mode: Chats are temporary and won't be kept after uninstall"
    override val createAccountShort = "Create Account"
    override val manage = "Manage"
    override val activeMemoryPillSuffix = "saved facts"
    override fun activeMemoryPill(count: Int) = "Persistent Memory active ($count saved items)"
    override val youLabel = "You"
    override val likeDesc = "Like"
    override val dislikeDesc = "Dislike"

    override val copy = "Copy"
    override val copied = "Copied to clipboard ✓"
    override val share = "Share"
    override val regenerate = "Regenerate"
    override val readAloud = "Read Aloud"
    override val stopAudio = "Stop Audio"
    override val close = "Close"
    override val clear = "Clear"
    override val done = "Done"
    override val back = "Back"
    override val switchLabel = "Switch"
    override val changeLabel = "Change"
    override val configureLabel = "Configure"

    override val notifPermissionGrantedToast = "Notifications permission enabled ✓"
    override val notifPermissionOptionalToast = "Notification permission is optional; you can enable it later in Settings"
    override val notifPermissionSystemEnabledToast = "Notifications are enabled in system settings ✓"
    override val micPermissionLiveToast = "Microphone permission is required for Live Voice Chat"
    override val micPermissionDictationToast = "Microphone permission is required for voice dictation"
    override val micPermissionVoiceNoteToast = "Microphone permission is required to record voice notes"
    override val chatDeletedToast = "Conversation deleted"
    override fun signedInGoogleToast(email: String) = "Signed in with $email — your data is synced ✓"
    override fun dialectSetToast(dialectName: String) = "Dialect set to: $dialectName ✓"
    override val copiedResponseToast = "Response copied to clipboard ✓"
    override val exportFullChatTitle = "Export Full Conversation"
    override val shareExportResponseTitle = "Share & Export Response"
    override val defaultConversationTitle = "Chat Flash Conversation"
    override val exportedFromLabel = "Exported from Chat Flash"
    override val questionSenderLabel = "👤 You"

    override val webSourcesTitle = "Web Pages & Verified Sources"
    override val webSourcesSubtitle = "Live, verified sources from Google Search"
    override val visitPage = "Visit Page"
    override val copyLink = "Copy Link"
    override val searchQueries = "Queries performed:"
    override val sourcesCount = "sources"
    override val collapse = "Collapse"
    override val expand = "Expand"
    override val openUrlFailedToast = "Unable to open URL in browser"
    override val linkCopiedToast = "Page link copied 📋"
    override val linkCopyFailedToast = "Failed to copy link"

    override val drawerSubtitle = "Fast & Intelligent AI Assistant"
    override val previousChats = "Chat History"
    override val noPreviousChats = "No previous chats yet"
    override val noMatchingResults = "No matching results"
    override val searchConversationsPlaceholder = "Search chats..."
    override fun chatsCountLabel(count: Int) = "$count chats"
    override fun chatsFoundCountLabel(count: Int) = "Found $count chats"
    override val guestModeTitle = "Guest Mode 👤"
    override val guestModeSubtitle = "Temporary chats • Tap to create an account"
    override val personalProfileTitle = "Personal Profile"
    override val personalAccountSavedSubtitle = "Your saved personal account ✨"
    override val memoryCardSubtitle = "Saved preferences & facts"
    override fun activeCountBadge(count: Int) = "$count active"
    override val saveContextToMemory = "Save this chat context to Memory"
    override val generalSettings = "Settings"
    override val appLanguageSetting = "App Language"
    override val worldDialects = "Global Languages & Dialects"
    override val themeSetting = "App Theme"
    override val smartMemory = "Chat Flash Memory"
    override val mediaStudio = "AI Video Studio"
    override val shareDownloadApp = "Share & Download App"
    override val shareDownloadSubtitle = "Chat Flash APK link for your friends"
    override val notifDrawerSubtitle = "Smart alerts, connectivity & replies"
    override val deleteChat = "Delete Chat"
    override val clearCurrentChat = "Clear Current Chat"
    override val clearAllChats = "Clear All Chats"
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val save = "Save"

    override val deleteConvDialogTitle = "Delete Current Conversation"
    override val deleteConvDialogBody = "Are you sure you want to permanently delete this conversation and start fresh?"
    override val deleteConvConfirmButton = "Yes, Delete"
    override val searchChatsDialogTitle = "Search Conversations"
    override val searchKeywordPlaceholder = "Type a keyword to filter titles..."
    override fun totalChatsSavedText(count: Int) = "Total saved conversations: $count"
    override fun searchResultsCountText(found: Int, total: Int) = "Results: $found of $total"
    override val noMatchingResultsInSearch = "No conversations match your search"
    override val clearAllChatsTitle = "Clear All Conversations"
    override val clearAllChatsConfirmText = "Are you sure you want to permanently delete all saved conversations?"
    override val deleteAllButton = "Delete All"
    override val unregisteredAccountTitle = "Account Not Registered"
    override fun unregisteredAccountDesc(email: String) =
        "No account has been registered with ($email) yet.\n\nTap 'Create Account' to save your chats and memories to the cloud immediately."
    override val accountCreatedCloudToast = "Account created & cloud sync enabled ✓"

    override val authHeaderSubtitle = "Sign In & Identity Management"
    override val signInTab = "Sign In"
    override val guestTab = "Guest"
    override val createAccountTab = "Create Account"
    override val deviceGoogleAccountsTitle = "Device Google Accounts"
    override val deviceGoogleAccountsDesc = "Select an account to keep your chats and context saved permanently"
    override val activeNowBadge = "Active Now ✓"
    override val deviceAccountBadge = "Device 📱"
    override val removeAccountDesc = "Remove Account"
    override val accountRemovedToast = "Account removed"
    override val checkingDeviceAccounts = "Checking accounts on your device..."
    override val signInWithPhoneGoogle = "Sign in with Google from your device"
    override val addOrCreateAnotherAccount = "Add or create a new account"
    override val guestWarningTitle = "Important Notice About Guest Mode"
    override val guestWarningBody = "• Use the app directly as a guest without entering an email.\n• Conversations in Guest mode are temporary.\n• If you uninstall or clear the app, guest chats will not be preserved."
    override val continueAsGuestButton = "Continue as Guest 👤"
    override val signedInAsGuestToast = "Signed in as Guest. Chats are temporary for this session."
    override val permanentAccountFeatureTitle = "Permanent Cloud Account"
    override val permanentAccountFeatureDesc = "Creating an account securely saves your conversations and memories to the cloud so they remain available even after reinstalling."
    override val chooseAvatarLabel = "Choose account badge:"
    override val avatarNames = listOf("Bolt", "AI", "Star", "Rocket", "Crown", "Creative")
    override val fullNameLabel = "Full Name or Nickname"
    override val fullNamePlaceholder = "Enter your name..."
    override val emailLabel = "Email Address"
    override val emailPlaceholder = "name@example.com"
    override val invalidAccountToast = "Please enter your name and a valid email address"
    override val createAccountSubmitButton = "Create Account & Save Forever ✨"
    override val accountCreatedToast = "Account created and chats saved successfully ✓"
    override val exitGuestModeButton = "Exit Guest Mode"
    override fun signOutCurrentAccount(name: String) = "Sign out ($name)"
    override val signedOutToast = "Signed out"
    override fun signedInAccountToast(name: String) = "Signed in as $name — your data is saved ✓"
    override fun unregisteredCreateDesc(email: String) =
        "No account has been created with ($email) yet.\n\nTap 'Create Account' to start saving your chats and context to the cloud."

    override val chooseModelTitle = "Choose Chat Flash Model"
    override val modelSelectedDesc = "Selected"
    override val modelFlashDesc = "Latest and fastest model for Q&A, summaries, image & video analysis, and daily tasks"
    override val modelFlashBadge = "Recommended"
    override val modelArgonDesc = "Most powerful model for advanced reasoning, coding, and complex math"
    override val modelArgonBadge = "Deep Reasoning"
    override val modelLiteDesc = "Ultra-fast latency for quick chats and lightweight everyday tasks"
    override val modelLiteBadge = "Ultra Fast"
    override val modelImageDesc = "Generate realistic photos & artwork from text descriptions"
    override val modelImageBadge = "AI Image"
    override val modelVideoDesc = "Generate MP4 videos from text prompts with AI"
    override val modelVideoBadge = "AI Video"
    override val modelOmniDesc = "Generate & conversationally edit videos with synchronized audio via Gemini Omni 1.2 Flash"
    override val modelOmniBadge = "Omni 1.2"
    override val videoOmniBadge = "Omni 1.2 Flash"
    override val videoFollowUpHint = "Describe an edit to the previous video (e.g., make it sunset with soft rain)..."
    override val videoResetSessionLabel = "New Video"
    override val topbarDirectOmniVideo = "Omni 1.2 Video • 1080p • 15s"
    override val topbarOmniModeChip = "Omni 1.2 Flash"
    override val topbarImageChip = "AI Image Studio"

    override val videoStudioTitle = "AI Video Studio"
    override val aiVideoTitle = "AI Video"
    override val videoStudioSecurityBanner = ""
    override val videoGeneratedSuccess = "Video generated successfully!"
    override val saveToGallery = "Save to Gallery"
    override val savedVideoToast = "Video saved to gallery 🎬✓"
    override val saveVideoFailedToast = "Could not save video to gallery"
    override val sendToChat = "Send to Chat"
    override val shareVideo = "Share Video"
    override val generatingVideoMagicHour = "Generating AI video..."
    override val operationCancelledToast = "Operation cancelled"
    override val videoPromptLabel = "✍️ Video Prompt:"
    override val videoPromptPlaceholder = "Example: a dog running in a park at sunset"
    override val videoAspectRatioLabel = "📐 Aspect Ratio:"
    override val ratioLandscape = "Landscape (16:9)"
    override val ratioPortrait = "Portrait (9:16)"
    override val ratioSquare = "Square (1:1)"
    override val videoResolutionLabel = "🎞️ Resolution:"
    override val videoDurationLabel = "⏱️ Duration:"
    override val secondsUnit = "sec"
    override val quickIdeasLabel = "💡 Quick Ideas:"
    override val videoGeneratedToast = "🎬 Video generated successfully!"
    override val videoGenerationFailedFallback = "Failed to generate video"
    override val generatingButtonLabel = "Generating..."
    override val generateVideoButtonLabel = "Generate Video"

    override val videoPreviewDesc = "Video preview"
    override val videoPlayError = "Unable to play video file"
    override val play = "Play"
    override val pause = "Pause"
    override val replay = "Replay"
    override val mute = "Mute"
    override val unmute = "Unmute"
    override val fullscreen = "Fullscreen"

    override val liveSubtitle = "Live Smart Voice Conversation"
    override val liveListening = "Listening 🟢"
    override val liveProcessing = "Thinking ⚡"
    override val liveSpeaking = "Speaking 🔊"
    override val livePaused = "Paused ⏸️"
    override val liveVoiceBadge = "✨ Crystal-Clear Natural Voice"
    override val micTurnOff = "Mute Microphone"
    override val micTurnOn = "Unmute Microphone"
    override val endVoiceCall = "End Voice Call"

    override val memoryBannerDesc = "Chat Flash remembers your preferences and key facts across chats for tailored replies without repeating yourself."
    override val addNewMemory = "Add Memory"
    override val clearAll = "Clear All"
    override val filterAll = "All"
    override val filterPreferences = "Preferences"
    override val filterFacts = "Facts"
    override val filterInstructions = "Instructions"
    override val noMemoriesTitle = "No saved memories yet"
    override val noMemoriesSubtitle = "Chat with Chat Flash to auto-learn preferences, or tap a preset below:"
    override val memoryPresets = listOf(
        "Prefers clear, concise, and practical answers" to "PREFERENCE",
        "Works as an Android developer using Jetpack Compose" to "FACT",
        "Prefers code examples with helpful inline comments" to "INSTRUCTION",
        "Student who likes lessons summarized in bullet points" to "FACT"
    )
    override val clearMemoryTitle = "Clear Chat Flash Memory"
    override val clearMemoryConfirmText = "Are you sure you want to delete all saved memories and preferences?"
    override val catPreferenceLabel = "Preference"
    override val catFactLabel = "Fact"
    override val catInstructionLabel = "Instruction"
    override val catContextLabel = "Context"
    override val autoSavedBadge = "✨ Auto-saved"
    override val deleteMemoryDesc = "Delete memory"
    override val addMemoryModalTitle = "Add to Chat Flash Memory"
    override val addMemoryModalDesc = "Enter a detail or preference you want Chat Flash to remember in every reply:"
    override val addMemoryPlaceholder = "Example: Always write code samples in Kotlin..."
    override val memoryTypeLabel = "Category:"
    override val typePreference = "Preference"
    override val typeFact = "Fact"
    override val typeInstruction = "Instruction"
    override val saveMemoryButton = "Save Memory"

    override val themeDialogSubtitle = "Customize Dark, Light & System themes"
    override val themeAccessibilityNote = "Chat Flash supports Material 3 accessibility with high-contrast text for comfortable reading in any lighting."
    override val themeSystemTitle = "System Default (Auto)"
    override val themeSystemSubtitle = "Automatically follows your device system theme for comfort and battery life"
    override val themeDarkTitle = "Dark Mode"
    override val themeDarkSubtitle = "Sleek dark palette gentle on the eyes in low light and saves battery"
    override val themeLightTitle = "Light Mode"
    override val themeLightSubtitle = "Crisp bright daylight appearance with crystal-clear contrast"

    override val notifTitle = "App Notifications"
    override val notifSubtitle = "Chat alerts & instant updates"
    override val notifPermMissingTitle = "Notification Permission Disabled"
    override val notifPermMissingDesc = "Grant notification permission to receive alerts for AI responses and internet reconnection."
    override val grantNotifPermButton = "Enable Notification Permission"
    override val notifPermGranted = "Notification permission is active ✓"
    override val notifMasterTitle = "Enable All Notifications"
    override val notifMasterSubtitle = "Master control for Chat Flash notifications"
    override val notifMediaTitle = "AI Media & Connectivity"
    override val notifMediaSubtitle = "Instant alerts when AI image or video finishes or internet returns"
    override val notifChatTitle = "Chat Flash Replies"
    override val notifChatSubtitle = "Notify when the assistant completes responses and summaries"
    override val notifDailyTitle = "AI Tips & Inspiration"
    override val notifDailySubtitle = "Daily creative prompts to explore Chat Flash capabilities"
    override val notifTestTitle = "Test Device Notifications"
    override val notifTestDesc = "Tap to verify notifications appear in your notification shade."
    override val notifTestButton = "Send Test Notification"
    override val notifTestSentToast = "Test notification sent! Check your status bar 🔔"
    override val notifTestDeniedToast = "Please enable notifications in system settings"

    override val dialectsSubtitle = "Speak and listen in your favorite accent or language"
    override val searchDialectPlaceholder = "Search any language or dialect worldwide..."
    override val quickArabicDialectsTitle = "⚡ Quick access to Arabic dialects:"
    override val selectedLabel = "Selected"
    override val categoryAutoLabel = "Auto"
    override val categoryArabicDialectsLabel = "Arabic Dialects"
    override val categoryWorldLanguagesLabel = "World Languages"

    override val officialApkTitle = "Official Android Installer (APK)"
    override val apkInfoDesc = "File size: 26 MB • Compatible with Android 8.0+"
    override val downloadApkButton = "Download APK (26 MB)"
    override val shareWithFriendsButton = "Share Download Link with Friends"
    override val faqTitle = "💡 Frequently Asked Questions (FAQ):"
    override val faqQ1 = "• Are conversations and info saved?\nYes, your conversations and account history are securely synced to the cloud."
    override val faqQ2 = "• Requirements:\nRuns on Android 8.0+ with a standard internet connection."
    override val shareViaSocialTitle = "Direct share via social apps:"
    override val socialWhatsapp = "WhatsApp"
    override val socialTelegram = "Telegram"
    override val socialFacebook = "Facebook"
    override val socialX = "X / Twitter"
    override val copyDirectLink = "Copy Direct Download Link"
    override val openLinkFailedToast = "Unable to open link"
    override val shareLinkCopiedToast = "Download link copied to clipboard ✓"
    override val shareSubject = "Download Chat Flash for Android"
    override val shareChooserTitle = "Share Chat Flash download link via"
    override val sharePromoText = "⚡ Download Chat Flash for Android — Ultra-fast AI assistant, live web search, and cloud sync!\n\nDownload link:\n$CHAT_FLASH_APP_URL"
    override val shareShortPromo = "Download Chat Flash for Android"

    override val shareRespSubtitle = "Copy or share this reply with other apps"
    override val shareConvSubtitle = "Export or copy the entire chat session"
    override val contentPreview = "Content Preview:"
    override val copyToClipboardTitle = "Copy Text to Clipboard"
    override val copyToClipboardSubtitle = "Copy content instantly to paste anywhere"
    override val shareExternalTitle = "Share via Other Apps"
    override val shareExternalSubtitle = "Send to WhatsApp, Telegram, Notes, or Email"
    override val shareQaTitle = "Share Question & Answer Together"
    override val shareQaSubtitle = "Combine your prompt and AI answer into a single message"
    override val shareChooserExternal = "Share via app"
    override val clipboardReplyLabel = "Chat Flash Reply"
    override val shareFromChatFlashSubject = "Shared from Chat Flash"
    override val qaSubject = "Q&A - Chat Flash"
    override fun qaCombinedText(question: String, answer: String) =
        "❓ Question:\n$question\n\n💡 Chat Flash Reply:\n$answer\n\n— Generated with Chat Flash"

    override val attachMediaTitle = "Attach Media for Chat Flash"
    override val attachMediaSubtitle = "Send images, videos, PDF documents, or voice notes and Chat Flash will analyze them immediately."
    override val aiVideoStudioCardSubtitle = "Describe your video and generate an MP4 clip with AI"
    override val deviceAttachmentsTitle = "📁 Media & Files from Your Device"
    override val attachImageTitle = "Image"
    override val attachImageSubtitle = "Photo gallery"
    override val attachVideoTitle = "Video"
    override val attachVideoSubtitle = "Analyze video clips"
    override val attachPdfTitle = "PDF Document"
    override val attachPdfSubtitle = "Read & summarize"
    override val attachAudioTitle = "Voice Note"
    override val attachAudioSubtitle = "Live audio message"
    override val imageReadyLabel = "Image ready for analysis"
    override val videoReadyLabel = "Video ready for analysis"
    override val pdfReadyLabel = "PDF document ready to read"
    override val audioReadyLabel = "Voice note attached"
    override val fileReadyLabel = "Attachment ready"
    override val removeAttachmentDesc = "Remove attachment"
    override val videoClipDefault = "Video clip"
    override val videoAiGeneratedHint = "🎬 AI Generated Video • Tap to play"
    override val videoTapToPlayHint = "Video • Tap to watch"
    override val noVideoPlayerToast = "No video player available to open this file"
    override val pdfDocDefault = "PDF Document"
    override val pdfTapToOpenHint = "PDF Document • Tap to open"
    override val noPdfReaderToast = "No PDF reader app available"
    override val voiceNoteDefault = "Voice Note"
    override val audioListeningStatus = "Playing..."
    override val audioTapToListenStatus = "Voice message • Tap to listen"

    override val aiGeneratedImageTitle = "AI Generated Image"
    override val fullscreenImageDesc = "View fullscreen image"
    override val saveImageDesc = "Save image"
    override val saveToGalleryButton = "Save to Gallery"
    override val imageSavedGalleryToast = "Image saved to gallery 🖼️✓"
    override val imageSavedFolderToast = "Image saved to media folder ✓"
    override val shareImageVia = "Share image via"
    override val imageSharedPromo = "Created with Chat Flash AI ✨"
    override val zoomFullscreenDesc = "Fullscreen"
    override val copyPromptChip = "Copy Prompt 📋"
    override val copiedPromptToast = "Prompt copied 📋✨"
    override val copiedCodeToast = "Code copied"
    override val copyPromptDesc = "Copy prompt"
    override val copyCodeDesc = "Copy code"

    override val studioTitle = "AI Image Studio"
    override val imageStudioDesc = "AI Image Studio"
    override val aiImageStudioCardTitle = "AI Image Studio"
    override val aiImageStudioCardSubtitle = "Turn prompts into realistic AI-generated images"
    override val describeImage = "✍️ Image Prompt:"
    override val generateNow = "Generate Image"
    override val aspectRatio = "📐 Aspect Ratio:"
    override val style = "🎨 Image Style:"
    override val imageToolRealisticLabel = "Realistic Photo"
    override val imageToolArtLabel = "Digital Art"
    override val imageToolAnimeLabel = "Anime"
    override val imageToolGeneralLabel = "General"
    override val imageResolutionLabel = "🖼️ Resolution:"
    override val imageGeneratedSuccess = "Image generated successfully!"
    override val imageGeneratedToast = "🖼️ Image generated successfully!"
    override val imageGenerationFailedFallback = "Failed to generate image"
    override val generatingImageMagicHour = "Generating AI image..."
    override val shareImage = "Share Image"
    override val imagePromptPlaceholder = "Example: A professional businessman standing in a modern office, cinematic lighting, realistic"
    override val fiveElementsBadge = "High-quality AI image generation • Save directly to gallery."
    override val inspirationsTitle = "💡 Ideas for inspiration (tap to try):"

    override val guestDisplayName = "Guest"
    override fun voiceNoteAttachmentName(seconds: Int) = "Voice note (${seconds}s)"
    override val chatsRestoredCloudNotification = "Restored your chats and memories from the cloud ☁️"
    override val backOnlineNotification = "⚡ You're back online!"
    override val cancelledSuccessNotification = "Cancelled successfully"
    override val savedToMemoryNotification = "Saved to Chat Flash memory"
    override val clearedMemoriesNotification = "Cleared all memories"
    override val addedContextToMemoryNotification = "Added conversation context to Chat Flash memory"
    override fun memoryRememberedNotification(content: String) = "🧠 Chat Flash remembered: $content"
    override val convTitleVideoAnalysis = "Video Analysis"
    override val convTitlePdfAnalysis = "PDF Analysis"
    override val convTitleVoiceNote = "Voice Note"
    override val convTitleImageAnalysis = "Image Analysis"
    override val convTitleAttachmentAnalysis = "Attachment Analysis"
    override val attachmentPromptVideo = "Please watch and analyze this video and explain its key details clearly."
    override val attachmentPromptPdf = "Please read this PDF document and summarize its content and key points."
    override val attachmentPromptAudio = "Please listen to this audio clip, transcribe it, and respond accurately."
    override val attachmentPromptDefault = "Please inspect and analyze this attachment and answer accurately."
    override val noModelResponseError = "No response text was received from the model."
    override val timeout60sError = "Request timed out (60s) while generating the response. Please try again."
    override fun appCheckError(detail: String) = "App security verification failed: $detail"
    override val rateLimitError = "Rate limit temporarily reached. Please wait a moment and try again."
    override fun aiServiceError(detail: String) = "Unable to reach AI service: $detail"
    override val regeneratingPlaceholder = "Regenerating..."
    override val defaultAttachmentName = "Attachment"
    override val liveWelcomeGreeting = "Welcome! I'm Chat Flash — talk to me and I'll reply by voice ✨"
    override val liveListeningStatusPrompt = "Listening now... Go ahead and speak 🎙️"
    override val liveMissedAudioPrompt = "Didn't catch that... Please speak again 🎙️"
    override val liveVoiceCallTitle = "Live Voice Call"
    override val liveFallbackReply = "Got it! Let me help you with that."
    override val liveListeningNextPrompt = "Listening... Ask your next question 🎙️"
    override val liveMicPausedStatus = "Microphone paused"
    override val liveCallEndedStatus = "Voice call ended"
    override fun liveAiError(detail: String) = "Could not reach AI service: $detail"
    override val signInCancelledMsg = "Account selection cancelled"
    override val signInUnavailableMsg = "Google One-Tap is unavailable on this device. You can sign in or create an account below."
    override fun signedInGoogleUserMsg(name: String) = "Signed in with Google: $name"
    override val defaultUserName = "User"
    override fun welcomeUserMsg(name: String) = "Welcome to Chat Flash, $name!"
    override val loginEmailSubject = "Chat Flash Sign-In Confirmation"
    override fun loginEmailBody(name: String, dateStr: String) =
        "Hello $name,\n\nYou have successfully signed in to your Chat Flash account at $dateStr."
    override val generatingImageStatus = "Generating AI image 🖼️..."
    override val imageSentSuccessText = "🖼️ Your image has been generated successfully! ✨\nTap the image to view full screen or save it to your gallery."
    override val aiImageMediaName = "AI Image"
    override val imageDoneNotif = "🖼️ Image generated successfully"
    override fun imageGenFailedError(detail: String) = "Failed to generate image: $detail"
    override val generatingVideoStatus = "Generating AI video 🎥..."
    override val videoSentSuccessText = "🎬 Your video has been generated successfully! ✨\nTap to play in full screen or save to your gallery."
    override val aiVideoMediaName = "AI Video"
    override val videoDoneNotif = "🎬 Video generated successfully"
    override fun videoGenFailedError(detail: String) = "Failed to generate video: $detail"
    override val dailyInspirationTips = listOf(
        "Live Web Search" to "Try asking: 'What are today's latest science and tech breakthroughs?'",
        "Smart Document Analysis" to "Attach a PDF or report and Chat Flash will summarize its key insights immediately.",
        "Global Dialects & Languages" to "Talk with Chat Flash in your favorite language or regional dialect anytime."
    )
    override fun userVideoPromptMsg(prompt: String) = "🎬 Generate video: $prompt"
    override val videoInsertedNotif = "🎬 Video saved and added to chat"
    override fun userImagePromptMsg(prompt: String) = "🖼️ Generate image: $prompt"
    override val imageInsertedNotif = "🖼️ Image saved and added to chat"
    override fun memoryPrefersFormat(pref: String) = "Prefers $pref"
    override fun memoryWorksAsFormat(job: String) = "Works as $job"

    override val speechUnavailableError = "Speech recognition is unavailable on this device. Please enable Google Speech Services."
    override val speechNoMatchError = "Didn't catch that, please speak again"
    override val speechTimeoutError = "Listening timed out"
    override val speechNetworkError = "Check your internet connection for speech recognition"
    override val speechAudioError = "Unable to access microphone"
    override val speechPermError = "Microphone permission is required"
    override val speechTryAgainError = "Please try again"
    override val speechStartMicError = "Could not start microphone"

    override val notifChannelMediaName = "Connection & Media Alerts"
    override val notifChannelMediaDesc = "Internet connection restoration, media completion, and system updates"
    override val notifChannelChatName = "Chat Flash AI Responses"
    override val notifChannelChatDesc = "Notifications when AI answers and analysis arrive"
    override val notifChannelTipsName = "Daily AI Inspiration & Tips"
    override val notifChannelTipsDesc = "Creative prompts and smart tips to explore Chat Flash capabilities"
    override val notifImageReadyTitle = "🖼️ Your AI Image is Ready!"
    override fun notifImageReadyShort(snippet: String) = "Generated: \"$snippet\""
    override fun notifImageReadyBig(prompt: String) = "Your image was generated successfully:\n\"$prompt\"\nTap to view full screen and save to your device."
    override val notifVideoReadyTitle = "🎬 Your AI Video is Ready!"
    override fun notifVideoReadyShort(snippet: String) = "Video ready: \"$snippet\""
    override fun notifVideoReadyBig(prompt: String) = "Your AI video is ready:\n\"$prompt\"\nTap to play or save to your gallery."
    override fun notifDailyTipTitle(tipTitle: String) = "💡 Daily Inspiration: $tipTitle"
    override fun notifDailyTipBig(tipBody: String) = "$tipBody\n\nTap to try this idea directly with Chat Flash."
    override val notifTestPushTitle = "⚡ Test Notification from Chat Flash"
    override val notifTestPushShort = "Notifications are enabled and working properly on your device ✓"
    override val notifTestPushBig = "Welcome! Chat Flash notifications are active.\nYou will receive instant alerts for AI responses, internet restoration, and creative tips."
    override val notifLoginTitle = "🔒 Sign-In Confirmation - Chat Flash"
    override fun notifLoginShort(name: String, email: String) = "Welcome $name, you signed in successfully ($email)"
    override fun notifLoginBig(name: String, email: String) = "Hello $name, you have successfully signed in to your Chat Flash account.\nA security sign-in confirmation has been recorded for your email ($email)."
    override val notifInternetBackShort = "You're back online!"
    override fun notifInternetBackBig(msg: String) = "$msg Internet connection has been restored. You can continue your conversations."

    override fun webSearchResultsTitle(query: String) = "Google Search Results: $query"
    override fun webSearchResultsSnippet(query: String) = "Instant search results, news sites, and verified web sources for $query"
    override fun wikiTitle(query: String) = "Wikipedia - $query"
    override val wikiSubdomain = "en"
    override fun wikiSnippet(query: String) = "Verified articles, references, and detailed overview of $query"
    override fun googleNewsTitle(query: String) = "Google News - Latest on $query"
    override val googleNewsHl = "en-US"
    override val googleNewsSnippet = "Live comprehensive news coverage from global agencies and publications"
    override fun webSearchSummary(count: Int) = "Searched the web and retrieved $count verified sources"

    override val mediaPrepVideo = "🚀 Preparing video request..."
    override val mediaVideoServiceUnavailable = "Video generation service is currently unavailable, please try again later."
    override val mediaAuthUnverified = "Service authorization could not be verified."
    override val mediaStartVideoFailed = "Failed to start video generation"
    override val mediaCannotStartVideo = "Unable to start video generation right now"
    override val mediaRequestReceived = "⏳ Request received, preparing..."
    override fun mediaPollVideoError(code: Int) = "Error checking video status ($code)"
    override fun mediaVideoQueued(sec: Int) = "⏳ Video queued... (${sec}s)"
    override fun mediaVideoRendering(sec: Int) = "🎬 Rendering video... (${sec}s)"
    override val mediaVideoNoUrl = "Generation completed, but download URL is missing"
    override fun mediaVideoFailedStatus(status: String, details: String) = if (details.isNotBlank()) "Video generation failed ($status): $details" else "Video generation failed ($status)"
    override fun mediaProcessingStatus(status: String, sec: Int) = "🎬 Processing ($status)... (${sec}s)"
    override val mediaVideoTimedOut = "Video generation timed out"
    override val mediaDownloadingVideo = "⬇️ Downloading MP4 video file..."
    override fun mediaDownloadVideoFailed(code: Int) = "Failed to download video ($code)"
    override val mediaVideoEmpty = "Downloaded video file is empty"
    override val mediaVideoIncomplete = "Downloaded video file is incomplete"
    override val mediaPrepImage = "🚀 Preparing image request..."
    override val mediaImageServiceUnavailable = "Image generation service is currently unavailable, please try again later."
    override val mediaStartImageFailed = "Failed to start image generation"
    override val mediaCannotStartImage = "Unable to start image generation right now"
    override val mediaImageReqReceived = "⏳ Request received, generating image..."
    override fun mediaPollImageError(code: Int) = "Error checking image status ($code)"
    override fun mediaImageQueued(sec: Int) = "⏳ Image queued... (${sec}s)"
    override fun mediaImageRendering(sec: Int) = "🎨 Rendering image... (${sec}s)"
    override val mediaImageNoUrl = "Generation completed, but image download URL is missing"
    override fun mediaImageFailedStatus(status: String, details: String) = if (details.isNotBlank()) "Image generation failed ($status): $details" else "Image generation failed ($status)"
    override val mediaImageTimedOut = "Image generation timed out"
    override val mediaDownloadingImage = "⬇️ Downloading and saving image..."
    override fun mediaDownloadImageFailed(code: Int) = "Failed to download image ($code)"
    override val mediaImageEmpty = "Downloaded image file is empty"
    override val mediaImageIncomplete = "Downloaded image file is incomplete"
    override val mediaGeneratingImageAi = "🎨 Generating AI image..."
    override val mediaImageRetryDescError = "Could not generate an image right now. Please try another description."
    override val mediaImageTimeoutRetryError = "Image generation timed out. Please try again."
}

object LocalizationManager {
    fun getStrings(language: AppLanguage): AppStrings {
        return when (language) {
            AppLanguage.ARABIC -> ArabicAppStrings
            AppLanguage.ENGLISH -> EnglishAppStrings
            AppLanguage.FRENCH -> FrenchAppStrings
            AppLanguage.GERMAN -> GermanAppStrings
            AppLanguage.SPANISH_ES -> SpanishEsAppStrings
            AppLanguage.SPANISH_419 -> Spanish419AppStrings
            AppLanguage.ITALIAN -> ItalianAppStrings
            AppLanguage.PORTUGUESE_BR -> PortugueseBrAppStrings
            AppLanguage.PORTUGUESE_PT -> PortuguesePtAppStrings
            AppLanguage.RUSSIAN -> RussianAppStrings
            AppLanguage.DUTCH -> DutchAppStrings
            AppLanguage.POLISH -> PolishAppStrings
            AppLanguage.TURKISH -> TurkishAppStrings
            AppLanguage.SWEDISH -> SwedishAppStrings
            AppLanguage.CHINESE_CN -> ChineseCnAppStrings
            AppLanguage.CHINESE_TW -> ChineseTwAppStrings
            AppLanguage.CHINESE_HK -> ChineseHkAppStrings
            AppLanguage.JAPANESE -> JapaneseAppStrings
            AppLanguage.KOREAN -> KoreanAppStrings
            AppLanguage.HINDI -> HindiAppStrings
            AppLanguage.INDONESIAN -> IndonesianAppStrings
            AppLanguage.THAI -> ThaiAppStrings
            AppLanguage.VIETNAMESE -> VietnameseAppStrings
            AppLanguage.SWAHILI -> SwahiliAppStrings
            AppLanguage.AMHARIC -> AmharicAppStrings
            AppLanguage.AFRIKAANS -> AfrikaansAppStrings
            AppLanguage.ZULU -> ZuluAppStrings
        }
    }

    fun getStringsByCode(code: String?): AppStrings = getStrings(AppLanguage.fromCode(code))
}

val LocalAppStrings = compositionLocalOf<AppStrings> { ArabicAppStrings }
