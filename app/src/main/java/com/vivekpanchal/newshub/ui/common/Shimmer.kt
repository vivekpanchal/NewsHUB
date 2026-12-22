package com.vivekpanchal.newshub.ui.common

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vivekpanchal.newshub.ui.theme.NewsHubPreviewSurface
import com.vivekpanchal.newshub.ui.theme.NewsHubShapes
import com.vivekpanchal.newshub.ui.theme.Spacing
import com.vivekpanchal.newshub.ui.theme.isReducedMotionEnabled

/** Shimmering skeleton fill - stands in for a loading card/thumbnail instead of a spinner. */
@Composable
fun Modifier.shimmer(): Modifier {
    val reducedMotion = isReducedMotionEnabled()
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)

    if (reducedMotion) {
        return this.background(base)
    }

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = -1000f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "shimmerTranslate",
    )
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translate, 0f),
        end = Offset(translate + 400f, 400f),
    )
    return this.background(brush)
}

/** Skeleton shaped like [NewsListItem]: wide image, then two headline lines. */
@Composable
fun ShimmerFeedCard(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.md),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(NewsHubShapes.large).shimmer())
        ShimmerLine(widthFraction = 0.95f, height = 20.dp)
        ShimmerLine(widthFraction = 0.6f, height = 20.dp)
    }
}

/** Skeleton shaped like [NewsCompactItem]. */
@Composable
fun ShimmerCompactItem(modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.weight(1f)) {
            ShimmerLine(widthFraction = 1f, height = 16.dp)
            ShimmerLine(widthFraction = 0.8f, height = 16.dp)
            ShimmerLine(widthFraction = 0.4f, height = 12.dp)
        }
        Box(Modifier.size(88.dp).clip(NewsHubShapes.medium).shimmer())
    }
}

@Composable
private fun ShimmerLine(widthFraction: Float, height: Dp) {
    Box(Modifier.fillMaxWidth(widthFraction).height(height).clip(NewsHubShapes.extraSmall).shimmer())
}

/** Loading state for a story feed; matches the shape of the feed that replaces it. */
@Composable
fun ShimmerFeedList(modifier: Modifier = Modifier, compactCount: Int = 4) {
    Column(modifier.fillMaxSize()) {
        ShimmerFeedCard()
        repeat(compactCount) { ShimmerCompactItem() }
    }
}

@PreviewLightDark
@Composable
private fun ShimmerFeedListPreview() {
    NewsHubPreviewSurface { ShimmerFeedList(compactCount = 2) }
}
