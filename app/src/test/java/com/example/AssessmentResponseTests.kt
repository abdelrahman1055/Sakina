package com.example

import com.example.domain.AssessmentResponses
import com.example.domain.GuideExerciseMap
import com.example.domain.GuidesCatalog
import com.example.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every assessment result must come back with something to do, sized to its band, and never with
 * a dead end or a promise the app cannot keep.
 */
class AssessmentResponseTests {

    private val types = listOf(
        "DEPRESSION", "ANXIETY", "INSOMNIA", "PSS10",
        "CBI_PERSONAL", "WHO5", "ADHD", "MINISPIN"
    )
    private val bands = listOf("MINIMAL", "MILD", "MODERATE", "HIGH")

    @Test
    fun everyTypeAndBandGetsARealResponse() {
        types.forEach { type ->
            bands.forEach { band ->
                listOf(AppLanguage.AR, AppLanguage.EN).forEach { lang ->
                    val r = AssessmentResponses.forResult(type, band, lang)
                    assertTrue("$type/$band headline", r.headlineAr.isNotBlank() && r.headlineEn.isNotBlank())
                    val lines = if (lang == AppLanguage.AR) r.linesAr else r.linesEn
                    assertTrue("$type/$band lines", lines.size >= 1)
                    lines.forEach { assertTrue(it.length > 20) }
                    assertTrue("$type/$band reads", r.reads.isNotEmpty())
                    assertTrue("$type/$band exercises", r.exercises.isNotEmpty())
                }
            }
        }
    }

    @Test
    fun recommendedReadsExistInTheLibrary() {
        val allIds = GuidesCatalog.all.flatMap { it.reads }.map { it.id }.toSet()
        types.forEach { type ->
            bands.forEach { band ->
                AssessmentResponses.forResult(type, band, AppLanguage.AR).reads.forEach { link ->
                    assertTrue("${link.readId} from $type", link.readId in allIds)
                    assertTrue(link.sectionId == "anger" || link.sectionId == "stress")
                    assertTrue(link.titleAr.isNotBlank() && link.titleEn.isNotBlank())
                }
            }
        }
    }

    @Test
    fun recommendedExercisesAreRealScreens() {
        types.forEach { type ->
            bands.forEach { band ->
                AssessmentResponses.forResult(type, band, AppLanguage.AR).exercises.forEach { link ->
                    assertTrue("${link.key} from $type", link.key in GuideExerciseMap.knownKeys)
                }
            }
        }
    }

    @Test
    fun highBandsPointToAProfessionalAndLowBandsDoNot() {
        types.forEach { type ->
            assertTrue("$type high", AssessmentResponses.forResult(type, "HIGH", AppLanguage.AR).seeProfessional)
            assertFalse("$type minimal", AssessmentResponses.forResult(type, "MINIMAL", AppLanguage.AR).seeProfessional)
        }
    }

    @Test
    fun highBandsOfferMoreThanLowBands() {
        types.forEach { type ->
            val low = AssessmentResponses.forResult(type, "MINIMAL", AppLanguage.AR)
            val high = AssessmentResponses.forResult(type, "HIGH", AppLanguage.AR)
            assertTrue("$type lines", high.linesAr.size >= low.linesAr.size)
        }
    }

    @Test
    fun unknownKeysFallIntoTheMiddleBand() {
        assertEquals("MID", AssessmentResponses.band("SOMETHING_NEW"))
        assertTrue(AssessmentResponses.forResult("UNKNOWN_TYPE", "SOMETHING_NEW", AppLanguage.AR).linesAr.isNotEmpty())
    }
}

/**
 * The result screen picks its words by the language it is showing, and when the ninth PHQ-9 item
 * is non-zero the safety block leads whatever the total score says.
 */
class AssessmentResultOrderTests {

    private val arabic = Regex("[\\u0600-\\u06FF]")
    private val latin = Regex("[A-Za-z]")

    @Test
    fun eachLanguageIsFilledWhicheverLocaleAsked() {
        val inArabic = AssessmentResponses.forResult("DEPRESSION", "MINIMAL", AppLanguage.AR)
        assertTrue("ar lines", inArabic.linesAr.isNotEmpty())
        assertTrue("en lines must not be empty", inArabic.linesEn.isNotEmpty())
        assertTrue("ar lines are arabic", inArabic.linesAr.all { arabic.containsMatchIn(it) })
        assertTrue("en lines are english", inArabic.linesEn.all { latin.containsMatchIn(it) && !arabic.containsMatchIn(it) })

        val inEnglish = AssessmentResponses.forResult("DEPRESSION", "MINIMAL", AppLanguage.EN)
        assertEquals("same arabic lines whichever locale asked", inArabic.linesAr, inEnglish.linesAr)
        assertEquals("same english lines whichever locale asked", inArabic.linesEn, inEnglish.linesEn)
    }

    @Test
    fun urgentBlockLeadsWhenItemNineIsPositive() {
        assertEquals(
            AssessmentResponses.ResultBlock.URGENT_SUPPORT,
            AssessmentResponses.blockOrder(true).first()
        )
        assertFalse(AssessmentResponses.blockOrder(false).contains(AssessmentResponses.ResultBlock.URGENT_SUPPORT))
        assertTrue(
            "score and response still come after safety",
            AssessmentResponses.blockOrder(true).indexOf(AssessmentResponses.ResultBlock.RESPONSE) >
                AssessmentResponses.blockOrder(true).indexOf(AssessmentResponses.ResultBlock.URGENT_SUPPORT)
        )
    }

    @Test
    fun lowScoreWithItemNineLeadsWithSafetyInBothLanguages() {
        val ar = AssessmentResponses.forResult("DEPRESSION", "MINIMAL", AppLanguage.AR, urgent = true)
        assertTrue("ar urgent flag", ar.urgent)
        assertTrue("ar headline is the safety headline", ar.headlineAr.contains("أمان"))
        assertTrue("ar first line is immediate", ar.linesAr.first().contains("فوري"))
        assertFalse(
            "the reassuring low-band line must not soften the urgent block",
            ar.linesAr.any { it.contains("النتيجة خفيفة") }
        )
        assertTrue("ar still offers reads after safety", ar.reads.isNotEmpty())
        assertTrue("ar still offers exercises after safety", ar.exercises.isNotEmpty())
        assertTrue("ar points to a professional", ar.seeProfessional)

        val en = AssessmentResponses.forResult("DEPRESSION", "MINIMAL", AppLanguage.EN, urgent = true)
        assertTrue("en headline is the safety headline", en.headlineEn.contains("safety"))
        assertTrue("en first line is immediate", en.linesEn.first().contains("immediate response"))
        assertFalse(
            "the reassuring low-band line must not soften the urgent block",
            en.linesEn.any { it.contains("A light score") }
        )
        assertTrue("en still offers reads after safety", en.reads.isNotEmpty())
        assertTrue("en points to a professional", en.seeProfessional)
    }

    @Test
    fun routineResultKeepsItsBandCopy() {
        val ar = AssessmentResponses.forResult("DEPRESSION", "MINIMAL", AppLanguage.AR)
        assertFalse("no urgent flag on a routine result", ar.urgent)
        assertTrue("low band copy stays for a routine result", ar.linesAr.any { it.contains("النتيجة خفيفة") })
        assertFalse("routine low band does not force the professional line", ar.seeProfessional)
    }
}
