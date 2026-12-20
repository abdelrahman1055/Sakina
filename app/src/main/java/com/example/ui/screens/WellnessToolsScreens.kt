package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.BehavioralTask
import com.example.data.GratitudeEntry
import com.example.data.SakinaRepository
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.ExerciseMoodPrompt
import com.example.ui.components.GuideCard
import com.example.ui.components.GuideTopic
import com.example.ui.viewmodel.SakinaDestination
import com.example.ui.theme.SakinaRadius

@Composable
fun ToolsHubScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    onNavigate: (SakinaDestination) -> Unit
) {
    val tiles = listOf(
        Triple(SakinaDestination.BREATHING, Icons.Rounded.Air, strings.breathTitle),
        Triple(SakinaDestination.PMR, Icons.Rounded.AccessibilityNew, strings.pmrTitle),
        Triple(SakinaDestination.CBT, Icons.Rounded.Psychology, strings.cbtTitle),
        Triple(SakinaDestination.WORRY_TIME, Icons.Rounded.HourglassBottom, strings.worryTitle),
        Triple(SakinaDestination.ACTIVATION, Icons.Rounded.SelfImprovement, strings.activationTitle),
        Triple(SakinaDestination.GRATITUDE, Icons.Rounded.Favorite, strings.gratitudeTitle),
        Triple(SakinaDestination.SOS, Icons.Rounded.Sos, strings.sosTitle),
        Triple(SakinaDestination.EMERGENCY, Icons.Rounded.Call, strings.emergencyTitle),
        Triple(SakinaDestination.REPORT, Icons.Rounded.Description, strings.reportTitle),
        Triple(SakinaDestination.EXERCISE_IMPACT, Icons.Rounded.Insights, strings.impactTitle),
        Triple(SakinaDestination.LIBRARY_SEARCH, Icons.Rounded.Search, strings.librarySearchTitle),
        Triple(SakinaDestination.ANGER_GUIDE, Icons.Rounded.LocalFireDepartment, strings.angerSectionTitle),
        Triple(SakinaDestination.STRESS_GUIDE, Icons.Rounded.Spa, strings.stressSectionTitle),
        Triple(SakinaDestination.TIMEOUT_PLAN, Icons.Rounded.Timer, strings.timeoutPlanTitle),
        Triple(SakinaDestination.ANGER_LOG, Icons.Rounded.EditNote, strings.angerLogTitle),
        Triple(SakinaDestination.ARTICLES, Icons.Rounded.MenuBook, strings.articlesTitle),
        Triple(SakinaDestination.STORIES, Icons.Rounded.Nightlight, strings.storiesTitle)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GuideCard(topic = GuideTopic.TOOLS, lang = lang)
        tiles.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { (dest, icon, title) ->
                    HubTile(
                        title = title,
                        icon = icon,
                        modifier = Modifier.weight(1f).testTag("hub_tile_${dest.name}"),
                        onClick = { onNavigate(dest) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HubTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = SakinaRadius.innerCard,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
        }
    }
}

@Composable
fun ActivationScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    tasks: List<BehavioralTask>,
    streak: Int,
    onToggleTask: (BehavioralTask) -> Unit,
    onAddCustomTask: (String) -> Unit,
    onDeleteCustomTask: (Long) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val today = remember { SakinaRepository.todayIso() }
    var customInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideCard(topic = GuideTopic.ACTIVATION, lang = lang)
        ExerciseMoodPrompt(exerciseId = "activation", strings = strings)

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.activationTitle, style = MaterialTheme.typography.titleLarge)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "🔥 $streak ${strings.daysUnit}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Text(strings.activationSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                tasks.forEach { task ->
                    val doneToday = task.lastCompletedDateIso == today
                    val displayTitle = if (task.isCustom) {
                        task.title
                    } else {
                        strings.localizedTaskTitle(task.taskKey, task.title)
                    }
                    Surface(
                        shape = SakinaRadius.innerCard,
                        color = if (doneToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleTask(task) }
                            .testTag("activation_task_${task.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (doneToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = displayTitle,
                                    tint = if (doneToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(displayTitle, style = MaterialTheme.typography.bodyLarge)
                            }
                            if (task.isCustom) {
                                IconButton(
                                    onClick = { onDeleteCustomTask(task.id) },
                                    modifier = Modifier.testTag("activation_delete_${task.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        label = { Text(strings.addCustomTask) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("activation_custom_input")
                    )
                    FilledTonalButton(
                        onClick = {
                            if (customInput.isNotBlank()) {
                                onAddCustomTask(customInput)
                                customInput = ""
                            }
                        },
                        modifier = Modifier.height(52.dp).testTag("activation_add_btn")
                    ) {
                        Text(strings.add)
                    }
                }
            }
        }
    }
}

@Composable
fun SosScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    onOpenBreathing: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenSafetyPlan: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val answers = remember { mutableStateListOf("", "", "", "", "") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideCard(topic = GuideTopic.SOS, lang = lang)
        ExerciseMoodPrompt(exerciseId = "sos", strings = strings)
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.sosSafeHeadline, style = MaterialTheme.typography.headlineMedium)
                Text(strings.sosSafeSub, style = MaterialTheme.typography.bodyLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenBreathing,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sos_fast_breath_btn")
                    ) {
                        Text(strings.sosFastBreath, maxLines = 1)
                    }
                    Button(
                        onClick = onOpenEmergency,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sos_emergency_btn")
                    ) {
                        Text(strings.emergencyTitle, maxLines = 1)
                    }
                }
                FilledTonalButton(
                    onClick = onOpenSafetyPlan,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sos_safety_plan_btn")
                ) {
                    Text(strings.safetyPlanOpen, maxLines = 1)
                }
            }
        }

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.sosGroundingTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    strings.sosGroundingHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                strings.sosGroundingSteps.forEachIndexed { idx, step ->
                    OutlinedTextField(
                        value = answers.getOrElse(idx) { "" },
                        onValueChange = { if (idx < answers.size) answers[idx] = it },
                        label = { Text(step) },
                        minLines = 1,
                        modifier = Modifier.fillMaxWidth().testTag("sos_grounding_$idx")
                    )
                }
                if (answers.all { it.isNotBlank() }) {
                    Surface(
                        shape = SakinaRadius.innerCard,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(strings.sosGroundingDone, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GratitudeScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    entries: List<GratitudeEntry>,
    onSaveGratitude: (String, String, String) -> Unit,
    onDeleteGratitude: (Long) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var item1 by remember { mutableStateOf("") }
    var item2 by remember { mutableStateOf("") }
    var item3 by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideCard(topic = GuideTopic.GRATITUDE, lang = lang)
        ExerciseMoodPrompt(exerciseId = "gratitude", strings = strings)

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.gratitudeTitle, style = MaterialTheme.typography.titleLarge)
                Text(strings.gratitudeSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = item1, onValueChange = { item1 = it },
                    label = { Text("1. ${strings.gratitudePlaceholder}") },
                    modifier = Modifier.fillMaxWidth().testTag("gratitude_1")
                )
                OutlinedTextField(
                    value = item2, onValueChange = { item2 = it },
                    label = { Text("2. ${strings.gratitudePlaceholder}") },
                    modifier = Modifier.fillMaxWidth().testTag("gratitude_2")
                )
                OutlinedTextField(
                    value = item3, onValueChange = { item3 = it },
                    label = { Text("3. ${strings.gratitudePlaceholder}") },
                    modifier = Modifier.fillMaxWidth().testTag("gratitude_3")
                )
                Button(
                    onClick = {
                        if (listOf(item1, item2, item3).any { it.isNotBlank() }) {
                            onSaveGratitude(item1, item2, item3)
                            item1 = ""; item2 = ""; item3 = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("gratitude_save_btn")
                ) {
                    Text(strings.save)
                }
            }
        }

        if (entries.isNotEmpty()) {
            Card(
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.gratitudeHistory, style = MaterialTheme.typography.titleMedium)
                    entries.take(10).forEach { entry ->
                        Surface(shape = SakinaRadius.innerCard, color = MaterialTheme.colorScheme.surfaceVariant) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.dateIso, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    listOf(entry.item1, entry.item2, entry.item3)
                                        .filter { it.isNotBlank() }
                                        .forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                                }
                                IconButton(
                                    onClick = { onDeleteGratitude(entry.id) },
                                    modifier = Modifier.testTag("gratitude_delete_${entry.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
