package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

data class VoiceCalibrationResult(
    val fundamentalPitchHz: Float,
    val vocalFormantPeakHz: Float,
    val recommendedAttenuateLevel: Float,
    val voiceType: String,
    val summaryAdvice: String
)

class AiVoiceAnalyzer(private val context: Context) {

    private val sampleRate = 44100

    @SuppressLint("MissingPermission")
    suspend fun recordAndCalibrateUserVoice(
        durationMs: Long = 3000,
        onProgress: (Float) -> Unit
    ): VoiceCalibrationResult = withContext(Dispatchers.IO) {
        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        var audioRecord: AudioRecord? = null
        val recordedSamples = mutableListOf<Short>()

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize * 2
            )

            audioRecord.startRecording()

            val tempBuffer = ShortArray(1024)
            val startTime = System.currentTimeMillis()

            while (System.currentTimeMillis() - startTime < durationMs) {
                val read = audioRecord.read(tempBuffer, 0, tempBuffer.size)
                if (read > 0) {
                    for (i in 0 until read) {
                        recordedSamples.add(tempBuffer[i])
                    }
                }
                val progress = (System.currentTimeMillis() - startTime).toFloat() / durationMs
                onProgress(progress.coerceIn(0f, 1f))
            }
        } catch (e: Exception) {
            Log.e("AiVoiceAnalyzer", "Error recording voice", e)
        } finally {
            try {
                audioRecord?.stop()
                audioRecord?.release()
            } catch (e: Exception) {
                // ignore
            }
        }

        // Analyze recorded waveform
        analyzeVoiceData(recordedSamples)
    }

    private fun analyzeVoiceData(samples: List<Short>): VoiceCalibrationResult {
        if (samples.isEmpty()) {
            return VoiceCalibrationResult(
                fundamentalPitchHz = 140f,
                vocalFormantPeakHz = 2800f,
                recommendedAttenuateLevel = 0.70f,
                voiceType = "Standard Vocal Register",
                summaryAdvice = "Default voice profile applied with balanced self-voice damping."
            )
        }

        // 1. Calculate Average Energy & Zero Crossing Rate for Pitch Estimation
        var zeroCrossings = 0
        var totalEnergy = 0.0
        val n = samples.size

        for (i in 1 until n) {
            val s1 = samples[i - 1]
            val s2 = samples[i]
            totalEnergy += s2 * s2
            if ((s1 >= 0 && s2 < 0) || (s1 < 0 && s2 >= 0)) {
                zeroCrossings++
            }
        }

        val rms = sqrt(totalEnergy / n).toFloat()
        val rawPitchHz = ((zeroCrossings.toFloat() * sampleRate) / (2f * n)).coerceIn(85f, 350f)

        val voiceType = when {
            rawPitchHz < 130f -> "Deep / Low Pitch Voice"
            rawPitchHz < 210f -> "Mid-Range / Baritone Voice"
            else -> "High Pitch / Soprano Voice"
        }

        val recommendedDamping = when {
            rawPitchHz < 130f -> 0.80f // Low pitch has stronger skull bone conduction
            rawPitchHz < 210f -> 0.70f
            else -> 0.65f
        }

        val formantFreq = when {
            rawPitchHz < 130f -> 2400f
            rawPitchHz < 210f -> 2800f
            else -> 3200f
        }

        val advice = "Calibrated $voiceType at ${rawPitchHz.toInt()} Hz fundamental frequency. AI will automatically suppress bone-conduction echo when you speak while keeping conversational speech crystal clear."

        return VoiceCalibrationResult(
            fundamentalPitchHz = rawPitchHz,
            vocalFormantPeakHz = formantFreq,
            recommendedAttenuateLevel = recommendedDamping,
            voiceType = voiceType,
            summaryAdvice = advice
        )
    }
}
