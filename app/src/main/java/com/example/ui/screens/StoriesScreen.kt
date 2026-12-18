package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.example.domain.SakinaStory
import com.example.domain.StoriesCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing

/** Bedtime stories: readable now, listenable once his own recordings land. */
@Composable
fun StoriesScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    onOpenStory: (String) -> Unit
) {
    val stories = StoriesCatalog.all
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.screenGap)
    ) {
        Text(
            strings.storiesIntro,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (stories.isEmpty()) {
            SakinaEmptyState(strings = strings, title = strings.storiesTitle, message = strings.storiesIntro)
        }
        stories.forEach { story ->
            Card(
                onClick = { onOpenStory(story.id) },
                shape = SakinaRadius.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().testTag("story_${story.id}")
            ) {
                Column(
                    modifier = Modifier.padding(SakinaSpacing.l),
                    verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xs)
                ) {
                    Text(
                        if (lang == AppLanguage.AR) story.titleAr else story.titleEn,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        strings.storyMinutesTemplate.replace("%d", story.minutes.toString()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun StoryReaderScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    story: SakinaStory?
) {
    if (story == null) {
        Column(modifier = Modifier.padding(SakinaSpacing.l)) {
            SakinaEmptyState(strings = strings, title = strings.storiesTitle, message = strings.storiesIntro)
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.m)
    ) {
        Text(
            if (lang == AppLanguage.AR) story.titleAr else story.titleEn,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            strings.storyMinutesTemplate.replace("%d", story.minutes.toString()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (story.audioAsset == null) {
            Text(
                strings.storyAudioPending,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        story.bodyAr.forEach { line ->
            Text(line, style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            strings.storyGoodNight,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}
