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

data class ReminderSettings(
    val bedEnabled: Boolean = false,
    val bedTime: String = "22:30",
    val moodEnabled: Boolean = false,
    val moodTime: String = "20:00",
    val medsEnabled: Boolean = false,
    val medsTimes: List<String> = listOf("09:00"),
    val breathingEnabled: Boolean = false,
    val breathingTime: String = "15:00",
    val activationEnabled: Boolean = false,
    val activationTime: String = "20:00",
    val gratitudeEnabled: Boolean = false,
    val gratitudeTime: String = "21:00"
)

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
    val lastActivationDateIso: String? = null,
    val medsReminderTimes: List<String> = listOf("09:00"),
    val activationReminderEnabled: Boolean = false,
    val activationReminderTime: String = "20:00",
    val gratitudeReminderEnabled: Boolean = false,
    val gratitudeReminderTime: String = "21:00",
    // Safety plan, kept only on the device.
    val safetyWarningSigns: String = "",
    val safetyWhatHelps: String = "",
    val safetyContacts: String = "",
    val safetyProfessionals: String = "",
    val timeoutSigns: String = "",
    val timeoutLine: String = "",
    val timeoutPlace: String = "",
    val timeoutMinutes: Int = 15,
    val timeoutCalm: String = "",
    val timeoutReturn: String = "",
    val angerLogRaw: String = "",
    val readingScale: Float = 1f,
    val comfortableReading: Boolean = false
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
        val REM_MEDS_TIMES = stringPreferencesKey("rem_meds_times")
        val REM_ACT_ON = booleanPreferencesKey("rem_act_on")
        val REM_ACT_TIME = stringPreferencesKey("rem_act_time")
        val REM_GRAT_ON = booleanPreferencesKey("rem_grat_on")
        val REM_GRAT_TIME = stringPreferencesKey("rem_grat_time")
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
        val SAFETY_SIGNS = stringPreferencesKey("safety_signs")
        val SAFETY_HELPS = stringPreferencesKey("safety_helps")
        val SAFETY_CONTACTS = stringPreferencesKey("safety_contacts")
        val SAFETY_PRO = stringPreferencesKey("safety_professionals")
        val TIMEOUT_SIGNS = stringPreferencesKey("timeout_signs")
        val TIMEOUT_LINE = stringPreferencesKey("timeout_line")
        val TIMEOUT_PLACE = stringPreferencesKey("timeout_place")
        val TIMEOUT_MINUTES = intPreferencesKey("timeout_minutes")
        val TIMEOUT_CALM = stringPreferencesKey("timeout_calm")
        val TIMEOUT_RETURN = stringPreferencesKey("timeout_return")
        val ANGER_LOG = stringPreferencesKey("anger_log")
        val READING_SCALE = stringPreferencesKey("reading_scale")
        val READING_COMFORT = booleanPreferencesKey("reading_comfort")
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
            lastActivationDateIso = prefs[Keys.LAST_ACT_DATE],
            medsReminderTimes = (prefs[Keys.REM_MEDS_TIMES] ?: "09:00")
                .split(',')
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .ifEmpty { listOf("09:00") },
            activationReminderEnabled = prefs[Keys.REM_ACT_ON] ?: false,
            activationReminderTime = prefs[Keys.REM_ACT_TIME] ?: "20:00",
            gratitudeReminderEnabled = prefs[Keys.REM_GRAT_ON] ?: false,
            gratitudeReminderTime = prefs[Keys.REM_GRAT_TIME] ?: "21:00",
            safetyWarningSigns = prefs[Keys.SAFETY_SIGNS] ?: "",
            safetyWhatHelps = prefs[Keys.SAFETY_HELPS] ?: "",
            safetyContacts = prefs[Keys.SAFETY_CONTACTS] ?: "",
            safetyProfessionals = prefs[Keys.SAFETY_PRO] ?: "",
            timeoutSigns = prefs[Keys.TIMEOUT_SIGNS] ?: "",
            timeoutLine = prefs[Keys.TIMEOUT_LINE] ?: "",
            timeoutPlace = prefs[Keys.TIMEOUT_PLACE] ?: "",
            timeoutMinutes = prefs[Keys.TIMEOUT_MINUTES] ?: 15,
            timeoutCalm = prefs[Keys.TIMEOUT_CALM] ?: "",
            timeoutReturn = prefs[Keys.TIMEOUT_RETURN] ?: "",
            angerLogRaw = prefs[Keys.ANGER_LOG] ?: "",
            readingScale = (prefs[Keys.READING_SCALE] ?: "1.0").toFloatOrNull() ?: 1f,
            comfortableReading = prefs[Keys.READING_COMFORT] ?: false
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

    suspend fun saveSafetyPlan(
        warningSigns: String,
        whatHelps: String,
        contacts: String,
        professionals: String
    ) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.SAFETY_SIGNS] = warningSigns
            prefs[Keys.SAFETY_HELPS] = whatHelps
            prefs[Keys.SAFETY_CONTACTS] = contacts
            prefs[Keys.SAFETY_PRO] = professionals
        }
    }

    suspend fun setReadingScale(scale: Float) {
        context.sakinaDataStore.edit { it[Keys.READING_SCALE] = scale.toString() }
    }

    suspend fun setComfortableReading(enabled: Boolean) {
        context.sakinaDataStore.edit { it[Keys.READING_COMFORT] = enabled }
    }

    suspend fun saveTimeoutPlan(plan: TimeoutPlan) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.TIMEOUT_SIGNS] = plan.signs
            prefs[Keys.TIMEOUT_LINE] = plan.line
            prefs[Keys.TIMEOUT_PLACE] = plan.place
            prefs[Keys.TIMEOUT_MINUTES] = plan.minutes
            prefs[Keys.TIMEOUT_CALM] = plan.calmDown
            prefs[Keys.TIMEOUT_RETURN] = plan.returnLine
        }
    }

    suspend fun saveAngerLog(entries: List<AngerLogEntry>) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.ANGER_LOG] = AngerLogCodec.encode(entries)
        }
    }

    suspend fun saveReminders(reminders: ReminderSettings) {        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.REM_BED_ON] = reminders.bedEnabled
            prefs[Keys.REM_BED_TIME] = reminders.bedTime
            prefs[Keys.REM_MOOD_ON] = reminders.moodEnabled
            prefs[Keys.REM_MOOD_TIME] = reminders.moodTime
            prefs[Keys.REM_MEDS_ON] = reminders.medsEnabled
            prefs[Keys.REM_MEDS_TIME] = reminders.medsTimes.firstOrNull() ?: "09:00"
            prefs[Keys.REM_MEDS_TIMES] = reminders.medsTimes.joinToString(",")
            prefs[Keys.REM_BREATH_ON] = reminders.breathingEnabled
            prefs[Keys.REM_BREATH_TIME] = reminders.breathingTime
            prefs[Keys.REM_ACT_ON] = reminders.activationEnabled
            prefs[Keys.REM_ACT_TIME] = reminders.activationTime
            prefs[Keys.REM_GRAT_ON] = reminders.gratitudeEnabled
            prefs[Keys.REM_GRAT_TIME] = reminders.gratitudeTime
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
