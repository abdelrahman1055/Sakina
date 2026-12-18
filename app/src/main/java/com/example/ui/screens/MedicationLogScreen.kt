package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MedicationDose
import com.example.data.SakinaRepository
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import java.util.Calendar
import java.util.Locale
import com.example.ui.theme.SakinaRadius

/**
 * سجل الدوا: one tap per dose, and a plain seven-day view of what he took.
 * Doses are also recordable straight from the reminder notification.
 */
@Composable
fun MedicationLogScreen(
    strings: SakinaStrings,
    medsTimes: List<String>,
    doses: List<MedicationDose>,
    onLogDose: (dateIso: String, timeLabel: String, taken: Boolean) -> Unit
) {
    val today = SakinaRepository.todayIso()
    val times = medsTimes.filter { it.isNotBlank() }.ifEmpty { listOf("09:00") }
    val byKey = doses.associateBy { it.dateIso + "|" + it.timeLabel }

    fun lastDays(count: Int): List<String> = (0 until count).map { SakinaRepository.dateDaysAgoIso(it) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Medication, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(strings.medsLogTitle, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    strings.medsLogSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(strings.medsTodayTitle, style = MaterialTheme.typography.titleSmall)
                times.forEach { time ->
                    val dose = byKey["$today|$time"]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(time, style = MaterialTheme.typography.titleMedium)
                            Text(
                                when (dose?.taken) {
                                    true -> strings.medsTakenLabel
                                    false -> strings.medsSkippedLabel
                                    null -> strings.medsNotLogged
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { onLogDose(today, time, true) },
                            modifier = Modifier.height(44.dp).testTag("meds_taken_$time")
                        ) {
                            Text(strings.medsTakenBtn)
                        }
                        OutlinedButton(
                            onClick = { onLogDose(today, time, false) },
                            modifier = Modifier.height(44.dp).testTag("meds_skipped_$time")
                        ) {
                            Text(strings.medsSkippedBtn)
                        }
                    }
                }
            }
        }

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.medsAdherenceTitle, style = MaterialTheme.typography.titleLarge)

                if (doses.isEmpty()) {
                    SakinaEmptyState(
                        strings = strings,
                        title = strings.medsAdherenceTitle,
                        message = strings.medsWeekEmpty
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("", modifier = Modifier.weight(1f))
                    times.forEach { time ->
                        Text(
                            time,
                            modifier = Modifier.weight(0.8f),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                lastDays(7).forEach { day ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            shortDayLabel(day, today, strings),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelMedium
                        )
                        times.forEach { time ->
                            val dose = byKey["$day|$time"]
                            Row(
                                modifier = Modifier.weight(0.8f),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                when (dose?.taken) {
                                    true -> Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = strings.medsTakenLabel,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    false -> Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = strings.medsSkippedLabel,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    null -> Text(
                                        "–",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shortDayLabel(dateIso: String, todayIso: String, strings: SakinaStrings): String {
    if (dateIso == todayIso) return strings.todayLabel
    val parts = dateIso.split("-").mapNotNull { it.toIntOrNull() }
    if (parts.size != 3) return dateIso
    val cal = Calendar.getInstance().apply { set(parts[0], parts[1] - 1, parts[2], 12, 0, 0) }
    val weekday = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SATURDAY -> strings.daySat
        Calendar.SUNDAY -> strings.daySun
        Calendar.MONDAY -> strings.dayMon
        Calendar.TUESDAY -> strings.dayTue
        Calendar.WEDNESDAY -> strings.dayWed
        Calendar.THURSDAY -> strings.dayThu
        else -> strings.dayFri
    }
    return String.format(Locale.US, "%s %d/%d", weekday, parts[2], parts[1])
}
