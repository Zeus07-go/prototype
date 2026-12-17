package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

/**
 * Synthesizes subtle tactile sound effects matching OYE's original Web Audio engine:
 * soft clicks, double-thud stamp, ascending latch ratchet ticks, and a warm D-major chord.
 */
class SoundEngine {
    @Volatile
    var enabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    fun click(freq: Double = 540.0, durationSec: Double = 0.025, volume: Double = 0.08) {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeTriangleSweep(freq, 140.0, durationSec, volume))
        }
    }

    fun stamp() {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeTriangleSweep(240.0, 140.0, 0.06, 0.14))
        }
        scope.launch {
            delay(45)
            playPcm(synthesizeTriangleSweep(420.0, 140.0, 0.04, 0.09))
        }
    }

    fun ratchet(progress: Float) {
        click(freq = 320.0 + progress.coerceIn(0f, 1f) * 580.0, durationSec = 0.022, volume = 0.09)
    }

    fun breakthrough() {
        if (!enabled) return
        scope.launch {
            val freqs = doubleArrayOf(293.66, 440.0, 587.33)
            val totalSamples = (sampleRate * 0.8).toInt()
            val samples = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                var mix = 0.0
                for (n in freqs.indices) {
                    val start = n * 0.04
                    val dt = t - start
                    if (dt >= 0.0 && dt <= 0.72) {
                        val env = if (dt < 0.02) {
                            dt / 0.02
                        } else {
                            (0.0002 / 1.0).pow((dt - 0.02) / 0.7)
                        }
                        mix += sin(2.0 * PI * freqs[n] * dt) * env * 0.12
                    }
                }
                samples[i] = (mix.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            playPcm(samples)
        }
    }

    private fun synthesizeTriangleSweep(
        startFreq: Double,
        endFreq: Double,
        durationSec: Double,
        volume: Double
    ): ShortArray {
        val count = max(1, (sampleRate * durationSec).toInt())
        val out = ShortArray(count)
        var phase = 0.0
        val ratio = (endFreq / startFreq).coerceAtLeast(0.01)
        for (i in 0 until count) {
            val frac = i.toDouble() / count
            val freq = startFreq * ratio.pow(frac)
            phase += freq / sampleRate
            val tri = 4.0 * abs((phase % 1.0) - 0.5) - 1.0
            val env = (0.001).pow(frac)
            out[i] = (tri * env * volume).coerceIn(-1.0, 1.0).times(Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val byteCount = max(samples.size * 2, max(minBuf, 2048))
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteCount)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L / sampleRate) + 30L
            Thread.sleep(sleepMs)
        } catch (_: Throwable) {
            // Silently ignore if audio output is unavailable on the host device.
        } finally {
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    fun release() {
        scope.cancel()
    }
}
