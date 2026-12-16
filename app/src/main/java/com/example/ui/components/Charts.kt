package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AssessmentResult
import com.example.data.MoodEntry
import com.example.data.SleepEntry
import kotlin.math.abs

@Composable
fun SleepBarChart(
    sleepEntries: List<SleepEntry>,
    isMonthly: Boolean,
    emptyText: String,
    tapHint: String = "",
    modifier: Modifier = Modifier
) {
    val count = if (isMonthly) 30 else 7
    val data = remember(sleepEntries, count) { sleepEntries.take(count).reversed() }
    var selectedIdx by remember(data) { mutableIntStateOf(-1) }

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
    val highlightColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()

    Column(modifier = modifier.fillMaxWidth()) {
        val selected = data.getOrNull(selectedIdx)
        if (selected != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text(
                    text = "${selected.dateIso} • ${selected.durationHours}h • Q ${selected.quality}/5",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        } else if (tapHint.isNotBlank()) {
            Text(
                text = tapHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .padding(top = 8.dp)
                .semantics {
                    contentDescription = data.lastOrNull()?.let {
                        "${it.dateIso}: ${it.durationHours}h, quality ${it.quality}/5"
                    } ?: emptyText
                }
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        val padStart = 38.dp.toPx()
                        val padEnd = 10.dp.toPx()
                        val chartW = (size.width - padStart - padEnd).coerceAtLeast(10f)
                        val step = chartW / data.size
                        val idx = ((offset.x - padStart) / step).toInt().coerceIn(0, data.lastIndex)
                        selectedIdx = if (selectedIdx == idx) -1 else idx
                    }
                }
        ) {
            val padStart = 38.dp.toPx()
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
                drawChartLabel(textMeasurer, "${hr}h", Offset(2.dp.toPx(), y - 8.dp.toPx()), labelColor)
            }

            val step = chartW / data.size
            val barW = (step * 0.58f).coerceIn(4.dp.toPx(), 28.dp.toPx())

            data.forEachIndexed { idx, entry ->
                val hrs = entry.durationHours.coerceIn(0f, maxHours)
                val barH = (hrs / maxHours) * chartH
                val x = padStart + idx * step + (step - barW) / 2f
                val y = padTop + chartH - barH
                val isSelected = idx == selectedIdx

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        if (isSelected) listOf(tealColor, primaryColor)
                        else listOf(primaryColor, tealColor.copy(alpha = 0.55f))
                    ),
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                val qY = padTop + chartH - (entry.quality.coerceIn(1, 5) / 5f) * chartH
                drawCircle(
                    color = if (isSelected) highlightColor else tealColor,
                    radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                    center = Offset(x + barW / 2f, qY)
                )

                if (!isMonthly || idx % 5 == 0 || idx == data.lastIndex) {
                    val shortDate = if (entry.dateIso.length >= 10) entry.dateIso.substring(5) else entry.dateIso
                    drawChartLabel(
                        textMeasurer,
                        shortDate,
                        Offset((x + barW / 2f - 14.dp.toPx()).coerceAtLeast(padStart), size.height - 18.dp.toPx()),
                        labelColor
                    )
                }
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
    tapHint: String = "",
    modifier: Modifier = Modifier
) {
    val data = remember(moodEntries) { moodEntries.take(14).reversed() }
    var selectedIdx by remember(data) { mutableIntStateOf(-1) }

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
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = moodColor, label = moodLabel)
            LegendDot(color = anxietyColor, label = anxietyLabel)
        }
        val selected = data.getOrNull(selectedIdx)
        if (selected != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${selected.dateIso} • Mood ${selected.moodScore}/5 • Anxiety ${selected.anxietyLevel}/10 • Energy ${selected.energyLevel}/10",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        } else if (tapHint.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tapHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .semantics {
                    contentDescription = data.lastOrNull()?.let {
                        "${it.dateIso}: mood ${it.moodScore}/5, anxiety ${it.anxietyLevel}/10"
                    } ?: emptyText
                }
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        val padStart = 28.dp.toPx()
                        val padEnd = 12.dp.toPx()
                        val w = (size.width - padStart - padEnd).coerceAtLeast(10f)
                        val closest = data.indices.minByOrNull { idx ->
                            val x = if (data.size == 1) padStart + w / 2f else padStart + (idx.toFloat() / (data.size - 1)) * w
                            abs(x - offset.x)
                        } ?: -1
                        selectedIdx = if (selectedIdx == closest) -1 else closest
                    }
                }
        ) {
            val padStart = 28.dp.toPx()
            val padEnd = 12.dp.toPx()
            val padTop = 12.dp.toPx()
            val padBottom = 24.dp.toPx()
            val w = (size.width - padStart - padEnd).coerceAtLeast(10f)
            val h = (size.height - padTop - padBottom).coerceAtLeast(10f)

            listOf(0, 5, 10).forEach { yTick ->
                val y = padTop + h - (yTick / 10f) * h
                drawLine(gridColor, Offset(padStart, y), Offset(size.width - padEnd, y), 1.dp.toPx())
                drawChartLabel(textMeasurer, "$yTick", Offset(2.dp.toPx(), y - 8.dp.toPx()), labelColor)
            }

            fun plotSeries(values: List<Float>, maxVal: Float, color: Color) {
                val path = Path()
                values.forEachIndexed { idx, v ->
                    val x = if (values.size == 1) padStart + w / 2f else padStart + (idx.toFloat() / (values.size - 1)) * w
                    val y = padTop + h - (v / maxVal) * h
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )
                values.forEachIndexed { idx, v ->
                    val x = if (values.size == 1) padStart + w / 2f else padStart + (idx.toFloat() / (values.size - 1)) * w
                    val y = padTop + h - (v / maxVal) * h
                    drawCircle(
                        color = color,
                        radius = if (idx == selectedIdx) 6.dp.toPx() else 4.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }

            plotSeries(data.map { it.moodScore.toFloat() }, 5f, moodColor)
            plotSeries(data.map { it.anxietyLevel.toFloat() }, 10f, anxietyColor)

            if (data.isNotEmpty()) {
                val firstDate = data.first().dateIso.let { if (it.length >= 10) it.substring(5) else it }
                val lastDate = data.last().dateIso.let { if (it.length >= 10) it.substring(5) else it }
                drawChartLabel(textMeasurer, firstDate, Offset(padStart, size.height - 18.dp.toPx()), labelColor)
                if (data.size > 1) {
                    drawChartLabel(textMeasurer, lastDate, Offset(size.width - padEnd - 34.dp.toPx(), size.height - 18.dp.toPx()), labelColor)
                }
            }
        }
    }
}

@Composable
fun AssessmentTrendChart(
    results: List<AssessmentResult>,
    emptyText: String,
    tapHint: String = "",
    modifier: Modifier = Modifier
) {
    val data = remember(results) { results.take(16).reversed() }
    var selectedIdx by remember(data) { mutableIntStateOf(-1) }

    if (data.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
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

    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()

    Column(modifier = modifier.fillMaxWidth()) {
        val selected = data.getOrNull(selectedIdx)
        if (selected != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            ) {
                Text(
                    text = "${selected.dateIso} • ${selected.type}: ${selected.score}/${selected.maxScore}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        } else if (tapHint.isNotBlank()) {
            Text(
                text = tapHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .semantics {
                    contentDescription = data.lastOrNull()?.let {
                        "${it.dateIso}: ${it.type} ${it.score}/${it.maxScore}"
                    } ?: emptyText
                }
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        val padStart = 34.dp.toPx()
                        val padEnd = 12.dp.toPx()
                        val w = (size.width - padStart - padEnd).coerceAtLeast(10f)
                        val closest = data.indices.minByOrNull { idx ->
                            val x = if (data.size == 1) padStart + w / 2f else padStart + (idx.toFloat() / (data.size - 1)) * w
                            abs(x - offset.x)
                        } ?: -1
                        selectedIdx = if (selectedIdx == closest) -1 else closest
                    }
                }
        ) {
            val padStart = 34.dp.toPx()
            val padEnd = 12.dp.toPx()
            val padTop = 12.dp.toPx()
            val padBottom = 24.dp.toPx()
            val w = (size.width - padStart - padEnd).coerceAtLeast(10f)
            val h = (size.height - padTop - padBottom).coerceAtLeast(10f)

            listOf(0, 50, 100).forEach { pct ->
                val y = padTop + h - (pct / 100f) * h
                drawLine(gridColor, Offset(padStart, y), Offset(size.width - padEnd, y), 1.dp.toPx())
                drawChartLabel(textMeasurer, "$pct%", Offset(2.dp.toPx(), y - 8.dp.toPx()), labelColor)
            }

            val pctValues = data.map { res ->
                if (res.maxScore > 0) (res.score.toFloat() / res.maxScore.toFloat()).coerceIn(0f, 1f) * 100f
                else 0f
            }
            val path = Path()
            pctValues.forEachIndexed { idx, pct ->
                val x = if (pctValues.size == 1) padStart + w / 2f else padStart + (idx.toFloat() / (pctValues.size - 1)) * w
                val y = padTop + h - (pct / 100f) * h
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path = path, color = lineColor, style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
            pctValues.forEachIndexed { idx, pct ->
                val x = if (pctValues.size == 1) padStart + w / 2f else padStart + (idx.toFloat() / (pctValues.size - 1)) * w
                val y = padTop + h - (pct / 100f) * h
                drawCircle(
                    color = if (idx == selectedIdx) lineColor else dotColor,
                    radius = if (idx == selectedIdx) 6.dp.toPx() else 4.dp.toPx(),
                    center = Offset(x, y)
                )
            }

            val firstDate = data.first().dateIso.let { if (it.length >= 10) it.substring(5) else it }
            val lastDate = data.last().dateIso.let { if (it.length >= 10) it.substring(5) else it }
            drawChartLabel(textMeasurer, firstDate, Offset(padStart, size.height - 18.dp.toPx()), labelColor)
            if (data.size > 1) {
                drawChartLabel(textMeasurer, lastDate, Offset(size.width - padEnd - 34.dp.toPx(), size.height - 18.dp.toPx()), labelColor)
            }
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

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawChartLabel(
    measurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    color: Color
) {
    val result = measurer.measure(
        text = text,
        style = TextStyle(color = color, fontSize = 11.sp)
    )
    drawText(result, topLeft = topLeft)
}
