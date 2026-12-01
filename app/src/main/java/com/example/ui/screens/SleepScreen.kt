package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.SleepEntry
import com.example.i18n.SakinaStrings
import com.example.ui.components.SleepBarChart
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SleepScreen(
    strings: SakinaStrings,
    sleepEntries: List<SleepEntry>,
    onSaveSleep: (bedTime: String, wakeTime: String, awakenings: Int, quality: Int, caffeine: Boolean, phone: Boolean) -> Unit,
    onOpenSleepMode: () -> Unit
) {
    val context = LocalContext.current
    var bedTime by remember { mutableStateOf("23:00") }
    var wakeTime by remember { mutableStateOf("07:00") }
    var awakenings by remember { mutableIntStateOf(0) }
    var quality by remember { mutableFloatStateOf(4f) }
    var caffeine by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf(false) }
    var isMonthly by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

    fun pickTime(current: String, onPicked: (String) -> Unit) {
        val parts = current.split(":").mapNotNull { it.toIntOrNull() }
        val h = parts.getOrElse(0) { 23 }
        val m = parts.getOrElse(1) { 0 }
        TimePickerDialog(context, { _, pickedH, pickedM ->
            onPicked(String.format(Locale.US, "%02d:%02d", pickedH, pickedM))
        }, h, m, true).show()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.sleepLogTitle, style = MaterialTheme.typography.titleLarge)
                    FilledTonalButton(
                        onClick = onOpenSleepMode,
                        modifier = Modifier.height(48.dp).testTag("sleep_open_mode_btn")
                    ) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(strings.sleepMode)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { pickTime(bedTime) { bedTime = it } },
                        modifier = Modifier.weight(1f).height(54.dp).testTag("sleep_bedtime_btn")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.bedTime, style = MaterialTheme.typography.labelSmall)
                            Text(bedTime, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    OutlinedButton(
                        onClick = { pickTime(wakeTime) { wakeTime = it } },
                        modifier = Modifier.weight(1f).height(54.dp).testTag("sleep_waketime_btn")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.wakeTime, style = MaterialTheme.typography.labelSmall)
                            Text(wakeTime, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.awakenings, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (awakenings > 0) awakenings-- },
                            modifier = Modifier.testTag("sleep_awake_minus")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                        }
                        Text("$awakenings", style = MaterialTheme.typography.titleLarge)
                        IconButton(
                            onClick = { if (awakenings < 20) awakenings++ },
                            modifier = Modifier.testTag("sleep_awake_plus")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("${strings.sleepQuality}: ${quality.roundToInt()} / 5", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = quality,
                    onValueChange = { quality = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    modifier = Modifier.testTag("sleep_quality_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = caffeine,
                        onClick = { caffeine = !caffeine },
                        label = { Text(strings.caffeineBefore) },
                        modifier = Modifier.weight(1f).testTag("sleep_caffeine_chip")
                    )
                    FilterChip(
                        selected = phone,
                        onClick = { phone = !phone },
                        label = { Text(strings.phoneBefore) },
                        modifier = Modifier.weight(1f).testTag("sleep_phone_chip")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSaveSleep(bedTime, wakeTime, awakenings, quality.roundToInt(), caffeine, phone)
                        savedBanner = true
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sleep_save_btn")
                ) {
                    Text(strings.save)
                }
                if (savedBanner) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(strings.savedGently, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        // Sleep Chart Card (Weekly & Monthly)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.sleepChartTitle, style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !isMonthly,
                            onClick = { isMonthly = false },
                            label = { Text(strings.weekly) },
                            modifier = Modifier.testTag("sleep_chart_weekly")
                        )
                        FilterChip(
                            selected = isMonthly,
                            onClick = { isMonthly = true },
                            label = { Text(strings.monthly) },
                            modifier = Modifier.testTag("sleep_chart_monthly")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                SleepBarChart(
                    sleepEntries = sleepEntries,
                    isMonthly = isMonthly,
                    emptyText = strings.emptyChartSleep
                )
            }
        }
    }
}
