package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.domain.LibrarySearch
import com.example.i18n.AppLanguage
import com.example.i18n.Digits
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing

/**
 * One search box over the short articles and both long guides. Results open the reader directly.
 */
@Composable
fun LibrarySearchScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    onOpenArticle: (String) -> Unit,
    onOpenRead: (sectionId: String, readId: String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val isAr = lang == AppLanguage.AR
    val results = remember(query) { LibrarySearch.search(query) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.screenGap)
    ) {
        Text(strings.librarySearchTitle, style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(strings.librarySearchHint) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("library_search_input")
        )

        if (query.trim().length >= 2) {
            if (results.isEmpty()) {
                SakinaEmptyState(
                    strings = strings,
                    title = strings.librarySearchTitle,
                    message = strings.searchNoResults
                )
            } else {
                Text(strings.searchResultsLabel, style = MaterialTheme.typography.titleSmall)
                results.forEach { hit ->
                    Card(
                        onClick = {
                            if (hit.kind == "article") {
                                onOpenArticle(hit.readId)
                            } else {
                                hit.sectionId?.let { onOpenRead(it, hit.readId) }
                            }
                        },
                        shape = SakinaRadius.card,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().testTag("search_hit_${hit.readId}")
                    ) {
                        Column(
                            modifier = Modifier.padding(SakinaSpacing.l),
                            verticalArrangement = Arrangement.spacedBy(SakinaSpacing.xxs)
                        ) {
                            Text(
                                if (isAr) hit.titleAr else hit.titleEn,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                if (isAr) hit.snippetAr else hit.snippetEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                Digits.text(strings.articleMinutesTemplate, hit.minutes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
