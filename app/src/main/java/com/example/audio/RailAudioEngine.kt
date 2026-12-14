package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural real-time audio synthesizer for authentic Indian Railway sound effects
 * with zero external audio asset dependencies.
 */
class RailAudioEngine {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var trackLoopJob: Job? = null
    private val sampleRate = 22050

    @Volatile var masterEnabled: Boolean = true
    @Volatile var hornEnabled: Boolean = true
    @Volatile var ambienceEnabled: Boolean = true

    fun playTrainHorn() {
        if (!masterEnabled || !hornEnabled) return
        scope.launch {
            // Iconic Indian Railways dual-tone chord horn (approx F#4 + A#4 / B3 harmonic blend)
            val durationSec = 1.6
            val numSamples = (sampleRate * durationSec).toInt()
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = when {
                    t < 0.12 -> t / 0.12
                    t > durationSec - 0.35 -> (durationSec - t) / 0.35
                    else -> 1.0
                }.coerceIn(0.0, 1.0)
                val tone1 = sin(2.0 * PI * 311.13 * t) // D#4
                val tone2 = sin(2.0 * PI * 392.00 * t) // G4
                val tone3 = sin(2.0 * PI * 155.56 * t) // D#3 body
                val sample = (tone1 * 0.42 + tone2 * 0.42 + tone3 * 0.25) * env * 0.55
                buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(buffer)
        }
    }

    fun playStationBell() {
        if (!masterEnabled) return
        scope.launch {
            // Warm Indian station announcement chime (C5 -> E5 -> G5)
            val notes = doubleArrayOf(523.25, 659.25, 783.99)
            val noteSamples = (sampleRate * 0.22).toInt()
            val buffer = ShortArray(noteSamples * notes.size)
            notes.forEachIndexed { idx, freq ->
                for (i in 0 until noteSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = kotlin.math.exp(-t * 5.5)
                    val s = (sin(2.0 * PI * freq * t) + 0.3 * sin(2.0 * PI * freq * 2 * t)) * env * 0.4
                    buffer[idx * noteSamples + i] = (s * Short.MAX_VALUE).toInt().toShort()
                }
            }
            playPcm(buffer)
        }
    }

    fun playCameraShutter() {
        if (!masterEnabled) return
        scope.launch {
            val numSamples = (sampleRate * 0.08).toInt()
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val env = (1.0 - i.toDouble() / numSamples)
                val noise = (Random.nextDouble() * 2.0 - 1.0) * env * env * 0.45
                buffer[i] = (noise * Short.MAX_VALUE).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    fun updateTrackAmbience(isMoving: Boolean, speedKmh: Float) {
        if (!masterEnabled || !ambienceEnabled || !isMoving || speedKmh < 8f) {
            trackLoopJob?.cancel()
            trackLoopJob = null
            return
        }
        if (trackLoopJob?.isActive == true) return
        trackLoopJob = scope.launch {
            while (isActive && masterEnabled && ambienceEnabled) {
                // Classic rhythmic "dhak-dhak ... dhak-dhak" rail joint thud
                val buffer = buildRailJointBurst()
                playPcm(buffer)
                val cadenceMs = (1150f - (speedKmh.coerceIn(10f, 130f) * 5.8f)).toLong().coerceAtLeast(360L)
                delay(cadenceMs)
            }
        }
    }

    private fun buildRailJointBurst(): ShortArray {
        val dur = 0.24
        val n = (sampleRate * dur).toInt()
        val buf = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            // Two soft low-frequency thuds representing wheel bogie crossing a rail joint
            val thud1 = if (t < 0.055) kotlin.math.exp(-t * 55.0) * sin(2.0 * PI * 72.0 * t) else 0.0
            val thud2 = if (t in 0.09..0.145) kotlin.math.exp(-(t - 0.09) * 55.0) * sin(2.0 * PI * 68.0 * (t - 0.09)) else 0.0
            val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.04
            val s = (thud1 * 0.55 + thud2 * 0.45 + noise) * 0.35
            buf[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun playPcm(samples: ShortArray) {
        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(((samples.size.toDouble() / sampleRate) * 1000).toLong() + 60L)
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/restricted devices
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        trackLoopJob?.cancel()
        trackLoopJob = null
    }
}
