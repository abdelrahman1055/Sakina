package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.audio.StoryPlayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.SakinaStory
import com.example.domain.StoriesCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.Digits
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
                        Digits.text(strings.storyMinutesTemplate, story.minutes),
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
            Digits.text(strings.storyMinutesTemplate, story.minutes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!StoriesCatalog.AUDIO_READY || story.audioAsset == null) {
            Text(
                strings.storyAudioPending,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        } else {
            val context = LocalContext.current
            Button(
                onClick = { StoryPlayer.toggle(context, story) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("story_play_${story.id}")
            ) {
                Text(strings.storyListenLabel)
            }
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
