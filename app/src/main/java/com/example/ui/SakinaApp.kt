package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SakinaAudioController
import com.example.data.DatabaseSecurityState
import com.example.data.SakinaDatabase
import com.example.domain.GuidesCatalog
import com.example.ui.components.HomeSkeleton
import com.example.ui.components.SakinaDatabaseBlockedScreen
import com.example.ui.screens.ActivationScreen
import com.example.ui.screens.AngerLogScreen
import com.example.ui.screens.GuideReaderScreen
import com.example.ui.screens.GuideSectionScreen
import com.example.ui.screens.LibrarySearchScreen
import com.example.ui.screens.TimeOutPlanScreen
import com.example.ui.screens.AssessmentsScreen
import com.example.ui.screens.BreathingScreen
import com.example.ui.screens.CbtScreen
import com.example.ui.screens.EmergencyScreen
import com.example.ui.screens.GratitudeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.LowMoodCareDialog
import com.example.ui.screens.MoodScreen
import com.example.domain.ArticlesCatalog
import com.example.domain.StoriesCatalog
import com.example.ui.screens.ArticleReaderScreen
import com.example.ui.screens.ArticlesScreen
import com.example.ui.screens.ExerciseImpactScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.StoryReaderScreen
import com.example.ui.screens.MedicationLogScreen
import com.example.ui.screens.PmrScreen
import com.example.ui.screens.SafetyPlanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepModeOverlay
import com.example.ui.screens.SleepScreen
import com.example.ui.screens.SosScreen
import com.example.ui.screens.SoundsScreen
import com.example.ui.screens.SplashDisclaimerScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.WeeklyReportScreen
import com.example.ui.screens.WorryTimeScreen
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaTheme
import com.example.ui.viewmodel.SakinaDestination
import com.example.ui.viewmodel.SakinaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SakinaApp(
    viewModel: SakinaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedArticleId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedGuideSectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedGuideReadId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedStoryId by rememberSaveable { mutableStateOf<String?>(null) }

    val context = LocalContext.current

    var backStack by rememberSaveable(
        stateSaver = listSaver(
            save = { list -> list.map { it.name } },
            restore = { saved ->
                saved.mapNotNull { runCatching { SakinaDestination.valueOf(it) }.getOrNull() }
                    .ifEmpty { listOf(SakinaDestination.HOME) }
            }
        )
    ) {
        mutableStateOf(listOf(SakinaDestination.HOME))
    }

    val currentDestination = backStack.lastOrNull() ?: SakinaDestination.HOME

    fun switchPrimaryTab(tab: SakinaDestination) {
        backStack = listOf(tab)
    }

    fun navigateTo(dest: SakinaDestination) {
        val primaryTabs = setOf(
            SakinaDestination.HOME,
            SakinaDestination.MOOD,
            SakinaDestination.SLEEP,
            SakinaDestination.SOUNDS,
            SakinaDestination.TOOLS,
            SakinaDestination.ASSESSMENTS
        )
        if (dest in primaryTabs) {
            backStack = listOf(dest)
        } else if (backStack.lastOrNull() != dest) {
            backStack = backStack + dest
        }
    }

    fun popBackStack() {
        backStack = if (backStack.size > 1) {
            backStack.dropLast(1)
        } else {
            listOf(SakinaDestination.HOME)
        }
    }

    val strings = uiState.strings

    // Keeps the playback engine and its notification in the user's chosen language.
    LaunchedEffect(uiState.settings.language) {
        SakinaAudioController.attach(context)
        SakinaAudioController.setLanguageCode(uiState.settings.language.code)
    }

    // Apply or clear FLAG_SECURE for screenshot privacy.
    LaunchedEffect(uiState.settings.blockScreenshots) {
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        if (uiState.settings.blockScreenshots) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Auto-lock PIN session when the app moves into the background.
    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackgrounded()
            }
        }
        val lifecycle = runCatching { ProcessLifecycleOwner.get().lifecycle }.getOrNull()
        lifecycle?.addObserver(observer)
        onDispose {
            lifecycle?.removeObserver(observer)
        }
    }

    val dbSecurity by SakinaDatabase.securityState.collectAsStateWithLifecycle()

    // Backing out of the home screen closes the app by accident, so the first press only warns.
    val hostActivity = context.findActivity()
    var backExitArmed by remember { mutableStateOf(false) }
    LaunchedEffect(backExitArmed) {
        if (backExitArmed) {
            delay(2000)
            backExitArmed = false
        }
    }
    BackHandler(
        enabled = uiState.isReady &&
            uiState.settings.disclaimerAccepted &&
            !uiState.isLocked &&
            currentDestination == SakinaDestination.HOME
    ) {
        if (backExitArmed) {
            hostActivity?.finish()
        } else {
            backExitArmed = true
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides uiState.settings.language.layoutDirection) {
        SakinaTheme(
            themeMode = uiState.settings.themeMode,
            language = uiState.settings.language
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when {
                    dbSecurity == DatabaseSecurityState.MIGRATION_FAILED -> {
                        SakinaDatabaseBlockedScreen(
                            strings = strings,
                            onRetry = {
                                if (SakinaDatabase.retrySecurityMigration(context)) {
                                    // Restart the process so the view model opens the encrypted store.
                                    val relaunch = context.packageManager
                                        .getLaunchIntentForPackage(context.packageName)
                                    if (relaunch != null) {
                                        relaunch.addFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        )
                                        context.startActivity(relaunch)
                                    }
                                    Runtime.getRuntime().exit(0)
                                }
                            }
                        )
                    }

                    !uiState.isReady -> {
                        // The shape of the home screen while the first read finishes.
                        HomeSkeleton()
                    }

                    !uiState.settings.disclaimerAccepted -> {
                        SplashDisclaimerScreen(
                            strings = strings,
                            selectedGoals = uiState.settings.onboardingGoals,
                            onChangeGoals = viewModel::setOnboardingGoals,
                            onContinue = viewModel::acceptDisclaimer
                        )
                    }

                    uiState.isLocked -> {
                        LockScreen(
                            strings = strings,
                            biometricEnabled = uiState.settings.biometricEnabled,
                            onVerifyPin = viewModel::verifyPin,
                            onBiometricSuccess = viewModel::unlockWithBiometric
                        )
                    }

                    else -> {
                        val isPrimaryTab = currentDestination in setOf(
                            SakinaDestination.HOME,
                            SakinaDestination.MOOD,
                            SakinaDestination.SLEEP,
                            SakinaDestination.SOUNDS,
                            SakinaDestination.TOOLS,
                            SakinaDestination.ASSESSMENTS
                        )

                        val screenTitle = when (currentDestination) {
                            SakinaDestination.HOME -> strings.appName
                            SakinaDestination.MOOD -> strings.navMood
                            SakinaDestination.SLEEP -> strings.navSleep
                            SakinaDestination.SOUNDS -> strings.navSounds
                            SakinaDestination.TOOLS -> strings.navTools
                            SakinaDestination.BREATHING -> strings.breathTitle
                            SakinaDestination.CBT -> strings.cbtTitle
                            SakinaDestination.WORRY_TIME -> strings.worryTitle
                            SakinaDestination.ACTIVATION -> strings.activationTitle
                            SakinaDestination.GRATITUDE -> strings.gratitudeTitle
                            SakinaDestination.PMR -> strings.pmrTitle
                            SakinaDestination.SOS -> strings.sosTitle
                            SakinaDestination.EMERGENCY -> strings.emergencyTitle
                            SakinaDestination.REPORT -> strings.reportTitle
                            SakinaDestination.ASSESSMENTS -> strings.assessmentsTitle
                            SakinaDestination.SAFETY_PLAN -> strings.safetyPlanTitle
                            SakinaDestination.MEDS_LOG -> strings.medsLogTitle
                            SakinaDestination.EXERCISE_IMPACT -> strings.impactTitle
                            SakinaDestination.ARTICLES -> strings.articlesTitle
                            SakinaDestination.ARTICLE_READER -> strings.articlesTitle
                            SakinaDestination.STORIES -> strings.storiesTitle
                            SakinaDestination.STORY_READER -> strings.storiesTitle
                            SakinaDestination.ANGER_GUIDE -> strings.angerSectionTitle
                            SakinaDestination.ANGER_READER -> strings.angerSectionTitle
                            SakinaDestination.STRESS_GUIDE -> strings.stressSectionTitle
                            SakinaDestination.STRESS_READER -> strings.stressSectionTitle
                            SakinaDestination.TIMEOUT_PLAN -> strings.timeoutPlanTitle
                            SakinaDestination.ANGER_LOG -> strings.angerLogTitle
                            SakinaDestination.LIBRARY_SEARCH -> strings.librarySearchTitle
                            SakinaDestination.SETTINGS -> strings.settingsTitle
                        }

                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            topBar = {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                                    ),
                                    navigationIcon = {
                                        if (!isPrimaryTab) {
                                            IconButton(
                                                onClick = ::popBackStack,
                                                modifier = Modifier.testTag("top_back_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                    contentDescription = strings.backLabel
                                                )
                                            }
                                        }
                                    },
                                    title = {
                                        Text(screenTitle, style = MaterialTheme.typography.titleLarge)
                                    },
                                    actions = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                onClick = { navigateTo(SakinaDestination.SOS) },
                                                color = MaterialTheme.colorScheme.errorContainer,
                                                shape = MaterialTheme.shapes.large,
                                                modifier = Modifier.testTag("top_sos_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Sos,
                                                        contentDescription = strings.sosBadge,
                                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.size(6.dp))
                                            FilledTonalIconButton(
                                                onClick = { navigateTo(SakinaDestination.SETTINGS) },
                                                modifier = Modifier.testTag("top_settings_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Settings,
                                                    contentDescription = strings.navSettings
                                                )
                                            }
                                        }
                                    }
                                )
                            },
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    val navItems = listOf(
                                        Triple(SakinaDestination.HOME, Icons.Rounded.Home, strings.navHome),
                                        Triple(SakinaDestination.MOOD, Icons.Rounded.Mood, strings.navMood),
                                        Triple(SakinaDestination.SLEEP, Icons.Rounded.Bedtime, strings.navSleep),
                                        Triple(SakinaDestination.SOUNDS, Icons.Rounded.GraphicEq, strings.navSounds),
                                        Triple(SakinaDestination.TOOLS, Icons.Rounded.SelfImprovement, strings.navTools),
                                        Triple(
                                            SakinaDestination.ASSESSMENTS,
                                            Icons.AutoMirrored.Rounded.Assignment,
                                            strings.navAssessments
                                        )
                                    )
                                    navItems.forEach { (dest, icon, label) ->
                                        NavigationBarItem(
                                            selected = currentDestination == dest,
                                            onClick = { switchPrimaryTab(dest) },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label, maxLines = 1) },
                                            modifier = Modifier.testTag("nav_${dest.name}")
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 640.dp)
                                        .fillMaxWidth()
                                ) {
                                    when (currentDestination) {
                                        SakinaDestination.HOME -> HomeScreen(
                                            uiState = uiState,
                                            onNavigate = ::navigateTo,
                                            onOpenSleepMode = { viewModel.setSleepModeVisible(true) },
                                            onRecommendationClick = { target ->
                                                viewModel.handleRecommendationAction(context, target, ::navigateTo)
                                            }
                                        )

                                        SakinaDestination.MOOD -> MoodScreen(
                                            strings = strings,
                                            moods = uiState.moods,
                                            onSaveMood = viewModel::saveMood,
                                            onUpdateMood = viewModel::updateMood,
                                            onDeleteMood = viewModel::deleteMood
                                        )

                                        SakinaDestination.SLEEP -> SleepScreen(
                                            strings = strings,
                                            sleepEntries = uiState.sleepEntries,
                                            onSaveSleep = viewModel::saveSleep,
                                            onUpdateSleep = viewModel::updateSleep,
                                            onDeleteSleep = viewModel::deleteSleep,
                                            onOpenSleepMode = { viewModel.setSleepModeVisible(true) },
                                            lang = uiState.settings.language
                                        )

                                        SakinaDestination.SOUNDS -> SoundsScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            audioState = uiState.audioState,
                                            soundPresets = uiState.soundPresets,
                                            onSavePreset = viewModel::saveSoundPreset,
                                            onDeletePreset = viewModel::deleteSoundPreset,
                                            onOpenSleepMode = { viewModel.setSleepModeVisible(true) }
                                        )

                                        SakinaDestination.TOOLS -> ToolsHubScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            onNavigate = ::navigateTo
                                        )

                                        SakinaDestination.BREATHING -> BreathingScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            selectedPattern = uiState.selectedBreathingPattern,
                                            onSelectPattern = viewModel::selectBreathingPattern,
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.PMR -> PmrScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.CBT -> CbtScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            records = uiState.cbtRecords,
                                            onSaveRecord = viewModel::saveCbtRecord,
                                            onUpdateRecord = viewModel::updateCbtRecord,
                                            onDeleteRecord = viewModel::deleteCbtRecord,
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.WORRY_TIME -> WorryTimeScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            worries = uiState.worries,
                                            onSaveWorry = viewModel::saveWorry,
                                            onAnswerWorry = viewModel::answerWorry,
                                            onDeleteWorry = viewModel::deleteWorry,
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.ACTIVATION -> ActivationScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            tasks = uiState.behavioralTasks,
                                            streak = uiState.settings.activationStreak,
                                            onToggleTask = viewModel::toggleTask,
                                            onAddCustomTask = viewModel::addCustomTask,
                                            onDeleteCustomTask = viewModel::deleteCustomTask,
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.GRATITUDE -> GratitudeScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            entries = uiState.gratitudeEntries,
                                            onSaveGratitude = viewModel::saveGratitude,
                                            onDeleteGratitude = viewModel::deleteGratitude,
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.SOS -> SosScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            onOpenBreathing = { navigateTo(SakinaDestination.BREATHING) },
                                            onOpenEmergency = { navigateTo(SakinaDestination.EMERGENCY) },
                                            onOpenSafetyPlan = { navigateTo(SakinaDestination.SAFETY_PLAN) },
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.EMERGENCY -> EmergencyScreen(
                                            strings = strings,
                                            selectedCountryCode = uiState.settings.countryCode,
                                            onSelectCountry = viewModel::setCountryCode,
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.REPORT -> WeeklyReportScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            moods = uiState.moods,
                                            sleepEntries = uiState.sleepEntries,
                                            assessments = uiState.assessments,
                                            insights = uiState.insights,
                                            onBack = ::popBackStack
                                        )

                                        SakinaDestination.ASSESSMENTS -> AssessmentsScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            history = uiState.assessments,
                                            noticeAcknowledged = uiState.settings.assessmentNoticeAcknowledged,
                                            onAcknowledgeNotice = viewModel::acknowledgeAssessmentNotice,
                                            onSaveAssessment = viewModel::saveAssessment,
                                            onOpenEmergency = { navigateTo(SakinaDestination.EMERGENCY) },
                                            onBack = ::popBackStack,
                                            onOpenRead = { sectionId, readId ->
                                                selectedGuideSectionId = sectionId
                                                selectedGuideReadId = readId
                                                navigateTo(
                                                    if (sectionId == "anger") SakinaDestination.ANGER_READER
                                                    else SakinaDestination.STRESS_READER
                                                )
                                            },
                                            onOpenExercise = { key -> destinationForExercise(key)?.let { navigateTo(it) } }
                                        )

                                        SakinaDestination.SAFETY_PLAN -> SafetyPlanScreen(
                                            strings = strings,
                                            warningSigns = uiState.settings.safetyWarningSigns,
                                            whatHelps = uiState.settings.safetyWhatHelps,
                                            contacts = uiState.settings.safetyContacts,
                                            professionals = uiState.settings.safetyProfessionals,
                                            onSave = viewModel::saveSafetyPlan
                                        )

                                        SakinaDestination.ARTICLES -> ArticlesScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            onOpenArticle = { id ->
                                                selectedArticleId = id
                                                navigateTo(SakinaDestination.ARTICLE_READER)
                                            }
                                        )

                                        SakinaDestination.ARTICLE_READER -> ArticleReaderScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            article = ArticlesCatalog.byId(selectedArticleId),
                                            readingScale = uiState.settings.readingScale,
                                            comfortableReading = uiState.settings.comfortableReading,
                                            onOpenExercise = { key -> destinationForExercise(key)?.let { navigateTo(it) } }
                                        )

                                        SakinaDestination.STORIES -> StoriesScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            onOpenStory = { id ->
                                                selectedStoryId = id
                                                navigateTo(SakinaDestination.STORY_READER)
                                            }
                                        )

                                        SakinaDestination.STORY_READER -> StoryReaderScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            story = StoriesCatalog.byId(selectedStoryId)
                                        )

                                        SakinaDestination.ANGER_GUIDE -> GuideSectionScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            section = GuidesCatalog.section("anger"),
                                            onOpenRead = { id ->
                                                selectedGuideSectionId = "anger"
                                                selectedGuideReadId = id
                                                navigateTo(SakinaDestination.ANGER_READER)
                                            },
                                            onOpenExercise = { key ->
                                                destinationForExercise(key)?.let { navigateTo(it) }
                                            }
                                        )

                                        SakinaDestination.ANGER_READER -> GuideReaderScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            read = GuidesCatalog.read(selectedGuideSectionId, selectedGuideReadId),
                                            readingScale = uiState.settings.readingScale,
                                            comfortableReading = uiState.settings.comfortableReading,
                                            onOpenExercise = { key -> destinationForExercise(key)?.let { navigateTo(it) } }
                                        )

                                        SakinaDestination.STRESS_GUIDE -> GuideSectionScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            section = GuidesCatalog.section("stress"),
                                            onOpenRead = { id ->
                                                selectedGuideSectionId = "stress"
                                                selectedGuideReadId = id
                                                navigateTo(SakinaDestination.STRESS_READER)
                                            },
                                            onOpenExercise = { key ->
                                                destinationForExercise(key)?.let { navigateTo(it) }
                                            }
                                        )

                                        SakinaDestination.STRESS_READER -> GuideReaderScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            read = GuidesCatalog.read(selectedGuideSectionId, selectedGuideReadId),
                                            readingScale = uiState.settings.readingScale,
                                            comfortableReading = uiState.settings.comfortableReading,
                                            onOpenExercise = { key -> destinationForExercise(key)?.let { navigateTo(it) } }
                                        )

                                        SakinaDestination.TIMEOUT_PLAN -> TimeOutPlanScreen(
                                            strings = strings,
                                            plan = uiState.timeoutPlan,
                                            onSave = viewModel::saveTimeoutPlan
                                        )

                                        SakinaDestination.ANGER_LOG -> AngerLogScreen(
                                            strings = strings,
                                            entries = uiState.angerLog,
                                            onAdd = viewModel::addAngerLogEntry,
                                            onClear = viewModel::clearAngerLog
                                        )

                                        SakinaDestination.EXERCISE_IMPACT -> ExerciseImpactScreen(
                                            strings = strings
                                        )

                                        SakinaDestination.MEDS_LOG -> {
                                            // Read only while this screen is open, so a dose tap does
                                            // not rebuild the rest of the app.
                                            val medicationDoses by viewModel.medicationDosesFlow
                                                .collectAsStateWithLifecycle(initialValue = emptyList())
                                            MedicationLogScreen(
                                                strings = strings,
                                                medsTimes = uiState.settings.medsReminderTimes,
                                                doses = medicationDoses,
                                                onLogDose = viewModel::logDose
                                            )
                                        }

                                        SakinaDestination.LIBRARY_SEARCH -> LibrarySearchScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            onOpenArticle = { id ->
                                                selectedArticleId = id
                                                navigateTo(SakinaDestination.ARTICLE_READER)
                                            },
                                            onOpenRead = { sectionId, readId ->
                                                selectedGuideSectionId = sectionId
                                                selectedGuideReadId = readId
                                                navigateTo(
                                                    if (sectionId == "anger") SakinaDestination.ANGER_READER
                                                    else SakinaDestination.STRESS_READER
                                                )
                                            }
                                        )

                                        SakinaDestination.SETTINGS -> SettingsScreen(
                                            strings = strings,
                                            settings = uiState.settings,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onSelectTheme = viewModel::setTheme,
                                            onSelectReadingScale = viewModel::setReadingScale,
                                            onToggleComfortableReading = viewModel::setComfortableReading,
                                            onSaveReminders = { reminders ->
                                                viewModel.saveReminders(context, reminders)
                                            },
                                            onSetPin = viewModel::setPin,
                                            onSetBiometric = viewModel::setBiometricEnabled,
                                            onSetBlockScreenshots = viewModel::setBlockScreenshots,
                                            onSetPrivacyNotification = viewModel::setPrivacyNotificationMode,
                                            onExportBackup = viewModel::exportBackupJson,
                                            onExportDoctorReport = {
                                                viewModel.exportDoctorReport(context, uiState.settings.language)
                                            },
                                            onImportBackup = viewModel::importBackupJson,
                                            onWipeAll = {
                                                viewModel.wipeAllData()
                                                backStack = listOf(SakinaDestination.HOME)
                                            },
                                            onBack = ::popBackStack
                                        )
                                    }
                                }
                            }
                        }

                        if (backExitArmed) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 96.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = SakinaRadius.chip
                                    )
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .testTag("back_exit_hint")
                            ) {
                                Text(
                                    strings.pressBackAgain,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (uiState.showLowMoodAlert) {
                            LowMoodCareDialog(
                                strings = strings,
                                onViewHelplines = {
                                    viewModel.dismissLowMoodAlert()
                                    navigateTo(SakinaDestination.EMERGENCY)
                                },
                                onDismiss = viewModel::dismissLowMoodAlert
                            )
                        }

                        if (uiState.isSleepModeVisible) {
                            SleepModeOverlay(
                                strings = strings,
                                remainingSec = uiState.audioState.sleepTimerRemainingSec,
                                selectedTotalMin = uiState.audioState.sleepTimerTotalMin,
                                onSelectMinutes = { min -> SakinaAudioController.startSleepTimer(context, min) },
                                onExit = { viewModel.setSleepModeVisible(false) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Guide exercises point at screens the app already has, or at the two anger tools. */
private fun destinationForExercise(key: String): SakinaDestination? = when (key) {
    "TIMEOUT_PLAN" -> SakinaDestination.TIMEOUT_PLAN
    "ANGER_LOG" -> SakinaDestination.ANGER_LOG
    "BREATHING" -> SakinaDestination.BREATHING
    "PMR" -> SakinaDestination.PMR
    "WORRY_TIME" -> SakinaDestination.WORRY_TIME
    "ACTIVATION" -> SakinaDestination.ACTIVATION
    "GRATITUDE" -> SakinaDestination.GRATITUDE
    "MOOD" -> SakinaDestination.MOOD
    else -> null
}
