package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.domain.GuideExerciseMap
import com.example.domain.GuideRead
import com.example.domain.GuideSection
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing
import com.example.ui.theme.readerBodyStyle

/**
 * A long guide: sub-topics first, each with its own reads, then the exercises that belong to it.
 * The point is that it reads like a section of a book, not a list of ten cards.
 */
@Composable
fun GuideSectionScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    section: GuideSection?,
    onOpenRead: (String) -> Unit,
    onOpenExercise: (String) -> Unit
) {
    if (section == null) {
        Column(modifier = Modifier.padding(SakinaSpacing.l)) {
            SakinaEmptyState(
                strings = strings,
                title = strings.articlesTitle,
                message = strings.articlesIntro
            )
        }
        return
    }
    val isAr = lang == AppLanguage.AR
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.screenGap)
    ) {
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(SakinaSpacing.l),
                verticalArrangement = Arrangement.spacedBy(SakinaSpacing.s)
            ) {
                Text(
                    if (isAr) section.titleAr else section.titleEn,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    if (isAr) section.introAr else section.introEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    strings.articleNotTreatment,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(strings.guideTopicsLabel, style = MaterialTheme.typography.titleMedium)

        section.topics.forEach { topic ->
            Card(
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().testTag("guide_topic_${topic.id}")
            ) {
                Column(
                    modifier = Modifier.padding(SakinaSpacing.l),
                    verticalArrangement = Arrangement.spacedBy(SakinaSpacing.s)
                ) {
                    Text(
                        if (isAr) topic.titleAr else topic.titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    topic.reads.forEachIndexed { index, read ->
                        if (index > 0) HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenRead(read.id) }
                                .padding(vertical = SakinaSpacing.s)
                                .testTag("guide_read_${read.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SakinaSpacing.s)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (isAr) read.titleAr else read.titleEn,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    strings.articleMinutesTemplate.replace("%d", read.minutes.toString()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (section.exercises.isNotEmpty()) {
            Text(strings.guideExercisesLabel, style = MaterialTheme.typography.titleMedium)
            section.exercises.forEach { exercise ->
                Card(
                    onClick = { onOpenExercise(exercise.key) },
                    shape = SakinaRadius.card,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().testTag("guide_exercise_${exercise.key}")
                ) {
                    Column(
                        modifier = Modifier.padding(SakinaSpacing.l),
                        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xxs)
                    ) {
                        Text(
                            if (isAr) exercise.titleAr else exercise.titleEn,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            if (isAr) exercise.noteAr else exercise.noteEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GuideReaderScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    read: GuideRead?,
    readingScale: Float = 1f,
    comfortableReading: Boolean = false,
    onOpenExercise: (String) -> Unit = {}
) {
    if (read == null) {
        Column(modifier = Modifier.padding(SakinaSpacing.l)) {
            SakinaEmptyState(
                strings = strings,
                title = strings.articlesTitle,
                message = strings.articlesIntro
            )
        }
        return
    }
    val isAr = lang == AppLanguage.AR
    val paragraphs = if (isAr) read.bodyAr else read.bodyEn
    val bodyStyle = readerBodyStyle(readingScale, comfortableReading)
    val exerciseKey = GuideExerciseMap.forRead(read.id)
    val summary = if (isAr) read.summaryAr else read.summaryEn
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.m)
    ) {
        Text(
            if (isAr) read.titleAr else read.titleEn,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            strings.articleMinutesTemplate.replace("%d", read.minutes.toString()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (summary.isNotEmpty()) {
            Card(
                shape = SakinaRadius.innerCard,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(SakinaSpacing.m),
                    verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xxs)
                ) {
                    Text(
                        strings.summaryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    summary.forEach { line ->
                        Text(
                            line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
        paragraphs.forEach { paragraph ->
            Text(paragraph, style = bodyStyle)
        }
        Card(
            shape = SakinaRadius.innerCard,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(SakinaSpacing.m),
                verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xs)
            ) {
                Text(
                    if (isAr) read.sourceAr else read.sourceEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    strings.articleNotTreatment,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            strings.articleSeeProfessional,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        if (exerciseKey != null) {
            Button(
                onClick = { onOpenExercise(exerciseKey) },
                modifier = Modifier.fillMaxWidth().testTag("read_exercise_${read.id}")
            ) {
                Text(strings.openExercise)
            }
        }
    }
}
