package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

enum class MicSource(val title: String, val description: String) {
    PHONE_MIC("Phone Mic", "Uses high-sensitivity phone microphone. Best for meetings & TV."),
    EARBUD_MIC("Earbud Mic", "Uses microphone built into your Bluetooth earphone."),
    DUAL_MIC("Dual / Spatial", "Combines phone & earbud mics for 360° directional spatial capture.")
}

enum class NoiseEnvironment(val title: String, val iconName: String) {
    BALANCED("Balanced", "tune"),
    INDOOR("Indoor / Home", "home"),
    RESTAURANT("Restaurant / Cafe", "restaurant"),
    OUTDOOR("Outdoor / Traffic", "directions_car"),
    WIND_SUPPRESSION("Wind Reduction", "air")
}

@JsonClass(generateAdapter = true)
data class HearingThresholds(
    val freq250: Float = 10f,
    val freq500: Float = 15f,
    val freq1000: Float = 15f,
    val freq2000: Float = 20f,
    val freq4000: Float = 25f,
    val freq8000: Float = 30f
) {
    fun toArray(): FloatArray = floatArrayOf(freq250, freq500, freq1000, freq2000, freq4000, freq8000)
    
    val averageHearingLoss: Float
        get() = (freq500 + freq1000 + freq2000 + freq4000) / 4f

    val severityLabel: String
        get() = when {
            averageHearingLoss <= 20f -> "Normal Hearing"
            averageHearingLoss <= 40f -> "Mild Hearing Loss"
            averageHearingLoss <= 70f -> "Moderate Hearing Loss"
            averageHearingLoss <= 90f -> "Severe Hearing Loss"
            else -> "Profound Hearing Loss"
        }
}

@Entity(tableName = "audiogram_results")
data class AudiogramResult(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateEpoch: Long = System.currentTimeMillis(),
    val profileName: String = "Hearing Test",
    val leftEarThresholds: HearingThresholds = HearingThresholds(),
    val rightEarThresholds: HearingThresholds = HearingThresholds(),
    val notes: String = ""
)

@Entity(tableName = "hearing_settings")
data class HearingAidSettings(
    @PrimaryKey
    val id: Int = 1,
    val isEnabled: Boolean = false,
    val masterVolume: Float = 0.75f, // 0.0 to 1.5
    val leftVolume: Float = 1.0f,
    val rightVolume: Float = 1.0f,
    val micSource: MicSource = MicSource.PHONE_MIC,
    val noiseReductionLevel: Float = 0.5f, // 0.0 to 1.0
    val noiseEnvironment: NoiseEnvironment = NoiseEnvironment.BALANCED,
    val ownVoiceCancellationEnabled: Boolean = true,
    val ownVoiceCancellationLevel: Float = 0.7f, // 0.0 to 1.0
    val ownVoiceFundamentalPitch: Float = 140f, // Hz (user voice baseline)
    val vocalBoostLevel: Float = 0.4f, // 0.0 to 1.0
    val speechClarityEnabled: Boolean = true,
    val dynamicRangeCompression: Boolean = true,
    val acousticShockProtection: Boolean = true,
    // 6-Band Equalizer gains in dB (-12 dB to +15 dB)
    val eqBand250: Float = 0f,
    val eqBand500: Float = 1f,
    val eqBand1000: Float = 3f,
    val eqBand2000: Float = 5f,
    val eqBand4000: Float = 6f,
    val eqBand8000: Float = 3f,
    val selectedPresetName: String = "Speech Clarity"
)

data class EarphoneDeviceInfo(
    val name: String,
    val address: String,
    val isConnected: Boolean,
    val isWired: Boolean,
    val batteryLevel: Int = -1, // -1 if unknown, 0-100%
    val isLeftConnected: Boolean = true,
    val isRightConnected: Boolean = true,
    val leftBattery: Int = -1,
    val rightBattery: Int = -1
)

class HearingTypeConverters {
    private val moshi = Moshi.Builder().build()
    private val thresholdsAdapter = moshi.adapter(HearingThresholds::class.java)

    @TypeConverter
    fun fromHearingThresholds(thresholds: HearingThresholds?): String {
        return thresholds?.let { thresholdsAdapter.toJson(it) } ?: ""
    }

    @TypeConverter
    fun toHearingThresholds(json: String?): HearingThresholds {
        return if (!json.isNullOrEmpty()) {
            thresholdsAdapter.fromJson(json) ?: HearingThresholds()
        } else {
            HearingThresholds()
        }
    }

    @TypeConverter
    fun fromMicSource(value: MicSource): String = value.name

    @TypeConverter
    fun toMicSource(value: String): MicSource = try {
        MicSource.valueOf(value)
    } catch (e: Exception) {
        MicSource.PHONE_MIC
    }

    @TypeConverter
    fun fromNoiseEnvironment(value: NoiseEnvironment): String = value.name

    @TypeConverter
    fun toNoiseEnvironment(value: String): NoiseEnvironment = try {
        NoiseEnvironment.valueOf(value)
    } catch (e: Exception) {
        NoiseEnvironment.BALANCED
    }
}
