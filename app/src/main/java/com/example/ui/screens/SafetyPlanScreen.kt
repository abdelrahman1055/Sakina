package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import com.example.ui.theme.SakinaRadius

/**
 * خطة الأمان: he writes it once while calm, and it opens in one tap when things get hard.
 * Everything stays on the device - no account, no sync.
 */
@Composable
fun SafetyPlanScreen(
    strings: SakinaStrings,
    warningSigns: String,
    whatHelps: String,
    contacts: String,
    professionals: String,
    onSave: (warningSigns: String, whatHelps: String, contacts: String, professionals: String) -> Unit
) {
    val context = LocalContext.current
    var signs by remember { mutableStateOf(warningSigns) }
    var helps by remember { mutableStateOf(whatHelps) }
    var people by remember { mutableStateOf(contacts) }
    var pros by remember { mutableStateOf(professionals) }
    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(warningSigns, whatHelps, contacts, professionals) {
        signs = warningSigns
        helps = whatHelps
        people = contacts
        pros = professionals
    }

    fun dial(raw: String) {
        val number = extractPhone(raw) ?: return
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = SakinaRadius.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.HealthAndSafety, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(strings.safetyPlanTitle, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    strings.safetyPlanSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (warningSigns.isBlank() && whatHelps.isBlank() && contacts.isBlank() && professionals.isBlank()) {
                    SakinaEmptyState(
                        strings = strings,
                        title = strings.safetyPlanTitle,
                        message = strings.safetyPlanEmptyHint
                    )
                }

                Text(strings.safetyPlanSignsTitle, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = signs,
                    onValueChange = { signs = it; savedBanner = false },
                    placeholder = { Text(strings.safetyPlanSignsHint) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("safety_signs_input")
                )

                Text(strings.safetyPlanHelpsTitle, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = helps,
                    onValueChange = { helps = it; savedBanner = false },
                    placeholder = { Text(strings.safetyPlanHelpsHint) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("safety_helps_input")
                )

                Text(strings.safetyPlanContactsTitle, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = people,
                    onValueChange = { people = it; savedBanner = false },
                    placeholder = { Text(strings.safetyPlanContactsHint) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("safety_contacts_input")
                )
                if (extractPhone(people) != null) {
                    Button(
                        onClick = { dial(people) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("safety_call_contact")
                    ) {
                        Icon(Icons.Rounded.Phone, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(strings.safetyPlanCall)
                    }
                }

                Text(strings.safetyPlanProTitle, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = pros,
                    onValueChange = { pros = it; savedBanner = false },
                    placeholder = { Text(strings.safetyPlanProHint) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("safety_pro_input")
                )
                if (extractPhone(pros) != null) {
                    Button(
                        onClick = { dial(pros) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("safety_call_pro")
                    ) {
                        Icon(Icons.Rounded.Phone, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(strings.safetyPlanCall)
                    }
                }

                Button(
                    onClick = {
                        onSave(signs, helps, people, pros)
                        savedBanner = true
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("safety_save_btn")
                ) {
                    Text(strings.safetyPlanSave)
                }

                if (savedBanner) {
                    Text(strings.safetyPlanSaved, color = MaterialTheme.colorScheme.secondary)
                }
                Text(
                    strings.safetyPlanPrivacy,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Pulls the first phone-like number out of what he typed, so "نهال ٠١٠١٢٣٤٥٦٧٨" still dials. */
internal fun extractPhone(raw: String): String? {
    val latin = raw.map { ch ->
        when (ch) {
            in '\u0660'..'\u0669' -> ('0' + (ch - '\u0660'))
            in '\u06F0'..'\u06F9' -> ('0' + (ch - '\u06F0'))
            else -> ch
        }
    }.joinToString("")
    val match = Regex("[0-9+][0-9 \\-()]{6,}").find(latin) ?: return null
    val digits = match.value.filter { it.isDigit() || it == '+' }
    return if (digits.count { it.isDigit() } >= 7) digits else null
}
