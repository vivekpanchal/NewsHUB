package com.vivekpanchal.newshub.ui.navigation

import com.vivekpanchal.newshub.domain.model.Article

object NavRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
    const val DETAIL_PATTERN = "detail/{article}?origin={origin}"
    const val DETAIL_ARG = "article"
    const val DETAIL_ORIGIN_ARG = "origin"

    /** [origin] is the tab the story was tapped in, so its image can fly from (and back to) that card. */
    fun detail(article: Article, origin: String): String =
        "detail/${ArticleNavType.serializeAsValue(article)}?origin=$origin"
}

object MainTabRoutes {
    const val HOME = "home"
    const val YOUR_FEED = "your_feed"
    const val FAVORITES = "favorites"
    const val SEARCH = "search"
}
