package com.vivekpanchal.newshub.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vivekpanchal.newshub.R
import com.vivekpanchal.newshub.data.repository.NewsError
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.domain.model.stableKey
import com.vivekpanchal.newshub.ui.common.CategoryChipRow
import com.vivekpanchal.newshub.ui.common.EmptyContent
import com.vivekpanchal.newshub.ui.common.ErrorContent
import com.vivekpanchal.newshub.ui.common.NewsCompactItem
import com.vivekpanchal.newshub.ui.common.PreviewSampleData
import com.vivekpanchal.newshub.ui.common.RankBadge
import com.vivekpanchal.newshub.ui.common.storyFeed
import com.vivekpanchal.newshub.ui.theme.NewsHubPreviewSurface
import com.vivekpanchal.newshub.ui.theme.Spacing
import com.vivekpanchal.newshub.ui.theme.fadeThroughIn
import com.vivekpanchal.newshub.ui.theme.fadeThroughOut
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    onArticleClick: (Article) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HomeEffect.NavigateToDetail -> onArticleClick(effect.article)
            }
        }
    }

    HomeContent(state = state, onIntent = viewModel::setIntent)
}

private enum class HomePhase { Loading, Error, Empty, Feed }

private val HomeState.phase: HomePhase
    get() = when {
        isLoading -> HomePhase.Loading
        error != null -> HomePhase.Error
        isEmpty -> HomePhase.Empty
        else -> HomePhase.Feed
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Column(modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection)) {
        HomeMasthead(scrollBehavior)
        // Chips stay outside the list so they remain visible (and switchable) while a category loads or errors.
        CategoryChipRow(
            categories = HomeCategories.ALL,
            selected = state.selectedCategory,
            onSelect = { onIntent(HomeIntent.CategorySelected(it)) },
            modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.md),
        )
        // Animates between phases only; the feed itself never overlaps another copy of itself.
        AnimatedContent(
            targetState = state.phase,
            transitionSpec = { fadeThroughIn() togetherWith fadeThroughOut() },
            label = "homePhase",
        ) { phase ->
            when (phase) {
                HomePhase.Loading -> HomeSkeleton()
                HomePhase.Error ->
                    ErrorContent(error = state.error ?: NewsError.Unknown, onRetry = { onIntent(HomeIntent.Retry) })
                HomePhase.Empty -> EmptyContent(message = stringResource(R.string.no_stories_found))
                HomePhase.Feed ->
                    HomeFeed(state = state, onArticleClick = { onIntent(HomeIntent.ArticleClicked(it)) })
            }
        }
    }
}

/** Name and today's date; slides away as the feed scrolls down and returns on the way up. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeMasthead(scrollBehavior: TopAppBarScrollBehavior) {
    val today = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM").format(LocalDate.now()) }
    TopAppBar(
        title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium) },
        actions = {
            Text(
                text = today,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = Spacing.md),
            )
        },
        // MainScreen's Scaffold already applies the status bar inset.
        windowInsets = WindowInsets(0.dp),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun HomeFeed(state: HomeState, onArticleClick: (Article) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Spacing.xl),
    ) {
        if (state.leadArticles.isNotEmpty()) {
            item(key = "lead") {
                LeadCarousel(articles = state.leadArticles, onClick = onArticleClick)
            }
        }
        if (state.trendingArticles.isNotEmpty()) {
            item(key = "trending_header") {
                HomeSectionHeader(label = stringResource(R.string.home_section_trending))
            }
            itemsIndexed(state.trendingArticles, key = { _, article -> article.stableKey }) { index, article ->
                NewsCompactItem(
                    article = article,
                    onClick = { onArticleClick(article) },
                    leading = { RankBadge(rank = index + 1, modifier = Modifier.width(24.dp)) },
                )
            }
        }
        if (state.feedArticles.isNotEmpty()) {
            item(key = "feed_header") {
                HomeSectionHeader(label = stringResource(R.string.home_section_latest))
            }
            storyFeed(state.feedArticles, onArticleClick)
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeContentPreview() {
    NewsHubPreviewSurface { HomeContent(state = previewHomeState, onIntent = {}) }
}

@PreviewLightDark
@Composable
private fun HomeContentLoadingPreview() {
    NewsHubPreviewSurface { HomeContent(state = HomeState(isLoading = true), onIntent = {}) }
}

@PreviewLightDark
@Composable
private fun HomeContentErrorPreview() {
    NewsHubPreviewSurface {
        HomeContent(state = HomeState(isLoading = false, error = NewsError.Network), onIntent = {})
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun HomeMastheadPreview() {
    NewsHubPreviewSurface { HomeMasthead(TopAppBarDefaults.enterAlwaysScrollBehavior()) }
}

@PreviewLightDark
@Composable
private fun HomeFeedPreview() {
    NewsHubPreviewSurface { HomeFeed(state = previewHomeState, onArticleClick = {}) }
}

private val previewHomeState = HomeState(
    isLoading = false,
    leadArticles = PreviewSampleData.leadStories,
    trendingArticles = PreviewSampleData.trendingRail,
    feedArticles = PreviewSampleData.feedStories,
)
