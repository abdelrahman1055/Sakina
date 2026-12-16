package com.example.ui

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SakinaAudioController
import com.example.ui.screens.ActivationScreen
import com.example.ui.screens.AssessmentsScreen
import com.example.ui.screens.BreathingScreen
import com.example.ui.screens.CbtScreen
import com.example.ui.screens.EmergencyScreen
import com.example.ui.screens.GratitudeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.LowMoodCareDialog
import com.example.ui.screens.MoodScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepModeOverlay
import com.example.ui.screens.SleepScreen
import com.example.ui.screens.SosScreen
import com.example.ui.screens.SoundsScreen
import com.example.ui.screens.SplashDisclaimerScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.WeeklyReportScreen
import com.example.ui.screens.WorryTimeScreen
import com.example.ui.theme.SakinaTheme
import com.example.ui.viewmodel.SakinaDestination
import com.example.ui.viewmodel.SakinaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SakinaApp(
    viewModel: SakinaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var currentDestination by remember { mutableStateOf(SakinaDestination.HOME) }

    val strings = uiState.strings

    // Keeps the playback engine and its notification in the user's chosen language.
    LaunchedEffect(uiState.settings.language) {
        SakinaAudioController.attach(context)
        SakinaAudioController.setLanguageCode(uiState.settings.language.code)
    }

    CompositionLocalProvider(LocalLayoutDirection provides uiState.settings.language.layoutDirection) {
        SakinaTheme(themeMode = uiState.settings.themeMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when {
                    !uiState.isReady -> {
                        Box(modifier = Modifier.fillMaxSize())
                    }

                    !uiState.settings.disclaimerAccepted -> {
                        SplashDisclaimerScreen(
                            strings = strings,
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
                            SakinaDestination.TOOLS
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
                            SakinaDestination.SOS -> strings.sosTitle
                            SakinaDestination.EMERGENCY -> strings.emergencyTitle
                            SakinaDestination.REPORT -> strings.reportTitle
                            SakinaDestination.ASSESSMENTS -> strings.assessmentsTitle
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
                                                onClick = { currentDestination = SakinaDestination.HOME },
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
                                                onClick = { currentDestination = SakinaDestination.SOS },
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
                                                onClick = { currentDestination = SakinaDestination.SETTINGS },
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
                                        Triple(SakinaDestination.TOOLS, Icons.Rounded.SelfImprovement, strings.navTools)
                                    )
                                    navItems.forEach { (dest, icon, label) ->
                                        NavigationBarItem(
                                            selected = currentDestination == dest,
                                            onClick = { currentDestination = dest },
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
                                            onNavigate = { currentDestination = it },
                                            onOpenSleepMode = { viewModel.setSleepModeVisible(true) },
                                            onRecommendationClick = { target ->
                                                viewModel.handleRecommendationAction(context, target) { dest ->
                                                    currentDestination = dest
                                                }
                                            }
                                        )

                                        SakinaDestination.MOOD -> MoodScreen(
                                            strings = strings,
                                            moods = uiState.moods,
                                            onSaveMood = viewModel::saveMood
                                        )

                                        SakinaDestination.SLEEP -> SleepScreen(
                                            strings = strings,
                                            sleepEntries = uiState.sleepEntries,
                                            onSaveSleep = viewModel::saveSleep,
                                            onOpenSleepMode = { viewModel.setSleepModeVisible(true) }
                                        )

                                        SakinaDestination.SOUNDS -> SoundsScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            audioState = uiState.audioState,
                                            onOpenSleepMode = { viewModel.setSleepModeVisible(true) }
                                        )

                                        SakinaDestination.TOOLS -> ToolsHubScreen(
                                            strings = strings,
                                            onNavigate = { currentDestination = it }
                                        )

                                        SakinaDestination.BREATHING -> BreathingScreen(
                                            strings = strings,
                                            selectedPattern = uiState.selectedBreathingPattern,
                                            onSelectPattern = viewModel::selectBreathingPattern,
                                            onBack = { currentDestination = SakinaDestination.TOOLS }
                                        )

                                        SakinaDestination.CBT -> CbtScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            records = uiState.cbtRecords,
                                            onSaveRecord = viewModel::saveCbtRecord,
                                            onBack = { currentDestination = SakinaDestination.TOOLS }
                                        )

                                        SakinaDestination.WORRY_TIME -> WorryTimeScreen(
                                            strings = strings,
                                            worries = uiState.worries,
                                            onSaveWorry = viewModel::saveWorry,
                                            onBack = { currentDestination = SakinaDestination.TOOLS }
                                        )

                                        SakinaDestination.ACTIVATION -> ActivationScreen(
                                            strings = strings,
                                            tasks = uiState.behavioralTasks,
                                            streak = uiState.settings.activationStreak,
                                            onToggleTask = viewModel::toggleTask,
                                            onAddCustomTask = viewModel::addCustomTask,
                                            onBack = { currentDestination = SakinaDestination.TOOLS }
                                        )

                                        SakinaDestination.GRATITUDE -> GratitudeScreen(
                                            strings = strings,
                                            entries = uiState.gratitudeEntries,
                                            onSaveGratitude = viewModel::saveGratitude,
                                            onBack = { currentDestination = SakinaDestination.TOOLS }
                                        )

                                        SakinaDestination.SOS -> SosScreen(
                                            strings = strings,
                                            onOpenBreathing = { currentDestination = SakinaDestination.BREATHING },
                                            onOpenEmergency = { currentDestination = SakinaDestination.EMERGENCY },
                                            onBack = { currentDestination = SakinaDestination.HOME }
                                        )

                                        SakinaDestination.EMERGENCY -> EmergencyScreen(
                                            strings = strings,
                                            selectedCountryCode = uiState.settings.countryCode,
                                            onSelectCountry = viewModel::setCountryCode,
                                            onBack = { currentDestination = SakinaDestination.TOOLS }
                                        )

                                        SakinaDestination.REPORT -> WeeklyReportScreen(
                                            strings = strings,
                                            summary = uiState.weeklySummary,
                                            onBack = { currentDestination = SakinaDestination.TOOLS }
                                        )

                                        SakinaDestination.ASSESSMENTS -> AssessmentsScreen(
                                            strings = strings,
                                            lang = uiState.settings.language,
                                            history = uiState.assessments,
                                            onSaveAssessment = viewModel::saveAssessment,
                                            onOpenEmergency = { currentDestination = SakinaDestination.EMERGENCY },
                                            onBack = { currentDestination = SakinaDestination.TOOLS }
                                        )

                                        SakinaDestination.SETTINGS -> SettingsScreen(
                                            strings = strings,
                                            settings = uiState.settings,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onSelectTheme = viewModel::setTheme,
                                            onSaveReminders = { bOn, bT, mOn, mT, mdOn, mdT ->
                                                viewModel.saveReminders(context, bOn, bT, mOn, mT, mdOn, mdT)
                                            },
                                            onSetPin = viewModel::setPin,
                                            onSetBiometric = viewModel::setBiometricEnabled,
                                            onExportBackup = viewModel::exportBackupJson,
                                            onImportBackup = viewModel::importBackupJson,
                                            onWipeAll = {
                                                viewModel.wipeAllData()
                                                currentDestination = SakinaDestination.HOME
                                            },
                                            onBack = { currentDestination = SakinaDestination.HOME }
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.showLowMoodAlert) {
                            LowMoodCareDialog(
                                strings = strings,
                                onViewHelplines = {
                                    viewModel.dismissLowMoodAlert()
                                    currentDestination = SakinaDestination.EMERGENCY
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
