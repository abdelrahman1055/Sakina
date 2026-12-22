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
