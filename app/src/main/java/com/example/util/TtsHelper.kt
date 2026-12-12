package com.example.util

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TtsHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _speakingMessageId = MutableStateFlow<Long?>(null)
    val speakingMessageId: StateFlow<Long?> = _speakingMessageId.asStateFlow()

    private var onLiveDoneCallback: (() -> Unit)? = null

    init {
        tryInitTts(context)
    }

    private fun tryInitTts(context: Context) {
        val listener = TextToSpeech.OnInitListener { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                configureVoice(currentLocaleTag)
            }
        }

        // 1. Try Google TTS engine first for neural WaveNet quality
        tts = try {
            TextToSpeech(context.applicationContext, listener, "com.google.android.tts")
        } catch (_: Exception) {
            null
        }

        // 2. Fallback to system default if Google TTS is not registered
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext, listener)
        }

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
                _speakingMessageId.value = null
                if (utteranceId == "live_utterance") {
                    onLiveDoneCallback?.invoke()
                    onLiveDoneCallback = null
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
                _speakingMessageId.value = null
                if (utteranceId == "live_utterance") {
                    onLiveDoneCallback?.invoke()
                    onLiveDoneCallback = null
                }
            }
        })
    }

    private var currentLocaleTag = "ar-SA"

    fun setLocale(languageTag: String) {
        currentLocaleTag = languageTag
        configureVoice(languageTag)
    }

    fun configureVoice(languageTag: String = currentLocaleTag) {
        try {
            val targetLocale = try {
                Locale.forLanguageTag(languageTag)
            } catch (_: Exception) {
                Locale("ar", "SA")
            }
            val status = tts?.setLanguage(targetLocale)
            if (status == TextToSpeech.LANG_MISSING_DATA || status == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale(targetLocale.language))
            }

            // Warm, calm, natural human speech tuning (معايير الصوت البشري الدافئ والمتزن)
            // Pitch 1.02f adds a subtle warm vocal smile without sounding artificial or high-pitched
            // Speech rate 0.94f provides comfortable, natural breathing pacing and clear letter articulation
            tts?.setPitch(1.02f)
            tts?.setSpeechRate(0.94f)

            val voices = tts?.voices
            if (!voices.isNullOrEmpty()) {
                val langVoices = voices.filter { it.locale.language.equals(targetLocale.language, ignoreCase = true) }
                val bestVoice = langVoices.maxByOrNull { v ->
                    var score = 0
                    if (v.quality == Voice.QUALITY_HIGH) score += 40
                    if (v.quality == Voice.QUALITY_NORMAL) score += 15
                    if (v.name.contains("wavenet", ignoreCase = true)) score += 35
                    if (v.name.contains("neural", ignoreCase = true)) score += 35
                    if (v.name.contains("google", ignoreCase = true)) score += 25
                    if (v.name.contains("natural", ignoreCase = true)) score += 25
                    if (v.name.contains("premium", ignoreCase = true)) score += 20
                    if (v.name.contains("female", ignoreCase = true) || v.name.contains("woman", ignoreCase = true)) score += 15
                    if (!v.isNetworkConnectionRequired) score += 5
                    if (v.name.contains("fallback", ignoreCase = true)) score -= 30
                    score
                } ?: langVoices.firstOrNull()

                if (bestVoice != null) {
                    tts?.voice = bestVoice
                }
            }
        } catch (_: Exception) {}
    }

    fun configureArabicVoice() {
        configureVoice("ar-SA")
    }

    fun speak(messageId: Long, text: String) {
        if (!isInitialized) return

        if (_speakingMessageId.value == messageId && _isSpeaking.value) {
            stop()
            return
        }

        stop()
        _speakingMessageId.value = messageId

        configureVoice()
        val cleanText = sanitizeTextForSpeech(text)
        if (cleanText.isBlank()) {
            _speakingMessageId.value = null
            return
        }

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, messageId.toString())
    }

    fun speakLive(text: String, onDone: () -> Unit) {
        if (!isInitialized) {
            onDone()
            return
        }

        stop()
        onLiveDoneCallback = onDone
        _speakingMessageId.value = -999L

        configureVoice()
        val cleanText = sanitizeTextForSpeech(text)
        if (cleanText.isBlank()) {
            _speakingMessageId.value = null
            onDone()
            return
        }

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, "live_utterance")
    }

    private fun sanitizeTextForSpeech(text: String): String {
        return text
            // Strip code blocks and inline code
            .replace(Regex("```[a-zA-Z0-9]*\\n[\\s\\S]*?```"), " ")
            .replace(Regex("`[^`]+`"), " ")
            // Strip URLs
            .replace(Regex("https?://\\S+"), " ")
            // Convert list bullets, dashes, colons to commas for natural breathing pauses between thoughts
            .replace(Regex("^[\\s]*[-*•]\\s+", RegexOption.MULTILINE), "")
            .replace(Regex("[•\\-–—]"), "، ")
            .replace(Regex("[:;؛]"), "، ")
            // Strip decorative and markdown symbols
            .replace(Regex("[#*_~>\\[\\](){}^~]"), " ")
            // Strip emojis and non-speech symbols
            .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), " ")
            .replace(Regex("[\\p{So}\\p{Cn}\\p{Sk}]"), " ")
            // Normalize repeated punctuation to single clear cadence marks
            .replace(Regex("[.]{2,}"), "، ")
            .replace(Regex("[،,]{2,}"), "، ")
            .replace(Regex("[؟?]{2,}"), "؟ ")
            .replace(Regex("[!]{2,}"), "! ")
            // Ensure proper space after punctuation for comfortable breathing/thinking pauses
            .replace(Regex("([،,.?!؛؟])"), "$1 ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        _speakingMessageId.value = null
        onLiveDoneCallback = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
