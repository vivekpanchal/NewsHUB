package com.vivekpanchal.newshub.ui.search

import androidx.lifecycle.viewModelScope
import com.vivekpanchal.newshub.data.repository.NewsRepository
import com.vivekpanchal.newshub.data.repository.NewsResult
import com.vivekpanchal.newshub.util.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val newsRepository: NewsRepository,
) : MviViewModel<SearchState, SearchIntent, SearchEffect>(SearchState()) {

    private var searchJob: Job? = null

    override suspend fun handleIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryChanged -> setState { copy(query = intent.query) }
            is SearchIntent.TopicSelected -> {
                setState { copy(query = intent.topic) }
                search(intent.topic)
            }
            is SearchIntent.Clear -> {
                searchJob?.cancel()
                setState { SearchState() }
            }
            is SearchIntent.Search -> search(currentState.query)
            is SearchIntent.Retry -> search(currentState.submittedQuery ?: currentState.query)
            is SearchIntent.ArticleClicked -> setEffect { SearchEffect.NavigateToDetail(intent.article) }
        }
    }

    // Runs in its own job: intents are handled one at a time, so awaiting the network here would
    // freeze the text field until the results arrived.
    private fun search(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isBlank()) {
            setEffect { SearchEffect.ShowEmptyQueryMessage }
            return
        }
        searchJob?.cancel()
        setState { copy(isLoading = true, error = null, submittedQuery = query) }
        searchJob = viewModelScope.launch {
            when (val result = newsRepository.searchNews(query)) {
                is NewsResult.Success ->
                    setState { copy(isLoading = false, articles = result.articles.toImmutableList()) }
                is NewsResult.Error -> setState { copy(isLoading = false, error = result.reason) }
            }
        }
    }
}
