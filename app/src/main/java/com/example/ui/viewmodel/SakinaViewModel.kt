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
import com.example.data.MoodEntry
import com.example.data.SakinaDatabase
import com.example.data.SakinaRepository
import com.example.data.SettingsPreferences
import com.example.data.SleepEntry
import com.example.data.UserSettings
import com.example.data.WorryEntry
import com.example.domain.MoodRecommendationEngine
import com.example.domain.RecommendationResult
import com.example.domain.RecommendationTarget
import com.example.domain.ReportExporter
import com.example.domain.WeeklyReportSummary
import com.example.i18n.AppLanguage
import com.example.i18n.Localization
import com.example.i18n.SakinaStrings
import com.example.reminders.ReminderScheduler
import com.example.ui.theme.SakinaThemeMode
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
    SOS,
    EMERGENCY,
    REPORT,
    ASSESSMENTS,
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
    val recommendation: RecommendationResult? = null,
    val weeklySummary: WeeklyReportSummary = ReportExporter.computeWeeklySummary(emptyList(), emptyList()),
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

    private val recordsFlow = combine(
        repo.moodsFlow,
        repo.sleepFlow,
        repo.cbtFlow,
        repo.worriesFlow,
        repo.gratitudeFlow
    ) { moods, sleep, cbt, worries, gratitude ->
        RecordsBundle(moods, sleep, cbt, worries, gratitude)
    }

    private data class RecordsBundle(
        val moods: List<MoodEntry>,
        val sleep: List<SleepEntry>,
        val cbt: List<CbtRecord>,
        val worries: List<WorryEntry>,
        val gratitude: List<GratitudeEntry>
    )

    val uiState: StateFlow<SakinaUiState> = combine(
        repo.settingsFlow,
        recordsFlow,
        repo.tasksFlow,
        repo.assessmentsFlow,
        transientFlow
    ) { settings, records, tasks, assessments, trans ->
        val strings = Localization.strings(settings.language)
        val latestMood = records.moods.firstOrNull()
        val latestSleep = records.sleep.firstOrNull()
        val locked = settings.pinHash != null && !trans.unlocked

        SakinaUiState(
            isReady = true,
            settings = settings,
            strings = strings,
            moods = records.moods,
            sleepEntries = records.sleep,
            cbtRecords = records.cbt,
            worries = records.worries,
            gratitudeEntries = records.gratitude,
            behavioralTasks = tasks,
            assessments = assessments,
            recommendation = MoodRecommendationEngine.evaluate(latestMood, latestSleep, strings),
            weeklySummary = ReportExporter.computeWeeklySummary(records.moods, records.sleep),
            isLocked = locked,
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
        viewModelScope.launch {
            val currentSettings = repo.settingsFlow.first()
            val strings = Localization.strings(currentSettings.language)
            repo.ensureDefaultTasks(strings.defaultTasks)
        }
    }

    fun acceptDisclaimer() {
        viewModelScope.launch { repo.setDisclaimerAccepted(true) }
    }

    fun verifyPin(pinInput: String): Boolean {
        val storedHash = uiState.value.settings.pinHash ?: return true
        val ok = SakinaRepository.sha256(pinInput.trim()) == storedHash
        if (ok) isUnlockedSession.value = true
        return ok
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

    fun saveMood(
        moodScore: Int,
        anxietyLevel: Int,
        energyLevel: Int,
        note: String,
        tags: List<String>
    ) {
        viewModelScope.launch {
            repo.addMood(moodScore, anxietyLevel, energyLevel, note, tags)
            val updatedMoods = repo.moodsFlow.first()
            if (SakinaRepository.hasConsecutiveLowMood(updatedMoods, 3)) {
                showLowMoodModal.value = true
            }
        }
    }

    fun saveSleep(
        bedTime: String,
        wakeTime: String,
        awakenings: Int,
        quality: Int,
        hadCaffeine: Boolean,
        usedPhone: Boolean
    ) {
        viewModelScope.launch {
            repo.addSleep(bedTime, wakeTime, awakenings, quality, hadCaffeine, usedPhone)
        }
    }

    fun saveCbtRecord(situation: String, thought: String, feeling: String, balanced: String) {
        if (thought.isBlank()) return
        viewModelScope.launch {
            repo.addCbtRecord(situation, thought, feeling, balanced)
        }
    }

    fun saveWorry(text: String, isControllable: Boolean) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repo.addWorry(text, isControllable)
        }
    }

    fun saveGratitude(item1: String, item2: String, item3: String) {
        if (listOf(item1, item2, item3).all { it.isBlank() }) return
        viewModelScope.launch {
            repo.addGratitude(item1, item2, item3)
        }
    }

    fun saveAssessment(type: String, score: Int, maxScore: Int, levelKey: String) {
        viewModelScope.launch {
            repo.addAssessment(type, score, maxScore, levelKey)
        }
    }

    fun toggleTask(task: BehavioralTask) {
        viewModelScope.launch {
            val s = uiState.value.settings
            repo.toggleTaskCompletion(task, s.activationStreak, s.lastActivationDateIso)
        }
    }

    fun addCustomTask(title: String) {
        viewModelScope.launch { repo.addCustomTask(title) }
    }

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
            repo.setPin(rawPin)
            if (rawPin != null) isUnlockedSession.value = true
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setBiometricEnabled(enabled) }
    }

    fun saveReminders(
        context: Context,
        bedEnabled: Boolean, bedTime: String,
        moodEnabled: Boolean, moodTime: String,
        medsEnabled: Boolean, medsTime: String
    ) {
        viewModelScope.launch {
            repo.saveReminders(bedEnabled, bedTime, moodEnabled, moodTime, medsEnabled, medsTime)
            val str = uiState.value.strings
            ReminderScheduler.scheduleDaily(
                context, ReminderScheduler.TYPE_BEDTIME, bedEnabled, bedTime,
                str.appName, str.remBedtime
            )
            ReminderScheduler.scheduleDaily(
                context, ReminderScheduler.TYPE_MOOD, moodEnabled, moodTime,
                str.appName, str.remMood
            )
            ReminderScheduler.scheduleDaily(
                context, ReminderScheduler.TYPE_MEDS, medsEnabled, medsTime,
                str.appName, str.remMeds
            )
        }
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun importBackupJson(json: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repo.importBackupJson(json)
            onDone(ok)
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            SakinaAudioController.stopAll(getApplication())
            repo.wipeAllData()
            val str = Localization.strings(AppLanguage.AR)
            repo.ensureDefaultTasks(str.defaultTasks)
        }
    }
}
