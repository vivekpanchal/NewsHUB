package com.vivekpanchal.newshub.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.ui.theme.EditorialSerif
import com.vivekpanchal.newshub.ui.theme.NewsHubColors
import com.vivekpanchal.newshub.ui.theme.NewsHubPreviewSurface
import java.util.Locale

/** The same name always gets the same plate color, so a source is recognizable across the feed. */
fun plateColorFor(name: String?): Color =
    NewsHubColors.Plates[Math.floorMod(name.orEmpty().hashCode(), NewsHubColors.Plates.size)]

/**
 * A story's image over a colored plate carrying the source's initial. The plate shows while the
 * image loads and simply stays when there is no image or it fails, so a card is never broken.
 *
 * Decorative: the headline next to it already describes the story to screen readers.
 */
@Composable
fun NewsImage(article: Article, modifier: Modifier = Modifier) {
    Box(modifier) {
        SourcePlate(name = article.newsSource, modifier = Modifier.fillMaxSize())
        if (!article.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(article.imageUrl)
                    // Lets the article screen start from the card's already-loaded bitmap mid-flight.
                    .placeholderMemoryCacheKey(article.imageUrl)
                    .memoryCacheKey(article.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun SourcePlate(name: String?, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.background(plateColorFor(name)).clipToBounds()) {
        val glyphHeight = maxHeight * 1.15f
        Text(
            text = name?.trim()?.firstOrNull()?.toString()?.uppercase(Locale.ROOT) ?: "N",
            fontFamily = EditorialSerif,
            fontSize = with(LocalDensity.current) { glyphHeight.toSp() },
            lineHeight = with(LocalDensity.current) { glyphHeight.toSp() },
            color = Color.White.copy(alpha = 0.16f),
            softWrap = false,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = maxHeight * 0.08f)
                .clearAndSetSemantics {},
        )
    }
}

@PreviewLightDark
@Composable
private fun NewsImagePreview() {
    NewsHubPreviewSurface {
        NewsImage(article = PreviewSampleData.standardArticle, modifier = Modifier.size(240.dp, 160.dp))
    }
}
