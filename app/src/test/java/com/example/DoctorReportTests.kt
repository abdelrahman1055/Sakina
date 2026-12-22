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
import org.junit.Assert.assertNull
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

/**
 * The questionnaires section is a record of what he entered: the last three results with their
 * dates, and a plain line for the dates the ninth PHQ-9 item was answered above zero.
 */
class DoctorReportSafetyRecordTests {

    private val now = 1_800_000_000_000L
    private val day = 24L * 60L * 60L * 1000L
    private val stringsAr = Localization.strings(AppLanguage.AR)
    private val stringsEn = Localization.strings(AppLanguage.EN)

    private fun result(
        type: String,
        score: Int,
        maxScore: Int,
        levelKey: String,
        answers: String,
        daysAgo: Int
    ) = AssessmentResult(
        type = type,
        score = score,
        maxScore = maxScore,
        levelKey = levelKey,
        dateIso = "2026-12-20",
        timestamp = now - daysAgo * day,
        answersJson = answers
    )

    private val expectedDate: String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(now - 2 * day))

    private fun build(assessments: List<AssessmentResult>, lang: AppLanguage) = DoctorReportBuilder.build(
        moods = emptyList(),
        sleep = emptyList(),
        assessments = assessments,
        doses = emptyList(),
        sessions = emptyList(),
        strings = if (lang == AppLanguage.AR) stringsAr else stringsEn,
        lang = lang,
        nowMs = now
    )

    @Test
    fun itemNineIsReadFromTheNinthAnswer() {
        assertEquals(2, DoctorReportBuilder.phq9ItemNine("[1,0,3,2,1,0,2,1,2]"))
        assertEquals(0, DoctorReportBuilder.phq9ItemNine("[1,0,3,2,1,0,2,1,0]"))
        assertNull(DoctorReportBuilder.phq9ItemNine("[1,0,3]"))
        assertNull(DoctorReportBuilder.phq9ItemNine(""))
        assertEquals(1, DoctorReportBuilder.phq9ItemNine("[1,0,3,2,1,0,2,1,\"1\"]"))
    }

    @Test
    fun onlyThreeQuestionnairesAreListed() {
        val many = (0..5).map { result("DEPRESSION", 5, 27, "MINIMAL", "[0,0,0,0,0,0,0,0,0]", it) }
        val report = build(many, AppLanguage.AR)
        assertEquals(3, report.assessmentLines.size)
        assertTrue("no safety line when item 9 is zero", report.safetyLines.isEmpty())
    }

    @Test
    fun itemNineAboveZeroIsRecordedAsAPlainDate() {
        val low = listOf(
            result("DEPRESSION", 4, 27, "MINIMAL", "[0,0,0,0,0,0,0,0,1]", 2)
        )
        val ar = build(low, AppLanguage.AR)
        assertEquals(1, ar.safetyLines.size)
        val arLine = ar.safetyLines.first()
        assertTrue("ar line names the questionnaire", arLine.contains("PHQ-9"))
        assertTrue("ar line names the item", arLine.contains("التاسع"))
        assertTrue("ar line carries the date", arLine.contains(expectedDate))
        listOf("خطير", "عالي", "شديد", "خطر", "لازم", "يفضل").forEach {
            assertTrue("ar line must not interpret: $it", !arLine.contains(it))
        }

        val en = build(low, AppLanguage.EN)
        assertEquals(1, en.safetyLines.size)
        val enLine = en.safetyLines.first()
        assertTrue("en line names the questionnaire", enLine.contains("PHQ-9"))
        assertTrue("en line carries the date", enLine.contains(expectedDate))
        listOf("severe", "high risk", "should", "urgent", "danger").forEach {
            assertTrue("en line must not interpret: $it", !enLine.lowercase().contains(it))
        }
    }

    @Test
    fun itemNineOnlyCountsForTheDepressionQuestionnaire() {
        val other = listOf(result("ANXIETY", 3, 21, "MINIMAL", "[0,0,0,0,0,0,0,0,3]", 1))
        assertTrue(build(other, AppLanguage.AR).safetyLines.isEmpty())
    }
}

class DigitsTests {

    @Test
    fun appNumbersStayLatinInBothLanguages() {
        val arTemplate = "المدة %d دقايق"
        val out = com.example.i18n.Digits.text(arTemplate, 12)
        assertTrue(out.contains("12"))
        assertTrue("no arabic-indic digits", Regex("[\\u0660-\\u0669]").find(out) == null)
        assertEquals("3.5", com.example.i18n.Digits.decimal(3.456))
        assertEquals("4", com.example.i18n.Digits.number(4))
    }
}
