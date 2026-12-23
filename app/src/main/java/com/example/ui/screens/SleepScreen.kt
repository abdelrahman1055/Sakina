package com.example.ui.screens

import android.app.DatePickerDialog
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.SakinaRepository
import com.example.data.SleepEntry
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.LoadMoreRow
import com.example.ui.components.SakinaPaging
import com.example.ui.components.SleepBarChart
import com.example.ui.components.nextPageCount
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import com.example.ui.theme.SakinaRadius

@Composable
fun SleepScreen(
    strings: SakinaStrings,
    sleepEntries: List<SleepEntry>,
    onSaveSleep: (bedTime: String, wakeTime: String, awakenings: Int, quality: Int, caffeine: Boolean, phone: Boolean, dateIso: String) -> Unit,
    onUpdateSleep: (SleepEntry) -> Unit = {},
    onDeleteSleep: (Long) -> Unit = {},
    onOpenSleepMode: () -> Unit,
    lang: AppLanguage = AppLanguage.AR
) {
    val context = LocalContext.current
    var editingEntry by remember { mutableStateOf<SleepEntry?>(null) }
    var selectedDateIso by remember { mutableStateOf(SakinaRepository.todayIso()) }
    var bedTime by remember { mutableStateOf("23:00") }
    var wakeTime by remember { mutableStateOf("07:00") }
    var awakenings by remember { mutableIntStateOf(0) }
    var quality by remember { mutableFloatStateOf(4f) }
    var caffeine by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf(false) }
    var isMonthly by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }
    var visibleEntries by remember { mutableIntStateOf(SakinaPaging.pageSize) }

    fun pickTime(current: String, onPicked: (String) -> Unit) {
        val parts = current.split(":").mapNotNull { it.toIntOrNull() }
        val h = parts.getOrElse(0) { 23 }
        val m = parts.getOrElse(1) { 0 }
        TimePickerDialog(context, { _, pickedH, pickedM ->
            onPicked(String.format(Locale.US, "%02d:%02d", pickedH, pickedM))
        }, h, m, true).show()
    }

    fun pickDate() {
        val parts = selectedDateIso.split("-").mapNotNull { it.toIntOrNull() }
        val cal = Calendar.getInstance()
        val y = parts.getOrElse(0) { cal.get(Calendar.YEAR) }
        val m = parts.getOrElse(1) { cal.get(Calendar.MONTH) + 1 } - 1
        val d = parts.getOrElse(2) { cal.get(Calendar.DAY_OF_MONTH) }
        DatePickerDialog(context, { _, year, month, day ->
            selectedDateIso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
        }, y, m, d).show()
    }

    fun resetForm() {
        editingEntry = null
        selectedDateIso = SakinaRepository.todayIso()
        bedTime = "23:00"
        wakeTime = "07:00"
        awakenings = 0
        quality = 4f
        caffeine = false
        phone = false
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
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

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = ::pickDate,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sleep_date_btn")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.selectDate)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text("${strings.selectDate}: $selectedDateIso")
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { pickTime(bedTime) { bedTime = it } },
                        modifier = Modifier.weight(1f).height(56.dp).testTag("sleep_bedtime_btn")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.bedTime, style = MaterialTheme.typography.labelSmall)
                            Text(bedTime, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    OutlinedButton(
                        onClick = { pickTime(wakeTime) { wakeTime = it } },
                        modifier = Modifier.weight(1f).height(56.dp).testTag("sleep_waketime_btn")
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
                            Icon(Icons.Rounded.Remove, contentDescription = strings.delete)
                        }
                        Text("$awakenings", style = MaterialTheme.typography.titleLarge)
                        IconButton(
                            onClick = { if (awakenings < 20) awakenings++ },
                            modifier = Modifier.testTag("sleep_awake_plus")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = strings.add)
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
                        val existing = editingEntry
                        if (existing != null) {
                            onUpdateSleep(
                                existing.copy(
                                    dateIso = selectedDateIso,
                                    bedTime = bedTime,
                                    wakeTime = wakeTime,
                                    awakenings = awakenings,
                                    quality = quality.roundToInt(),
                                    hadCaffeine = caffeine,
                                    usedPhone = phone
                                )
                            )
                            resetForm()
                        } else {
                            onSaveSleep(bedTime, wakeTime, awakenings, quality.roundToInt(), caffeine, phone, selectedDateIso)
                        }
                        savedBanner = true
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sleep_save_btn")
                ) {
                    Text(if (editingEntry != null) strings.updateBtn else strings.save)
                }
                if (editingEntry != null) {
                    TextButton(
                        onClick = ::resetForm,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(strings.cancelEdit)
                    }
                }
                if (savedBanner) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(strings.savedGently, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        // Track the night by sound, or bring it in from the watch.
        MicSleepCard(strings = strings, lang = lang)
        HealthConnectSleepCard(strings = strings)

        // Sleep Chart Card (Weekly & Monthly)
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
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
                    emptyText = strings.emptyChartSleep,
                    tapHint = strings.tapPointHint
                )
            }
        }

        // Recent Sleep Logs with Edit & Delete
        if (sleepEntries.isNotEmpty()) {
            Card(
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.recentEntries, style = MaterialTheme.typography.titleLarge)
                    sleepEntries.take(visibleEntries).forEach { entry ->
                        Surface(
                            shape = SakinaRadius.innerCard,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().testTag("sleep_entry_${entry.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${entry.dateIso} • ${entry.durationHours} ${strings.hoursUnit} (${entry.bedTime} → ${entry.wakeTime})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${strings.sleepQuality}: ${entry.quality}/5 • ${strings.awakenings}: ${entry.awakenings}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val flags = buildList {
                                        if (entry.hadCaffeine) add(strings.caffeineBefore)
                                        if (entry.usedPhone) add(strings.phoneBefore)
                                    }
                                    if (flags.isNotEmpty()) {
                                        Text(
                                            text = flags.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingEntry = entry
                                            selectedDateIso = entry.dateIso
                                            bedTime = entry.bedTime
                                            wakeTime = entry.wakeTime
                                            awakenings = entry.awakenings
                                            quality = entry.quality.toFloat()
                                            caffeine = entry.hadCaffeine
                                            phone = entry.usedPhone
                                            savedBanner = false
                                        },
                                        modifier = Modifier.testTag("sleep_edit_${entry.id}")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = strings.edit)
                                    }
                                    IconButton(
                                        onClick = {
                                            if (editingEntry?.id == entry.id) resetForm()
                                            onDeleteSleep(entry.id)
                                        },
                                        modifier = Modifier.testTag("sleep_delete_${entry.id}")
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    LoadMoreRow(
                        shown = minOf(visibleEntries, sleepEntries.size),
                        total = sleepEntries.size,
                        label = strings.loadMoreLabel,
                        onLoadMore = { visibleEntries = nextPageCount(visibleEntries, sleepEntries.size) }
                    )
                }
            }
        }
    }
}
