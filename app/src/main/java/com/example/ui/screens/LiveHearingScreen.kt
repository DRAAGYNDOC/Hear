package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HearingAidSettings
import com.example.data.MicSource
import com.example.data.NoiseEnvironment
import com.example.ui.AppNavTab
import com.example.ui.HearingAidViewModel
import com.example.ui.components.AiVoiceCalibrationDialog
import com.example.ui.components.DecibelMeterBar
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LeftEarBlue
import com.example.ui.theme.RightEarRed
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LiveHearingScreen(
    viewModel: HearingAidViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val decibels by viewModel.currentDecibels.collectAsState()
    val waveform by viewModel.waveformSamples.collectAsState()
    val isUserSpeaking by viewModel.isUserSpeaking.collectAsState()
    val connectedDevice by viewModel.connectedDevice.collectAsState()

    var showVoiceCalibrationDialog by remember { mutableStateOf(false) }
    val isCalibrating by viewModel.isCalibratingVoice.collectAsState()
    val calibrationProgress by viewModel.calibrationProgress.collectAsState()
    val calibrationResult by viewModel.calibrationResult.collectAsState()

    val transcriptionEngine = viewModel.transcriptionEngine
    val isTranscribing by transcriptionEngine.isListening.collectAsState()
    val liveSpokenText by transcriptionEngine.currentSpokenText.collectAsState()
    val liveTranslatedText by transcriptionEngine.currentTranslatedText.collectAsState()
    val targetLang by transcriptionEngine.targetLanguage.collectAsState()

    val currentSettings = settings ?: HearingAidSettings()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header & Earphones Battery Status Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AcuHear",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = if (isRunning) "Active Hearing Enhancement" else "Tap power to start",
                    fontSize = 12.sp,
                    color = if (isRunning) EmeraldGreen else TextSecondary
                )
            }

            // Earphone Connection & Battery Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (connectedDevice?.isWired == true) Icons.Default.Headphones else Icons.Default.Bluetooth,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (connectedDevice != null) {
                            if (connectedDevice?.batteryLevel ?: -1 > 0) "${connectedDevice?.batteryLevel}%" else "Connected"
                        } else "No Earphones",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (connectedDevice?.batteryLevel ?: -1 > 0) {
                        Icon(
                            imageVector = Icons.Default.BatteryChargingFull,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Hero Power Button & Live Status
        HeroPowerButton(
            isRunning = isRunning,
            onToggle = { viewModel.toggleHearingAid() }
        )

        // Real-Time Waveform & Sound Meter
        WaveformVisualizer(
            samples = waveform,
            isActive = isRunning
        )

        DecibelMeterBar(
            currentDecibels = decibels,
            isUserSpeaking = isUserSpeaking
        )

        // Live Voice to Screen Subtitles Quick Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.selectTab(AppNavTab.TRANSCRIPTION) }
                .testTag("live_hearing_subtitle_banner"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1B2A)),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (isTranscribing) CyanPrimary else DarkCardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isTranscribing) CyanPrimary.copy(alpha = 0.2f) else DarkSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Subtitles,
                            contentDescription = null,
                            tint = if (isTranscribing) CyanPrimary else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "LIVE VOICE SUBTITLES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isTranscribing) CyanPrimary else TextSecondary
                            )
                            if (isTranscribing) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(EmeraldGreen))
                            }
                        }

                        Text(
                            text = when {
                                liveSpokenText.isNotBlank() -> liveSpokenText
                                liveTranslatedText.isNotBlank() -> "(${targetLang.displayName}) $liveTranslatedText"
                                else -> "Tap to open real-time speech captions & 7-language translator"
                            },
                            fontSize = 12.sp,
                            fontWeight = if (liveSpokenText.isNotBlank()) FontWeight.Bold else FontWeight.Normal,
                            color = if (liveSpokenText.isNotBlank()) TextPrimary else TextSecondary,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = { transcriptionEngine.toggleListening() },
                    modifier = Modifier.size(36.dp).testTag("quick_toggle_transcribe_mic")
                ) {
                    Icon(
                        imageVector = if (isTranscribing) Icons.Default.Mic else Icons.Default.MicOff,
                        contentDescription = "Toggle mic transcription",
                        tint = if (isTranscribing) CyanPrimary else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 1. Microphone Source Selector
        MicSourceCard(
            selectedSource = currentSettings.micSource,
            onSourceSelected = { viewModel.setMicSource(it) }
        )

        // 2. Surrounding Noise Cancellation (ANC)
        NoiseCancellationCard(
            level = currentSettings.noiseReductionLevel,
            environment = currentSettings.noiseEnvironment,
            onLevelChanged = { viewModel.setNoiseCancellationLevel(it) },
            onEnvironmentChanged = { viewModel.setNoiseEnvironment(it) }
        )

        // 3. AI Own Voice Cancellation (Self-Voice Attenuation)
        OwnVoiceCancellationCard(
            enabled = currentSettings.ownVoiceCancellationEnabled,
            level = currentSettings.ownVoiceCancellationLevel,
            isSpeaking = isUserSpeaking,
            onToggle = { viewModel.setOwnVoiceCancellation(it, currentSettings.ownVoiceCancellationLevel) },
            onLevelChanged = { viewModel.setOwnVoiceCancellation(currentSettings.ownVoiceCancellationEnabled, it) },
            onOpenCalibration = { showVoiceCalibrationDialog = true }
        )

        // 4. Master Volume & Left/Right Balance Card
        VolumeBalanceCard(
            masterVolume = currentSettings.masterVolume,
            leftVolume = currentSettings.leftVolume,
            rightVolume = currentSettings.rightVolume,
            onMasterChanged = { viewModel.setMasterVolume(it) },
            onLeftChanged = { viewModel.setLeftVolume(it) },
            onRightChanged = { viewModel.setRightVolume(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showVoiceCalibrationDialog) {
        AiVoiceCalibrationDialog(
            isCalibrating = isCalibrating,
            progress = calibrationProgress,
            result = calibrationResult,
            onStartCalibration = { viewModel.startVoiceCalibration() },
            onDismiss = {
                viewModel.cancelVoiceCalibration()
                showVoiceCalibrationDialog = false
            }
        )
    }
}

@Composable
private fun HeroPowerButton(
    isRunning: Boolean,
    onToggle: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val buttonColor by animateColorAsState(
        targetValue = if (isRunning) CyanPrimary else Color(0xFF1E293B),
        label = "button_color"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .then(
                        if (isRunning) {
                            Modifier.background(Brush.radialGradient(listOf(CyanPrimary.copy(alpha = 0.3f), Color.Transparent)))
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(buttonColor)
                        .clickable { onToggle() }
                        .testTag("hearing_aid_power_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Toggle Hearing Aid",
                        tint = if (isRunning) Color.Black else Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isRunning) "HEARING AID ACTIVE" else "HEARING AID OFF",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isRunning) CyanPrimary else TextSecondary
                )
                Text(
                    text = if (isRunning) "DSP Low-Latency Filter Pipeline Running" else "Tap above to turn your earphones into a smart hearing aid",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun MicSourceCard(
    selectedSource: MicSource,
    onSourceSelected: (MicSource) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                Text(text = "1. Microphone Input Source", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MicSource.values().forEach { source ->
                    val isSelected = selectedSource == source
                    val chipBg = if (isSelected) CyanPrimary.copy(alpha = 0.2f) else DarkSurfaceVariant
                    val chipBorder = if (isSelected) CyanPrimary else DarkCardBorder

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(chipBg)
                            .border(1.dp, chipBorder, RoundedCornerShape(12.dp))
                            .clickable { onSourceSelected(source) }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                            .testTag("mic_source_${source.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = when (source) {
                                    MicSource.PHONE_MIC -> Icons.Default.SettingsVoice
                                    MicSource.EARBUD_MIC -> Icons.Default.Headphones
                                    MicSource.DUAL_MIC -> Icons.Default.Tune
                                },
                                contentDescription = null,
                                tint = if (isSelected) CyanPrimary else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = source.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) CyanPrimary else TextPrimary
                            )
                        }
                    }
                }
            }

            Text(
                text = selectedSource.description,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun NoiseCancellationCard(
    level: Float,
    environment: NoiseEnvironment,
    onLevelChanged: (Float) -> Unit,
    onEnvironmentChanged: (NoiseEnvironment) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Air, contentDescription = null, tint = TealAccent, modifier = Modifier.size(20.dp))
                    Text(text = "2. Surrounding Noise Cancellation", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Text(text = "${(level * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TealAccent)
            }

            Slider(
                value = level,
                onValueChange = onLevelChanged,
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth().testTag("noise_cancellation_slider"),
                colors = SliderDefaults.colors(thumbColor = TealAccent, activeTrackColor = TealAccent)
            )

            // Environment Mode Selector
            Text(text = "Environment Profile", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NoiseEnvironment.values().take(4).forEach { env ->
                    val isSelected = environment == env
                    FilterChip(
                        selected = isSelected,
                        onClick = { onEnvironmentChanged(env) },
                        label = { Text(text = env.title.split("/")[0].trim(), fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TealAccent.copy(alpha = 0.2f),
                            selectedLabelColor = TealAccent
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun OwnVoiceCancellationCard(
    enabled: Boolean,
    level: Float,
    isSpeaking: Boolean,
    onToggle: (Boolean) -> Unit,
    onLevelChanged: (Float) -> Unit,
    onOpenCalibration: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                    Column {
                        Text(text = "3. AI Own Voice Cancellation", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = "Prevents hearing your own voice echo/occlusion", fontSize = 11.sp, color = TextSecondary)
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(checkedThumbColor = CyanPrimary, checkedTrackColor = CyanPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.testTag("own_voice_switch")
                )
            }

            if (enabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Own Voice Attenuation Level", fontSize = 12.sp, color = TextSecondary)
                    Text(text = "${(level * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
                }

                Slider(
                    value = level,
                    onValueChange = onLevelChanged,
                    valueRange = 0f..1f,
                    modifier = Modifier.fillMaxWidth().testTag("own_voice_slider"),
                    colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary)
                )

                // Calibration action button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F172A))
                        .clickable { onOpenCalibration() }
                        .padding(12.dp)
                        .testTag("calibrate_voice_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                            Text(text = "Calibrate My Voice Timbre (AI)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                        Text(text = "Calibrate >", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmberWarning)
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumeBalanceCard(
    masterVolume: Float,
    leftVolume: Float,
    rightVolume: Float,
    onMasterChanged: (Float) -> Unit,
    onLeftChanged: (Float) -> Unit,
    onRightChanged: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Master Volume
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                    Text(text = "Master Hearing Volume", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Text(text = "${(masterVolume * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
            }

            Slider(
                value = masterVolume,
                onValueChange = onMasterChanged,
                valueRange = 0f..1.5f,
                modifier = Modifier.fillMaxWidth().testTag("master_volume_slider"),
                colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary)
            )

            // Per Ear Balance Sliders
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Left Ear
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Left Ear", fontSize = 12.sp, color = LeftEarBlue, fontWeight = FontWeight.Bold)
                        Text(text = "${(leftVolume * 100).toInt()}%", fontSize = 12.sp, color = TextSecondary)
                    }
                    Slider(
                        value = leftVolume,
                        onValueChange = onLeftChanged,
                        valueRange = 0f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = LeftEarBlue, activeTrackColor = LeftEarBlue)
                    )
                }

                // Right Ear
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Right Ear", fontSize = 12.sp, color = RightEarRed, fontWeight = FontWeight.Bold)
                        Text(text = "${(rightVolume * 100).toInt()}%", fontSize = 12.sp, color = TextSecondary)
                    }
                    Slider(
                        value = rightVolume,
                        onValueChange = onRightChanged,
                        valueRange = 0f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = RightEarRed, activeTrackColor = RightEarRed)
                    )
                }
            }
        }
    }
}
