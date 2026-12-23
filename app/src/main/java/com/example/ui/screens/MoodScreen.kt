package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.sp
import com.example.data.MoodEntry
import com.example.data.SakinaRepository
import com.example.i18n.SakinaStrings
import com.example.ui.components.LoadMoreRow
import com.example.ui.components.MoodAnxietyChart
import com.example.ui.components.SakinaPaging
import com.example.ui.components.nextPageCount
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import com.example.ui.theme.SakinaRadius

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodScreen(
    strings: SakinaStrings,
    moods: List<MoodEntry>,
    onSaveMood: (moodScore: Int, anxiety: Int, energy: Int, note: String, tags: List<String>, dateIso: String) -> Unit,
    onUpdateMood: (MoodEntry) -> Unit = {},
    onDeleteMood: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    var editingEntry by remember { mutableStateOf<MoodEntry?>(null) }
    var selectedDateIso by remember { mutableStateOf(SakinaRepository.todayIso()) }
    var selectedMood by remember { mutableIntStateOf(3) }
    var anxiety by remember { mutableFloatStateOf(5f) }
    var energy by remember { mutableFloatStateOf(5f) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }
    var savedBanner by remember { mutableStateOf(false) }
    var visibleEntries by remember { mutableIntStateOf(SakinaPaging.pageSize) }

    val emojis = listOf(1 to "😔", 2 to "😕", 3 to "😐", 4 to "🙂", 5 to "😌")
    val tagPairs = listOf(
        "work" to strings.tagWork,
        "family" to strings.tagFamily,
        "health" to strings.tagHealth,
        "sleep" to strings.tagSleep
    )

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
        selectedMood = 3
        anxiety = 5f
        energy = 5f
        note = ""
        selectedTags = emptySet()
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
                Text(strings.moodPrompt, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = ::pickDate,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("mood_date_btn")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.selectDate)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text("${strings.selectDate}: $selectedDateIso")
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    emojis.forEach { (score, emoji) ->
                        val selected = selectedMood == score
                        Surface(
                            onClick = { selectedMood = score },
                            shape = SakinaRadius.innerCard,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) androidx.compose.foundation.BorderStroke(
                                2.dp,
                                MaterialTheme.colorScheme.primary
                            ) else null,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("mood_emoji_$score")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(emoji, fontSize = 24.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("${strings.anxietyLevel}: ${anxiety.roundToInt()}", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = anxiety,
                    onValueChange = { anxiety = it },
                    valueRange = 1f..10f,
                    steps = 8,
                    modifier = Modifier.testTag("mood_anxiety_slider")
                )

                Text("${strings.energyLevel}: ${energy.roundToInt()}", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = energy,
                    onValueChange = { energy = it },
                    valueRange = 1f..10f,
                    steps = 8,
                    modifier = Modifier.testTag("mood_energy_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.tagsLabel, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tagPairs.forEach { (id, label) ->
                        FilterChip(
                            selected = selectedTags.contains(id),
                            onClick = {
                                selectedTags = if (selectedTags.contains(id)) selectedTags - id else selectedTags + id
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag("mood_tag_$id")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.noteOptional) },
                    placeholder = { Text(strings.notePlaceholder) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mood_note_input")
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val existing = editingEntry
                        if (existing != null) {
                            onUpdateMood(
                                existing.copy(
                                    dateIso = selectedDateIso,
                                    moodScore = selectedMood,
                                    anxietyLevel = anxiety.roundToInt(),
                                    energyLevel = energy.roundToInt(),
                                    note = note.trim(),
                                    tagsCsv = selectedTags.joinToString(",")
                                )
                            )
                            resetForm()
                        } else {
                            onSaveMood(
                                selectedMood,
                                anxiety.roundToInt(),
                                energy.roundToInt(),
                                note,
                                selectedTags.toList(),
                                selectedDateIso
                            )
                            note = ""
                        }
                        savedBanner = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mood_save_button")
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
                    Text(
                        text = strings.savedGently,
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.testTag("mood_saved_banner")
                    )
                }
            }
        }

        // Mood & Anxiety Chart
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.moodTrendTitle, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                MoodAnxietyChart(
                    moodEntries = moods,
                    moodLabel = strings.moodChartLegendMood,
                    anxietyLabel = strings.moodChartLegendAnxiety,
                    emptyText = strings.emptyChartMood,
                    tapHint = strings.tapPointHint
                )
            }
        }

        // Recent Entries with Edit & Delete
        if (moods.isNotEmpty()) {
            Card(
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.recentEntries, style = MaterialTheme.typography.titleLarge)
                    moods.take(visibleEntries).forEach { entry ->
                        val emoji = emojis.firstOrNull { it.first == entry.moodScore }?.second ?: "😐"
                        Surface(
                            shape = SakinaRadius.innerCard,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().testTag("mood_entry_${entry.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "$emoji ${entry.dateIso} • ${entry.moodScore}/5",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${strings.anxietyLevel}: ${entry.anxietyLevel}/10 • ${strings.energyLevel}: ${entry.energyLevel}/10",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (entry.tagsCsv.isNotBlank()) {
                                        Text(
                                            text = entry.tagsCsv.replace(",", " • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    if (entry.note.isNotBlank()) {
                                        Text(entry.note, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingEntry = entry
                                            selectedDateIso = entry.dateIso
                                            selectedMood = entry.moodScore
                                            anxiety = entry.anxietyLevel.toFloat()
                                            energy = entry.energyLevel.toFloat()
                                            note = entry.note
                                            selectedTags = entry.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                                            savedBanner = false
                                        },
                                        modifier = Modifier.testTag("mood_edit_${entry.id}")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = strings.edit)
                                    }
                                    IconButton(
                                        onClick = {
                                            if (editingEntry?.id == entry.id) resetForm()
                                            onDeleteMood(entry.id)
                                        },
                                        modifier = Modifier.testTag("mood_delete_${entry.id}")
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    LoadMoreRow(
                        shown = minOf(visibleEntries, moods.size),
                        total = moods.size,
                        label = strings.loadMoreLabel,
                        onLoadMore = { visibleEntries = nextPageCount(visibleEntries, moods.size) }
                    )
                }
            }
        }
    }
}
