package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioMixerState
import com.example.audio.SakinaAudioController
import com.example.data.AssessmentResult
import com.example.data.BehavioralTask
import com.example.data.CbtRecord
import com.example.data.GratitudeEntry
import com.example.data.MedicationDose
import com.example.data.MoodEntry
import com.example.data.OnboardingGoal
import com.example.data.ReminderSettings
import com.example.data.SakinaDatabase
import com.example.data.AngerLogCodec
import com.example.data.AngerLogEntry
import com.example.data.SakinaRepository
import com.example.domain.DoctorReportBuilder
import com.example.data.TimeoutPlan
import com.example.data.SettingsPreferences
import com.example.data.SleepEntry
import com.example.data.SoundPreset
import com.example.data.UserSettings
import com.example.data.WorryEntry
import com.example.domain.GoalTasks
import com.example.domain.InsightsEngine
import com.example.domain.MoodRecommendationEngine
import com.example.domain.RecommendationResult
import com.example.domain.RecommendationTarget
import com.example.domain.ReportExporter
import com.example.domain.SelfAssessmentsCatalog
import com.example.domain.WeeklyReportSummary
import com.example.domain.WellnessInsight
import com.example.i18n.AppLanguage
import com.example.i18n.Localization
import com.example.i18n.SakinaStrings
import com.example.reminders.ReminderScheduler
import com.example.ui.theme.SakinaThemeMode
import com.example.util.ExpiringCache
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SakinaDestination {
    HOME,
    MOOD,
    SLEEP,
    SOUNDS,
    TOOLS,
    BREATHING,
    CBT,
    WORRY_TIME,
    ACTIVATION,
    GRATITUDE,
    PMR,
    SOS,
    EMERGENCY,
    REPORT,
    ASSESSMENTS,
    SAFETY_PLAN,
    MEDS_LOG,
    EXERCISE_IMPACT,
    ARTICLES,
    ARTICLE_READER,
    STORIES,
    STORY_READER,
    ANGER_GUIDE,
    ANGER_READER,
    STRESS_GUIDE,
    STRESS_READER,
    TIMEOUT_PLAN,
    ANGER_LOG,
    LIBRARY_SEARCH,
    SETTINGS
}

enum class BreathingPattern(val inhaleSec: Int, val hold1Sec: Int, val exhaleSec: Int, val hold2Sec: Int) {
    PATTERN_4_6(4, 0, 6, 0),
    BOX_4_4_4_4(4, 4, 4, 4),
    PATTERN_4_7_8(4, 7, 8, 0)
}

data class SakinaUiState(
    val isReady: Boolean = false,
    val settings: UserSettings = UserSettings(),
    val strings: SakinaStrings = Localization.strings(AppLanguage.AR),
    val moods: List<MoodEntry> = emptyList(),
    val sleepEntries: List<SleepEntry> = emptyList(),
    val cbtRecords: List<CbtRecord> = emptyList(),
    val worries: List<WorryEntry> = emptyList(),
    val gratitudeEntries: List<GratitudeEntry> = emptyList(),
    val behavioralTasks: List<BehavioralTask> = emptyList(),
    val assessments: List<AssessmentResult> = emptyList(),
    val soundPresets: List<SoundPreset> = emptyList(),
    val insights: List<WellnessInsight> = emptyList(),
    val recommendation: RecommendationResult? = null,
    val weeklySummary: WeeklyReportSummary = ReportExporter.computeWeeklySummary(emptyList(), emptyList()),
    val monthlySummary: WeeklyReportSummary = ReportExporter.computeReportSummary(emptyList(), emptyList(), isMonthly = true),
    val timeoutPlan: TimeoutPlan = TimeoutPlan(),
    val angerLog: List<AngerLogEntry> = emptyList(),
    val isLocked: Boolean = false,
    val showLowMoodAlert: Boolean = false,
    val isSleepModeVisible: Boolean = false,
    val selectedBreathingPattern: BreathingPattern = BreathingPattern.PATTERN_4_6,
    val audioState: AudioMixerState = AudioMixerState()
)

class SakinaViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: SakinaRepository by lazy {
        val db = SakinaDatabase.getInstance(application)
        SakinaRepository(db.sakinaDao(), SettingsPreferences(application))
    }

    private val isUnlockedSession = MutableStateFlow(false)
    private val showLowMoodModal = MutableStateFlow(false)
    private val sleepModeVisible = MutableStateFlow(false)
    private val breathingPattern = MutableStateFlow(BreathingPattern.PATTERN_4_6)

    private data class LocalTransient(
        val unlocked: Boolean,
        val showLowMood: Boolean,
        val sleepMode: Boolean,
        val pattern: BreathingPattern,
        val audio: AudioMixerState
    )

    private val transientFlow = combine(
        isUnlockedSession,
        showLowMoodModal,
        sleepModeVisible,
        breathingPattern,
        SakinaAudioController.state
    ) { unlocked, lowMood, sleepMode, pattern, audio ->
        LocalTransient(unlocked, lowMood, sleepMode, pattern, audio)
    }

    private data class RecordsBundle(
        val moods: List<MoodEntry>,
        val sleep: List<SleepEntry>,
        val cbt: List<CbtRecord>,
        val worries: List<WorryEntry>,
        val gratitude: List<GratitudeEntry>
    )

    private val recordsFlow = combine(
        repo.moodsFlow,
        repo.sleepFlow,
        repo.cbtFlow,
        repo.worriesFlow,
        repo.gratitudeFlow
    ) { moods, sleep, cbt, worries, gratitude ->
        RecordsBundle(moods, sleep, cbt, worries, gratitude)
    }

    private data class ToolsBundle(
        val tasks: List<BehavioralTask>,
        val assessments: List<AssessmentResult>,
        val presets: List<SoundPreset>
    )

    private val toolsFlow = combine(
        repo.tasksFlow,
        repo.assessmentsFlow,
        repo.soundPresetsFlow
    ) { tasks, assessments, presets ->
        ToolsBundle(tasks, assessments, presets)
    }

    /**
     * Everything a screen shows that only changes when the records or the settings change.
     * It is kept apart from [transientFlow] so that a volume drag, a lock toggle or a breathing
     * pattern change does not recompute the insights and both reports.
     */
    private data class AnalyticsSnapshot(
        val settings: UserSettings,
        val strings: SakinaStrings,
        val records: RecordsBundle,
        val tools: ToolsBundle,
        val insights: List<WellnessInsight>,
        val recommendation: RecommendationResult?,
        val weeklySummary: WeeklyReportSummary,
        val monthlySummary: WeeklyReportSummary,
        val timeoutPlan: TimeoutPlan,
        val angerLog: List<AngerLogEntry>
    )

    /**
     * The insights and the two summaries walk the whole history, so their results are held in
     * memory: five minutes for the insights, ten for the summaries. The key is built from the
     * data itself, so a change in the records or the language asks for a new key and the old
     * value is never served; the time limit only stops a long session from keeping entries
     * nobody asks for any more.
     */
    private val insightsCache = ExpiringCache<String, List<WellnessInsight>>(
        ttlMillis = 5 * 60_000L,
        maxEntries = 4
    )
    private val reportCache = ExpiringCache<String, WeeklyReportSummary>(
        ttlMillis = 10 * 60_000L,
        maxEntries = 6
    )

    private fun analyticsFor(
        settings: UserSettings,
        records: RecordsBundle,
        tools: ToolsBundle
    ): AnalyticsSnapshot {
        val strings = Localization.strings(settings.language)
        val dataKey = "${records.moods.hashCode()}|${records.sleep.hashCode()}|" +
            "${tools.tasks.hashCode()}|${settings.language.code}"
        val insights = insightsCache.getOrPut(dataKey) {
            InsightsEngine.analyze(records.moods, records.sleep, tools.tasks, settings.language)
        }
        val reportKey = "$dataKey|${tools.assessments.hashCode()}"
        val weeklySummary = reportCache.getOrPut("$reportKey|week") {
            ReportExporter.computeReportSummary(
                moods = records.moods,
                sleepEntries = records.sleep,
                assessments = tools.assessments,
                insights = insights,
                isMonthly = false,
                lang = settings.language,
                privacyRedacted = false
            )
        }
        val monthlySummary = reportCache.getOrPut("$reportKey|month") {
            ReportExporter.computeReportSummary(
                moods = records.moods,
                sleepEntries = records.sleep,
                assessments = tools.assessments,
                insights = insights,
                isMonthly = true,
                lang = settings.language,
                privacyRedacted = false
            )
        }
        return AnalyticsSnapshot(
            settings = settings,
            strings = strings,
            records = records,
            tools = tools,
            insights = insights,
            recommendation = MoodRecommendationEngine.evaluate(
                records.moods.firstOrNull(),
                records.sleep.firstOrNull(),
                strings
            ),
            weeklySummary = weeklySummary,
            monthlySummary = monthlySummary,
            timeoutPlan = TimeoutPlan(
                signs = settings.timeoutSigns,
                line = settings.timeoutLine,
                place = settings.timeoutPlace,
                minutes = settings.timeoutMinutes,
                calmDown = settings.timeoutCalm,
                returnLine = settings.timeoutReturn
            ),
            angerLog = AngerLogCodec.decode(settings.angerLogRaw)
        )
    }

    private val analyticsFlow: Flow<AnalyticsSnapshot> = combine(
        repo.settingsFlow,
        recordsFlow,
        toolsFlow
    ) { settings, records, tools ->
        analyticsFor(settings, records, tools)
    }

    val uiState: StateFlow<SakinaUiState> = combine(
        analyticsFlow,
        transientFlow
    ) { snapshot, trans ->
        val settings = snapshot.settings
        SakinaUiState(
            isReady = true,
            settings = settings,
            strings = snapshot.strings,
            moods = snapshot.records.moods,
            sleepEntries = snapshot.records.sleep,
            cbtRecords = snapshot.records.cbt,
            worries = snapshot.records.worries,
            gratitudeEntries = snapshot.records.gratitude,
            behavioralTasks = snapshot.tools.tasks,
            assessments = snapshot.tools.assessments,
            soundPresets = snapshot.tools.presets,
            insights = snapshot.insights,
            recommendation = snapshot.recommendation,
            weeklySummary = snapshot.weeklySummary,
            monthlySummary = snapshot.monthlySummary,
            timeoutPlan = snapshot.timeoutPlan,
            angerLog = snapshot.angerLog,
            isLocked = settings.pinHash != null && !trans.unlocked,
            showLowMoodAlert = trans.showLowMood,
            isSleepModeVisible = trans.sleepMode,
            selectedBreathingPattern = trans.pattern,
            audioState = trans.audio
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SakinaUiState()
    )

    init {
        SelfAssessmentsCatalog.ensureLoaded(application)
        viewModelScope.launch {
            val currentSettings = repo.settingsFlow.first()
            val strings = Localization.strings(currentSettings.language)
            repo.ensureDefaultTasks(strings.defaultTaskPairs)
            repo.syncGoalTasks(GoalTasks.forGoals(currentSettings.onboardingGoals, currentSettings.language))
        }
    }

    fun acceptDisclaimer() {
        viewModelScope.launch { repo.setDisclaimerAccepted(true) }
    }

    fun setOnboardingGoals(goals: Set<OnboardingGoal>) {
        viewModelScope.launch {
            repo.setOnboardingGoals(goals)
            val lang = uiState.value.settings.language
            repo.syncGoalTasks(GoalTasks.forGoals(goals, lang))
        }
    }

    fun acknowledgeAssessmentNotice() {
        viewModelScope.launch { repo.setAssessmentNoticeAcknowledged(true) }
    }

    fun onAppBackgrounded() {
        if (uiState.value.settings.pinHash != null) {
            isUnlockedSession.value = false
        }
    }

    fun verifyPin(pinInput: String): Pair<Boolean, Long> {
        val result = com.example.security.SakinaSecurity.verifyPin(getApplication(), pinInput)
        if (result.first) {
            isUnlockedSession.value = true
        }
        return result
    }

    fun lockSession() {
        isUnlockedSession.value = false
    }

    fun unlockWithBiometric() {
        isUnlockedSession.value = true
    }

    fun dismissLowMoodAlert() {
        showLowMoodModal.value = false
    }

    fun setSleepModeVisible(visible: Boolean) {
        sleepModeVisible.value = visible
    }

    /** Medication log flow for the سجل الدوا screen. */
    val medicationDosesFlow: Flow<List<MedicationDose>> get() = repo.medicationDosesFlow

    fun logDose(dateIso: String, timeLabel: String, taken: Boolean) {
        viewModelScope.launch { repo.logDose(dateIso, timeLabel, taken) }
    }

    /** Builds the doctor summary from his own records and hands it to the share sheet as a PDF. */
    fun exportDoctorReport(context: Context, lang: AppLanguage) {
        viewModelScope.launch {
            val state = uiState.value
            val doses = runCatching { repo.medicationDosesFlow.first() }.getOrDefault(emptyList())
            val sessions = runCatching { repo.exerciseSessionsOnce() }.getOrDefault(emptyList())
            val report = DoctorReportBuilder.build(
                moods = state.moods,
                sleep = state.sleepEntries,
                assessments = state.assessments,
                doses = doses,
                sessions = sessions,
                strings = state.strings,
                lang = lang
            )
            ReportExporter.generateAndShareDoctorPdf(context, report, state.strings, lang)
        }
    }

    fun setReadingScale(scale: Float) {
        viewModelScope.launch { repo.setReadingScale(scale) }
    }

    fun setComfortableReading(enabled: Boolean) {
        viewModelScope.launch { repo.setComfortableReading(enabled) }
    }

    fun saveTimeoutPlan(plan: TimeoutPlan) {
        viewModelScope.launch { repo.saveTimeoutPlan(plan) }
    }

    fun addAngerLogEntry(entry: AngerLogEntry) {
        viewModelScope.launch { repo.addAngerLogEntry(entry) }
    }

    fun clearAngerLog() {
        viewModelScope.launch { repo.clearAngerLog() }
    }

    fun saveSafetyPlan(
        warningSigns: String,
        whatHelps: String,
        contacts: String,
        professionals: String
    ) {
        viewModelScope.launch {
            repo.saveSafetyPlan(warningSigns, whatHelps, contacts, professionals)
        }
    }

    fun selectBreathingPattern(pattern: BreathingPattern) {
        breathingPattern.value = pattern
    }

    fun handleRecommendationAction(
        context: Context,
        target: RecommendationTarget,
        onNavigate: (SakinaDestination) -> Unit
    ) {
        when (target) {
            RecommendationTarget.BREATHING_478 -> {
                breathingPattern.value = BreathingPattern.PATTERN_4_7_8
                onNavigate(SakinaDestination.BREATHING)
            }
            RecommendationTarget.BREATHING_46 -> {
                breathingPattern.value = BreathingPattern.PATTERN_4_6
                onNavigate(SakinaDestination.BREATHING)
            }
            RecommendationTarget.CBT_THOUGHT_RECORD -> onNavigate(SakinaDestination.CBT)
            RecommendationTarget.SOUNDS_CALM_PRESET -> {
                SakinaAudioController.playCalmPreset(context)
                onNavigate(SakinaDestination.SOUNDS)
            }
            RecommendationTarget.GRATITUDE_JOURNAL -> onNavigate(SakinaDestination.GRATITUDE)
            RecommendationTarget.BEHAVIORAL_ACTIVATION -> onNavigate(SakinaDestination.ACTIVATION)
            RecommendationTarget.SLEEP_MODE -> sleepModeVisible.value = true
        }
    }

    // Mood CRUD
    fun saveMood(
        moodScore: Int,
        anxietyLevel: Int,
        energyLevel: Int,
        note: String,
        tags: List<String>,
        dateIso: String = SakinaRepository.todayIso()
    ) {
        viewModelScope.launch {
            repo.addMood(moodScore, anxietyLevel, energyLevel, note, tags, dateIso)
            val updatedMoods = repo.moodsFlow.first()
            if (SakinaRepository.hasConsecutiveLowMood(updatedMoods, 3)) {
                showLowMoodModal.value = true
            }
        }
    }

    fun updateMood(entry: MoodEntry) {
        viewModelScope.launch { repo.updateMood(entry) }
    }

    fun deleteMood(id: Long) {
        viewModelScope.launch { repo.deleteMood(id) }
    }

    // Sleep CRUD
    fun saveSleep(
        bedTime: String,
        wakeTime: String,
        awakenings: Int,
        quality: Int,
        hadCaffeine: Boolean,
        usedPhone: Boolean,
        dateIso: String = SakinaRepository.todayIso()
    ) {
        viewModelScope.launch {
            repo.addSleep(bedTime, wakeTime, awakenings, quality, hadCaffeine, usedPhone, dateIso)
        }
    }

    fun updateSleep(entry: SleepEntry) {
        viewModelScope.launch { repo.updateSleep(entry) }
    }

    fun deleteSleep(id: Long) {
        viewModelScope.launch { repo.deleteSleep(id) }
    }

    // CBT CRUD
    fun saveCbtRecord(
        situation: String,
        thought: String,
        feeling: String,
        balanced: String,
        distortionsCsv: String = "",
        distressBefore: Int? = null,
        distressAfter: Int? = null
    ) {
        if (thought.isBlank()) return
        viewModelScope.launch {
            repo.addCbtRecord(situation, thought, feeling, balanced, distortionsCsv, distressBefore, distressAfter)
        }
    }

    fun updateCbtRecord(record: CbtRecord) {
        viewModelScope.launch { repo.updateCbtRecord(record) }
    }

    fun deleteCbtRecord(id: Long) {
        viewModelScope.launch { repo.deleteCbtRecord(id) }
    }

    // Worry Time CRUD
    fun saveWorry(text: String, isControllable: Boolean) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repo.addWorry(text, isControllable)
        }
    }

    fun deleteWorry(id: Long) {
        viewModelScope.launch { repo.deleteWorry(id) }
    }

    fun answerWorry(text: String, isControllable: Boolean) {
        viewModelScope.launch { repo.answerWorry(text, isControllable) }
    }

    // Gratitude CRUD
    fun saveGratitude(item1: String, item2: String, item3: String) {
        if (listOf(item1, item2, item3).all { it.isBlank() }) return
        viewModelScope.launch {
            repo.addGratitude(item1, item2, item3)
        }
    }

    fun deleteGratitude(id: Long) {
        viewModelScope.launch { repo.deleteGratitude(id) }
    }

    // Assessments
    fun saveAssessment(
        type: String,
        score: Int,
        maxScore: Int,
        levelKey: String,
        answersJson: String = "",
        isProvisional: Boolean = false
    ) {
        viewModelScope.launch {
            repo.addAssessment(type, score, maxScore, levelKey, answersJson, isProvisional)
        }
    }

    // Sound Presets
    fun saveSoundPreset(name: String, tracks: Map<String, Float>) {
        viewModelScope.launch { repo.saveSoundPreset(name, tracks) }
    }

    fun deleteSoundPreset(id: Long) {
        viewModelScope.launch { repo.deleteSoundPreset(id) }
    }

    // Behavioral Activation
    fun toggleTask(task: BehavioralTask) {
        viewModelScope.launch {
            val s = uiState.value.settings
            repo.toggleTaskCompletion(task, s.activationStreak, s.lastActivationDateIso)
        }
    }

    fun addCustomTask(title: String) {
        viewModelScope.launch { repo.addCustomTask(title) }
    }

    fun deleteCustomTask(id: Long) {
        viewModelScope.launch { repo.deleteCustomTask(id) }
    }

    // Settings
    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { repo.setLanguage(lang) }
    }

    fun setTheme(mode: SakinaThemeMode) {
        viewModelScope.launch { repo.setTheme(mode) }
    }

    fun setCountryCode(code: String) {
        viewModelScope.launch { repo.setCountryCode(code) }
    }

    fun setPin(rawPin: String?) {
        viewModelScope.launch {
            repo.setPin(getApplication(), rawPin)
            if (rawPin != null) isUnlockedSession.value = true
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setBiometricEnabled(enabled) }
    }

    fun setBlockScreenshots(enabled: Boolean) {
        viewModelScope.launch { repo.setBlockScreenshots(enabled) }
    }

    fun setPrivacyNotificationMode(enabled: Boolean) {
        viewModelScope.launch { repo.setPrivacyNotificationMode(enabled) }
    }

    fun saveReminders(context: Context, reminders: ReminderSettings) {
        viewModelScope.launch {
            repo.saveReminders(reminders)
            val s = uiState.value.settings
            val str = uiState.value.strings
            val privacy = s.privacyNotificationMode
            val lang = s.language.code
            ReminderScheduler.scheduleDaily(
                context, ReminderScheduler.TYPE_BEDTIME, reminders.bedEnabled, reminders.bedTime,
                str.appName, str.remBedtime, privacyMode = privacy, langCode = lang
            )
            ReminderScheduler.scheduleDaily(
                context, ReminderScheduler.TYPE_MOOD, reminders.moodEnabled, reminders.moodTime,
                str.appName, str.remMood, privacyMode = privacy, langCode = lang
            )
            ReminderScheduler.scheduleDailyMulti(
                context, ReminderScheduler.TYPE_MEDS, reminders.medsEnabled, reminders.medsTimes,
                str.appName, str.remMeds, privacyMode = privacy, langCode = lang
            )
            ReminderScheduler.scheduleDaily(
                context, ReminderScheduler.TYPE_BREATHING, reminders.breathingEnabled, reminders.breathingTime,
                str.appName, str.remBreathing, privacyMode = privacy, langCode = lang
            )
            ReminderScheduler.scheduleDaily(
                context, ReminderScheduler.TYPE_ACTIVATION, reminders.activationEnabled, reminders.activationTime,
                str.remActivationTitle, str.remActivationBody, privacyMode = privacy, langCode = lang
            )
            ReminderScheduler.scheduleDaily(
                context, ReminderScheduler.TYPE_GRATITUDE, reminders.gratitudeEnabled, reminders.gratitudeTime,
                str.remGratitudeTitle, str.remGratitudeBody, privacyMode = privacy, langCode = lang
            )
        }
    }

    suspend fun exportBackupJson(password: String? = null): String = repo.exportBackupJson(password)

    fun importBackupJson(
        rawContent: String,
        password: String? = null,
        replaceExisting: Boolean = false,
        onDone: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val ok = repo.importBackupJson(rawContent, password, replaceExisting)
            onDone(ok)
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            SakinaAudioController.stopAll(getApplication())
            repo.wipeAllData()
            val str = Localization.strings(AppLanguage.AR)
            repo.ensureDefaultTasks(str.defaultTaskPairs)
        }
    }
}
