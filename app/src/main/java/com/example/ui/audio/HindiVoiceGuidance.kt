package com.example.ui.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

object HindiVoiceGuidance {
  private const val TAG = "HindiVoiceGuidance"
  private var tts: TextToSpeech? = null
  private var isInitialized = false

  fun init(context: Context) {
    if (tts == null) {
      tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val result = tts?.setLanguage(Locale("hi", "IN"))
          if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.language = Locale.ENGLISH
          }
          isInitialized = true
        } else {
          Log.w(TAG, "TTS init failed with status $status")
        }
      }
    }
  }

  fun speak(textHindi: String, onComplete: (() -> Unit)? = null) {
    if (!isInitialized || tts == null) return
    try {
      tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {}
        override fun onDone(utteranceId: String?) {
          onComplete?.invoke()
        }
        override fun onError(utteranceId: String?) {
          onComplete?.invoke()
        }
      })
      tts?.speak(textHindi, TextToSpeech.QUEUE_FLUSH, null, "HINDI_GUIDE_${System.currentTimeMillis()}")
    } catch (e: Exception) {
      Log.w(TAG, "TTS speak error: ${e.message}")
    }
  }

  fun stop() {
    try {
      tts?.stop()
    } catch (e: Exception) {
      // ignore
    }
  }

  fun shutdown() {
    try {
      tts?.stop()
      tts?.shutdown()
      tts = null
      isInitialized = false
    } catch (e: Exception) {
      // ignore
    }
  }
}
