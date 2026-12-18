package com.example.ui.screens

import com.example.ui.components.Guides
import com.example.ui.components.GuideTopic
import com.example.ui.components.GuideCard
import com.example.i18n.AppLanguage
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.SakinaStrings
import com.example.ui.components.ExerciseMoodPrompt
import com.example.ui.viewmodel.BreathingPattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import com.example.ui.theme.SakinaRadius

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreathingScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    selectedPattern: BreathingPattern,
    onSelectPattern: (BreathingPattern) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isRunning by remember { mutableStateOf(false) }
    var vibrateEnabled by remember { mutableStateOf(true) }
    var chimeEnabled by remember { mutableStateOf(true) }
    var selectedDurationSec by remember { mutableIntStateOf(120) } // 2 min default; 0 = open
    var sessionRemainingSec by remember { mutableIntStateOf(0) }
    var sessionDone by remember { mutableStateOf(false) }

    var distressBefore by remember { mutableFloatStateOf(5f) }
    var distressAfter by remember { mutableFloatStateOf(3f) }
    var showAfterDistress by remember { mutableStateOf(false) }

    var phaseText by remember(strings) { mutableStateOf(strings.breathReady) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    var targetScale by remember { mutableFloatStateOf(0.78f) }
    var animDurationMs by remember { mutableIntStateOf(200) }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = animDurationMs, easing = EaseInOutSine),
        label = "breath_circle_scale"
    )

    LaunchedEffect(isRunning, selectedPattern, selectedDurationSec) {
        if (!isRunning) {
            phaseText = strings.breathReady
            secondsLeft = 0
            targetScale = 0.78f
            animDurationMs = 200
            return@LaunchedEffect
        }

        sessionDone = false
        sessionRemainingSec = selectedDurationSec

        data class Step(val label: String, val sec: Int, val scale: Float, val freqHz: Double)
        val steps = buildList {
            add(Step(strings.breathIn, selectedPattern.inhaleSec, 1.18f, 528.0))
            if (selectedPattern.hold1Sec > 0) add(Step(strings.breathHold, selectedPattern.hold1Sec, 1.18f, 432.0))
            add(Step(strings.breathOut, selectedPattern.exhaleSec, 0.70f, 396.0))
            if (selectedPattern.hold2Sec > 0) add(Step(strings.breathHold, selectedPattern.hold2Sec, 0.70f, 432.0))
        }

        var idx = 0
        var elapsed = 0
        while (isRunning) {
            val step = steps[idx]
            phaseText = step.label
            animDurationMs = (step.sec * 950).coerceAtLeast(200)
            targetScale = step.scale
            if (vibrateEnabled) performGentleVibration(context)
            if (chimeEnabled) scope.launch(Dispatchers.Default) { playSoftChime(step.freqHz) }

            for (s in step.sec downTo 1) {
                secondsLeft = s
                delay(1000L)
                elapsed++
                if (selectedDurationSec > 0) {
                    sessionRemainingSec = (selectedDurationSec - elapsed).coerceAtLeast(0)
                    if (sessionRemainingSec == 0) {
                        isRunning = false
                        sessionDone = true
                        showAfterDistress = true
                        break
                    }
                }
            }
            if (!isRunning) break
            idx = (idx + 1) % steps.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideCard(topic = GuideTopic.BREATHING, lang = lang)
        ExerciseMoodPrompt(exerciseId = "breathing", strings = strings)

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        BreathingPattern.PATTERN_4_6 to strings.breath46,
                        BreathingPattern.BOX_4_4_4_4 to strings.breathBox,
                        BreathingPattern.PATTERN_4_7_8 to strings.breath478
                    ).forEach { (pattern, label) ->
                        FilterChip(
                            selected = selectedPattern == pattern,
                            onClick = {
                                isRunning = false
                                onSelectPattern(pattern)
                            },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.weight(1f).testTag("breath_pattern_${pattern.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = Guides.breathingGoal(selectedPattern, lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().testTag("breath_pattern_goal")
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(strings.breathDurationLabel, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        120 to strings.breathDur2,
                        300 to strings.breathDur5,
                        600 to strings.breathDur10,
                        0 to strings.breathDurContinuous
                    ).forEach { (sec, label) ->
                        FilterChip(
                            selected = selectedDurationSec == sec,
                            onClick = {
                                if (!isRunning) selectedDurationSec = sec
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag("breath_duration_$sec")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                            contentDescription = if (secondsLeft > 0) "$phaseText $secondsLeft" else phaseText
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(185.dp)
                            .scale(animatedScale)
                            .background(
                                brush = Brush.radialGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                                    )
                                ),
                                shape = CircleShape
                            )
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(phaseText, style = MaterialTheme.typography.titleMedium)
                            if (secondsLeft > 0) {
                                Text(
                                    text = "$secondsLeft",
                                    fontSize = 30.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (isRunning && selectedDurationSec > 0) {
                                val mm = sessionRemainingSec / 60
                                val ss = sessionRemainingSec % 60
                                Text(
                                    text = String.format(java.util.Locale.US, "%02d:%02d", mm, ss),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (sessionDone) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.breathCompletedMsg,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("breath_completed_msg")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = vibrateEnabled,
                        onCheckedChange = { vibrateEnabled = it },
                        modifier = Modifier.testTag("breath_vibrate_checkbox")
                    )
                    Text(strings.vibrateCue, style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = chimeEnabled,
                        onCheckedChange = { chimeEnabled = it },
                        modifier = Modifier.testTag("breath_chime_checkbox")
                    )
                    Text(strings.chimeCue, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("${strings.distressBefore}: ${distressBefore.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = distressBefore,
                    onValueChange = { distressBefore = it },
                    valueRange = 1f..10f,
                    steps = 8,
                    modifier = Modifier.testTag("breath_distress_before")
                )

                if (showAfterDistress) {
                    Text("${strings.distressAfter}: ${distressAfter.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = distressAfter,
                        onValueChange = { distressAfter = it },
                        valueRange = 1f..10f,
                        steps = 8,
                        modifier = Modifier.testTag("breath_distress_after")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (isRunning) {
                            isRunning = false
                            showAfterDistress = true
                        } else {
                            isRunning = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("breath_toggle_btn")
                ) {
                    Text(if (isRunning) strings.stop else strings.start)
                }
            }
        }
    }
}

private fun playSoftChime(freqHz: Double) {
    runCatching {
        val sr = 22050
        val count = (sr * 0.28).toInt()
        val buf = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sr
            val env = sin(PI * (i.toDouble() / count)) * exp(-t * 6.5)
            val s = (sin(2.0 * PI * freqHz * t) * 0.8 + sin(2.0 * PI * (freqHz * 1.5) * t) * 0.2) * env
            buf[i] = (s * 4200.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        val minBuf = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sr)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, buf.size * 2))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        if (track.state == AudioTrack.STATE_INITIALIZED) {
            track.write(buf, 0, buf.size)
            track.play()
            Thread.sleep(320)
        }
        runCatching { track.stop() }
        runCatching { track.release() }
    }
}

private fun performGentleVibration(context: Context) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(45L, 70))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(45L)
            }
        }
    }
}
