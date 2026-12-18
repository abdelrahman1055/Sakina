package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.SakinaStrings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.theme.SakinaRadius

@Composable
fun SleepModeOverlay(
    strings: SakinaStrings,
    remainingSec: Int,
    selectedTotalMin: Int,
    onSelectMinutes: (Int) -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    var clockText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        while (true) {
            clockText = fmt.format(Date())
            delay(15_000L)
        }
    }

    val dimText = Color(0xFF6B7280)
    val dimAccent = Color(0xFF6366F1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020308))
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = clockText,
                fontSize = 58.sp,
                fontWeight = FontWeight.Light,
                color = dimText
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (remainingSec > 0) {
                val mins = remainingSec / 60
                val secs = remainingSec % 60
                Text(
                    text = String.format(Locale.US, "%02d:%02d", mins, secs),
                    fontSize = 22.sp,
                    color = dimAccent,
                    modifier = Modifier.testTag("sleep_mode_countdown")
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = strings.sleepModeHint,
                style = MaterialTheme.typography.bodyMedium,
                color = dimText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(15, 30, 60).forEach { min ->
                    FilterChip(
                        selected = selectedTotalMin == min && remainingSec > 0,
                        onClick = { onSelectMinutes(min) },
                        label = { Text("$min ${strings.timerMinutes}") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color(0xFF0B1020),
                            labelColor = dimText,
                            selectedContainerColor = Color(0xFF1A1F38),
                            selectedLabelColor = dimAccent
                        ),
                        modifier = Modifier.testTag("sleep_timer_${min}m")
                    )
                }
            }
            if (remainingSec > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onSelectMinutes(0) },
                    modifier = Modifier.testTag("sleep_timer_cancel")
                ) {
                    Text(strings.cancelTimer, color = dimText)
                }
            }
            Spacer(modifier = Modifier.height(34.dp))
            OutlinedButton(
                onClick = onExit,
                shape = SakinaRadius.innerCard,
                modifier = Modifier.height(48.dp).testTag("sleep_mode_exit_btn")
            ) {
                Text(strings.exitSleepMode, color = dimText)
            }
        }
    }
}
