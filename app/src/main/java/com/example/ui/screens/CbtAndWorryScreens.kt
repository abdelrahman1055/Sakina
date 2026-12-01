package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun CbtScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    records: List<CbtRecord>,
    onSaveRecord: (situation: String, thought: String, feeling: String, balanced: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var situation by remember { mutableStateOf("") }
    var thought by remember { mutableStateOf("") }
    var feeling by remember { mutableStateOf("") }
    var balanced by remember { mutableStateOf("") }
    val distortions = remember(lang) { CognitiveDistortions.listFor(lang) }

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
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                OutlinedTextField(
                    value = balanced,
                    onValueChange = { balanced = it },
                    label = { Text(strings.cbtBalanced) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("cbt_balanced_input")
                )
                Button(
                    onClick = {
                        if (thought.isNotBlank()) {
                            onSaveRecord(situation, thought, feeling, balanced)
                            situation = ""
                            thought = ""
                            feeling = ""
                            balanced = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("cbt_save_btn")
                ) {
                    Text(strings.save)
                }
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.cbtPastRecords, style = MaterialTheme.typography.titleMedium)
                    records.take(6).forEach { rec ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text("${rec.dateIso} • ${rec.feeling}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(rec.automaticThought, style = MaterialTheme.typography.bodyMedium)
                                if (rec.balancedThought.isNotBlank()) {
                                    Text(rec.balancedThought, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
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
    worries: List<WorryEntry>,
    onSaveWorry: (text: String, isControllable: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var secondsRemaining by remember { mutableIntStateOf(600) }
    var timerRunning by remember { mutableStateOf(false) }
    var worryText by remember { mutableStateOf("") }

    LaunchedEffect(timerRunning) {
        while (timerRunning && secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining--
            if (secondsRemaining == 0) timerRunning = false
        }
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
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(strings.worryTitle, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.worrySubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(14.dp))
                val m = secondsRemaining / 60
                val s = secondsRemaining % 60
                Text(
                    text = if (secondsRemaining == 0) strings.worryTimerDone else String.format(Locale.US, "%02d:%02d", m, s),
                    fontSize = if (secondsRemaining == 0) 18.sp else 36.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.testTag("worry_timer_text")
                )
                Spacer(modifier = Modifier.height(12.dp))
                FilledTonalButton(
                    onClick = {
                        if (secondsRemaining == 0) secondsRemaining = 600
                        timerRunning = !timerRunning
                    },
                    modifier = Modifier.height(48.dp).testTag("worry_timer_toggle")
                ) {
                    Text(if (timerRunning) strings.worryTimerPause else strings.worryTimerStart)
                }
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = worryText,
                    onValueChange = { worryText = it },
                    label = { Text(strings.worryPlaceholder) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("worry_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (worryText.isNotBlank()) {
                                onSaveWorry(worryText, true)
                                worryText = ""
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("worry_controllable_btn")
                    ) {
                        Text(strings.worryControllable, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            if (worryText.isNotBlank()) {
                                onSaveWorry(worryText, false)
                                worryText = ""
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("worry_uncontrollable_btn")
                    ) {
                        Text(strings.worryUncontrollable, maxLines = 1)
                    }
                }
            }
        }

        if (worries.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    worries.take(10).forEach { w ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(w.text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = if (w.isControllable) strings.worryControllable else strings.worryUncontrollable,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (w.isControllable) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
