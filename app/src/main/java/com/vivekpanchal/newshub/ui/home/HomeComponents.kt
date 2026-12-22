package com.vivekpanchal.newshub.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.vivekpanchal.newshub.R
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.domain.model.stableKey
import com.vivekpanchal.newshub.ui.common.ArticleMeta
import com.vivekpanchal.newshub.ui.common.DETAIL_HERO_CORNER
import com.vivekpanchal.newshub.ui.common.LiveBadge
import com.vivekpanchal.newshub.ui.common.NewsImage
import com.vivekpanchal.newshub.ui.common.PreviewSampleData
import com.vivekpanchal.newshub.ui.common.ShimmerCompactItem
import com.vivekpanchal.newshub.ui.common.aboveSharedImage
import com.vivekpanchal.newshub.ui.common.sharedArticleImage
import com.vivekpanchal.newshub.ui.common.shimmer
import com.vivekpanchal.newshub.ui.theme.NewsHubPreviewSurface
import com.vivekpanchal.newshub.ui.theme.NewsHubShapes
import com.vivekpanchal.newshub.ui.theme.Spacing
import com.vivekpanchal.newshub.ui.theme.pressScale
import com.vivekpanchal.newshub.util.isRecentEnoughToBeBreaking
import kotlin.math.absoluteValue
import kotlinx.collections.immutable.ImmutableList

private val LEAD_HEIGHT = 380.dp
private val LEAD_CORNER = 28.dp

/** How far [page] is from the settled position: 0 when centered, 1 when a full page away. */
private fun PagerState.distanceTo(page: Int): Float =
    ((currentPage - page) + currentPageOffsetFraction).absoluteValue.coerceAtMost(1f)

@Composable
fun HomeSectionHeader(label: String, modifier: Modifier = Modifier) {
    Text(
        text = label,
        style = MaterialTheme.typography.headlineSmall,
        modifier = modifier
            .padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.xl, bottom = Spacing.xs)
            .semantics { heading() },
    )
}

/** The day's lead stories: a swipeable stack where the next cover always peeks in from the edge. */
@Composable
fun LeadCarousel(
    articles: ImmutableList<Article>,
    onClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState = rememberPagerState { articles.size },
) {
    Column(modifier) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.xxl),
            pageSpacing = Spacing.sm,
            key = { articles[it].stableKey },
        ) { page ->
            LeadCard(
                article = articles[page],
                onClick = { onClick(articles[page]) },
                modifier = Modifier.graphicsLayer {
                    val distance = pagerState.distanceTo(page)
                    scaleY = lerp(1f, 0.92f, distance)
                    alpha = lerp(1f, 0.7f, distance)
                },
            )
        }
        if (articles.size > 1) {
            PagerDots(pagerState, Modifier.align(Alignment.CenterHorizontally).padding(top = Spacing.md))
        }
    }
}

@Composable
private fun LeadCard(article: Article, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(LEAD_HEIGHT)
            .pressScale(interactionSource)
            .clip(NewsHubShapes.extraLarge)
            .clickable(interactionSource, LocalIndication.current, onClick = onClick),
    ) {
        NewsImage(
            article = article,
            modifier = Modifier
                .fillMaxSize()
                .sharedArticleImage(article, corner = LEAD_CORNER, otherCorner = DETAIL_HERO_CORNER),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.Bottom),
            modifier = Modifier
                .fillMaxSize()
                .aboveSharedImage()
                .clip(NewsHubShapes.extraLarge)
                .background(
                    Brush.verticalGradient(0.35f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.85f)),
                )
                .padding(Spacing.xl),
        ) {
            if (isRecentEnoughToBeBreaking(article.publishedAt)) {
                LiveBadge(label = stringResource(R.string.badge_breaking))
            }
            Text(
                text = article.headline,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            ArticleMeta(article, sourceColor = Color.White, timeColor = Color.White.copy(alpha = 0.8f))
        }
    }
}

/** Dots that stretch into a bar as their page arrives, tracking the finger rather than the settled page. */
@Composable
private fun PagerDots(pagerState: PagerState, modifier: Modifier = Modifier) {
    val active = MaterialTheme.colorScheme.onBackground
    val inactive = MaterialTheme.colorScheme.outline
    val dot = 6.dp
    val bar = 22.dp
    val gap = 6.dp
    val count = pagerState.pageCount
    Canvas(modifier.size(width = (dot + gap) * (count - 1) + bar, height = dot)) {
        var x = 0f
        repeat(count) { page ->
            val selection = 1f - pagerState.distanceTo(page)
            val width = lerp(dot.toPx(), bar.toPx(), selection)
            drawRoundRect(
                color = lerp(inactive, active, selection),
                topLeft = Offset(x, 0f),
                size = Size(width, size.height),
                cornerRadius = CornerRadius(size.height / 2),
            )
            x += width + gap.toPx()
        }
    }
}

/** Loading state shaped like Home itself, so content settles in place instead of jumping. */
@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        Box(
            Modifier
                .padding(start = Spacing.lg, end = Spacing.xxl)
                .fillMaxWidth()
                .height(LEAD_HEIGHT)
                .clip(NewsHubShapes.extraLarge)
                .shimmer(),
        )
        Box(Modifier.height(Spacing.xl))
        repeat(3) { ShimmerCompactItem() }
    }
}

@PreviewLightDark
@Composable
private fun HomeSectionHeaderPreview() {
    NewsHubPreviewSurface { HomeSectionHeader(label = "Trending") }
}

@PreviewLightDark
@Composable
private fun LeadCarouselPreview() {
    NewsHubPreviewSurface { LeadCarousel(articles = PreviewSampleData.leadStories, onClick = {}) }
}

@PreviewLightDark
@Composable
private fun PagerDotsPreview() {
    NewsHubPreviewSurface { PagerDots(rememberPagerState { 5 }, Modifier.padding(Spacing.lg)) }
}

@PreviewLightDark
@Composable
private fun HomeSkeletonPreview() {
    NewsHubPreviewSurface { HomeSkeleton() }
}
