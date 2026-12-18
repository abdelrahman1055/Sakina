package com.example

import com.example.data.SakinaRepository
import com.example.sleep.SleepAudioAnalysis
import com.example.sleep.SleepAudioMinute
import com.example.sleep.SleepAudioNight
import com.example.ui.screens.extractPhone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for the logic that decides things for him: how a night is scored from loudness,
 * what number the safety plan will dial, and the small date/clock helpers everything else uses.
 */
class SakinaNewFeaturesTests {

    private fun night(levels: List<Double>, startAt: Long = 1_700_000_000L): SleepAudioNight {
        val minutes = levels.mapIndexed { index, db ->
            SleepAudioMinute(
                minuteEpoch = startAt + index * 60L,
                averageDb = db,
                peakDb = db + 3,
                loudSeconds = if (db > -50) 20 else 0
            )
        }
        return SleepAudioNight(
            startedAt = startAt * 1000L,
            endedAt = (startAt + minutes.size * 60L) * 1000L,
            minutes = minutes
        )
    }

    @Test
    fun quietNightIsScoredAsGoodSleep() {
        val quiet = List(120) { -70.0 }
        val summary = SleepAudioAnalysis.summarize(night(quiet))
        assertNotNull(summary)
        summary!!
        assertEquals(0, summary.awakenings)
        assertTrue("most of the night should count as sleep", summary.sleepMinutes >= 100)
        assertEquals(5, summary.quality)
    }

    @Test
    fun noisyNightProducesAwakeningsAndLowerQuality() {
        // 10 quiet minutes to settle, then three loud stretches of four minutes each.
        val levels = ArrayList<Double>()
        levels.addAll(List(10) { -70.0 })
        repeat(3) {
            levels.addAll(List(4) { -35.0 })
            levels.addAll(List(20) { -70.0 })
        }
        val summary = SleepAudioAnalysis.summarize(night(levels))
        assertNotNull(summary)
        summary!!
        assertEquals(3, summary.awakenings)
        assertTrue(summary.quality < 5)
        assertTrue(summary.awakeMinutes >= 12)
    }

    @Test
    fun tooShortASessionIsNotScored() {
        assertNull(SleepAudioAnalysis.summarize(night(List(3) { -70.0 })))
    }

    @Test
    fun thresholdAdaptsToANoisyRoom() {
        // A room with a fan sits around -45; a quiet night in a silent room sits around -75.
        val noisyRoom = night(List(60) { -45.0 })
        val silentRoom = night(List(60) { -75.0 })
        val noisySummary = SleepAudioAnalysis.summarize(noisyRoom)!!
        val silentSummary = SleepAudioAnalysis.summarize(silentRoom)!!
        assertTrue(noisySummary.thresholdDb > silentSummary.thresholdDb)
        assertEquals(0, noisySummary.awakenings)
        assertEquals(0, silentSummary.awakenings)
    }

    @Test
    fun phoneNumberIsFoundInArabicIndicDigits() {
        assertEquals("01012345678", extractPhone("نهال ٠١٠١٢٣٤٥٦٧٨"))
        assertEquals("+201001234567", extractPhone("+20 100 123 4567"))
    }

    @Test
    fun textWithoutANumberReturnsNull() {
        assertNull(extractPhone("دكتور أحمد في المهندسين"))
        assertNull(extractPhone("12345"))
    }

    @Test
    fun sleepHoursHandleCrossingMidnight() {
        assertEquals(8.0f, SakinaRepository.calculateSleepHours("23:00", "07:00"))
        assertEquals(1.5f, SakinaRepository.calculateSleepHours("01:30", "03:00"))
        assertEquals(0f, SakinaRepository.calculateSleepHours("bad", "07:00"))
    }

    @Test
    fun dayDifferenceIsCalendarExact() {
        assertEquals(1, SakinaRepository.daysBetweenIso("2026-12-17", "2026-12-18"))
        assertEquals(0, SakinaRepository.daysBetweenIso("2026-12-18", "2026-12-18"))
        assertEquals(31, SakinaRepository.daysBetweenIso("2026-11-18", "2026-12-19"))
    }

    @Test
    fun threeLowMoodDaysInARowAreDetected() {
        val moods = listOf(
            com.example.data.MoodEntry(dateIso = "2026-12-18", moodScore = 2, anxietyLevel = 6, energyLevel = 4),
            com.example.data.MoodEntry(dateIso = "2026-12-17", moodScore = 1, anxietyLevel = 7, energyLevel = 3),
            com.example.data.MoodEntry(dateIso = "2026-12-16", moodScore = 2, anxietyLevel = 8, energyLevel = 2)
        )
        assertTrue(SakinaRepository.hasConsecutiveLowMood(moods, 3))
    }

    @Test
    fun oneGoodDayBreaksTheLowMoodStreak() {
        val moods = listOf(
            com.example.data.MoodEntry(dateIso = "2026-12-18", moodScore = 2, anxietyLevel = 6, energyLevel = 4),
            com.example.data.MoodEntry(dateIso = "2026-12-17", moodScore = 4, anxietyLevel = 4, energyLevel = 6),
            com.example.data.MoodEntry(dateIso = "2026-12-16", moodScore = 2, anxietyLevel = 8, energyLevel = 2)
        )
        assertTrue(!SakinaRepository.hasConsecutiveLowMood(moods, 3))
    }
}
