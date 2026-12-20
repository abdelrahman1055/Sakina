package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

/**
 * Reading comfort for long text: his chosen text size plus looser line spacing when he asks for
 * the comfortable mode. Used by every reader so the article, the guides and the stories match.
 */
@Composable
fun readerBodyStyle(scale: Float, comfortable: Boolean): TextStyle {
    val base = MaterialTheme.typography.bodyLarge
    val size = (base.fontSize.value * scale).sp
    val line = (base.fontSize.value * scale * (if (comfortable) 2.0f else 1.7f)).sp
    return base.copy(fontSize = size, lineHeight = line, letterSpacing = 0.sp)
}

@Composable
fun readerTitleStyle(scale: Float): TextStyle {
    val base = MaterialTheme.typography.headlineSmall
    return base.copy(fontSize = (base.fontSize.value * minOf(scale, 1.15f)).sp)
}
