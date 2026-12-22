package com.vivekpanchal.newshub.ui.common

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Sets status/navigation bar icon color to suit what is behind them. Deliberately has no "restore on
 * dispose": screens overlap while transitioning, so each destination states what it needs instead.
 */
@Composable
fun SystemBarIcons(darkStatusIcons: Boolean, darkNavigationIcons: Boolean, vararg keys: Any?) {
    val window = (LocalContext.current as? Activity)?.window ?: return
    val view = LocalView.current
    LaunchedEffect(darkStatusIcons, darkNavigationIcons, *keys) {
        WindowCompat.getInsetsController(window, view).run {
            isAppearanceLightStatusBars = darkStatusIcons
            isAppearanceLightNavigationBars = darkNavigationIcons
        }
    }
}
