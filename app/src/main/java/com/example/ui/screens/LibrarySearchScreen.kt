package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.LibraryHit
import com.example.domain.LibrarySearch
import com.example.i18n.AppLanguage
import com.example.i18n.Digits
import com.example.i18n.SakinaStrings
import com.example.ui.components.SakinaEmptyState
import com.example.ui.components.SkeletonBlock
import com.example.ui.components.rememberSkeletonBrush
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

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
    var settledQuery by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    val isAr = lang == AppLanguage.AR

    // Typing does not search. The box waits until the fingers stop for 300 ms, and every new
    // keystroke cancels the wait and the search that was still running.
    LaunchedEffect(query) {
        if (query != settledQuery) delay(300)
        settledQuery = query
    }
    val results by produceState(initialValue = emptyList<LibraryHit>(), settledQuery) {
        searching = settledQuery.trim().length >= 2
        value = withContext(Dispatchers.Default) { LibrarySearch.search(settledQuery) }
        searching = false
    }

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
            if (searching) {
                SearchResultsSkeleton()
            } else if (results.isEmpty()) {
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


/** Three placeholder rows while a search runs, so the box never flashes "no results". */
@Composable
private fun SearchResultsSkeleton() {
    val brush = rememberSkeletonBrush()
    Column(verticalArrangement = Arrangement.spacedBy(SakinaSpacing.s)) {
        repeat(3) {
            SkeletonBlock(
                brush,
                Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                SakinaRadius.card
            )
        }
    }
}
