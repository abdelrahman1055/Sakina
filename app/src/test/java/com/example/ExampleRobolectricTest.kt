package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.SakinaApp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appName_isArabicSakina() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("سكينة", appName)
    }

    @Test
    fun fullCuj_splashDisclaimer_moodRecommendation_charts_sounds_tools_and_settings() {
        composeRule.setContent {
            SakinaApp()
        }
        composeRule.waitForIdle()

        // 1. Splash Disclaimer screen appears first
        composeRule.onNodeWithTag("splash_disclaimer_text").assertIsDisplayed()
        composeRule.onNodeWithTag("splash_continue_button").performClick()
        composeRule.waitForIdle()

        // 2. Navigate to Mood, select low mood (1), save -> Recommendation Engine triggers on Home
        composeRule.onNodeWithTag("nav_MOOD").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mood_emoji_1").performClick()
        composeRule.onNodeWithTag("mood_save_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Go back to Home and verify 'Recommended for you' section appears
        composeRule.onNodeWithTag("nav_HOME").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("recommended_for_you_section").performScrollTo().assertIsDisplayed()

        // 3. Navigate to Sleep, save entry, toggle Weekly/Monthly chart
        composeRule.onNodeWithTag("nav_SLEEP").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sleep_save_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sleep_chart_monthly").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sleep_chart_weekly").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 4. Navigate to Sounds and verify relaxation disclaimer
        composeRule.onNodeWithTag("nav_SOUNDS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sounds_disclaimer_text").assertIsDisplayed()

        // 5. Navigate to Tools Hub and visit Breathing, CBT, Worry Time, Activation, Gratitude, Emergency, Report
        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hub_tile_BREATHING").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("breath_pattern_PATTERN_4_7_8").performClick()
        composeRule.onNodeWithTag("top_back_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hub_tile_CBT").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cbt_thought_input").performTextInput("Test automatic thought")
        composeRule.onNodeWithTag("cbt_save_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hub_tile_WORRY_TIME").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worry_timer_toggle").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hub_tile_EMERGENCY").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("emergency_call_08008880700").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_TOOLS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hub_tile_REPORT").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("report_export_pdf_btn").assertIsDisplayed()

        // 6. Open SOS from TopBar
        composeRule.onNodeWithTag("top_sos_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sos_fast_breath_btn").assertIsDisplayed()

        // 7. Open Settings, verify medical disclaimer, switch language to English
        composeRule.onNodeWithTag("top_settings_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_medical_disclaimer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lang_en").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
    }
}
