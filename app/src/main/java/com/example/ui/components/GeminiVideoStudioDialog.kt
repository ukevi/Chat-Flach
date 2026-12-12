package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.LocalAppStrings
import com.example.ui.theme.GeminiBlue
import com.example.ui.theme.InterFontFamily
import com.example.util.AiMediaEngine
import com.example.util.AiQuotaHelper
import com.example.util.EnhancedPromptResult
import com.example.util.GeneratedMediaResult
import com.example.util.MediaUtils
import com.example.util.QuotaOrRateLimitException
import com.example.util.VideoPromptEnhancer
import com.example.util.VideoStylePreset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private enum class FailedStudioAction {
    ENHANCE,
    GENERATE,
    REFINE
}

/**
 * Bilingual (Arabic RTL / English LTR) AI Video Studio Dialog
 * featuring AI Director Prompt Enhancement, Gemini Omni 1.2 Flash generation,
 * reference image support, native audio cues, multi-turn refinement, and session history.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiVideoStudioDialog(
    initialPrompt: String = "",
    onDismiss: () -> Unit,
    onSendVideoToChat: (videoUri: String, thumbUri: String, prompt: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val clipboardManager = LocalClipboardManager.current
    val defaultIsRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    var isStudioArabic by remember { mutableStateOf(defaultIsRtl) }
    val copy = remember(isStudioArabic) { StudioCopy(isStudioArabic) }
    val targetDirection = if (isStudioArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Prompt & Enhancement State
    var ideaText by remember { mutableStateOf(initialPrompt) }
    var enhancedPromptText by remember { mutableStateOf("") }
    var enhancementResult by remember { mutableStateOf<EnhancedPromptResult?>(null) }
    var isEnhancingPrompt by remember { mutableStateOf(false) }

    // Video Controls State
    var referenceImageUri by remember { mutableStateOf<String?>(null) }
    var selectedAspectRatio by remember { mutableStateOf("16:9") }
    var selectedDurationSec by remember { mutableIntStateOf(15) }
    var selectedResolution by remember { mutableStateOf("1080p") }
    var selectedStyle by remember { mutableStateOf(VideoStylePreset.CINEMATIC_REALISTIC) }
    var nativeAudioEnabled by remember { mutableStateOf(true) }
    var audioDescription by remember { mutableStateOf("") }

    // Generation & Playback State
    var isGeneratingVideo by remember { mutableStateOf(false) }
    var generationProgress by remember { mutableFloatStateOf(0f) }
    var currentStageText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorBadge by remember { mutableStateOf<String?>(null) }
    var lastFailedAction by remember { mutableStateOf<FailedStudioAction?>(null) }
    var isBillingOrQuotaError by remember { mutableStateOf(false) }
    var generationJob by remember { mutableStateOf<Job?>(null) }
    var isStoryboardVisible by remember { mutableStateOf(false) }
    var isGeneratingStoryboard by remember { mutableStateOf(false) }
    var storyboardJob by remember { mutableStateOf<Job?>(null) }
    var lastStoryboardKey by remember { mutableStateOf("") }

    var generatedResult by remember { mutableStateOf<GeneratedMediaResult?>(null) }
    var generatedVideoPromptUsed by remember { mutableStateOf("") }
    var lastInteractionId by remember { mutableStateOf<String?>(null) }
    var refinementText by remember { mutableStateOf("") }
    var lastRefinementCue by remember { mutableStateOf("") }
    var sessionHistory by remember { mutableStateOf<List<VideoClipHistoryItem>>(emptyList()) }

    val leftScrollState = rememberScrollState()
    val rightScrollState = rememberScrollState()
    val compactScrollState = rememberScrollState()
    var lastRealProgressAtMs by remember { mutableLongStateOf(0L) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            referenceImageUri = uri.toString()
        }
    }

    val quickIdeas = remember(isStudioArabic) {
        if (isStudioArabic) {
            listOf(
                "قطة برتقالية تقود دراجة نارية في شوارع طوكيو الممطرة ليلاً",
                "سيارة رياضية تنطلق بسرعة على طريق ساحلي وقت الغروب",
                "رائد فضاء يمشي على كوكب متوهج تحت سماء سديم أرجوانية",
                "طائرة مسيّرة تحلق فوق جبال خضراء يلفها الضباب عند الفجر"
            )
        } else {
            listOf(
                "An orange cat riding a vintage motorcycle through rainy neon Tokyo streets",
                "A sleek sports car racing along a coastal cliff highway at golden hour",
                "An astronaut exploring a bioluminescent alien forest under purple nebulae",
                "Drone aerial sweep over misty emerald mountain peaks at sunrise"
            )
        }
    }

    fun copyToClipboard(text: String, customToast: String = copy.copiedToast) {
        if (text.isBlank()) return
        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(context, customToast, Toast.LENGTH_SHORT).show()
    }

    fun copyCinematicPrompt() {
        val textToCopy = enhancedPromptText.trim().ifBlank { ideaText.trim() }
        copyToClipboard(textToCopy, copy.copiedCinematicToast)
    }

    fun buildStoryboardKey(source: String): String =
        "${source.trim()}|${selectedStyle.id}|$selectedAspectRatio|$selectedDurationSec"

    fun runStoryboardBreakdown(preserveExistingPrompt: Boolean, forceRefresh: Boolean = false) {
        val sourceIdea = ideaText.trim().ifBlank { enhancedPromptText.trim() }
        if (sourceIdea.isBlank()) return
        val targetKey = buildStoryboardKey(sourceIdea)
        isStoryboardVisible = true
        if (!forceRefresh && enhancementResult?.storyboardShots?.isNotEmpty() == true && lastStoryboardKey == targetKey) {
            return
        }
        storyboardJob?.cancel()
        isGeneratingStoryboard = true
        storyboardJob = scope.launch {
            try {
                val res = VideoPromptEnhancer.enhancePrompt(
                    context = context,
                    rawIdea = sourceIdea,
                    stylePreset = selectedStyle,
                    aspectRatio = selectedAspectRatio,
                    durationSeconds = selectedDurationSec,
                    nativeAudioEnabled = nativeAudioEnabled,
                    audioDescription = audioDescription.trim(),
                    referenceImageUri = referenceImageUri
                )
                enhancementResult = res
                lastStoryboardKey = targetKey
                if (!preserveExistingPrompt || enhancedPromptText.isBlank()) {
                    enhancedPromptText = res.enhancedPrompt
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (errorMessage.isNullOrBlank()) {
                    errorMessage = copy.formatFriendlyError(e.message, e)
                    errorBadge = copy.classifyErrorBadge(e, e.message)
                }
            } finally {
                isGeneratingStoryboard = false
            }
        }
    }

    fun runEnhancePrompt() {
        val raw = ideaText.trim().ifBlank { enhancedPromptText.trim() }
        if (raw.isBlank() || isEnhancingPrompt || isGeneratingVideo) return
        isEnhancingPrompt = true
        errorMessage = null
        errorBadge = null
        lastFailedAction = null
        isBillingOrQuotaError = false
        currentStageText = copy.stageEnhancing

        scope.launch {
            try {
                val res = VideoPromptEnhancer.enhancePrompt(
                    context = context,
                    rawIdea = raw,
                    stylePreset = selectedStyle,
                    aspectRatio = selectedAspectRatio,
                    durationSeconds = selectedDurationSec,
                    nativeAudioEnabled = nativeAudioEnabled,
                    audioDescription = audioDescription.trim(),
                    referenceImageUri = referenceImageUri,
                    onStatusUpdate = { isRetryWait, waitSec ->
                        if (isRetryWait) {
                            scope.launch(Dispatchers.Main.immediate) {
                                currentStageText = copy.stageRateLimitWait(waitSec)
                            }
                        }
                    }
                )
                enhancementResult = res
                lastStoryboardKey = buildStoryboardKey(raw)
                enhancedPromptText = res.enhancedPrompt
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = copy.formatFriendlyError(e.message, e)
                errorBadge = copy.classifyErrorBadge(e, e.message)
                lastFailedAction = FailedStudioAction.ENHANCE
                isBillingOrQuotaError = AiQuotaHelper.isBillingOrZeroQuotaError(e, e.message) ||
                    AiQuotaHelper.isQuotaOrRateLimitError(e, e.message)
            } finally {
                isEnhancingPrompt = false
                if (!isGeneratingVideo) currentStageText = ""
            }
        }
    }

    fun runVideoGeneration(isRefinement: Boolean, overridePrompt: String? = null) {
        if (isGeneratingVideo || isEnhancingPrompt) return
        val rawPromptCandidate = (overridePrompt ?: if (isRefinement) {
            refinementText.trim()
        } else {
            enhancedPromptText.trim().ifBlank { ideaText.trim() }
        }).trim()

        if (rawPromptCandidate.isBlank()) return

        isGeneratingVideo = true
        errorMessage = null
        errorBadge = null
        lastFailedAction = null
        isBillingOrQuotaError = false
        generationProgress = 0.04f
        val shouldAutoEnhance = !isRefinement && overridePrompt == null && enhancedPromptText.isBlank() && ideaText.isNotBlank()
        currentStageText = if (shouldAutoEnhance) copy.stageEnhancing else copy.stageSending
        lastRealProgressAtMs = System.currentTimeMillis()
        generatedVideoPromptUsed = rawPromptCandidate

        val activeStyleLabel = if (isStudioArabic) selectedStyle.arabicName else selectedStyle.englishName

        generationJob = scope.launch {
            try {
                var promptToRun = rawPromptCandidate
                if (shouldAutoEnhance) {
                    try {
                        val enhanced = VideoPromptEnhancer.enhancePrompt(
                            context = context,
                            rawIdea = ideaText.trim(),
                            stylePreset = selectedStyle,
                            aspectRatio = selectedAspectRatio,
                            durationSeconds = selectedDurationSec,
                            nativeAudioEnabled = nativeAudioEnabled,
                            audioDescription = audioDescription.trim(),
                            referenceImageUri = referenceImageUri,
                            onStatusUpdate = { isRetryWait, waitSec ->
                                if (isRetryWait) {
                                    scope.launch(Dispatchers.Main.immediate) {
                                        currentStageText = copy.stageRateLimitWait(waitSec)
                                    }
                                }
                            }
                        )
                        enhancementResult = enhanced
                        lastStoryboardKey = buildStoryboardKey(ideaText.trim())
                        enhancedPromptText = enhanced.enhancedPrompt
                        promptToRun = enhanced.enhancedPrompt
                        generatedVideoPromptUsed = promptToRun
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: QuotaOrRateLimitException) {
                        if (e.isBillingOrProjectQuota) throw e
                    } catch (e: Exception) {
                        // Fallback cleanly to the user's raw idea if optional auto-enhance hits a transient error
                    }
                }

                currentStageText = copy.stageSending
                generationProgress = maxOf(generationProgress, 0.08f)

                val res = withTimeout(195_000L) {
                    AiMediaEngine.generateVideo(
                        context = context,
                        rawPrompt = promptToRun,
                        aspectRatio = selectedAspectRatio,
                        resolution = selectedResolution,
                        endSeconds = selectedDurationSec.toDouble(),
                        name = "Gemini Omni 1.2 Studio Clip",
                        strings = strings,
                        previousInteractionId = if (isRefinement) lastInteractionId else null,
                        preferredModel = AiMediaEngine.GEMINI_OMNI_MODEL_ID,
                        styleDirective = selectedStyle.promptDirective,
                        nativeAudioEnabled = nativeAudioEnabled,
                        audioDescription = audioDescription.trim().takeIf { it.isNotBlank() },
                        referenceImageUri = referenceImageUri,
                        onStatusUpdate = { status ->
                            scope.launch(Dispatchers.Main.immediate) {
                                currentStageText = when {
                                    generationProgress >= 0.86f -> copy.stageFinalizing
                                    status.isNotBlank() -> status
                                    else -> copy.stageRendering
                                }
                            }
                        },
                        onProgressUpdate = { realProgress ->
                            scope.launch(Dispatchers.Main.immediate) {
                                lastRealProgressAtMs = System.currentTimeMillis()
                                if (realProgress > generationProgress) {
                                    generationProgress = realProgress.coerceIn(0f, 0.99f)
                                }
                                if (generationProgress >= 0.86f) {
                                    currentStageText = copy.stageFinalizing
                                }
                            }
                        }
                    )
                }
                generationProgress = 1.0f
                currentStageText = copy.stageFinalizing
                delay(150)
                generatedResult = res
                if (!res.interactionId.isNullOrBlank()) {
                    lastInteractionId = res.interactionId
                }
                val historyItem = VideoClipHistoryItem(
                    id = "${System.currentTimeMillis()}_${sessionHistory.size}",
                    result = res,
                    promptUsed = promptToRun,
                    aspectRatio = selectedAspectRatio,
                    resolution = selectedResolution,
                    durationSeconds = selectedDurationSec,
                    styleLabel = activeStyleLabel
                )
                sessionHistory = listOf(historyItem) + sessionHistory.take(14)
                if (isRefinement) {
                    lastRefinementCue = promptToRun
                    refinementText = ""
                }
                Toast.makeText(context, strings.videoGeneratedToast, Toast.LENGTH_SHORT).show()
            } catch (e: TimeoutCancellationException) {
                errorMessage = copy.formatFriendlyError("timeout", e)
                errorBadge = null
                isBillingOrQuotaError = false
                lastFailedAction = if (isRefinement) FailedStudioAction.REFINE else FailedStudioAction.GENERATE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = copy.formatFriendlyError(e.message, e)
                errorBadge = copy.classifyErrorBadge(e, e.message)
                val billingOrQuota = AiQuotaHelper.isBillingOrZeroQuotaError(e, e.message) ||
                    AiQuotaHelper.isQuotaOrRateLimitError(e, e.message)
                isBillingOrQuotaError = billingOrQuota
                lastFailedAction = if (isRefinement) FailedStudioAction.REFINE else FailedStudioAction.GENERATE
                if (billingOrQuota && (ideaText.isNotBlank() || enhancedPromptText.isNotBlank())) {
                    runStoryboardBreakdown(preserveExistingPrompt = true)
                }
            } catch (t: Throwable) {
                errorMessage = copy.formatFriendlyError(t.message, t)
                errorBadge = copy.classifyErrorBadge(t, t.message)
                val billingOrQuota = AiQuotaHelper.isBillingOrZeroQuotaError(t, t.message) ||
                    AiQuotaHelper.isQuotaOrRateLimitError(t, t.message)
                isBillingOrQuotaError = billingOrQuota
                lastFailedAction = if (isRefinement) FailedStudioAction.REFINE else FailedStudioAction.GENERATE
                if (billingOrQuota && (ideaText.isNotBlank() || enhancedPromptText.isNotBlank())) {
                    runStoryboardBreakdown(preserveExistingPrompt = true)
                }
            } finally {
                isGeneratingVideo = false
            }
        }
    }

    LaunchedEffect(isGeneratingVideo) {
        if (isGeneratingVideo) {
            while (isGeneratingVideo && generationProgress < 0.94f) {
                delay(900)
                val idleMs = System.currentTimeMillis() - lastRealProgressAtMs
                if (idleMs >= 1500L) {
                    val step = when {
                        generationProgress < 0.35f -> 0.015f
                        generationProgress < 0.72f -> 0.01f
                        else -> 0.005f
                    }
                    generationProgress = (generationProgress + step).coerceAtMost(0.94f)
                    if (generationProgress >= 0.86f) {
                        currentStageText = copy.stageFinalizing
                    }
                }
            }
        }
    }

    LaunchedEffect(generatedResult?.mediaUri, isGeneratingVideo, errorMessage, isStoryboardVisible) {
        if (generatedResult != null || isGeneratingVideo || !errorMessage.isNullOrBlank() || isStoryboardVisible) {
            compactScrollState.animateScrollTo(0)
            rightScrollState.animateScrollTo(0)
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isGeneratingVideo && !isEnhancingPrompt) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides targetDirection) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                StudioColors.Backdrop,
                                Color(0xFF0E1320),
                                StudioColors.Backdrop
                            )
                        )
                    )
                    .systemBarsPadding()
                    .testTag("gemini_video_studio_dialog")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Studio Header Bar
                    StudioTopHeaderBar(
                        copy = copy,
                        isStudioArabic = isStudioArabic,
                        onToggleLanguage = { isStudioArabic = !isStudioArabic },
                        onResetSession = {
                            if (!isGeneratingVideo && !isEnhancingPrompt) {
                                storyboardJob?.cancel()
                                ideaText = ""
                                enhancedPromptText = ""
                                enhancementResult = null
                                generatedResult = null
                                lastInteractionId = null
                                errorMessage = null
                                errorBadge = null
                                isBillingOrQuotaError = false
                                isStoryboardVisible = false
                                isGeneratingStoryboard = false
                                lastStoryboardKey = ""
                                refinementText = ""
                            }
                        },
                        onClose = {
                            if (!isGeneratingVideo) onDismiss()
                        }
                    )

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val isWideLayout = maxWidth >= 760.dp

                        if (isWideLayout) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Left Control Panel
                                Column(
                                    modifier = Modifier
                                        .weight(0.47f)
                                        .fillMaxHeight()
                                        .verticalScroll(leftScrollState),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val activeStyleLabel = if (isStudioArabic) selectedStyle.arabicName else selectedStyle.englishName
                                    StudioControlPanelSection(
                                        copy = copy,
                                        ideaText = ideaText,
                                        onIdeaChange = {
                                            ideaText = it
                                            if (errorMessage != null) errorMessage = null
                                        },
                                        enhancedPromptText = enhancedPromptText,
                                        onEnhancedPromptChange = {
                                            enhancedPromptText = it
                                            if (errorMessage != null) errorMessage = null
                                        },
                                        enhancementResult = enhancementResult,
                                        isEnhancingPrompt = isEnhancingPrompt,
                                        isGeneratingStoryboard = isGeneratingStoryboard,
                                        isBusy = isGeneratingVideo || isEnhancingPrompt,
                                        quickIdeas = quickIdeas,
                                        referenceImageUri = referenceImageUri,
                                        selectedAspectRatio = selectedAspectRatio,
                                        selectedDurationSec = selectedDurationSec,
                                        selectedResolution = selectedResolution,
                                        selectedStyle = selectedStyle,
                                        nativeAudioEnabled = nativeAudioEnabled,
                                        audioDescription = audioDescription,
                                        onMagicEnhanceClick = { runEnhancePrompt() },
                                        onCopyPrompt = { copyToClipboard(it) },
                                        onCopyCinematicPrompt = { copyCinematicPrompt() },
                                        onOpenStoryboard = { runStoryboardBreakdown(preserveExistingPrompt = true) },
                                        onApplyProTip = { tip ->
                                            val base = enhancedPromptText.ifBlank { ideaText }.trim()
                                            enhancedPromptText = if (base.isBlank()) tip else "$base. $tip"
                                        },
                                        onPickReferenceImage = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        onClearReferenceImage = { referenceImageUri = null },
                                        onSelectAspectRatio = { selectedAspectRatio = it },
                                        onSelectDuration = { selectedDurationSec = it },
                                        onSelectResolution = { selectedResolution = it },
                                        onSelectStyle = { selectedStyle = it },
                                        onToggleNativeAudio = { nativeAudioEnabled = it },
                                        onAudioDescriptionChange = { audioDescription = it }
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                // Right Preview Stage + Refinement + History
                                Column(
                                    modifier = Modifier
                                        .weight(0.53f)
                                        .fillMaxHeight()
                                        .verticalScroll(rightScrollState),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val activeStyleLabelRight = if (isStudioArabic) selectedStyle.arabicName else selectedStyle.englishName
                                    StudioPreviewStageSection(
                                        copy = copy,
                                        ideaText = ideaText,
                                        enhancedPromptText = enhancedPromptText,
                                        enhancementResult = enhancementResult,
                                        errorMessage = errorMessage,
                                        errorBadge = errorBadge,
                                        isBillingOrQuotaError = isBillingOrQuotaError,
                                        isStoryboardVisible = isStoryboardVisible,
                                        isGeneratingStoryboard = isGeneratingStoryboard,
                                        isGeneratingVideo = isGeneratingVideo,
                                        isEnhancingPrompt = isEnhancingPrompt,
                                        generationProgress = generationProgress,
                                        currentStageText = currentStageText,
                                        generatedResult = generatedResult,
                                        generatedVideoPromptUsed = generatedVideoPromptUsed,
                                        selectedAspectRatio = selectedAspectRatio,
                                        selectedDurationSec = selectedDurationSec,
                                        activeStyleLabel = activeStyleLabelRight,
                                        refinementText = refinementText,
                                        sessionHistory = sessionHistory,
                                        onDismissError = {
                                            errorMessage = null
                                            errorBadge = null
                                            isBillingOrQuotaError = false
                                        },
                                        onRetry = {
                                            when (lastFailedAction) {
                                                FailedStudioAction.ENHANCE -> runEnhancePrompt()
                                                FailedStudioAction.REFINE -> runVideoGeneration(
                                                    isRefinement = true,
                                                    overridePrompt = refinementText.trim().ifBlank { lastRefinementCue }
                                                )
                                                else -> runVideoGeneration(isRefinement = false)
                                            }
                                        },
                                        onCancelGeneration = {
                                            generationJob?.cancel()
                                            isGeneratingVideo = false
                                            generationProgress = 0f
                                            currentStageText = ""
                                            Toast.makeText(context, strings.operationCancelledToast, Toast.LENGTH_SHORT).show()
                                        },
                                        onSaveMp4 = { uriStr ->
                                            val ok = MediaUtils.saveVideoToGallery(context, Uri.parse(uriStr))
                                            val msg = if (ok) strings.savedVideoToast else strings.saveVideoFailedToast
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        },
                                        onSendToChat = { res ->
                                            onSendVideoToChat(
                                                res.mediaUri,
                                                res.thumbnailUri ?: res.mediaUri,
                                                generatedVideoPromptUsed
                                            )
                                            onDismiss()
                                        },
                                        onShareVideo = { uriStr ->
                                            try {
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "video/*"
                                                    putExtra(Intent.EXTRA_STREAM, Uri.parse(uriStr))
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, strings.shareVideo))
                                            } catch (_: Exception) {}
                                        },
                                        onRefinementTextChange = { refinementText = it },
                                        onApplyRefinement = { runVideoGeneration(isRefinement = true) },
                                        onSelectHistoryItem = { item ->
                                            generatedResult = item.result
                                            generatedVideoPromptUsed = item.promptUsed
                                            selectedAspectRatio = item.aspectRatio
                                            selectedResolution = item.resolution
                                            selectedDurationSec = item.durationSeconds
                                            if (!item.result.interactionId.isNullOrBlank()) {
                                                lastInteractionId = item.result.interactionId
                                            }
                                        },
                                        onCopyPrompt = { copyToClipboard(it) },
                                        onCopyCinematicPrompt = { copyCinematicPrompt() },
                                        onCopyStoryboardText = { copyToClipboard(it, copy.storyboardCopiedAllToast) },
                                        onOpenStoryboard = { runStoryboardBreakdown(preserveExistingPrompt = true) },
                                        onRegenerateStoryboard = { runStoryboardBreakdown(preserveExistingPrompt = true, forceRefresh = true) },
                                        onDismissStoryboard = { isStoryboardVisible = false }
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        } else {
                            // Compact Handheld Scrollable Layout
                            val activeStyleLabelCompact = if (isStudioArabic) selectedStyle.arabicName else selectedStyle.englishName
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(compactScrollState)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StudioPreviewStageSection(
                                    copy = copy,
                                    ideaText = ideaText,
                                    enhancedPromptText = enhancedPromptText,
                                    enhancementResult = enhancementResult,
                                    errorMessage = errorMessage,
                                    errorBadge = errorBadge,
                                    isBillingOrQuotaError = isBillingOrQuotaError,
                                    isStoryboardVisible = isStoryboardVisible,
                                    isGeneratingStoryboard = isGeneratingStoryboard,
                                    isGeneratingVideo = isGeneratingVideo,
                                    isEnhancingPrompt = isEnhancingPrompt,
                                    generationProgress = generationProgress,
                                    currentStageText = currentStageText,
                                    generatedResult = generatedResult,
                                    generatedVideoPromptUsed = generatedVideoPromptUsed,
                                    selectedAspectRatio = selectedAspectRatio,
                                    selectedDurationSec = selectedDurationSec,
                                    activeStyleLabel = activeStyleLabelCompact,
                                    refinementText = refinementText,
                                    sessionHistory = emptyList(),
                                    onDismissError = {
                                        errorMessage = null
                                        errorBadge = null
                                        isBillingOrQuotaError = false
                                    },
                                    onRetry = {
                                        when (lastFailedAction) {
                                            FailedStudioAction.ENHANCE -> runEnhancePrompt()
                                            FailedStudioAction.REFINE -> runVideoGeneration(
                                                isRefinement = true,
                                                overridePrompt = refinementText.trim().ifBlank { lastRefinementCue }
                                            )
                                            else -> runVideoGeneration(isRefinement = false)
                                        }
                                    },
                                    onCancelGeneration = {
                                        generationJob?.cancel()
                                        isGeneratingVideo = false
                                        generationProgress = 0f
                                        currentStageText = ""
                                        Toast.makeText(context, strings.operationCancelledToast, Toast.LENGTH_SHORT).show()
                                    },
                                    onSaveMp4 = { uriStr ->
                                        val ok = MediaUtils.saveVideoToGallery(context, Uri.parse(uriStr))
                                        val msg = if (ok) strings.savedVideoToast else strings.saveVideoFailedToast
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    },
                                    onSendToChat = { res ->
                                        onSendVideoToChat(
                                            res.mediaUri,
                                            res.thumbnailUri ?: res.mediaUri,
                                            generatedVideoPromptUsed
                                        )
                                        onDismiss()
                                    },
                                    onShareVideo = { uriStr ->
                                        try {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "video/*"
                                                putExtra(Intent.EXTRA_STREAM, Uri.parse(uriStr))
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, strings.shareVideo))
                                        } catch (_: Exception) {}
                                    },
                                    onRefinementTextChange = { refinementText = it },
                                    onApplyRefinement = { runVideoGeneration(isRefinement = true) },
                                    onSelectHistoryItem = {},
                                    onCopyPrompt = { copyToClipboard(it) },
                                    onCopyCinematicPrompt = { copyCinematicPrompt() },
                                    onCopyStoryboardText = { copyToClipboard(it, copy.storyboardCopiedAllToast) },
                                    onOpenStoryboard = { runStoryboardBreakdown(preserveExistingPrompt = true) },
                                    onRegenerateStoryboard = { runStoryboardBreakdown(preserveExistingPrompt = true, forceRefresh = true) },
                                    onDismissStoryboard = { isStoryboardVisible = false }
                                )

                                StudioControlPanelSection(
                                    copy = copy,
                                    ideaText = ideaText,
                                    onIdeaChange = {
                                        ideaText = it
                                        if (errorMessage != null) errorMessage = null
                                    },
                                    enhancedPromptText = enhancedPromptText,
                                    onEnhancedPromptChange = {
                                        enhancedPromptText = it
                                        if (errorMessage != null) errorMessage = null
                                    },
                                    enhancementResult = enhancementResult,
                                    isEnhancingPrompt = isEnhancingPrompt,
                                    isGeneratingStoryboard = isGeneratingStoryboard,
                                    isBusy = isGeneratingVideo || isEnhancingPrompt,
                                    quickIdeas = quickIdeas,
                                    referenceImageUri = referenceImageUri,
                                    selectedAspectRatio = selectedAspectRatio,
                                    selectedDurationSec = selectedDurationSec,
                                    selectedResolution = selectedResolution,
                                    selectedStyle = selectedStyle,
                                    nativeAudioEnabled = nativeAudioEnabled,
                                    audioDescription = audioDescription,
                                    onMagicEnhanceClick = { runEnhancePrompt() },
                                    onCopyPrompt = { copyToClipboard(it) },
                                    onCopyCinematicPrompt = { copyCinematicPrompt() },
                                    onOpenStoryboard = { runStoryboardBreakdown(preserveExistingPrompt = true) },
                                    onApplyProTip = { tip ->
                                        val base = enhancedPromptText.ifBlank { ideaText }.trim()
                                        enhancedPromptText = if (base.isBlank()) tip else "$base. $tip"
                                    },
                                    onPickReferenceImage = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onClearReferenceImage = { referenceImageUri = null },
                                    onSelectAspectRatio = { selectedAspectRatio = it },
                                    onSelectDuration = { selectedDurationSec = it },
                                    onSelectResolution = { selectedResolution = it },
                                    onSelectStyle = { selectedStyle = it },
                                    onToggleNativeAudio = { nativeAudioEnabled = it },
                                    onAudioDescriptionChange = { audioDescription = it }
                                )

                                StudioHistoryStrip(
                                    history = sessionHistory,
                                    activeVideoUri = generatedResult?.mediaUri,
                                    copy = copy,
                                    onSelectItem = { item ->
                                        generatedResult = item.result
                                        generatedVideoPromptUsed = item.promptUsed
                                        selectedAspectRatio = item.aspectRatio
                                        selectedResolution = item.resolution
                                        selectedDurationSec = item.durationSeconds
                                        if (!item.result.interactionId.isNullOrBlank()) {
                                            lastInteractionId = item.result.interactionId
                                        }
                                    },
                                    onCopyPrompt = { copyToClipboard(it) }
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }
                    }

                    // Bottom Primary CTA Bar
                    StudioBottomGenerateBar(
                        copy = copy,
                        selectedResolution = selectedResolution,
                        selectedAspectRatio = selectedAspectRatio,
                        selectedDurationSec = selectedDurationSec,
                        nativeAudioEnabled = nativeAudioEnabled,
                        isGeneratingVideo = isGeneratingVideo,
                        canGenerate = (enhancedPromptText.isNotBlank() || ideaText.isNotBlank()) && !isGeneratingVideo && !isEnhancingPrompt,
                        onGenerateClick = { runVideoGeneration(isRefinement = false) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioTopHeaderBar(
    copy: StudioCopy,
    isStudioArabic: Boolean,
    onToggleLanguage: () -> Unit,
    onResetSession: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = StudioColors.GlassCardElevated,
        border = BorderStroke(1.dp, StudioColors.GlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompactHeader = maxWidth < 520.dp

            if (isCompactHeader) {
                // Two-row compact layout for narrow mobile screens so title, badge, and 48dp actions never overlap
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = StudioColors.PrimaryRed.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, StudioColors.PrimaryRed.copy(alpha = 0.45f)),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = StudioColors.PrimaryRed,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Text(
                            text = copy.studioTitle,
                            fontFamily = copy.font,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("studio_close_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.07f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = copy.cancelButton,
                                    tint = StudioColors.TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = StudioColors.PrimaryRed,
                                modifier = Modifier.testTag("studio_omni_badge")
                            ) {
                                Text(
                                    text = "OMNI 1.2",
                                    fontFamily = InterFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = copy.studioSubtitle,
                                fontFamily = copy.font,
                                fontSize = 11.sp,
                                color = StudioColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, StudioColors.GlassBorder),
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onToggleLanguage)
                                    .testTag("studio_language_toggle")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = if (isStudioArabic) "EN" else "AR",
                                        fontFamily = InterFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StudioColors.TextPrimary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            IconButton(
                                onClick = onResetSession,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("studio_reset_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.07f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = copy.newVideoButton,
                                        tint = StudioColors.TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Wide screen single-row layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = StudioColors.PrimaryRed.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, StudioColors.PrimaryRed.copy(alpha = 0.45f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = null,
                                tint = StudioColors.PrimaryRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = copy.studioTitle,
                            fontFamily = copy.font,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = StudioColors.PrimaryRed,
                                modifier = Modifier.testTag("studio_omni_badge")
                            ) {
                                Text(
                                    text = "OMNI 1.2",
                                    fontFamily = InterFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = copy.studioSubtitle,
                                fontFamily = copy.font,
                                fontSize = 11.sp,
                                color = StudioColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, StudioColors.GlassBorder),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onToggleLanguage)
                                .testTag("studio_language_toggle")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    text = if (isStudioArabic) "EN" else "AR",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioColors.TextPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        TextButton(
                            onClick = onResetSession,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("studio_reset_button")
                        ) {
                            Text(
                                text = copy.newVideoButton,
                                fontFamily = copy.font,
                                fontSize = 11.sp,
                                color = StudioColors.TextSecondary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("studio_close_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.07f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = copy.cancelButton,
                                    tint = StudioColors.TextPrimary,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioControlPanelSection(
    copy: StudioCopy,
    ideaText: String,
    onIdeaChange: (String) -> Unit,
    enhancedPromptText: String,
    onEnhancedPromptChange: (String) -> Unit,
    enhancementResult: EnhancedPromptResult?,
    isEnhancingPrompt: Boolean,
    isGeneratingStoryboard: Boolean,
    isBusy: Boolean,
    quickIdeas: List<String>,
    referenceImageUri: String?,
    selectedAspectRatio: String,
    selectedDurationSec: Int,
    selectedResolution: String,
    selectedStyle: VideoStylePreset,
    nativeAudioEnabled: Boolean,
    audioDescription: String,
    onMagicEnhanceClick: () -> Unit,
    onCopyPrompt: (String) -> Unit,
    onCopyCinematicPrompt: () -> Unit,
    onOpenStoryboard: () -> Unit,
    onApplyProTip: (String) -> Unit,
    onPickReferenceImage: () -> Unit,
    onClearReferenceImage: () -> Unit,
    onSelectAspectRatio: (String) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectResolution: (String) -> Unit,
    onSelectStyle: (VideoStylePreset) -> Unit,
    onToggleNativeAudio: (Boolean) -> Unit,
    onAudioDescriptionChange: (String) -> Unit
) {
    // 1. Idea Input + Magic Enhance CTA
    StudioGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = copy.ideaLabel,
            fontFamily = copy.font,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = StudioColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        StudioStyledTextField(
            value = ideaText,
            onValueChange = onIdeaChange,
            placeholder = copy.ideaPlaceholder,
            fontFamily = copy.font,
            minHeightDp = 92,
            maxLines = 4,
            testTag = "video_studio_idea_input"
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = copy.quickIdeasTitle,
            fontFamily = copy.font,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = StudioColors.TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickIdeas.forEach { idea ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, StudioColors.GlassBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onIdeaChange(idea) }
                ) {
                    Text(
                        text = idea,
                        fontFamily = copy.font,
                        fontSize = 11.sp,
                        color = StudioColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onMagicEnhanceClick,
            enabled = !isBusy && (ideaText.isNotBlank() || enhancedPromptText.isNotBlank()),
            colors = ButtonDefaults.buttonColors(
                containerColor = StudioColors.AccentIndigo,
                disabledContainerColor = StudioColors.AccentIndigo.copy(alpha = 0.35f)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("magic_enhance_prompt_button")
        ) {
            if (isEnhancingPrompt) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = copy.enhancingButton,
                    fontFamily = copy.font,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            } else {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = copy.magicEnhanceButton,
                    fontFamily = copy.font,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }

    // 2. Editable Enhanced Cinematic Prompt
    StudioGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = copy.enhancedPromptLabel,
                fontFamily = copy.font,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = StudioColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            if (enhancedPromptText.isNotBlank()) {
                IconButton(
                    onClick = { onCopyPrompt(enhancedPromptText) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("copy_enhanced_prompt_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = copy.copyPromptAction,
                        tint = StudioColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        StudioStyledTextField(
            value = enhancedPromptText,
            onValueChange = onEnhancedPromptChange,
            placeholder = copy.enhancedPromptPlaceholder,
            fontFamily = InterFontFamily,
            minHeightDp = 96,
            maxLines = 6,
            testTag = "video_studio_enhanced_prompt_input"
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCopyCinematicPrompt,
                enabled = enhancedPromptText.isNotBlank() || ideaText.isNotBlank(),
                border = BorderStroke(
                    1.dp,
                    if (enhancedPromptText.isNotBlank() || ideaText.isNotBlank()) {
                        StudioColors.AccentPurple.copy(alpha = 0.7f)
                    } else {
                        StudioColors.GlassBorder
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("enhanced_card_copy_cinematic_prompt_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    tint = StudioColors.AccentPurple,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = copy.copyCinematicPromptButton,
                    fontFamily = copy.font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
            }

            OutlinedButton(
                onClick = onOpenStoryboard,
                enabled = !isGeneratingStoryboard && (ideaText.isNotBlank() || enhancedPromptText.isNotBlank()),
                border = BorderStroke(
                    1.dp,
                    if (ideaText.isNotBlank() || enhancedPromptText.isNotBlank()) {
                        StudioColors.AccentIndigo.copy(alpha = 0.75f)
                    } else {
                        StudioColors.GlassBorder
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("control_panel_storyboard_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ViewCarousel,
                    contentDescription = null,
                    tint = StudioColors.AccentIndigo,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = copy.storyboardPreviewButton,
                    fontFamily = copy.font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
            }
        }
    }

    // Director's Breakdown & Pro Tip
    if (enhancementResult != null) {
        StudioPromptEnhancementResultCard(
            result = enhancementResult,
            copy = copy,
            onCopyPrompt = onCopyPrompt,
            onApplyProTip = onApplyProTip,
            onOpenStoryboard = onOpenStoryboard
        )
    }

    // 3. Reference Image Picker
    StudioReferenceImageCard(
        referenceImageUri = referenceImageUri,
        copy = copy,
        onPickImage = onPickReferenceImage,
        onClearImage = onClearReferenceImage
    )

    // 4. Video Controls: Aspect Ratio, Duration, Resolution, Visual Style, Native Audio
    StudioGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = null,
                tint = StudioColors.PrimaryRed,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = copy.aspectRatioLabel,
                fontFamily = copy.font,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = StudioColors.TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        val ratios = listOf(
            "16:9" to copy.ratioLandscape,
            "9:16" to copy.ratioPortrait,
            "1:1" to copy.ratioSquare
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ratios.forEach { (key, label) ->
                StudioSelectablePill(
                    label = label,
                    selected = selectedAspectRatio == key,
                    fontFamily = copy.font,
                    testTag = "ratio_chip_$key",
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectAspectRatio(key) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1.3f)) {
                Text(
                    text = copy.durationLabel,
                    fontFamily = copy.font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5, 8, 12, 15).forEach { sec ->
                        StudioSelectablePill(
                            label = "${sec}s",
                            selected = selectedDurationSec == sec,
                            fontFamily = InterFontFamily,
                            testTag = "duration_chip_$sec",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectDuration(sec) }
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(0.9f)) {
                Text(
                    text = copy.resolutionLabel,
                    fontFamily = copy.font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("720p", "1080p").forEach { res ->
                        StudioSelectablePill(
                            label = res,
                            selected = selectedResolution == res,
                            fontFamily = InterFontFamily,
                            testTag = "resolution_chip_$res",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectResolution(res) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = copy.styleLabel,
            fontFamily = copy.font,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = StudioColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VideoStylePreset.entries.forEach { preset ->
                val isSelected = selectedStyle == preset
                val label = if (copy.isArabic) preset.arabicName else preset.englishName
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) StudioColors.PrimaryRed.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) StudioColors.PrimaryRed else StudioColors.GlassBorder
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectStyle(preset) }
                        .testTag("style_preset_${preset.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = label,
                            fontFamily = copy.font,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else StudioColors.TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = if (nativeAudioEnabled) StudioColors.AccentGreen else StudioColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = copy.nativeAudioLabel,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.TextPrimary
                    )
                    Text(
                        text = copy.nativeAudioSub,
                        fontFamily = copy.font,
                        fontSize = 10.sp,
                        color = StudioColors.TextSecondary
                    )
                }
            }
            Switch(
                checked = nativeAudioEnabled,
                onCheckedChange = onToggleNativeAudio,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = StudioColors.AccentGreen
                ),
                modifier = Modifier.testTag("native_audio_switch")
            )
        }

        AnimatedVisibility(visible = nativeAudioEnabled) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                StudioStyledTextField(
                    value = audioDescription,
                    onValueChange = onAudioDescriptionChange,
                    placeholder = copy.audioCuePlaceholder,
                    fontFamily = copy.font,
                    minHeightDp = 58,
                    maxLines = 2,
                    testTag = "native_audio_cue_input"
                )
            }
        }
    }
}

@Composable
private fun StudioPreviewStageSection(
    copy: StudioCopy,
    ideaText: String,
    enhancedPromptText: String,
    enhancementResult: EnhancedPromptResult?,
    errorMessage: String?,
    errorBadge: String?,
    isBillingOrQuotaError: Boolean,
    isStoryboardVisible: Boolean,
    isGeneratingStoryboard: Boolean,
    isGeneratingVideo: Boolean,
    isEnhancingPrompt: Boolean,
    generationProgress: Float,
    currentStageText: String,
    generatedResult: GeneratedMediaResult?,
    generatedVideoPromptUsed: String,
    selectedAspectRatio: String,
    selectedDurationSec: Int,
    activeStyleLabel: String,
    refinementText: String,
    sessionHistory: List<VideoClipHistoryItem>,
    onDismissError: () -> Unit,
    onRetry: () -> Unit,
    onCancelGeneration: () -> Unit,
    onSaveMp4: (String) -> Unit,
    onSendToChat: (GeneratedMediaResult) -> Unit,
    onShareVideo: (String) -> Unit,
    onRefinementTextChange: (String) -> Unit,
    onApplyRefinement: () -> Unit,
    onSelectHistoryItem: (VideoClipHistoryItem) -> Unit,
    onCopyPrompt: (String) -> Unit,
    onCopyCinematicPrompt: () -> Unit,
    onCopyStoryboardText: (String) -> Unit,
    onOpenStoryboard: () -> Unit,
    onRegenerateStoryboard: () -> Unit,
    onDismissStoryboard: () -> Unit
) {
    if (!errorMessage.isNullOrBlank()) {
        val hasPromptOrIdea = enhancedPromptText.isNotBlank() || ideaText.isNotBlank()
        StudioErrorBanner(
            errorMessage = errorMessage,
            copy = copy,
            errorBadge = errorBadge,
            onCopyCinematicPrompt = if (hasPromptOrIdea) onCopyCinematicPrompt else null,
            onOpenStoryboard = if (hasPromptOrIdea && (isBillingOrQuotaError || !isStoryboardVisible)) {
                onOpenStoryboard
            } else {
                null
            },
            onRetry = onRetry,
            onDismiss = onDismissError
        )
    }

    AnimatedVisibility(visible = isGeneratingVideo || isEnhancingPrompt) {
        StudioGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = StudioColors.PrimaryRed.copy(alpha = 0.6f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = StudioColors.PrimaryRed
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = currentStageText.ifBlank {
                            if (isEnhancingPrompt) copy.stageEnhancing else copy.stageRendering
                        },
                        fontFamily = copy.font,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.TextPrimary
                    )
                }

                if (isGeneratingVideo) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${(generationProgress * 100).toInt()}%",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.PrimaryRed
                    )
                }
            }

            if (isGeneratingVideo) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { generationProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = StudioColors.PrimaryRed,
                    trackColor = Color.White.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stagePill = when {
                        generationProgress < 0.16f -> "1/3 • ${copy.stageSending}"
                        generationProgress < 0.86f -> "2/3 • ${copy.stageRendering}"
                        else -> "3/3 • ${copy.stageFinalizing}"
                    }
                    Text(
                        text = stagePill,
                        fontFamily = copy.font,
                        fontSize = 11.sp,
                        color = StudioColors.TextSecondary
                    )
                    TextButton(
                        onClick = onCancelGeneration,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("cancel_video_generation_button")
                    ) {
                        Text(
                            text = copy.cancelButton,
                            fontFamily = copy.font,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFCA5A5)
                        )
                    }
                }
            }
        }
    }

    val storyboardShots = enhancementResult?.storyboardShots.orEmpty()
    val showStoryboardCard = isStoryboardVisible && (isGeneratingStoryboard || storyboardShots.isNotEmpty())
    if (showStoryboardCard) {
        StudioStoryboardPreviewCard(
            shots = storyboardShots,
            enhancedPrompt = enhancedPromptText.ifBlank { enhancementResult?.enhancedPrompt.orEmpty() },
            aspectRatio = selectedAspectRatio,
            durationSeconds = selectedDurationSec,
            styleLabel = activeStyleLabel,
            isLoading = isGeneratingStoryboard,
            copy = copy,
            onCopyCinematicPrompt = onCopyCinematicPrompt,
            onCopyShotPrompt = onCopyPrompt,
            onCopyFullStoryboard = onCopyStoryboardText,
            onRegenerateStoryboard = onRegenerateStoryboard,
            onDismiss = onDismissStoryboard
        )
    }

    if (generatedResult != null) {
        StudioGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = StudioColors.AccentGreen.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = StudioColors.AccentGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = copy.videoReadyBadge,
                        fontFamily = copy.font,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.TextPrimary
                    )
                }

                IconButton(
                    onClick = { onCopyPrompt(generatedVideoPromptUsed) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = copy.copyPromptAction,
                        tint = StudioColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val playerModifier = when (selectedAspectRatio) {
                "9:16" -> Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                "1:1" -> Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .aspectRatio(1f)
                else -> Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            }

            NativeVideoPlayerView(
                videoUri = generatedResult.mediaUri,
                thumbnailUri = generatedResult.thumbnailUri,
                title = generatedVideoPromptUsed,
                modifier = playerModifier,
                autoPlay = true,
                showControls = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onSaveMp4(generatedResult.mediaUri) },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioColors.PrimaryRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("download_mp4_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = copy.downloadMp4,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { onSendToChat(generatedResult) },
                    colors = ButtonDefaults.buttonColors(containerColor = GeminiBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("send_video_to_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = copy.sendToChat,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { onShareVideo(generatedResult.mediaUri) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .testTag("share_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        // Multi-turn Refinement Bar
        StudioGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = StudioColors.AccentIndigo.copy(alpha = 0.45f)
        ) {
            Text(
                text = copy.refinementTitle,
                fontFamily = copy.font,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = StudioColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            StudioStyledTextField(
                value = refinementText,
                onValueChange = onRefinementTextChange,
                placeholder = copy.refinementPlaceholder,
                fontFamily = copy.font,
                minHeightDp = 64,
                maxLines = 3,
                testTag = "video_studio_refinement_input"
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onApplyRefinement,
                enabled = refinementText.isNotBlank() && !isGeneratingVideo && !isEnhancingPrompt,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, StudioColors.AccentIndigo),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("refine_clip_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = StudioColors.AccentIndigo,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = copy.applyEditButton,
                    fontFamily = copy.font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
            }
        }
    } else if (!isGeneratingVideo && !showStoryboardCard) {
        StudioGlassCard(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 170.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                StudioColors.AccentIndigo.copy(alpha = 0.18f),
                                Color(0xFF0A0D16)
                            )
                        )
                    )
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = StudioColors.PrimaryRed.copy(alpha = 0.16f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = null,
                                tint = StudioColors.PrimaryRed,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = copy.previewEmptyTitle,
                        fontFamily = copy.font,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = copy.previewEmptySubtitle,
                        fontFamily = copy.font,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = StudioColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (ideaText.isNotBlank() || enhancedPromptText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onOpenStoryboard,
                            border = BorderStroke(1.dp, StudioColors.AccentIndigo.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("empty_preview_storyboard_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ViewCarousel,
                                contentDescription = null,
                                tint = StudioColors.AccentIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = copy.storyboardPreviewButton,
                                fontFamily = copy.font,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StudioColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (sessionHistory.isNotEmpty()) {
        StudioHistoryStrip(
            history = sessionHistory,
            activeVideoUri = generatedResult?.mediaUri,
            copy = copy,
            onSelectItem = onSelectHistoryItem,
            onCopyPrompt = onCopyPrompt
        )
    }
}

@Composable
private fun StudioSelectablePill(
    label: String,
    selected: Boolean,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) StudioColors.PrimaryRed.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
        border = BorderStroke(
            1.dp,
            if (selected) StudioColors.PrimaryRed else StudioColors.GlassBorder
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                fontFamily = fontFamily,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else StudioColors.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StudioBottomGenerateBar(
    copy: StudioCopy,
    selectedResolution: String,
    selectedAspectRatio: String,
    selectedDurationSec: Int,
    nativeAudioEnabled: Boolean,
    isGeneratingVideo: Boolean,
    canGenerate: Boolean,
    onGenerateClick: () -> Unit
) {
    Surface(
        color = StudioColors.GlassCardElevated,
        border = BorderStroke(1.dp, StudioColors.GlassBorderActive.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gemini Omni 1.2 Flash",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.PrimaryRed
                )
                val audioTag = if (nativeAudioEnabled) "Audio ON" else "Silent"
                Text(
                    text = "$selectedResolution • $selectedAspectRatio • ${selectedDurationSec}s • $audioTag",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = StudioColors.TextSecondary
                )
            }

            Button(
                onClick = onGenerateClick,
                enabled = canGenerate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioColors.PrimaryRed,
                    disabledContainerColor = StudioColors.PrimaryRed.copy(alpha = 0.35f)
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("start_video_generation_button")
            ) {
                if (isGeneratingVideo) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.generatingVideoCta,
                        fontFamily = copy.font,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.generateVideoCta,
                        fontFamily = copy.font,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
