package com.example.ui.screens

import android.Manifest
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import com.example.audio.AudioMixerState
import com.example.audio.GuidedPlayer
import com.example.audio.GuidedSessions
import com.example.audio.SakinaAudioController
import com.example.audio.SoundCatalog
import com.example.audio.SoundGroup
import com.example.audio.SoundTrackSpec
import com.example.data.SoundPreset
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.ExerciseMoodPrompt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.theme.SakinaRadius

@Composable
fun SoundsScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    audioState: AudioMixerState,
    soundPresets: List<SoundPreset> = emptyList(),
    onSavePreset: (name: String, tracks: Map<String, Float>) -> Unit = { _, _ -> },
    onDeletePreset: (Long) -> Unit = {},
    onOpenSleepMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSaveDialog by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }
    val guidedState by GuidedPlayer.state.collectAsState()
    var guidedTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(guidedState.sessionId, guidedState.isPlaying) {
        while (guidedState.sessionId != null && guidedState.isPlaying) {
            guidedTick += 1
            delay(500)
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* audio keeps working either way */ }
    )

    fun toggleWithPermission(trackId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !audioState.isPlaying) {
            runCatching { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
        SakinaAudioController.toggleTrack(context, trackId)
    }

    fun playTestTone() {
        SakinaAudioController.toggleTrack(context, "freq_432", 0.6f)
        scope.launch {
            delay(4000)
            if (SakinaAudioController.state.value.activeTracks.containsKey("freq_432")) {
                SakinaAudioController.toggleTrack(context, "freq_432")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ExerciseMoodPrompt(exerciseId = "sounds", strings = strings)
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.guidedTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = if (GuidedSessions.AUDIO_READY) strings.guidedSubtitle else strings.guidedComingSoon,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GuidedSessions.all.forEach { session ->
                    val isThis = guidedState.sessionId == session.id
                    val posMs = if (isThis) {
                        remember(guidedTick, guidedState.isPlaying) { GuidedPlayer.positionMs() }
                    } else {
                        0
                    }
                    val durMs = guidedState.durationMs.coerceAtLeast(1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                GuidedSessions.title(session, lang),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                GuidedSessions.note(session, lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isThis) {
                                LinearProgressIndicator(
                                    progress = { posMs.toFloat() / durMs.toFloat() },
                                    modifier = Modifier.fillMaxWidth().height(4.dp)
                                )
                            }
                        }
                        if (GuidedSessions.AUDIO_READY) {
                            FilledTonalButton(
                                onClick = { GuidedPlayer.toggle(context, session) },
                                modifier = Modifier.testTag("guided_${session.id}")
                            ) {
                                Text(
                                    if (isThis && guidedState.isPlaying) strings.pause else strings.play,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Text(
                                strings.guidedSoonChip,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.testTag("guided_coming_${session.id}")
                            )
                        }
                    }
                }
                if (guidedState.sessionId != null) {
                    TextButton(
                        onClick = { GuidedPlayer.stop() },
                        modifier = Modifier.testTag("guided_stop_btn")
                    ) {
                        Text(strings.stop)
                    }
                }
            }
        }

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.soundMixerTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = strings.soundDisclaimer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("sounds_disclaimer_text")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenSleepMode,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sounds_sleep_mode_btn")
                    ) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.sleepMode, maxLines = 1)
                    }
                    Button(
                        onClick = { SakinaAudioController.stopAll(context) },
                        enabled = audioState.isPlaying,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier.height(48.dp).testTag("sounds_stop_all_btn")
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = strings.stopAll)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.stopAll)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = { playTestTone() },
                        modifier = Modifier.height(48.dp).testTag("sounds_test_btn")
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.audioTest, maxLines = 1)
                    }
                    Text(
                        text = if (audioState.isPlaying && audioState.engineSampleRate > 0) {
                            "${audioState.engineSampleRate / 1000} kHz"
                        } else {
                            "—"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("sounds_engine_status")
                    )
                }

                Text(
                    text = strings.audioBackgroundHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Saved Custom Sound Mix Presets
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.savedPresetsTitle, style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        enabled = audioState.activeTracks.isNotEmpty(),
                        modifier = Modifier.height(48.dp).testTag("sounds_save_preset_btn")
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.savePresetBtn, maxLines = 1)
                    }
                }
                if (soundPresets.isEmpty()) {
                    Text(
                        text = strings.noPresetsYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    soundPresets.forEach { preset ->
                        Surface(
                            shape = SakinaRadius.innerCard,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().testTag("sound_preset_${preset.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(preset.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilledTonalButton(
                                        onClick = { SakinaAudioController.applyEncodedMix(context, preset.tracksEncoded) },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = strings.play)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.play)
                                    }
                                    IconButton(onClick = { onDeletePreset(preset.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val lastError = audioState.lastError
        if (lastError != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = SakinaRadius.innerCard,
                modifier = Modifier.fillMaxWidth().testTag("sounds_error_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.audioErrorTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = lastError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    IconButton(
                        onClick = { SakinaAudioController.clearError() },
                        modifier = Modifier.testTag("sounds_error_dismiss")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        SoundGroupCard(
            title = strings.groupNature,
            tracks = SoundCatalog.tracks.filter { it.group == SoundGroup.NATURE_AND_NOISE },
            lang = lang,
            strings = strings,
            audioState = audioState,
            onToggle = ::toggleWithPermission,
            onVolumeChange = SakinaAudioController::setTrackVolume
        )

        SoundGroupCard(
            title = strings.groupFreq,
            tracks = SoundCatalog.tracks.filter { it.group == SoundGroup.PURE_FREQUENCY },
            lang = lang,
            strings = strings,
            audioState = audioState,
            onToggle = ::toggleWithPermission,
            onVolumeChange = SakinaAudioController::setTrackVolume
        )

        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            shape = SakinaRadius.innerCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Headphones, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text(strings.headphoneHint, style = MaterialTheme.typography.bodyMedium)
            }
        }

        SoundGroupCard(
            title = strings.groupBinaural,
            tracks = SoundCatalog.tracks.filter { it.group == SoundGroup.BINAURAL_BEAT },
            lang = lang,
            strings = strings,
            audioState = audioState,
            onToggle = ::toggleWithPermission,
            onVolumeChange = SakinaAudioController::setTrackVolume
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(strings.savePresetBtn) },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    label = { Text(strings.presetNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sound_preset_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (presetName.isNotBlank() && audioState.activeTracks.isNotEmpty()) {
                            onSavePreset(presetName, audioState.activeTracks)
                            presetName = ""
                            showSaveDialog = false
                        }
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun SoundGroupCard(
    title: String,
    tracks: List<SoundTrackSpec>,
    lang: AppLanguage,
    strings: SakinaStrings,
    audioState: AudioMixerState,
    onToggle: (String) -> Unit,
    onVolumeChange: (String, Float) -> Unit
) {
    Card(
        shape = SakinaRadius.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            tracks.forEach { track ->
                val isActive = audioState.activeTracks.containsKey(track.id)
                val vol = audioState.activeTracks[track.id] ?: 0.45f
                Surface(
                    shape = SakinaRadius.innerCard,
                    color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = track.localizedLabel(lang),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onToggle(track.id) },
                                modifier = Modifier.height(48.dp).testTag("sound_toggle_${track.id}")
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isActive) strings.pause else strings.play
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isActive) strings.pause else strings.play)
                            }
                        }
                        if (isActive) {
                            Slider(
                                value = vol,
                                onValueChange = { onVolumeChange(track.id, it) },
                                valueRange = 0.02f..1.0f,
                                modifier = Modifier.testTag("sound_slider_${track.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}
