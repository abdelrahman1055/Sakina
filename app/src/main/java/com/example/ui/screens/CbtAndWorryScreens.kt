package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.CbtRecord
import com.example.data.WorryEntry
import com.example.domain.CognitiveDistortions
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.ExerciseMoodPrompt
import com.example.ui.components.GuideCard
import com.example.ui.components.GuideTopic
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt
import com.example.ui.theme.SakinaRadius

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CbtScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    records: List<CbtRecord>,
    onSaveRecord: (
        situation: String,
        thought: String,
        feeling: String,
        balanced: String,
        distortionsCsv: String,
        distressBefore: Int?,
        distressAfter: Int?
    ) -> Unit,
    onUpdateRecord: (CbtRecord) -> Unit = {},
    onDeleteRecord: (Long) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var editingRecord by remember { mutableStateOf<CbtRecord?>(null) }
    var situation by remember { mutableStateOf("") }
    var thought by remember { mutableStateOf("") }
    var feeling by remember { mutableStateOf("") }
    var balanced by remember { mutableStateOf("") }
    var selectedDistortions by remember { mutableStateOf(setOf<String>()) }
    var trackDistress by remember { mutableStateOf(false) }
    var distressBefore by remember { mutableFloatStateOf(7f) }
    var distressAfter by remember { mutableFloatStateOf(4f) }

    val distortions = remember(lang) { CognitiveDistortions.listFor(lang) }

    fun resetForm() {
        editingRecord = null
        situation = ""
        thought = ""
        feeling = ""
        balanced = ""
        selectedDistortions = emptySet()
        trackDistress = false
        distressBefore = 7f
        distressAfter = 4f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideCard(topic = GuideTopic.CBT, lang = lang)
        ExerciseMoodPrompt(exerciseId = "cbt", strings = strings)

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.cbtTitle, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = situation,
                    onValueChange = { situation = it },
                    label = { Text(strings.cbtSituation) },
                    modifier = Modifier.fillMaxWidth().testTag("cbt_situation_input")
                )
                OutlinedTextField(
                    value = thought,
                    onValueChange = { thought = it },
                    label = { Text(strings.cbtThought) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("cbt_thought_input")
                )
                OutlinedTextField(
                    value = feeling,
                    onValueChange = { feeling = it },
                    label = { Text(strings.cbtFeeling) },
                    modifier = Modifier.fillMaxWidth().testTag("cbt_feeling_input")
                )

                Text(strings.cbtDistortionsTitle, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = strings.cbtDistortionsHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    distortions.forEach { d ->
                        FilterChip(
                            selected = selectedDistortions.contains(d.id),
                            onClick = {
                                selectedDistortions = if (selectedDistortions.contains(d.id)) {
                                    selectedDistortions - d.id
                                } else {
                                    selectedDistortions + d.id
                                }
                            },
                            label = { Text(d.title) },
                            modifier = Modifier.testTag("cbt_distortion_${d.id}")
                        )
                    }
                }

                Surface(
                    shape = SakinaRadius.innerCard,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(strings.cbtGuideQuestionsTitle, style = MaterialTheme.typography.titleMedium)
                        Text(strings.cbtGuideEvidence, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.cbtGuideFriend, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                OutlinedTextField(
                    value = balanced,
                    onValueChange = { balanced = it },
                    label = { Text(strings.cbtBalanced) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("cbt_balanced_input")
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = trackDistress,
                        onCheckedChange = { trackDistress = it },
                        modifier = Modifier.testTag("cbt_track_distress_checkbox")
                    )
                    Text(
                        text = "${strings.distressBefore} / ${strings.distressAfter}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (trackDistress) {
                    Text("${strings.distressBefore}: ${distressBefore.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = distressBefore,
                        onValueChange = { distressBefore = it },
                        valueRange = 1f..10f,
                        steps = 8
                    )
                    Text("${strings.distressAfter}: ${distressAfter.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = distressAfter,
                        onValueChange = { distressAfter = it },
                        valueRange = 1f..10f,
                        steps = 8
                    )
                }

                Button(
                    onClick = {
                        if (thought.isNotBlank()) {
                            val csv = selectedDistortions.joinToString(",")
                            val b = if (trackDistress) distressBefore.roundToInt() else null
                            val a = if (trackDistress) distressAfter.roundToInt() else null
                            val existing = editingRecord
                            if (existing != null) {
                                onUpdateRecord(
                                    existing.copy(
                                        situation = situation.trim(),
                                        automaticThought = thought.trim(),
                                        feeling = feeling.trim(),
                                        balancedThought = balanced.trim(),
                                        distortionsCsv = csv,
                                        distressBefore = b,
                                        distressAfter = a
                                    )
                                )
                            } else {
                                onSaveRecord(situation, thought, feeling, balanced, csv, b, a)
                            }
                            resetForm()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("cbt_save_btn")
                ) {
                    Text(if (editingRecord != null) strings.updateBtn else strings.save)
                }

                if (editingRecord != null) {
                    TextButton(
                        onClick = ::resetForm,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(strings.cancelEdit)
                    }
                }
            }
        }

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.cbtDistortionsTitle, style = MaterialTheme.typography.titleLarge)
                distortions.forEachIndexed { index, d ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Text(d.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(d.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (records.isNotEmpty()) {
            Card(
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.cbtPastRecords, style = MaterialTheme.typography.titleMedium)
                    records.take(12).forEach { rec ->
                        Surface(
                            shape = SakinaRadius.innerCard,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${rec.dateIso} • ${rec.feeling}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(rec.automaticThought, style = MaterialTheme.typography.bodyMedium)
                                    if (rec.distortionsCsv.isNotBlank()) {
                                        val mapped = rec.distortionsCsv.split(",")
                                            .mapNotNull { id -> distortions.firstOrNull { it.id == id.trim() }?.title }
                                            .joinToString(" • ")
                                        if (mapped.isNotBlank()) {
                                            Text(mapped, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    if (rec.balancedThought.isNotBlank()) {
                                        Text(rec.balancedThought, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    if (rec.distressBefore != null && rec.distressAfter != null) {
                                        Text(
                                            "${rec.distressBefore}/10 → ${rec.distressAfter}/10",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingRecord = rec
                                            situation = rec.situation
                                            thought = rec.automaticThought
                                            feeling = rec.feeling
                                            balanced = rec.balancedThought
                                            selectedDistortions = rec.distortionsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                                            if (rec.distressBefore != null && rec.distressAfter != null) {
                                                trackDistress = true
                                                distressBefore = rec.distressBefore.toFloat()
                                                distressAfter = rec.distressAfter.toFloat()
                                            }
                                        },
                                        modifier = Modifier.testTag("cbt_edit_${rec.id}")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = strings.edit)
                                    }
                                    IconButton(
                                        onClick = {
                                            if (editingRecord?.id == rec.id) resetForm()
                                            onDeleteRecord(rec.id)
                                        },
                                        modifier = Modifier.testTag("cbt_delete_${rec.id}")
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
}

@Composable
fun WorryTimeScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    worries: List<WorryEntry>,
    onSaveWorry: (text: String, isControllable: Boolean) -> Unit,
    onAnswerWorry: (text: String, isControllable: Boolean) -> Unit = { _, _ -> },
    onDeleteWorry: (Long) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var worryText by remember { mutableStateOf("") }
    var canAct by remember { mutableStateOf<Boolean?>(null) }
    var pastAnswer by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(1) }
    var savedText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideCard(topic = GuideTopic.WORRY, lang = lang)
        ExerciseMoodPrompt(exerciseId = "worry", strings = strings)

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.worryTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    strings.worrySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(strings.worryStepOne, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = worryText,
                    onValueChange = { worryText = it },
                    placeholder = { Text(strings.worryPlaceholder) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("worry_input")
                )
                Button(
                    onClick = {
                        val base = worryText.trim()
                        if (base.isNotEmpty()) {
                            onSaveWorry(base, false)
                            savedText = base
                            worryText = ""
                            canAct = null
                            pastAnswer = ""
                            step = 2
                        }
                    },
                    enabled = worryText.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("worry_throw_btn")
                ) {
                    Text(strings.worryOneBoxBtn)
                }

                if (step == 2) {
                    Text(strings.worryFollowUpAsk, style = MaterialTheme.typography.titleSmall)
                    Text(strings.worryQuestionOne, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = canAct == true,
                            onClick = { canAct = true },
                            label = { Text(strings.worryYes) },
                            modifier = Modifier.weight(1f).testTag("worry_yes_chip")
                        )
                        FilterChip(
                            selected = canAct == false,
                            onClick = { canAct = false },
                            label = { Text(strings.worryNo) },
                            modifier = Modifier.weight(1f).testTag("worry_no_chip")
                        )
                    }

                    if (canAct != null) {
                        OutlinedTextField(
                            value = pastAnswer,
                            onValueChange = { pastAnswer = it },
                            placeholder = { Text(strings.worryQuestionTwoHint) },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("worry_past_input")
                        )
                        Button(
                            onClick = {
                                onAnswerWorry(savedText, canAct == true)
                                canAct = null
                                pastAnswer = ""
                                step = 1
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("worry_save_btn")
                        ) {
                            Text(strings.save)
                        }
                    }

                    TextButton(
                        onClick = {
                            canAct = null
                            pastAnswer = ""
                            step = 1
                        },
                        modifier = Modifier.fillMaxWidth().testTag("worry_skip_btn")
                    ) {
                        Text(strings.worryFollowUpSkip)
                    }
                }
            }
        }

        if (worries.isNotEmpty()) {
            Card(
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    worries.take(12).forEach { w ->
                        Surface(
                            shape = SakinaRadius.innerCard,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.text, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = if (w.isControllable) strings.worryYes else strings.worryNo,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (w.isControllable) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteWorry(w.id) },
                                    modifier = Modifier.testTag("worry_delete_${w.id}")
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = strings.delete,
                                        tint = MaterialTheme.colorScheme.error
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
