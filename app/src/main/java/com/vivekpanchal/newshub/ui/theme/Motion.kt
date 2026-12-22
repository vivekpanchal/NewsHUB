package com.vivekpanchal.newshub.ui.theme

import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

object MotionTokens {
    const val FAST_MS = 150
    const val MEDIUM_MS = 280
    const val SLOW_MS = 420
}

/**
 * Fade-through pair: what leaves is gone before what arrives becomes legible. A plain cross-fade
 * would show a card's headline and the article's headline on top of each other.
 */
fun fadeThroughIn(): EnterTransition =
    fadeIn(tween(MotionTokens.MEDIUM_MS, delayMillis = FADE_THROUGH_OUT_MS))

fun fadeThroughOut(): ExitTransition = fadeOut(tween(FADE_THROUGH_OUT_MS))

private const val FADE_THROUGH_OUT_MS = 100

/** Feed/card spring: slight overshoot, no bounce-past. Reused across pagers, chip indicators, likes. */
fun <T> newsHubSpring(): SpringSpec<T> = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)

/** Scales content down slightly while pressed, so cards answer the finger before navigation starts. */
@Composable
fun Modifier.pressScale(interactionSource: InteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, newsHubSpring(), label = "pressScale")
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Mirrors the OS "remove animations" accessibility setting (Settings.Global.ANIMATOR_DURATION_SCALE == 0),
 * which is what Android exposes for a user's reduced-motion preference. Composables that animate purely
 * for decoration (pulses, marquees) should skip the animation entirely when this is true.
 *
 * Short-circuits to false under Compose Preview: Layoutlib's stub ContentResolver isn't a reliable
 * source for real device Settings, and previews should show the "live" animated state regardless.
 */
@Composable
fun isReducedMotionEnabled(): Boolean {
    if (LocalInspectionMode.current) return false
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
