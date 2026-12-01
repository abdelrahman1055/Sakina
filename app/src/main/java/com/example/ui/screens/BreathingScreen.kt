package com.example.ui.screens

import android.content.Context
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.SakinaStrings
import com.example.ui.viewmodel.BreathingPattern
import kotlinx.coroutines.delay

@Composable
fun BreathingScreen(
    strings: SakinaStrings,
    selectedPattern: BreathingPattern,
    onSelectPattern: (BreathingPattern) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var isRunning by remember { mutableStateOf(false) }
    var vibrateEnabled by remember { mutableStateOf(true) }
    var phaseText by remember(strings) { mutableStateOf(strings.breathReady) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    var targetScale by remember { mutableFloatStateOf(0.75f) }
    var animDurationMs by remember { mutableIntStateOf(600) }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = animDurationMs, easing = EaseInOutSine),
        label = "breath_circle_scale"
    )

    LaunchedEffect(isRunning, selectedPattern) {
        if (!isRunning) {
            phaseText = strings.breathReady
            secondsLeft = 0
            targetScale = 0.78f
            animDurationMs = 600
            return@LaunchedEffect
        }

        data class Step(val label: String, val sec: Int, val scale: Float)
        val steps = buildList {
            add(Step(strings.breathIn, selectedPattern.inhaleSec, 1.18f))
            if (selectedPattern.hold1Sec > 0) add(Step(strings.breathHold, selectedPattern.hold1Sec, 1.18f))
            add(Step(strings.breathOut, selectedPattern.exhaleSec, 0.70f))
            if (selectedPattern.hold2Sec > 0) add(Step(strings.breathHold, selectedPattern.hold2Sec, 0.70f))
        }

        var idx = 0
        while (isRunning) {
            val step = steps[idx]
            phaseText = step.label
            animDurationMs = (step.sec * 950).coerceAtLeast(400)
            targetScale = step.scale
            if (vibrateEnabled) performGentleVibration(context)

            for (s in step.sec downTo 1) {
                secondsLeft = s
                delay(1000L)
            }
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
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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

                Spacer(modifier = Modifier.height(34.dp))

                Box(
                    modifier = Modifier.size(230.dp),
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
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Checkbox(
                        checked = vibrateEnabled,
                        onCheckedChange = { vibrateEnabled = it },
                        modifier = Modifier.testTag("breath_vibrate_checkbox")
                    )
                    Text(strings.vibrateCue, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { isRunning = !isRunning },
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
