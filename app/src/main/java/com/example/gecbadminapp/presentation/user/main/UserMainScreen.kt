/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-13
 */
package com.example.gecbadminapp.presentation.user.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.gecbadminapp.R
import com.example.gecbadminapp.presentation.navigation.UserDestination
import com.example.gecbadminapp.presentation.navigation.UserNavHost
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.user.main.components.AppDrawer
import com.example.gecbadminapp.presentation.user.main.components.FloatingBottomBar
import com.example.gecbadminapp.presentation.user.main.components.GradientTopBar
import kotlinx.coroutines.launch

private val bottomItems = listOf(
    BottomBarItem("Home", R.drawable.home, UserDestination.Home.route),
    BottomBarItem("Faculty", R.drawable.faculty, UserDestination.Faculty.route),
    BottomBarItem("Community", R.drawable.group, UserDestination.Community.route),
    BottomBarItem("Developer", R.drawable.coding, UserDestination.Developer.route)
)

private val drawerItems = listOf(
    DrawerItem("Website", R.drawable.website, DrawerItemType.ExternalLink),
    DrawerItem("Notice", R.drawable.notice, DrawerItemType.Navigation(UserDestination.Notice.route)),
    DrawerItem("Timetable", R.drawable.timetable, DrawerItemType.Navigation(UserDestination.Timetable.route)),
    DrawerItem("Contact", R.drawable.contact, DrawerItemType.Navigation(UserDestination.Contact.route))
)

@Composable
internal fun UserMainScreen(
    uiState: UserMainUiState,
    onWebsiteClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val innerNavController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                firstName = uiState.firstName,
                items = drawerItems,
                onItemClick = { item ->
                    scope.launch { drawerState.close() }
                    when (val type = item.type) {
                        DrawerItemType.ExternalLink -> onWebsiteClick()
                        is DrawerItemType.Navigation -> innerNavController.navigateFromDrawer(type.route)
                        DrawerItemType.Action -> Unit
                    }
                },
                onSignOutClick = onSignOutClick
            )
        },
        content = {
            Scaffold(
                containerColor = Color.White,
                topBar = {
                    GradientTopBar(
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onSettingsClick = { innerNavController.navigateToSettings() }
                    )
                },
                bottomBar = {
                    FloatingBottomBar(
                        navController = innerNavController,
                        items = bottomItems,
                        onItemClick = { route -> innerNavController.navigateFromBottomBar(route) }
                    )
                }
            ) { padding ->
                UserNavHost(
                    navController = innerNavController,
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .background(SurfaceSoft)
                )
            }
        }
    )
}

private fun NavHostController.navigateFromBottomBar(route: String) {
    val isHome = route == UserDestination.Home.route

    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = !isHome
        }
        launchSingleTop = true
        restoreState = !isHome
    }
}

private fun NavHostController.navigateFromDrawer(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

private fun NavHostController.navigateToSettings() {
    navigate(UserDestination.Settings.route) {
        launchSingleTop = true
    }
}
