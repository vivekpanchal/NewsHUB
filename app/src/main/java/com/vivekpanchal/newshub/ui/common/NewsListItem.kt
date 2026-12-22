package com.vivekpanchal.newshub.ui.common

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.vivekpanchal.newshub.R
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.domain.model.stableKey
import com.vivekpanchal.newshub.ui.theme.NewsHubPreviewSurface
import com.vivekpanchal.newshub.ui.theme.Spacing
import com.vivekpanchal.newshub.ui.theme.pressScale
import com.vivekpanchal.newshub.util.formatRelativeTime
import com.vivekpanchal.newshub.util.isRecentEnoughToBeBreaking
import kotlinx.collections.immutable.ImmutableList

private const val FEATURE_INTERVAL = 6

/** Corner radius of the article screen's hero image, which every shared card image morphs to. */
val DETAIL_HERO_CORNER = 0.dp

/** Full-width story: wide image, headline underneath on the page itself, then source and time. */
@Composable
fun NewsListItem(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource, LocalIndication.current, onClick = onClick)
            .pressScale(interactionSource)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
            NewsImage(
                article = article,
                modifier = Modifier
                    .fillMaxSize()
                    .sharedArticleImage(article, corner = 20.dp, otherCorner = DETAIL_HERO_CORNER),
            )
            if (isRecentEnoughToBeBreaking(article.publishedAt)) {
                LiveBadge(
                    label = stringResource(R.string.badge_breaking),
                    modifier = Modifier.align(Alignment.TopStart).padding(Spacing.md),
                )
            }
        }
        Text(
            text = article.headline,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = Spacing.xs),
        )
        ArticleMeta(article)
    }
}

/** Compact story row: headline and meta on the left, thumbnail on the right. [leading] holds a rank. */
@Composable
fun NewsCompactItem(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource, LocalIndication.current, onClick = onClick)
            .pressScale(interactionSource)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
    ) {
        leading?.invoke()
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = article.headline,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            ArticleMeta(article)
        }
        NewsImage(
            article = article,
            modifier = Modifier
                .size(88.dp)
                .sharedArticleImage(article, corner = 14.dp, otherCorner = DETAIL_HERO_CORNER),
        )
    }
}

/** Mostly compact rows, with a full-width story leading and then recurring to break up the scroll. */
fun LazyListScope.storyFeed(articles: ImmutableList<Article>, onArticleClick: (Article) -> Unit) {
    itemsIndexed(
        items = articles,
        key = { _, article -> article.stableKey },
        contentType = { index, _ -> index % FEATURE_INTERVAL == 0 },
    ) { index, article ->
        if (index % FEATURE_INTERVAL == 0) {
            NewsListItem(article = article, onClick = { onArticleClick(article) })
        } else {
            NewsCompactItem(article = article, onClick = { onArticleClick(article) })
        }
    }
}

/** Who published it and how long ago. */
@Composable
fun ArticleMeta(
    article: Article,
    modifier: Modifier = Modifier,
    sourceColor: Color = MaterialTheme.colorScheme.onSurface,
    timeColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(modifier) {
        if (!article.newsSource.isNullOrBlank()) {
            Text(
                text = article.newsSource,
                style = MaterialTheme.typography.labelMedium,
                color = sourceColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false).padding(end = Spacing.sm),
            )
        }
        Text(
            text = formatRelativeTime(article.publishedAt),
            style = MaterialTheme.typography.bodySmall,
            color = timeColor,
            maxLines = 1,
        )
    }
}

@PreviewLightDark
@Composable
private fun NewsListItemPreview() {
    NewsHubPreviewSurface {
        NewsListItem(article = PreviewSampleData.standardArticle, onClick = {})
    }
}

@PreviewLightDark
@Composable
private fun NewsCompactItemPreview() {
    NewsHubPreviewSurface {
        Column {
            NewsCompactItem(article = PreviewSampleData.longHeadlineArticle, onClick = {})
            NewsCompactItem(
                article = PreviewSampleData.trendingArticle,
                onClick = {},
                leading = { RankBadge(rank = 1, modifier = Modifier.width(24.dp)) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ArticleMetaPreview() {
    NewsHubPreviewSurface { ArticleMeta(PreviewSampleData.standardArticle, Modifier.padding(Spacing.lg)) }
}
