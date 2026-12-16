package com.example

import androidx.compose.ui.unit.LayoutDirection
import com.example.audio.SoundCatalog
import com.example.audio.SoundSynthesizer
import com.example.data.MoodEntry
import com.example.data.SakinaRepository
import com.example.data.SleepEntry
import com.example.domain.AssessmentType
import com.example.domain.CognitiveDistortions
import com.example.domain.HelplineCatalog
import com.example.domain.MoodRecommendationEngine
import com.example.domain.RecommendationCategory
import com.example.domain.RecommendationTarget
import com.example.domain.ReportExporter
import com.example.domain.SelfAssessmentsCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.Localization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SakinaUnitTests {

    @Test
    fun soundSynthesizer_allCatalogTracksProduceNonZeroAudio() {
        val synth = SoundSynthesizer(sampleRate = 44100)
        assertTrue(SoundCatalog.tracks.size >= 13)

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
    fun localization_supportsAllSixLanguagesAndRtl() {
        assertEquals(LayoutDirection.Rtl, AppLanguage.AR.layoutDirection)
        assertEquals(LayoutDirection.Rtl, AppLanguage.UR.layoutDirection)
        assertEquals(LayoutDirection.Ltr, AppLanguage.EN.layoutDirection)
        assertEquals(LayoutDirection.Ltr, AppLanguage.FR.layoutDirection)
        assertEquals(LayoutDirection.Ltr, AppLanguage.ES.layoutDirection)
        assertEquals(LayoutDirection.Ltr, AppLanguage.TR.layoutDirection)

        AppLanguage.entries.forEach { lang ->
            val s = Localization.strings(lang)
            assertTrue(s.medicalDisclaimer.isNotBlank())
            assertTrue(s.soundDisclaimer.isNotBlank())
            assertEquals(6, CognitiveDistortions.listFor(lang).size)
        }
    }

    @Test
    fun helplines_andWeeklySummary_workCorrectly() {
        val eg = HelplineCatalog.forCountry("EG")
        assertTrue(eg.lines.any { it.number == "123" })
        assertTrue(eg.lines.any { it.number == "08008880700" })

        val now = System.currentTimeMillis()
        val summary = ReportExporter.computeWeeklySummary(
            moods = listOf(
                MoodEntry(dateIso = "2026-12-01", timestamp = now, moodScore = 4, anxietyLevel = 3, energyLevel = 7, tagsCsv = "sleep,health"),
                MoodEntry(dateIso = "2026-11-30", timestamp = now - 86_400_000L, moodScore = 2, anxietyLevel = 7, energyLevel = 4, tagsCsv = "work,sleep")
            ),
            sleepEntries = listOf(
                SleepEntry(dateIso = "2026-12-01", timestamp = now, bedTime = "23:00", wakeTime = "07:00", durationHours = 8.0f, awakenings = 0, quality = 4, hadCaffeine = false, usedPhone = false)
            )
        )
        assertEquals(2, summary.moodCount)
        assertEquals(1, summary.sleepCount)
        assertEquals("3.0", summary.avgMood)
        assertEquals("5.0", summary.avgAnxiety)
        assertEquals("8.0", summary.avgSleepHours)
        assertTrue(summary.topTags.contains("sleep"))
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
    fun selfAssessments_coverDepressionAnxietyInsomniaAndAdhd() {
        val allAr = SelfAssessmentsCatalog.getAll(AppLanguage.AR)
        assertEquals(4, allAr.size)

        // Depression (PHQ-9) with positive item 9 triggers support banner
        val depEval = SelfAssessmentsCatalog.evaluate(
            AssessmentType.DEPRESSION,
            listOf(1, 1, 1, 1, 0, 0, 0, 0, 1),
            AppLanguage.AR
        )
        assertEquals(5, depEval.totalScore)
        assertTrue(depEval.showSupportBanner)

        // Anxiety (GAD-7)
        val anxEval = SelfAssessmentsCatalog.evaluate(
            AssessmentType.ANXIETY,
            listOf(2, 2, 2, 2, 2, 2, 3),
            AppLanguage.EN
        )
        assertEquals(15, anxEval.totalScore)
        assertEquals("HIGH", anxEval.levelKey)
        assertTrue(anxEval.showSupportBanner)

        // Insomnia (ISI)
        val insEval = SelfAssessmentsCatalog.evaluate(
            AssessmentType.INSOMNIA,
            listOf(1, 1, 1, 2, 1, 1, 1),
            AppLanguage.AR
        )
        assertEquals(8, insEval.totalScore)
        assertEquals("MILD", insEval.levelKey)

        // ADHD (ASRS-v1.1 Part A): Q1-Q3 >= 2, Q4-Q6 >= 3 -> 4 flagged triggers HIGH
        val adhdEval = SelfAssessmentsCatalog.evaluate(
            AssessmentType.ADHD,
            listOf(2, 2, 2, 3, 1, 1),
            AppLanguage.AR
        )
        assertEquals("HIGH", adhdEval.levelKey)
    }
}
