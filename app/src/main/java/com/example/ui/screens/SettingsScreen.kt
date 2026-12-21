package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.BackupPreview
import com.example.data.ReminderSettings
import com.example.data.SakinaRepository
import com.example.data.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.security.SakinaSecurity
import com.example.ui.theme.SakinaThemeMode
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.theme.SakinaRadius

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    strings: SakinaStrings,
    settings: UserSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (SakinaThemeMode) -> Unit,
    onSelectReadingScale: (Float) -> Unit = {},
    onToggleComfortableReading: (Boolean) -> Unit = {},
    onSaveReminders: (ReminderSettings) -> Unit,
    onSetPin: (String?) -> Unit,
    onSetBiometric: (Boolean) -> Unit,
    onSetBlockScreenshots: (Boolean) -> Unit,
    onSetPrivacyNotification: (Boolean) -> Unit,
    onExportBackup: suspend (password: String?) -> String,
    onExportDoctorReport: () -> Unit = {},
    onImportBackup: (rawContent: String, password: String?, replaceExisting: Boolean, (Boolean) -> Unit) -> Unit,
    onWipeAll: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bedEnabled by remember(settings) { mutableStateOf(settings.bedtimeReminderEnabled) }
    var bedTime by remember(settings) { mutableStateOf(settings.bedtimeReminderTime) }
    var moodEnabled by remember(settings) { mutableStateOf(settings.moodReminderEnabled) }
    var moodTime by remember(settings) { mutableStateOf(settings.moodReminderTime) }
    var medsEnabled by remember(settings) { mutableStateOf(settings.medsReminderEnabled) }
    var medsTime by remember(settings) { mutableStateOf(settings.medsReminderTime) }
    var breathingEnabled by remember(settings) { mutableStateOf(settings.breathingReminderEnabled) }
    var breathingTime by remember(settings) { mutableStateOf(settings.breathingReminderTime) }
    var activationEnabled by remember(settings) { mutableStateOf(settings.activationReminderEnabled) }
    var activationTime by remember(settings) { mutableStateOf(settings.activationReminderTime) }
    var gratitudeEnabled by remember(settings) { mutableStateOf(settings.gratitudeReminderEnabled) }
    var gratitudeTime by remember(settings) { mutableStateOf(settings.gratitudeReminderTime) }
    var medsTimes by remember(settings) { mutableStateOf(settings.medsReminderTimes) }

    var pinInput by remember { mutableStateOf("") }
    var showWipeDialog by remember { mutableStateOf(false) }

    // Backup export password dialog
    var showExportDialog by remember { mutableStateOf(false) }
    var exportPassword by remember { mutableStateOf("") }

    // Backup import dialogs
    var pendingImportRaw by remember { mutableStateOf<String?>(null) }
    var importPasswordNeeded by remember { mutableStateOf(false) }
    var importPassword by remember { mutableStateOf("") }
    var importPreview by remember { mutableStateOf<BackupPreview?>(null) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* handled silently; reminder still stored */ }
    )

    fun shareBackupText(content: String) {
        runCatching {
            val dir = File(context.cacheDir, "backups").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(Date())
            val file = File(dir, "sakina-backup-$stamp.json")
            file.writeText(content)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(share, strings.exportBackup))
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()?.let { raw ->
                    if (SakinaSecurity.isEncryptedBackupEnvelope(raw)) {
                        pendingImportRaw = raw
                        importPasswordNeeded = true
                        importPassword = ""
                        importPreview = null
                    } else {
                        val preview = SakinaRepository.previewPlainBackup(raw)
                        if (preview != null) {
                            pendingImportRaw = raw
                            importPasswordNeeded = false
                            importPreview = preview
                        } else {
                            Toast.makeText(context, strings.backupInvalidMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    )

    fun pickTime(current: String, onPicked: (String) -> Unit) {
        val parts = current.split(":").mapNotNull { it.toIntOrNull() }
        TimePickerDialog(context, { _, h, m ->
            onPicked(String.format(Locale.US, "%02d:%02d", h, m))
        }, parts.getOrElse(0) { 22 }, parts.getOrElse(1) { 0 }, true).show()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Language & Theme
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.settingsTitle, style = MaterialTheme.typography.titleLarge)

                Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = settings.language == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.displayName) },
                            modifier = Modifier.testTag("settings_lang_${lang.code}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.themeLabel, style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        SakinaThemeMode.CALM_LIGHT to strings.themeLight,
                        SakinaThemeMode.MIDNIGHT_BLUE to strings.themeMidnight,
                        SakinaThemeMode.AMOLED_BLACK to strings.themeAmoled,
                        SakinaThemeMode.WARM_NIGHT to strings.themeWarm,
                        SakinaThemeMode.TWILIGHT_PURPLE to strings.themeTwilight
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("settings_theme_${mode.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.readingTitle, style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        1f to strings.readingFontNormal,
                        1.15f to strings.readingFontLarge,
                        1.3f to strings.readingFontHuge
                    ).forEach { (scale, label) ->
                        FilterChip(
                            selected = kotlin.math.abs(settings.readingScale - scale) < 0.01f,
                            onClick = { onSelectReadingScale(scale) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("settings_reading_scale_${scale}")
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.readingComfortLabel, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            strings.readingComfortHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.comfortableReading,
                        onCheckedChange = onToggleComfortableReading,
                        modifier = Modifier.testTag("settings_reading_comfort")
                    )
                }
            }
        }

        // Gentle Reminders (4 categories)
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.remindersTitle, style = MaterialTheme.typography.titleLarge)
                Text(strings.remindersSub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                ReminderRow(
                    label = strings.remBedtime,
                    enabled = bedEnabled,
                    time = bedTime,
                    onToggle = { bedEnabled = it },
                    onPickTime = { pickTime(bedTime) { bedTime = it } }
                )
                ReminderRow(
                    label = strings.remMood,
                    enabled = moodEnabled,
                    time = moodTime,
                    onToggle = { moodEnabled = it },
                    onPickTime = { pickTime(moodTime) { moodTime = it } }
                )
                ReminderRow(
                    label = strings.remBreathing,
                    enabled = breathingEnabled,
                    time = breathingTime,
                    onToggle = { breathingEnabled = it },
                    onPickTime = { pickTime(breathingTime) { breathingTime = it } }
                )
                ReminderRow(
                    label = strings.remActivation,
                    enabled = activationEnabled,
                    time = activationTime,
                    onToggle = { activationEnabled = it },
                    onPickTime = { pickTime(activationTime) { activationTime = it } }
                )
                ReminderRow(
                    label = strings.remGratitude,
                    enabled = gratitudeEnabled,
                    time = gratitudeTime,
                    onToggle = { gratitudeEnabled = it },
                    onPickTime = { pickTime(gratitudeTime) { gratitudeTime = it } }
                )

                // Medication can be more than one time a day
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Switch(checked = medsEnabled, onCheckedChange = { medsEnabled = it })
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(strings.remMeds, style = MaterialTheme.typography.bodyMedium)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    medsTimes.forEachIndexed { index, time ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = {
                                    pickTime(time) { picked ->
                                        val updated = medsTimes.toMutableList()
                                        if (index < updated.size) updated[index] = picked
                                        medsTimes = updated.distinct()
                                    }
                                },
                                modifier = Modifier.height(44.dp).testTag("meds_time_$index")
                            ) {
                                Text(time)
                            }
                            if (medsTimes.size > 1) {
                                TextButton(
                                    onClick = {
                                        medsTimes = medsTimes.filterIndexed { i, _ -> i != index }
                                    },
                                    modifier = Modifier.testTag("meds_time_remove_$index")
                                ) {
                                    Text(strings.delete)
                                }
                            }
                        }
                    }
                    if (medsTimes.size < 4) {
                        TextButton(
                            onClick = {
                                pickTime(medsTimes.lastOrNull() ?: "09:00") { picked ->
                                    medsTimes = (medsTimes + picked).distinct().sorted()
                                }
                            },
                            modifier = Modifier.testTag("meds_add_time")
                        ) {
                            Text(strings.reminderAddTime)
                        }
                    }
                }

                FilledTonalButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            (bedEnabled || moodEnabled || medsEnabled || breathingEnabled ||
                                activationEnabled || gratitudeEnabled)
                        ) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onSaveReminders(
                            ReminderSettings(
                                bedEnabled = bedEnabled,
                                bedTime = bedTime,
                                moodEnabled = moodEnabled,
                                moodTime = moodTime,
                                medsEnabled = medsEnabled,
                                medsTimes = medsTimes,
                                breathingEnabled = breathingEnabled,
                                breathingTime = breathingTime,
                                activationEnabled = activationEnabled,
                                activationTime = activationTime,
                                gratitudeEnabled = gratitudeEnabled,
                                gratitudeTime = gratitudeTime
                            )
                        )
                        Toast.makeText(context, strings.savedGently, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_reminders_btn")
                ) {
                    Text(strings.saveReminders)
                }
            }
        }

        // Privacy, PIN, Biometrics, Screenshots, Notifs, Encrypted Backup & Delete
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.privacyTitle, style = MaterialTheme.typography.titleLarge)
                Text(strings.privacySub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text(strings.setPinLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_pin_input")
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (pinInput.length >= 4) {
                                onSetPin(pinInput)
                                pinInput = ""
                                Toast.makeText(context, strings.savedGently, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("settings_set_pin_btn")
                    ) {
                        Text(strings.setPinBtn, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onSetPin(null)
                            Toast.makeText(context, strings.savedGently, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("settings_clear_pin_btn")
                    ) {
                        Text(strings.clearPinBtn, maxLines = 1)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = settings.biometricEnabled,
                        onCheckedChange = onSetBiometric,
                        modifier = Modifier.testTag("settings_bio_checkbox")
                    )
                    Text(strings.biometricEnable, style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.blockScreenshotsLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = settings.blockScreenshots,
                        onCheckedChange = onSetBlockScreenshots,
                        modifier = Modifier.testTag("settings_block_screenshots_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.privacyNotifLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = settings.privacyNotificationMode,
                        onCheckedChange = onSetPrivacyNotification,
                        modifier = Modifier.testTag("settings_privacy_notif_switch")
                    )
                }

                OutlinedButton(
                    onClick = onExportDoctorReport,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_doctor_report_btn")
                ) {
                    Text(strings.doctorReportButton)
                }
                Text(
                    strings.doctorReportHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        exportPassword = ""
                        showExportDialog = true
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_export_backup_btn")
                ) {
                    Text(strings.exportBackup)
                }

                OutlinedButton(
                    onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_import_backup_btn")
                ) {
                    Text(strings.importBackup)
                }

                Button(
                    onClick = { showWipeDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_wipe_all_btn")
                ) {
                    Text(strings.wipeAllData)
                }
            }
        }

        // Medical Disclaimer, Privacy Policy & About App
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.disclaimerBadge, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                Text(
                    text = strings.medicalDisclaimer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag("settings_medical_disclaimer")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.privacyPolicyTitle, style = MaterialTheme.typography.titleMedium)
                Text(strings.privacyPolicyBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.aboutAppTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("Abdelrahman Samy", style = MaterialTheme.typography.titleMedium)
                Text("abdelrahman1055@gmail.com", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(strings.backupPasswordTitle) },
            text = {
                OutlinedTextField(
                    value = exportPassword,
                    onValueChange = { exportPassword = it },
                    label = { Text(strings.backupPasswordHint) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pwd = exportPassword.trim()
                        showExportDialog = false
                        scope.launch {
                            val out = onExportBackup(pwd.takeIf { it.isNotEmpty() })
                            shareBackupText(out)
                        }
                    }
                ) {
                    Text(if (exportPassword.isNotBlank()) strings.backupEncryptBtn else strings.backupPlainBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (pendingImportRaw != null && importPasswordNeeded) {
        AlertDialog(
            onDismissRequest = { pendingImportRaw = null },
            title = { Text(strings.backupEnterPassword) },
            text = {
                OutlinedTextField(
                    value = importPassword,
                    onValueChange = { importPassword = it },
                    label = { Text(strings.backupPasswordHint) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = pendingImportRaw ?: return@Button
                        val dec = SakinaSecurity.decryptBackupWithPassword(raw, importPassword.trim())
                        val preview = dec?.let { SakinaRepository.previewPlainBackup(it) }
                        if (preview != null) {
                            importPasswordNeeded = false
                            importPreview = preview
                        } else {
                            Toast.makeText(context, strings.backupInvalidMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(strings.unlock)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportRaw = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (pendingImportRaw != null && !importPasswordNeeded && importPreview != null) {
        val raw = pendingImportRaw!!
        val preview = importPreview!!
        AlertDialog(
            onDismissRequest = { pendingImportRaw = null },
            title = { Text(strings.backupImportTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${preview.totalRecords} (${preview.moodsCount} • ${preview.sleepCount} • ${preview.cbtCount} • ${preview.assessmentsCount})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (preview.dosesCount > 0) {
                        Text(
                            text = "${strings.medsLogTitle}: ${preview.dosesCount}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (preview.hasSafetyPlan) {
                        Text(
                            text = strings.safetyPlanTitle,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pwd = importPassword.trim().takeIf { it.isNotEmpty() }
                        pendingImportRaw = null
                        onImportBackup(raw, pwd, false) { ok ->
                            Toast.makeText(context, if (ok) strings.savedGently else strings.backupInvalidMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(strings.backupMergeBtn)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val pwd = importPassword.trim().takeIf { it.isNotEmpty() }
                        pendingImportRaw = null
                        onImportBackup(raw, pwd, true) { ok ->
                            Toast.makeText(context, if (ok) strings.savedGently else strings.backupInvalidMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(strings.backupReplaceBtn)
                }
            }
        )
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text(strings.wipeConfirmTitle) },
            text = { Text(strings.wipeConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeDialog = false
                        onWipeAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.confirmDelete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun ReminderRow(
    label: String,
    enabled: Boolean,
    time: String,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Switch(checked = enabled, onCheckedChange = onToggle)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        OutlinedButton(onClick = onPickTime, modifier = Modifier.height(48.dp)) {
            Text(time)
        }
    }
}
