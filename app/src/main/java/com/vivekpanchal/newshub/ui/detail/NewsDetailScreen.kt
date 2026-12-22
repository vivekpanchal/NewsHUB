package com.vivekpanchal.newshub.ui.detail

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vivekpanchal.newshub.BuildConfig
import com.vivekpanchal.newshub.R
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.ui.common.BannerAdView
import com.vivekpanchal.newshub.ui.common.DETAIL_HERO_CORNER
import com.vivekpanchal.newshub.ui.common.NewsImage
import com.vivekpanchal.newshub.ui.common.PreviewSampleData
import com.vivekpanchal.newshub.ui.common.SystemBarIcons
import com.vivekpanchal.newshub.ui.common.aboveSharedImage
import com.vivekpanchal.newshub.ui.common.plateColorFor
import com.vivekpanchal.newshub.ui.common.sharedArticleImage
import com.vivekpanchal.newshub.ui.theme.EditorialSerif
import com.vivekpanchal.newshub.ui.theme.NewsHubPreviewSurface
import com.vivekpanchal.newshub.ui.theme.PillShape
import com.vivekpanchal.newshub.ui.theme.Spacing
import com.vivekpanchal.newshub.ui.theme.fadeThroughIn
import com.vivekpanchal.newshub.ui.theme.fadeThroughOut
import com.vivekpanchal.newshub.ui.theme.newsHubSpring
import com.vivekpanchal.newshub.util.formatNewsDate
import java.util.Locale
import kotlinx.coroutines.flow.collectLatest

/** How far the article sheet rides up over the hero image. */
private val SHEET_OVERLAP = 28.dp
private val TOP_BAR_HEIGHT = 64.dp
private val READ_BAR_HEIGHT = 88.dp

@Composable
fun NewsDetailScreen(
    onBack: () -> Unit,
    viewModel: NewsDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is NewsDetailEffect.ShowMessage ->
                    Toast.makeText(context, effect.messageResId, Toast.LENGTH_SHORT).show()
                is NewsDetailEffect.ShareUrl -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.url)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, null))
                }
                is NewsDetailEffect.OpenUrlInBrowser -> {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(effect.url))
                    context.startActivity(
                        Intent.createChooser(browserIntent, context.getString(R.string.intent_action_open)),
                    )
                }
            }
        }
    }

    NewsDetailContent(
        state = state,
        onBack = onBack,
        onIntent = viewModel::setIntent,
        bannerAd = { BannerAdView(adUnitId = BuildConfig.ADMOB_BANNER_AD_UNIT_ID) },
    )
}

@Composable
private fun NewsDetailContent(
    state: NewsDetailState,
    onBack: () -> Unit,
    onIntent: (NewsDetailIntent) -> Unit,
    // Slotted out rather than called directly, so previews don't have to spin up a real AdView.
    bannerAd: @Composable () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val heroHeight = (LocalConfiguration.current.screenHeightDp * 0.5f).dp.coerceAtMost(460.dp)
    val collapseAt = with(LocalDensity.current) { (heroHeight - SHEET_OVERLAP - TOP_BAR_HEIGHT * 1.5f).roundToPx() }
    val collapsed by remember(collapseAt) { derivedStateOf { scrollState.value > collapseAt } }
    val lightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val hasLink = !state.article.newsUrl.isNullOrBlank()

    SystemBarIcons(darkStatusIcons = lightTheme && collapsed, darkNavigationIcons = lightTheme)

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
            DetailHero(
                article = state.article,
                height = heroHeight,
                // Scrolls at half speed, so the sheet slides over the image instead of pushing it.
                modifier = Modifier.graphicsLayer { translationY = scrollState.value * 0.5f },
            )
            ArticleSheet(
                article = state.article,
                bannerAd = bannerAd,
                modifier = Modifier
                    .offset(y = -SHEET_OVERLAP)
                    .aboveSharedImage(
                        enter = fadeThroughIn() + slideInVertically(newsHubSpring()) { it / 4 },
                        exit = fadeThroughOut() + slideOutVertically(newsHubSpring()) { it / 4 },
                    ),
            )
            if (hasLink) Spacer(Modifier.navigationBarsPadding().height(READ_BAR_HEIGHT))
        }

        DetailTopBar(
            source = state.article.newsSource.orEmpty(),
            collapsed = collapsed,
            isFavorite = state.isFavorite,
            canShare = hasLink,
            onBack = onBack,
            onIntent = onIntent,
            modifier = Modifier.aboveSharedImage(zIndex = 2f),
        )

        if (hasLink) {
            ReadFullStoryBar(
                source = state.article.newsSource,
                onClick = { onIntent(NewsDetailIntent.OpenInBrowser) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .aboveSharedImage(
                        zIndex = 2f,
                        enter = fadeThroughIn() + slideInVertically(newsHubSpring()) { it },
                        exit = fadeThroughOut() + slideOutVertically(newsHubSpring()) { it },
                    ),
            )
        }
    }
}

@Composable
private fun DetailHero(article: Article, height: Dp, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(height)) {
        NewsImage(
            article = article,
            modifier = Modifier
                .fillMaxSize()
                .sharedArticleImage(article, corner = DETAIL_HERO_CORNER, otherCorner = 20.dp),
        )
        // Keeps white status bar icons legible over bright photos.
        Box(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent))),
        )
    }
}

@Composable
private fun ArticleSheet(article: Article, bannerAd: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = SHEET_OVERLAP, topEnd = SHEET_OVERLAP))
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
            // Caps the measure on tablets and in landscape.
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(Spacing.xl),
        ) {
            Text(
                text = article.headline,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.semantics { heading() },
            )
            Byline(article)
            Text(
                text = article.description?.ifBlank { null } ?: stringResource(R.string.no_description_message),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 29.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        bannerAd()
    }
}

/** Source plate, then who wrote it and when. The author line is dropped when the source sent none. */
@Composable
private fun Byline(article: Article) {
    val source = article.newsSource?.ifBlank { null }
    val author = article.authorName?.ifBlank { null }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        if (source != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(plateColorFor(source)),
            ) {
                Text(
                    text = source.take(1).uppercase(Locale.ROOT),
                    fontFamily = EditorialSerif,
                    fontSize = 20.sp,
                    color = Color.White,
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                if (source != null) {
                    Text(
                        text = source,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Text(
                    text = formatNewsDate(article.publishedAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            if (author != null) {
                Text(
                    text = stringResource(R.string.detail_byline, author),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Floating controls over the hero; becomes a solid bar carrying the source once the hero is gone. */
@Composable
private fun DetailTopBar(
    source: String,
    collapsed: Boolean,
    isFavorite: Boolean,
    canShare: Boolean,
    onBack: () -> Unit,
    onIntent: (NewsDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = MaterialTheme.colorScheme.background
    val bar by animateColorAsState(
        if (collapsed) background else background.copy(alpha = 0f),
        newsHubSpring(),
        label = "topBar",
    )
    val titleAlpha by animateFloatAsState(if (collapsed) 1f else 0f, newsHubSpring(), label = "topBarTitle")

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        modifier = modifier
            .fillMaxWidth()
            .background(bar)
            .statusBarsPadding()
            .height(TOP_BAR_HEIGHT)
            .padding(horizontal = Spacing.md),
    ) {
        HeroIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.detail_back),
            collapsed = collapsed,
            onClick = onBack,
        )
        Text(
            text = source,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).graphicsLayer { alpha = titleAlpha },
        )
        if (canShare) {
            HeroIconButton(
                icon = Icons.Filled.Share,
                contentDescription = stringResource(R.string.title_share),
                collapsed = collapsed,
                onClick = { onIntent(NewsDetailIntent.Share) },
            )
        }
        HeroIconButton(
            icon = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = stringResource(if (isFavorite) R.string.detail_unsave else R.string.detail_save),
            collapsed = collapsed,
            onClick = { onIntent(NewsDetailIntent.ToggleFavorite) },
        )
    }
}

/** Dark disc over the photo, bare icon on the solid bar. Swapping [icon] pops the new one in. */
@Composable
private fun HeroIconButton(icon: ImageVector, contentDescription: String, collapsed: Boolean, onClick: () -> Unit) {
    val disc by animateColorAsState(
        Color.Black.copy(alpha = if (collapsed) 0f else 0.45f),
        newsHubSpring(),
        label = "disc",
    )
    val tint by animateColorAsState(
        if (collapsed) MaterialTheme.colorScheme.onBackground else Color.White,
        newsHubSpring(),
        label = "discTint",
    )
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp).padding(2.dp).clip(CircleShape).background(disc)) {
        AnimatedContent(
            targetState = icon,
            transitionSpec = {
                scaleIn(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), initialScale = 0.4f) +
                    fadeIn() togetherWith scaleOut(targetScale = 0.4f) + fadeOut()
            },
            label = "iconSwap",
        ) { target ->
            Icon(target, contentDescription = contentDescription, tint = tint)
        }
    }
}

/** NewsAPI only sends a summary, so continuing at the source is the screen's one primary action. */
@Composable
private fun ReadFullStoryBar(source: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val background = MaterialTheme.colorScheme.background
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(0f to background.copy(alpha = 0f), 0.35f to background))
            .navigationBarsPadding()
            .height(READ_BAR_HEIGHT)
            .padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.lg),
    ) {
        Button(
            onClick = onClick,
            shape = PillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onBackground,
                contentColor = background,
            ),
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().height(56.dp),
        ) {
            Text(
                text = if (source.isNullOrBlank()) {
                    stringResource(R.string.detail_read_full_story)
                } else {
                    stringResource(R.string.detail_read_full_story_at, source)
                },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun NewsDetailContentPreview() {
    NewsHubPreviewSurface {
        NewsDetailContent(
            state = NewsDetailState(article = PreviewSampleData.standardArticle),
            onBack = {},
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun NewsDetailContentSparsePreview() {
    NewsHubPreviewSurface {
        NewsDetailContent(
            state = NewsDetailState(article = PreviewSampleData.longHeadlineArticle, isFavorite = true),
            onBack = {},
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun DetailHeroPreview() {
    NewsHubPreviewSurface { DetailHero(PreviewSampleData.standardArticle, height = 300.dp) }
}

@PreviewLightDark
@Composable
private fun ArticleSheetPreview() {
    NewsHubPreviewSurface { ArticleSheet(PreviewSampleData.standardArticle, bannerAd = {}) }
}

@PreviewLightDark
@Composable
private fun BylinePreview() {
    NewsHubPreviewSurface { Byline(PreviewSampleData.standardArticle) }
}

@PreviewLightDark
@Composable
private fun DetailTopBarCollapsedPreview() {
    NewsHubPreviewSurface {
        DetailTopBar("Reuters", collapsed = true, isFavorite = true, canShare = true, onBack = {}, onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun HeroIconButtonPreview() {
    NewsHubPreviewSurface { HeroIconButton(Icons.Filled.Share, "Share", collapsed = false, onClick = {}) }
}

@PreviewLightDark
@Composable
private fun ReadFullStoryBarPreview() {
    NewsHubPreviewSurface { ReadFullStoryBar(source = "Reuters", onClick = {}) }
}
