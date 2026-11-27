package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HearingAidSettings
import com.example.ui.HearingAidViewModel
import com.example.ui.components.EqBandSlider
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EqualizerScreen(
    viewModel: HearingAidViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val cur = settings ?: HearingAidSettings()

    val presets = listOf(
        "Speech Clarity",
        "Restaurant & Crowd",
        "TV & Media",
        "Outdoor / Nature",
        "High Frequency Boost",
        "Balanced Flat"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        Column {
            Text(
                text = "Voice Equalizer & Boost",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = "Tailor speech intelligibility, vocal formants, and frequency response",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }

        // Quick Presets Row
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                    Text(text = "Acoustic Presets", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.take(3).forEach { preset ->
                        val isSelected = cur.selectedPresetName == preset
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.applyPreset(preset) },
                            label = { Text(text = preset, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPrimary.copy(alpha = 0.25f),
                                selectedLabelColor = CyanPrimary
                            ),
                            modifier = Modifier.testTag("preset_$preset")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.drop(3).forEach { preset ->
                        val isSelected = cur.selectedPresetName == preset
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.applyPreset(preset) },
                            label = { Text(text = preset, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPrimary.copy(alpha = 0.25f),
                                selectedLabelColor = CyanPrimary
                            ),
                            modifier = Modifier.testTag("preset_$preset")
                        )
                    }
                }
            }
        }

        // 6-Band Graphic Equalizer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "6-Band Hearing Equalizer", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(text = cur.selectedPresetName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = CyanPrimary)
                }

                // 6 Vertical sliders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val bands = floatArrayOf(
                        cur.eqBand250, cur.eqBand500, cur.eqBand1000,
                        cur.eqBand2000, cur.eqBand4000, cur.eqBand8000
                    )
                    val labels = listOf("250Hz", "500Hz", "1kHz", "2kHz", "4kHz", "8kHz")

                    for (i in 0 until 6) {
                        EqBandSlider(
                            freqLabel = labels[i],
                            gainDb = bands[i],
                            onGainChanged = { newGain ->
                                val copy = bands.clone()
                                copy[i] = newGain
                                viewModel.setEqBands(copy)
                            },
                            modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                        )
                    }
                }
            }
        }

        // Vocal Boost & Speech Intelligibility Enhancers
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Vocal Formant Booster
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                            Text(text = "Vocal Formant Booster (2.8 kHz)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        Text(text = "${(cur.vocalBoostLevel * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AmberWarning)
                    }
                    Slider(
                        value = cur.vocalBoostLevel,
                        onValueChange = { viewModel.setVocalBoost(it) },
                        valueRange = 0f..1f,
                        modifier = Modifier.testTag("vocal_boost_slider"),
                        colors = SliderDefaults.colors(thumbColor = AmberWarning, activeTrackColor = AmberWarning)
                    )
                    Text(
                        text = "Amplifies human voice frequencies for effortless speech comprehension in meetings and conversations.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                // Speech Clarity Consonant Enhancer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Speech Clarity (Consonants)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = "Clarifies soft consonants (s, th, p, t) without increasing overall loudness", fontSize = 11.sp, color = TextSecondary)
                    }
                    Switch(
                        checked = cur.speechClarityEnabled,
                        onCheckedChange = { viewModel.setSpeechClarity(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = CyanPrimary, checkedTrackColor = CyanPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("speech_clarity_switch")
                    )
                }

                // Dynamic Range Compression
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Dynamic Range Compression", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = "Boosts distant whispers while keeping loud sounds comfortable", fontSize = 11.sp, color = TextSecondary)
                    }
                    Switch(
                        checked = cur.dynamicRangeCompression,
                        onCheckedChange = { viewModel.setDynamicRangeCompression(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = TealAccent, checkedTrackColor = TealAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("drc_switch")
                    )
                }

                // Safe Acoustic Shock Limiter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Acoustic Shock Protection", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                        Text(text = "Instantly clamps sudden loud spikes (doors slamming, dropped plates) to protect ears", fontSize = 11.sp, color = TextSecondary)
                    }
                    Switch(
                        checked = cur.acousticShockProtection,
                        onCheckedChange = { viewModel.setAcousticShockProtection(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldGreen, checkedTrackColor = EmeraldGreen.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("limiter_switch")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
