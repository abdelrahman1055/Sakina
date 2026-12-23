package com.example.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

/**
 * Long histories are read a page at a time: 20 rows first, 20 more on tap, and never more
 * than 100 rows of one list on screen.
 */
object SakinaPaging {
    const val pageSize: Int = 20
    const val maxRows: Int = 100
}

/** How many rows to show after one "load more" tap. */
fun nextPageCount(current: Int, total: Int): Int {
    val cap = minOf(total, SakinaPaging.maxRows)
    return (current + SakinaPaging.pageSize).coerceAtMost(cap)
}

/** The "load more" action, shown only while there is another page inside the cap. */
@Composable
fun LoadMoreRow(
    shown: Int,
    total: Int,
    label: String,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (shown >= minOf(total, SakinaPaging.maxRows)) return
    TextButton(
        onClick = onLoadMore,
        modifier = modifier.fillMaxWidth().testTag("load_more_btn")
    ) {
        Text(label)
    }
}
