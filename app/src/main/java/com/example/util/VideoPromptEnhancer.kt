package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException

enum class VideoStylePreset(
    val id: String,
    val englishName: String,
    val arabicName: String,
    val promptDirective: String
) {
    CINEMATIC_REALISTIC(
        id = "cinematic_realistic",
        englishName = "Cinematic Realistic",
        arabicName = "واقعي سينمائي",
        promptDirective = "Live-action photorealistic 35mm cinema aesthetic, natural film grain, optical lens bokeh, true-to-life skin and material textures"
    ),
    PIXAR_3D(
        id = "pixar_3d",
        englishName = "3D Pixar / Disney",
        arabicName = "أنيميشن ثلاثي الأبعاد",
        promptDirective = "Stylized 3D animated feature film look, expressive appealing character design, soft subsurface scattering, tactile volumetric lighting"
    ),
    ANIME(
        id = "anime",
        englishName = "Anime",
        arabicName = "أنمي ياباني",
        promptDirective = "High-craft Japanese theatrical anime style, crisp cel-shaded linework, expressive dynamic hair and cloth motion, atmospheric painted skies"
    ),
    CYBERPUNK(
        id = "cyberpunk",
        englishName = "Cyberpunk / Sci-Fi",
        arabicName = "سايبربانك / خيال علمي",
        promptDirective = "Futuristic neo-noir sci-fi aesthetic, rain-slicked reflective surfaces, holographic neon accents, atmospheric haze, anamorphic lens flares"
    ),
    DOCUMENTARY(
        id = "documentary",
        englishName = "Documentary",
        arabicName = "وثائقي احترافي",
        promptDirective = "Observational natural-history and editorial documentary photography, authentic handheld realism, crisp environmental textures, unforced natural light"
    )
}

data class StoryboardShot(
    val shotNumber: Int,
    val timeRange: String,
    val titleAr: String,
    val titleEn: String,
    val cameraShotAr: String,
    val cameraShotEn: String,
    val motionNotesAr: String,
    val motionNotesEn: String,
    val lightingNotesAr: String,
    val lightingNotesEn: String,
    val englishShotPrompt: String
)

data class EnhancedPromptResult(
    val enhancedPrompt: String,
    val arabicBreakdown: List<String>,
    val englishBreakdown: List<String>,
    val proTipArabic: String,
    val proTipEnglish: String,
    val storyboardShots: List<StoryboardShot> = emptyList()
)

/**
 * Expert AI Video Director & Prompt Engineer powered by Firebase AI Logic + App Check
 * (zero client-side API keys). Transforms rough Arabic/English ideas (+ optional reference image)
 * into structured high-precision cinematic video generation prompts with bilingual breakdown.
 */
object VideoPromptEnhancer {

    private const val TAG = "VideoPromptEnhancer"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    private val directorSchema = Schema.obj(
        properties = mapOf(
            "enhancedPrompt" to Schema.string(
                description = "Clean, concrete English video generation prompt covering subject consistency, continuous motion, camera movement, lighting, and native audio cues. Never use buzzwords like 8k, masterpiece, or ultra-realistic."
            ),
            "arabicBreakdown" to Schema.array(
                items = Schema.string(),
                description = "3 clear Arabic bullet points explaining camera, lighting, and sound choices"
            ),
            "englishBreakdown" to Schema.array(
                items = Schema.string(),
                description = "3 concise English bullet points explaining camera, lighting, and sound choices"
            ),
            "proTipArabic" to Schema.string(
                description = "One actionable tip in clear Arabic for tweaking camera speed, lighting, or sound next"
            ),
            "proTipEnglish" to Schema.string(
                description = "One actionable tip in English for tweaking camera speed, lighting, or sound next"
            ),
            "storyboardShots" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "titleAr" to Schema.string(
                            description = "Concise Arabic scene title, e.g. المشهد 1: اللقطة الافتتاحية"
                        ),
                        "titleEn" to Schema.string(
                            description = "Concise English scene title, e.g. Shot 1: Establishing Sweep"
                        ),
                        "cameraShotAr" to Schema.string(
                            description = "Camera shot size, angle, and lens movement in clear Arabic"
                        ),
                        "cameraShotEn" to Schema.string(
                            description = "Camera shot size, angle, and lens movement in English"
                        ),
                        "motionNotesAr" to Schema.string(
                            description = "Subject action and continuous scene motion over time in clear Arabic"
                        ),
                        "motionNotesEn" to Schema.string(
                            description = "Subject action and continuous scene motion over time in English"
                        ),
                        "lightingNotesAr" to Schema.string(
                            description = "Lighting setup, shadows, reflections, and color mood in clear Arabic"
                        ),
                        "lightingNotesEn" to Schema.string(
                            description = "Lighting setup, shadows, reflections, and color mood in English"
                        ),
                        "englishShotPrompt" to Schema.string(
                            description = "Ready-to-copy standalone English prompt describing this exact shot"
                        )
                    )
                ),
                description = "Exactly 3 sequential camera shots dividing the video idea into Opening, Mid-Action, and Finale scenes with practical motion and lighting notes."
            )
        )
    )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps JSON latency snappy.
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = directorSchema
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = directorSchema
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (AiQuotaHelper.isBillingOrZeroQuotaError(e)) return false
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        val message = AiQuotaHelper.collectErrorText(e).lowercase()
        if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
            return false
        }
        if (e is ServerException) {
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { phrase -> phrase in message }
        }
        return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
            TRANSIENT_PHRASES.any { phrase -> phrase in message }
    }

    private suspend fun collectStreamedResponse(
        model: GenerativeModel,
        inputContent: Content
    ): String {
        val sb = StringBuilder()
        model.generateContentStream(inputContent).collect { chunk ->
            chunk.text?.let { sb.append(it) }
        }
        return sb.toString()
    }

    suspend fun enhancePrompt(
        context: Context,
        rawIdea: String,
        stylePreset: VideoStylePreset,
        aspectRatio: String,
        durationSeconds: Int,
        nativeAudioEnabled: Boolean,
        audioDescription: String,
        referenceImageUri: String?,
        onStatusUpdate: ((isRetryWait: Boolean, waitSec: Int) -> Unit)? = null
    ): EnhancedPromptResult = withContext(Dispatchers.IO) {
        val trimmedIdea = rawIdea.trim()
        if (trimmedIdea.isBlank()) {
            throw IOException("Idea cannot be empty")
        }

        val refBitmap = if (!referenceImageUri.isNullOrBlank()) {
            loadDownsampledBitmap(context, referenceImageUri, maxDim = 1024)
        } else {
            null
        }

        val audioDirective = if (nativeAudioEnabled) {
            if (audioDescription.isNotBlank()) {
                "Native audio ENABLED with requested sound/dialogue: \"$audioDescription\". Include realistic foley and ambient sound details."
            } else {
                "Native audio ENABLED. Include realistic ambient soundscape, foley, and subtle environmental audio cues."
            }
        } else {
            "Native audio DISABLED (silent visual clip; focus purely on visual storytelling)."
        }

        val systemAndTaskPrompt = """
You are an expert AI Video Director and Prompt Engineer specializing in generative video models (`gemini-omni-1.2-flash`).
Transform the user's rough idea (Arabic or English) into a structured, high-precision English video generation prompt following these exact rules:
1. Subject & Character Consistency: Describe physical appearance, clothing, and expression clearly so identity stays stable across frames.${if (refBitmap != null) " Match the subject, clothing, colors, and atmosphere shown in the attached reference image accurately." else ""}
2. Action & Motion: Use clear, continuous verbs describing movement over ${durationSeconds} seconds (avoid static descriptions).
3. Camera & Composition: Specify shot size (Wide, Medium, Close-up) tailored for $aspectRatio framing, plus smooth camera movement (e.g., Slow dolly in, Tracking shot, Drone aerial sweep, Handheld).
4. Lighting & Atmosphere: Define time of day, light quality (Golden hour, volumetric fog, neon reflections, soft studio lighting), and color palette matching the "${stylePreset.englishName}" style (${stylePreset.promptDirective}).
5. Native Audio & SFX: $audioDirective
6. Constraint: Keep descriptions concrete and cinematic. NEVER use buzzwords like "8k", "masterpiece", "ultra-realistic", "photorealistic 8k", or "hyperdetailed".

User's rough idea:
"$trimmedIdea"

Return JSON strictly matching these fields:
- enhancedPrompt: The clean English prompt ready for video generation.
- arabicBreakdown: Exactly 3 concise bullet points in clear Arabic explaining why you chose the camera movement, lighting, and audio/style.
- englishBreakdown: Exactly 3 concise bullet points in English explaining camera, lighting, and audio/style choices.
- proTipArabic: One specific variable in Arabic the user can tweak next (e.g. camera speed or lighting warmth).
- proTipEnglish: One specific variable in English the user can tweak next.
- storyboardShots: Exactly 3 sequential shots (Shot 1: Opening Establishing, Shot 2: Dynamic Mid-Action, Shot 3: Climax / Closing Sweep) breaking the idea down over ${durationSeconds}s ($aspectRatio) with specific camera framing/angle, continuous motion notes, lighting notes, and a ready-to-copy English shot prompt.
""".trimIndent()

        val inputContent = content {
            if (refBitmap != null) {
                image(refBitmap)
            }
            text(systemAndTaskPrompt)
        }

        try {
            val rawJson = try {
                AiQuotaHelper.executeWithBackoff(
                    maxRetries = 2,
                    initialDelayMs = 1800L,
                    maxDelayMs = 5500L,
                    onRetryWait = { _, _, waitSec ->
                        onStatusUpdate?.invoke(true, waitSec)
                    }
                ) {
                    withTimeout(PRIMARY_TIMEOUT_MS) {
                        collectStreamedResponse(primaryModel, inputContent)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary enhancer timed out after ${PRIMARY_TIMEOUT_MS}ms, falling back to flash-lite", e)
                AiQuotaHelper.executeWithBackoff(
                    maxRetries = 1,
                    initialDelayMs = 2000L,
                    maxDelayMs = 4500L,
                    onRetryWait = { _, _, waitSec ->
                        onStatusUpdate?.invoke(true, waitSec)
                    }
                ) {
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        collectStreamedResponse(fallbackModel, inputContent)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (primaryEx: Exception) {
                currentCoroutineContext().ensureActive()
                if (AiQuotaHelper.isBillingOrZeroQuotaError(primaryEx)) {
                    throw AiQuotaHelper.toQuotaException(primaryEx)
                }
                if (!isTransientAiFailure(primaryEx)) {
                    Log.e(TAG, "Non-transient prompt enhancement failure", primaryEx)
                    throw primaryEx
                }
                Log.w(TAG, "Primary enhancer hit transient failure, falling back to flash-lite", primaryEx)
                try {
                    AiQuotaHelper.executeWithBackoff(
                        maxRetries = 1,
                        initialDelayMs = 2000L,
                        maxDelayMs = 4500L,
                        onRetryWait = { _, _, waitSec ->
                            onStatusUpdate?.invoke(true, waitSec)
                        }
                    ) {
                        withTimeout(FALLBACK_TIMEOUT_MS) {
                            collectStreamedResponse(fallbackModel, inputContent)
                        }
                    }
                } catch (fallbackEx: Exception) {
                    if (AiQuotaHelper.isQuotaOrRateLimitError(fallbackEx)) {
                        throw AiQuotaHelper.toQuotaException(fallbackEx)
                    }
                    if (AiQuotaHelper.isQuotaOrRateLimitError(primaryEx)) {
                        throw AiQuotaHelper.toQuotaException(primaryEx)
                    }
                    throw fallbackEx
                }
            }

            if (rawJson.isBlank()) {
                throw IOException("Empty response from prompt enhancer")
            }

            val json = try {
                JSONObject(rawJson.trim())
            } catch (_: Exception) {
                val trimmed = rawJson.trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()
                JSONObject(trimmed)
            }
            val enhanced = json.optString("enhancedPrompt").trim()
            if (enhanced.isBlank()) {
                throw IOException("Prompt enhancer returned blank prompt")
            }

            val arArray = json.optJSONArray("arabicBreakdown")
            val arList = buildList {
                if (arArray != null) {
                    for (i in 0 until arArray.length()) {
                        arArray.optString(i).trim().takeIf { it.isNotBlank() }?.let { add(it) }
                    }
                }
            }.ifEmpty {
                listOf(
                    "لقطة سينمائية متتابعة بحركة كاميرا ناعمة تناسب أبعاد $aspectRatio.",
                    "إضاءة طبيعية متوازنة تبرز تفاصيل المشهد وأسلوب ${stylePreset.arabicName}.",
                    if (nativeAudioEnabled) "تضمين مؤثرات صوتية محيطة واقعية متزامنة مع الحركة." else "مشهد بصري صامت يركز على الإيقاع الحركي."
                )
            }

            val enArray = json.optJSONArray("englishBreakdown")
            val enList = buildList {
                if (enArray != null) {
                    for (i in 0 until enArray.length()) {
                        enArray.optString(i).trim().takeIf { it.isNotBlank() }?.let { add(it) }
                    }
                }
            }.ifEmpty {
                listOf(
                    "Continuous tracking camera framed natively for $aspectRatio over ${durationSeconds}s.",
                    "Balanced directional lighting tailored to ${stylePreset.englishName}.",
                    if (nativeAudioEnabled) "Layered environmental foley synchronized with scene motion." else "Purely visual storytelling without ambient audio track."
                )
            }

            val tipAr = json.optString("proTipArabic").trim().ifBlank {
                "جرب تعديل سرعة الكاميرا (مثل: حركة بطيئة جداً) أو تغيير توقيت الإضاءة إلى ساعة الغروب الذهبية."
            }
            val tipEn = json.optString("proTipEnglish").trim().ifBlank {
                "Try tweaking the camera pace (e.g., slow dolly-in) or shifting lighting to warm golden hour."
            }

            val t1 = (durationSeconds / 3).coerceAtLeast(1)
            val t2 = ((durationSeconds * 2) / 3).coerceAtLeast(t1 + 1)
            val timeRanges = listOf(
                "0s – ${t1}s",
                "${t1}s – ${t2}s",
                "${t2}s – ${durationSeconds}s"
            )
            val shotsArray = json.optJSONArray("storyboardShots")
            val storyboardList = buildList {
                if (shotsArray != null) {
                    val count = shotsArray.length().coerceAtMost(3)
                    for (i in 0 until count) {
                        val obj = shotsArray.optJSONObject(i) ?: continue
                        val shotNum = i + 1
                        val titleAr = obj.optString("titleAr").trim().ifBlank { "المشهد $shotNum" }
                        val titleEn = obj.optString("titleEn").trim().ifBlank { "Shot $shotNum" }
                        val camAr = obj.optString("cameraShotAr").trim()
                        val camEn = obj.optString("cameraShotEn").trim()
                        val motAr = obj.optString("motionNotesAr").trim()
                        val motEn = obj.optString("motionNotesEn").trim()
                        val lightAr = obj.optString("lightingNotesAr").trim()
                        val lightEn = obj.optString("lightingNotesEn").trim()
                        val shotPrompt = obj.optString("englishShotPrompt").trim().ifBlank { enhanced }
                        if (camAr.isNotBlank() || motAr.isNotBlank() || lightAr.isNotBlank()) {
                            add(
                                StoryboardShot(
                                    shotNumber = shotNum,
                                    timeRange = timeRanges.getOrElse(i) { "${durationSeconds}s" },
                                    titleAr = titleAr,
                                    titleEn = titleEn,
                                    cameraShotAr = camAr.ifBlank { camEn },
                                    cameraShotEn = camEn.ifBlank { camAr },
                                    motionNotesAr = motAr.ifBlank { motEn },
                                    motionNotesEn = motEn.ifBlank { motAr },
                                    lightingNotesAr = lightAr.ifBlank { lightEn },
                                    lightingNotesEn = lightEn.ifBlank { lightAr },
                                    englishShotPrompt = shotPrompt
                                )
                            )
                        }
                    }
                }
            }

            EnhancedPromptResult(
                enhancedPrompt = enhanced,
                arabicBreakdown = arList,
                englishBreakdown = enList,
                proTipArabic = tipAr,
                proTipEnglish = tipEn,
                storyboardShots = storyboardList
            )
        } finally {
            if (refBitmap != null && !refBitmap.isRecycled) {
                refBitmap.recycle()
            }
        }
    }

    fun loadDownsampledBitmap(context: Context, uriString: String, maxDim: Int = 1024): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val rawW = boundsOpts.outWidth
            val rawH = boundsOpts.outHeight
            if (rawW <= 0 || rawH <= 0) return null

            var sampleSize = 1
            while ((rawW / sampleSize) > maxDim || (rawH / sampleSize) > maxDim) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val longest = maxOf(decoded.width, decoded.height)
            if (longest <= maxDim) {
                decoded
            } else {
                val scale = maxDim.toFloat() / longest.toFloat()
                val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                if (scaled !== decoded) decoded.recycle()
                scaled
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load reference image $uriString", e)
            null
        }
    }

    fun bitmapToJpegBase64(bitmap: Bitmap, quality: Int = 88): String {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        return android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.NO_WRAP)
    }
}
