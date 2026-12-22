package com.example.domain

import com.example.data.AssessmentResult
import com.example.data.ExerciseSession
import com.example.data.MedicationDose
import com.example.data.MoodEntry
import com.example.data.SleepEntry
import com.example.i18n.AppLanguage
import com.example.i18n.Digits
import com.example.i18n.SakinaStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The doctor report: what he recorded, summarised the way a clinician reads it, with no
 * interpretation and no diagnosis. Built as plain lines so it can be tested without Android.
 */
data class DoctorReport(
    val title: String,
    val periodLabel: String,
    val moodLines: List<String>,
    val sleepLines: List<String>,
    val assessmentLines: List<String>,
    val safetyLines: List<String> = emptyList(),
    val medicationLines: List<String>,
    val exerciseLines: List<String>,
    val insightLines: List<String>,
    val disclaimer: String
) {
    val isEmpty: Boolean
        get() = moodLines.isEmpty() && sleepLines.isEmpty() && assessmentLines.isEmpty() &&
            medicationLines.isEmpty() && exerciseLines.isEmpty()
}

object DoctorReportBuilder {

    fun build(
        moods: List<MoodEntry>,
        sleep: List<SleepEntry>,
        assessments: List<AssessmentResult>,
        doses: List<MedicationDose>,
        sessions: List<ExerciseSession>,
        strings: SakinaStrings,
        lang: AppLanguage,
        days: Int = 30,
        nowMs: Long = System.currentTimeMillis()
    ): DoctorReport {
        val ar = lang == AppLanguage.AR
        val since = nowMs - days.toLong() * 24L * 60L * 60L * 1000L
        val recentMoods = moods.filter { it.timestamp >= since }
        val recentSleep = sleep.filter { it.timestamp >= since }
        val recentDoses = doses.filter { parseDay(it.dateIso) >= startOfDay(since) }
        val recentSessions = sessions.filter { it.startedAt >= since && it.afterScore != null }

        val period = if (ar) "آخر $days يوم" else "Last $days days"

        val moodLines = if (recentMoods.isEmpty()) {
            emptyList()
        } else {
            val avgMood = recentMoods.map { it.moodScore }.average()
            val avgAnx = recentMoods.map { it.anxietyLevel }.average()
            val avgEnergy = recentMoods.map { it.energyLevel }.average()
            listOf(
                (if (ar) "عدد الأيام المسجلة: " else "Days recorded: ") + recentMoods.size,
                (if (ar) "متوسط المزاج (١-٥): " else "Average mood (1-5): ") + oneDecimal(avgMood),
                (if (ar) "متوسط القلق (١-١٠): " else "Average anxiety (1-10): ") + oneDecimal(avgAnx),
                (if (ar) "متوسط الطاقة (١-١٠): " else "Average energy (1-10): ") + oneDecimal(avgEnergy)
            )
        }

        val sleepLines = if (recentSleep.isEmpty()) {
            emptyList()
        } else {
            val avgHours = recentSleep.map { it.durationHours.toDouble() }.average()
            val avgQuality = recentSleep.map { it.quality }.average()
            val avgAwake = recentSleep.map { it.awakenings }.average()
            listOf(
                (if (ar) "عدد الليالي المسجلة: " else "Nights recorded: ") + recentSleep.size,
                (if (ar) "متوسط ساعات النوم: " else "Average hours of sleep: ") + oneDecimal(avgHours),
                (if (ar) "متوسط جودة النوم (١-٥): " else "Average sleep quality (1-5): ") + oneDecimal(avgQuality),
                (if (ar) "متوسط مرات الصحيان: " else "Average night awakenings: ") + oneDecimal(avgAwake)
            )
        }

        val recentAssessments = assessments.sortedByDescending { it.timestamp }

        val assessmentLines = recentAssessments
            .take(3)
            .map { a ->
                val date = formatDay(a.timestamp)
                "$date — ${a.type}: ${a.score}/${a.maxScore}"
            }

        // A plain record of what he entered, nothing more: the dates the ninth PHQ-9 item was
        // answered above zero. No interpretation and no advice to the reader.
        val itemNineDates = recentAssessments
            .filter { it.type == "DEPRESSION" }
            .filter { (phq9ItemNine(it.answersJson) ?: 0) > 0 }
            .map { formatDay(it.timestamp) }
            .distinct()
        val safetyLines = if (itemNineDates.isEmpty()) {
            emptyList()
        } else {
            listOf(
                if (ar) {
                    "PHQ-9، البند التاسع اتسجل بدرجة أعلى من صفر في: " + itemNineDates.joinToString("، ")
                } else {
                    "PHQ-9, item 9 was recorded above zero on: " + itemNineDates.joinToString(", ")
                }
            )
        }

        val medicationLines = if (recentDoses.isEmpty()) {
            emptyList()
        } else {
            val taken = recentDoses.count { it.taken }
            val bySlot = recentDoses.groupBy { it.timeLabel }.toSortedMap().map { (slot, rows) ->
                val t = rows.count { it.taken }
                "$slot: $t/${rows.size}"
            }
            listOf(
                (if (ar) "الجرعات المسجلة: " else "Doses logged: ") + recentDoses.size,
                (if (ar) "الجرعات اللي اتاخدت: " else "Doses taken: ") + "$taken/${recentDoses.size}",
                (if (ar) "بالتفصيل: " else "By time: ") + bySlot.joinToString(" · ")
            )
        }

        val exerciseLines = if (recentSessions.isEmpty()) {
            emptyList()
        } else {
            recentSessions
                .groupBy { it.exerciseId }
                .map { (id, list) ->
                    val before = list.map { it.beforeScore }.average()
                    val after = list.map { it.afterScore ?: it.beforeScore }.average()
                    val delta = after - before
                    val sign = if (delta >= 0) "+" else ""
                    "$id: ${list.size}× · ${oneDecimal(before)} → ${oneDecimal(after)} ($sign${oneDecimal(delta)})"
                }
                .sorted()
        }

        val insightLines = InsightsEngine.analyze(moods, sleep, emptyList(), lang)
            .take(4)
            .map { it.title + ": " + it.detail }

        return DoctorReport(
            title = if (ar) "ملخص من سكينة" else "Summary from Sakina",
            periodLabel = period,
            moodLines = moodLines,
            sleepLines = sleepLines,
            assessmentLines = assessmentLines,
            safetyLines = safetyLines,
            medicationLines = medicationLines,
            exerciseLines = exerciseLines,
            insightLines = insightLines,
            disclaimer = if (ar) {
                "ده ملخص للي سجّلته بنفسك في تطبيق سكينة، ومش تشخيص ولا تقرير طبي. مفيش هنا أي استنتاج من التطبيق، والأرقام كلها من إدخالك إنت."
            } else {
                "This is a summary of what you recorded yourself in Sakina. It is not a diagnosis or a medical report. Nothing here is inferred by the app; every number comes from your own entries."
            }
        )
    }

    private fun oneDecimal(value: Double): String = Digits.decimal(value)

    /**
     * The ninth PHQ-9 item as it was stored in the answer array (index 8). Null when it was
     * skipped or the record predates the array.
     */
    internal fun phq9ItemNine(answersJson: String): Int? {
        val trimmed = answersJson.trim().removePrefix("[").removeSuffix("]")
        if (trimmed.isBlank()) return null
        val parts = trimmed.split(",")
        if (parts.size < 9) return null
        return parts[8].trim().trim('"').toIntOrNull()
    }

    private fun formatDay(ms: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(ms))

    private fun parseDay(iso: String): Long =
        runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)?.time ?: 0L }.getOrDefault(0L)

    private fun startOfDay(ms: Long): Long = ms - (ms % (24L * 60L * 60L * 1000L))
}
