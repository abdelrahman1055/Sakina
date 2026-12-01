package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AssessmentResult
import com.example.domain.AssessmentDefinition
import com.example.domain.AssessmentEvaluation
import com.example.domain.AssessmentType
import com.example.domain.SelfAssessmentsCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings

@Composable
fun AssessmentsScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    history: List<AssessmentResult>,
    onSaveAssessment: (type: String, score: Int, maxScore: Int, levelKey: String) -> Unit,
    onOpenEmergency: () -> Unit,
    onBack: () -> Unit
) {
    var activeType by remember { mutableStateOf<AssessmentType?>(null) }
    var questionIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateListOf<Int>() }
    var evaluation by remember { mutableStateOf<AssessmentEvaluation?>(null) }

    BackHandler {
        when {
            evaluation != null -> {
                evaluation = null
                activeType = null
            }
            activeType != null -> {
                activeType = null
            }
            else -> onBack()
        }
    }

    val allTests = remember(lang) { SelfAssessmentsCatalog.getAll(lang) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Non-diagnostic disclaimer
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.HealthAndSafety,
                    contentDescription = strings.disclaimerBadge,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = strings.assessmentDisclaimer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag("assessment_disclaimer_text")
                )
            }
        }

        val currentType = activeType
        val currentEval = evaluation

        when {
            currentType != null && currentEval != null -> {
                val def = SelfAssessmentsCatalog.getDefinition(currentType, lang)
                AssessmentResultCard(
                    strings = strings,
                    definition = def,
                    eval = currentEval,
                    onOpenEmergency = onOpenEmergency,
                    onRetake = {
                        evaluation = null
                        questionIndex = 0
                        answers.clear()
                    },
                    onDone = {
                        evaluation = null
                        activeType = null
                    }
                )
            }

            currentType != null -> {
                val def = SelfAssessmentsCatalog.getDefinition(currentType, lang)
                val q = def.questions[questionIndex]
                val progress = (questionIndex + 1).toFloat() / def.questions.size.toFloat()

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(def.title, style = MaterialTheme.typography.titleLarge)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                        )
                        Text(
                            text = "${questionIndex + 1} / ${def.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(def.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(q.text, style = MaterialTheme.typography.titleMedium)

                        q.options.forEachIndexed { optIdx, optLabel ->
                            FilledTonalButton(
                                onClick = {
                                    if (answers.size > questionIndex) {
                                        answers[questionIndex] = optIdx
                                    } else {
                                        answers.add(optIdx)
                                    }
                                    if (questionIndex < def.questions.lastIndex) {
                                        questionIndex++
                                    } else {
                                        val res = SelfAssessmentsCatalog.evaluate(currentType, answers.toList(), lang)
                                        evaluation = res
                                        onSaveAssessment(currentType.name, res.totalScore, res.maxScore, res.levelKey)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("assessment_option_$optIdx")
                            ) {
                                Text(optLabel)
                            }
                        }

                        if (questionIndex > 0) {
                            OutlinedButton(
                                onClick = { questionIndex-- },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(strings.backLabel)
                            }
                        }
                    }
                }
            }

            else -> {
                Text(strings.assessmentsTitle, style = MaterialTheme.typography.titleLarge)
                Text(strings.assessmentsSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                allTests.forEach { def ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activeType = def.type
                                questionIndex = 0
                                answers.clear()
                                evaluation = null
                            }
                            .testTag("assessment_card_${def.type.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Assignment,
                                    contentDescription = def.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(def.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${def.questions.size} Q",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = {
                                    activeType = def.type
                                    questionIndex = 0
                                    answers.clear()
                                    evaluation = null
                                },
                                modifier = Modifier.height(48.dp).testTag("assessment_start_${def.type.name}")
                            ) {
                                Text(strings.assessmentStart)
                            }
                        }
                    }
                }

                if (history.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(strings.assessmentHistoryTitle, style = MaterialTheme.typography.titleMedium)
                            history.take(8).forEach { item ->
                                val title = runCatching {
                                    SelfAssessmentsCatalog.getDefinition(AssessmentType.valueOf(item.type), lang).title
                                }.getOrDefault(item.type)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(title, style = MaterialTheme.typography.bodyLarge)
                                            Text(item.dateIso, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(
                                            text = "${item.score} / ${item.maxScore}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.secondary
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
}

@Composable
private fun AssessmentResultCard(
    strings: SakinaStrings,
    definition: AssessmentDefinition,
    eval: AssessmentEvaluation,
    onOpenEmergency: () -> Unit,
    onRetake: () -> Unit,
    onDone: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.testTag("assessment_result_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(strings.assessmentResultTitle, style = MaterialTheme.typography.titleLarge)
            Text(definition.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                text = "${eval.totalScore} / ${eval.maxScore}",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(eval.levelLabel, style = MaterialTheme.typography.titleMedium)
            Text(eval.guidance, style = MaterialTheme.typography.bodyLarge)

            if (eval.showSupportBanner) {
                Button(
                    onClick = onOpenEmergency,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("assessment_helplines_btn")
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(strings.viewHelplines)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRetake,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(strings.assessmentRetake)
                }
                Button(
                    onClick = onDone,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("assessment_done_btn")
                ) {
                    Text(strings.close)
                }
            }
        }
    }
}
