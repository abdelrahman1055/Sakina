package com.example.domain

import com.example.data.MoodEntry
import com.example.data.SleepEntry
import com.example.i18n.SakinaStrings

enum class RecommendationCategory {
    LOW_OR_ANXIOUS,
    NEUTRAL,
    POSITIVE
}

enum class RecommendationTarget {
    BREATHING_478,
    BREATHING_46,
    CBT_THOUGHT_RECORD,
    SOUNDS_CALM_PRESET,
    GRATITUDE_JOURNAL,
    BEHAVIORAL_ACTIVATION,
    SLEEP_MODE
}

data class RecommendationItem(
    val id: String,
    val title: String,
    val description: String,
    val target: RecommendationTarget
)

data class RecommendationResult(
    val category: RecommendationCategory,
    val sectionTitle: String,
    val headline: String,
    val subtitle: String,
    val items: List<RecommendationItem>
)

object MoodRecommendationEngine {

    fun evaluate(
        latestMood: MoodEntry?,
        latestSleep: SleepEntry?,
        strings: SakinaStrings
    ): RecommendationResult? {
        if (latestMood == null) return null

        val isLowMood = latestMood.moodScore <= 2
        val isHighAnxiety = latestMood.anxietyLevel >= 7
        val isNeutral = latestMood.moodScore == 3 && !isHighAnxiety

        val items = mutableListOf<RecommendationItem>()
        val category: RecommendationCategory
        val headline: String
        val subtitle: String

        when {
            isLowMood || isHighAnxiety -> {
                category = RecommendationCategory.LOW_OR_ANXIOUS
                headline = strings.recLowMoodTitle
                subtitle = strings.recLowMoodSubtitle

                if (isHighAnxiety) {
                    items += RecommendationItem(
                        id = "breath_478",
                        title = strings.recBreath478Title,
                        description = strings.recBreath478Desc,
                        target = RecommendationTarget.BREATHING_478
                    )
                } else {
                    items += RecommendationItem(
                        id = "breath_46",
                        title = strings.recBreath46Title,
                        description = strings.recBreath46Desc,
                        target = RecommendationTarget.BREATHING_46
                    )
                }

                items += RecommendationItem(
                    id = "cbt_record",
                    title = strings.recCbtTitle,
                    description = strings.recCbtDesc,
                    target = RecommendationTarget.CBT_THOUGHT_RECORD
                )

                items += RecommendationItem(
                    id = "calm_soundscape",
                    title = strings.recSoundCalmTitle,
                    description = strings.recSoundCalmDesc,
                    target = RecommendationTarget.SOUNDS_CALM_PRESET
                )
            }

            isNeutral -> {
                category = RecommendationCategory.NEUTRAL
                headline = strings.recNeutralTitle
                subtitle = strings.recNeutralSubtitle

                items += RecommendationItem(
                    id = "gratitude",
                    title = strings.recGratitudeTitle,
                    description = strings.recGratitudeDesc,
                    target = RecommendationTarget.GRATITUDE_JOURNAL
                )

                items += RecommendationItem(
                    id = "activation",
                    title = strings.recActivationTitle,
                    description = strings.recActivationDesc,
                    target = RecommendationTarget.BEHAVIORAL_ACTIVATION
                )
            }

            else -> {
                category = RecommendationCategory.POSITIVE
                headline = strings.recPositiveTitle
                subtitle = strings.recPositiveSubtitle

                items += RecommendationItem(
                    id = "gratitude_pos",
                    title = strings.recGratitudeTitle,
                    description = strings.recGratitudeDesc,
                    target = RecommendationTarget.GRATITUDE_JOURNAL
                )

                items += RecommendationItem(
                    id = "sleep_prep",
                    title = strings.recSleepPrepTitle,
                    description = strings.recSleepPrepDesc,
                    target = RecommendationTarget.SLEEP_MODE
                )
            }
        }

        // Optional sleep support suggestion if last sleep was short (< 6h)
        if (latestSleep != null && latestSleep.durationHours in 0.5f..5.9f &&
            items.none { it.target == RecommendationTarget.SLEEP_MODE }
        ) {
            items += RecommendationItem(
                id = "sleep_recovery",
                title = strings.recSleepPrepTitle,
                description = strings.recSleepPrepDesc,
                target = RecommendationTarget.SLEEP_MODE
            )
        }

        return RecommendationResult(
            category = category,
            sectionTitle = strings.recommendedForYou,
            headline = headline,
            subtitle = subtitle,
            items = items
        )
    }
}
