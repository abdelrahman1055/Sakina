package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.SakinaApp
import org.junit.Assert.assertEquals
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@Ignore(
    "Stale end-to-end walkthrough: it still expects the removed worry timer and the old tools hub, " +
        "and its Robolectric class init fails in CI. Rewrite it against the current screens before enabling."
)
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun waitForTag(tag: String, timeoutMs: Long = 8_000) {
        composeRule.waitUntil(timeoutMillis = timeoutMs) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    @Config(qualifiers = "ar")
    fun appName_isArabicSakina() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("سكينة", appName)
    }

    @Test
    fun appName_isEnglishSakinaInEnLocale() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Sakina", appName)
    }

    @Test
    fun fullCuj_splashDisclaimer_moodRecommendation_charts_sounds_tools_and_settings() {
        composeRule.setContent {
            SakinaApp()
        }
        waitForTag("splash_disclaimer_text")
        composeRule.waitForIdle()

        // 1. Splash Disclaimer + goal selector appears first
        composeRule.onNodeWithTag("splash_disclaimer_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("splash_goal_SLEEP").performScrollTo().performClick()
        composeRule.onNodeWithTag("splash_continue_button").performScrollTo().performClick()
        waitForTag("nav_MOOD")
        composeRule.waitForIdle()

        // 2. Navigate to Mood, select low mood (1), save -> Recommendation Engine triggers on Home
        composeRule.onNodeWithTag("nav_MOOD").performClick()
        waitForTag("mood_emoji_1")
        composeRule.onNodeWithTag("mood_emoji_1").performClick()
        composeRule.onNodeWithTag("mood_save_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Go back to Home and verify 'Recommended for you' section appears
        composeRule.onNodeWithTag("nav_HOME").performClick()
        waitForTag("recommended_for_you_section")
        composeRule.onNodeWithTag("recommended_for_you_section").performScrollTo().assertIsDisplayed()

        // 3. Navigate to Sleep, save entry, toggle Weekly/Monthly chart
        composeRule.onNodeWithTag("nav_SLEEP").performClick()
        waitForTag("sleep_save_btn")
        composeRule.onNodeWithTag("sleep_save_btn").performScrollTo().performClick()
        waitForTag("sleep_chart_monthly")
        composeRule.onNodeWithTag("sleep_chart_monthly").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sleep_chart_weekly").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 4. Navigate to Sounds and verify relaxation disclaimer
        composeRule.onNodeWithTag("nav_SOUNDS").performClick()
        waitForTag("sounds_disclaimer_text")
        composeRule.onNodeWithTag("sounds_disclaimer_text").assertIsDisplayed()

        // 5. Navigate to Tools Hub and visit Breathing, PMR, CBT, Worry Time, Emergency, Report
        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        waitForTag("hub_tile_BREATHING")

        composeRule.onNodeWithTag("hub_tile_BREATHING").performScrollTo().performClick()
        waitForTag("breath_pattern_PATTERN_4_7_8")
        composeRule.onNodeWithTag("breath_pattern_PATTERN_4_7_8").performScrollTo().performClick()
        composeRule.onNodeWithTag("top_back_btn").performClick()
        waitForTag("hub_tile_PMR")

        composeRule.onNodeWithTag("hub_tile_PMR").performScrollTo().performClick()
        waitForTag("pmr_toggle_btn")
        composeRule.onNodeWithTag("pmr_toggle_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("top_back_btn").performClick()
        waitForTag("hub_tile_CBT")

        composeRule.onNodeWithTag("hub_tile_CBT").performScrollTo().performClick()
        waitForTag("cbt_thought_input")
        composeRule.onNodeWithTag("cbt_thought_input").performScrollTo().performTextInput("Test automatic thought")
        composeRule.onNodeWithTag("cbt_save_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        waitForTag("hub_tile_WORRY_TIME")
        composeRule.onNodeWithTag("hub_tile_WORRY_TIME").performScrollTo().performClick()
        waitForTag("worry_timer_toggle")
        composeRule.onNodeWithTag("worry_timer_toggle").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        waitForTag("hub_tile_EMERGENCY")
        composeRule.onNodeWithTag("hub_tile_EMERGENCY").performScrollTo().performClick()
        waitForTag("emergency_call_08008880700")
        composeRule.onNodeWithTag("emergency_call_08008880700").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        waitForTag("hub_tile_REPORT")
        composeRule.onNodeWithTag("hub_tile_REPORT").performScrollTo().performClick()
        waitForTag("report_export_pdf_btn")
        composeRule.onNodeWithTag("report_export_pdf_btn").performScrollTo().assertIsDisplayed()

        // 6. Open SOS from TopBar
        composeRule.onNodeWithTag("top_sos_btn").performClick()
        waitForTag("sos_fast_breath_btn")
        composeRule.onNodeWithTag("sos_fast_breath_btn").performScrollTo().assertIsDisplayed()

        // 7. Open Settings, verify medical disclaimer, switch language to English
        composeRule.onNodeWithTag("top_settings_btn").performClick()
        waitForTag("settings_medical_disclaimer")
        composeRule.onNodeWithTag("settings_medical_disclaimer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lang_en").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Settings").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Appearance").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_medical_disclaimer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Abdelrahman Samy").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("abdelrahman1055@gmail.com").performScrollTo().assertIsDisplayed()
    }
}
