package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.TealAccent

@Composable
fun WaveformVisualizer(
    samples: FloatArray,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0D1424))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val midY = height / 2f

            // Draw center baseline
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(0f, midY),
                end = Offset(width, midY),
                strokeWidth = 1f
            )

            if (!isActive || samples.isEmpty()) {
                // Idle pulse line
                drawLine(
                    color = CyanPrimary.copy(alpha = 0.3f),
                    start = Offset(0f, midY),
                    end = Offset(width, midY),
                    strokeWidth = 2.dp.toPx()
                )
                return@Canvas
            }

            val path = Path()
            val stepX = width / (samples.size - 1).coerceAtLeast(1)

            for (i in samples.indices) {
                val s = samples[i].coerceIn(-1f, 1f)
                val x = i * stepX
                // amplify visual height for clarity
                val y = midY + (s * (height * 0.45f))

                if (i == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            // Draw glowing path
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    listOf(
                        TealAccent,
                        CyanPrimary,
                        ElectricBlue
                    )
                ),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
