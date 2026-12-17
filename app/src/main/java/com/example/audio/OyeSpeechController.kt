package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class OyeSpeechController(
    context: Context,
    private val onFinished: (utteranceId: String) -> Unit,
    private val onFallbackNotice: (String) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tts: TextToSpeech? = null
    private var ready = false
    private var fallbackJob: Job? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts
                    if (engine != null) {
                        val langResult = engine.setLanguage(Locale.getDefault())
                        ready = langResult != TextToSpeech.LANG_MISSING_DATA &&
                            langResult != TextToSpeech.LANG_NOT_SUPPORTED
                        if (!ready) {
                            val usResult = engine.setLanguage(Locale.US)
                            ready = usResult != TextToSpeech.LANG_MISSING_DATA &&
                                usResult != TextToSpeech.LANG_NOT_SUPPORTED
                        }
                        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) = Unit
                            override fun onDone(utteranceId: String?) {
                                utteranceId?.let { id -> scope.launch { onFinished(id) } }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                utteranceId?.let { id -> scope.launch { onFinished(id) } }
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                utteranceId?.let { id -> scope.launch { onFinished(id) } }
                            }
                        })
                    }
                } else {
                    ready = false
                }
            }
        }
    }

    fun speak(utteranceId: String, text: String) {
        stop()
        val engine = tts
        val started = if (ready && engine != null) {
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId) == TextToSpeech.SUCCESS
        } else {
            false
        }
        if (!started) {
            val preview = if (text.length > 42) text.take(42) + "…" else text
            onFallbackNotice("Speaking: $preview")
            fallbackJob = scope.launch {
                delay(2200)
                onFinished(utteranceId)
            }
        }
    }

    fun stop() {
        fallbackJob?.cancel()
        fallbackJob = null
        runCatching { tts?.stop() }
    }

    fun release() {
        stop()
        scope.cancel()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
