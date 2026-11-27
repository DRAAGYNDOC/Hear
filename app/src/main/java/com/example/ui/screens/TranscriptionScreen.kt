package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.speech.LanguageTranslator
import com.example.speech.LiveSubtitle
import com.example.speech.SupportedLanguage
import com.example.ui.HearingAidViewModel
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LeftEarBlue
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TranscriptionScreen(
    viewModel: HearingAidViewModel,
    modifier: Modifier = Modifier
) {
    val transcriptionEngine = viewModel.transcriptionEngine

    val isListening by transcriptionEngine.isListening.collectAsState()
    val currentSpokenText by transcriptionEngine.currentSpokenText.collectAsState()
    val currentTranslatedText by transcriptionEngine.currentTranslatedText.collectAsState()
    val subtitlesHistory by transcriptionEngine.subtitlesHistory.collectAsState()
    val sourceLang by transcriptionEngine.sourceLanguage.collectAsState()
    val targetLang by transcriptionEngine.targetLanguage.collectAsState()
    val isAutoTranslate by transcriptionEngine.isAutoTranslateEnabled.collectAsState()
    val isTtsHearEnabled by transcriptionEngine.isTtsHearEnabled.collectAsState()
    val isSpeakingTts by transcriptionEngine.isSpeakingTts.collectAsState()
    val fontSizeScale by transcriptionEngine.fontSizeScale.collectAsState()

    var testInputText by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Voice Subtitles & Translator",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Real-time speech to screen display & language translation",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                // Font Size Selector (Standard, Large, Huge)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceVariant)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FormatSize, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(16.dp))
                    IconButton(
                        onClick = {
                            val nextScale = when (fontSizeScale) {
                                1.0f -> 1.25f
                                1.25f -> 1.5f
                                else -> 1.0f
                            }
                            transcriptionEngine.setFontSizeScale(nextScale)
                        },
                        modifier = Modifier.size(32.dp).testTag("font_size_toggle")
                    ) {
                        Text(
                            text = when (fontSizeScale) {
                                1.0f -> "A"
                                1.25f -> "A+"
                                else -> "A++"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanPrimary
                        )
                    }
                }
            }
        }

        // Language Selectors Card (Spoken -> Translate To)
        item {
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
                            Icon(Icons.Default.Translate, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                            Text(text = "Languages (7 Supported)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }

                    // Spoken Language Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "1. Spoken Voice Language (Input)", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                        LanguageChipsRow(
                            selectedLang = sourceLang,
                            onLanguageSelected = { transcriptionEngine.setSourceLanguage(it) },
                            prefix = "src"
                        )
                    }

                    // Target Translation Language Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "2. Convert & Translate To (Screen & Earphones)", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                        LanguageChipsRow(
                            selectedLang = targetLang,
                            onLanguageSelected = { transcriptionEngine.setTargetLanguage(it) },
                            prefix = "tgt"
                        )
                    }

                    // Hear in Earphones Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (isSpeakingTts) Icons.Default.VolumeUp else Icons.Default.Headphones,
                                contentDescription = null,
                                tint = if (isSpeakingTts) AmberWarning else TealAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Hear Translation in Earphones (TTS)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isSpeakingTts) "Speaking in earphones..." else "Audio playback via Text-to-Speech",
                                    fontSize = 10.sp,
                                    color = if (isSpeakingTts) AmberWarning else TextSecondary
                                )
                            }
                        }

                        Switch(
                            checked = isTtsHearEnabled,
                            onCheckedChange = { transcriptionEngine.setTtsHearEnabled(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = TealAccent, checkedTrackColor = TealAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.testTag("hear_tts_switch")
                        )
                    }
                }
            }
        }

        // Live Voice To Screen Display (Hero Card)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = androidx.compose.foundation.BorderStroke(
                    2.dp,
                    if (isListening) CyanPrimary else DarkCardBorder
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Status Badge & Mic Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isListening) EmeraldGreen else TextSecondary)
                            )
                            Text(
                                text = if (isListening) "LIVE TRANSCRIPTION RUNNING" else "TAP MIC TO LISTEN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isListening) EmeraldGreen else TextSecondary
                            )
                        }

                        // Big Listening Mic Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(if (isListening) CyanPrimary else DarkSurfaceVariant)
                                .clickable { transcriptionEngine.toggleListening() }
                                .testTag("toggle_transcription_mic"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = "Toggle Speech Recognition",
                                tint = if (isListening) Color.Black else TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Live Recognized Text (Spoken)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF131E35))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "SPOKEN (${sourceLang.displayName}):",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyanPrimary
                            )
                        }

                        Text(
                            text = if (currentSpokenText.isNotBlank()) currentSpokenText else "Speak into the microphone... subtitles appear here in real-time.",
                            fontSize = (16 * fontSizeScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (currentSpokenText.isNotBlank()) TextPrimary else TextSecondary,
                            lineHeight = (22 * fontSizeScale).sp
                        )
                    }

                    // Live Translated Subtitle (Converted to target language)
                    if (isAutoTranslate) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1E293B).copy(alpha = 0.8f))
                                .border(1.dp, TealAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TRANSLATED (${targetLang.nativeName}):",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealAccent
                                )

                                if (currentTranslatedText.isNotBlank()) {
                                    IconButton(
                                        onClick = { transcriptionEngine.speakTranslation(currentTranslatedText, targetLang) },
                                        modifier = Modifier.size(28.dp).testTag("speak_current_translation")
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = "Hear translation", tint = TealAccent, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Text(
                                text = if (currentTranslatedText.isNotBlank()) currentTranslatedText else "Translation into ${targetLang.displayName} (${targetLang.nativeName}) will display here.",
                                fontSize = (18 * fontSizeScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentTranslatedText.isNotBlank()) TealAccent else TextSecondary,
                                lineHeight = (24 * fontSizeScale).sp
                            )
                        }
                    }
                }
            }
        }

        // Quick Spoken Phrases Bar
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Quick Assist Phrases (Tap to Transcribe & Speak)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(LanguageTranslator.quickPhrases) { phrase ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(DarkSurfaceVariant)
                                    .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
                                    .clickable {
                                        transcriptionEngine.processRecognizedText(phrase, isFinal = true)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("quick_phrase_$phrase")
                            ) {
                                Text(
                                    text = phrase,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    // Test Type Input for testing voice/translation without speaking
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = testInputText,
                            onValueChange = { testInputText = it },
                            placeholder = { Text("Type text to transcribe & translate...", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).testTag("transcribe_test_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurfaceVariant,
                                unfocusedContainerColor = DarkSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        IconButton(
                            onClick = {
                                if (testInputText.isNotBlank()) {
                                    transcriptionEngine.processRecognizedText(testInputText, isFinal = true)
                                    testInputText = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyanPrimary)
                                .testTag("send_test_transcribe")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                        }
                    }
                }
            }
        }

        // Subtitle Transcript History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Conversation Transcript History",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                if (subtitlesHistory.isNotEmpty()) {
                    IconButton(
                        onClick = { transcriptionEngine.clearSubtitles() },
                        modifier = Modifier.size(32.dp).testTag("clear_subtitles_button")
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear transcript", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        if (subtitlesHistory.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurface)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transcripts yet. Tap the microphone above or select a quick phrase to begin live transcription.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            items(subtitlesHistory) { subtitle ->
                SubtitleHistoryCard(
                    subtitle = subtitle,
                    fontSizeScale = fontSizeScale,
                    onSpeak = { text, lang -> transcriptionEngine.speakTranslation(text, lang) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LanguageChipsRow(
    selectedLang: SupportedLanguage,
    onLanguageSelected: (SupportedLanguage) -> Unit,
    prefix: String
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(SupportedLanguage.values()) { lang ->
            val isSelected = selectedLang == lang
            FilterChip(
                selected = isSelected,
                onClick = { onLanguageSelected(lang) },
                label = {
                    Text(
                        text = "${lang.displayName} (${lang.nativeName})",
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyanPrimary.copy(alpha = 0.25f),
                    selectedLabelColor = CyanPrimary
                ),
                modifier = Modifier.testTag("${prefix}_lang_${lang.name}")
            )
        }
    }
}

@Composable
private fun SubtitleHistoryCard(
    subtitle: LiveSubtitle,
    fontSizeScale: Float,
    onSpeak: (String, SupportedLanguage) -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("hh:mm:ss a", Locale.getDefault()) }
    val formattedTime = remember(subtitle.timestamp) { timeFormat.format(Date(subtitle.timestamp)) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyanPrimary.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = subtitle.sourceLanguage.displayName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanPrimary
                        )
                    }

                    if (subtitle.targetLanguage != null) {
                        Text(text = "➔", fontSize = 10.sp, color = TextSecondary)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(TealAccent.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = subtitle.targetLanguage.displayName,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealAccent
                            )
                        }
                    }
                }

                Text(
                    text = formattedTime,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }

            // Original Text
            Text(
                text = subtitle.originalText,
                fontSize = (14 * fontSizeScale).sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )

            // Translated Text
            if (!subtitle.translatedText.isNullOrBlank() && subtitle.targetLanguage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceVariant)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = subtitle.translatedText,
                        fontSize = (15 * fontSizeScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = TealAccent,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { onSpeak(subtitle.translatedText, subtitle.targetLanguage) },
                        modifier = Modifier.size(28.dp).testTag("speak_subtitle_${subtitle.id}")
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Speak translation", tint = TealAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
