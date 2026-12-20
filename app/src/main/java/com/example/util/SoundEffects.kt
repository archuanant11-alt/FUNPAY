package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lightweight offline sound effect helper with zero external audio assets required. */
object SoundEffects {
    fun playSuccessChime(enabled: Boolean) {
        if (!enabled) return
        CoroutineScope(Dispatchers.Default).launch {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55)
                tone.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                delay(140)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                delay(220)
                tone.release()
            }
        }
    }

    fun playTapChime(enabled: Boolean) {
        if (!enabled) return
        CoroutineScope(Dispatchers.Default).launch {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 35)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
                delay(100)
                tone.release()
            }
        }
    }

    fun playBlockedBuzz(enabled: Boolean) {
        if (!enabled) return
        CoroutineScope(Dispatchers.Default).launch {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55)
                tone.startTone(ToneGenerator.TONE_PROP_NACK, 200)
                delay(260)
                tone.release()
            }
        }
    }
}
