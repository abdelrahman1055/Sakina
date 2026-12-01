package com.example.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MoodEntry
import com.example.i18n.SakinaStrings
import com.example.ui.components.MoodAnxietyChart
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodScreen(
    strings: SakinaStrings,
    moods: List<MoodEntry>,
    onSaveMood: (moodScore: Int, anxiety: Int, energy: Int, note: String, tags: List<String>) -> Unit
) {
    var selectedMood by remember { mutableIntStateOf(3) }
    var anxiety by remember { mutableFloatStateOf(5f) }
    var energy by remember { mutableFloatStateOf(5f) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }
    var savedBanner by remember { mutableStateOf(false) }

    val emojis = listOf(1 to "😔", 2 to "😕", 3 to "😐", 4 to "🙂", 5 to "😌")
    val tagPairs = listOf(
        "work" to strings.tagWork,
        "family" to strings.tagFamily,
        "health" to strings.tagHealth,
        "sleep" to strings.tagSleep
    )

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
                Text(strings.moodPrompt, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    emojis.forEach { (score, emoji) ->
                        val selected = selectedMood == score
                        Surface(
                            onClick = { selectedMood = score },
                            shape = RoundedCornerShape(14.dp),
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
                        onSaveMood(
                            selectedMood,
                            anxiety.roundToInt(),
                            energy.roundToInt(),
                            note,
                            selectedTags.toList()
                        )
                        note = ""
                        savedBanner = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mood_save_button")
                ) {
                    Text(strings.save)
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
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(strings.moodTrendTitle, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                MoodAnxietyChart(
                    moodEntries = moods,
                    moodLabel = strings.moodChartLegendMood,
                    anxietyLabel = strings.moodChartLegendAnxiety,
                    emptyText = strings.emptyChartMood
                )
            }
        }
    }
}
