package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.SakinaThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sakinaDataStore: DataStore<Preferences> by preferencesDataStore(name = "sakina_prefs")

enum class OnboardingGoal {
    SLEEP,
    ANXIETY,
    MOOD,
    ROUTINE
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: SakinaThemeMode = SakinaThemeMode.MIDNIGHT_BLUE,
    val disclaimerAccepted: Boolean = false,
    val onboardingGoals: Set<OnboardingGoal> = emptySet(),
    val assessmentNoticeAcknowledged: Boolean = false,
    val countryCode: String = "EG",
    val pinHash: String? = null,
    val biometricEnabled: Boolean = false,
    val blockScreenshots: Boolean = false,
    val privacyNotificationMode: Boolean = false,
    val bedtimeReminderEnabled: Boolean = false,
    val bedtimeReminderTime: String = "22:30",
    val moodReminderEnabled: Boolean = false,
    val moodReminderTime: String = "20:00",
    val medsReminderEnabled: Boolean = false,
    val medsReminderTime: String = "09:00",
    val breathingReminderEnabled: Boolean = false,
    val breathingReminderTime: String = "15:00",
    val activationStreak: Int = 0,
    val lastActivationDateIso: String? = null
) {
    /** First chosen goal, kept so older screens that highlight one goal keep working. */
    val onboardingGoal: OnboardingGoal? get() = onboardingGoals.firstOrNull()
}

class SettingsPreferences(private val context: Context) {
    private object Keys {
        val LANG = stringPreferencesKey("lang")
        val THEME = stringPreferencesKey("theme")
        val DISCLAIMER = booleanPreferencesKey("disclaimer_accepted")
        val ONBOARDING_GOAL = stringPreferencesKey("onboarding_goal")
        val ONBOARDING_GOALS = stringPreferencesKey("onboarding_goals")
        val ASSESS_NOTICE = booleanPreferencesKey("assessment_notice_ack")
        val COUNTRY = stringPreferencesKey("country_code")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val BIO = booleanPreferencesKey("biometric_enabled")
        val BLOCK_SCREENSHOTS = booleanPreferencesKey("block_screenshots")
        val PRIVACY_NOTIF = booleanPreferencesKey("privacy_notif_mode")
        val REM_BED_ON = booleanPreferencesKey("rem_bed_on")
        val REM_BED_TIME = stringPreferencesKey("rem_bed_time")
        val REM_MOOD_ON = booleanPreferencesKey("rem_mood_on")
        val REM_MOOD_TIME = stringPreferencesKey("rem_mood_time")
        val REM_MEDS_ON = booleanPreferencesKey("rem_meds_on")
        val REM_MEDS_TIME = stringPreferencesKey("rem_meds_time")
        val REM_BREATH_ON = booleanPreferencesKey("rem_breath_on")
        val REM_BREATH_TIME = stringPreferencesKey("rem_breath_time")
        val STREAK = intPreferencesKey("activation_streak")
        val LAST_ACT_DATE = stringPreferencesKey("last_activation_date")
    }

    val settingsFlow: Flow<UserSettings> = context.sakinaDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME] ?: SakinaThemeMode.MIDNIGHT_BLUE.name
        val theme = runCatching { SakinaThemeMode.valueOf(themeStr) }
            .getOrDefault(SakinaThemeMode.MIDNIGHT_BLUE)
        val goalsRaw = prefs[Keys.ONBOARDING_GOALS] ?: prefs[Keys.ONBOARDING_GOAL]
        val goals = goalsRaw
            ?.split(',')
            ?.mapNotNull { raw -> runCatching { OnboardingGoal.valueOf(raw.trim()) }.getOrNull() }
            ?.toSet()
            ?: emptySet()
        UserSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANG]),
            themeMode = theme,
            disclaimerAccepted = prefs[Keys.DISCLAIMER] ?: false,
            onboardingGoals = goals,
            assessmentNoticeAcknowledged = prefs[Keys.ASSESS_NOTICE] ?: false,
            countryCode = prefs[Keys.COUNTRY] ?: "EG",
            pinHash = prefs[Keys.PIN_HASH],
            biometricEnabled = prefs[Keys.BIO] ?: false,
            blockScreenshots = prefs[Keys.BLOCK_SCREENSHOTS] ?: false,
            privacyNotificationMode = prefs[Keys.PRIVACY_NOTIF] ?: false,
            bedtimeReminderEnabled = prefs[Keys.REM_BED_ON] ?: false,
            bedtimeReminderTime = prefs[Keys.REM_BED_TIME] ?: "22:30",
            moodReminderEnabled = prefs[Keys.REM_MOOD_ON] ?: false,
            moodReminderTime = prefs[Keys.REM_MOOD_TIME] ?: "20:00",
            medsReminderEnabled = prefs[Keys.REM_MEDS_ON] ?: false,
            medsReminderTime = prefs[Keys.REM_MEDS_TIME] ?: "09:00",
            breathingReminderEnabled = prefs[Keys.REM_BREATH_ON] ?: false,
            breathingReminderTime = prefs[Keys.REM_BREATH_TIME] ?: "15:00",
            activationStreak = prefs[Keys.STREAK] ?: 0,
            lastActivationDateIso = prefs[Keys.LAST_ACT_DATE]
        )
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.sakinaDataStore.edit { it[Keys.LANG] = lang.code }
    }

    suspend fun setTheme(mode: SakinaThemeMode) {
        context.sakinaDataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setDisclaimerAccepted(accepted: Boolean) {
        context.sakinaDataStore.edit { it[Keys.DISCLAIMER] = accepted }
    }

    suspend fun setOnboardingGoals(goals: Set<OnboardingGoal>) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_GOALS] = goals.joinToString(",") { goal -> goal.name }
            if (goals.isNotEmpty()) prefs[Keys.ONBOARDING_GOAL] = goals.first().name
        }
    }

    suspend fun setAssessmentNoticeAcknowledged(acknowledged: Boolean) {
        context.sakinaDataStore.edit { it[Keys.ASSESS_NOTICE] = acknowledged }
    }

    suspend fun setCountryCode(code: String) {
        context.sakinaDataStore.edit { it[Keys.COUNTRY] = code }
    }

    suspend fun setPinHash(hash: String?) {
        context.sakinaDataStore.edit { prefs ->
            if (hash == null) prefs.remove(Keys.PIN_HASH) else prefs[Keys.PIN_HASH] = hash
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.sakinaDataStore.edit { it[Keys.BIO] = enabled }
    }

    suspend fun setBlockScreenshots(enabled: Boolean) {
        context.sakinaDataStore.edit { it[Keys.BLOCK_SCREENSHOTS] = enabled }
    }

    suspend fun setPrivacyNotificationMode(enabled: Boolean) {
        context.sakinaDataStore.edit { it[Keys.PRIVACY_NOTIF] = enabled }
    }

    suspend fun saveReminders(
        bedEnabled: Boolean, bedTime: String,
        moodEnabled: Boolean, moodTime: String,
        medsEnabled: Boolean, medsTime: String,
        breathingEnabled: Boolean = false, breathingTime: String = "15:00"
    ) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.REM_BED_ON] = bedEnabled
            prefs[Keys.REM_BED_TIME] = bedTime
            prefs[Keys.REM_MOOD_ON] = moodEnabled
            prefs[Keys.REM_MOOD_TIME] = moodTime
            prefs[Keys.REM_MEDS_ON] = medsEnabled
            prefs[Keys.REM_MEDS_TIME] = medsTime
            prefs[Keys.REM_BREATH_ON] = breathingEnabled
            prefs[Keys.REM_BREATH_TIME] = breathingTime
        }
    }

    suspend fun updateStreak(streak: Int, lastDateIso: String?) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.STREAK] = streak
            if (lastDateIso != null) prefs[Keys.LAST_ACT_DATE] = lastDateIso
            else prefs.remove(Keys.LAST_ACT_DATE)
        }
    }

    suspend fun clearAll() {
        context.sakinaDataStore.edit { it.clear() }
    }
}
