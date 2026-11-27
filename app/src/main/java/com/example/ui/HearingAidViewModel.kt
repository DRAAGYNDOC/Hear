package com.example.ui

import android.app.Application
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AiVoiceAnalyzer
import com.example.audio.AudioDeviceManager
import com.example.audio.AudioDspEngine
import com.example.audio.PureToneGenerator
import com.example.audio.TestEar
import com.example.audio.VoiceCalibrationResult
import com.example.data.AudiogramResult
import com.example.data.HearingAidSettings
import com.example.data.HearingDatabase
import com.example.data.HearingThresholds
import com.example.data.MicSource
import com.example.data.NoiseEnvironment
import com.example.service.HearingAidService
import com.example.speech.TranscriptionAndTranslationEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppNavTab {
    LIVE_HEARING,
    TRANSCRIPTION,
    EQUALIZER,
    AUDIOMETRIC_TEST,
    DEVICES
}

data class AudiometricTestState(
    val isTesting: Boolean = false,
    val currentEar: TestEar = TestEar.LEFT,
    val currentFrequencyIndex: Int = 0, // 0..5
    val currentDbHl: Float = 30f, // 10..90 dB HL
    val leftResults: MutableList<Float> = mutableListOf(15f, 15f, 20f, 25f, 30f, 35f),
    val rightResults: MutableList<Float> = mutableListOf(15f, 20f, 20f, 30f, 35f, 40f),
    val isComplete: Boolean = false,
    val isPlayingTone: Boolean = false
)

class HearingAidViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HearingDatabase.getDatabase(application)
    private val dao = db.hearingAidDao()

    val deviceManager = AudioDeviceManager(application)
    val dspEngine = AudioDspEngine(application)
    val pureToneGenerator = PureToneGenerator()
    private val aiVoiceAnalyzer = AiVoiceAnalyzer(application)
    val transcriptionEngine = TranscriptionAndTranslationEngine(application, viewModelScope)

    private val _currentTab = MutableStateFlow(AppNavTab.LIVE_HEARING)
    val currentTab = _currentTab.asStateFlow()

    val settings = dao.getSettingsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HearingAidSettings()
    )

    val allAudiograms = dao.getAllAudiograms().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = emptyList()
    )

    val isRunning = dspEngine.isRunning
    val currentDecibels = dspEngine.currentDecibels
    val waveformSamples = dspEngine.waveformSamples
    val isUserSpeaking = dspEngine.isUserSpeaking

    val connectedDevice = deviceManager.connectedDevice
    val pairedDevices = deviceManager.pairedDevicesList
    val isWiredHeadsetConnected = deviceManager.isWiredHeadsetConnected

    // Audiometric Test State
    private val _testState = MutableStateFlow(AudiometricTestState())
    val testState = _testState.asStateFlow()

    // AI Calibration State
    private val _isCalibratingVoice = MutableStateFlow(false)
    val isCalibratingVoice = _isCalibratingVoice.asStateFlow()

    private val _calibrationProgress = MutableStateFlow(0f)
    val calibrationProgress = _calibrationProgress.asStateFlow()

    private val _calibrationResult = MutableStateFlow<VoiceCalibrationResult?>(null)
    val calibrationResult = _calibrationResult.asStateFlow()

    private val frequencies = floatArrayOf(250f, 500f, 1000f, 2000f, 4000f, 8000f)

    init {
        viewModelScope.launch {
            val existing = dao.getSettings()
            if (existing == null) {
                dao.saveSettings(HearingAidSettings())
            } else {
                dspEngine.settings = existing
            }
        }
    }

    fun selectTab(tab: AppNavTab) {
        _currentTab.value = tab
    }

    fun toggleHearingAid(enable: Boolean? = null) {
        val current = settings.value ?: HearingAidSettings()
        val newState = enable ?: !current.isEnabled
        updateSettings(current.copy(isEnabled = newState))

        val context = getApplication<Application>()
        if (newState) {
            HearingAidService.startService(context)
            dspEngine.start()
        } else {
            HearingAidService.stopService(context)
            dspEngine.stop()
        }
    }

    fun updateSettings(newSettings: HearingAidSettings) {
        dspEngine.settings = newSettings
        viewModelScope.launch {
            dao.saveSettings(newSettings)
        }
    }

    fun setMasterVolume(volume: Float) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(masterVolume = volume))
    }

    fun setLeftVolume(volume: Float) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(leftVolume = volume))
    }

    fun setRightVolume(volume: Float) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(rightVolume = volume))
    }

    fun setMicSource(source: MicSource) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(micSource = source))
        if (source == MicSource.EARBUD_MIC) {
            deviceManager.startBluetoothSco()
        } else {
            deviceManager.stopBluetoothSco()
        }
        if (cur.isEnabled) {
            dspEngine.stop()
            dspEngine.start()
        }
    }

    fun setNoiseCancellationLevel(level: Float) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(noiseReductionLevel = level))
    }

    fun setNoiseEnvironment(env: NoiseEnvironment) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(noiseEnvironment = env))
    }

    fun setOwnVoiceCancellation(enabled: Boolean, level: Float) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(ownVoiceCancellationEnabled = enabled, ownVoiceCancellationLevel = level))
    }

    fun setVocalBoost(level: Float) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(vocalBoostLevel = level))
    }

    fun setSpeechClarity(enabled: Boolean) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(speechClarityEnabled = enabled))
    }

    fun setDynamicRangeCompression(enabled: Boolean) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(dynamicRangeCompression = enabled))
    }

    fun setAcousticShockProtection(enabled: Boolean) {
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(cur.copy(acousticShockProtection = enabled))
    }

    fun setEqBands(gains: FloatArray) {
        if (gains.size < 6) return
        val cur = settings.value ?: HearingAidSettings()
        updateSettings(
            cur.copy(
                eqBand250 = gains[0],
                eqBand500 = gains[1],
                eqBand1000 = gains[2],
                eqBand2000 = gains[3],
                eqBand4000 = gains[4],
                eqBand8000 = gains[5],
                selectedPresetName = "Custom"
            )
        )
    }

    fun applyPreset(presetName: String) {
        val cur = settings.value ?: HearingAidSettings()
        val updated = when (presetName) {
            "Speech Clarity" -> cur.copy(
                eqBand250 = -2f,
                eqBand500 = 1f,
                eqBand1000 = 4f,
                eqBand2000 = 7f,
                eqBand4000 = 8f,
                eqBand8000 = 4f,
                vocalBoostLevel = 0.65f,
                speechClarityEnabled = true,
                noiseReductionLevel = 0.5f,
                selectedPresetName = presetName
            )
            "Restaurant & Crowd" -> cur.copy(
                eqBand250 = -5f,
                eqBand500 = -1f,
                eqBand1000 = 3f,
                eqBand2000 = 6f,
                eqBand4000 = 7f,
                eqBand8000 = 2f,
                vocalBoostLevel = 0.8f,
                noiseReductionLevel = 0.8f,
                noiseEnvironment = NoiseEnvironment.RESTAURANT,
                selectedPresetName = presetName
            )
            "TV & Media" -> cur.copy(
                eqBand250 = 2f,
                eqBand500 = 2f,
                eqBand1000 = 3f,
                eqBand2000 = 5f,
                eqBand4000 = 5f,
                eqBand8000 = 3f,
                vocalBoostLevel = 0.5f,
                noiseReductionLevel = 0.3f,
                selectedPresetName = presetName
            )
            "Outdoor / Nature" -> cur.copy(
                eqBand250 = -4f,
                eqBand500 = 0f,
                eqBand1000 = 2f,
                eqBand2000 = 4f,
                eqBand4000 = 5f,
                eqBand8000 = 6f,
                noiseReductionLevel = 0.7f,
                noiseEnvironment = NoiseEnvironment.OUTDOOR,
                selectedPresetName = presetName
            )
            "High Frequency Boost" -> cur.copy(
                eqBand250 = -3f,
                eqBand500 = 0f,
                eqBand1000 = 2f,
                eqBand2000 = 6f,
                eqBand4000 = 10f,
                eqBand8000 = 12f,
                vocalBoostLevel = 0.7f,
                selectedPresetName = presetName
            )
            else -> cur.copy(
                eqBand250 = 0f,
                eqBand500 = 0f,
                eqBand1000 = 0f,
                eqBand2000 = 0f,
                eqBand4000 = 0f,
                eqBand8000 = 0f,
                vocalBoostLevel = 0.3f,
                selectedPresetName = "Balanced Flat"
            )
        }
        updateSettings(updated)
    }

    // Audiometric Test Actions
    fun startAudiometricTest() {
        // Pause hearing aid during test to avoid feedback
        if (dspEngine.isRunning.value) {
            dspEngine.stop()
        }
        _testState.value = AudiometricTestState(
            isTesting = true,
            currentEar = TestEar.LEFT,
            currentFrequencyIndex = 0,
            currentDbHl = 30f,
            leftResults = mutableListOf(15f, 15f, 20f, 25f, 30f, 35f),
            rightResults = mutableListOf(15f, 20f, 20f, 30f, 35f, 40f),
            isComplete = false
        )
    }

    fun playCurrentTestTone() {
        val state = _testState.value
        val freq = frequencies[state.currentFrequencyIndex]
        pureToneGenerator.playTone(freq, state.currentDbHl, state.currentEar)
        _testState.value = state.copy(isPlayingTone = true)
    }

    fun stopTestTone() {
        pureToneGenerator.stopTone()
        _testState.value = _testState.value.copy(isPlayingTone = false)
    }

    fun adjustTestVolume(deltaDb: Float) {
        stopTestTone()
        val current = _testState.value.currentDbHl
        val newDb = (current + deltaDb).coerceIn(0f, 90f)
        _testState.value = _testState.value.copy(currentDbHl = newDb)
    }

    fun confirmThresholdAndNext() {
        stopTestTone()
        val s = _testState.value
        val currentFreqIdx = s.currentFrequencyIndex
        val currentEar = s.currentEar
        val recordedDb = s.currentDbHl

        if (currentEar == TestEar.LEFT) {
            s.leftResults[currentFreqIdx] = recordedDb
            if (currentFreqIdx < 5) {
                _testState.value = s.copy(
                    currentFrequencyIndex = currentFreqIdx + 1,
                    currentDbHl = 30f
                )
            } else {
                // Switch to Right Ear
                _testState.value = s.copy(
                    currentEar = TestEar.RIGHT,
                    currentFrequencyIndex = 0,
                    currentDbHl = 30f
                )
            }
        } else {
            s.rightResults[currentFreqIdx] = recordedDb
            if (currentFreqIdx < 5) {
                _testState.value = s.copy(
                    currentFrequencyIndex = currentFreqIdx + 1,
                    currentDbHl = 30f
                )
            } else {
                // Completed test!
                _testState.value = s.copy(isComplete = true, isTesting = false)
                saveAudiogramResult()
            }
        }
    }

    private fun saveAudiogramResult() {
        val s = _testState.value
        val left = HearingThresholds(
            freq250 = s.leftResults[0],
            freq500 = s.leftResults[1],
            freq1000 = s.leftResults[2],
            freq2000 = s.leftResults[3],
            freq4000 = s.leftResults[4],
            freq8000 = s.leftResults[5]
        )
        val right = HearingThresholds(
            freq250 = s.rightResults[0],
            freq500 = s.rightResults[1],
            freq1000 = s.rightResults[2],
            freq2000 = s.rightResults[3],
            freq4000 = s.rightResults[4],
            freq8000 = s.rightResults[5]
        )

        val result = AudiogramResult(
            profileName = "My Hearing Test",
            leftEarThresholds = left,
            rightEarThresholds = right
        )

        viewModelScope.launch {
            dao.insertAudiogram(result)
        }
    }

    /**
     * Prescriptive Clinical Audiogram to Equalizer & Volume compensation
     * Uses Half-Gain Rule (NAL-NL2 target formula): Gain = 0.5 * (HL - 15)
     */
    fun applyAudiogramToEqualizer(audiogram: AudiogramResult? = null) {
        val s = _testState.value
        val left = audiogram?.leftEarThresholds ?: HearingThresholds(
            s.leftResults[0], s.leftResults[1], s.leftResults[2],
            s.leftResults[3], s.leftResults[4], s.leftResults[5]
        )
        val right = audiogram?.rightEarThresholds ?: HearingThresholds(
            s.rightResults[0], s.rightResults[1], s.rightResults[2],
            s.rightResults[3], s.rightResults[4], s.rightResults[5]
        )

        // Calculate average hearing loss across both ears for 6 bands
        val gains = FloatArray(6)
        val lArr = left.toArray()
        val rArr = right.toArray()

        for (i in 0 until 6) {
            val avgLoss = (lArr[i] + rArr[i]) / 2f
            // Half-gain formula: Gain = (Loss - 15) * 0.45, capped at +14 dB
            val calculatedGain = ((avgLoss - 15f) * 0.45f).coerceIn(-4f, 14f)
            gains[i] = calculatedGain
        }

        // Calculate Left vs Right Ear Balance
        val leftAvgLoss = left.averageHearingLoss
        val rightAvgLoss = right.averageHearingLoss
        val lossDiff = (leftAvgLoss - rightAvgLoss)

        val leftVol = if (lossDiff > 0) 1.0f + (lossDiff * 0.015f).coerceAtMost(0.4f) else 1.0f
        val rightVol = if (lossDiff < 0) 1.0f + (-lossDiff * 0.015f).coerceAtMost(0.4f) else 1.0f

        val cur = settings.value ?: HearingAidSettings()
        updateSettings(
            cur.copy(
                eqBand250 = gains[0],
                eqBand500 = gains[1],
                eqBand1000 = gains[2],
                eqBand2000 = gains[3],
                eqBand4000 = gains[4],
                eqBand8000 = gains[5],
                leftVolume = leftVol,
                rightVolume = rightVol,
                selectedPresetName = "Audiogram Prescribed Curve"
            )
        )
    }

    // AI Voice Calibration
    fun startVoiceCalibration() {
        _isCalibratingVoice.value = true
        _calibrationProgress.value = 0f
        _calibrationResult.value = null

        viewModelScope.launch {
            val result = aiVoiceAnalyzer.recordAndCalibrateUserVoice(durationMs = 3500) { progress ->
                _calibrationProgress.value = progress
            }
            _calibrationResult.value = result
            _isCalibratingVoice.value = false

            // Automatically apply calibrated fundamental pitch & recommended damping
            val cur = settings.value ?: HearingAidSettings()
            updateSettings(
                cur.copy(
                    ownVoiceCancellationEnabled = true,
                    ownVoiceCancellationLevel = result.recommendedAttenuateLevel,
                    ownVoiceFundamentalPitch = result.fundamentalPitchHz
                )
            )
        }
    }

    fun cancelVoiceCalibration() {
        _isCalibratingVoice.value = false
    }

    fun openBluetoothSettings() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        getApplication<Application>().startActivity(intent)
    }

    fun unpairDevice(address: String) {
        deviceManager.unpairDevice(address)
    }

    override fun onCleared() {
        super.onCleared()
        pureToneGenerator.stopTone()
        deviceManager.release()
        transcriptionEngine.release()
    }
}
