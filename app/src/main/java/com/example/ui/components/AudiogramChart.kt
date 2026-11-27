package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HearingThresholds
import com.example.ui.theme.LeftEarBlue
import com.example.ui.theme.RightEarRed
import com.example.ui.theme.TextSecondary

@Composable
fun AudiogramChart(
    leftThresholds: HearingThresholds,
    rightThresholds: HearingThresholds,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val frequencies = listOf("250", "500", "1k", "2k", "4k", "8k")
    val leftValues = leftThresholds.toArray()
    val rightValues = rightThresholds.toArray()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .padding(16.dp)
    ) {
        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pure-Tone Audiogram (dB HL)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Left Ear Legend
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(LeftEarBlue)
                    )
                    Text(text = "Left (X)", fontSize = 11.sp, color = LeftEarBlue, fontWeight = FontWeight.SemiBold)
                }

                // Right Ear Legend
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(RightEarRed)
                    )
                    Text(text = "Right (O)", fontSize = 11.sp, color = RightEarRed, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(top = 12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val paddingLeft = 35.dp.toPx()
                val paddingBottom = 22.dp.toPx()
                val paddingTop = 10.dp.toPx()
                val paddingRight = 15.dp.toPx()

                val chartWidth = size.width - paddingLeft - paddingRight
                val chartHeight = size.height - paddingTop - paddingBottom

                // Draw Hearing Loss Severity Background Zones
                // 0 - 20 dB: Normal
                val y0 = paddingTop
                val y20 = paddingTop + (20f / 90f) * chartHeight
                val y40 = paddingTop + (40f / 90f) * chartHeight
                val y70 = paddingTop + (70f / 90f) * chartHeight
                val y90 = paddingTop + chartHeight

                // Normal
                drawRect(
                    color = Color(0x1500E676),
                    topLeft = Offset(paddingLeft, y0),
                    size = Size(chartWidth, y20 - y0)
                )
                // Mild
                drawRect(
                    color = Color(0x15FFEB3B),
                    topLeft = Offset(paddingLeft, y20),
                    size = Size(chartWidth, y40 - y20)
                )
                // Moderate
                drawRect(
                    color = Color(0x15FF9800),
                    topLeft = Offset(paddingLeft, y40),
                    size = Size(chartWidth, y70 - y40)
                )
                // Severe
                drawRect(
                    color = Color(0x15F44336),
                    topLeft = Offset(paddingLeft, y70),
                    size = Size(chartWidth, y90 - y70)
                )

                // Grid Lines - Horizontal (dB HL: 0, 20, 40, 60, 80)
                val dbSteps = listOf(0, 20, 40, 60, 80)
                for (db in dbSteps) {
                    val y = paddingTop + (db.toFloat() / 90f) * chartHeight
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(paddingLeft, y),
                        end = Offset(size.width - paddingRight, y),
                        strokeWidth = 1f
                    )

                    // Draw dB text label
                    val textLayout = textMeasurer.measure(
                        text = "$db",
                        style = TextStyle(color = TextSecondary, fontSize = 9.sp)
                    )
                    drawText(
                        textLayoutResult = textLayout,
                        topLeft = Offset(paddingLeft - textLayout.size.width - 4.dp.toPx(), y - (textLayout.size.height / 2))
                    )
                }

                // Grid Lines - Vertical & Frequency Labels
                val colWidth = chartWidth / (frequencies.size - 1)
                for (i in frequencies.indices) {
                    val x = paddingLeft + i * colWidth
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(x, paddingTop),
                        end = Offset(x, paddingTop + chartHeight),
                        strokeWidth = 1f
                    )

                    val textLayout = textMeasurer.measure(
                        text = frequencies[i],
                        style = TextStyle(color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                    )
                    drawText(
                        textLayoutResult = textLayout,
                        topLeft = Offset(x - (textLayout.size.width / 2), paddingTop + chartHeight + 4.dp.toPx())
                    )
                }

                // Function to compute point offset
                fun getOffset(index: Int, dbHl: Float): Offset {
                    val x = paddingLeft + index * colWidth
                    val y = paddingTop + (dbHl.coerceIn(0f, 90f) / 90f) * chartHeight
                    return Offset(x, y)
                }

                // Draw Left Ear Path & 'X' markers
                val leftPath = Path()
                for (i in leftValues.indices) {
                    val pt = getOffset(i, leftValues[i])
                    if (i == 0) leftPath.moveTo(pt.x, pt.y) else leftPath.lineTo(pt.x, pt.y)
                }
                drawPath(
                    path = leftPath,
                    color = LeftEarBlue,
                    style = Stroke(width = 2.dp.toPx())
                )
                for (i in leftValues.indices) {
                    val pt = getOffset(i, leftValues[i])
                    val xSize = 4.dp.toPx()
                    drawLine(LeftEarBlue, Offset(pt.x - xSize, pt.y - xSize), Offset(pt.x + xSize, pt.y + xSize), strokeWidth = 2.dp.toPx())
                    drawLine(LeftEarBlue, Offset(pt.x + xSize, pt.y - xSize), Offset(pt.x - xSize, pt.y + xSize), strokeWidth = 2.dp.toPx())
                }

                // Draw Right Ear Path & 'O' markers
                val rightPath = Path()
                for (i in rightValues.indices) {
                    val pt = getOffset(i, rightValues[i])
                    if (i == 0) rightPath.moveTo(pt.x, pt.y) else rightPath.lineTo(pt.x, pt.y)
                }
                drawPath(
                    path = rightPath,
                    color = RightEarRed,
                    style = Stroke(width = 2.dp.toPx())
                )
                for (i in rightValues.indices) {
                    val pt = getOffset(i, rightValues[i])
                    drawCircle(color = RightEarRed, radius = 4.dp.toPx(), center = pt, style = Stroke(width = 2.dp.toPx()))
                }
            }
        }

        // Hearing Loss Status Summary Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Left Ear: ${leftThresholds.severityLabel}",
                fontSize = 11.sp,
                color = LeftEarBlue,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Right Ear: ${rightThresholds.severityLabel}",
                fontSize = 11.sp,
                color = RightEarRed,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
