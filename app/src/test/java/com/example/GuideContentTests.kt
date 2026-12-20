package com.example

import com.example.data.AngerLogCodec
import com.example.data.AngerLogEntry
import com.example.domain.ArticlesCatalog
import com.example.domain.GuideExerciseMap
import com.example.domain.GuidesCatalog
import com.example.domain.LibrarySearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The two long guides are content, but their structure is a promise: enough reads, honest
 * reading times, both languages filled, a named source on every read, and exercises that point
 * at screens the app actually has.
 */
class GuideContentTests {

    private val knownExerciseKeys = setOf(
        "TIMEOUT_PLAN", "ANGER_LOG", "BREATHING", "PMR",
        "WORRY_TIME", "ACTIVATION", "GRATITUDE", "MOOD"
    )

    @Test
    fun thereAreTwoSections() {
        assertEquals(listOf("anger", "stress"), GuidesCatalog.all.map { it.id })
    }

    @Test
    fun eachSectionHasEnoughReads() {
        GuidesCatalog.all.forEach { section ->
            assertTrue("${section.id} has ${section.reads.size} reads", section.reads.size >= 12)
        }
    }

    @Test
    fun readingTimesAreHonest() {
        GuidesCatalog.all.flatMap { it.reads }.forEach { read ->
            assertTrue("${read.id} minutes ${read.minutes}", read.minutes in 2..4)
        }
    }

    @Test
    fun bothLanguagesAreFilled() {
        GuidesCatalog.all.flatMap { it.reads }.forEach { read ->
            assertTrue(read.titleAr.isNotBlank() && read.titleEn.isNotBlank())
            assertTrue("${read.id} ar", read.bodyAr.size >= 4)
            assertEquals("${read.id} paragraph parity", read.bodyAr.size, read.bodyEn.size)
            read.bodyAr.forEach { assertTrue(it.length > 60) }
            read.bodyEn.forEach { assertTrue(it.length > 40) }
        }
    }

    @Test
    fun everyReadNamesASource() {
        GuidesCatalog.all.flatMap { it.reads }.forEach { read ->
            assertTrue("${read.id} ar source", read.sourceAr.contains("المصدر"))
            assertTrue("${read.id} en source", read.sourceEn.contains("Source"))
        }
    }

    @Test
    fun readIdsAreUnique() {
        val ids = GuidesCatalog.all.flatMap { it.reads }.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun exercisesPointAtRealScreens() {
        GuidesCatalog.all.forEach { section ->
            assertTrue("${section.id} has exercises", section.exercises.isNotEmpty())
            section.exercises.forEach { exercise ->
                assertTrue("${section.id} -> ${exercise.key}", exercise.key in knownExerciseKeys)
                assertTrue(exercise.titleAr.isNotBlank() && exercise.titleEn.isNotBlank())
            }
        }
    }

    @Test
    fun eachSectionHasSeveralSubTopics() {
        GuidesCatalog.all.forEach { section ->
            assertTrue("${section.id} topics ${section.topics.size}", section.topics.size >= 4)
        }
    }

    @Test
    fun everyTopicHasReadsAndATitle() {
        GuidesCatalog.all.forEach { section ->
            section.topics.forEach { topic ->
                assertTrue(topic.reads.isNotEmpty())
                assertTrue(topic.titleAr.isNotBlank() && topic.titleEn.isNotBlank())
            }
        }
    }

    @Test
    fun readLookupWorksBySectionAndId() {
        val first = GuidesCatalog.section("anger")!!.reads.first()
        assertEquals(first.id, GuidesCatalog.read("anger", first.id)!!.id)
        assertEquals(null, GuidesCatalog.read("stress", first.id))
        assertEquals(null, GuidesCatalog.section("nothing"))
    }

    @Test
    fun angerLogRoundTripsThroughStorage() {
        val entry = AngerLogEntry(
            id = "1",
            dateIso = "2026-12-20 21:10",
            situation = "حد قاطع كلامي",
            intensity = 7,
            thoughts = "هو قاصد يهيني",
            body = "فكي اتقفل",
            action = "خرجت مشيت",
            betterNextTime = "أقول محتاج خمس دقايق"
        )
        val back = AngerLogCodec.decode(AngerLogCodec.encode(listOf(entry)))
        assertEquals(1, back.size)
        assertEquals(entry, back.first())
    }

    @Test
    fun angerLogKeepsNewestAndStaysBounded() {
        val entries = (1..AngerLogCodec.MAX_ENTRIES).map { i ->
            AngerLogEntry("$i", "d$i", "s$i", 5, "", "", "", "")
        }
        val added = AngerLogCodec.add(entries, AngerLogEntry("new", "d", "s", 9, "", "", "", ""))
        assertEquals(AngerLogCodec.MAX_ENTRIES, added.size)
        assertEquals("new", added.first().id)
        assertEquals(AngerLogCodec.MAX_ENTRIES, AngerLogCodec.decode(AngerLogCodec.encode(added)).size)
    }

    @Test
    fun summariesAreThreeLinesInBothLanguages() {
        val summarised = GuidesCatalog.all.flatMap { it.reads }.filter { it.summaryAr.isNotEmpty() }
        assertTrue(summarised.isNotEmpty())
        summarised.forEach { read ->
            assertEquals("${read.id} ar", 3, read.summaryAr.size)
            assertEquals("${read.id} en", 3, read.summaryEn.size)
            read.summaryAr.forEach { assertTrue(it.length > 15) }
            read.summaryEn.forEach { assertTrue(it.length > 15) }
        }
        ArticlesCatalog.all.forEach { article ->
            assertEquals("${article.id} ar", 3, article.summaryAr.size)
            assertEquals("${article.id} en", 3, article.summaryEn.size)
        }
    }

    @Test
    fun everyReadHasAKnownExerciseOrNone() {
        GuidesCatalog.all.flatMap { it.reads }.forEach { read ->
            val key = GuideExerciseMap.forRead(read.id)
            if (key != null) {
                assertTrue("${read.id} -> $key", key in GuideExerciseMap.knownKeys)
            }
        }
    }

    @Test
    fun searchFindsByTitleAndBody() {
        assertTrue(LibrarySearch.search("الغضب").isNotEmpty())
        assertTrue(LibrarySearch.search("الضغط").isNotEmpty())
        assertTrue(LibrarySearch.search("نوم").isNotEmpty())
        assertTrue(LibrarySearch.search("x").isEmpty())
    }

    @Test
    fun searchIgnoresDiacriticsAndLetterVariants() {
        val withHamza = LibrarySearch.search("إدارة")
        val withoutHamza = LibrarySearch.search("اداره")
        assertEquals(withHamza.size, withoutHamza.size)
        assertTrue(withHamza.isNotEmpty())
    }

    @Test
    fun emptyAngerLogDecodesToNothing() {
        assertTrue(AngerLogCodec.decode(null).isEmpty())
        assertTrue(AngerLogCodec.decode("").isEmpty())
    }
}
