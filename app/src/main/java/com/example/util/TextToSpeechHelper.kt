package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TextToSpeechHelper(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Language missing or not supported")
            } else {
                isInitialized = true
            }
        } else {
            Log.e("TTS", "TextToSpeech Initialization failed")
        }
    }

    fun speak(text: String) {
        if (isInitialized && tts != null) {
            val cleanText = text.replace(Regex("[^a-zA-Z0-9.,?! ]"), " ")
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "MSV_AI_AGENT_SPEECH")
        }
    }

    fun stop() {
        if (tts?.isSpeaking == true) {
            tts?.stop()
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
