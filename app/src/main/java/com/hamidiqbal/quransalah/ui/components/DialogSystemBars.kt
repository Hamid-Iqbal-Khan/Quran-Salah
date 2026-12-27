package com.hamidiqbal.quransalah.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

/**
 * For full-screen dialogs drawn edge-to-edge (decorFitsSystemWindows = false): keeps the status-bar and
 * navigation-bar icons dark so they stay visible over the app's light pages.
 */
@Composable
fun LightSystemBarsInDialog() {
    val view = LocalView.current
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = true
        controller.isAppearanceLightNavigationBars = true
    }
}
