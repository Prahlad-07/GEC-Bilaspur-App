/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-20
 */
package com.example.gecbadminapp.presentation.user.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal data class HomeDimens(
    val paddingSmall: Dp,
    val paddingMedium: Dp,
    val paddingLarge: Dp,
    val bannerHeight: Dp,
    val gridCells: Int,
    val titleSize: Int,
    val bodySize: Int
)

@Composable
internal fun rememberHomeDimens(): HomeDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp.dp
    val isTablet = width >= 600.dp

    return remember(width) {
        HomeDimens(
            paddingSmall = if (isTablet) 12.dp else 8.dp,
            paddingMedium = if (isTablet) 24.dp else 16.dp,
            paddingLarge = if (isTablet) 32.dp else 24.dp,
            bannerHeight = if (isTablet) 280.dp else 200.dp,
            gridCells = if (width >= 840.dp) 4 else if (width >= 600.dp) 3 else 2,
            titleSize = if (isTablet) 26 else 22,
            bodySize = if (isTablet) 16 else 14
        )
    }
}
