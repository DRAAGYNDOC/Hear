package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TestEar
import com.example.data.HearingThresholds
import com.example.ui.HearingAidViewModel
import com.example.ui.components.AudiogramChart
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
fun AudiometricTestScreen(
    viewModel: HearingAidViewModel,
    modifier: Modifier = Modifier
) {
    val testState by viewModel.testState.collectAsState()
    val allAudiograms by viewModel.allAudiograms.collectAsState()

    val freqLabels = listOf("250 Hz", "500 Hz", "1,000 Hz", "2,000 Hz", "4,000 Hz", "8,000 Hz")

    val currentLeftThresholds = HearingThresholds(
        freq250 = testState.leftResults.getOrElse(0) { 15f },
        freq500 = testState.leftResults.getOrElse(1) { 15f },
        freq1000 = testState.leftResults.getOrElse(2) { 20f },
        freq2000 = testState.leftResults.getOrElse(3) { 25f },
        freq4000 = testState.leftResults.getOrElse(4) { 30f },
        freq8000 = testState.leftResults.getOrElse(5) { 35f }
    )

    val currentRightThresholds = HearingThresholds(
        freq250 = testState.rightResults.getOrElse(0) { 15f },
        freq500 = testState.rightResults.getOrElse(1) { 20f },
        freq1000 = testState.rightResults.getOrElse(2) { 20f },
        freq2000 = testState.rightResults.getOrElse(3) { 30f },
        freq4000 = testState.rightResults.getOrElse(4) { 35f },
        freq8000 = testState.rightResults.getOrElse(5) { 40f }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column {
            Text(
                text = "Audiometric Hearing Test",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = "Clinical pure-tone test across 250Hz - 8kHz to build your custom hearing curve",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }

        // Live Interactive Audiogram Chart
        AudiogramChart(
            leftThresholds = currentLeftThresholds,
            rightThresholds = currentRightThresholds
        )

        if (!testState.isTesting) {
            // Start Test Card & Auto Apply Button
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Calibrate Hearing Aid to Your Ears",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Take a 2-minute hearing test with your earphones in a quiet room. AcuHear will calculate the exact clinical compensation curve to restore high-frequency sounds and speech intelligibility.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.startAudiometricTest() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = Color.Black),
                            modifier = Modifier.weight(1f).testTag("start_test_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Hearing, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Start Hearing Test", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.applyAudiogramToEqualizer() },
                            colors = ButtonDefaults.buttonColors(containerColor = TealAccent, contentColor = Color.Black),
                            modifier = Modifier.weight(1f).testTag("apply_audiogram_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Apply to EQ", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Live Audiometry Testing Interactive Console
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(2.dp, if (testState.currentEar == TestEar.LEFT) LeftEarBlue else RightEarRed)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Current Ear Badge
                    val earColor = if (testState.currentEar == TestEar.LEFT) LeftEarBlue else RightEarRed
                    val earLabel = if (testState.currentEar == TestEar.LEFT) "LEFT EAR TESTING" else "RIGHT EAR TESTING"

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(earColor.copy(alpha = 0.2f))
                            .border(1.dp, earColor, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(text = earLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = earColor)
                    }

                    // Current Testing Frequency
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Testing Frequency: ${freqLabels[testState.currentFrequencyIndex]}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Frequency ${testState.currentFrequencyIndex + 1} of 6",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    // Decibel Level Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.adjustTestVolume(-5f) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(DarkSurfaceVariant)
                                .testTag("test_volume_minus")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease volume", tint = TextPrimary)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${testState.currentDbHl.toInt()} dB HL",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = earColor
                            )
                            Text(text = "Hearing Level", fontSize = 11.sp, color = TextSecondary)
                        }

                        IconButton(
                            onClick = { viewModel.adjustTestVolume(+5f) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(DarkSurfaceVariant)
                                .testTag("test_volume_plus")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase volume", tint = TextPrimary)
                        }
                    }

                    // Play Pure Tone Button
                    Button(
                        onClick = {
                            if (testState.isPlayingTone) viewModel.stopTestTone() else viewModel.playCurrentTestTone()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (testState.isPlayingTone) AmberWarning else earColor,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("play_test_tone_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (testState.isPlayingTone) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (testState.isPlayingTone) "Tone Playing... (Tap to Pause)" else "Play Tone in ${if (testState.currentEar == TestEar.LEFT) "Left" else "Right"} Ear",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // "I Hear This Tone" Confirmation Button
                    Button(
                        onClick = { viewModel.confirmThresholdAndNext() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("confirm_threshold_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "I Hear This Tone (Confirm & Next)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Test History & Saved Profiles
        if (allAudiograms.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Saved Audiograms", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    allAudiograms.take(3).forEach { audiogram ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceVariant)
                                .clickable { viewModel.applyAudiogramToEqualizer(audiogram) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = audiogram.profileName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(
                                    text = "L: ${audiogram.leftEarThresholds.severityLabel} • R: ${audiogram.rightEarThresholds.severityLabel}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            Text(text = "Apply EQ >", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
