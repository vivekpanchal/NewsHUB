package com.vivekpanchal.newshub.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.ui.common.ArticleTransition
import com.vivekpanchal.newshub.ui.common.ConnectivityViewModel
import com.vivekpanchal.newshub.ui.common.LocalArticleTransition
import com.vivekpanchal.newshub.ui.common.NoConnectionBanner
import com.vivekpanchal.newshub.ui.favorites.FavoritesScreen
import com.vivekpanchal.newshub.ui.home.HomeScreen
import com.vivekpanchal.newshub.ui.search.SearchScreen
import com.vivekpanchal.newshub.ui.theme.fadeThroughIn
import com.vivekpanchal.newshub.ui.theme.fadeThroughOut
import com.vivekpanchal.newshub.ui.theme.newsHubSpring
import com.vivekpanchal.newshub.ui.yourfeed.YourFeedScreen

/** Tab order, so switching tabs slides content the way the tab bar reads. */
private val TAB_ORDER =
    listOf(MainTabRoutes.HOME, MainTabRoutes.YOUR_FEED, MainTabRoutes.FAVORITES, MainTabRoutes.SEARCH)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainScreen(
    sharedScope: SharedTransitionScope,
    visibilityScope: AnimatedVisibilityScope,
    onArticleClick: (article: Article, origin: String) -> Unit,
    connectivityViewModel: ConnectivityViewModel = hiltViewModel(),
) {
    val tabNavController: NavHostController = rememberNavController()
    val isConnected by connectivityViewModel.isConnected.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = { NewsHubBottomNavBar(tabNavController) },
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            NoConnectionBanner(visible = !isConnected)
            NavHost(
                navController = tabNavController,
                startDestination = MainTabRoutes.HOME,
                modifier = Modifier.weight(1f),
                enterTransition = {
                    fadeThroughIn() +
                        slideInHorizontally(newsHubSpring()) { width -> tabDirection() * width / TAB_SLIDE_FRACTION }
                },
                exitTransition = { fadeThroughOut() },
            ) {
                fun tab(route: String, content: @Composable (onClick: (Article) -> Unit) -> Unit) = composable(route) {
                    CompositionLocalProvider(
                        LocalArticleTransition provides ArticleTransition(sharedScope, visibilityScope, route),
                    ) {
                        content { article -> onArticleClick(article, route) }
                    }
                }
                tab(MainTabRoutes.HOME) { onClick -> HomeScreen(onArticleClick = onClick) }
                tab(MainTabRoutes.YOUR_FEED) { onClick -> YourFeedScreen(onArticleClick = onClick) }
                tab(MainTabRoutes.FAVORITES) { onClick -> FavoritesScreen(onArticleClick = onClick) }
                tab(MainTabRoutes.SEARCH) { onClick -> SearchScreen(onArticleClick = onClick) }
            }
        }
    }
}

private const val TAB_SLIDE_FRACTION = 10

/** 1 when moving to a tab further along the bar, -1 when moving back. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabDirection(): Int {
    val from = TAB_ORDER.indexOf(initialState.destination.route)
    val to = TAB_ORDER.indexOf(targetState.destination.route)
    return if (to >= from) 1 else -1
}
