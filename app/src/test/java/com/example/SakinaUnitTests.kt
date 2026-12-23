package com.example

import androidx.compose.ui.unit.LayoutDirection
import com.example.audio.SoundCatalog
import com.example.audio.SoundSynthesizer
import com.example.data.BehavioralTask
import com.example.data.MoodEntry
import com.example.data.SakinaRepository
import com.example.data.SleepEntry
import com.example.domain.AssessmentType
import com.example.domain.CognitiveDistortions
import com.example.domain.HelplineCatalog
import com.example.domain.InsightsEngine
import com.example.domain.MoodRecommendationEngine
import com.example.domain.RecommendationCategory
import com.example.domain.RecommendationTarget
import com.example.domain.ReportExporter
import com.example.domain.SelfAssessmentsCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.Localization
import com.example.security.SakinaSecurity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

class SakinaUnitTests {

    private fun loadAssessmentsJsonFromWorkspace() {
        val candidates = listOf(
            File("src/main/assets/assessments.json"),
            File("app/src/main/assets/assessments.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate assessments.json from ${File(".").absolutePath}")
        SelfAssessmentsCatalog.loadAdditionalFromJson(file.readText(Charsets.UTF_8))
    }

    @Test
    fun soundSynthesizer_allCatalogTracksIncludingWindAndFireplaceProduceNonZeroAudio() {
        val synth = SoundSynthesizer(sampleRate = 44100)
        assertTrue(SoundCatalog.tracks.size >= 21)
        assertNotNull(SoundCatalog.byId("nat_wind"))
        assertNotNull(SoundCatalog.byId("nat_fireplace"))

        SoundCatalog.tracks.forEach { spec ->
            val pcm = synth.renderStereoFrames(
                frameCount = 2048,
                activeVolumes = mapOf(spec.id to 0.7f),
                masterGain = 1.0f
            )
            assertEquals(2048 * 2, pcm.size)
            val maxAmplitude = pcm.maxOf { abs(it.toInt()) }
            assertTrue("Track ${spec.id} produced silence", maxAmplitude > 50)
        }
    }

    @Test
    fun soundSynthesizer_binauralProducesDistinctLeftAndRightChannels() {
        val synth = SoundSynthesizer(sampleRate = 44100)
        val pcm = synth.renderStereoFrames(
            frameCount = 4096,
            activeVolumes = mapOf("bin_theta" to 0.8f),
            masterGain = 1.0f
        )
        var diffCount = 0
        for (i in 0 until 4096) {
            if (pcm[i * 2] != pcm[i * 2 + 1]) diffCount++
        }
        assertTrue("Binaural channels must differ for beat generation", diffCount > 100)
    }

    @Test
    fun soundSynthesizer_mixerAndMasterFadeGainScaleCorrectly() {
        val synth = SoundSynthesizer(sampleRate = 44100)
        val full = synth.renderStereoFrames(1024, mapOf("freq_432" to 0.5f, "nat_rain" to 0.5f), 1.0f)
        synth.resetPhases()
        val faded = synth.renderStereoFrames(1024, mapOf("freq_432" to 0.5f, "nat_rain" to 0.5f), 0.1f)
        val avgFull = full.map { abs(it.toInt()) }.average()
        val avgFaded = faded.map { abs(it.toInt()) }.average()
        assertTrue("Faded gain should reduce output amplitude", avgFaded < avgFull * 0.4)
    }

    @Test
    fun recommendationEngine_lowMoodOrHighAnxiety_suggestsBreathingCbtAndSounds() {
        val strings = Localization.strings(AppLanguage.EN)
        val anxiousMood = MoodEntry(
            dateIso = "2026-12-01",
            moodScore = 3,
            anxietyLevel = 8,
            energyLevel = 4
        )
        val rec = MoodRecommendationEngine.evaluate(anxiousMood, null, strings)
        assertNotNull(rec)
        assertEquals(RecommendationCategory.LOW_OR_ANXIOUS, rec!!.category)
        val targets = rec.items.map { it.target }
        assertTrue(targets.contains(RecommendationTarget.BREATHING_478))
        assertTrue(targets.contains(RecommendationTarget.CBT_THOUGHT_RECORD))
        assertTrue(targets.contains(RecommendationTarget.SOUNDS_CALM_PRESET))
    }

    @Test
    fun recommendationEngine_lowMoodLowAnxiety_suggestsBreathing46CbtAndSounds() {
        val strings = Localization.strings(AppLanguage.AR)
        val lowMood = MoodEntry(
            dateIso = "2026-12-01",
            moodScore = 1,
            anxietyLevel = 4,
            energyLevel = 2
        )
        val rec = MoodRecommendationEngine.evaluate(lowMood, null, strings)
        assertNotNull(rec)
        assertEquals(RecommendationCategory.LOW_OR_ANXIOUS, rec!!.category)
        val targets = rec.items.map { it.target }
        assertTrue(targets.contains(RecommendationTarget.BREATHING_46))
        assertTrue(targets.contains(RecommendationTarget.CBT_THOUGHT_RECORD))
        assertTrue(targets.contains(RecommendationTarget.SOUNDS_CALM_PRESET))
    }

    @Test
    fun recommendationEngine_neutralMood_suggestsGratitudeAndActivation() {
        val strings = Localization.strings(AppLanguage.AR)
        val neutralMood = MoodEntry(
            dateIso = "2026-12-01",
            moodScore = 3,
            anxietyLevel = 4,
            energyLevel = 5
        )
        val rec = MoodRecommendationEngine.evaluate(neutralMood, null, strings)
        assertNotNull(rec)
        assertEquals(RecommendationCategory.NEUTRAL, rec!!.category)
        val targets = rec.items.map { it.target }
        assertTrue(targets.contains(RecommendationTarget.GRATITUDE_JOURNAL))
        assertTrue(targets.contains(RecommendationTarget.BEHAVIORAL_ACTIVATION))
    }

    @Test
    fun sleepCalculation_handlesOvernightCorrectly() {
        assertEquals(8.0f, SakinaRepository.calculateSleepHours("23:00", "07:00"), 0.05f)
        assertEquals(7.5f, SakinaRepository.calculateSleepHours("23:30", "07:00"), 0.05f)
        assertEquals(6.5f, SakinaRepository.calculateSleepHours("01:00", "07:30"), 0.05f)
    }

    @Test
    fun consecutiveLowMoodDetector_triggersOnThreeConsecutiveDays() {
        val threeLow = listOf(
            MoodEntry(dateIso = "2026-12-01", timestamp = 300, moodScore = 1, anxietyLevel = 7, energyLevel = 2),
            MoodEntry(dateIso = "2026-11-30", timestamp = 200, moodScore = 2, anxietyLevel = 6, energyLevel = 3),
            MoodEntry(dateIso = "2026-11-29", timestamp = 100, moodScore = 2, anxietyLevel = 7, energyLevel = 3)
        )
        assertTrue(SakinaRepository.hasConsecutiveLowMood(threeLow, 3))

        val brokenStreak = listOf(
            MoodEntry(dateIso = "2026-12-01", timestamp = 300, moodScore = 1, anxietyLevel = 7, energyLevel = 2),
            MoodEntry(dateIso = "2026-11-30", timestamp = 200, moodScore = 4, anxietyLevel = 3, energyLevel = 6),
            MoodEntry(dateIso = "2026-11-29", timestamp = 100, moodScore = 1, anxietyLevel = 8, energyLevel = 2)
        )
        assertFalse(SakinaRepository.hasConsecutiveLowMood(brokenStreak, 3))
    }

    @Test
    fun localization_supportsOnlyArabicAndEnglishWithProperDirections() {
        assertEquals(listOf(AppLanguage.AR, AppLanguage.EN), AppLanguage.entries)
        assertEquals(LayoutDirection.Rtl, AppLanguage.AR.layoutDirection)
        assertEquals(LayoutDirection.Ltr, AppLanguage.EN.layoutDirection)
        assertEquals(AppLanguage.AR, AppLanguage.fromCode("fr"))

        AppLanguage.entries.forEach { lang ->
            val s = Localization.strings(lang)
            assertTrue(s.medicalDisclaimer.isNotBlank())
            assertTrue(s.soundDisclaimer.isNotBlank())
            assertEquals(5, s.defaultTaskPairs.size)
            assertEquals(6, CognitiveDistortions.listFor(lang).size)
            assertTrue(CognitiveDistortions.listFor(lang).all { it.id.isNotBlank() })
        }
    }

    @Test
    fun helplines_andReports_workWithPrivacyRedaction() {
        val eg = HelplineCatalog.forCountry("EG")
        assertTrue(eg.lines.any { it.number == "123" })
        assertTrue(eg.lines.any { it.number == "08008880700" })

        val now = System.currentTimeMillis()
        val moods = listOf(
            MoodEntry(dateIso = "2026-12-01", timestamp = now, moodScore = 4, anxietyLevel = 3, energyLevel = 7, tagsCsv = "sleep,health"),
            MoodEntry(dateIso = "2026-11-30", timestamp = now - 86_400_000L, moodScore = 2, anxietyLevel = 7, energyLevel = 4, tagsCsv = "work,sleep")
        )
        val sleep = listOf(
            SleepEntry(dateIso = "2026-12-01", timestamp = now, bedTime = "23:00", wakeTime = "07:00", durationHours = 8.0f, awakenings = 0, quality = 4, hadCaffeine = false, usedPhone = false)
        )

        val summary = ReportExporter.computeWeeklySummary(moods, sleep)
        assertEquals(2, summary.moodCount)
        assertEquals(1, summary.sleepCount)
        assertEquals("3.0", summary.avgMood)
        assertEquals("5.0", summary.avgAnxiety)
        assertEquals("8.0", summary.avgSleepHours)
        assertTrue(summary.topTags.contains("sleep"))

        val redacted = ReportExporter.computeReportSummary(
            moods = moods,
            sleepEntries = sleep,
            isMonthly = true,
            lang = AppLanguage.EN,
            privacyRedacted = true
        )
        assertTrue(redacted.isMonthly)
        assertEquals("Hidden for privacy", redacted.topTags)
    }

    @Test
    fun pinHashing_isDeterministic() {
        val h1 = SakinaRepository.sha256("1234")
        val h2 = SakinaRepository.sha256("1234")
        val h3 = SakinaRepository.sha256("5678")
        assertEquals(h1, h2)
        assertNotEquals(h1, h3)
    }

    @Test
    fun selfAssessments_coverAllEightScreenersAndVerbatimJsonScoring() {
        loadAssessmentsJsonFromWorkspace()

        val allAr = SelfAssessmentsCatalog.getAll(AppLanguage.AR)
        val allEn = SelfAssessmentsCatalog.getAll(AppLanguage.EN)
        assertEquals(8, allAr.size)
        assertEquals(8, allEn.size)

        // PHQ-9 positive item 9 triggers immediateItem9Alert + support banner
        val depEval = SelfAssessmentsCatalog.evaluate(
            AssessmentType.DEPRESSION,
            listOf(1, 1, 1, 1, 0, 0, 0, 0, 1),
            AppLanguage.AR
        )
        assertEquals(5, depEval.totalScore)
        assertTrue(depEval.showSupportBanner)
        assertTrue(depEval.immediateItem9Alert)

        // GAD-7
        val anxEval = SelfAssessmentsCatalog.evaluate(
            AssessmentType.ANXIETY,
            listOf(2, 2, 2, 2, 2, 2, 3),
            AppLanguage.EN
        )
        assertEquals(15, anxEval.totalScore)
        assertEquals("HIGH", anxEval.levelKey)
        assertTrue(anxEval.showSupportBanner)

        // ISI
        val insEval = SelfAssessmentsCatalog.evaluate(
            AssessmentType.INSOMNIA,
            listOf(1, 1, 1, 2, 1, 1, 1),
            AppLanguage.AR
        )
        assertEquals(8, insEval.totalScore)
        assertEquals("MILD", insEval.levelKey)

        // ADHD (ASRS-v1.1)
        val adhdEval = SelfAssessmentsCatalog.evaluate(
            AssessmentType.ADHD,
            listOf(2, 2, 2, 3, 1, 1),
            AppLanguage.AR
        )
        assertEquals("HIGH", adhdEval.levelKey)

        // PSS-10: items 4,5,7,8 (0-based idx 3,4,6,7) reverse scored (0->4).
        // If all non-reverse are 0 and reverse items are 0 -> score is 4 * 4 = 16 (MODERATE_UNOFFICIAL)
        val pssEval = SelfAssessmentsCatalog.evaluateNullable(
            AssessmentType.PSS10,
            List(10) { 0 },
            AppLanguage.EN
        )
        assertEquals(16, pssEval.totalScore)
        assertEquals("MODERATE_UNOFFICIAL", pssEval.levelKey)
        assertNotNull(pssEval.unofficialNote)

        // WHO-5: raw 12 -> 48% (<50% cutoff)
        val whoLow = SelfAssessmentsCatalog.evaluateNullable(
            AssessmentType.WHO5,
            listOf(3, 3, 2, 2, 2),
            AppLanguage.EN
        )
        assertEquals(48, whoLow.totalScore)
        assertEquals(12, whoLow.rawScore)
        assertEquals("BELOW_CUTOFF", whoLow.levelKey)
        assertTrue(whoLow.showSupportBanner)

        // WHO-5: raw 15 -> 60%, all >= 2 -> AT_OR_ABOVE_CUTOFF, no support banner
        val whoOk = SelfAssessmentsCatalog.evaluateNullable(
            AssessmentType.WHO5,
            listOf(3, 3, 3, 3, 3),
            AppLanguage.AR
        )
        assertEquals(60, whoOk.totalScore)
        assertEquals("AT_OR_ABOVE_CUTOFF", whoOk.levelKey)
        assertFalse(whoOk.showSupportBanner)

        // CBI Personal Burnout: <3 answers -> NON_RESPONDER; 3 answers of 75 -> 75 (HIGH_BURNOUT)
        val cbiNonResponder = SelfAssessmentsCatalog.evaluateNullable(
            AssessmentType.CBI_PERSONAL,
            listOf(50, 75, null, null, null, null),
            AppLanguage.AR
        )
        assertEquals("NON_RESPONDER", cbiNonResponder.levelKey)

        val cbiHigh = SelfAssessmentsCatalog.evaluateNullable(
            AssessmentType.CBI_PERSONAL,
            listOf(75, 75, 75, null, null, null),
            AppLanguage.EN
        )
        assertEquals(75, cbiHigh.totalScore)
        assertEquals("HIGH_BURNOUT", cbiHigh.levelKey)

        // Mini-SPIN: cutoff >= 6
        val spinNeg = SelfAssessmentsCatalog.evaluateNullable(
            AssessmentType.MINISPIN,
            listOf(1, 2, 2),
            AppLanguage.EN
        )
        assertEquals(5, spinNeg.totalScore)
        assertEquals("NEGATIVE_SCREEN", spinNeg.levelKey)

        val spinPos = SelfAssessmentsCatalog.evaluateNullable(
            AssessmentType.MINISPIN,
            listOf(2, 2, 2),
            AppLanguage.AR
        )
        assertEquals(6, spinPos.totalScore)
        assertEquals("POSITIVE_SCREEN", spinPos.levelKey)
        assertTrue(spinPos.showSupportBanner)
    }

    @Test
    fun insightsEngine_analyzesSleepAndMoodCorrelationsOffline() {
        val sleep = listOf(
            SleepEntry(dateIso = "2026-12-01", bedTime = "23:00", wakeTime = "07:00", durationHours = 8f, awakenings = 0, quality = 5, hadCaffeine = false, usedPhone = false),
            SleepEntry(dateIso = "2026-12-02", bedTime = "23:00", wakeTime = "06:30", durationHours = 7.5f, awakenings = 1, quality = 4, hadCaffeine = false, usedPhone = false),
            SleepEntry(dateIso = "2026-12-03", bedTime = "01:00", wakeTime = "06:00", durationHours = 5f, awakenings = 2, quality = 2, hadCaffeine = true, usedPhone = true)
        )
        val moods = listOf(
            MoodEntry(dateIso = "2026-12-01", moodScore = 5, anxietyLevel = 2, energyLevel = 8, tagsCsv = "sleep"),
            MoodEntry(dateIso = "2026-12-03", moodScore = 2, anxietyLevel = 8, energyLevel = 3, tagsCsv = "work")
        )
        val tasks = listOf(
            BehavioralTask(title = "Walk", lastCompletedDateIso = "2026-12-01")
        )
        val insights = InsightsEngine.analyze(moods, sleep, tasks, AppLanguage.EN)
        assertTrue(insights.any { it.id == "caffeine_sleep" })
        assertTrue(insights.any { it.id == "phone_sleep" })
        assertTrue(insights.any { it.id == "tasks_mood" })
        assertTrue(insights.any { it.id.startsWith("top_tag_") })
    }

    @Test
    fun backupEncryption_roundTripsWithCorrectPasswordAndRejectsWrongPassword() {
        val sampleJson = """{"version":2,"moods":[{"moodScore":4}]}"""
        val encrypted = SakinaSecurity.encryptBackupWithPassword(sampleJson, "SakinaPass!2026")
        assertTrue(SakinaSecurity.isEncryptedBackupEnvelope(encrypted))
        assertFalse(encrypted.contains("SakinaPass"))
        assertFalse(encrypted.contains("moodScore"))

        assertEquals(sampleJson, SakinaSecurity.decryptBackupWithPassword(encrypted, "SakinaPass!2026"))
        assertNull(SakinaSecurity.decryptBackupWithPassword(encrypted, "WrongPass"))
    }

    @Test
    fun calendarHelpers_handleLeapYearsAndMonthBoundaries() {
        assertEquals(2, SakinaRepository.daysBetweenIso("2024-02-28", "2024-03-01"))
        assertEquals(1, SakinaRepository.daysBetweenIso("2025-02-28", "2025-03-01"))
        assertEquals("2026-02-28", SakinaRepository.dateDaysAgoIso(1, "2026-03-01"))
    }
}

/**
 * The emergency list is the one screen that must never be wrong about a number: the ambulance
 * line leads, the unified number names the regions it actually covers, and the health advice line
 * is never presented as dispatch.
 */
class SaudiHelplineTests {

    private val sa = com.example.domain.HelplineCatalog.forCountry("SA")

    @Test
    fun ambulanceLeadsAndIsLabelledPlainly() {
        val first = sa.lines.first()
        org.junit.Assert.assertEquals("997", first.number)
        org.junit.Assert.assertTrue("ambulance label", first.label.contains("إسعاف"))
        org.junit.Assert.assertTrue("red crescent named", first.label.contains("الهلال الأحمر"))
    }

    @Test
    fun unifiedNumberNamesItsRegionsInsteadOfClaimingTheCountry() {
        val unified = sa.lines.first { it.number == "911" }
        listOf("الرياض", "مكة", "المدينة", "الشرقية").forEach { region ->
            org.junit.Assert.assertTrue("911 names $region", unified.label.contains(region))
        }
        org.junit.Assert.assertFalse("911 is not described as nationwide", unified.label.contains("الطوارئ الموحد / Emergency"))
    }

    @Test
    fun healthAdviceIsSeparateFromDispatch() {
        val moh = sa.lines.first { it.number == "937" }
        org.junit.Assert.assertTrue("937 says it is not dispatch", moh.label.contains("مش إسعاف"))
        org.junit.Assert.assertTrue("937 says not dispatch in english", moh.label.contains("not dispatch"))
    }

    @Test
    fun everySaudiNumberIsDialSafe() {
        sa.lines.forEach { line ->
            org.junit.Assert.assertTrue("${line.number} must be digits only", line.number.all { it.isDigit() })
        }
    }
}
