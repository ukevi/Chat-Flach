package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.util.Log
import com.example.localization.AppStrings
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Collections

/**
 * Generates real MP4 cinema videos directly through Firebase AI Logic (Firebase.ai):
 * 1. Plans progressive scene keyframes using gemini-3.5-flash-lite.
 * 2. Synthesizes distinct high-detail AI scene keyframes using gemini-nano-banana-2.1 / gemini-3.1-flash-lite-image.
 * 3. Encodes a smooth H.264 MP4 with Ken Burns motion & cross-fades via EglCinemaEncoder (with ByteBuffer fallback).
 */
object FirebaseAiVideoEngine {

    private const val TAG = "FirebaseAiVideoEngine"

    suspend fun generateCinemaVideo(
        context: Context,
        cleanPrompt: String,
        aspectRatio: String,
        resolution: String,
        endSeconds: Double,
        previousPromptContext: String?,
        styleDirective: String? = null,
        nativeAudioEnabled: Boolean = true,
        audioDescription: String? = null,
        referenceImageUri: String? = null,
        strings: AppStrings,
        onStatusUpdate: ((String) -> Unit)? = null,
        onProgressUpdate: ((Float) -> Unit)? = null
    ): GeneratedMediaResult {
        var maxReportedProgress = 0f
        fun reportProgress(target: Float) {
            val clamped = target.coerceIn(0f, 0.99f)
            synchronized(this) {
                if (clamped > maxReportedProgress) {
                    maxReportedProgress = clamped
                    onProgressUpdate?.invoke(clamped)
                }
            }
        }

        reportProgress(0.08f)
        onStatusUpdate?.invoke(strings.mediaPrepVideo)

        val effectivePrompt = buildString {
            if (!previousPromptContext.isNullOrBlank()) {
                append("Continue and modify this visual scene (")
                append(previousPromptContext)
                append(") with the requested update: ")
                append(cleanPrompt)
            } else {
                append(cleanPrompt)
            }
            if (!styleDirective.isNullOrBlank() && !cleanPrompt.contains(styleDirective, ignoreCase = true)) {
                append(". Visual Style: ")
                append(styleDirective.trim())
            }
            if (nativeAudioEnabled && !audioDescription.isNullOrBlank()) {
                append(". Atmospheric Mood / Sound Cue: ")
                append(audioDescription.trim())
            }
        }

        val referenceBitmap = if (!referenceImageUri.isNullOrBlank()) {
            VideoPromptEnhancer.loadDownsampledBitmap(context, referenceImageUri, maxDim = 1024)
        } else {
            null
        }

        try {
            // Step 1: Plan 3 progressive cinematic scene prompts quickly via gemini-3.5-flash-lite
            val scenePrompts = planCinematicShots(effectivePrompt)
            reportProgress(0.18f)
            onStatusUpdate?.invoke(strings.mediaVideoRendering(2))

            // Step 2: Generate AI scene frames via Firebase AI Logic with independent per-attempt timeouts
            val targetRatio = when (aspectRatio) {
                "9:16" -> AspectRatio.PORTRAIT_9x16
                "1:1" -> AspectRatio.SQUARE_1x1
                else -> AspectRatio.LANDSCAPE_16x9
            }
            val targetImageSize = when (resolution.lowercase()) {
                "720p" -> ImageSize.SIZE_1K
                else -> ImageSize.SIZE_2K
            }

            val generatedBitmaps = synthesizeKeyframes(
                scenePrompts = scenePrompts,
                aspectRatio = targetRatio,
                preferredImageSize = targetImageSize,
                referenceBitmap = referenceBitmap,
                strings = strings,
                onStatusUpdate = onStatusUpdate,
                onKeyframeDone = { doneCount, totalCount ->
                    val ratio = doneCount.toFloat() / totalCount.coerceAtLeast(1)
                    reportProgress(0.20f + ratio * 0.42f)
                    onStatusUpdate?.invoke(strings.mediaVideoRendering(3 + doneCount * 3))
                }
            )

            if (generatedBitmaps.isEmpty()) {
                throw IOException(strings.mediaVideoServiceUnavailable)
            }

            reportProgress(0.66f)
            onStatusUpdate?.invoke(strings.mediaVideoRendering(15))

            // Step 3: Encode real MP4 file with smooth Ken Burns camera motion & transitions
            val outputDir = File(context.cacheDir, "ai_videos").apply { mkdirs() }
            val videoFile = File(outputDir, "gemini_omni_${System.currentTimeMillis()}.mp4")
            val thumbFile = File(outputDir, "gemini_omni_thumb_${System.currentTimeMillis()}.jpg")

            val durationSec = endSeconds.toInt().coerceIn(3, 15)
            try {
                withContext(Dispatchers.Default) {
                    encodeCinemaMp4(
                        keyframes = generatedBitmaps,
                        outputFile = videoFile,
                        aspectRatio = aspectRatio,
                        requestedResolution = resolution,
                        durationSeconds = durationSec,
                        onEncodeProgress = { encodeFraction ->
                            reportProgress(0.66f + (encodeFraction.coerceIn(0f, 1f) * 0.31f))
                        }
                    )
                }
            } finally {
                generatedBitmaps.forEach { bmp ->
                    if (!bmp.isRecycled) bmp.recycle()
                }
            }

            if (!videoFile.exists() || videoFile.length() < 1000) {
                throw IOException(strings.mediaVideoIncomplete)
            }

            reportProgress(0.98f)
            val thumbBitmap = extractFirstFrame(videoFile)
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
                interactionId = "firebase-ai-omni:${System.currentTimeMillis()}",
                modelUsed = AiMediaEngine.GEMINI_OMNI_MODEL_ID
            )
        } finally {
            if (referenceBitmap != null && !referenceBitmap.isRecycled) {
                referenceBitmap.recycle()
            }
        }
    }

    private suspend fun planCinematicShots(prompt: String): List<String> {
        val fallback = listOf(
            "Ultra-sharp 4K cinema establishing wide shot, crisp focus, rich atmospheric lighting, high dynamic range: $prompt",
            "Ultra-sharp 4K cinema mid-motion action close-up, crystal clear fine texture details, dramatic lighting: $prompt",
            "Ultra-sharp 4K cinema finale sweep shot, vibrant natural color grading, shallow depth of field: $prompt"
        )

        return try {
            val shotSchema = Schema.obj(
                properties = mapOf(
                    "shot1" to Schema.string(description = "Opening cinematic establishing shot prompt in English with sharp 4K visual detail"),
                    "shot2" to Schema.string(description = "Mid-scene dynamic action shot prompt in English with sharp 4K visual detail"),
                    "shot3" to Schema.string(description = "Closing dramatic cinematic shot prompt in English with sharp 4K visual detail")
                )
            )
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-3.5-flash-lite",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = shotSchema
                    maxOutputTokens = 2048
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.MINIMAL
                    }
                }
            )
            val sb = StringBuilder()
            withTimeout(15_000L) {
                model.generateContentStream(
                    "Break this video concept into 3 cohesive sequential visual shot descriptions for ultra-sharp high-definition cinema keyframes (crisp focus, rich lighting, no blur or text overlays). Keep subject, clothing, and environment strictly consistent across all 3 shots: \"$prompt\""
                ).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
            }
            val responseText = sb.toString().trim()
            if (responseText.isBlank()) return fallback

            val json = JSONObject(responseText)
            listOf(
                json.optString("shot1").takeIf { it.isNotBlank() } ?: fallback[0],
                json.optString("shot2").takeIf { it.isNotBlank() } ?: fallback[1],
                json.optString("shot3").takeIf { it.isNotBlank() } ?: fallback[2]
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (AiQuotaHelper.isBillingOrZeroQuotaError(e)) {
                throw AiQuotaHelper.toQuotaException(e)
            }
            Log.w(TAG, "Storyboard planning fallback used", e)
            fallback
        }
    }

    private suspend fun synthesizeKeyframes(
        scenePrompts: List<String>,
        aspectRatio: AspectRatio,
        preferredImageSize: ImageSize,
        referenceBitmap: Bitmap?,
        strings: AppStrings,
        onStatusUpdate: ((String) -> Unit)? = null,
        onKeyframeDone: (Int, Int) -> Unit
    ): List<Bitmap> = coroutineScope {
        val highResGenConfig = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setAspectRatio(aspectRatio)
                .setImageSize(preferredImageSize)
                .build()
        }
        val ratio1kGenConfig = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setAspectRatio(aspectRatio)
                .setImageSize(ImageSize.SIZE_1K)
                .build()
        }
        val minimalGenConfig = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
        }

        val isArabicUi = strings.secondsUnit.contains("ث") || strings.rateLimitError.contains("تم")

        suspend fun callModelWithTimeout(
            modelName: String,
            config: GenerationConfig,
            scenePrompt: String,
            timeoutMs: Long
        ): Bitmap? {
            return AiQuotaHelper.executeWithBackoff(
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
                withTimeout(timeoutMs) {
                    val model = Firebase.ai.generativeModel(
                        modelName = modelName,
                        generationConfig = config
                    )
                    val response = if (referenceBitmap != null && !referenceBitmap.isRecycled) {
                        model.generateContent(
                            content {
                                image(referenceBitmap)
                                text("Using the uploaded reference image for strict subject, character, and color consistency, generate a crisp cinema frame: $scenePrompt")
                            }
                        )
                    } else {
                        model.generateContent(scenePrompt)
                    }
                    response.candidates.firstOrNull()
                        ?.content?.parts?.filterIsInstance<ImagePart>()
                        ?.firstOrNull()?.image
                }
            }
        }

        suspend fun requestSceneBitmap(scenePrompt: String, primaryTimeoutMs: Long, fallbackTimeoutMs: Long): Bitmap? {
            return try {
                callModelWithTimeout("gemini-nano-banana-2.1", highResGenConfig, scenePrompt, primaryTimeoutMs)
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                Log.w(TAG, "2K primary keyframe timed out after ${primaryTimeoutMs}ms, trying 1K ratio-matched")
                try {
                    callModelWithTimeout("gemini-nano-banana-2.1", ratio1kGenConfig, scenePrompt, fallbackTimeoutMs)
                } catch (e2: CancellationException) {
                    if (e2 !is TimeoutCancellationException) throw e2
                    null
                } catch (e2: Exception) {
                    if (AiQuotaHelper.isBillingOrZeroQuotaError(e2)) throw AiQuotaHelper.toQuotaException(e2)
                    try {
                        callModelWithTimeout("gemini-3.1-flash-lite-image", ratio1kGenConfig, scenePrompt, fallbackTimeoutMs)
                    } catch (e3: CancellationException) {
                        if (e3 !is TimeoutCancellationException) throw e3
                        null
                    }
                }
            } catch (primaryEx: Exception) {
                if (AiQuotaHelper.isBillingOrZeroQuotaError(primaryEx)) {
                    throw AiQuotaHelper.toQuotaException(primaryEx)
                }
                if (AiQuotaHelper.isQuotaOrRateLimitError(primaryEx)) {
                    Log.w(TAG, "Primary keyframe hit rate limit after backoff, trying lite image model once", primaryEx)
                    return try {
                        callModelWithTimeout("gemini-3.1-flash-lite-image", ratio1kGenConfig, scenePrompt, fallbackTimeoutMs)
                    } catch (liteEx: Exception) {
                        if (AiQuotaHelper.isQuotaOrRateLimitError(liteEx)) {
                            throw AiQuotaHelper.toQuotaException(liteEx)
                        }
                        throw AiQuotaHelper.toQuotaException(primaryEx)
                    }
                }
                Log.w(TAG, "Primary 2K keyframe failed, trying 1K ratio-matched on primary/lite", primaryEx)
                try {
                    callModelWithTimeout("gemini-nano-banana-2.1", ratio1kGenConfig, scenePrompt, fallbackTimeoutMs)
                } catch (e2: CancellationException) {
                    if (e2 !is TimeoutCancellationException) throw e2
                    null
                } catch (ratioEx: Exception) {
                    if (AiQuotaHelper.isQuotaOrRateLimitError(ratioEx)) {
                        throw AiQuotaHelper.toQuotaException(ratioEx)
                    }
                    try {
                        callModelWithTimeout("gemini-3.1-flash-lite-image", ratio1kGenConfig, scenePrompt, fallbackTimeoutMs)
                    } catch (e3: CancellationException) {
                        if (e3 !is TimeoutCancellationException) throw e3
                        null
                    } catch (liteRatioEx: Exception) {
                        if (AiQuotaHelper.isQuotaOrRateLimitError(liteRatioEx)) {
                            throw AiQuotaHelper.toQuotaException(liteRatioEx)
                        }
                        try {
                            callModelWithTimeout("gemini-3.1-flash-lite-image", minimalGenConfig, scenePrompt, fallbackTimeoutMs)
                        } catch (e4: CancellationException) {
                            if (e4 !is TimeoutCancellationException) throw e4
                            null
                        }
                    }
                }
            }
        }

        var quotaFailure: QuotaOrRateLimitException? = null
        var lastError: Exception? = null
        val bitmaps = Collections.synchronizedList(mutableListOf<Bitmap>())

        // Request shot 1 first with per-model timeouts so fallback runs cleanly if 2K stalls
        if (scenePrompts.isNotEmpty()) {
            try {
                requestSceneBitmap(
                    scenePrompt = scenePrompts[0],
                    primaryTimeoutMs = 35_000L,
                    fallbackTimeoutMs = 25_000L
                )?.let { bmp ->
                    bitmaps.add(bmp)
                    onKeyframeDone(1, scenePrompts.size)
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                lastError = IOException(strings.mediaImageTimeoutRetryError)
            } catch (e: QuotaOrRateLimitException) {
                quotaFailure = e
            } catch (e: QuotaExceededException) {
                quotaFailure = AiQuotaHelper.toQuotaException(e)
            } catch (e: Exception) {
                if (AiQuotaHelper.isQuotaOrRateLimitError(e)) {
                    quotaFailure = AiQuotaHelper.toQuotaException(e)
                } else {
                    lastError = e
                }
            }
        }

        if (bitmaps.isEmpty()) {
            if (quotaFailure != null) {
                throw quotaFailure!!
            }
            Log.e(TAG, "Primary AI keyframe request failed", lastError)
            throw (lastError as? IOException ?: IOException(strings.mediaVideoServiceUnavailable))
        }

        // Generate shots 2 & 3 sequentially with brief pacing to avoid hammering RPM limits
        if (scenePrompts.size > 1) {
            var completedCount = 1
            withTimeoutOrNull(28_000L) {
                for (scenePrompt in scenePrompts.drop(1)) {
                    delay(450L)
                    try {
                        val bmp = requestSceneBitmap(
                            scenePrompt = scenePrompt,
                            primaryTimeoutMs = 16_000L,
                            fallbackTimeoutMs = 12_000L
                        )
                        if (bmp != null) {
                            bitmaps.add(bmp)
                            completedCount++
                            onKeyframeDone(completedCount, scenePrompts.size)
                        }
                    } catch (e: CancellationException) {
                        if (e !is TimeoutCancellationException) throw e
                    } catch (e: QuotaOrRateLimitException) {
                        Log.w(TAG, "Stopping additional keyframes to avoid hitting rate limit repeatedly: ${e.message}")
                        break
                    } catch (e: QuotaExceededException) {
                        Log.w(TAG, "Stopping additional keyframes after QuotaExceededException: ${e.message}")
                        break
                    } catch (e: Exception) {
                        if (AiQuotaHelper.isQuotaOrRateLimitError(e)) {
                            Log.w(TAG, "Stopping additional keyframes on rate limit: ${e.message}")
                            break
                        }
                        Log.w(TAG, "Secondary keyframe skipped: ${e.message}")
                    }
                }
            }
        }

        bitmaps.toList()
    }

    private fun resolveEncoderDimensions(aspectRatio: String, resolution: String): List<Pair<Int, Int>> {
        return when (aspectRatio) {
            "9:16" -> when (resolution.lowercase()) {
                "720p" -> listOf(720 to 1280, 544 to 960)
                else -> listOf(1080 to 1920, 720 to 1280, 544 to 960)
            }
            "1:1" -> when (resolution.lowercase()) {
                "720p" -> listOf(720 to 720, 544 to 544)
                else -> listOf(1088 to 1088, 720 to 720, 544 to 544)
            }
            else -> when (resolution.lowercase()) {
                "720p" -> listOf(1280 to 720, 960 to 544)
                else -> listOf(1920 to 1080, 1280 to 720, 960 to 544)
            }
        }
    }

    private suspend fun encodeCinemaMp4(
        keyframes: List<Bitmap>,
        outputFile: File,
        aspectRatio: String,
        requestedResolution: String,
        durationSeconds: Int,
        onEncodeProgress: (Float) -> Unit
    ) {
        val candidates = resolveEncoderDimensions(aspectRatio, requestedResolution)
        var lastException: Exception? = null

        // Primary path: High-precision GPU/EGL InputSurface encoding @ 24fps
        for ((width, height) in candidates) {
            try {
                EglCinemaEncoder.encode(
                    keyframes = keyframes,
                    outputFile = outputFile,
                    width = width,
                    height = height,
                    durationSeconds = durationSeconds,
                    fps = 24,
                    onProgress = onEncodeProgress
                )
                if (outputFile.exists() && outputFile.length() > 1000) {
                    return
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                Log.w(TAG, "EGL surface encoder timed out at ${width}x${height}", e)
                lastException = e
                if (outputFile.exists()) outputFile.delete()
            } catch (e: Exception) {
                Log.w(TAG, "EGL surface encoder failed at ${width}x${height}, trying next", e)
                lastException = e
                if (outputFile.exists()) outputFile.delete()
            }
        }

        // Secondary fallback path: ByteBuffer YUV software encoder
        for ((index, dims) in candidates.withIndex()) {
            val (width, height) = dims
            try {
                val allowFastDowngrade = index < candidates.lastIndex
                encodeWithDimension(
                    keyframes = keyframes,
                    outputFile = outputFile,
                    width = width,
                    height = height,
                    durationSeconds = durationSeconds,
                    maxDurationMs = if (allowFastDowngrade) 28_000L else 48_000L,
                    onEncodeProgress = onEncodeProgress
                )
                return
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "ByteBuffer encoder failed at ${width}x${height}, trying fallback", e)
                lastException = e
                if (outputFile.exists()) outputFile.delete()
            }
        }

        throw IOException("Video encoding failed", lastException)
    }

    private suspend fun encodeWithDimension(
        keyframes: List<Bitmap>,
        outputFile: File,
        width: Int,
        height: Int,
        durationSeconds: Int,
        maxDurationMs: Long,
        onEncodeProgress: (Float) -> Unit
    ) {
        val fps = 16
        val totalFrames = (durationSeconds * fps).coerceAtLeast(fps * 3)
        val bitRate = when {
            width * height >= 1920 * 1080 -> 8_500_000
            width * height >= 1280 * 720 -> 5_000_000
            else -> 2_600_000
        }

        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
            setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var muxerStarted = false
        var trackIndex = -1

        val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(frameBitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val argbPixels = IntArray(width * height)
        val yRow = ByteArray(width)
        val uvWidth = width shr 1
        val uRow = ByteArray(uvWidth)
        val vRow = ByteArray(uvWidth)
        val yuvByteSize = (width * height * 3) / 2
        val bufferInfo = MediaCodec.BufferInfo()
        val encodeStartMs = System.currentTimeMillis()
        var eosSent = false

        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            fun drainEncoder(endOfStream: Boolean) {
                var tryAgainStreak = 0
                while (true) {
                    val outIdx = codec.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                            tryAgainStreak++
                            if (tryAgainStreak >= 40) break
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            tryAgainStreak = 0
                            if (!muxerStarted) {
                                trackIndex = muxer.addTrack(codec.outputFormat)
                                muxer.start()
                                muxerStarted = true
                            }
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED -> {
                            tryAgainStreak = 0
                        }
                        outIdx >= 0 -> {
                            tryAgainStreak = 0
                            val encodedData = codec.getOutputBuffer(outIdx)
                            if (encodedData != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0) {
                                if (!muxerStarted) {
                                    trackIndex = muxer.addTrack(codec.outputFormat)
                                    muxer.start()
                                    muxerStarted = true
                                }
                                encodedData.position(bufferInfo.offset)
                                encodedData.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                            }
                            codec.releaseOutputBuffer(outIdx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                break
                            }
                        }
                    }
                }
            }

            suspend fun dequeueInputIndexWithDrain(): Int {
                repeat(250) {
                    currentCoroutineContext().ensureActive()
                    val idx = codec.dequeueInputBuffer(10_000L)
                    if (idx >= 0) return idx
                    drainEncoder(endOfStream = false)
                    yield()
                }
                return -1
            }

            val sceneCount = keyframes.size
            val framesPerScene = totalFrames.toFloat() / sceneCount.toFloat()
            val crossFadeFrames = (fps * 0.6f).toInt().coerceAtLeast(3)

            for (frameIdx in 0 until totalFrames) {
                currentCoroutineContext().ensureActive()
                val elapsedMs = System.currentTimeMillis() - encodeStartMs
                if (elapsedMs > maxDurationMs) {
                    throw IOException("Encoder exceeded speed guard at ${width}x${height}")
                }
                // Fail fast at frame 12 if software encoder cannot finish within budget
                if (frameIdx == 12 && maxDurationMs <= 25_000L) {
                    val projectedTotalMs = (elapsedMs * totalFrames) / 12L
                    if (projectedTotalMs > 24_000L) {
                        throw IOException("Projected encode time ${projectedTotalMs}ms too slow at ${width}x${height}")
                    }
                }

                val sceneFloat = frameIdx / framesPerScene
                val sceneIdx = sceneFloat.toInt().coerceIn(0, sceneCount - 1)
                val localProgress = (sceneFloat - sceneIdx).coerceIn(0f, 1f)
                val currentBmp = keyframes[sceneIdx]

                canvas.drawColor(android.graphics.Color.BLACK)
                paint.alpha = 255
                drawKenBurnsFrame(canvas, currentBmp, width, height, sceneIdx, localProgress, paint)

                // Smooth crossfade to next keyframe near end of scene
                if (sceneIdx + 1 < sceneCount) {
                    val sceneFramePos = frameIdx - (sceneIdx * framesPerScene)
                    val remainingInScene = framesPerScene - sceneFramePos
                    if (remainingInScene <= crossFadeFrames) {
                        val fadeAlpha = ((1f - (remainingInScene / crossFadeFrames)) * 255f).toInt().coerceIn(0, 255)
                        paint.alpha = fadeAlpha
                        drawKenBurnsFrame(canvas, keyframes[sceneIdx + 1], width, height, sceneIdx + 1, 0f, paint)
                    }
                }

                frameBitmap.getPixels(argbPixels, 0, width, 0, 0, width, height)

                val inIdx = dequeueInputIndexWithDrain()
                if (inIdx < 0) {
                    throw IOException("Encoder input buffer stalled at frame $frameIdx (${width}x${height})")
                }
                val ptsUs = frameIdx * 1_000_000L / fps
                val inputImage = try {
                    codec.getInputImage(inIdx)
                } catch (_: Exception) {
                    null
                }
                if (inputImage != null) {
                    writeArgbToImageYuv(argbPixels, width, height, inputImage, yRow, uRow, vRow)
                    inputImage.close()
                    codec.queueInputBuffer(inIdx, 0, yuvByteSize, ptsUs, 0)
                } else {
                    val inBuf = codec.getInputBuffer(inIdx)
                    if (inBuf != null) {
                        val written = writeArgbToYuvBuffer(argbPixels, width, height, codec.inputFormat, inBuf)
                        codec.queueInputBuffer(inIdx, 0, written, ptsUs, 0)
                    } else {
                        throw IOException("Missing encoder input buffer at frame $frameIdx")
                    }
                }
                drainEncoder(endOfStream = false)

                if (frameIdx % 6 == 0 || frameIdx == totalFrames - 1) {
                    onEncodeProgress((frameIdx + 1).toFloat() / totalFrames.toFloat())
                    yield()
                }
            }

            // Pump input queue cleanly to send EOS
            val eosIdx = dequeueInputIndexWithDrain()
            if (eosIdx >= 0) {
                val endPtsUs = totalFrames * 1_000_000L / fps
                codec.queueInputBuffer(eosIdx, 0, 0, endPtsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                eosSent = true
            }
            drainEncoder(endOfStream = true)
            if (!muxerStarted || !eosSent) {
                throw IOException("Encoder did not flush video track at ${width}x${height}")
            }
        } finally {
            if (!frameBitmap.isRecycled) frameBitmap.recycle()
            try {
                codec.stop()
            } catch (_: Exception) {}
            try {
                codec.release()
            } catch (_: Exception) {}
            try {
                if (muxerStarted) muxer.stop()
            } catch (_: Exception) {}
            try {
                muxer.release()
            } catch (_: Exception) {}
        }
    }

    private fun drawKenBurnsFrame(
        canvas: Canvas,
        bitmap: Bitmap,
        targetW: Int,
        targetH: Int,
        sceneIndex: Int,
        progress: Float,
        paint: Paint
    ) {
        val bw = bitmap.width.toFloat().coerceAtLeast(1f)
        val bh = bitmap.height.toFloat().coerceAtLeast(1f)
        val baseScale = maxOf(targetW / bw, targetH / bh)

        val zoom = when (sceneIndex % 3) {
            0 -> 1.04f + (0.10f * progress)
            1 -> 1.14f - (0.10f * progress)
            else -> 1.05f + (0.09f * progress)
        }
        val panXFraction = when (sceneIndex % 3) {
            0 -> (progress - 0.5f) * 0.04f
            1 -> (0.5f - progress) * 0.04f
            else -> 0f
        }
        val panYFraction = if (sceneIndex % 2 == 0) (progress - 0.5f) * 0.025f else (0.5f - progress) * 0.025f

        val scale = baseScale * zoom
        val scaledW = bw * scale
        val scaledH = bh * scale
        val dx = (targetW - scaledW) * 0.5f + (targetW * panXFraction)
        val dy = (targetH - scaledH) * 0.5f + (targetH * panYFraction)

        val dstRect = RectF(dx, dy, dx + scaledW, dy + scaledH)
        val srcRect = Rect(0, 0, bitmap.width, bitmap.height)
        canvas.drawBitmap(bitmap, srcRect, dstRect, paint)
    }

    private fun writeArgbToImageYuv(
        argb: IntArray,
        width: Int,
        height: Int,
        image: android.media.Image,
        yRow: ByteArray,
        uRow: ByteArray,
        vRow: ByteArray
    ) {
        val planes = image.planes
        val yBuf = planes[0].buffer
        val uBuf = planes[1].buffer
        val vBuf = planes[2].buffer

        val yRowStride = planes[0].rowStride
        val yPixelStride = planes[0].pixelStride
        val uRowStride = planes[1].rowStride
        val uPixelStride = planes[1].pixelStride
        val vRowStride = planes[2].rowStride
        val vPixelStride = planes[2].pixelStride
        val uvWidth = width shr 1

        for (y in 0 until height) {
            val rowOffset = y * width
            val yBase = y * yRowStride
            if (yBase >= yBuf.capacity()) break
            if (yPixelStride == 1 && yBase + width <= yBuf.capacity()) {
                for (x in 0 until width) {
                    val p = argb[rowOffset + x]
                    val r = (p shr 16) and 0xFF
                    val g = (p shr 8) and 0xFF
                    val b = p and 0xFF
                    yRow[x] = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255).toByte()
                }
                yBuf.position(yBase)
                yBuf.put(yRow, 0, width)
            } else {
                for (x in 0 until width) {
                    val idx = yBase + x * yPixelStride
                    if (idx >= yBuf.capacity()) break
                    val p = argb[rowOffset + x]
                    val r = (p shr 16) and 0xFF
                    val g = (p shr 8) and 0xFF
                    val b = p and 0xFF
                    val yVal = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255)
                    yBuf.put(idx, yVal.toByte())
                }
            }

            if ((y and 1) == 0) {
                val uvY = y shr 1
                val uBase = uvY * uRowStride
                val vBase = uvY * vRowStride
                if (uBase >= uBuf.capacity() || vBase >= vBuf.capacity()) continue
                if (uPixelStride == 1 && vPixelStride == 1 && uBase + uvWidth <= uBuf.capacity() && vBase + uvWidth <= vBuf.capacity()) {
                    for (uvX in 0 until uvWidth) {
                        val p = argb[rowOffset + (uvX shl 1)]
                        val r = (p shr 16) and 0xFF
                        val g = (p shr 8) and 0xFF
                        val b = p and 0xFF
                        uRow[uvX] = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                        vRow[uvX] = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                    }
                    uBuf.position(uBase)
                    uBuf.put(uRow, 0, uvWidth)
                    vBuf.position(vBase)
                    vBuf.put(vRow, 0, uvWidth)
                } else {
                    for (uvX in 0 until uvWidth) {
                        val uIdx = uBase + uvX * uPixelStride
                        val vIdx = vBase + uvX * vPixelStride
                        if (uIdx >= uBuf.capacity() || vIdx >= vBuf.capacity()) break
                        val p = argb[rowOffset + (uvX shl 1)]
                        val r = (p shr 16) and 0xFF
                        val g = (p shr 8) and 0xFF
                        val b = p and 0xFF
                        val uVal = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255)
                        val vVal = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255)
                        uBuf.put(uIdx, uVal.toByte())
                        vBuf.put(vIdx, vVal.toByte())
                    }
                }
            }
        }
    }

    private fun writeArgbToYuvBuffer(
        argb: IntArray,
        width: Int,
        height: Int,
        inputFormat: MediaFormat?,
        buffer: java.nio.ByteBuffer
    ): Int {
        buffer.clear()
        val colorFormat = try {
            inputFormat?.getInteger(MediaFormat.KEY_COLOR_FORMAT) ?: MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
        } catch (_: Exception) {
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
        }
        val isPlanar = colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
        val ySize = width * height
        val totalNeeded = ySize + (ySize / 2)
        if (buffer.capacity() < totalNeeded) return 0

        val yOut = ByteArray(width)
        for (y in 0 until height) {
            val rowOffset = y * width
            for (x in 0 until width) {
                val p = argb[rowOffset + x]
                val r = (p shr 16) and 0xFF
                val g = (p shr 8) and 0xFF
                val b = p and 0xFF
                yOut[x] = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255).toByte()
            }
            buffer.put(yOut)
        }

        if (isPlanar) {
            val halfW = width / 2
            val uRow = ByteArray(halfW)
            for (y in 0 until height step 2) {
                val rowOffset = y * width
                for (x in 0 until width step 2) {
                    val p = argb[rowOffset + x]
                    val r = (p shr 16) and 0xFF
                    val g = (p shr 8) and 0xFF
                    val b = p and 0xFF
                    uRow[x shr 1] = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                }
                buffer.put(uRow)
            }
            val vRow = ByteArray(halfW)
            for (y in 0 until height step 2) {
                val rowOffset = y * width
                for (x in 0 until width step 2) {
                    val p = argb[rowOffset + x]
                    val r = (p shr 16) and 0xFF
                    val g = (p shr 8) and 0xFF
                    val b = p and 0xFF
                    vRow[x shr 1] = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                }
                buffer.put(vRow)
            }
        } else {
            val uvOut = ByteArray(width)
            for (y in 0 until height step 2) {
                val rowOffset = y * width
                var uvIdx = 0
                for (x in 0 until width step 2) {
                    val p = argb[rowOffset + x]
                    val r = (p shr 16) and 0xFF
                    val g = (p shr 8) and 0xFF
                    val b = p and 0xFF
                    uvOut[uvIdx++] = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                    uvOut[uvIdx++] = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                }
                buffer.put(uvOut)
            }
        }
        return totalNeeded
    }

    private fun extractFirstFrame(videoFile: File): Bitmap? {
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
