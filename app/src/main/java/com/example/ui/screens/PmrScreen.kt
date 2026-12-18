package com.example.ui.screens

import com.example.ui.components.GuideTopic
import com.example.ui.components.GuideCard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.size
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.ExerciseMoodPrompt
import kotlinx.coroutines.delay
import com.example.ui.theme.SakinaRadius

private data class PmrMuscleGroup(
    val titleAr: String,
    val titleEn: String,
    val cueAr: String,
    val cueEn: String
)

private val pmrGroups = listOf(
    PmrMuscleGroup("اليدين والساعدين", "Hands & Forearms", "اقبض إيديك بالراحة 5 ثواني", "Make gentle fists for 5s"),
    PmrMuscleGroup("الكتفين", "Shoulders", "ارفع كتافك ناحية ودنك بالراحة", "Lift shoulders toward ears gently"),
    PmrMuscleGroup("الوجه والفك", "Face & Jaw", "ضم جفونك وفكك بخفة", "Squeeze eyes and jaw softly"),
    PmrMuscleGroup("الصدر والظهر", "Chest & Upper Back", "اسحب لوحي الكتف لورا براحة", "Draw shoulder blades back lightly"),
    PmrMuscleGroup("البطن", "Stomach", "شد عضلات البطن خفيف", "Gently tighten core muscles"),
    PmrMuscleGroup("الساقين والفخذين", "Thighs & Calves", "شد عضلات الرجلين بالراحة", "Tighten leg muscles softly"),
    PmrMuscleGroup("القدمين", "Feet & Toes", "اثني صوابع رجلك لتحت بالراحة", "Curl toes down gently")
)

@Composable
fun PmrScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val isAr = lang == AppLanguage.AR

    var isRunning by remember { mutableStateOf(false) }
    var groupIdx by remember { mutableIntStateOf(0) }
    var isTensePhase by remember { mutableStateOf(true) }
    var secondsLeft by remember { mutableIntStateOf(5) }
    var completed by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        completed = false
        for (i in 0 until pmrGroups.size) {
            groupIdx = i
            isTensePhase = true
            vibrateSoft(context)
            for (s in 5 downTo 1) {
                secondsLeft = s
                delay(1000L)
            }
            isTensePhase = false
            vibrateSoft(context)
            for (s in 10 downTo 1) {
                secondsLeft = s
                delay(1000L)
            }
        }
        isRunning = false
        completed = true
    }

    val current = pmrGroups[groupIdx.coerceIn(0, pmrGroups.lastIndex)]
    val progress = if (!isRunning && !completed) 0f else (groupIdx + 1).toFloat() / pmrGroups.size.toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideCard(topic = GuideTopic.PMR, lang = lang)
        ExerciseMoodPrompt(exerciseId = "pmr", strings = strings)

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(strings.pmrTitle, style = MaterialTheme.typography.titleLarge)
                Text(strings.pmrSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                )

                Surface(
                    shape = SakinaRadius.innerCard,
                    color = if (isRunning && !isTensePhase) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (completed) {
                            Text(strings.pmrDone, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                        } else {
                            Text(
                                text = "${groupIdx + 1} / ${pmrGroups.size} — ${if (isAr) current.titleAr else current.titleEn}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (!isRunning) {
                                    if (isAr) current.cueAr else current.cueEn
                                } else if (isTensePhase) {
                                    "${strings.pmrTenseLabel}: ${if (isAr) current.cueAr else current.cueEn}"
                                } else {
                                    strings.pmrReleaseLabel
                                },
                                style = MaterialTheme.typography.bodyLarge
                            )
                            if (isRunning) {
                                Text(
                                    text = "$secondsLeft",
                                    fontSize = 36.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isRunning) {
                            isRunning = false
                            groupIdx = 0
                        } else {
                            groupIdx = 0
                            isRunning = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("pmr_toggle_btn")
                ) {
                    Text(if (isRunning) strings.pmrStop else strings.pmrStart)
                }
            }
        }

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pmrGroups.forEachIndexed { idx, g ->
                    val isCurrent = isRunning && idx == groupIdx
                    val isDone = completed || (isRunning && idx < groupIdx)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${idx + 1}. ${if (isAr) g.titleAr else g.titleEn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                isDone -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                        } else if (isCurrent) {
                            Text(
                                text = if (isAr) "دلوقتي" else "now",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun vibrateSoft(context: Context) {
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
                vibrator.vibrate(VibrationEffect.createOneShot(40L, 65))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(40L)
            }
        }
    }
}
