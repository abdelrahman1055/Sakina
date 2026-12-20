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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.domain.ArticlesCatalog
import com.example.domain.GuideExerciseMap
import com.example.domain.SakinaArticle
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing
import com.example.ui.theme.readerBodyStyle

/** Short reads, two minutes each, in his own dialect. */
@Composable
fun ArticlesScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    onOpenArticle: (String) -> Unit
) {
    val articles = ArticlesCatalog.all
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.screenGap)
    ) {
        Text(
            strings.articlesIntro,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (articles.isEmpty()) {
            SakinaEmptyState(strings = strings, title = strings.articlesTitle, message = strings.articlesIntro)
        }
        articles.forEach { article ->
            Card(
                onClick = { onOpenArticle(article.id) },
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().testTag("article_${article.id}")
            ) {
                Column(
                    modifier = Modifier.padding(SakinaSpacing.l),
                    verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xs)
                ) {
                    Text(
                        if (lang == AppLanguage.AR) article.titleAr else article.titleEn,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        strings.articleMinutesTemplate.replace("%d", article.minutes.toString()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ArticleReaderScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    article: SakinaArticle?,
    readingScale: Float = 1f,
    comfortableReading: Boolean = false,
    onOpenExercise: (String) -> Unit = {}
) {
    if (article == null) {
        Column(modifier = Modifier.padding(SakinaSpacing.l)) {
            SakinaEmptyState(strings = strings, title = strings.articlesTitle, message = strings.articlesIntro)
        }
        return
    }
    val paragraphs = if (lang == AppLanguage.AR) article.bodyAr else article.bodyEn
    val bodyStyle = readerBodyStyle(readingScale, comfortableReading)
    val exerciseKey = GuideExerciseMap.forRead(article.id)
    val summary = if (lang == AppLanguage.AR) article.summaryAr else article.summaryEn
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.m)
    ) {
        Text(
            if (lang == AppLanguage.AR) article.titleAr else article.titleEn,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            strings.articleMinutesTemplate.replace("%d", article.minutes.toString()),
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
            Column(modifier = Modifier.padding(SakinaSpacing.m), verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xs)) {
                Text(
                    if (lang == AppLanguage.AR) article.sourceAr else article.sourceEn,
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
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                strings.articleSeeProfessional,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        if (exerciseKey != null) {
            Button(
                onClick = { onOpenExercise(exerciseKey) },
                modifier = Modifier.fillMaxWidth().testTag("article_exercise_${article.id}")
            ) {
                Text(strings.openExercise)
            }
        }
    }
}
