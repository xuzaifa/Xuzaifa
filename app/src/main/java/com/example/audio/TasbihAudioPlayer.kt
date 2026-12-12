package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes soft liquid-droplet click and round-completion chime tones in memory
 * using PCM 16-bit buffers, requiring no external audio assets.
 */
class TasbihAudioPlayer {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val tapPcm: ShortArray by lazy { generateTapDropletPcm() }
    private val completePcm: ShortArray by lazy { generateCompleteChimePcm() }

    fun playTap() {
        playBuffer(tapPcm)
    }

    fun playRoundComplete() {
        playBuffer(completePcm)
    }

    fun release() {
        executor.shutdownNow()
    }

    private fun playBuffer(pcm: ShortArray) {
        if (executor.isShutdown) return
        executor.execute {
            var track: AudioTrack? = null
            try {
                val bufferBytes = pcm.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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

                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep((pcm.size * 1000L) / SAMPLE_RATE + 30L)
            } catch (_: Throwable) {
                // Ignore audio errors on headless/test devices
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun generateTapDropletPcm(): ShortArray {
        val durationSec = 0.055
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            // Gentle upward water-droplet chirp from 520 Hz to 760 Hz
            val freq = 520.0 + 240.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = if (t < 0.004) t / 0.004 else 1.0
            val decay = exp(-t * 68.0)
            val wave = (sin(phase) * 0.72 + sin(phase * 2.0) * 0.22) * attack * decay
            samples[i] = (wave * Short.MAX_VALUE * 0.35).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun generateCompleteChimePcm(): ShortArray {
        val durationSec = 0.55
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        val freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
        val weights = doubleArrayOf(0.42, 0.30, 0.22, 0.14)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = if (t < 0.012) t / 0.012 else 1.0
            val decay = exp(-t * 7.2)
            var sum = 0.0
            for (k in freqs.indices) {
                val noteStart = k * 0.035
                if (t >= noteStart) {
                    val nt = t - noteStart
                    val noteEnv = exp(-nt * (5.5 + k * 1.2))
                    sum += sin(2.0 * PI * freqs[k] * nt) * weights[k] * noteEnv
                }
            }
            val value = sum * attack * decay
            samples[i] = (value * Short.MAX_VALUE * 0.42).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    companion object {
        private const val SAMPLE_RATE = 44100
    }
}
