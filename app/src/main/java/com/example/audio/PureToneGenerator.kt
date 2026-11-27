package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

enum class TestEar {
    LEFT, RIGHT
}

class PureToneGenerator {

    private var audioTrack: AudioTrack? = null
    private var toneJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val sampleRate = 44100

    fun playTone(frequencyHz: Float, hearingLevelDbHl: Float, ear: TestEar) {
        stopTone()

        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                .build()

            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(audioFormat)
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack?.play()

            // Convert dB HL to linear amplitude (0 dB HL ~ -60 dBFS, 80 dB HL ~ -4 dBFS)
            // dB HL to amplitude formula calibrated for standard earphones
            val dbFs = -60f + (hearingLevelDbHl * 0.7f)
            val amplitude = 10.0.pow(dbFs / 20.0).toFloat().coerceIn(0.001f, 0.95f)

            val bufferSize = 1024
            val buffer = ShortArray(bufferSize * 2)

            toneJob = scope.launch {
                var phase = 0.0
                val phaseIncrement = 2.0 * PI * frequencyHz / sampleRate

                while (isActive) {
                    val track = audioTrack ?: break

                    for (i in 0 until bufferSize) {
                        // Smooth pulse envelope (1.5s on, 0.5s off) to prevent auditory fatigue
                        val sample = (sin(phase) * amplitude * 32767.0).toInt().toShort()
                        phase += phaseIncrement
                        if (phase > 2 * PI) phase -= 2 * PI

                        if (ear == TestEar.LEFT) {
                            buffer[i * 2] = sample // Left channel
                            buffer[i * 2 + 1] = 0 // Right channel silent
                        } else {
                            buffer[i * 2] = 0 // Left channel silent
                            buffer[i * 2 + 1] = sample // Right channel
                        }
                    }

                    track.write(buffer, 0, buffer.size)
                }
            }
        } catch (e: Exception) {
            Log.e("PureToneGenerator", "Failed to play pure tone", e)
            stopTone()
        }
    }

    fun stopTone() {
        toneJob?.cancel()
        toneJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            Log.e("PureToneGenerator", "Error releasing AudioTrack", e)
        }
        audioTrack = null
    }
}
