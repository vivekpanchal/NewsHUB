package com.vivekpanchal.newshub.ui.search

import com.vivekpanchal.newshub.data.repository.NewsError
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.util.mvi.UiEffect
import com.vivekpanchal.newshub.util.mvi.UiIntent
import com.vivekpanchal.newshub.util.mvi.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class SearchState(
    val query: String = "",
    val isLoading: Boolean = false,
    val error: NewsError? = null,
    /** What the current results are for; null while browsing topics. Lags [query] during typing. */
    val submittedQuery: String? = null,
    val articles: ImmutableList<Article> = persistentListOf(),
) : UiState

sealed interface SearchIntent : UiIntent {
    data class QueryChanged(val query: String) : SearchIntent
    data class TopicSelected(val topic: String) : SearchIntent
    data object Clear : SearchIntent
    data object Search : SearchIntent
    data object Retry : SearchIntent
    data class ArticleClicked(val article: Article) : SearchIntent
}

sealed interface SearchEffect : UiEffect {
    data object ShowEmptyQueryMessage : SearchEffect
    data class NavigateToDetail(val article: Article) : SearchEffect
}
