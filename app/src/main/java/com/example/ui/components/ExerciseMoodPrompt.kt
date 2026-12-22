package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.i18n.Digits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseSession
import com.example.data.SakinaDatabase
import com.example.i18n.SakinaStrings
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing
import kotlinx.coroutines.launch

private val MOOD_FACES = listOf("😣", "😕", "😐", "🙂", "😌")

/**
 * One tap before an exercise and one tap after it, so the app can show which exercises actually
 * change how he feels instead of guessing. Self-contained: a screen adds a single line.
 */
@Composable
fun ExerciseMoodPrompt(
    exerciseId: String,
    strings: SakinaStrings,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var open by remember { mutableStateOf<ExerciseSession?>(null) }
    var lastFinished by remember { mutableStateOf<ExerciseSession?>(null) }

    LaunchedEffect(exerciseId) {
        val dao = SakinaDatabase.getInstance(context.applicationContext).sakinaDao()
        dao.observeExerciseSessions().collect { sessions ->
            val mine = sessions.filter { it.exerciseId == exerciseId }
            open = mine.firstOrNull { it.afterScore == null }
            lastFinished = mine.firstOrNull { it.afterScore != null }
        }
    }

    fun start(score: Int) {
        scope.launch {
            runCatching {
                SakinaDatabase.getInstance(context.applicationContext).sakinaDao()
                    .insertExerciseSession(
                        ExerciseSession(exerciseId = exerciseId, beforeScore = score)
                    )
            }
        }
    }

    fun finish(session: ExerciseSession, score: Int) {
        scope.launch {
            runCatching {
                SakinaDatabase.getInstance(context.applicationContext).sakinaDao()
                    .updateExerciseSession(
                        session.copy(afterScore = score, finishedAt = System.currentTimeMillis())
                    )
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth().testTag("mood_prompt_$exerciseId"),
        shape = SakinaRadius.innerCard,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(SakinaSpacing.m),
            verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xs)
        ) {
            Text(
                if (open == null) strings.moodPromptBefore else strings.moodPromptAfter,
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SakinaSpacing.s),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MOOD_FACES.forEachIndexed { index, face ->
                    val score = index + 1
                    Surface(
                        onClick = {
                            val session = open
                            if (session == null) start(score) else finish(session, score)
                        },
                        shape = RoundedCornerShape(SakinaSpacing.m),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("mood_prompt_${exerciseId}_$score")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(face, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            val finished = lastFinished
            if (open == null && finished?.afterScore != null) {
                val delta = finished.beforeScore - finished.afterScore
                Text(
                    when {
                        delta > 0 -> Digits.text(strings.moodPromptBetterTemplate, delta)
                        delta == 0 -> strings.moodPromptSame
                        else -> strings.moodPromptHeavier
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
