package com.vivekpanchal.newshub.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vivekpanchal.newshub.ui.common.ArticleTransition
import com.vivekpanchal.newshub.ui.common.LocalArticleTransition
import com.vivekpanchal.newshub.ui.common.SystemBarIcons
import com.vivekpanchal.newshub.ui.detail.NewsDetailScreen
import com.vivekpanchal.newshub.ui.onboarding.OnboardingScreen
import com.vivekpanchal.newshub.ui.splash.SplashScreen
import com.vivekpanchal.newshub.ui.theme.fadeThroughIn
import com.vivekpanchal.newshub.ui.theme.fadeThroughOut

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NewsHubNavHost(navController: NavHostController = rememberNavController()) {
    // Wraps every destination so a story's image can travel between a feed and the article screen.
    SharedTransitionLayout(Modifier.background(MaterialTheme.colorScheme.background)) {
        NewsHubNavGraph(navController, sharedScope = this)
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun NewsHubNavGraph(navController: NavHostController, sharedScope: SharedTransitionScope) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val darkIcons = MaterialTheme.colorScheme.background.luminance() > 0.5f
    when (currentRoute) {
        NavRoutes.SPLASH, NavRoutes.ONBOARDING ->
            SystemBarIcons(darkStatusIcons = false, darkNavigationIcons = false, currentRoute)
        NavRoutes.MAIN ->
            SystemBarIcons(darkStatusIcons = darkIcons, darkNavigationIcons = darkIcons, currentRoute)
        // The article screen picks its own: they change as its hero image scrolls away.
    }

    NavHost(
        navController = navController,
        startDestination = NavRoutes.SPLASH,
        enterTransition = { fadeThroughIn() },
        exitTransition = { fadeThroughOut() },
    ) {
        composable(NavRoutes.SPLASH) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(NavRoutes.ONBOARDING) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToMain = {
                    navController.navigate(NavRoutes.MAIN) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(NavRoutes.ONBOARDING) {
            OnboardingScreen(
                onNavigateToMain = {
                    navController.navigate(NavRoutes.MAIN) {
                        popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }
        composable(NavRoutes.MAIN) {
            MainScreen(
                sharedScope = sharedScope,
                visibilityScope = this,
                onArticleClick = { article, origin ->
                    // singleTop: a fast double tap must not stack the same story twice.
                    navController.navigate(NavRoutes.detail(article, origin)) { launchSingleTop = true }
                },
            )
        }
        composable(
            route = NavRoutes.DETAIL_PATTERN,
            arguments = listOf(
                navArgument(NavRoutes.DETAIL_ARG) {
                    @Suppress("UNCHECKED_CAST")
                    type = ArticleNavType as NavType<Any?>
                },
                navArgument(NavRoutes.DETAIL_ORIGIN_ARG) {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { entry ->
            val origin = entry.arguments?.getString(NavRoutes.DETAIL_ORIGIN_ARG).orEmpty()
            CompositionLocalProvider(
                LocalArticleTransition provides ArticleTransition(sharedScope, this, origin),
            ) {
                NewsDetailScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
