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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.AudioMixerState
import com.example.audio.SakinaAudioController
import com.example.audio.SoundCatalog
import com.example.audio.SoundGroup
import com.example.audio.SoundTrackSpec
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings

@Composable
fun SoundsScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    audioState: AudioMixerState,
    onOpenSleepMode: () -> Unit
) {
    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* audio continues regardless; notification shown if granted */ }
    )

    fun toggleWithPermission(trackId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !audioState.isPlaying) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        SakinaAudioController.toggleTrack(context, trackId)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Disclaimer
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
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
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(strings.stopAll)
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

        // Headphone note for Binaural Beats
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(16.dp),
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
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            tracks.forEach { track ->
                val isActive = audioState.activeTracks.containsKey(track.id)
                val vol = audioState.activeTracks[track.id] ?: 0.45f
                Surface(
                    shape = RoundedCornerShape(16.dp),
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
                                Spacer(modifier = Modifier.padding(horizontal = 3.dp))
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
