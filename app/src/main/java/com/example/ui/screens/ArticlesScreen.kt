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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.domain.ArticlesCatalog
import com.example.domain.SakinaArticle
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing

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
    article: SakinaArticle?
) {
    if (article == null) {
        Column(modifier = Modifier.padding(SakinaSpacing.l)) {
            SakinaEmptyState(strings = strings, title = strings.articlesTitle, message = strings.articlesIntro)
        }
        return
    }
    val paragraphs = if (lang == AppLanguage.AR) article.bodyAr else article.bodyEn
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
        paragraphs.forEach { paragraph ->
            Text(paragraph, style = MaterialTheme.typography.bodyLarge)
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
    }
}
