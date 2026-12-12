package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import com.example.localization.AppStrings
import com.example.localization.ArabicAppStrings
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class GeneratedMediaResult(
    val mediaUri: String,
    val thumbnailUri: String?,
    val mediaType: String,
    val promptUsed: String,
    val isSuccess: Boolean,
    val usedRealApi: Boolean = true,
    val interactionId: String? = null,
    val modelUsed: String? = null
)

/**
 * AI Media Generator Engine.
 * Supports Gemini Omni 1.2 Flash (Interactions API via Firebase proxy) for video generation/editing,
 * Firebase AI Logic for image generation, and optional direct Magic Hour fallback.
 */
object AiMediaEngine {

    const val GEMINI_OMNI_MODEL_ID = "gemini-omni-1.2-flash"
    private const val GEMINI_OMNI_PROXY_BASE_URL =
        "https://us-central1-gen-lang-client-0627323728.cloudfunctions.net/geminiOmniProxy"
    private const val MAGIC_HOUR_DIRECT_BASE_URL = "https://api.magichour.ai/v1"
    private const val MAGIC_HOUR_PROXY_BASE_URL =
        "https://us-central1-gen-lang-client-0627323728.cloudfunctions.net/magicHourProxy"
    private const val PLACEHOLDER_API_KEY = "MAGIC_HOUR_API_KEY_DEFAULT_VALUE"

    @Volatile
    private var lastCinemaSession: Pair<String, String>? = null

    private fun resolveDirectApiKey(): String? {
        val key = BuildConfig.MAGIC_HOUR_API_KEY.trim().trim('"', '\'')
        if (key.isBlank() || key == PLACEHOLDER_API_KEY) return null
        if (!key.startsWith("mhk_") || key.length < 20) return null
        return key
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val proxyProbeClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(6, TimeUnit.SECONDS)
            .callTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun isVideoGenerationRequest(userPrompt: String): Boolean {
        val trimmed = userPrompt.trim()
        val videoPrefixes = listOf(
            "فيديو لـ", "فيديو عن", "فيديو", "اعمل فيديو", "اصنع فيديو", "سوي فيديو", "توليد فيديو",
            "انشئ فيديو", "أنشئ فيديو", "صمم فيديو", "فيديو سينمائي", "فيديو كرتوني", "مقطع فيديو", "فيديو قصير",
            "عدل الفيديو", "تعديل الفيديو", "غير في الفيديو",
            "video of", "generate video", "create video", "make a video", "render video", "edit video", "omni video"
        )
        return videoPrefixes.any { prefix ->
            trimmed.startsWith(prefix, ignoreCase = true)
        } || trimmed.contains("فيديو لـ", ignoreCase = true) ||
             trimmed.contains("فيديو عن", ignoreCase = true) ||
             trimmed.contains("اعمل لي فيديو", ignoreCase = true) ||
             trimmed.contains("اعمل فيديو", ignoreCase = true) ||
             trimmed.contains("اصنع فيديو", ignoreCase = true) ||
             trimmed.contains("توليد فيديو", ignoreCase = true) ||
             trimmed.contains("عدل الفيديو", ignoreCase = true) ||
             (trimmed.contains("فيديو", ignoreCase = true) && (
                 trimmed.contains("سينمائي") ||
                     trimmed.contains("مقطع") ||
                     trimmed.contains("مشهد") ||
                     trimmed.contains("صمم") ||
                     trimmed.contains("اعمل") ||
                     trimmed.contains("توليد") ||
                     trimmed.length < 50
                 ))
    }

    fun isImageGenerationRequest(userPrompt: String): Boolean {
        val trimmed = userPrompt.trim()
        if (isVideoGenerationRequest(trimmed)) return false
        val imagePrefixes = listOf(
            "صورة لـ", "صورة عن", "اعمل صورة", "اصنع صورة", "سوي صورة", "توليد صورة",
            "انشئ صورة", "أنشئ صورة", "صمم صورة", "ارسم لي", "ارسم صورة", "ارسم",
            "صورة واقعية", "رسم",
            "image of", "photo of", "generate image", "create image", "make an image",
            "draw", "ai photo", "ai image", "ai-photo-generator"
        )
        return imagePrefixes.any { prefix ->
            trimmed.startsWith(prefix, ignoreCase = true)
        } || trimmed.contains("صورة لـ", ignoreCase = true) ||
             trimmed.contains("صورة عن", ignoreCase = true) ||
             trimmed.contains("اعمل لي صورة", ignoreCase = true) ||
             trimmed.contains("اعمل صورة", ignoreCase = true) ||
             trimmed.contains("اصنع صورة", ignoreCase = true) ||
             trimmed.contains("توليد صورة", ignoreCase = true) ||
             trimmed.contains("صمم صورة", ignoreCase = true)
    }

    private suspend fun fetchVerificationHeaders(): Pair<String?, String?> {
        val appCheckToken = try {
            FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

        val idToken = try {
            FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

        return appCheckToken to idToken
    }

    suspend fun generateVideo(
        context: Context,
        rawPrompt: String,
        aspectRatio: String = "16:9",
        resolution: String = "1080p",
        endSeconds: Double = 15.0,
        name: String = "Text To Video video",
        strings: AppStrings = ArabicAppStrings,
        previousInteractionId: String? = null,
        preferredModel: String = GEMINI_OMNI_MODEL_ID,
        styleDirective: String? = null,
        nativeAudioEnabled: Boolean = true,
        audioDescription: String? = null,
        referenceImageUri: String? = null,
        onStatusUpdate: ((String) -> Unit)? = null,
        onProgressUpdate: ((Float) -> Unit)? = null
    ): GeneratedMediaResult = withContext(Dispatchers.IO) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)
        val isOnline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        if (!isOnline) {
            throw IOException(strings.noInternetMessage)
        }

        onProgressUpdate?.invoke(0.05f)

        val cleanPrompt = rawPrompt.replace(
            Regex("^(فيديو لـ|فيديو عن|توليد فيديو|اصنع فيديو|اعمل فيديو|اعملي فيديو|اعمل لي فيديو|صمم فيديو|أنشئ فيديو|انشئ فيديو|سوي فيديو|عدل الفيديو|تعديل الفيديو|generate video|create video|make a video|video of|edit video)\\s*[:：]?\\s*", RegexOption.IGNORE_CASE),
            ""
        ).trim().ifBlank { rawPrompt.trim() }

        val validAspectRatio = when (aspectRatio) {
            "9:16", "1:1" -> aspectRatio
            else -> "16:9"
        }
        val validResolution = when (resolution.lowercase()) {
            "720p", "1080p", "4k" -> resolution
            else -> "1080p"
        }

        val styledAndAudioPrompt = buildString {
            append(cleanPrompt)
            if (!styleDirective.isNullOrBlank() && !cleanPrompt.contains(styleDirective, ignoreCase = true)) {
                append(". Visual Style: ")
                append(styleDirective.trim())
            }
            if (nativeAudioEnabled && !audioDescription.isNullOrBlank()) {
                append(". Audio & SFX: ")
                append(audioDescription.trim())
            }
        }

        val directApiKey = resolveDirectApiKey()
        val isLocalCinemaFollowUp = previousInteractionId?.startsWith("firebase-ai-omni:") == true
        var preservedBillingFailure: Exception? = null

        // 1. Prefer Gemini Omni 1.2 Flash (Interactions API via private Firebase Cloud Function + Secret Manager)
        if (!isLocalCinemaFollowUp && (preferredModel == GEMINI_OMNI_MODEL_ID || directApiKey == null)) {
            try {
                return@withContext generateVideoWithGeminiOmni(
                    context = context,
                    cleanPrompt = styledAndAudioPrompt,
                    aspectRatio = validAspectRatio,
                    resolution = validResolution,
                    endSeconds = endSeconds,
                    previousInteractionId = previousInteractionId,
                    nativeAudioEnabled = nativeAudioEnabled,
                    audioDescription = audioDescription,
                    referenceImageUri = referenceImageUri,
                    strings = strings,
                    onStatusUpdate = onStatusUpdate,
                    onProgressUpdate = onProgressUpdate
                )
            } catch (e: CancellationException) {
                throw e
            } catch (omniEx: QuotaOrRateLimitException) {
                if (omniEx.isBillingOrProjectQuota) {
                    preservedBillingFailure = omniEx
                }
                Log.w("AiMediaEngine", "Gemini Omni proxy hit quota/billing limit, trying Firebase AI Logic Cinema", omniEx)
            } catch (omniEx: Exception) {
                Log.w("AiMediaEngine", "Gemini Omni proxy unavailable, falling back to Firebase AI Logic Cinema", omniEx)
            }
        }

        // 2. Try Firebase AI Logic Cinema Engine (App Check attested, zero client keys)
        if (isLocalCinemaFollowUp || directApiKey == null) {
            val prevContext = if (isLocalCinemaFollowUp) {
                lastCinemaSession?.takeIf { it.first == previousInteractionId }?.second
            } else {
                null
            }
            try {
                val cinemaResult = FirebaseAiVideoEngine.generateCinemaVideo(
                    context = context,
                    cleanPrompt = cleanPrompt,
                    aspectRatio = validAspectRatio,
                    resolution = validResolution,
                    endSeconds = endSeconds,
                    previousPromptContext = prevContext,
                    styleDirective = styleDirective,
                    nativeAudioEnabled = nativeAudioEnabled,
                    audioDescription = audioDescription,
                    referenceImageUri = referenceImageUri,
                    strings = strings,
                    onStatusUpdate = onStatusUpdate,
                    onProgressUpdate = onProgressUpdate
                )
                cinemaResult.interactionId?.let { id ->
                    val mergedContext = if (prevContext.isNullOrBlank()) cleanPrompt else "$prevContext -> $cleanPrompt"
                    lastCinemaSession = id to mergedContext
                }
                return@withContext cinemaResult
            } catch (e: CancellationException) {
                throw e
            } catch (cinemaEx: Exception) {
                if (preservedBillingFailure == null) {
                    preservedBillingFailure = cinemaEx
                }
                if (isLocalCinemaFollowUp) {
                    throw cinemaEx
                }
                Log.w("AiMediaEngine", "Firebase AI Cinema unavailable/quota-limited, probing private Magic Hour proxy", cinemaEx)
            }
        }

        val useDirectApi = directApiKey != null
        val baseUrl = if (useDirectApi) MAGIC_HOUR_DIRECT_BASE_URL else MAGIC_HOUR_PROXY_BASE_URL
        val magicHourResolution = when (validResolution.lowercase()) {
            "360p" -> "480p"
            "4k" -> "1080p"
            else -> validResolution
        }

        onStatusUpdate?.invoke(strings.mediaPrepVideo)

        val payload = JSONObject().apply {
            put("end_seconds", endSeconds)
            put("aspect_ratio", validAspectRatio)
            put("style", JSONObject().apply {
                put("prompt", cleanPrompt)
            })
            put("name", name)
            put("resolution", magicHourResolution)
        }

        val createRequestBuilder = Request.Builder()
            .url("$baseUrl/text-to-video")
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))

        if (useDirectApi) {
            createRequestBuilder.addHeader("Authorization", "Bearer $directApiKey")
        } else {
            val (appCheckToken, idToken) = fetchVerificationHeaders()
            if (!appCheckToken.isNullOrBlank()) {
                createRequestBuilder.addHeader("X-Firebase-AppCheck", appCheckToken)
            }
            if (!idToken.isNullOrBlank()) {
                createRequestBuilder.addHeader("Authorization", "Bearer $idToken")
            }
        }

        val callClient = if (useDirectApi) httpClient else proxyProbeClient
        val projectId: String = try {
            callClient.newCall(createRequestBuilder.build()).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errMsg = when {
                        response.code == 401 || response.code == 403 || response.code == 404 || response.code >= 500 ->
                            strings.mediaVideoServiceUnavailable
                        else -> parseApiError(bodyStr, strings.mediaStartVideoFailed)
                    }
                    throw IOException(errMsg)
                }
                val json = JSONObject(bodyStr)
                json.optString("id").takeIf { it.isNotBlank() }
                    ?: throw IOException(strings.mediaCannotStartVideo)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (proxyEx: Exception) {
            if (!useDirectApi && preservedBillingFailure != null) {
                throw preservedBillingFailure!!
            }
            throw proxyEx
        }

        onStatusUpdate?.invoke(strings.mediaRequestReceived)

        var downloadUrl: String? = null
        // Poll up to 60 attempts * 3s = 180 seconds
        for (attempt in 1..60) {
            delay(3000)
            val elapsedSec = attempt * 3
            val pollRequestBuilder = Request.Builder()
                .url("$baseUrl/video-projects/$projectId")
                .get()
            if (useDirectApi) {
                pollRequestBuilder.addHeader("Authorization", "Bearer $directApiKey")
            } else {
                val (pollAppCheck, pollIdToken) = fetchVerificationHeaders()
                if (!pollAppCheck.isNullOrBlank()) {
                    pollRequestBuilder.addHeader("X-Firebase-AppCheck", pollAppCheck)
                }
                if (!pollIdToken.isNullOrBlank()) {
                    pollRequestBuilder.addHeader("Authorization", "Bearer $pollIdToken")
                }
            }

            httpClient.newCall(pollRequestBuilder.build()).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    if (response.code in 400..499 && response.code != 429) {
                        throw IOException(
                            parseApiError(
                                bodyStr,
                                strings.mediaPollVideoError(response.code)
                            )
                        )
                    }
                    return@use
                }

                val json = JSONObject(bodyStr)
                val status = json.optString("status").lowercase()
                when (status) {
                    "queued" -> {
                        onStatusUpdate?.invoke(strings.mediaVideoQueued(elapsedSec))
                    }
                    "rendering" -> {
                        onStatusUpdate?.invoke(strings.mediaVideoRendering(elapsedSec))
                    }
                    "complete" -> {
                        val downloads = json.optJSONArray("downloads")
                        val firstUrl = if (downloads != null && downloads.length() > 0) {
                            downloads.getJSONObject(0).optString("url")
                        } else {
                            ""
                        }
                        if (firstUrl.isBlank()) {
                            throw IOException(strings.mediaVideoNoUrl)
                        }
                        downloadUrl = firstUrl
                    }
                    "error", "failed", "canceled" -> {
                        val errorObj = json.opt("error")
                        val details = when (errorObj) {
                            is JSONObject -> errorObj.optString("message").ifBlank { errorObj.toString() }
                            is String -> errorObj
                            else -> ""
                        }
                        throw IOException(strings.mediaVideoFailedStatus(status, details))
                    }
                    else -> {
                        onStatusUpdate?.invoke(strings.mediaProcessingStatus(status, elapsedSec))
                    }
                }
            }

            if (downloadUrl != null) break
        }

        val finalUrl = downloadUrl
            ?: throw IOException(strings.mediaVideoTimedOut)

        onStatusUpdate?.invoke(strings.mediaDownloadingVideo)

        val outputDir = File(context.cacheDir, "ai_videos").apply { mkdirs() }
        val videoFile = File(outputDir, "magic_hour_${System.currentTimeMillis()}.mp4")
        val thumbFile = File(outputDir, "magic_hour_thumb_${System.currentTimeMillis()}.jpg")

        val downloadReq = Request.Builder().url(finalUrl).get().build()
        httpClient.newCall(downloadReq).execute().use { dlResp ->
            if (!dlResp.isSuccessful) {
                throw IOException(strings.mediaDownloadVideoFailed(dlResp.code))
            }
            val bytes = dlResp.body?.bytes()
                ?: throw IOException(strings.mediaVideoEmpty)
            if (bytes.size < 1000) {
                throw IOException(strings.mediaVideoIncomplete)
            }
            FileOutputStream(videoFile).use { it.write(bytes) }
        }

        val thumbBitmap = extractVideoFrameBitmap(videoFile)
        val thumbnailUri = if (thumbBitmap != null) {
            FileOutputStream(thumbFile).use { out ->
                thumbBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            Uri.fromFile(thumbFile).toString()
        } else {
            null
        }

        GeneratedMediaResult(
            mediaUri = Uri.fromFile(videoFile).toString(),
            thumbnailUri = thumbnailUri,
            mediaType = "video",
            promptUsed = cleanPrompt,
            isSuccess = true,
            usedRealApi = true,
            modelUsed = "magic-hour-text-to-video"
        )
    }

    private suspend fun generateVideoWithGeminiOmni(
        context: Context,
        cleanPrompt: String,
        aspectRatio: String,
        resolution: String,
        endSeconds: Double,
        previousInteractionId: String?,
        nativeAudioEnabled: Boolean,
        audioDescription: String?,
        referenceImageUri: String?,
        strings: AppStrings,
        onStatusUpdate: ((String) -> Unit)?,
        onProgressUpdate: ((Float) -> Unit)? = null
    ): GeneratedMediaResult {
        onProgressUpdate?.invoke(0.08f)
        onStatusUpdate?.invoke(strings.mediaPrepVideo)

        val omniResolution = when (resolution.lowercase()) {
            "720p" -> "720p"
            "4k" -> "4K"
            else -> "1080p"
        }
        val durationSec = endSeconds.toInt().coerceIn(3, 15)

        val responseFormat = JSONObject().apply {
            put("type", "video")
            put("delivery", "uri")
            put("resolution", omniResolution)
            put("aspect_ratio", aspectRatio)
            put("duration", "${durationSec}s")
            put("audio", JSONObject().apply {
                put("enabled", nativeAudioEnabled)
                if (nativeAudioEnabled && !audioDescription.isNullOrBlank()) {
                    put("prompt", audioDescription.trim())
                }
            })
        }

        val refImageBase64 = if (!referenceImageUri.isNullOrBlank()) {
            val bmp = VideoPromptEnhancer.loadDownsampledBitmap(context, referenceImageUri, maxDim = 1024)
            try {
                bmp?.let { VideoPromptEnhancer.bitmapToJpegBase64(it) }
            } finally {
                if (bmp != null && !bmp.isRecycled) bmp.recycle()
            }
        } else {
            null
        }

        val payload = JSONObject().apply {
            put("model", GEMINI_OMNI_MODEL_ID)
            put("input", cleanPrompt)
            put("store", true)
            put("background", true)
            if (!previousInteractionId.isNullOrBlank()) {
                put("previous_interaction_id", previousInteractionId)
            }
            if (!refImageBase64.isNullOrBlank()) {
                put("reference_image", JSONObject().apply {
                    put("mime_type", "image/jpeg")
                    put("data", refImageBase64)
                })
            }
            put("response_format", responseFormat)
        }

        val (appCheckToken, idToken) = fetchVerificationHeaders()
        val isArabicUi = strings.secondsUnit.contains("ث") || strings.rateLimitError.contains("تم")

        var interactionId = ""
        var initialOutputsJson: JSONObject? = null

        AiQuotaHelper.executeWithBackoff(
            maxRetries = 2,
            initialDelayMs = 2000L,
            maxDelayMs = 6000L,
            onRetryWait = { _, _, waitSec ->
                val waitMsg = if (isArabicUi) {
                    "تم بلوغ حد الطلبات (429)، جاري الانتظار ${waitSec}ث قبل إعادة المحاولة..."
                } else {
                    "Rate limit reached (429), backing off ${waitSec}s before retry..."
                }
                onStatusUpdate?.invoke(waitMsg)
            }
        ) {
            val createRequestBuilder = Request.Builder()
                .url("$GEMINI_OMNI_PROXY_BASE_URL/interactions")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            if (!appCheckToken.isNullOrBlank()) {
                createRequestBuilder.addHeader("X-Firebase-AppCheck", appCheckToken)
            }
            if (!idToken.isNullOrBlank()) {
                createRequestBuilder.addHeader("Authorization", "Bearer $idToken")
            }

            proxyProbeClient.newCall(createRequestBuilder.build()).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    if (response.code == 429 || AiQuotaHelper.isQuotaOrRateLimitError(rawMessage = bodyStr, httpCode = response.code)) {
                        val retryAfterSec = AiQuotaHelper.parseRetryAfterSeconds(response.header("Retry-After"))
                        throw AiQuotaHelper.toQuotaException(
                            rawMessage = sanitizeQuotaBody(bodyStr, response.code),
                            retryAfterSec = retryAfterSec
                        )
                    }
                    if (response.code == 503 || response.code == 502 || response.code == 504) {
                        throw IOException("503 ${strings.mediaVideoServiceUnavailable}")
                    }
                    val errMsg = when {
                        response.code == 401 || response.code == 403 || response.code == 404 || response.code >= 500 ->
                            strings.mediaVideoServiceUnavailable
                        else -> parseApiError(bodyStr, strings.mediaStartVideoFailed)
                    }
                    throw IOException(errMsg)
                }
                val json = JSONObject(bodyStr)
                interactionId = json.optString("id")
                val immediateStatus = json.optString("status").lowercase()
                if (immediateStatus == "completed" || immediateStatus == "succeeded") {
                    initialOutputsJson = json
                } else if (interactionId.isBlank()) {
                    throw IOException(strings.mediaCannotStartVideo)
                }
            }
        }

        var extractedVideo: Pair<String?, String?> = extractOmniVideoOutput(initialOutputsJson)
        if (extractedVideo.first == null && extractedVideo.second == null) {
            onProgressUpdate?.invoke(0.18f)
            onStatusUpdate?.invoke(strings.mediaRequestReceived)

            var consecutive429Count = 0
            for (attempt in 1..60) {
                delay(3000)
                val elapsedSec = attempt * 3
                val pollProg = (0.18f + (attempt / 60f) * 0.68f).coerceAtMost(0.86f)
                onProgressUpdate?.invoke(pollProg)
                val (pollAppCheck, pollIdToken) = fetchVerificationHeaders()
                val pollRequestBuilder = Request.Builder()
                    .url("$GEMINI_OMNI_PROXY_BASE_URL/interactions/$interactionId")
                    .get()
                if (!pollAppCheck.isNullOrBlank()) {
                    pollRequestBuilder.addHeader("X-Firebase-AppCheck", pollAppCheck)
                }
                if (!pollIdToken.isNullOrBlank()) {
                    pollRequestBuilder.addHeader("Authorization", "Bearer $pollIdToken")
                }

                var rateLimitBackoffMs = 0L
                httpClient.newCall(pollRequestBuilder.build()).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        if (response.code == 429) {
                            consecutive429Count++
                            val retryAfterSec = AiQuotaHelper.parseRetryAfterSeconds(response.header("Retry-After"))
                            if (AiQuotaHelper.isBillingOrZeroQuotaError(rawMessage = bodyStr) || consecutive429Count >= 3) {
                                throw AiQuotaHelper.toQuotaException(
                                    rawMessage = sanitizeQuotaBody(bodyStr, 429),
                                    retryAfterSec = retryAfterSec
                                )
                            }
                            val waitSec = retryAfterSec?.coerceIn(3, 12) ?: (4 * consecutive429Count)
                            rateLimitBackoffMs = waitSec * 1000L
                            val waitMsg = if (isArabicUi) {
                                "تم بلوغ حد الطلبات (429)، جاري الانتظار ${waitSec}ث قبل متابعة المعالجة..."
                            } else {
                                "Rate limit reached (429), waiting ${waitSec}s before next poll..."
                            }
                            onStatusUpdate?.invoke(waitMsg)
                            return@use
                        }
                        if (response.code in 400..499) {
                            throw IOException(
                                if (response.code == 401 || response.code == 403 || response.code == 404) {
                                    strings.mediaVideoServiceUnavailable
                                } else {
                                    parseApiError(bodyStr, strings.mediaPollVideoError(response.code))
                                }
                            )
                        }
                        return@use
                    }

                    consecutive429Count = 0
                    val json = JSONObject(bodyStr)
                    val status = json.optString("status").lowercase()
                    when (status) {
                        "queued", "pending" -> onStatusUpdate?.invoke(strings.mediaVideoQueued(elapsedSec))
                        "in_progress", "running", "processing", "rendering" ->
                            onStatusUpdate?.invoke(strings.mediaVideoRendering(elapsedSec))
                        "completed", "succeeded" -> {
                            extractedVideo = extractOmniVideoOutput(json)
                            if (extractedVideo.first == null && extractedVideo.second == null) {
                                throw IOException(strings.mediaVideoNoUrl)
                            }
                        }
                        "failed", "error", "cancelled", "canceled" -> {
                            val errorObj = json.opt("error")
                            val details = when (errorObj) {
                                is JSONObject -> errorObj.optString("message").ifBlank { errorObj.toString() }
                                is String -> errorObj
                                else -> ""
                            }
                            if (AiQuotaHelper.isQuotaOrRateLimitError(rawMessage = details)) {
                                throw AiQuotaHelper.toQuotaException(rawMessage = sanitizeQuotaBody(details, 429))
                            }
                            throw IOException(strings.mediaVideoFailedStatus(status, details))
                        }
                        else -> onStatusUpdate?.invoke(strings.mediaProcessingStatus(status.ifBlank { "processing" }, elapsedSec))
                    }
                }

                if (rateLimitBackoffMs > 0L) {
                    delay(rateLimitBackoffMs)
                }
                if (extractedVideo.first != null || extractedVideo.second != null) break
            }
        }

        val videoUriFromApi = extractedVideo.first
        val inlineBase64Data = extractedVideo.second
        if (videoUriFromApi.isNullOrBlank() && inlineBase64Data.isNullOrBlank()) {
            throw IOException(strings.mediaVideoTimedOut)
        }

        onProgressUpdate?.invoke(0.90f)
        onStatusUpdate?.invoke(strings.mediaDownloadingVideo)

        val outputDir = File(context.cacheDir, "ai_videos").apply { mkdirs() }
        val videoFile = File(outputDir, "gemini_omni_${System.currentTimeMillis()}.mp4")
        val thumbFile = File(outputDir, "gemini_omni_thumb_${System.currentTimeMillis()}.jpg")

        if (!inlineBase64Data.isNullOrBlank()) {
            val bytes = android.util.Base64.decode(inlineBase64Data, android.util.Base64.DEFAULT)
            if (bytes.size < 1000) {
                throw IOException(strings.mediaVideoIncomplete)
            }
            FileOutputStream(videoFile).use { it.write(bytes) }
        } else {
            val rawUrl = videoUriFromApi!!
            val shouldProxyDownload = rawUrl.startsWith("https://generativelanguage.googleapis.com/") ||
                rawUrl.startsWith("https://aiplatform.googleapis.com/") ||
                rawUrl.startsWith("https://storage.googleapis.com/")
            val targetDownloadUrl = if (shouldProxyDownload) {
                "$GEMINI_OMNI_PROXY_BASE_URL/download?url=${URLEncoder.encode(rawUrl, "UTF-8")}"
            } else {
                rawUrl
            }

            val dlBuilder = Request.Builder().url(targetDownloadUrl).get()
            if (shouldProxyDownload) {
                val (dlAppCheck, dlIdToken) = fetchVerificationHeaders()
                if (!dlAppCheck.isNullOrBlank()) {
                    dlBuilder.addHeader("X-Firebase-AppCheck", dlAppCheck)
                }
                if (!dlIdToken.isNullOrBlank()) {
                    dlBuilder.addHeader("Authorization", "Bearer $dlIdToken")
                }
            }

            httpClient.newCall(dlBuilder.build()).execute().use { dlResp ->
                if (!dlResp.isSuccessful) {
                    throw IOException(strings.mediaDownloadVideoFailed(dlResp.code))
                }
                val bytes = dlResp.body?.bytes() ?: throw IOException(strings.mediaVideoEmpty)
                if (bytes.size < 1000) {
                    throw IOException(strings.mediaVideoIncomplete)
                }
                FileOutputStream(videoFile).use { it.write(bytes) }
            }
        }

        val thumbBitmap = extractVideoFrameBitmap(videoFile)
        val thumbnailUri = if (thumbBitmap != null) {
            FileOutputStream(thumbFile).use { out ->
                thumbBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            thumbBitmap.recycle()
            Uri.fromFile(thumbFile).toString()
        } else {
            null
        }

        return GeneratedMediaResult(
            mediaUri = Uri.fromFile(videoFile).toString(),
            thumbnailUri = thumbnailUri,
            mediaType = "video",
            promptUsed = cleanPrompt,
            isSuccess = true,
            usedRealApi = true,
            interactionId = interactionId.takeIf { it.isNotBlank() },
            modelUsed = GEMINI_OMNI_MODEL_ID
        )
    }

    private fun extractOmniVideoOutput(json: JSONObject?): Pair<String?, String?> {
        if (json == null) return null to null
        val outputs = json.optJSONArray("outputs")
        if (outputs != null) {
            for (i in 0 until outputs.length()) {
                val item = outputs.optJSONObject(i) ?: continue
                val type = item.optString("type").lowercase()
                val mime = item.optString("mime_type").lowercase()
                val videoObj = item.optJSONObject("video")
                val isVideoItem = type == "video" || mime.startsWith("video/") || videoObj != null
                if (isVideoItem) {
                    val uri = item.optString("uri").takeIf { it.isNotBlank() }
                        ?: item.optString("url").takeIf { it.isNotBlank() }
                        ?: videoObj?.optString("uri")?.takeIf { it.isNotBlank() }
                        ?: videoObj?.optString("url")?.takeIf { it.isNotBlank() }
                    val data = item.optString("data").takeIf { it.isNotBlank() }
                        ?: videoObj?.optString("data")?.takeIf { it.isNotBlank() }
                    if (uri != null || data != null) {
                        return uri to data
                    }
                }
            }
        }
        val downloads = json.optJSONArray("downloads")
        if (downloads != null && downloads.length() > 0) {
            val url = downloads.optJSONObject(0)?.optString("url")?.takeIf { it.isNotBlank() }
            if (url != null) return url to null
        }
        return null to null
    }

    /**
     * Magic Hour AI Image Generator (v1/ai-image-generator + v1/image-projects/{id}).
     * Defaults match:
     *   image_count = 1
     *   style = { "prompt": ..., "tool": "ai-photo-generator" }
     *   aspect_ratio = "1:1"
     *   model = "default"
     *   name = "My Realistic Image"
     *   resolution = "640px"
     */
    suspend fun generateImage(
        context: Context,
        rawPrompt: String,
        imageCount: Int = 1,
        tool: String = "ai-photo-generator",
        aspectRatio: String = "1:1",
        model: String = "default",
        name: String = "My Realistic Image",
        resolution: String = "640px",
        strings: AppStrings = ArabicAppStrings,
        onStatusUpdate: ((String) -> Unit)? = null
    ): GeneratedMediaResult = withContext(Dispatchers.IO) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)
        val isOnline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        if (!isOnline) {
            throw IOException(strings.noInternetMessage)
        }

        val cleanPrompt = rawPrompt.replace(
            Regex("^(صورة لـ|صورة عن|توليد صورة|اصنع صورة|اعمل صورة|اعملي صورة|اعمل لي صورة|صمم صورة|أنشئ صورة|انشئ صورة|سوي صورة|ارسم لي|ارسم صورة|ارسم|generate image|create image|make an image|image of|photo of|draw)\\s*[:：]?\\s*", RegexOption.IGNORE_CASE),
            ""
        ).trim().ifBlank { rawPrompt.trim() }

        val validAspectRatio = when (aspectRatio) {
            "1:1", "16:9", "9:16" -> aspectRatio
            else -> "1:1"
        }
        val validResolution = when (resolution) {
            "640px", "1k", "2k", "4k", "auto" -> resolution
            else -> "640px"
        }
        val validTool = when (tool) {
            "ai-photo-generator", "ai-anime-generator", "ai-art-generator", "general" -> tool
            else -> "ai-photo-generator"
        }
        val validModel = model.ifBlank { "default" }
        val validCount = imageCount.coerceIn(1, 4)

        val directApiKey = resolveDirectApiKey()
        if (directApiKey == null) {
            return@withContext generateImageWithFirebaseAi(
                context = context,
                cleanPrompt = cleanPrompt,
                aspectRatio = validAspectRatio,
                resolution = validResolution,
                tool = validTool,
                strings = strings,
                onStatusUpdate = onStatusUpdate
            )
        }

        val magicHourResult = try {
            generateImageWithMagicHour(
                context = context,
                apiKey = directApiKey,
                cleanPrompt = cleanPrompt,
                imageCount = validCount,
                tool = validTool,
                aspectRatio = validAspectRatio,
                model = validModel,
                name = name,
                resolution = validResolution,
                strings = strings,
                onStatusUpdate = onStatusUpdate
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("AiMediaEngine", "Magic Hour image generation failed, falling back to Firebase AI Logic", e)
            null
        }

        if (magicHourResult != null) {
            return@withContext magicHourResult
        }

        generateImageWithFirebaseAi(
            context = context,
            cleanPrompt = cleanPrompt,
            aspectRatio = validAspectRatio,
            resolution = validResolution,
            tool = validTool,
            strings = strings,
            onStatusUpdate = onStatusUpdate
        )
    }

    private suspend fun generateImageWithMagicHour(
        context: Context,
        apiKey: String,
        cleanPrompt: String,
        imageCount: Int,
        tool: String,
        aspectRatio: String,
        model: String,
        name: String,
        resolution: String,
        strings: AppStrings,
        onStatusUpdate: ((String) -> Unit)?
    ): GeneratedMediaResult {
        val baseUrl = MAGIC_HOUR_DIRECT_BASE_URL

        onStatusUpdate?.invoke(strings.mediaPrepImage)

        val payload = JSONObject().apply {
            put("image_count", imageCount)
            put("style", JSONObject().apply {
                put("prompt", cleanPrompt)
                if (tool != "general") {
                    put("tool", tool)
                }
            })
            put("aspect_ratio", aspectRatio)
            put("model", model)
            put("name", name)
            put("resolution", resolution)
        }

        val createRequest = Request.Builder()
            .url("$baseUrl/ai-image-generator")
            .addHeader("Content-Type", "application/json")
            .addHeader("Authorization", "Bearer $apiKey")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        val projectId: String = httpClient.newCall(createRequest).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException(parseApiError(bodyStr, strings.mediaStartImageFailed))
            }
            val json = JSONObject(bodyStr)
            json.optString("id").takeIf { it.isNotBlank() }
                ?: throw IOException(strings.mediaCannotStartImage)
        }

        onStatusUpdate?.invoke(strings.mediaImageReqReceived)

        var downloadUrl: String? = null
        // Poll up to 60 attempts * 2s = 120 seconds
        for (attempt in 1..60) {
            delay(2000)
            val elapsedSec = attempt * 2
            val pollRequest = Request.Builder()
                .url("$baseUrl/image-projects/$projectId")
                .addHeader("Authorization", "Bearer $apiKey")
                .get()
                .build()

            httpClient.newCall(pollRequest).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    if (response.code in 400..499 && response.code != 429) {
                        throw IOException(
                            parseApiError(
                                bodyStr,
                                strings.mediaPollImageError(response.code)
                            )
                        )
                    }
                    return@use
                }

                val json = JSONObject(bodyStr)
                val status = json.optString("status").lowercase()
                when (status) {
                    "queued" -> onStatusUpdate?.invoke(strings.mediaImageQueued(elapsedSec))
                    "rendering" -> onStatusUpdate?.invoke(strings.mediaImageRendering(elapsedSec))
                    "complete" -> {
                        val downloads = json.optJSONArray("downloads")
                        val firstUrl = if (downloads != null && downloads.length() > 0) {
                            downloads.getJSONObject(0).optString("url")
                        } else {
                            ""
                        }
                        if (firstUrl.isBlank()) {
                            throw IOException(strings.mediaImageNoUrl)
                        }
                        downloadUrl = firstUrl
                    }
                    "error", "failed", "canceled" -> {
                        val errorObj = json.opt("error")
                        val details = when (errorObj) {
                            is JSONObject -> errorObj.optString("message").ifBlank { errorObj.toString() }
                            is String -> errorObj
                            else -> ""
                        }
                        throw IOException(strings.mediaImageFailedStatus(status, details))
                    }
                    else -> onStatusUpdate?.invoke(strings.mediaProcessingStatus(status, elapsedSec))
                }
            }

            if (downloadUrl != null) break
        }

        val finalUrl = downloadUrl ?: throw IOException(strings.mediaImageTimedOut)

        onStatusUpdate?.invoke(strings.mediaDownloadingImage)

        val outputDir = File(context.cacheDir, "ai_images").apply { mkdirs() }
        val ext = when {
            finalUrl.contains(".jpg", ignoreCase = true) || finalUrl.contains(".jpeg", ignoreCase = true) -> "jpg"
            finalUrl.contains(".webp", ignoreCase = true) -> "webp"
            else -> "png"
        }
        val imageFile = File(outputDir, "magic_hour_img_${System.currentTimeMillis()}.$ext")

        val downloadReq = Request.Builder().url(finalUrl).get().build()
        httpClient.newCall(downloadReq).execute().use { dlResp ->
            if (!dlResp.isSuccessful) {
                throw IOException(strings.mediaDownloadImageFailed(dlResp.code))
            }
            val bytes = dlResp.body?.bytes() ?: throw IOException(strings.mediaImageEmpty)
            if (bytes.size < 256) {
                throw IOException(strings.mediaImageIncomplete)
            }
            FileOutputStream(imageFile).use { it.write(bytes) }
        }

        val localUri = Uri.fromFile(imageFile).toString()
        return GeneratedMediaResult(
            mediaUri = localUri,
            thumbnailUri = localUri,
            mediaType = "image",
            promptUsed = cleanPrompt,
            isSuccess = true,
            usedRealApi = true
        )
    }

    private suspend fun generateImageWithFirebaseAi(
        context: Context,
        cleanPrompt: String,
        aspectRatio: String,
        resolution: String,
        tool: String,
        strings: AppStrings,
        onStatusUpdate: ((String) -> Unit)?
    ): GeneratedMediaResult {
        onStatusUpdate?.invoke(strings.mediaGeneratingImageAi)

        val targetRatio = when (aspectRatio) {
            "16:9" -> AspectRatio.LANDSCAPE_16x9
            "9:16" -> AspectRatio.PORTRAIT_9x16
            else -> AspectRatio.SQUARE_1x1
        }
        val targetSize = when (resolution) {
            "2k" -> ImageSize.SIZE_2K
            "4k" -> ImageSize.SIZE_4K
            else -> ImageSize.SIZE_1K
        }
        val styledPrompt = when (tool) {
            "ai-photo-generator" -> "Photorealistic high-detail photograph: $cleanPrompt"
            "ai-anime-generator" -> "High-quality anime illustration style: $cleanPrompt"
            "ai-art-generator" -> "Fine digital artwork illustration: $cleanPrompt"
            else -> cleanPrompt
        }

        val configuredGenConfig = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setAspectRatio(targetRatio)
                .setImageSize(targetSize)
                .build()
        }
        val minimalGenConfig = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
        }

        suspend fun requestBitmap(
            modelName: String,
            config: GenerationConfig
        ): Bitmap? {
            val model = Firebase.ai.generativeModel(
                modelName = modelName,
                generationConfig = config
            )
            val response = model.generateContent(styledPrompt)
            return response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()?.image
        }

        val bitmap: Bitmap = try {
            withTimeout(65_000L) {
                try {
                    AiQuotaHelper.executeWithBackoff(
                        maxRetries = 2,
                        initialDelayMs = 1800L,
                        maxDelayMs = 5500L
                    ) {
                        requestBitmap("gemini-nano-banana-2.1", configuredGenConfig)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (primaryEx: Exception) {
                    if (AiQuotaHelper.isBillingOrZeroQuotaError(primaryEx)) {
                        throw AiQuotaHelper.toQuotaException(primaryEx)
                    }
                    if (AiQuotaHelper.isQuotaOrRateLimitError(primaryEx)) {
                        Log.w("AiMediaEngine", "Primary image gen rate-limited after backoff, trying lite model once", primaryEx)
                        AiQuotaHelper.executeWithBackoff(maxRetries = 1, initialDelayMs = 2000L) {
                            requestBitmap("gemini-3.1-flash-lite-image", minimalGenConfig)
                        }
                    } else {
                        Log.w("AiMediaEngine", "Configured image gen failed, retrying with minimal config", primaryEx)
                        try {
                            requestBitmap("gemini-nano-banana-2.1", minimalGenConfig)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (minimalEx: Exception) {
                            if (AiQuotaHelper.isQuotaOrRateLimitError(minimalEx)) {
                                throw AiQuotaHelper.toQuotaException(minimalEx)
                            }
                            Log.w("AiMediaEngine", "Primary model retry failed, trying lite image model", minimalEx)
                            requestBitmap("gemini-3.1-flash-lite-image", minimalGenConfig)
                        }
                    }
                }
            } ?: throw IOException(strings.mediaImageRetryDescError)
        } catch (e: TimeoutCancellationException) {
            Log.e("AiMediaEngine", "Firebase AI image generation timed out", e)
            throw IOException(strings.mediaImageTimeoutRetryError)
        } catch (e: QuotaOrRateLimitException) {
            Log.e("AiMediaEngine", "Firebase AI image generation quota/rate limit exceeded", e)
            throw e
        } catch (e: QuotaExceededException) {
            Log.e("AiMediaEngine", "Firebase AI image generation quota/rate limit exceeded", e)
            throw AiQuotaHelper.toQuotaException(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            throw e
        } catch (e: Exception) {
            if (AiQuotaHelper.isQuotaOrRateLimitError(e)) {
                throw AiQuotaHelper.toQuotaException(e)
            }
            Log.e("AiMediaEngine", "Firebase AI image generation failed", e)
            throw IOException(strings.mediaImageServiceUnavailable)
        }

        val outputDir = File(context.cacheDir, "ai_images").apply { mkdirs() }
        val imageFile = File(outputDir, "ai_img_${System.currentTimeMillis()}.png")
        FileOutputStream(imageFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }

        val localUri = Uri.fromFile(imageFile).toString()
        return GeneratedMediaResult(
            mediaUri = localUri,
            thumbnailUri = localUri,
            mediaType = "image",
            promptUsed = cleanPrompt,
            isSuccess = true,
            usedRealApi = true
        )
    }

    private fun sanitizeQuotaBody(bodyStr: String, httpCode: Int): String {
        val extracted = try {
            val json = JSONObject(bodyStr)
            json.optString("message").takeIf { it.isNotBlank() }
                ?: json.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                ?: json.optString("error").takeIf { it.isNotBlank() }
                ?: bodyStr
        } catch (_: Exception) {
            bodyStr
        }
        val redacted = extracted
            .replace(Regex("AIza[0-9A-Za-z_-]{20,}"), "[KEY]")
            .replace(Regex("Bearer\\s+[0-9A-Za-z._-]+", RegexOption.IGNORE_CASE), "[TOKEN]")
            .trim()
        return if (redacted.isBlank()) "HTTP $httpCode resource exhausted" else "HTTP $httpCode: ${redacted.take(320)}"
    }

    private fun parseApiError(bodyStr: String, fallback: String): String {
        return try {
            val json = JSONObject(bodyStr)
            val raw = json.optString("message").takeIf { it.isNotBlank() }
                ?: json.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                ?: json.optString("error").takeIf { it.isNotBlank() }
                ?: return fallback
            val lower = raw.lowercase()
            val blockedTerms = listOf(
                "api_key", "apikey", "token", "bearer", "secret", "magic hour", "magichour",
                "unauthorized", "credential", "proxy", "function"
            )
            if (blockedTerms.any { lower.contains(it) }) fallback else raw
        } catch (_: Exception) {
            fallback
        }
    }

    private fun extractVideoFrameBitmap(videoFile: File): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(videoFile.absolutePath)
            retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }
    }
}
