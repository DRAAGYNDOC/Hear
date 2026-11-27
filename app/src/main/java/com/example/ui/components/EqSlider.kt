package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun EqBandSlider(
    freqLabel: String,
    gainDb: Float,
    onGainChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131B2E))
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Gain display in dB (+6 dB, -2 dB)
        val formattedGain = if (gainDb > 0) "+${gainDb.roundToInt()} dB" else "${gainDb.roundToInt()} dB"
        Text(
            text = formattedGain,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (gainDb > 0) CyanPrimary else if (gainDb < 0) Color(0xFFFF8A80) else TextSecondary
        )

        // Vertical Slider using rotated Box
        Box(
            modifier = Modifier
                .height(130.dp)
                .width(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Slider(
                value = gainDb,
                onValueChange = onGainChanged,
                valueRange = -12f..15f,
                modifier = Modifier
                    .rotate(-90f)
                    .width(130.dp)
                    .testTag("eq_slider_$freqLabel"),
                colors = SliderDefaults.colors(
                    thumbColor = CyanPrimary,
                    activeTrackColor = CyanPrimary,
                    inactiveTrackColor = Color(0xFF1E293B)
                )
            )
        }

        // Frequency Label (250Hz, 1kHz, etc.)
        Text(
            text = freqLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}
