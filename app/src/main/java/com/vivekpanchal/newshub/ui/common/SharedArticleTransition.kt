package com.vivekpanchal.newshub.ui.common

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.vivekpanchal.newshub.domain.model.Article
import com.vivekpanchal.newshub.domain.model.stableKey
import com.vivekpanchal.newshub.ui.theme.fadeThroughIn
import com.vivekpanchal.newshub.ui.theme.fadeThroughOut
import com.vivekpanchal.newshub.ui.theme.newsHubSpring

/**
 * What a story image needs to fly between a list and the article screen.
 *
 * [origin] is the tab the story was opened from. The same story can be on screen in two tabs while
 * they cross-fade, and shared-element keys must be unique, so the origin is part of the key.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
data class ArticleTransition(
    val sharedScope: SharedTransitionScope,
    val visibilityScope: AnimatedVisibilityScope,
    val origin: String,
)

/** Null in previews and anywhere outside the nav host; every modifier below is then a plain no-op. */
val LocalArticleTransition = compositionLocalOf<ArticleTransition?> { null }

/** Clips to [corner], morphing from/to [otherCorner] (the far side's corner) as the image flies. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedArticleImage(article: Article, corner: Dp, otherCorner: Dp): Modifier {
    val transition = LocalArticleTransition.current ?: return clip(RoundedCornerShape(corner))
    val animatedCorner by transition.visibilityScope.transition.animateDp(
        transitionSpec = { newsHubSpring() },
        label = "sharedImageCorner",
    ) { state -> if (state == EnterExitState.Visible) corner else otherCorner }

    return with(transition.sharedScope) {
        this@sharedArticleImage
            .sharedElement(
                rememberSharedContentState("${transition.origin}/${article.stableKey}"),
                transition.visibilityScope,
                boundsTransform = { _, _ -> newsHubSpring() },
            )
            // The spring overshoots past 0dp as it settles, and negative corner sizes throw.
            .clip(RoundedCornerShape(animatedCorner.coerceAtLeast(0.dp)))
    }
}

/**
 * For content that sits on top of a shared image. The flying image is drawn in an overlay above the
 * whole screen, so anything meant to stay in front of it has to join that overlay and animate itself.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.aboveSharedImage(
    zIndex: Float = 1f,
    enter: EnterTransition = fadeThroughIn(),
    exit: ExitTransition = fadeThroughOut(),
): Modifier {
    val transition = LocalArticleTransition.current ?: return this
    return with(transition.sharedScope) {
        with(transition.visibilityScope) {
            this@aboveSharedImage
                .renderInSharedTransitionScopeOverlay(zIndexInOverlay = zIndex)
                .animateEnterExit(enter, exit)
        }
    }
}
