package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.localization.LocalAppStrings
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

private fun applyAspectFitTransform(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int
) {
    val viewWidth = textureView.width.toFloat()
    val viewHeight = textureView.height.toFloat()
    if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
    val viewRatio = viewWidth / viewHeight

    val scaleX: Float
    val scaleY: Float
    if (videoRatio > viewRatio) {
        scaleX = 1f
        scaleY = viewRatio / videoRatio
    } else {
        scaleX = videoRatio / viewRatio
        scaleY = 1f
    }

    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}

/**
 * TextureView + MediaPlayer renderer so MP4 videos render reliably inside Dialogs and scrollable layouts.
 */
@Composable
fun NativeVideoPlayerView(
    videoUri: String,
    thumbnailUri: String? = null,
    title: String? = null,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    showControls: Boolean = true,
    onFullscreenClick: (() -> Unit)? = null
) {
    key(videoUri) {
        val strings = LocalAppStrings.current
        var isPlaying by remember { mutableStateOf(autoPlay) }
        var isPrepared by remember { mutableStateOf(false) }
        var hasError by remember { mutableStateOf(false) }
        var isMuted by remember { mutableStateOf(false) }
        var isLooping by remember { mutableStateOf(true) }
        var currentPositionMs by remember { mutableIntStateOf(0) }
        var durationMs by remember { mutableIntStateOf(5000) }
        var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
        var activeSurfaceRef by remember { mutableStateOf<Surface?>(null) }

        val isLocalFile = videoUri.startsWith("file://") || videoUri.startsWith("/")
        val localPath = if (videoUri.startsWith("file://")) videoUri.removePrefix("file://") else videoUri
        val fileValid = remember(videoUri) {
            if (isLocalFile) {
                val f = File(localPath)
                f.exists() && f.length() > 500
            } else {
                videoUri.isNotBlank()
            }
        }

        LaunchedEffect(isPlaying, isPrepared, hasError) {
            while (isPlaying && isPrepared && !hasError) {
                mediaPlayerRef?.let { mp ->
                    try {
                        if (mp.isPlaying) {
                            val pos = mp.currentPosition
                            val dur = mp.duration
                            if (dur > 0) durationMs = dur
                            if (pos >= 0) currentPositionMs = pos
                        }
                    } catch (_: Exception) {}
                }
                delay(150)
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0A0A12),
            border = BorderStroke(1.dp, Color(0xFFEA4335).copy(alpha = 0.35f)),
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .testTag("native_video_player_view")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        val mp = mediaPlayerRef
                        if (showControls && isPrepared && mp != null) {
                            try {
                                if (isPlaying) {
                                    mp.pause()
                                    isPlaying = false
                                } else {
                                    mp.start()
                                    isPlaying = true
                                }
                            } catch (_: Exception) {}
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (fileValid && !hasError) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            val textureView = TextureView(ctx).apply {
                                layoutParams = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }

                            var videoW = 0
                            var videoH = 0

                            fun startWithSurface(surfaceTexture: SurfaceTexture) {
                                try {
                                    mediaPlayerRef?.release()
                                } catch (_: Exception) {}
                                try {
                                    activeSurfaceRef?.release()
                                } catch (_: Exception) {}

                                val surface = Surface(surfaceTexture)
                                activeSurfaceRef = surface

                                val mp = MediaPlayer()
                                mediaPlayerRef = mp
                                try {
                                    if (isLocalFile) {
                                        mp.setDataSource(localPath)
                                    } else {
                                        mp.setDataSource(ctx, Uri.parse(videoUri))
                                    }
                                    mp.setSurface(surface)
                                    mp.isLooping = isLooping
                                    mp.setOnCompletionListener {
                                        if (!isLooping) {
                                            isPlaying = false
                                        }
                                    }
                                    mp.setOnVideoSizeChangedListener { _, w, h ->
                                        videoW = w
                                        videoH = h
                                        applyAspectFitTransform(textureView, w, h)
                                    }
                                    mp.setOnPreparedListener { preparedMp ->
                                        isPrepared = true
                                        durationMs = if (preparedMp.duration > 0) preparedMp.duration else 5000
                                        if (videoW > 0 && videoH > 0) {
                                            applyAspectFitTransform(textureView, videoW, videoH)
                                        }
                                        if (isMuted) preparedMp.setVolume(0f, 0f) else preparedMp.setVolume(1f, 1f)
                                        if (autoPlay) {
                                            preparedMp.start()
                                            isPlaying = true
                                        }
                                    }
                                    mp.setOnErrorListener { _, _, _ ->
                                        hasError = true
                                        isPrepared = false
                                        true
                                    }
                                    mp.prepareAsync()
                                } catch (_: Exception) {
                                    hasError = true
                                    isPrepared = false
                                }
                            }

                            textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                                    startWithSurface(st)
                                }

                                override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                                    if (videoW > 0 && videoH > 0) {
                                        applyAspectFitTransform(textureView, videoW, videoH)
                                    }
                                }

                                override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                    try {
                                        mediaPlayerRef?.stop()
                                    } catch (_: Exception) {}
                                    try {
                                        mediaPlayerRef?.release()
                                    } catch (_: Exception) {}
                                    mediaPlayerRef = null
                                    try {
                                        activeSurfaceRef?.release()
                                    } catch (_: Exception) {}
                                    activeSurfaceRef = null
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                            }

                            textureView
                        }
                    )
                }

                if (!isPrepared && !hasError && fileValid) {
                    if (!thumbnailUri.isNullOrBlank()) {
                        AsyncImage(
                            model = thumbnailUri,
                            contentDescription = strings.videoPreviewDesc,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    CircularProgressIndicator(
                        color = Color(0xFFEA4335),
                        modifier = Modifier.size(36.dp)
                    )
                }

                if (!fileValid || hasError) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = strings.videoPlayError,
                            tint = Color(0xFFFF8A80),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.videoPlayError,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (isPrepared && !isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f))
                            .clickable {
                                try {
                                    mediaPlayerRef?.start()
                                    isPlaying = true
                                } catch (_: Exception) {}
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = strings.play,
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                if (!title.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFEA4335)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "AI",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                if (showControls && isPrepared) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(Color.Black.copy(alpha = 0.75f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        val progress = if (durationMs > 0) {
                            (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        Slider(
                            value = progress,
                            onValueChange = { newProg ->
                                val seekToMs = (newProg * durationMs).toInt()
                                currentPositionMs = seekToMs
                                try {
                                    mediaPlayerRef?.seekTo(seekToMs)
                                } catch (_: Exception) {}
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFEA4335),
                                activeTrackColor = Color(0xFFEA4335),
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val curSec = (currentPositionMs / 1000)
                            val totalSec = (durationMs / 1000).coerceAtLeast(1)
                            Text(
                                text = String.format(Locale.US, "%02d:%02d / %02d:%02d", curSec / 60, curSec % 60, totalSec / 60, totalSec % 60),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        isMuted = !isMuted
                                        try {
                                            mediaPlayerRef?.let { mp ->
                                                if (isMuted) mp.setVolume(0f, 0f) else mp.setVolume(1f, 1f)
                                            }
                                        } catch (_: Exception) {}
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                        contentDescription = if (isMuted) strings.unmute else strings.mute,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        isLooping = !isLooping
                                        try {
                                            mediaPlayerRef?.isLooping = isLooping
                                        } catch (_: Exception) {}
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Repeat,
                                        contentDescription = if (isLooping) "Loop On" else "Loop Off",
                                        tint = if (isLooping) Color(0xFFEA4335) else Color.White.copy(alpha = 0.55f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        try {
                                            mediaPlayerRef?.seekTo(0)
                                            mediaPlayerRef?.start()
                                            isPlaying = true
                                            currentPositionMs = 0
                                        } catch (_: Exception) {}
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Replay,
                                        contentDescription = strings.replay,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        try {
                                            if (isPlaying) {
                                                mediaPlayerRef?.pause()
                                                isPlaying = false
                                            } else {
                                                mediaPlayerRef?.start()
                                                isPlaying = true
                                            }
                                        } catch (_: Exception) {}
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) strings.pause else strings.play,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                if (onFullscreenClick != null) {
                                    IconButton(
                                        onClick = onFullscreenClick,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Fullscreen,
                                            contentDescription = strings.fullscreen,
                                            tint = Color.White,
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

        DisposableEffect(videoUri) {
            onDispose {
                try {
                    mediaPlayerRef?.stop()
                } catch (_: Exception) {}
                try {
                    mediaPlayerRef?.release()
                } catch (_: Exception) {}
                mediaPlayerRef = null
                try {
                    activeSurfaceRef?.release()
                } catch (_: Exception) {}
                activeSurfaceRef = null
            }
        }
    }
}
