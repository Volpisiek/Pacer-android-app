package com.pacer.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

interface CompletionFeedback {
    fun playCompletionFeedback(soundEnabled: Boolean, vibrationEnabled: Boolean)
}

class SessionCompletionFeedback(context: Context) : CompletionFeedback {
    private val appContext = context.applicationContext
    private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "pacer-gong").apply { isDaemon = true }
    }
    private val gongPcm: ShortArray by lazy { synthesizeGentleGong() }

    override fun playCompletionFeedback(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            audioExecutor.execute { playGong() }
        }
        if (vibrationEnabled) {
            triggerGentleVibration()
        }
    }

    private fun playGong() {
        runCatching {
            val samples = gongPcm
            val byteSize = samples.size * Short.SIZE_BYTES
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val format = AudioFormat.Builder()
                .setSampleRate(SAMPLE_RATE_HZ)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            try {
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(PLAYBACK_WAIT_MS)
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerGentleVibration() {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator == null || !vibrator.hasVibrator()) return

            if (vibrator.hasAmplitudeControl()) {
                val timings = longArrayOf(0L, 120L, 90L, 180L)
                val amplitudes = intArrayOf(0, 85, 0, 115)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(180L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    private fun synthesizeGentleGong(): ShortArray {
        val sampleCount = (SAMPLE_RATE_HZ * DURATION_SECONDS).toInt()
        val buffer = ShortArray(sampleCount)
        val attackSamples = (SAMPLE_RATE_HZ * ATTACK_SECONDS).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            val attack = (i.toDouble() / attackSamples).coerceIn(0.0, 1.0)
            val fundamental = sin(2.0 * PI * 440.0 * t) * exp(-2.3 * t)
            val octave = 0.28 * sin(2.0 * PI * 880.0 * t) * exp(-3.4 * t)
            val fifth = 0.14 * sin(2.0 * PI * 1318.5 * t) * exp(-4.8 * t)
            val wave = (fundamental + octave + fifth) * attack * MASTER_GAIN
            buffer[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return buffer
    }

    private companion object {
        const val SAMPLE_RATE_HZ = 44_100
        const val DURATION_SECONDS = 1.5
        const val ATTACK_SECONDS = 0.015
        const val MASTER_GAIN = 0.42
        const val PLAYBACK_WAIT_MS = 1_650L
    }
}
