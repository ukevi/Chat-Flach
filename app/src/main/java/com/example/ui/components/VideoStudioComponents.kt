package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.util.AiQuotaHelper
import com.example.util.EnhancedPromptResult
import com.example.util.GeneratedMediaResult
import com.example.util.QuotaOrRateLimitException
import com.example.util.StoryboardShot

internal object StudioColors {
    val Backdrop = Color(0xFF0A0C12)
    val GlassCard = Color(0xCC141824)
    val GlassCardElevated = Color(0xE61A1F2E)
    val GlassBorder = Color(0x24FFFFFF)
    val GlassBorderActive = Color(0xAAEA4335)
    val PrimaryRed = Color(0xFFEA4335)
    val AccentIndigo = Color(0xFF6366F1)
    val AccentPurple = Color(0xFF9D65F9)
    val AccentGreen = Color(0xFF34A853)
    val TextPrimary = Color(0xFFF3F4F6)
    val TextSecondary = Color(0xFF9CA3AF)
    val ErrorBg = Color(0x33EF4444)
    val ErrorBorder = Color(0x88F87171)
}

data class VideoClipHistoryItem(
    val id: String,
    val result: GeneratedMediaResult,
    val promptUsed: String,
    val aspectRatio: String,
    val resolution: String,
    val durationSeconds: Int,
    val styleLabel: String
)

internal class StudioCopy(val isArabic: Boolean) {
    val font: FontFamily get() = if (isArabic) CairoFontFamily else InterFontFamily

    val studioTitle = if (isArabic) "استوديو الفيديو الذكي" else "AI Video Studio"
    val studioSubtitle = if (isArabic) "مدعوم بـ Gemini Omni 1.2 Flash • اتصال سحابي خاص وآمن"
    else "Powered by Gemini Omni 1.2 Flash • Private Cloud Backend"
    val ideaLabel = if (isArabic) "1. فكرة الفيديو (عربي أو إنجليزي)" else "1. Your Video Idea (Arabic or English)"
    val ideaPlaceholder = if (isArabic) "مثال: قطة برتقالية تقود دراجة نارية في شوارع طوكيو الممطرة ليلاً"
    else "Example: An orange cat riding a vintage motorcycle through rainy neon Tokyo streets"
    val magicEnhanceButton = if (isArabic) "تحسين الوصف سينمائياً ✨" else "Magic Enhance Prompt ✨"
    val enhancingButton = if (isArabic) "جاري التحسين..." else "Enhancing..."
    val enhancedPromptLabel = if (isArabic) "الوصف السينمائي المحسّن (قابل للتعديل)" else "Enhanced Cinematic Prompt (Editable)"
    val enhancedPromptPlaceholder = if (isArabic) "سيظهر الوصف الإنجليزي الاحترافي هنا بعد الضغط على التحسين، أو اكتب وصفك مباشرة..."
    else "Your structured English prompt will appear here, or write directly..."
    val breakdownTitle = if (isArabic) "شرح سريع (اختيارات الكاميرا والإضاءة)" else "Director's Breakdown"
    val proTipTitle = if (isArabic) "نصيحة احترافية للتطوير" else "Pro Tip for Iteration"
    val applyTipLabel = if (isArabic) "تطبيق" else "Apply"
    val referenceImageTitle = if (isArabic) "صورة مرجعية (اختياري)" else "Reference Image (Optional)"
    val referenceImageSubtitle = if (isArabic) "للحفاظ على ثبات الشخصية أو تحويل الصورة إلى فيديو"
    else "Upload an image for Image-to-Video or character consistency"
    val pickImageLabel = if (isArabic) "اختيار صورة من المعرض" else "Pick Reference Image"
    val changeImageLabel = if (isArabic) "تغيير الصورة" else "Change"
    val aspectRatioLabel = if (isArabic) "أبعاد الفيديو" else "Aspect Ratio"
    val ratioLandscape = if (isArabic) "أفقي 16:9 (يوتيوب)" else "16:9 Landscape"
    val ratioPortrait = if (isArabic) "طولي 9:16 (ريلز)" else "9:16 Shorts"
    val ratioSquare = if (isArabic) "مربع 1:1" else "1:1 Square"
    val durationLabel = if (isArabic) "المدة" else "Duration"
    val resolutionLabel = if (isArabic) "الجودة" else "Resolution"
    val styleLabel = if (isArabic) "الأسلوب البصري" else "Visual Style"
    val nativeAudioLabel = if (isArabic) "الصوت المدمج والمؤثرات (Native Audio)" else "Native Audio & SFX"
    val nativeAudioSub = if (isArabic) "توليد مؤثرات صوتية وحوار متزامن مع المشهد"
    else "Synchronized ambient soundscape & dialogue"
    val audioCuePlaceholder = if (isArabic) "وصف الصوت أو الحوار (اختياري): مثل صوت أمواج وضحك هادئ"
    else "Optional SFX or dialogue cue (e.g., ocean waves, soft footsteps)..."
    val generateVideoCta = if (isArabic) "توليد الفيديو" else "Generate Video"
    val generatingVideoCta = if (isArabic) "جاري الإنشاء..." else "Generating..."
    val previewEmptyTitle = if (isArabic) "منصة المعاينة المباشرة" else "Live Studio Preview"
    val previewEmptySubtitle = if (isArabic) "اكتب فكرتك واضغط «تحسين الوصف» أو «توليد الفيديو» لمشاهدة المقطع بدقة تصل إلى 1080p"
    else "Describe your scene, enhance with AI Director, and render a crisp MP4 clip up to 1080p."
    val stageEnhancing = if (isArabic) "جاري تحسين الوصف..." else "Enhancing prompt..."
    val stageSending = if (isArabic) "جاري إرسال طلب الفيديو..." else "Sending video request..."
    val stageRendering = if (isArabic) "جاري معالجة المشهد..." else "Processing scene..."
    val stageFinalizing = if (isArabic) "جاري تجهيز الفيديو..." else "Preparing video..."
    val downloadMp4 = if (isArabic) "تنزيل MP4" else "Download MP4"
    val sendToChat = if (isArabic) "إرسال للمحادثة" else "Send to Chat"
    val videoReadyBadge = if (isArabic) "جاهز للتشغيل ✓" else "MP4 Ready ✓"
    val refinementTitle = if (isArabic) "شريط التعديل التفاعلي (Multi-turn Edit)" else "Refinement Bar (Multi-turn Edit)"
    val refinementPlaceholder = if (isArabic) "اطلب تعديلاً على هذا المقطع (مثلاً: اجعل الإضاءة أدفأ وأبطئ الكاميرا)..."
    else "Type a follow-up tweak (e.g., Make lighting warmer, slower camera)..."
    val applyEditButton = if (isArabic) "تطبيق التعديل" else "Refine Clip"
    val historyTitle = if (isArabic) "سجل الجلسة" else "Session History"
    val copyPromptAction = if (isArabic) "نسخ الوصف" else "Copy prompt"
    val copiedToast = if (isArabic) "تم نسخ الوصف ✓" else "Prompt copied ✓"
    val retryButton = if (isArabic) "إعادة المحاولة" else "Retry"
    val cancelButton = if (isArabic) "إلغاء" else "Cancel"
    val newVideoButton = if (isArabic) "مشروع جديد" else "Reset"
    val quickIdeasTitle = if (isArabic) "أفكار سريعة" else "Quick Ideas"
    val copyCinematicPromptButton = if (isArabic) "نسخ البرومبت السينمائي" else "Copy Cinematic Prompt"
    val copiedCinematicToast = if (isArabic) "تم نسخ البرومبت السينمائي ✓" else "Cinematic prompt copied ✓"
    val storyboardPreviewButton = if (isArabic) "وضع المعاينة / تقسيم المشاهد" else "Storyboard / Scene Breakdown"
    val storyboardCardTitle = if (isArabic) "وضع المعاينة • تقسيم المشاهد (3 لقطات)" else "Storyboard Mode • 3-Shot Breakdown"
    val storyboardCardSubtitle = if (isArabic) {
        "تقسيم عملي لفكرتك إلى 3 لقطات مع حركة الكاميرا والإضاءة لتنفيذها أو نسخها فوراً حتى بدون فوترة الفيديو."
    } else {
        "Practical 3-shot camera, motion, and lighting breakdown ready to direct or copy even without video billing."
    }
    val storyboardGeneratingLabel = if (isArabic) "جاري تقسيم الفكرة إلى 3 مشاهد سينمائية..." else "Splitting idea into 3 cinematic shots..."
    val storyboardCameraLabel = if (isArabic) "الكاميرا واللقطة" else "Camera Shot"
    val storyboardMotionLabel = if (isArabic) "الحركة والأكشن" else "Motion Notes"
    val storyboardLightingLabel = if (isArabic) "الإضاءة والأجواء" else "Lighting Notes"
    val storyboardCopyShotPrompt = if (isArabic) "نسخ برومبت اللقطة" else "Copy shot prompt"
    val storyboardCopyAllLabel = if (isArabic) "نسخ تقسيم المشاهد" else "Copy Storyboard"
    val storyboardCopiedAllToast = if (isArabic) "تم نسخ تقسيم المشاهد ✓" else "Storyboard copied ✓"
    val storyboardHideAction = if (isArabic) "إخفاء المعاينة" else "Hide"
    val storyboardRegenerateLabel = if (isArabic) "تحديث المشاهد" else "Refresh Shots"

    fun stageRateLimitWait(waitSec: Int): String = if (isArabic) {
        "تم بلوغ حد الطلبات (429)، جاري الانتظار ${waitSec}ث قبل إعادة المحاولة..."
    } else {
        "Rate limit reached (429), waiting ${waitSec}s before retry..."
    }

    fun classifyErrorBadge(throwable: Throwable? = null, rawMessage: String? = null): String? {
        if (AiQuotaHelper.isBillingOrZeroQuotaError(throwable, rawMessage)) {
            return if (isArabic) "فوترة / حصة الخادم" else "Backend Billing / Quota"
        }
        if (AiQuotaHelper.isQuotaOrRateLimitError(throwable, rawMessage)) {
            return if (isArabic) "حد الطلبات • 429" else "Rate Limit • 429"
        }
        val combined = AiQuotaHelper.collectErrorText(throwable, rawMessage).lowercase()
        if (combined.contains("app check") || combined.contains("403")) {
            return if (isArabic) "تحقق الخادم • 403" else "Server Auth • 403"
        }
        return null
    }

    fun formatFriendlyError(rawMessage: String?, throwable: Throwable? = null): String {
        val msg = rawMessage ?: throwable?.message.orEmpty()
        val combined = AiQuotaHelper.collectErrorText(throwable, msg)
        val lower = combined.lowercase()
        val retryAfterSec = (throwable as? QuotaOrRateLimitException)?.retryAfterSec

        return when {
            AiQuotaHelper.isBillingOrZeroQuotaError(throwable, msg) -> {
                if (isArabic) {
                    "توليد الفيديو مرفوض بسبب الفوترة أو عدم تفعيل الحصة على الخادم (Billing / Limit: 0).\nتبقى مفاتيح API خاصة على الخادم، ويمكنك متابعة العمل بحرية عبر «نسخ البرومبت السينمائي» أو «وضع المعاينة / تقسيم المشاهد» أدناه."
                } else {
                    "Video generation was rejected due to backend billing or zero quota (limit: 0).\nAPI keys stay private on the server, and you can continue working freely using Copy Cinematic Prompt or Storyboard / Scene Breakdown below."
                }
            }
            AiQuotaHelper.isTransientRateLimitError(throwable, msg) -> {
                if (isArabic) {
                    val waitHint = if (retryAfterSec != null) "حوالي $retryAfterSec ثانية" else "30 إلى 60 ثانية"
                    "تم بلوغ حد الطلبات المؤقت (429 / Resource Exhausted) بعد محاولات إعادة الإرسال التلقائي.\nانتظر $waitHint ثم اضغط «إعادة المحاولة»، أو راجع حصص الطلبات والفوترة على الخادم إذا تكرر الخطأ."
                } else {
                    val waitHint = if (retryAfterSec != null) "about ${retryAfterSec}s" else "30–60 seconds"
                    "Temporary rate limit reached (429 / Resource Exhausted) after automatic backoff retries.\nWait $waitHint and tap Retry, or check backend quotas and billing if this persists."
                }
            }
            AiQuotaHelper.isQuotaOrRateLimitError(throwable, msg) -> {
                if (isArabic) {
                    "تم الوصول إلى حد الحصة المسموح حالياً.\nانتظر 30–60 ثانية ثم اضغط «إعادة المحاولة»، أو راجع تفعيل خطة الدفع (Blaze) وحصص الخادم."
                } else {
                    "Backend quota limit reached.\nWait 30–60 seconds and tap Retry for temporary traffic limits, or verify Firebase Blaze billing and backend quotas."
                }
            }
            lower.contains("app check") || lower.contains("403") -> {
                if (isArabic) {
                    "تعذر التحقق الأمني مع الخادم (App Check / 403). تأكد من اتصال التطبيق بالإنترنت ثم اضغط «إعادة المحاولة»."
                } else {
                    "Backend attestation failed (App Check / 403). Please verify network connectivity and tap Retry."
                }
            }
            lower.contains("timeout") || lower.contains("timed out") || lower.contains("مهلة") -> {
                if (isArabic) {
                    "استغرقت العملية وقتاً أطول من المعتاد أو هناك بطء في الشبكة. اضغط «إعادة المحاولة»."
                } else {
                    "Generation timed out due to network latency. Tap Retry to try again."
                }
            }
            lower.contains("internet") || lower.contains("network") || lower.contains("إنترنت") -> {
                if (isArabic) "يرجى التحقق من اتصال الإنترنت ثم المحاولة مجدداً."
                else "Please check your internet connection and retry."
            }
            msg.isNotBlank() -> msg
            else -> if (isArabic) "تعذر إكمال العملية. يرجى المحاولة مجدداً." else "Unable to complete operation. Please retry."
        }
    }
}

@Composable
internal fun StudioGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = StudioColors.GlassBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioColors.GlassCard,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
internal fun StudioPromptEnhancementResultCard(
    result: EnhancedPromptResult,
    copy: StudioCopy,
    onCopyPrompt: (String) -> Unit,
    onApplyProTip: (String) -> Unit,
    onOpenStoryboard: (() -> Unit)? = null
) {
    val breakdown = if (copy.isArabic) result.arabicBreakdown else result.englishBreakdown
    val proTip = if (copy.isArabic) result.proTipArabic else result.proTipEnglish

    StudioGlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = StudioColors.AccentPurple.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = StudioColors.AccentPurple,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = copy.breakdownTitle,
                    fontFamily = copy.font,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
            }

            IconButton(
                onClick = { onCopyPrompt(result.enhancedPrompt) },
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

        Spacer(modifier = Modifier.height(6.dp))
        breakdown.forEach { bullet ->
            Text(
                text = "• $bullet",
                fontFamily = copy.font,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = StudioColors.TextSecondary,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = StudioColors.AccentIndigo.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, StudioColors.AccentIndigo.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = copy.proTipTitle,
                        fontFamily = copy.font,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A)
                    )
                    Text(
                        text = proTip,
                        fontFamily = copy.font,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = StudioColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StudioColors.AccentIndigo.copy(alpha = 0.35f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onApplyProTip(proTip) }
                ) {
                    Text(
                        text = copy.applyTipLabel,
                        fontFamily = copy.font,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (onOpenStoryboard != null && result.storyboardShots.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenStoryboard,
                border = BorderStroke(1.dp, StudioColors.AccentPurple.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("enhancement_open_storyboard_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ViewCarousel,
                    contentDescription = null,
                    tint = StudioColors.AccentPurple,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${copy.storyboardPreviewButton} (${result.storyboardShots.size})",
                    fontFamily = copy.font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
            }
        }
    }
}

@Composable
internal fun StudioReferenceImageCard(
    referenceImageUri: String?,
    copy: StudioCopy,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit
) {
    StudioGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = copy.referenceImageTitle,
                    fontFamily = copy.font,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
                Text(
                    text = copy.referenceImageSubtitle,
                    fontFamily = copy.font,
                    fontSize = 11.sp,
                    color = StudioColors.TextSecondary
                )
            }
            if (referenceImageUri != null) {
                IconButton(
                    onClick = onClearImage,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("clear_reference_image_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = copy.cancelButton,
                        tint = StudioColors.TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (referenceImageUri == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(StudioColors.AccentIndigo.copy(alpha = 0.4f), StudioColors.PrimaryRed.copy(alpha = 0.4f))),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable(onClick = onPickImage)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("pick_reference_image_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = copy.pickImageLabel,
                        tint = StudioColors.AccentIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.pickImageLabel,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StudioColors.TextPrimary
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = referenceImageUri,
                    contentDescription = copy.referenceImageTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, StudioColors.GlassBorder, RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedButton(
                    onClick = onPickImage,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioColors.GlassBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = copy.changeImageLabel,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        color = StudioColors.TextPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StudioErrorBanner(
    errorMessage: String,
    copy: StudioCopy,
    errorBadge: String? = null,
    onCopyCinematicPrompt: (() -> Unit)? = null,
    onOpenStoryboard: (() -> Unit)? = null,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioColors.ErrorBg,
        border = BorderStroke(1.dp, StudioColors.ErrorBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("studio_error_banner")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (!errorBadge.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0x55F59E0B),
                    border = BorderStroke(1.dp, Color(0x99FBBF24)),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = errorBadge,
                        fontFamily = copy.font,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = Color(0xFFFCA5A5),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = errorMessage,
                    fontFamily = copy.font,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = Color(0xFFFEE2E2),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = copy.cancelButton,
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onCopyCinematicPrompt != null) {
                    OutlinedButton(
                        onClick = onCopyCinematicPrompt,
                        border = BorderStroke(1.dp, StudioColors.AccentPurple.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("error_copy_cinematic_prompt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = Color(0xFFE9D5FF),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = copy.copyCinematicPromptButton,
                            fontFamily = copy.font,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE9D5FF)
                        )
                    }
                }
                if (onOpenStoryboard != null) {
                    OutlinedButton(
                        onClick = onOpenStoryboard,
                        border = BorderStroke(1.dp, StudioColors.AccentIndigo.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("error_storyboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewCarousel,
                            contentDescription = null,
                            tint = Color(0xFFC7D2FE),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = copy.storyboardPreviewButton,
                            fontFamily = copy.font,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC7D2FE)
                        )
                    }
                }
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = StudioColors.PrimaryRed),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("studio_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = copy.retryButton,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StudioStoryboardPreviewCard(
    shots: List<StoryboardShot>,
    enhancedPrompt: String,
    aspectRatio: String,
    durationSeconds: Int,
    styleLabel: String,
    isLoading: Boolean,
    copy: StudioCopy,
    onCopyCinematicPrompt: () -> Unit,
    onCopyShotPrompt: (String) -> Unit,
    onCopyFullStoryboard: (String) -> Unit,
    onRegenerateStoryboard: () -> Unit,
    onDismiss: () -> Unit
) {
    StudioGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("studio_storyboard_preview_card"),
        borderColor = StudioColors.AccentIndigo.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StudioColors.AccentIndigo.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, StudioColors.AccentIndigo.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Default.ViewCarousel,
                        contentDescription = null,
                        tint = StudioColors.AccentPurple,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = copy.storyboardCardTitle,
                        fontFamily = copy.font,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.TextPrimary
                    )
                    Text(
                        text = "$aspectRatio • ${durationSeconds}s • $styleLabel",
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        color = StudioColors.AccentPurple
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("close_storyboard_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = copy.storyboardHideAction,
                    tint = StudioColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = copy.storyboardCardSubtitle,
            fontFamily = copy.font,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = StudioColors.TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (isLoading) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.04f),
                border = BorderStroke(1.dp, StudioColors.GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = StudioColors.AccentIndigo
                    )
                    Text(
                        text = copy.storyboardGeneratingLabel,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StudioColors.TextPrimary
                    )
                }
            }
        } else if (shots.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shots.forEach { shot ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF171C2B),
                        border = BorderStroke(1.dp, StudioColors.GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("storyboard_shot_card_${shot.shotNumber}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = StudioColors.PrimaryRed.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, StudioColors.PrimaryRed.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "#${shot.shotNumber} • ${shot.timeRange}",
                                            fontFamily = InterFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFCA5A5),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = if (copy.isArabic) shot.titleAr else shot.titleEn,
                                        fontFamily = copy.font,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StudioColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                IconButton(
                                    onClick = { onCopyShotPrompt(shot.englishShotPrompt) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("copy_shot_prompt_${shot.shotNumber}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = copy.storyboardCopyShotPrompt,
                                        tint = StudioColors.TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            StoryboardDetailRow(
                                icon = Icons.Default.Videocam,
                                tint = Color(0xFF93C5FD),
                                label = copy.storyboardCameraLabel,
                                value = if (copy.isArabic) shot.cameraShotAr else shot.cameraShotEn,
                                font = copy.font
                            )
                            StoryboardDetailRow(
                                icon = Icons.Default.DirectionsRun,
                                tint = Color(0xFF6EE7B7),
                                label = copy.storyboardMotionLabel,
                                value = if (copy.isArabic) shot.motionNotesAr else shot.motionNotesEn,
                                font = copy.font
                            )
                            StoryboardDetailRow(
                                icon = Icons.Default.WbSunny,
                                tint = Color(0xFFFCD34D),
                                label = copy.storyboardLightingLabel,
                                value = if (copy.isArabic) shot.lightingNotesAr else shot.lightingNotesEn,
                                font = copy.font
                            )

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, StudioColors.GlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = shot.englishShotPrompt,
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = StudioColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (enhancedPrompt.isNotBlank()) {
                    Button(
                        onClick = onCopyCinematicPrompt,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioColors.AccentIndigo),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("storyboard_copy_prompt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = copy.copyCinematicPromptButton,
                            fontFamily = copy.font,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        val exportText = buildString {
                            if (enhancedPrompt.isNotBlank()) {
                                appendLine("Cinematic Prompt:")
                                appendLine(enhancedPrompt)
                                appendLine()
                            }
                            appendLine("Storyboard ($aspectRatio • ${durationSeconds}s • $styleLabel):")
                            shots.forEach { s ->
                                val t = if (copy.isArabic) s.titleAr else s.titleEn
                                val cam = if (copy.isArabic) s.cameraShotAr else s.cameraShotEn
                                val mot = if (copy.isArabic) s.motionNotesAr else s.motionNotesEn
                                val light = if (copy.isArabic) s.lightingNotesAr else s.lightingNotesEn
                                appendLine("[${s.shotNumber}] $t (${s.timeRange})")
                                appendLine("- ${copy.storyboardCameraLabel}: $cam")
                                appendLine("- ${copy.storyboardMotionLabel}: $mot")
                                appendLine("- ${copy.storyboardLightingLabel}: $light")
                                appendLine("- Prompt: ${s.englishShotPrompt}")
                                appendLine()
                            }
                        }.trim()
                        onCopyFullStoryboard(exportText)
                    },
                    border = BorderStroke(1.dp, StudioColors.AccentPurple.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("storyboard_copy_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = StudioColors.AccentPurple,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = copy.storyboardCopyAllLabel,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.TextPrimary
                    )
                }

                OutlinedButton(
                    onClick = onRegenerateStoryboard,
                    border = BorderStroke(1.dp, StudioColors.GlassBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("storyboard_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = StudioColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = copy.storyboardRegenerateLabel,
                        fontFamily = copy.font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StudioColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryboardDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    value: String,
    font: FontFamily
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(14.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = font,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = tint
            )
            Text(
                text = value,
                fontFamily = font,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = StudioColors.TextPrimary
            )
        }
    }
}

@Composable
internal fun StudioHistoryStrip(
    history: List<VideoClipHistoryItem>,
    activeVideoUri: String?,
    copy: StudioCopy,
    onSelectItem: (VideoClipHistoryItem) -> Unit,
    onCopyPrompt: (String) -> Unit
) {
    AnimatedVisibility(visible = history.isNotEmpty()) {
        StudioGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = StudioColors.AccentIndigo,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${copy.historyTitle} (${history.size})",
                    fontFamily = copy.font,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(history, key = { it.id }) { item ->
                    val isCurrent = item.result.mediaUri == activeVideoUri
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1A1E2B),
                        border = BorderStroke(
                            1.2.dp,
                            if (isCurrent) StudioColors.PrimaryRed else StudioColors.GlassBorder
                        ),
                        modifier = Modifier
                            .width(156.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectItem(item) }
                            .testTag("studio_history_item_${item.id}")
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(84.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!item.result.thumbnailUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = item.result.thumbnailUri,
                                        contentDescription = item.promptUsed,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.6f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.Black.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = "${item.durationSeconds}s • ${item.aspectRatio}",
                                        fontFamily = InterFontFamily,
                                        fontSize = 9.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.promptUsed,
                                    fontFamily = copy.font,
                                    fontSize = 11.sp,
                                    color = StudioColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onCopyPrompt(item.promptUsed) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = copy.copyPromptAction,
                                        tint = StudioColors.TextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun StudioStyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fontFamily: FontFamily,
    minHeightDp: Int = 88,
    maxLines: Int = 5,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            fontFamily = fontFamily,
            fontSize = 13.sp,
            color = StudioColors.TextPrimary
        ),
        placeholder = {
            Text(
                text = placeholder,
                fontFamily = fontFamily,
                fontSize = 12.sp,
                color = StudioColors.TextSecondary.copy(alpha = 0.75f)
            )
        },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeightDp.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = StudioColors.PrimaryRed,
            unfocusedBorderColor = StudioColors.GlassBorder,
            focusedContainerColor = Color.White.copy(alpha = 0.05f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
            cursorColor = StudioColors.PrimaryRed
        ),
        maxLines = maxLines
    )
}
