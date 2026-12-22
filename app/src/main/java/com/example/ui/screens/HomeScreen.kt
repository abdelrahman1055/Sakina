package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OnboardingGoal
import com.example.domain.RecommendationCategory
import com.example.domain.RecommendationTarget
import com.example.i18n.Digits
import com.example.ui.viewmodel.SakinaDestination
import com.example.ui.viewmodel.SakinaUiState
import com.example.ui.theme.SakinaRadius

private data class HomeTileItem(
    val tag: String,
    val title: String,
    val icon: ImageVector,
    val dest: SakinaDestination
)

@Composable
fun HomeScreen(
    uiState: SakinaUiState,
    onNavigate: (SakinaDestination) -> Unit,
    onOpenSleepMode: () -> Unit,
    onRecommendationClick: (RecommendationTarget) -> Unit
) {
    val strings = uiState.strings
    val latestMood = uiState.moods.firstOrNull()
    val latestSleep = uiState.sleepEntries.firstOrNull()
    val moodEmojis = listOf("", "😔", "😕", "😐", "🙂", "😌")
    val goal = uiState.settings.onboardingGoal

    val orderedTiles = remember(strings, goal) {
        val base = listOf(
            HomeTileItem("home_tile_breathing", strings.breathTitle, Icons.Rounded.Air, SakinaDestination.BREATHING),
            HomeTileItem("home_tile_sounds", strings.navSounds, Icons.Rounded.GraphicEq, SakinaDestination.SOUNDS),
            HomeTileItem("home_tile_gratitude", strings.gratitudeTitle, Icons.Rounded.Favorite, SakinaDestination.GRATITUDE),
            HomeTileItem("home_tile_report", strings.reportTitle, Icons.Rounded.Description, SakinaDestination.REPORT),
            HomeTileItem("home_tile_assessments", strings.assessmentsTitle, Icons.AutoMirrored.Rounded.Assignment, SakinaDestination.ASSESSMENTS),
            HomeTileItem("home_tile_emergency", strings.emergencyTitle, Icons.Rounded.Call, SakinaDestination.EMERGENCY)
        )
        when (goal) {
            OnboardingGoal.SLEEP -> listOf(
                HomeTileItem("home_tile_sounds", strings.navSounds, Icons.Rounded.GraphicEq, SakinaDestination.SOUNDS),
                HomeTileItem("home_tile_breathing", strings.breathTitle, Icons.Rounded.Air, SakinaDestination.BREATHING),
                HomeTileItem("home_tile_report", strings.reportTitle, Icons.Rounded.Description, SakinaDestination.REPORT),
                HomeTileItem("home_tile_gratitude", strings.gratitudeTitle, Icons.Rounded.Favorite, SakinaDestination.GRATITUDE),
                HomeTileItem("home_tile_assessments", strings.assessmentsTitle, Icons.AutoMirrored.Rounded.Assignment, SakinaDestination.ASSESSMENTS),
                HomeTileItem("home_tile_emergency", strings.emergencyTitle, Icons.Rounded.Call, SakinaDestination.EMERGENCY)
            )
            OnboardingGoal.ANXIETY -> listOf(
                HomeTileItem("home_tile_breathing", strings.breathTitle, Icons.Rounded.Air, SakinaDestination.BREATHING),
                HomeTileItem("home_tile_assessments", strings.assessmentsTitle, Icons.AutoMirrored.Rounded.Assignment, SakinaDestination.ASSESSMENTS),
                HomeTileItem("home_tile_sounds", strings.navSounds, Icons.Rounded.GraphicEq, SakinaDestination.SOUNDS),
                HomeTileItem("home_tile_gratitude", strings.gratitudeTitle, Icons.Rounded.Favorite, SakinaDestination.GRATITUDE),
                HomeTileItem("home_tile_report", strings.reportTitle, Icons.Rounded.Description, SakinaDestination.REPORT),
                HomeTileItem("home_tile_emergency", strings.emergencyTitle, Icons.Rounded.Call, SakinaDestination.EMERGENCY)
            )
            OnboardingGoal.ROUTINE -> listOf(
                HomeTileItem("home_tile_gratitude", strings.gratitudeTitle, Icons.Rounded.Favorite, SakinaDestination.GRATITUDE),
                HomeTileItem("home_tile_breathing", strings.breathTitle, Icons.Rounded.Air, SakinaDestination.BREATHING),
                HomeTileItem("home_tile_sounds", strings.navSounds, Icons.Rounded.GraphicEq, SakinaDestination.SOUNDS),
                HomeTileItem("home_tile_report", strings.reportTitle, Icons.Rounded.Description, SakinaDestination.REPORT),
                HomeTileItem("home_tile_assessments", strings.assessmentsTitle, Icons.AutoMirrored.Rounded.Assignment, SakinaDestination.ASSESSMENTS),
                HomeTileItem("home_tile_emergency", strings.emergencyTitle, Icons.Rounded.Call, SakinaDestination.EMERGENCY)
            )
            else -> base
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(135.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sakina_night_sky_1796126639123),
                        contentDescription = strings.homeWelcomeTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(135.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    )
                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.homeWelcomeTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.homeWelcomeSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onNavigate(SakinaDestination.MOOD) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_log_mood_btn")
                        ) {
                            Text(strings.logMoodAction, maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onOpenSleepMode,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_sleep_mode_btn")
                        ) {
                            Text(strings.sleepMode, maxLines = 1)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onNavigate(SakinaDestination.SOS) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_sos_btn")
                    ) {
                        Icon(Icons.Rounded.Sos, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(strings.sosTitle)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onNavigate(SakinaDestination.SAFETY_PLAN) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("home_safety_plan_btn")
                        ) {
                            Text(strings.safetyPlanTitle, maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { onNavigate(SakinaDestination.MEDS_LOG) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("home_meds_log_btn")
                        ) {
                            Text(strings.medsLogTitle, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Dynamic Recommendation Engine Section
        AnimatedVisibility(
            visible = uiState.recommendation != null,
            enter = fadeIn(tween(200))
        ) {
            uiState.recommendation?.let { rec ->
                val containerColor = when (rec.category) {
                    RecommendationCategory.LOW_OR_ANXIOUS -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    RecommendationCategory.NEUTRAL -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    RecommendationCategory.POSITIVE -> MaterialTheme.colorScheme.surfaceVariant
                }
                Card(
                    shape = SakinaRadius.card,
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recommended_for_you_section")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = strings.recommendedForYou,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = rec.sectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = rec.headline,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = rec.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        rec.items.forEach { item ->
                            Surface(
                                shape = SakinaRadius.innerCard,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onRecommendationClick(item.target) }
                                    .testTag("rec_item_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = iconForTarget(item.target),
                                            contentDescription = item.title,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column {
                                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                item.description,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.size(8.dp))
                                    FilledTonalButton(
                                        onClick = { onRecommendationClick(item.target) },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(strings.openTool)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Insights & Patterns Card (Offline engine)
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().testTag("home_insights_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Insights, contentDescription = strings.insightsTitle, tint = MaterialTheme.colorScheme.secondary)
                    Text(strings.insightsTitle, style = MaterialTheme.typography.titleMedium)
                }
                if (uiState.insights.isEmpty()) {
                    Text(
                        text = strings.insightsEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    uiState.insights.forEach { insight ->
                        Surface(
                            shape = SakinaRadius.innerCard,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(
                                    text = insight.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (insight.isPositive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = insight.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Summary
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.quickSummary, style = MaterialTheme.typography.titleMedium)
                val moodLine = if (latestMood != null) {
                    val em = moodEmojis.getOrElse(latestMood.moodScore) { "😐" }
                    "$em  (${latestMood.moodScore}/5)  •  ${strings.anxietyLevel}: ${latestMood.anxietyLevel}/10"
                } else strings.noMoodYet
                Text(moodLine, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                val sleepLine = if (latestSleep != null) {
                    "${latestSleep.durationHours} ${strings.hoursUnit}  •  ${strings.sleepQuality}: ${latestSleep.quality}/5"
                } else strings.noSleepYet
                Text(sleepLine, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                val streak = uiState.settings.activationStreak
                Text(
                    if (streak <= 0) strings.streakStartHint
                    else "${strings.streakLabel}: ${Digits.number(streak)} ${strings.daysUnit}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Quick Tools Grid (tailored order by onboardingGoal)
        orderedTiles.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { item ->
                    QuickTile(
                        title = item.title,
                        icon = item.icon,
                        modifier = Modifier.weight(1f).testTag(item.tag),
                        onClick = { onNavigate(item.dest) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = SakinaRadius.innerCard,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

private fun iconForTarget(target: RecommendationTarget): ImageVector = when (target) {
    RecommendationTarget.BREATHING_478, RecommendationTarget.BREATHING_46 -> Icons.Rounded.Air
    RecommendationTarget.CBT_THOUGHT_RECORD -> Icons.Rounded.Psychology
    RecommendationTarget.SOUNDS_CALM_PRESET -> Icons.Rounded.GraphicEq
    RecommendationTarget.GRATITUDE_JOURNAL -> Icons.Rounded.Favorite
    RecommendationTarget.BEHAVIORAL_ACTIVATION -> Icons.Rounded.SelfImprovement
    RecommendationTarget.SLEEP_MODE -> Icons.Rounded.Bedtime
}
