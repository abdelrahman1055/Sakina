package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.i18n.Digits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.data.ExerciseSession
import com.example.data.SakinaDatabase
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing

/**
 * Shows which exercises actually move his mood, from his own before/after readings.
 * No claims: if an exercise has no readings yet it says so instead of guessing.
 */
@Composable
fun ExerciseImpactScreen(
    strings: SakinaStrings
) {
    val context = LocalContext.current
    var sessions by remember { mutableStateOf<List<ExerciseSession>>(emptyList()) }

    LaunchedEffect(Unit) {
        SakinaDatabase.getInstance(context.applicationContext).sakinaDao()
            .observeExerciseSessions()
            .collect { sessions = it }
    }

    val completed = sessions.filter { it.afterScore != null }
    val byExercise = completed
        .groupBy { it.exerciseId }
        .mapValues { (_, runs) ->
            val deltas = runs.map { it.beforeScore - (it.afterScore ?: it.beforeScore) }
            Triple(runs.size, deltas.average(), deltas.sum())
        }
        .toList()
        .sortedByDescending { it.second.second }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.screenGap)
    ) {
        Text(strings.impactSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (byExercise.isEmpty()) {
            SakinaEmptyState(
                strings = strings,
                title = strings.impactTitle,
                message = strings.impactEmpty
            )
        } else {
            Card(
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(SakinaSpacing.l),
                    verticalArrangement = Arrangement.spacedBy(SakinaSpacing.m)
                ) {
                    byExercise.forEach { (exerciseId, stats) ->
                        val (count, average, _) = stats
                        Row(
                            modifier = Modifier.fillMaxWidth().testTag("impact_$exerciseId"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(exerciseLabel(exerciseId, strings), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    Digits.text(strings.impactSessionsTemplate, count),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatAverage(average),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (average > 0f) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatAverage(value: Double): String {
    val rounded = (value * 10).toInt() / 10.0
    return when {
        rounded > 0 -> "+$rounded"
        rounded < 0 -> "$rounded"
        else -> "0"
    }
}

private fun exerciseLabel(id: String, strings: SakinaStrings): String = when (id) {
    "breathing" -> strings.breathTitle
    "pmr" -> strings.pmrTitle
    "cbt" -> strings.cbtTitle
    "worry" -> strings.worryTitle
    "gratitude" -> strings.gratitudeTitle
    "activation" -> strings.activationTitle
    else -> id
}
