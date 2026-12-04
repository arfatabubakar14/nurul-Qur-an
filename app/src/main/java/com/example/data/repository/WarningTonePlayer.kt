package com.example.data.repository

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Synthesizes and plays a short, gentle two-note warning chime using Android AudioTrack.
 * Designed not to startle children or adults and obeys user volume & mute settings.
 */
class WarningTonePlayer {

    private val toneScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var lastPlayedAtMillis: Long = 0L

    fun playGentleWarningChime(volume: Float, forcePlay: Boolean = false): Boolean {
        val clampedVolume = volume.coerceIn(0f, 1f)
        if (clampedVolume <= 0.01f) return false

        val now = System.currentTimeMillis()
        if (!forcePlay && now - lastPlayedAtMillis < MIN_COOLDOWN_MS) {
            return false
        }
        lastPlayedAtMillis = now

        toneScope.launch {
            runCatching {
                val samples = generateSoftTwoToneChime(clampedVolume)
                val bufferBytes = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(CHIME_TOTAL_MS + 60L)
                track.stop()
                track.release()
            }
        }
        return true
    }

    companion object {
        private const val SAMPLE_RATE = 22_050
        private const val CHIME_TOTAL_MS = 280L
        private const val MIN_COOLDOWN_MS = 1_800L

        fun generateSoftTwoToneChime(volume: Float): ShortArray {
            val clamped = volume.coerceIn(0f, 1f)
            val totalSamples = (SAMPLE_RATE * CHIME_TOTAL_MS / 1000).toInt()
            val half = totalSamples / 2
            val pcm = ShortArray(totalSamples)

            // Gentle descending soft chime (523Hz -> 440Hz) with smooth Hann envelope
            for (i in 0 until totalSamples) {
                val freq = if (i < half) 523.25 else 440.0
                val localIdx = if (i < half) i else (i - half)
                val localLen = if (i < half) half else (totalSamples - half)
                val env = 0.5 * (1.0 - kotlin.math.cos(2.0 * PI * localIdx / localLen))
                val sample = sin(2.0 * PI * freq * i / SAMPLE_RATE) * env * clamped * 0.42
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(
                    Short.MIN_VALUE.toInt(),
                    Short.MAX_VALUE.toInt()
                ).toShort()
            }
            return pcm
        }
    }
}
