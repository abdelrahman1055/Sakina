package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MoodEntry
import com.example.data.SleepEntry

@Composable
fun SleepBarChart(
    sleepEntries: List<SleepEntry>,
    isMonthly: Boolean,
    emptyText: String,
    modifier: Modifier = Modifier
) {
    val count = if (isMonthly) 30 else 7
    val data = sleepEntries.take(count).reversed()

    if (data.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(190.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val tealColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .padding(top = 8.dp)
    ) {
        val padStart = 34.dp.toPx()
        val padEnd = 10.dp.toPx()
        val padTop = 12.dp.toPx()
        val padBottom = 26.dp.toPx()
        val chartW = (size.width - padStart - padEnd).coerceAtLeast(10f)
        val chartH = (size.height - padTop - padBottom).coerceAtLeast(10f)
        val maxHours = 12f

        listOf(0, 4, 8, 12).forEach { hr ->
            val y = padTop + chartH - (hr / maxHours) * chartH
            drawLine(
                color = gridColor,
                start = Offset(padStart, y),
                end = Offset(size.width - padEnd, y),
                strokeWidth = 1.dp.toPx()
            )
            drawHourLabel(textMeasurer, "${hr}h", Offset(2.dp.toPx(), y - 8.dp.toPx()), labelColor)
        }

        val step = chartW / data.size
        val barW = (step * 0.58f).coerceIn(4.dp.toPx(), 28.dp.toPx())

        data.forEachIndexed { idx, entry ->
            val hrs = entry.durationHours.coerceIn(0f, maxHours)
            val barH = (hrs / maxHours) * chartH
            val x = padStart + idx * step + (step - barW) / 2f
            val y = padTop + chartH - barH

            drawRoundRect(
                brush = Brush.verticalGradient(listOf(primaryColor, tealColor.copy(alpha = 0.55f))),
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            // Quality dot overlay (1..5 mapped across chartH)
            val qY = padTop + chartH - (entry.quality.coerceIn(1, 5) / 5f) * chartH
            drawCircle(
                color = tealColor,
                radius = 3.5.dp.toPx(),
                center = Offset(x + barW / 2f, qY)
            )

            if (!isMonthly || idx % 5 == 0 || idx == data.lastIndex) {
                val shortDate = if (entry.dateIso.length >= 10) entry.dateIso.substring(5) else entry.dateIso
                drawHourLabel(
                    textMeasurer,
                    shortDate,
                    Offset((x + barW / 2f - 14.dp.toPx()).coerceAtLeast(padStart), size.height - 18.dp.toPx()),
                    labelColor
                )
            }
        }
    }
}

@Composable
fun MoodAnxietyChart(
    moodEntries: List<MoodEntry>,
    moodLabel: String,
    anxietyLabel: String,
    emptyText: String,
    modifier: Modifier = Modifier
) {
    val data = moodEntries.take(14).reversed()

    if (data.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(175.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val moodColor = MaterialTheme.colorScheme.secondary
    val anxietyColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = moodColor, label = moodLabel)
            LegendDot(color = anxietyColor, label = anxietyLabel)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val padH = 14.dp.toPx()
            val padV = 14.dp.toPx()
            val w = (size.width - padH * 2).coerceAtLeast(10f)
            val h = (size.height - padV * 2).coerceAtLeast(10f)

            for (i in 0..4) {
                val y = padV + (i / 4f) * h
                drawLine(gridColor, Offset(padH, y), Offset(size.width - padH, y), 1.dp.toPx())
            }

            fun plotSeries(values: List<Float>, maxVal: Float, color: Color) {
                val path = Path()
                values.forEachIndexed { idx, v ->
                    val x = if (values.size == 1) padH + w / 2f else padH + (idx.toFloat() / (values.size - 1)) * w
                    val y = padV + h - (v / maxVal) * h
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )
                values.forEachIndexed { idx, v ->
                    val x = if (values.size == 1) padH + w / 2f else padH + (idx.toFloat() / (values.size - 1)) * w
                    val y = padV + h - (v / maxVal) * h
                    drawCircle(color = color, radius = 4.dp.toPx(), center = Offset(x, y))
                }
            }

            plotSeries(data.map { it.moodScore.toFloat() }, 5f, moodColor)
            plotSeries(data.map { it.anxietyLevel.toFloat() }, 10f, anxietyColor)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(color = color, shape = CircleShape, modifier = Modifier.size(10.dp)) {}
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHourLabel(
    measurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    color: Color
) {
    val result = measurer.measure(
        text = text,
        style = TextStyle(color = color, fontSize = 10.sp)
    )
    drawText(result, topLeft = topLeft)
}
