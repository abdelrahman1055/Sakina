package com.example

import com.example.data.AssessmentResult
import com.example.data.ExerciseSession
import com.example.data.MedicationDose
import com.example.data.MoodEntry
import com.example.data.SleepEntry
import com.example.domain.DoctorReportBuilder
import com.example.i18n.AppLanguage
import com.example.i18n.Localization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The doctor report has to be honest: averages that match the entries, nothing invented, and a
 * clear line that it is not a diagnosis.
 */
class DoctorReportTests {

    private val strings = Localization.strings(AppLanguage.AR)
    private val now = 1_800_000_000_000L
    private val day = 24L * 60L * 60L * 1000L

    private fun mood(mood: Int, anxiety: Int, energy: Int, daysAgo: Int) = MoodEntry(
        dateIso = "2026-12-20",
        timestamp = now - daysAgo * day,
        moodScore = mood,
        anxietyLevel = anxiety,
        energyLevel = energy
    )

    private fun night(hours: Float, quality: Int, awakenings: Int, daysAgo: Int) = SleepEntry(
        dateIso = "2026-12-20",
        timestamp = now - daysAgo * day,
        bedTime = "23:00",
        wakeTime = "07:00",
        durationHours = hours,
        awakenings = awakenings,
        quality = quality,
        hadCaffeine = false,
        usedPhone = false
    )

    @Test
    fun emptyRecordsGiveAnEmptyReport() {
        val report = DoctorReportBuilder.build(
            moods = emptyList(),
            sleep = emptyList(),
            assessments = emptyList(),
            doses = emptyList(),
            sessions = emptyList(),
            strings = strings,
            lang = AppLanguage.AR,
            nowMs = now
        )
        assertTrue(report.isEmpty)
        assertTrue(report.disclaimer.isNotBlank())
    }

    @Test
    fun averagesMatchTheEntries() {
        val report = DoctorReportBuilder.build(
            moods = listOf(mood(2, 8, 4, 1), mood(4, 4, 8, 2)),
            sleep = listOf(night(6f, 3, 2, 1), night(8f, 5, 0, 2)),
            assessments = emptyList(),
            doses = emptyList(),
            sessions = emptyList(),
            strings = strings,
            lang = AppLanguage.AR,
            nowMs = now
        )
        assertTrue(report.moodLines.any { it.contains("3.0") })
        assertTrue(report.moodLines.any { it.contains("6.0") })
        assertTrue(report.sleepLines.any { it.contains("7.0") })
        assertTrue(report.sleepLines.any { it.contains("4.0") })
    }

    @Test
    fun entriesOlderThanTheWindowAreLeftOut() {
        val report = DoctorReportBuilder.build(
            moods = listOf(mood(5, 1, 9, 90)),
            sleep = emptyList(),
            assessments = emptyList(),
            doses = emptyList(),
            sessions = emptyList(),
            strings = strings,
            lang = AppLanguage.AR,
            days = 30,
            nowMs = now
        )
        assertTrue(report.moodLines.isEmpty())
    }

    @Test
    fun medicationAndExercisesAreSummarised() {
        val doses = listOf(
            MedicationDose(dateIso = "2026-12-19", timeLabel = "09:00", taken = true),
            MedicationDose(dateIso = "2026-12-19", timeLabel = "21:00", taken = false)
        )
        val sessions = listOf(
            ExerciseSession(exerciseId = "breathing", startedAt = now - day, beforeScore = 1, afterScore = 3),
            ExerciseSession(exerciseId = "breathing", startedAt = now - 2 * day, beforeScore = 2, afterScore = 4)
        )
        val report = DoctorReportBuilder.build(
            moods = emptyList(),
            sleep = emptyList(),
            assessments = emptyList(),
            doses = doses,
            sessions = sessions,
            strings = strings,
            lang = AppLanguage.AR,
            nowMs = now
        )
        assertTrue(report.medicationLines.any { it.contains("1/2") })
        assertTrue(report.exerciseLines.any { it.startsWith("breathing") })
        assertTrue(report.exerciseLines.any { it.contains("+2.0") })
    }

    @Test
    fun assessmentScoresAppearNewestFirst() {
        val assessments = listOf(
            AssessmentResult(
                type = "PSS10", score = 22, maxScore = 40, levelKey = "MODERATE",
                dateIso = "2026-12-18", timestamp = now - 2 * day
            ),
            AssessmentResult(
                type = "WHO5", score = 40, maxScore = 100, levelKey = "LOW",
                dateIso = "2026-12-20", timestamp = now - 1 * day
            )
        )
        val report = DoctorReportBuilder.build(
            moods = emptyList(),
            sleep = emptyList(),
            assessments = assessments,
            doses = emptyList(),
            sessions = emptyList(),
            strings = strings,
            lang = AppLanguage.AR,
            nowMs = now
        )
        assertEquals(2, report.assessmentLines.size)
        assertTrue(report.assessmentLines.first().contains("WHO5"))
    }

    @Test
    fun theDisclaimerSaysItIsNotADiagnosis() {
        val report = DoctorReportBuilder.build(
            moods = listOf(mood(3, 5, 5, 1)),
            sleep = emptyList(),
            assessments = emptyList(),
            doses = emptyList(),
            sessions = emptyList(),
            strings = strings,
            lang = AppLanguage.AR,
            nowMs = now
        )
        assertTrue(report.disclaimer.contains("مش تشخيص"))
    }
}
