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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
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
import com.example.domain.HelplineCatalog
import com.example.domain.ReportExporter
import com.example.domain.WeeklyReportSummary
import com.example.i18n.SakinaStrings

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
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(country.countryName, style = MaterialTheme.typography.titleMedium)
                country.lines.forEach { line ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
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
    summary: WeeklyReportSummary,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.reportTitle, style = MaterialTheme.typography.titleLarge)
                Text("${summary.dateLabel} • ${strings.reportSubtitle}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox(strings.avgMood, "${summary.avgMood} / 5", Modifier.weight(1f))
                    StatBox(strings.avgAnxiety, "${summary.avgAnxiety} / 10", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox(strings.avgSleep, "${summary.avgSleepHours} ${strings.hoursUnit}", Modifier.weight(1f))
                    StatBox(strings.avgQuality, "${summary.avgSleepQuality} / 5", Modifier.weight(1f))
                }
                StatBox(strings.topTags, summary.topTags, Modifier.fillMaxWidth())

                Text(strings.reportNotice, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { ReportExporter.generateAndSharePdf(context, summary, strings) },
                        modifier = Modifier.weight(1f).height(52.dp).testTag("report_export_pdf_btn")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(strings.exportPdf, maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = { ReportExporter.generateAndSharePng(context, summary, strings) },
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
        shape = RoundedCornerShape(16.dp),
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
