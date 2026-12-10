/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-14
 */
package com.example.gecbadminapp.presentation.user.faculty

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal data class FacultyDimens(
    val isTablet: Boolean,
    val gridCells: Int,
    val imageSize: Dp,
    val padding: Dp
)

@Composable
internal fun rememberFacultyDimens(): FacultyDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp.dp
    return remember(width) {
        val isTablet = width >= 600.dp
        FacultyDimens(
            isTablet = isTablet,
            gridCells = if (width >= 840.dp) 4 else if (width >= 600.dp) 3 else 2,
            imageSize = if (isTablet) 100.dp else 80.dp,
            padding = if (isTablet) 24.dp else 16.dp
        )
    }
}
