package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AudioPlayerHelper(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPlayingUri = MutableStateFlow<String?>(null)
    val currentPlayingUri: StateFlow<String?> = _currentPlayingUri.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    fun playAudio(uriString: String, onFinished: (() -> Unit)? = null) {
        if (_currentPlayingUri.value == uriString && _isPlaying.value) {
            pauseAudio()
            return
        }

        stopAudio()

        try {
            val uri = Uri.parse(uriString)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(context, uri)
                prepare()
                start()

                setOnCompletionListener {
                    _isPlaying.value = false
                    _currentPlayingUri.value = null
                    _progress.value = 0f
                    progressJob?.cancel()
                    progressJob = null
                    onFinished?.invoke()
                }
            }

            _isPlaying.value = true
            _currentPlayingUri.value = uriString

            progressJob = scope.launch {
                while (isActive && _isPlaying.value) {
                    val duration = mediaPlayer?.duration ?: 1
                    val currentPos = mediaPlayer?.currentPosition ?: 0
                    if (duration > 0) {
                        _progress.value = currentPos.toFloat() / duration.toFloat()
                    }
                    delay(100)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            stopAudio()
        }
    }

    fun pauseAudio() {
        try {
            mediaPlayer?.pause()
            _isPlaying.value = false
            progressJob?.cancel()
            progressJob = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopAudio() {
        try {
            progressJob?.cancel()
            progressJob = null
            mediaPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaPlayer = null
            _isPlaying.value = false
            _currentPlayingUri.value = null
            _progress.value = 0f
        }
    }

    fun release() {
        stopAudio()
    }
}
