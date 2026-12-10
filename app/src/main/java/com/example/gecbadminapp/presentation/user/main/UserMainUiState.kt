/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-03
 */
package com.example.gecbadminapp.presentation.user.main

import androidx.annotation.DrawableRes

data class UserMainUiState(
    val displayName: String? = null
) {
    val firstName: String?
        get() = displayName
            ?.trim()
            ?.takeWhile { !it.isWhitespace() }
            ?.takeIf { it.isNotEmpty() }
}

sealed interface UserMainEffect {

    data object SignedOut : UserMainEffect
}

internal data class BottomBarItem(
    val label: String,
    @DrawableRes val iconRes: Int,
    val route: String
)

internal sealed interface DrawerItemType {

    data class Navigation(val route: String) : DrawerItemType

    data object ExternalLink : DrawerItemType

    data object Action : DrawerItemType
}

internal data class DrawerItem(
    val title: String,
    @DrawableRes val iconRes: Int,
    val type: DrawerItemType
)
