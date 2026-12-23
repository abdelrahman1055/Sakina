package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.data.AngerLogEntry
import com.example.data.TimeoutPlan
import com.example.i18n.SakinaStrings
import com.example.ui.components.ExerciseMoodPrompt
import com.example.ui.components.LoadMoreRow
import com.example.ui.components.SakinaPaging
import com.example.ui.components.nextPageCount
import com.example.ui.components.SakinaEmptyState
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * خطة الوقت المستقطع: he fills it once while calm, and it is the thing he reads before he steps out.
 */
@Composable
fun TimeOutPlanScreen(
    strings: SakinaStrings,
    plan: TimeoutPlan,
    onSave: (TimeoutPlan) -> Unit
) {
    var signs by remember { mutableStateOf(plan.signs) }
    var line by remember { mutableStateOf(plan.line) }
    var place by remember { mutableStateOf(plan.place) }
    var minutes by remember { mutableIntStateOf(plan.minutes) }
    var calm by remember { mutableStateOf(plan.calmDown) }
    var returnLine by remember { mutableStateOf(plan.returnLine) }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(plan) {
        signs = plan.signs
        line = plan.line
        place = plan.place
        minutes = plan.minutes
        calm = plan.calmDown
        returnLine = plan.returnLine
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.screenGap)
    ) {
        ExerciseMoodPrompt(exerciseId = "timeout_plan", strings = strings)
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(SakinaSpacing.l),
                verticalArrangement = Arrangement.spacedBy(SakinaSpacing.m)
            ) {
                Text(strings.timeoutPlanTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    strings.timeoutPlanIntro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (plan.isEmpty) {
                    SakinaEmptyState(
                        strings = strings,
                        title = strings.timeoutPlanTitle,
                        message = strings.timeoutPlanIntro
                    )
                }

                PlanField(strings.timeoutSignsTitle, strings.timeoutSignsHint, signs, "timeout_signs") {
                    signs = it; saved = false
                }
                PlanField(strings.timeoutLineTitle, strings.timeoutLineHint, line, "timeout_line") {
                    line = it; saved = false
                }
                PlanField(strings.timeoutPlaceTitle, strings.timeoutPlaceHint, place, "timeout_place") {
                    place = it; saved = false
                }

                Text(strings.timeoutMinutesTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                    minutes.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Slider(
                    value = minutes.toFloat(),
                    onValueChange = { minutes = it.toInt(); saved = false },
                    valueRange = 5f..45f,
                    steps = 7,
                    modifier = Modifier.fillMaxWidth().testTag("timeout_minutes")
                )

                PlanField(strings.timeoutCalmTitle, strings.timeoutCalmHint, calm, "timeout_calm") {
                    calm = it; saved = false
                }
                PlanField(strings.timeoutReturnTitle, strings.timeoutReturnHint, returnLine, "timeout_return") {
                    returnLine = it; saved = false
                }

                Button(
                    onClick = {
                        onSave(
                            TimeoutPlan(
                                signs = signs,
                                line = line,
                                place = place,
                                minutes = minutes,
                                calmDown = calm,
                                returnLine = returnLine
                            )
                        )
                        saved = true
                    },
                    modifier = Modifier.fillMaxWidth().testTag("timeout_save")
                ) {
                    Text(strings.timeoutPlanSave)
                }
                if (saved) {
                    Text(strings.timeoutPlanSaved, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun PlanField(
    title: String,
    hint: String,
    value: String,
    tag: String,
    onChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xxs)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(hint) },
            minLines = 2,
            modifier = Modifier.fillMaxWidth().testTag(tag)
        )
    }
}

/**
 * سجل الغضب: one situation per entry, and the pattern shows up after a couple of weeks.
 */
@Composable
fun AngerLogScreen(
    strings: SakinaStrings,
    entries: List<AngerLogEntry>,
    onAdd: (AngerLogEntry) -> Unit,
    onClear: () -> Unit
) {
    var situation by remember { mutableStateOf("") }
    var intensity by remember { mutableIntStateOf(5) }
    var thoughts by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var action by remember { mutableStateOf("") }
    var better by remember { mutableStateOf("") }
    var visibleEntries by remember { mutableIntStateOf(SakinaPaging.pageSize) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.screenGap)
    ) {
        ExerciseMoodPrompt(exerciseId = "anger_log", strings = strings)
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(SakinaSpacing.l),
                verticalArrangement = Arrangement.spacedBy(SakinaSpacing.m)
            ) {
                Text(strings.angerLogTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    strings.angerLogIntro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                PlanField(strings.angerLogSituation, strings.angerLogSituation, situation, "anger_situation") {
                    situation = it
                }

                Text(strings.angerLogIntensity, style = MaterialTheme.typography.titleSmall)
                Text(
                    intensity.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Slider(
                    value = intensity.toFloat(),
                    onValueChange = { intensity = it.toInt() },
                    valueRange = 0f..10f,
                    steps = 9,
                    modifier = Modifier.fillMaxWidth().testTag("anger_intensity")
                )

                PlanField(strings.angerLogThoughts, strings.angerLogThoughts, thoughts, "anger_thoughts") {
                    thoughts = it
                }
                PlanField(strings.angerLogBody, strings.angerLogBody, body, "anger_body") { body = it }
                PlanField(strings.angerLogAction, strings.angerLogAction, action, "anger_action") {
                    action = it
                }
                PlanField(strings.angerLogBetter, strings.angerLogBetter, better, "anger_better") {
                    better = it
                }

                Button(
                    onClick = {
                        if (situation.isNotBlank()) {
                            val now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
                            onAdd(
                                AngerLogEntry(
                                    id = System.currentTimeMillis().toString(),
                                    dateIso = LocalDate.now().toString() + " " + now,
                                    situation = situation.trim(),
                                    intensity = intensity,
                                    thoughts = thoughts.trim(),
                                    body = body.trim(),
                                    action = action.trim(),
                                    betterNextTime = better.trim()
                                )
                            )
                            situation = ""
                            thoughts = ""
                            body = ""
                            action = ""
                            better = ""
                            intensity = 5
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("anger_add")
                ) {
                    Text(strings.angerLogAdd)
                }
            }
        }

        Text(strings.angerLogEntriesLabel, style = MaterialTheme.typography.titleMedium)
        if (entries.isEmpty()) {
            SakinaEmptyState(
                strings = strings,
                title = strings.angerLogTitle,
                message = strings.angerLogEmpty
            )
        } else {
            entries.take(visibleEntries).forEach { entry ->
                Card(
                    shape = SakinaRadius.card,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().testTag("anger_entry_${entry.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(SakinaSpacing.l),
                        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xxs)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(entry.dateIso, style = MaterialTheme.typography.labelSmall)
                            Text(
                                "${entry.intensity}/10",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(entry.situation, style = MaterialTheme.typography.bodyLarge)
                        if (entry.thoughts.isNotBlank()) {
                            Text(
                                strings.angerLogThoughts + ": " + entry.thoughts,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (entry.action.isNotBlank()) {
                            Text(
                                strings.angerLogAction + ": " + entry.action,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (entry.betterNextTime.isNotBlank()) {
                            Text(
                                strings.angerLogBetter + ": " + entry.betterNextTime,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            LoadMoreRow(
                shown = minOf(visibleEntries, entries.size),
                total = entries.size,
                label = strings.loadMoreLabel,
                onLoadMore = { visibleEntries = nextPageCount(visibleEntries, entries.size) }
            )
            TextButton(onClick = onClear, modifier = Modifier.testTag("anger_clear")) {
                Text(strings.angerLogClear)
            }
        }
    }
}
