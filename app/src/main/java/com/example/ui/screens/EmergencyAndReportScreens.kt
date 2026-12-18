package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AssessmentResult
import com.example.data.MoodEntry
import com.example.data.SleepEntry
import com.example.domain.HelplineCatalog
import com.example.domain.ReportExporter
import com.example.domain.WellnessInsight
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.theme.SakinaRadius

@Composable
fun EmergencyScreen(
    strings: SakinaStrings,
    selectedCountryCode: String,
    onSelectCountry: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var dropdownExpanded by remember { mutableStateOf(false) }
    val country = HelplineCatalog.forCountry(selectedCountryCode)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.emergencyTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = strings.emergencySupportMsg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(strings.selectCountry, style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(
                        onClick = { dropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("emergency_country_btn")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(country.countryName)
                            Icon(Icons.Rounded.ExpandMore, contentDescription = strings.selectCountry)
                        }
                    }
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        HelplineCatalog.countries.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.countryName) },
                                onClick = {
                                    onSelectCountry(item.code)
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(country.countryName, style = MaterialTheme.typography.titleMedium)
                country.lines.forEach { line ->
                    Surface(
                        shape = SakinaRadius.innerCard,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.label, style = MaterialTheme.typography.titleMedium)
                                Text(line.number, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(modifier = Modifier.size(8.dp))
                            Button(
                                onClick = {
                                    val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${line.number}"))
                                    runCatching { context.startActivity(dial) }
                                },
                                modifier = Modifier.height(48.dp).testTag("emergency_call_${line.number}")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = strings.callNow, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(strings.callNow)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyReportScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    moods: List<MoodEntry>,
    sleepEntries: List<SleepEntry>,
    assessments: List<AssessmentResult>,
    insights: List<WellnessInsight>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var isMonthly by remember { mutableStateOf(false) }
    var privacyRedacted by remember { mutableStateOf(false) }

    val activeSummary = remember(moods, sleepEntries, assessments, insights, isMonthly, lang, privacyRedacted) {
        ReportExporter.computeReportSummary(
            moods = moods,
            sleepEntries = sleepEntries,
            assessments = assessments,
            insights = insights,
            isMonthly = isMonthly,
            lang = lang,
            privacyRedacted = privacyRedacted
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isMonthly) strings.reportMonthlyTitle else strings.reportTitle,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !isMonthly,
                            onClick = { isMonthly = false },
                            label = { Text(strings.weekly) },
                            modifier = Modifier.testTag("report_period_weekly")
                        )
                        FilterChip(
                            selected = isMonthly,
                            onClick = { isMonthly = true },
                            label = { Text(strings.monthly) },
                            modifier = Modifier.testTag("report_period_monthly")
                        )
                    }
                }
                Text(
                    text = "${activeSummary.dateLabel} • ${strings.reportSubtitle}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox(strings.avgMood, "${activeSummary.avgMood} / 5", Modifier.weight(1f))
                    StatBox(strings.avgAnxiety, "${activeSummary.avgAnxiety} / 10", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox(strings.avgSleep, "${activeSummary.avgSleepHours} ${strings.hoursUnit}", Modifier.weight(1f))
                    StatBox(strings.avgQuality, "${activeSummary.avgSleepQuality} / 5", Modifier.weight(1f))
                }
                StatBox(strings.topTags, activeSummary.topTags, Modifier.fillMaxWidth())

                if (activeSummary.assessmentLines.isNotEmpty()) {
                    Surface(shape = SakinaRadius.innerCard, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.reportAssessmentsTitle, style = MaterialTheme.typography.titleMedium)
                            activeSummary.assessmentLines.forEach { line ->
                                Text("• $line", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                if (activeSummary.insightLines.isNotEmpty()) {
                    Surface(shape = SakinaRadius.innerCard, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.insightsTitle, style = MaterialTheme.typography.titleMedium)
                            activeSummary.insightLines.forEach { line ->
                                Text("• $line", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = privacyRedacted,
                        onCheckedChange = { privacyRedacted = it },
                        modifier = Modifier.testTag("report_privacy_checkbox")
                    )
                    Text(strings.reportPrivacyToggle, style = MaterialTheme.typography.bodyMedium)
                }

                Text(strings.reportNotice, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { ReportExporter.generateAndSharePdf(context, activeSummary, strings, lang) },
                        modifier = Modifier.weight(1f).height(52.dp).testTag("report_export_pdf_btn")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(strings.exportPdf, maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = { ReportExporter.generateAndSharePng(context, activeSummary, strings, lang) },
                        modifier = Modifier.weight(1f).height(52.dp).testTag("report_export_png_btn")
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(strings.exportImage, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = SakinaRadius.innerCard,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
        }
    }
}
