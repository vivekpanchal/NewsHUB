package com.vivekpanchal.newshub.ui.home

import androidx.lifecycle.viewModelScope
import com.vivekpanchal.newshub.data.repository.NewsRepository
import com.vivekpanchal.newshub.data.repository.NewsResult
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.domain.model.stableKey
import com.vivekpanchal.newshub.util.isRecentEnoughToBeBreaking
import com.vivekpanchal.newshub.util.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val newsRepository: NewsRepository,
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    private var loadJob: Job? = null

    init {
        setIntent(HomeIntent.Load)
    }

    override suspend fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.Load, is HomeIntent.Retry -> loadFeed(currentState.selectedCategory)
            is HomeIntent.CategorySelected -> {
                if (intent.category != currentState.selectedCategory) {
                    setState { copy(selectedCategory = intent.category) }
                    loadFeed(intent.category)
                }
            }
            is HomeIntent.ArticleClicked -> setEffect { HomeEffect.NavigateToDetail(intent.article) }
        }
    }

    // Runs in its own job: intents are handled one at a time, so awaiting the network here would leave
    // the chips unresponsive until the previous category finished loading.
    private fun loadFeed(category: String) {
        loadJob?.cancel()
        setState { copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            when (val result = newsRepository.searchNews(category)) {
                is NewsResult.Success -> {
                    val sections = deriveHomeSections(result.articles)
                    setState {
                        copy(
                            isLoading = false,
                            leadArticles = sections.lead.toImmutableList(),
                            trendingArticles = sections.trending.toImmutableList(),
                            feedArticles = sections.feed.toImmutableList(),
                        )
                    }
                }
                is NewsResult.Error -> setState { copy(isLoading = false, error = result.reason) }
            }
        }
    }
}

internal data class HomeSections(
    val lead: List<Article>,
    val trending: List<Article>,
    val feed: List<Article>,
)

private const val LEAD_COUNT = 5
private const val MAX_BREAKING = 3
private const val TRENDING_COUNT = 5

/**
 * Splits one response into Home's sections, each story landing in exactly one of them. No API flags
 * "breaking" or "trending": lead takes just-published stories first and fills up with ones that have
 * an image (it is a picture-led carousel), and trending is the response's own order.
 */
internal fun deriveHomeSections(articles: List<Article>, now: Instant = Instant.now()): HomeSections {
    val breaking = articles.filter { isRecentEnoughToBeBreaking(it.publishedAt, now = now) }.take(MAX_BREAKING)
    val illustrated = articles.filterNot { it.imageUrl.isNullOrBlank() }
    val lead = (breaking + illustrated + articles).distinctBy { it.stableKey }.take(LEAD_COUNT)

    val leadKeys = lead.mapTo(mutableSetOf()) { it.stableKey }
    val rest = articles.filterNot { it.stableKey in leadKeys }
    return HomeSections(lead, trending = rest.take(TRENDING_COUNT), feed = rest.drop(TRENDING_COUNT))
}
