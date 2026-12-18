package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.sleep.HealthConnectSleep
import com.example.sleep.HealthSleepImporter
import com.example.sleep.SleepAudioController
import com.example.sleep.SleepAudioStore
import com.example.sleep.SleepAudioSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.theme.SakinaRadius

/**
 * Microphone sleep tracker card: measures how loud the room is and turns that into
 * sleep and wake periods. No audio is ever recorded.
 */
@Composable
fun MicSleepCard(strings: SakinaStrings, lang: AppLanguage) {
    val context = LocalContext.current
    val micState by SleepAudioController.state.collectAsState()
    var showExplanation by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var summary by remember { mutableStateOf<SleepAudioSummary?>(null) }
    var elapsedMinutes by remember { mutableIntStateOf(0) }

    LaunchedEffect(micState.isRunning, micState.startedAt) {
        summary = withContext(Dispatchers.IO) { SleepAudioStore.latestSummary(context) }
        while (micState.isRunning) {
            elapsedMinutes = ((System.currentTimeMillis() - micState.startedAt) / 60_000L).toInt()
                .coerceAtLeast(0)
            delay(30_000L)
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                runCatching { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            }
            SleepAudioController.start(context, lang.code)
            notice = strings.micSleepStartedNotice
        } else {
            notice = strings.micSleepPermissionDenied
        }
    }

    fun requestAndStart() {
        notice = null
        val already = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (already) {
            SleepAudioController.start(context, lang.code)
            notice = strings.micSleepStartedNotice
        } else {
            showExplanation = true
        }
    }

    if (showExplanation) {
        AlertDialog(
            onDismissRequest = { showExplanation = false },
            title = { Text(strings.micSleepPermissionTitle) },
            text = { Text(strings.micSleepPermissionBody) },
            confirmButton = {
                TextButton(onClick = {
                    showExplanation = false
                    runCatching { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                }) { Text(strings.micSleepPermissionAllow) }
            },
            dismissButton = {
                TextButton(onClick = { showExplanation = false }) { Text(strings.cancel) }
            }
        )
    }

    Card(
        shape = SakinaRadius.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(strings.micSleepTitle, style = MaterialTheme.typography.titleLarge)
            }
            Text(
                strings.micSleepSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                strings.micSleepPrivacyNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            if (micState.isRunning) {
                Text(
                    "${strings.micSleepRunningLabel} • ${elapsedMinutes} ${strings.minutesUnit}",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(
                    onClick = {
                        SleepAudioController.stop(context)
                        notice = strings.micSleepStoppedNotice
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("mic_sleep_stop")
                ) {
                    Text(strings.micSleepStopBtn)
                }
            } else {
                Button(
                    onClick = { requestAndStart() },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("mic_sleep_start")
                ) {
                    Text(strings.micSleepStartBtn)
                }
            }

            summary?.let { last ->
                Spacer(modifier = Modifier.height(2.dp))
                Text(strings.micSleepLastNight, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${last.measuredHours} ${strings.hoursUnit} • " +
                        "${strings.micSleepAwakeningsLabel}: ${last.awakenings} • " +
                        "${strings.sleepQuality}: ${last.quality}/5",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            notice?.let {
                Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }

            Text(
                strings.micSleepBatteryNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Health Connect card: imports the nights his watch already recorded. */
@Composable
fun HealthConnectSleepCard(strings: SakinaStrings) {
    if (!HealthConnectSleep.isSupported()) {
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.healthConnectTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    strings.healthConnectUnsupported,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }
    HealthConnectSleepCardBody(strings)
}

@Composable
private fun HealthConnectSleepCardBody(strings: SakinaStrings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var availability by remember { mutableStateOf(HealthConnectSleep.availability(context)) }
    var granted by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = HealthConnectSleep.permissionContract()
    ) { result ->
        granted = result.containsAll(HealthConnectSleep.permissions)
        message = if (granted) strings.healthConnectGrantedNotice else strings.healthConnectPermissionDenied
    }

    LaunchedEffect(availability) {
        if (availability == HealthConnectSleep.Availability.AVAILABLE) {
            granted = HealthConnectSleep.hasPermission(context)
        }
    }

    Card(
        shape = SakinaRadius.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WatchLater, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(strings.healthConnectTitle, style = MaterialTheme.typography.titleLarge)
            }
            Text(
                strings.healthConnectSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when (availability) {
                HealthConnectSleep.Availability.UNSUPPORTED -> Text(
                    strings.healthConnectUnsupported,
                    style = MaterialTheme.typography.bodyMedium
                )

                HealthConnectSleep.Availability.NOT_INSTALLED -> Text(
                    strings.healthConnectNotInstalled,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HealthConnectSleep.Availability.NEEDS_UPDATE -> Text(
                    strings.healthConnectNeedsUpdate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HealthConnectSleep.Availability.AVAILABLE -> {
                    if (!granted) {
                        FilledTonalButton(
                            onClick = {
                                availability = HealthConnectSleep.availability(context)
                                runCatching {
                                    permissionLauncher.launch(HealthConnectSleep.permissions)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("health_connect_grant")
                        ) {
                            Text(strings.healthConnectAllowBtn)
                        }
                    } else {
                        Button(
                            enabled = !busy,
                            onClick = {
                                scope.launch {
                                    busy = true
                                    val result = HealthSleepImporter.import(context)
                                    busy = false
                                    message = when {
                                        result.failed -> strings.healthConnectImportFailed
                                        result.added > 0 -> strings.healthConnectImportedTemplate.replace(
                                            "%d",
                                            result.added.toString()
                                        )
                                        else -> strings.healthConnectNothingNew
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("health_connect_import")
                        ) {
                            if (busy) {
                                CircularProgressIndicator(modifier = Modifier.height(20.dp))
                            } else {
                                Text(strings.healthConnectImportBtn)
                            }
                        }
                    }
                }
            }

            Text(
                strings.healthConnectWatchNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            message?.let {
                Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
