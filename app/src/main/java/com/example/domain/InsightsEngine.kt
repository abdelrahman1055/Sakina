package com.example.domain

import com.example.data.BehavioralTask
import com.example.data.MoodEntry
import com.example.data.SleepEntry
import com.example.i18n.AppLanguage
import kotlin.math.abs

data class WellnessInsight(
    val id: String,
    val title: String,
    val detail: String,
    val isPositive: Boolean = true
)

object InsightsEngine {

    fun analyze(
        moods: List<MoodEntry>,
        sleepEntries: List<SleepEntry>,
        tasks: List<BehavioralTask>,
        lang: AppLanguage
    ): List<WellnessInsight> {
        val isAr = lang == AppLanguage.AR
        val insights = mutableListOf<WellnessInsight>()

        // 1. Caffeine vs Sleep Quality & Duration
        if (sleepEntries.size >= 3) {
            val withCaff = sleepEntries.filter { it.hadCaffeine }
            val noCaff = sleepEntries.filter { !it.hadCaffeine }
            if (withCaff.isNotEmpty() && noCaff.isNotEmpty()) {
                val avgQWith = withCaff.map { it.quality }.average()
                val avgQWithout = noCaff.map { it.quality }.average()
                val avgHWith = withCaff.map { it.durationHours.toDouble() }.average()
                val avgHWithout = noCaff.map { it.durationHours.toDouble() }.average()
                if (abs(avgQWithout - avgQWith) >= 0.3 || abs(avgHWithout - avgHWith) >= 0.3) {
                    insights += WellnessInsight(
                        id = "caffeine_sleep",
                        title = if (isAr) "تأثير الكافيين على نومك" else "Caffeine & Your Sleep",
                        detail = if (isAr) {
                            "الليالي اللي بدون كافيين متوسط جودتها %.1f/5 (%.1f س) مقابل %.1f/5 (%.1f س) مع الكافيين."
                                .format(avgQWithout, avgHWithout, avgQWith, avgHWith)
                        } else {
                            "Nights without caffeine average %.1f/5 quality (%.1fh) vs %.1f/5 (%.1fh) with caffeine."
                                .format(avgQWithout, avgHWithout, avgQWith, avgHWith)
                        },
                        isPositive = avgQWithout >= avgQWith
                    )
                }
            }

            // 2. Phone before bed vs Sleep Quality
            val withPhone = sleepEntries.filter { it.usedPhone }
            val noPhone = sleepEntries.filter { !it.usedPhone }
            if (withPhone.isNotEmpty() && noPhone.isNotEmpty()) {
                val avgQWith = withPhone.map { it.quality }.average()
                val avgQWithout = noPhone.map { it.quality }.average()
                if (abs(avgQWithout - avgQWith) >= 0.3) {
                    insights += WellnessInsight(
                        id = "phone_sleep",
                        title = if (isAr) "الموبايل قبل النوم" else "Screen Time Before Bed",
                        detail = if (isAr) {
                            "من غير موبايل قبل النوم جودة نومك %.1f/5 مقابل %.1f/5 عند استخدامه."
                                .format(avgQWithout, avgQWith)
                        } else {
                            "Phone-free nights average %.1f/5 quality vs %.1f/5 when using your phone."
                                .format(avgQWithout, avgQWith)
                        },
                        isPositive = avgQWithout >= avgQWith
                    )
                }
            }
        }

        // 3. Mood & Anxiety on days with completed behavioral tasks
        if (moods.size >= 2 && tasks.any { !it.lastCompletedDateIso.isNullOrBlank() }) {
            val activeDates = tasks.mapNotNull { it.lastCompletedDateIso }.toSet()
            val onTaskDays = moods.filter { it.dateIso in activeDates }
            val onRestDays = moods.filter { it.dateIso !in activeDates }
            if (onTaskDays.isNotEmpty() && onRestDays.isNotEmpty()) {
                val mTask = onTaskDays.map { it.moodScore }.average()
                val mRest = onRestDays.map { it.moodScore }.average()
                val aTask = onTaskDays.map { it.anxietyLevel }.average()
                val aRest = onRestDays.map { it.anxietyLevel }.average()
                insights += WellnessInsight(
                    id = "tasks_mood",
                    title = if (isAr) "أثر التنشيط السلوكي" else "Behavioral Activation Impact",
                    detail = if (isAr) {
                        "في أيام إتمام مهمة، متوسط المزاج %.1f/5 والقلق %.1f/10 (مقابل %.1f/5 وقلق %.1f/10)."
                            .format(mTask, aTask, mRest, aRest)
                    } else {
                        "On days with a completed task, mood averages %.1f/5 & anxiety %.1f/10 (vs %.1f/5 & %.1f/10)."
                            .format(mTask, aTask, mRest, aRest)
                    },
                    isPositive = mTask >= mRest
                )
            }
        }

        // 4. Top mood trigger tags associated with higher anxiety or lower mood
        if (moods.size >= 2) {
            val tagStats = linkedMapOf<String, MutableList<MoodEntry>>()
            moods.forEach { m ->
                m.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { tag ->
                    tagStats.getOrPut(tag) { mutableListOf() }.add(m)
                }
            }
            val topTrigger = tagStats.entries
                .filter { it.value.isNotEmpty() }
                .maxWithOrNull(
                    compareBy<Map.Entry<String, MutableList<MoodEntry>>> { it.value.size }
                        .thenBy { it.value.map { m -> m.anxietyLevel }.average() }
                )
            if (topTrigger != null) {
                val localizedTag = localizeTag(topTrigger.key, isAr)
                val avgAnx = topTrigger.value.map { it.anxietyLevel }.average()
                val avgMood = topTrigger.value.map { it.moodScore }.average()
                insights += WellnessInsight(
                    id = "top_tag_${topTrigger.key}",
                    title = if (isAr) "أبرز سياق مرتبط بمزاجك" else "Most Frequent Mood Context",
                    detail = if (isAr) {
                        "«%s» اتكرر %d مرة (متوسط المزاج %.1f/5، القلق %.1f/10)."
                            .format(localizedTag, topTrigger.value.size, avgMood, avgAnx)
                    } else {
                        "\"%s\" appeared %d times (avg mood %.1f/5, anxiety %.1f/10)."
                            .format(localizedTag, topTrigger.value.size, avgMood, avgAnx)
                    },
                    isPositive = avgAnx < 6.0
                )
            }
        }

        return insights
    }

    private fun localizeTag(tag: String, isAr: Boolean): String = when (tag.lowercase()) {
        "work" -> if (isAr) "شغل" else "Work"
        "family" -> if (isAr) "عيلة" else "Family"
        "health" -> if (isAr) "صحة" else "Health"
        "sleep" -> if (isAr) "نوم" else "Sleep"
        else -> tag
    }
}
