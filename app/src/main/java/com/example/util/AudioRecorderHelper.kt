package com.example.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioRecorderHelper(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _durationSeconds = MutableStateFlow(0)
    val durationSeconds: StateFlow<Int> = _durationSeconds.asStateFlow()

    private val _amplitude = MutableStateFlow(0)
    val amplitude: StateFlow<Int> = _amplitude.asStateFlow()

    @Suppress("DEPRECATION")
    fun startRecording(): Boolean {
        if (_isRecording.value) return false
        try {
            val voiceDir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
            val outputFile = File(voiceDir, "voice_note_${System.currentTimeMillis()}.m4a")
            currentOutputFile = outputFile

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }

            _isRecording.value = true
            _durationSeconds.value = 0

            timerJob = scope.launch {
                var seconds = 0
                while (isActive && _isRecording.value) {
                    delay(100)
                    try {
                        val maxAmp = mediaRecorder?.maxAmplitude ?: 0
                        _amplitude.value = maxAmp
                    } catch (_: Exception) {}

                    // Track whole seconds
                    if (System.currentTimeMillis() % 1000 < 100) {
                        seconds++
                        _durationSeconds.value = seconds
                    }
                }
            }
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            stopInternal(deleteFile = true)
            return false
        }
    }

    fun stopRecording(): File? {
        if (!_isRecording.value) return null
        return stopInternal(deleteFile = false)
    }

    fun cancelRecording() {
        stopInternal(deleteFile = true)
    }

    private fun stopInternal(deleteFile: Boolean): File? {
        val file = currentOutputFile
        try {
            timerJob?.cancel()
            timerJob = null
            mediaRecorder?.apply {
                try {
                    stop()
                } catch (_: Exception) {}
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaRecorder = null
            _isRecording.value = false
            _durationSeconds.value = 0
            _amplitude.value = 0
        }

        if (deleteFile) {
            file?.delete()
            currentOutputFile = null
            return null
        }
        currentOutputFile = null
        return file
    }
}
