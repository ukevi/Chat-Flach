package com.example.util

import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.opengl.GLUtils
import android.util.Log
import android.view.Surface
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.Executors

/**
 * Hardware/OpenGL ES 2.0 Surface-backed H.264 MP4 encoder.
 * Renders high-precision Ken Burns motion and smooth cubic crossfades directly onto
 * MediaCodec's InputSurface via EGL14 + EGLExt.eglPresentationTimeANDROID.
 */
internal object EglCinemaEncoder {

    private const val TAG = "EglCinemaEncoder"
    private const val EGL_RECORDABLE_ANDROID = 0x3142

    private const val VERTEX_SHADER = """
        attribute vec2 aPos;
        attribute vec2 aTex;
        uniform float uCropX;
        uniform float uCropY;
        uniform float uZoom;
        uniform float uPanX;
        uniform float uPanY;
        varying vec2 vTex;
        void main() {
            gl_Position = vec4(aPos, 0.0, 1.0);
            vec2 centered = aTex - vec2(0.5, 0.5);
            vec2 scaled = centered * vec2(uCropX / uZoom, uCropY / uZoom);
            vTex = clamp(vec2(0.5 + uPanX, 0.5 + uPanY) + scaled, 0.0, 1.0);
        }
    """

    private const val FRAGMENT_SHADER = """
        #ifdef GL_FRAGMENT_PRECISION_HIGH
        precision highp float;
        #else
        precision mediump float;
        #endif
        varying vec2 vTex;
        uniform sampler2D uTexture;
        uniform float uAlpha;
        void main() {
            vec4 c = texture2D(uTexture, vTex);
            gl_FragColor = vec4(c.rgb, c.a * uAlpha);
        }
    """

    private val QUAD_VERTICES = floatArrayOf(
        // x, y, s, t  (GLUtils.texImage2D puts bitmap top at t=0, bottom at t=1)
        -1f, -1f, 0f, 1f,
         1f, -1f, 1f, 1f,
        -1f,  1f, 0f, 0f,
         1f,  1f, 1f, 0f
    )

    suspend fun encode(
        keyframes: List<Bitmap>,
        outputFile: File,
        width: Int,
        height: Int,
        durationSeconds: Int,
        fps: Int = 24,
        onProgress: (Float) -> Unit
    ) {
        if (keyframes.isEmpty()) throw IOException("No keyframes to encode")

        val singleThreadDispatcher = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "EglCinemaEncoderThread")
        }.asCoroutineDispatcher()

        try {
            withTimeout(45_000L) {
                withContext(singleThreadDispatcher) {
                    encodeOnBoundThread(
                        keyframes = keyframes,
                        outputFile = outputFile,
                        width = width,
                        height = height,
                        durationSeconds = durationSeconds,
                        fps = fps,
                        onProgress = onProgress
                    )
                }
            }
        } finally {
            singleThreadDispatcher.close()
        }
    }

    private fun configureEncoderWithQualityFallback(
        width: Int,
        height: Int,
        fps: Int,
        bitRate: Int
    ): MediaCodec {
        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        val highQualityFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            setInteger(MediaFormat.KEY_PROFILE, MediaCodecInfo.CodecProfileLevel.AVCProfileHigh)
            setInteger(MediaFormat.KEY_LEVEL, MediaCodecInfo.CodecProfileLevel.AVCLevel41)
        }
        try {
            encoder.configure(highQualityFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            return encoder
        } catch (_: Exception) {
            encoder.reset()
        }

        val standardFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        encoder.configure(standardFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        return encoder
    }

    private fun smoothStep(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }

    private suspend fun encodeOnBoundThread(
        keyframes: List<Bitmap>,
        outputFile: File,
        width: Int,
        height: Int,
        durationSeconds: Int,
        fps: Int,
        onProgress: (Float) -> Unit
    ) {
        val totalFrames = (durationSeconds * fps).coerceAtLeast(fps * 3)
        val bitRate = when {
            width * height >= 1920 * 1080 -> 10_000_000
            width * height >= 1280 * 720 -> 6_000_000
            else -> 3_200_000
        }

        var codec: MediaCodec? = null
        var inputSurface: Surface? = null
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var trackIndex = -1
        var packetsWritten = 0

        var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
        val textureIds = IntArray(keyframes.size)
        var glProgram = 0

        try {
            val encoder = configureEncoderWithQualityFallback(width, height, fps, bitRate)
            codec = encoder
            val surface = encoder.createInputSurface()
            inputSurface = surface
            encoder.start()

            val videoMuxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            muxer = videoMuxer

            // Initialize EGL14
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (eglDisplay === EGL14.EGL_NO_DISPLAY) {
                throw IOException("Unable to acquire EGL display")
            }
            val version = IntArray(2)
            if (!EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) {
                throw IOException("Unable to initialize EGL14")
            }

            val attribList = intArrayOf(
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL_RECORDABLE_ANDROID, 1,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            if (!EGL14.eglChooseConfig(eglDisplay, attribList, 0, configs, 0, 1, numConfigs, 0) || numConfigs[0] <= 0) {
                throw IOException("No RGB888+recordable EGLConfig found")
            }
            val eglConfig = configs[0] ?: throw IOException("Null EGLConfig")

            val contextAttribs = intArrayOf(
                EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
                EGL14.EGL_NONE
            )
            eglContext = EGL14.eglCreateContext(eglDisplay, eglConfig, EGL14.EGL_NO_CONTEXT, contextAttribs, 0)
            if (eglContext === EGL14.EGL_NO_CONTEXT) {
                throw IOException("Failed to create EGLContext")
            }

            val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
            eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, eglConfig, surface, surfaceAttribs, 0)
            if (eglSurface === EGL14.EGL_NO_SURFACE) {
                throw IOException("Failed to create EGLSurface")
            }
            if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                throw IOException("eglMakeCurrent failed")
            }

            // Build GLES2 program
            glProgram = buildProgram(VERTEX_SHADER, FRAGMENT_SHADER)
            val aPosLoc = GLES20.glGetAttribLocation(glProgram, "aPos")
            val aTexLoc = GLES20.glGetAttribLocation(glProgram, "aTex")
            val uCropXLoc = GLES20.glGetUniformLocation(glProgram, "uCropX")
            val uCropYLoc = GLES20.glGetUniformLocation(glProgram, "uCropY")
            val uZoomLoc = GLES20.glGetUniformLocation(glProgram, "uZoom")
            val uPanXLoc = GLES20.glGetUniformLocation(glProgram, "uPanX")
            val uPanYLoc = GLES20.glGetUniformLocation(glProgram, "uPanY")
            val uAlphaLoc = GLES20.glGetUniformLocation(glProgram, "uAlpha")
            val uTextureLoc = GLES20.glGetUniformLocation(glProgram, "uTexture")

            val vertexBuf: FloatBuffer = ByteBuffer.allocateDirect(QUAD_VERTICES.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .apply {
                    put(QUAD_VERTICES)
                    position(0)
                }

            // Upload keyframe textures once at native high resolution
            GLES20.glGenTextures(keyframes.size, textureIds, 0)
            for (i in keyframes.indices) {
                val bmp = keyframes[i]
                val uploadBmp = if (bmp.config == Bitmap.Config.ARGB_8888) {
                    bmp
                } else {
                    bmp.copy(Bitmap.Config.ARGB_8888, false)
                }
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureIds[i])
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, uploadBmp, 0)
                if (uploadBmp !== bmp) uploadBmp.recycle()
            }

            GLES20.glViewport(0, 0, width, height)
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            GLES20.glUseProgram(glProgram)
            GLES20.glUniform1i(uTextureLoc, 0)

            vertexBuf.position(0)
            GLES20.glEnableVertexAttribArray(aPosLoc)
            GLES20.glVertexAttribPointer(aPosLoc, 2, GLES20.GL_FLOAT, false, 16, vertexBuf)
            vertexBuf.position(2)
            GLES20.glEnableVertexAttribArray(aTexLoc)
            GLES20.glVertexAttribPointer(aTexLoc, 2, GLES20.GL_FLOAT, false, 16, vertexBuf)

            val bufferInfo = MediaCodec.BufferInfo()
            val viewAspect = width.toFloat() / height.toFloat().coerceAtLeast(1f)

            fun drainEncoder(endOfStream: Boolean) {
                var emptyTries = 0
                while (true) {
                    val outIdx = encoder.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                            emptyTries++
                            if (emptyTries >= 350) break
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            emptyTries = 0
                            if (!muxerStarted) {
                                trackIndex = videoMuxer.addTrack(encoder.outputFormat)
                                videoMuxer.start()
                                muxerStarted = true
                            }
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED -> {
                            emptyTries = 0
                        }
                        outIdx >= 0 -> {
                            emptyTries = 0
                            val outBuf = encoder.getOutputBuffer(outIdx)
                            if (outBuf != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0) {
                                if (!muxerStarted) {
                                    trackIndex = videoMuxer.addTrack(encoder.outputFormat)
                                    videoMuxer.start()
                                    muxerStarted = true
                                }
                                outBuf.position(bufferInfo.offset)
                                outBuf.limit(bufferInfo.offset + bufferInfo.size)
                                videoMuxer.writeSampleData(trackIndex, outBuf, bufferInfo)
                                packetsWritten++
                            }
                            encoder.releaseOutputBuffer(outIdx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                break
                            }
                        }
                    }
                }
            }

            fun drawSceneTexture(sceneIndex: Int, rawProgress: Float, alpha: Float) {
                val bmp = keyframes[sceneIndex]
                val progress = smoothStep(rawProgress)
                val bmpAspect = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
                val cropX = if (bmpAspect > viewAspect) viewAspect / bmpAspect else 1f
                val cropY = if (bmpAspect > viewAspect) 1f else bmpAspect / viewAspect

                val zoom = when (sceneIndex % 3) {
                    0 -> 1.02f + 0.08f * progress
                    1 -> 1.10f - 0.08f * progress
                    else -> 1.02f + 0.07f * progress
                }
                val rawPanX = when (sceneIndex % 3) {
                    0 -> (progress - 0.5f) * 0.04f
                    1 -> (0.5f - progress) * 0.04f
                    else -> (progress - 0.5f) * 0.025f
                }
                val rawPanY = if (sceneIndex % 2 == 0) {
                    (progress - 0.5f) * 0.02f
                } else {
                    (0.5f - progress) * 0.02f
                }

                val maxPanX = (0.5f - (0.5f * cropX / zoom)).coerceAtLeast(0f)
                val maxPanY = (0.5f - (0.5f * cropY / zoom)).coerceAtLeast(0f)
                val safePanX = rawPanX.coerceIn(-maxPanX, maxPanX)
                val safePanY = rawPanY.coerceIn(-maxPanY, maxPanY)

                GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureIds[sceneIndex])
                GLES20.glUniform1f(uCropXLoc, cropX)
                GLES20.glUniform1f(uCropYLoc, cropY)
                GLES20.glUniform1f(uZoomLoc, zoom)
                GLES20.glUniform1f(uPanXLoc, safePanX)
                GLES20.glUniform1f(uPanYLoc, safePanY)
                GLES20.glUniform1f(uAlphaLoc, alpha)
                GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
            }

            val sceneCount = keyframes.size
            val framesPerScene = totalFrames.toFloat() / sceneCount.toFloat()
            val crossFadeFrames = (fps * 0.75f).toInt().coerceAtLeast(6)

            for (frameIdx in 0 until totalFrames) {
                currentCoroutineContext().ensureActive()

                val sceneFloat = frameIdx / framesPerScene
                val sceneIdx = sceneFloat.toInt().coerceIn(0, sceneCount - 1)
                val localProgress = (sceneFloat - sceneIdx).coerceIn(0f, 1f)

                GLES20.glClearColor(0f, 0f, 0f, 1f)
                GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

                drawSceneTexture(sceneIdx, localProgress, 1f)

                if (sceneIdx + 1 < sceneCount) {
                    val sceneFramePos = frameIdx - (sceneIdx * framesPerScene)
                    val remainingInScene = framesPerScene - sceneFramePos
                    if (remainingInScene <= crossFadeFrames) {
                        val fadeRatio = (1f - (remainingInScene / crossFadeFrames)).coerceIn(0f, 1f)
                        val fadeAlpha = smoothStep(fadeRatio)
                        drawSceneTexture(sceneIdx + 1, fadeRatio * 0.06f, fadeAlpha)
                    }
                }

                val ptsNs = frameIdx * 1_000_000_000L / fps
                EGLExt.eglPresentationTimeANDROID(eglDisplay, eglSurface, ptsNs)
                EGL14.eglSwapBuffers(eglDisplay, eglSurface)
                drainEncoder(endOfStream = false)

                if (frameIdx % 8 == 0 || frameIdx == totalFrames - 1) {
                    onProgress((frameIdx + 1).toFloat() / totalFrames.toFloat())
                    yield()
                }
            }

            encoder.signalEndOfInputStream()
            drainEncoder(endOfStream = true)

            if (!muxerStarted || packetsWritten <= 0) {
                throw IOException("EGL encoder wrote 0 video samples at ${width}x${height}")
            }
            Log.d(TAG, "EGL surface encoded $totalFrames frames @ ${fps}fps (${width}x${height}, $packetsWritten packets)")
        } finally {
            try {
                if (eglDisplay !== EGL14.EGL_NO_DISPLAY) {
                    EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                    if (textureIds.any { it != 0 }) {
                        GLES20.glDeleteTextures(textureIds.size, textureIds, 0)
                    }
                    if (glProgram != 0) {
                        GLES20.glDeleteProgram(glProgram)
                    }
                    if (eglSurface !== EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(eglDisplay, eglSurface)
                    if (eglContext !== EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(eglDisplay, eglContext)
                    EGL14.eglTerminate(eglDisplay)
                }
            } catch (_: Exception) {}
            try { codec?.stop() } catch (_: Exception) {}
            try { codec?.release() } catch (_: Exception) {}
            try { inputSurface?.release() } catch (_: Exception) {}
            try { if (muxerStarted) muxer?.stop() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
        }
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        if (shader == 0) throw IOException("glCreateShader failed")
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            val info = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)
            throw IOException("Shader compile failed: $info")
        }
        return shader
    }

    private fun buildProgram(vsSource: String, fsSource: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSource)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSource)
        val program = GLES20.glCreateProgram()
        if (program == 0) throw IOException("glCreateProgram failed")
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        val linked = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linked, 0)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        if (linked[0] == 0) {
            val info = GLES20.glGetProgramInfoLog(program)
            GLES20.glDeleteProgram(program)
            throw IOException("Program link failed: $info")
        }
        return program
    }
}
