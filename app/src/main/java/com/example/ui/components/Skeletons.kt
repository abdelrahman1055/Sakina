package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SakinaRadius
import com.example.ui.theme.SakinaSpacing

/**
 * Loading placeholders.
 *
 * While the first read from the store is still running the screen shows the shape of what is
 * coming - the same cards, picture block and rows - painted in the app's own surface colours
 * with one slow light sweep, instead of an empty area or a spinner.
 */

/** One sweep shared by every block of a skeleton, so they move together. */
@Composable
fun rememberSkeletonBrush(): Brush {
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surface
    val transition = rememberInfiniteTransition(label = "skeleton")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "skeletonSweep"
    )
    val start = 420f * sweep - 420f
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(start, 0f),
        end = Offset(start + 420f, 420f)
    )
}

/** A grey block standing in for one piece of content. */
@Composable
fun SkeletonBlock(
    brush: Brush,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    Box(modifier = modifier.clip(shape).background(brush))
}

/** The home screen's own layout, painted as blocks until the first read finishes. */
@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberSkeletonBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SakinaSpacing.l)
            .testTag("home_skeleton"),
        verticalArrangement = Arrangement.spacedBy(SakinaSpacing.l)
    ) {
        SkeletonCard(brush) {
            SkeletonBlock(
                brush,
                Modifier
                    .fillMaxWidth()
                    .height(135.dp),
                RoundedCornerShape(topStart = SakinaRadius.l, topEnd = SakinaRadius.l)
            )
            Column(
                modifier = Modifier.padding(SakinaSpacing.l),
                verticalArrangement = Arrangement.spacedBy(SakinaSpacing.s)
            ) {
                SkeletonBlock(brush, Modifier.fillMaxWidth(0.55f).height(22.dp))
                SkeletonBlock(brush, Modifier.fillMaxWidth().height(14.dp))
                SkeletonBlock(brush, Modifier.fillMaxWidth(0.75f).height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(SakinaSpacing.s)) {
                    SkeletonBlock(brush, Modifier.weight(1f).height(48.dp))
                    SkeletonBlock(brush, Modifier.weight(1f).height(48.dp))
                }
                SkeletonBlock(brush, Modifier.fillMaxWidth().height(48.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(SakinaSpacing.s)) {
                    SkeletonBlock(brush, Modifier.weight(1f).height(48.dp))
                    SkeletonBlock(brush, Modifier.weight(1f).height(48.dp))
                }
            }
        }

        SkeletonCard(brush) {
            Column(
                modifier = Modifier.padding(SakinaSpacing.l),
                verticalArrangement = Arrangement.spacedBy(SakinaSpacing.s)
            ) {
                SkeletonBlock(brush, Modifier.fillMaxWidth(0.4f).height(18.dp))
                SkeletonBlock(brush, Modifier.fillMaxWidth().height(14.dp))
                SkeletonBlock(brush, Modifier.fillMaxWidth(0.6f).height(14.dp))
            }
        }

        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(SakinaSpacing.s)) {
                SkeletonBlock(brush, Modifier.weight(1f).height(84.dp), SakinaRadius.card)
                SkeletonBlock(brush, Modifier.weight(1f).height(84.dp), SakinaRadius.card)
            }
        }
    }
}

@Composable
private fun SkeletonCard(brush: Brush, content: @Composable () -> Unit) {
    Card(
        shape = SakinaRadius.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column { content() }
    }
}
