package com.vivekpanchal.newshub.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Topic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vivekpanchal.newshub.ui.theme.NewsHubColors
import com.vivekpanchal.newshub.ui.theme.NewsHubPreviewSurface
import com.vivekpanchal.newshub.ui.theme.Spacing
import com.vivekpanchal.newshub.ui.theme.newsHubSpring
import com.vivekpanchal.newshub.ui.theme.pressScale

/** Minimum tile width in an adaptive topic grid: two columns on a phone, more on wider screens. */
val TOPIC_TILE_MIN_WIDTH = 150.dp

private fun topicIcon(topic: String): ImageVector = when (topic) {
    "Politics" -> Icons.Filled.HowToVote
    "Entertainment" -> Icons.Filled.TheaterComedy
    "Fashion" -> Icons.Filled.Checkroom
    "Science" -> Icons.Filled.Biotech
    "Technology" -> Icons.Filled.Memory
    "Start Ups", "Startups" -> Icons.Filled.RocketLaunch
    "Travel" -> Icons.Filled.Flight
    "Sports" -> Icons.Filled.SportsBasketball
    "India" -> Icons.Filled.LocationCity
    "World" -> Icons.Filled.Public
    "Business" -> Icons.Filled.BusinessCenter
    "Gaming" -> Icons.Filled.SportsEsports
    "AI" -> Icons.Filled.AutoAwesome
    else -> Icons.Filled.Topic
}

/**
 * Colored topic block. [index] picks the plate color, so neighbours in a grid always differ.
 * Selecting it floods the tile with Wave and rounds its corners; [dimmed] fades tiles that can't be
 * picked right now. Leave [selected] null where the tile is a plain button rather than a choice.
 */
@Composable
fun TopicTile(
    topic: String,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    height: Dp = 96.dp,
    dimmed: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val plates = NewsHubColors.Plates
    val container by animateColorAsState(
        if (selected == true) NewsHubColors.Wave else plates[index % plates.size],
        newsHubSpring(),
        label = "tileContainer",
    )
    val content by animateColorAsState(
        if (selected == true) NewsHubColors.OnWave else Color.White,
        newsHubSpring(),
        label = "tileContent",
    )
    val corner by animateDpAsState(if (selected == true) 32.dp else 14.dp, newsHubSpring(), label = "tileCorner")
    val alpha by animateFloatAsState(if (dimmed) 0.4f else 1f, newsHubSpring(), label = "tileAlpha")
    val check by animateFloatAsState(if (selected == true) 1f else 0f, newsHubSpring(), label = "tileCheck")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pressScale(interactionSource)
            .graphicsLayer { this.alpha = alpha }
            .clip(RoundedCornerShape(corner))
            .background(container)
            .then(
                if (selected == null) {
                    Modifier.clickable(interactionSource, LocalIndication.current, role = Role.Button, onClick = onClick)
                } else {
                    Modifier.toggleable(
                        value = selected,
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        role = Role.Checkbox,
                        onValueChange = { onClick() },
                    )
                },
            ),
    ) {
        Icon(
            topicIcon(topic),
            contentDescription = null,
            tint = content.copy(alpha = 0.28f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 12.dp, y = 12.dp)
                .size(height * 0.72f),
        )
        Text(
            text = topic,
            style = MaterialTheme.typography.titleLarge,
            color = content,
            maxLines = 1,
            // Long names ("Entertainment") shrink to fit a narrow tile instead of losing letters.
            autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 20.sp),
            modifier = Modifier.align(Alignment.TopStart).padding(Spacing.lg),
        )
        Icon(
            Icons.Filled.Check,
            contentDescription = null,
            tint = NewsHubColors.Wave,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(Spacing.lg)
                .graphicsLayer {
                    scaleX = check
                    scaleY = check
                    this.alpha = check
                }
                .size(24.dp)
                .clip(RoundedCornerShape(50))
                .background(NewsHubColors.OnWave)
                .padding(Spacing.xs),
        )
    }
}

@PreviewLightDark
@Composable
private fun TopicTilePreview() {
    NewsHubPreviewSurface {
        Row(Modifier.padding(Spacing.lg), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            TopicTile("Science", index = 0, selected = false, onClick = {}, modifier = Modifier.weight(1f))
            TopicTile("Travel", index = 1, selected = true, onClick = {}, modifier = Modifier.weight(1f))
        }
    }
}
