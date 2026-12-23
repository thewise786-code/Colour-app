package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates gentle, warm, toy-like marimba and chime sound cues completely offline
 * with zero bundled audio assets and zero runtime permissions.
 */
class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var isEnabled: Boolean = true

    fun playTap() = playToneSequence(listOf(Tone(523.25, 0.06, 0.25))) // Soft C5

    fun playColorPick(index: Int = 0) {
        val scale = doubleArrayOf(
            523.25, 587.33, 659.25, 698.46, 783.99, 880.0,
            987.77, 1046.50, 783.99, 659.25, 587.33, 493.88
        )
        val freq = scale[index.coerceIn(0, scale.lastIndex)]
        playToneSequence(listOf(Tone(freq, 0.09, 0.28)))
    }

    fun playFillPop() = playToneSequence(
        listOf(
            Tone(440.0, 0.055, 0.26),
            Tone(659.25, 0.08, 0.22)
        )
    )

    fun playUndo() = playToneSequence(
        listOf(
            Tone(520.0, 0.05, 0.18),
            Tone(392.0, 0.07, 0.18)
        )
    )

    fun playClear() = playToneSequence(
        listOf(
            Tone(493.88, 0.06, 0.18),
            Tone(392.0, 0.06, 0.18),
            Tone(329.63, 0.09, 0.18)
        )
    )

    fun playSave() = playToneSequence(
        listOf(
            Tone(523.25, 0.08, 0.24),
            Tone(659.25, 0.08, 0.24),
            Tone(783.99, 0.16, 0.26)
        )
    )

    fun playCelebrate() = playToneSequence(
        listOf(
            Tone(523.25, 0.09, 0.26),
            Tone(659.25, 0.09, 0.26),
            Tone(783.99, 0.09, 0.26),
            Tone(1046.50, 0.26, 0.28)
        )
    )

    private data class Tone(val freqHz: Double, val durationSec: Double, val volume: Double)

    private fun playToneSequence(tones: List<Tone>) {
        if (!isEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = tones.sumOf { (it.durationSec * sampleRate).toInt() }
                if (totalSamples <= 0) return@launch

                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (tone in tones) {
                    val count = (tone.durationSec * sampleRate).toInt()
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (i.toDouble() / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-t * 10.0)
                        val wave = sin(2.0 * PI * tone.freqHz * t) +
                            0.25 * sin(4.0 * PI * tone.freqHz * t)
                        val sample = (wave * attack * decay * tone.volume * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }

                val byteSize = pcm.size * 2
                val audioTrack = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(pcm, 0, pcm.size)
                audioTrack.play()
                val sleepMs = (totalSamples * 1000L / sampleRate) + 60L
                Thread.sleep(sleepMs)
                audioTrack.stop()
                audioTrack.release()
            } catch (_: Exception) {
                // Fail silently on restricted devices/emulators
            }
        }
    }
}
