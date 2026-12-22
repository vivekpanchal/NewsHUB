package com.vivekpanchal.newshub.ui.search

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vivekpanchal.newshub.R
import com.vivekpanchal.newshub.data.repository.NewsError
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.ui.common.EmptyContent
import com.vivekpanchal.newshub.ui.common.ErrorContent
import com.vivekpanchal.newshub.ui.common.PreviewSampleData
import com.vivekpanchal.newshub.ui.common.ShimmerFeedList
import com.vivekpanchal.newshub.ui.common.TOPIC_TILE_MIN_WIDTH
import com.vivekpanchal.newshub.ui.common.TopicTile
import com.vivekpanchal.newshub.ui.common.storyFeed
import com.vivekpanchal.newshub.ui.home.HomeCategories
import com.vivekpanchal.newshub.ui.theme.NewsHubPreviewSurface
import com.vivekpanchal.newshub.ui.theme.PillShape
import com.vivekpanchal.newshub.ui.theme.Spacing
import com.vivekpanchal.newshub.ui.theme.fadeThroughIn
import com.vivekpanchal.newshub.ui.theme.fadeThroughOut
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SearchScreen(
    onArticleClick: (Article) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is SearchEffect.NavigateToDetail -> onArticleClick(effect.article)
                SearchEffect.ShowEmptyQueryMessage ->
                    Toast.makeText(context, R.string.toast_message_enter_search_text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    SearchContent(state = state, onIntent = viewModel::setIntent)
}

private enum class SearchPhase { Browse, Loading, Error, Empty, Results }

private val SearchState.phase: SearchPhase
    get() = when {
        submittedQuery == null -> SearchPhase.Browse
        isLoading -> SearchPhase.Loading
        error != null -> SearchPhase.Error
        articles.isEmpty() -> SearchPhase.Empty
        else -> SearchPhase.Results
    }

@Composable
private fun SearchContent(state: SearchState, onIntent: (SearchIntent) -> Unit) {
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.fillMaxSize()) {
        SearchField(
            query = state.query,
            onQueryChange = { onIntent(SearchIntent.QueryChanged(it)) },
            onSearch = {
                focusManager.clearFocus()
                onIntent(SearchIntent.Search)
            },
            onClear = { onIntent(SearchIntent.Clear) },
            modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
        )
        AnimatedContent(
            targetState = state.phase,
            transitionSpec = { fadeThroughIn() togetherWith fadeThroughOut() },
            label = "searchPhase",
        ) { phase ->
            when (phase) {
                SearchPhase.Browse -> TopicGrid(
                    onTopicClick = {
                        focusManager.clearFocus()
                        onIntent(SearchIntent.TopicSelected(it))
                    },
                )
                SearchPhase.Loading -> ShimmerFeedList()
                SearchPhase.Error ->
                    ErrorContent(error = state.error ?: NewsError.Unknown, onRetry = { onIntent(SearchIntent.Retry) })
                SearchPhase.Empty -> EmptyContent(message = stringResource(R.string.no_search_results))
                SearchPhase.Results ->
                    SearchResults(state = state, onArticleClick = { onIntent(SearchIntent.ArticleClicked(it)) })
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_query_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.search_clear))
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        shape = PillShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** What Search shows before a query: one tap to any topic instead of an empty page. */
@Composable
private fun TopicGrid(onTopicClick: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = TOPIC_TILE_MIN_WIDTH),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.xl),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(R.string.search_browse_topics),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = Spacing.sm).semantics { heading() },
            )
        }
        itemsIndexed(HomeCategories.ALL, key = { _, topic -> topic }) { index, topic ->
            TopicTile(topic = topic, index = index, onClick = { onTopicClick(topic) })
        }
    }
}

@Composable
private fun SearchResults(state: SearchState, onArticleClick: (Article) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Spacing.xl),
    ) {
        item(key = "result_count") {
            Text(
                text = pluralStringResource(
                    R.plurals.search_result_count,
                    state.articles.size,
                    state.articles.size,
                    state.submittedQuery.orEmpty(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            )
        }
        storyFeed(state.articles, onArticleClick)
    }
}

@PreviewLightDark
@Composable
private fun SearchContentPreview() {
    NewsHubPreviewSurface { SearchContent(state = previewResultsState, onIntent = {}) }
}

@PreviewLightDark
@Composable
private fun SearchContentBrowsePreview() {
    NewsHubPreviewSurface { SearchContent(state = SearchState(), onIntent = {}) }
}

@PreviewLightDark
@Composable
private fun SearchFieldPreview() {
    NewsHubPreviewSurface {
        SearchField(query = "AI", onQueryChange = {}, onSearch = {}, onClear = {}, Modifier.padding(Spacing.lg))
    }
}

@PreviewLightDark
@Composable
private fun TopicGridPreview() {
    NewsHubPreviewSurface { TopicGrid(onTopicClick = {}) }
}

@PreviewLightDark
@Composable
private fun SearchResultsPreview() {
    NewsHubPreviewSurface { SearchResults(state = previewResultsState, onArticleClick = {}) }
}

private val previewResultsState =
    SearchState(query = "AI", submittedQuery = "AI", articles = PreviewSampleData.articlesImmutable)
