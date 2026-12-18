package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The one place spacing, corner radius and control sizes are defined.
 *
 * Every screen should read these instead of typing its own dp values, so the app looks like
 * one hand made it. Values are the ones already used across the app, promoted to tokens.
 */
object SakinaSpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val s: Dp = 8.dp
    val m: Dp = 12.dp
    val l: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp

    /** Vertical gap between the cards of a screen. */
    val screenGap: Dp = 14.dp

    /** Inner padding of a card. */
    val cardPadding: Dp = 16.dp
}

object SakinaRadius {
    val s: Dp = 12.dp
    val m: Dp = 16.dp
    val l: Dp = 24.dp

    val card = RoundedCornerShape(l)
    val innerCard = RoundedCornerShape(m)
    val chip = RoundedCornerShape(s)
}

object SakinaSize {
    /** Height of the main action of a screen. */
    val primaryButton: Dp = 52.dp

    /** Height of a secondary action or an inline button. */
    val secondaryButton: Dp = 48.dp

    /** Compact button used inside a row, e.g. medication taken/missed. */
    val compactButton: Dp = 44.dp

    val smallIcon: Dp = 18.dp
    val inlineIcon: Dp = 20.dp
}
