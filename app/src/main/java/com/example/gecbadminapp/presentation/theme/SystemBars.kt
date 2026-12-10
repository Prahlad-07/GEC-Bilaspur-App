/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-16
 */
package com.example.gecbadminapp.presentation.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private const val LIGHT_BACKGROUND_THRESHOLD = 0.5f

@Composable
fun SystemBarsEffect(color: Color) {
    val view = LocalView.current
    if (view.isInEditMode) return

    val useDarkIcons = color.luminance() > LIGHT_BACKGROUND_THRESHOLD
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        @Suppress("DEPRECATION")
        window.statusBarColor = color.toArgb()
        @Suppress("DEPRECATION")
        window.navigationBarColor = color.toArgb()
        window.isNavigationBarContrastEnforced = true

        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = useDarkIcons
            isAppearanceLightNavigationBars = useDarkIcons
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
