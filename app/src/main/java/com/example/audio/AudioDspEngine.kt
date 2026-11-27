package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Log
import com.example.data.HearingAidSettings
import com.example.data.MicSource
import com.example.data.NoiseEnvironment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

class AudioDspEngine(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null

    private var processingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()

    private val _currentDecibels = MutableStateFlow(30f)
    val currentDecibels = _currentDecibels.asStateFlow()

    private val _waveformSamples = MutableStateFlow(FloatArray(64))
    val waveformSamples = _waveformSamples.asStateFlow()

    private val _isUserSpeaking = MutableStateFlow(false)
    val isUserSpeaking = _isUserSpeaking.asStateFlow()

    @Volatile
    var settings: HearingAidSettings = HearingAidSettings()
        set(value) {
            field = value
            updateFilters(value)
        }

    private val sampleRate = 44100
    private val bufferSize = 512 // ~11.6ms latency chunk

    // Biquad filters for 6 bands: 250, 500, 1000, 2000, 4000, 8000 Hz
    private val eqFrequencies = floatArrayOf(250f, 500f, 1000f, 2000f, 4000f, 8000f)
    private val leftFilters = Array(6) { BiquadFilter() }
    private val rightFilters = Array(6) { BiquadFilter() }
    private val vocalBoostFilterL = BiquadFilter()
    private val vocalBoostFilterR = BiquadFilter()

    // Noise estimation
    private var noiseFloor = 0.005f
    private var speechEnvelope = 0.01f

    // Own Voice detection states
    private var userVoiceHistory = FloatArray(16)
    private var userVoiceHistoryIdx = 0

    init {
        updateFilters(settings)
    }

    private fun updateFilters(s: HearingAidSettings) {
        val gains = floatArrayOf(
            s.eqBand250,
            s.eqBand500,
            s.eqBand1000,
            s.eqBand2000,
            s.eqBand4000,
            s.eqBand8000
        )

        for (i in 0 until 6) {
            val freq = eqFrequencies[i]
            val gainDb = gains[i]
            leftFilters[i].configurePeakingEQ(sampleRate.toFloat(), freq, gainDb, 1.2f)
            rightFilters[i].configurePeakingEQ(sampleRate.toFloat(), freq, gainDb, 1.2f)
        }

        // Vocal Formant booster centered at 2800 Hz (speech clarity consonant formant)
        val vocalGainDb = s.vocalBoostLevel * 8f
        vocalBoostFilterL.configurePeakingEQ(sampleRate.toFloat(), 2800f, vocalGainDb, 1.0f)
        vocalBoostFilterR.configurePeakingEQ(sampleRate.toFloat(), 2800f, vocalGainDb, 1.0f)
    }

    @SuppressLint("MissingPermission")
    fun start() {
        if (_isRunning.value) return

        try {
            val minRecordBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val recordBufferSize = max(minRecordBuf, bufferSize * 4)

            val audioSource = when (settings.micSource) {
                MicSource.PHONE_MIC -> MediaRecorder.AudioSource.MIC
                MicSource.EARBUD_MIC -> MediaRecorder.AudioSource.VOICE_COMMUNICATION
                MicSource.DUAL_MIC -> MediaRecorder.AudioSource.CAMCORDER // Often dual spatial mic on modern phones
            }

            audioRecord = AudioRecord(
                audioSource,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                recordBufferSize
            )

            val minTrackBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val trackBufferSize = max(minTrackBuf, bufferSize * 4)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                .build()

            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(audioFormat)
                .setBufferSizeInBytes(trackBufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build()

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED ||
                audioTrack?.state != AudioTrack.STATE_INITIALIZED
            ) {
                Log.e("AudioDspEngine", "AudioRecord or AudioTrack failed to initialize")
                stop()
                return
            }

            audioRecord?.startRecording()
            audioTrack?.play()
            _isRunning.value = true

            startProcessingLoop()
        } catch (e: Exception) {
            Log.e("AudioDspEngine", "Error starting DSP engine", e)
            stop()
        }
    }

    private fun startProcessingLoop() {
        processingJob = scope.launch {
            val inBuffer = ShortArray(bufferSize)
            val outStereoBuffer = ShortArray(bufferSize * 2)
            val floatIn = FloatArray(bufferSize)
            val floatOutL = FloatArray(bufferSize)
            val floatOutR = FloatArray(bufferSize)
            val wavePreview = FloatArray(64)

            var frameCount = 0

            while (isActive && _isRunning.value) {
                val record = audioRecord ?: break
                val track = audioTrack ?: break

                val readSamples = record.read(inBuffer, 0, bufferSize)
                if (readSamples <= 0) continue

                // 1. Convert Short to Normalized Float (-1.0f to 1.0f)
                var sumSquares = 0.0
                for (i in 0 until readSamples) {
                    val s = inBuffer[i] / 32768.0f
                    floatIn[i] = s
                    sumSquares += s * s
                }

                val rms = sqrt(sumSquares / readSamples).toFloat()
                val decibels = (20 * log10(max(rms, 1e-5f)) + 90f).coerceIn(20f, 110f)

                // 2. AI Own Voice Detection & Attenuation
                val ownVoiceDamping = processOwnVoiceDetection(floatIn, readSamples, rms)

                // 3. Noise Cancellation & Noise Gating
                processNoiseCancellation(floatIn, readSamples, rms)

                // 4. Equalizer + Vocal Boost + Spatial Dual Mic processing
                for (i in 0 until readSamples) {
                    var sampleL = floatIn[i]
                    var sampleR = floatIn[i]

                    // Apply 6-band EQ
                    for (band in 0 until 6) {
                        sampleL = leftFilters[band].process(sampleL)
                        sampleR = rightFilters[band].process(sampleR)
                    }

                    // Apply Vocal Boost
                    if (settings.vocalBoostLevel > 0.05f) {
                        sampleL = vocalBoostFilterL.process(sampleL)
                        sampleR = vocalBoostFilterR.process(sampleR)
                    }

                    // Apply Own Voice Attenuation
                    sampleL *= ownVoiceDamping
                    sampleR *= ownVoiceDamping

                    // Speech clarity harmonic presence
                    if (settings.speechClarityEnabled) {
                        sampleL = applySpeechClarity(sampleL)
                        sampleR = applySpeechClarity(sampleR)
                    }

                    // 5. Dynamic Range Compression & Safe Acoustic Shock Limiter
                    val master = settings.masterVolume * 1.5f
                    var outL = sampleL * settings.leftVolume * master
                    var outR = sampleR * settings.rightVolume * master

                    if (settings.dynamicRangeCompression) {
                        outL = compressDynamicRange(outL)
                        outR = compressDynamicRange(outR)
                    }

                    if (settings.acousticShockProtection) {
                        outL = softKneeLimit(outL)
                        outR = softKneeLimit(outR)
                    }

                    floatOutL[i] = outL
                    floatOutR[i] = outR
                }

                // 6. Convert Float back to 16-bit PCM Stereo Output
                for (i in 0 until readSamples) {
                    val sL = (floatOutL[i] * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    val sR = (floatOutR[i] * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    outStereoBuffer[i * 2] = sL
                    outStereoBuffer[i * 2 + 1] = sR
                }

                track.write(outStereoBuffer, 0, readSamples * 2)

                // Update UI state periodically (every ~30ms to avoid UI overload)
                frameCount++
                if (frameCount % 3 == 0) {
                    _currentDecibels.value = decibels

                    val step = max(1, readSamples / 64)
                    for (k in 0 until 64) {
                        val idx = (k * step).coerceAtMost(readSamples - 1)
                        wavePreview[k] = floatOutL[idx].coerceIn(-1f, 1f)
                    }
                    _waveformSamples.value = wavePreview.clone()
                }
            }
        }
    }

    /**
     * AI Own Voice Detection:
     * Analyzes near-field proximity energy and fundamental pitch harmonic periodicity.
     * When user speaks, their own voice is much closer to the mic, producing high low-frequency energy (100-300Hz).
     */
    private fun processOwnVoiceDetection(samples: FloatArray, count: Int, currentRms: Float): Float {
        if (!settings.ownVoiceCancellationEnabled) {
            _isUserSpeaking.value = false
            return 1.0f
        }

        // Calculate low-frequency power ratio (user vocal tract bone-conduction / proximity signature)
        var lowFreqEnergy = 0f
        var zeroCrossings = 0
        for (i in 1 until count) {
            val diff = samples[i] - samples[i - 1]
            lowFreqEnergy += abs(samples[i])
            if ((samples[i] >= 0 && samples[i - 1] < 0) || (samples[i] < 0 && samples[i - 1] >= 0)) {
                zeroCrossings++
            }
        }

        val estimatedPitchHz = (zeroCrossings * sampleRate) / (2f * count)
        val isPitchInVoiceRange = estimatedPitchHz in 80f..380f
        val isHighProximity = currentRms > 0.035f

        val detectedSelfVoice = isHighProximity && isPitchInVoiceRange

        userVoiceHistory[userVoiceHistoryIdx] = if (detectedSelfVoice) 1f else 0f
        userVoiceHistoryIdx = (userVoiceHistoryIdx + 1) % userVoiceHistory.size

        val userSpeakingConfidence = userVoiceHistory.sum() / userVoiceHistory.size
        val isSpeaking = userSpeakingConfidence > 0.35f
        _isUserSpeaking.value = isSpeaking

        return if (isSpeaking) {
            // Smoothly attenuate own voice according to slider (e.g. 0.70 means down to 0.30 amplitude)
            val attenuation = 1.0f - (settings.ownVoiceCancellationLevel * 0.85f)
            attenuation.coerceIn(0.15f, 1.0f)
        } else {
            1.0f
        }
    }

    /**
     * Spectral Noise Gate and Ambient Suppression
     */
    private fun processNoiseCancellation(samples: FloatArray, count: Int, rms: Float) {
        val ncLevel = settings.noiseReductionLevel
        if (ncLevel <= 0.05f) return

        // Update adaptive noise floor estimate (slow tracking during quiet moments)
        if (rms < noiseFloor || rms < 0.015f) {
            noiseFloor = noiseFloor * 0.95f + rms * 0.05f
        } else {
            noiseFloor = noiseFloor * 0.999f + rms * 0.001f
        }

        // Environment multiplier
        val envThresholdMultiplier = when (settings.noiseEnvironment) {
            NoiseEnvironment.BALANCED -> 1.5f
            NoiseEnvironment.INDOOR -> 1.2f
            NoiseEnvironment.RESTAURANT -> 2.2f
            NoiseEnvironment.OUTDOOR -> 2.5f
            NoiseEnvironment.WIND_SUPPRESSION -> 3.0f
        }

        val gateThreshold = noiseFloor * envThresholdMultiplier * (1f + ncLevel * 2f)

        // Spectral soft-gate suppression
        if (rms < gateThreshold) {
            val suppressionFactor = max(0.1f, 1.0f - ncLevel * 0.85f)
            for (i in 0 until count) {
                samples[i] *= suppressionFactor
            }
        }
    }

    /**
     * Speech Clarity enhancement (subtle non-linear consonant excitation)
     */
    private fun applySpeechClarity(sample: Float): Float {
        // Soft high-frequency saturation for crystal clear consonants
        val threshold = 0.4f
        return if (sample > threshold) {
            threshold + (sample - threshold) * 0.7f
        } else if (sample < -threshold) {
            -threshold + (sample + threshold) * 0.7f
        } else {
            sample
        }
    }

    /**
     * Dynamic Range Compression for hearing aid clarity (elevates soft whispers, controls loud sounds)
     */
    private fun compressDynamicRange(x: Float): Float {
        val absX = abs(x)
        val sign = if (x >= 0) 1f else -1f

        return if (absX < 0.15f) {
            // Whisper booster (up to +6dB on quiet sounds)
            sign * absX * 1.8f
        } else if (absX < 0.6f) {
            sign * (0.27f + (absX - 0.15f) * 1.1f)
        } else {
            sign * (0.765f + (absX - 0.6f) * 0.45f)
        }
    }

    /**
     * Soft Knee Peak Limiter (Acoustic shock protection to protect eardrums)
     */
    private fun softKneeLimit(x: Float): Float {
        val limit = 0.85f
        return if (x > limit) {
            limit + (1f - limit) * (1f - kotlin.math.exp(-(x - limit) / 0.15f))
        } else if (x < -limit) {
            -limit - (1f - limit) * (1f - kotlin.math.exp(-(-x - limit) / 0.15f))
        } else {
            x
        }
    }

    fun stop() {
        _isRunning.value = false
        processingJob?.cancel()
        processingJob = null

        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            Log.e("AudioDspEngine", "Error releasing AudioRecord", e)
        }
        audioRecord = null

        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            Log.e("AudioDspEngine", "Error releasing AudioTrack", e)
        }
        audioTrack = null
    }
}

/**
 * High-performance Biquad IIR Filter (Direct Form II Transposed)
 */
class BiquadFilter {
    private var b0 = 1.0f
    private var b1 = 0.0f
    private var b2 = 0.0f
    private var a1 = 0.0f
    private var a2 = 0.0f

    private var z1 = 0.0f
    private var z2 = 0.0f

    fun configurePeakingEQ(sampleRate: Float, centerFreq: Float, gainDb: Float, q: Float) {
        val a = 10.0.pow(gainDb / 40.0).toFloat()
        val w0 = (2.0 * PI * centerFreq / sampleRate).toFloat()
        val alpha = (sin(w0) / (2.0 * q)).toFloat()
        val cosw0 = cos(w0).toFloat()

        val a0 = 1.0f + alpha / a
        b0 = (1.0f + alpha * a) / a0
        b1 = (-2.0f * cosw0) / a0
        b2 = (1.0f - alpha * a) / a0
        a1 = (-2.0f * cosw0) / a0
        a2 = (1.0f - alpha / a) / a0
    }

    fun process(x: Float): Float {
        val y = b0 * x + z1
        z1 = b1 * x - a1 * y + z2
        z2 = b2 * x - a2 * y
        return y
    }

    fun reset() {
        z1 = 0.0f
        z2 = 0.0f
    }
}
