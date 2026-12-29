package com.pacer.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.pacer.app.data.model.CompletionSoundMode
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

interface CompletionFeedback {
    fun playCompletionFeedback(
        mode: CompletionSoundMode,
        vibrationEnabled: Boolean
    )

    fun stopPlayback()

    fun countAvailablePhonkRawClips(): Int = 0
}

class SessionCompletionFeedback(context: Context) : CompletionFeedback {
    private val appContext = context.applicationContext
    private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "pacer-feedback").apply { isDaemon = true }
    }
    private val gongPcm: ShortArray by lazy { synthesizeGentleGong() }
    private val playbackGeneration = AtomicLong(0L)

    @Volatile
    private var activeTrack: AudioTrack? = null

    @Volatile
    private var activePlayer: MediaPlayer? = null

    @Volatile
    private var lastPhonkSlotIndex: Int = -1

    override fun playCompletionFeedback(
        mode: CompletionSoundMode,
        vibrationEnabled: Boolean
    ) {
        stopPlayback()
        val generation = playbackGeneration.get()

        when (mode) {
            CompletionSoundMode.SILENT -> return
            CompletionSoundMode.VIBRATION_ONLY -> triggerGentleVibration()
            CompletionSoundMode.GONG -> {
                if (vibrationEnabled) triggerGentleVibration()
                audioExecutor.execute {
                    playPcm(
                        samples = gongPcm,
                        generation = generation,
                        maxDurationMs = GONG_MAX_DURATION_MS,
                        usage = AudioAttributes.USAGE_NOTIFICATION
                    )
                }
            }
            CompletionSoundMode.PHONK_MEME -> {
                if (vibrationEnabled) triggerGentleVibration()
                audioExecutor.execute {
                    playPhonkDrop(generation = generation)
                }
            }
        }
    }

    override fun stopPlayback() {
        playbackGeneration.incrementAndGet()
        val track = activeTrack
        activeTrack = null
        if (track != null) {
            runCatching { track.pause() }
            runCatching { track.flush() }
            runCatching { track.stop() }
            runCatching { track.release() }
        }
        val player = activePlayer
        activePlayer = null
        if (player != null) {
            runCatching {
                if (player.isPlaying) {
                    player.stop()
                }
            }
            runCatching { player.release() }
        }
    }

    override fun countAvailablePhonkRawClips(): Int =
        PHONK_RAW_SLOTS.count { name ->
            appContext.resources.getIdentifier(name, "raw", appContext.packageName) != 0
        }

    private fun playPhonkDrop(generation: Long) {
        if (playbackGeneration.get() != generation) return

        val availableRawIds = PHONK_RAW_SLOTS.mapIndexedNotNull { index, name ->
            val resId = appContext.resources.getIdentifier(name, "raw", appContext.packageName)
            if (resId != 0) index to resId else null
        }

        if (availableRawIds.isNotEmpty()) {
            val candidates = if (availableRawIds.size > 1) {
                availableRawIds.filterNot { it.first == lastPhonkSlotIndex }.ifEmpty { availableRawIds }
            } else {
                availableRawIds
            }
            val (slotIndex, resId) = candidates[Random.nextInt(candidates.size)]
            lastPhonkSlotIndex = slotIndex
            playRawResourceCapped(resId = resId, generation = generation)
        } else {
            val nextSlot = pickNextSyntheticSlot()
            lastPhonkSlotIndex = nextSlot
            val samples = synthesizePhonkDrop(slotVariant = nextSlot)
            playPcm(
                samples = samples,
                generation = generation,
                maxDurationMs = PHONK_MAX_DURATION_MS,
                usage = AudioAttributes.USAGE_MEDIA
            )
        }
    }

    private fun pickNextSyntheticSlot(): Int {
        val count = PHONK_RAW_SLOTS.size
        if (count <= 1) return 0
        var candidate = Random.nextInt(count)
        if (candidate == lastPhonkSlotIndex) {
            candidate = (candidate + 1) % count
        }
        return candidate
    }

    private fun playRawResourceCapped(resId: Int, generation: Long) {
        runCatching {
            val player = MediaPlayer.create(appContext, resId) ?: return
            if (playbackGeneration.get() != generation) {
                runCatching { player.release() }
                return
            }

            activePlayer = player
            try {
                player.setOnCompletionListener {
                    runCatching { it.stop() }
                }
                player.start()

                val startedAt = System.currentTimeMillis()
                while (
                    playbackGeneration.get() == generation &&
                    System.currentTimeMillis() - startedAt < PHONK_MAX_DURATION_MS
                ) {
                    val stillPlaying = runCatching { player.isPlaying }.getOrDefault(false)
                    if (!stillPlaying) break
                    Thread.sleep(POLL_INTERVAL_MS)
                }
            } finally {
                if (activePlayer === player) {
                    activePlayer = null
                }
                runCatching {
                    if (player.isPlaying) {
                        player.stop()
                    }
                }
                runCatching { player.release() }
            }
        }
    }

    private fun playPcm(
        samples: ShortArray,
        generation: Long,
        maxDurationMs: Long,
        usage: Int
    ) {
        if (playbackGeneration.get() != generation) return

        runCatching {
            val minBufferBytes = AudioTrack.getMinBufferSize(
                SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(MIN_STREAM_BUFFER_BYTES)
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val format = AudioFormat.Builder()
                .setSampleRate(SAMPLE_RATE_HZ)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            if (track.state != AudioTrack.STATE_INITIALIZED) {
                runCatching { track.release() }
                return
            }

            if (playbackGeneration.get() != generation) {
                runCatching { track.release() }
                return
            }

            activeTrack = track
            try {
                track.play()
                val startedAt = System.currentTimeMillis()
                var offset = 0
                while (
                    offset < samples.size &&
                    playbackGeneration.get() == generation &&
                    System.currentTimeMillis() - startedAt < maxDurationMs
                ) {
                    val chunkSize = minOf(STREAM_CHUNK_SAMPLES, samples.size - offset)
                    val written = track.write(samples, offset, chunkSize)
                    if (written <= 0) break
                    offset += written
                }

                // Allow buffered tail to finish playing cleanly
                while (
                    playbackGeneration.get() == generation &&
                    System.currentTimeMillis() - startedAt < maxDurationMs &&
                    track.playState == AudioTrack.PLAYSTATE_PLAYING &&
                    offset >= samples.size
                ) {
                    Thread.sleep(POLL_INTERVAL_MS)
                }
            } finally {
                if (activeTrack === track) {
                    activeTrack = null
                }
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
        val sampleCount = (SAMPLE_RATE_HZ * GONG_DURATION_SECONDS).toInt()
        val buffer = ShortArray(sampleCount)
        val attackSamples = (SAMPLE_RATE_HZ * GONG_ATTACK_SECONDS).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            val attack = (i.toDouble() / attackSamples).coerceIn(0.0, 1.0)
            val fundamental = sin(2.0 * PI * 440.0 * t) * exp(-2.3 * t)
            val octave = 0.28 * sin(2.0 * PI * 880.0 * t) * exp(-3.4 * t)
            val fifth = 0.14 * sin(2.0 * PI * 1318.5 * t) * exp(-4.8 * t)
            val wave = (fundamental + octave + fifth) * attack * GONG_MASTER_GAIN
            buffer[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizePhonkDrop(slotVariant: Int): ShortArray {
        val durationSec = PHONK_SYNTH_DURATION_SECONDS
        val sampleCount = (SAMPLE_RATE_HZ * durationSec).toInt()
        val buffer = ShortArray(sampleCount)

        // Subtle per-slot BPM & minor-scale pitch variations so the 6 fallback slots feel distinct
        val bpm = 122.0 + (slotVariant % 6) * 6.0
        val beatSec = 60.0 / bpm
        val halfBeatSec = beatSec / 2.0
        val rootBassHz = listOf(55.0, 58.27, 51.91, 61.74, 49.0, 65.41)[slotVariant % 6]
        val cowbellScale = doubleArrayOf(587.33, 698.46, 783.99, 659.25, 587.33, 523.25, 698.46, 880.0)
        val fadeOutSamples = (SAMPLE_RATE_HZ * 0.25).toInt().coerceAtLeast(1)

        var bassPhase = 0.0
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            val beatIndex = (t / beatSec).toInt()
            val beatPos = t % beatSec
            val halfIndex = (t / halfBeatSec).toInt()
            val halfPos = t % halfBeatSec

            // Punchy 808 sub-bass kick with gentle pitch envelope
            val kickHz = rootBassHz + 95.0 * exp(-beatPos * 26.0)
            bassPhase += 2.0 * PI * kickHz / SAMPLE_RATE_HZ
            val bassEnv = exp(-beatPos * 3.8)
            val subBass = sin(bassPhase) * bassEnv * 0.72

            // Classic drift-phonk metallic cowbell pattern (dual detuned square-ish sines)
            val noteIndex = (halfIndex + slotVariant) % cowbellScale.size
            val bellHit = if (halfIndex % 4 != 3 || beatIndex % 2 == 1) 1.0 else 0.35
            val bellHz = cowbellScale[noteIndex]
            val bellEnv = exp(-halfPos * 16.0) * bellHit
            val cowbell = (
                sin(2.0 * PI * bellHz * halfPos) +
                    0.55 * sin(2.0 * PI * (bellHz * 1.498) * halfPos)
                ) * bellEnv * 0.22

            // Soft limiter/saturation for warm bass punch without harsh clipping
            val fadeIn = (t / 0.012).coerceIn(0.0, 1.0)
            val fadeOut = ((sampleCount - i).toDouble() / fadeOutSamples).coerceIn(0.0, 1.0)
            val mixed = tanh((subBass + cowbell) * 1.45) * 0.62 * fadeIn * fadeOut
            buffer[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return buffer
    }

    companion object {
        val PHONK_RAW_SLOTS: List<String> = listOf(
            "phonk_miguel_miguel",
            "phonk_tiki_tiki",
            "phonk_yara_yara",
            "phonk_huss_huss",
            "phonk_murder_in_my_mind",
            "phonk_gigachad"
        )

        private const val SAMPLE_RATE_HZ = 44_100
        private const val MIN_STREAM_BUFFER_BYTES = 8_192
        private const val STREAM_CHUNK_SAMPLES = 4_096
        private const val GONG_DURATION_SECONDS = 1.5
        private const val GONG_ATTACK_SECONDS = 0.015
        private const val GONG_MASTER_GAIN = 0.42
        private const val GONG_MAX_DURATION_MS = 1_650L
        private const val PHONK_SYNTH_DURATION_SECONDS = 4.8
        private const val PHONK_MAX_DURATION_MS = 5_000L
        private const val POLL_INTERVAL_MS = 50L
    }
}
