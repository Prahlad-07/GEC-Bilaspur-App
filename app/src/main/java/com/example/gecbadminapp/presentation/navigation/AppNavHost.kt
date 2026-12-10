/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-18
 */
package com.example.gecbadminapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gecbadminapp.domain.model.SessionType
import com.example.gecbadminapp.presentation.admin.banner.ManageBannerRoute
import com.example.gecbadminapp.presentation.admin.dashboard.AdminDashboardRoute
import com.example.gecbadminapp.presentation.admin.events.ManageEventsRoute
import com.example.gecbadminapp.presentation.admin.events.club.ManageClubRoute
import com.example.gecbadminapp.presentation.admin.faculty.ManageFacultyRoute
import com.example.gecbadminapp.presentation.admin.notice.ManageNoticeRoute
import com.example.gecbadminapp.presentation.admin.timetable.ManageTimetableRoute
import com.example.gecbadminapp.presentation.auth.login.LoginRoute
import com.example.gecbadminapp.presentation.auth.register.RegisterRoute
import com.example.gecbadminapp.presentation.splash.SplashRoute
import com.example.gecbadminapp.presentation.user.main.UserMainRoute

@Composable
fun AppNavHost(
    startDestination: AppDestination,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier
    ) {
        composable(AppDestination.Splash.route) {
            SplashRoute(
                onSessionResolved = { sessionType ->
                    navController.navigate(sessionType.toDestination().route) {
                        popUpTo(AppDestination.Splash.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppDestination.Login.route) {
            LoginRoute(
                onNavigateToRegister = {
                    navController.navigate(AppDestination.Register.route) { launchSingleTop = true }
                },
                onAdminSignedIn = {
                    navController.navigate(AppDestination.AdminDashboard.route) {
                        popUpTo(AppDestination.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onUserSignedIn = {
                    navController.navigate(AppDestination.UserMain.route) {
                        popUpTo(AppDestination.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppDestination.Register.route) {
            RegisterRoute(
                onNavigateToLogin = { navController.returnToLogin() },
                onRegistered = { navController.returnToLogin() }
            )
        }

        composable(AppDestination.UserMain.route) {
            UserMainRoute(
                onSignedOut = { navController.restartAtLogin() }
            )
        }

        composable(AppDestination.AdminDashboard.route) {
            AdminDashboardRoute(
                onNavigateToSection = { section ->
                    navController.navigate(section.toDestination().route) { launchSingleTop = true }
                },
                onLoggedOut = { navController.restartAtLogin() },
                onNavigateBack = {
                    navController.navigate(AppDestination.Login.route) {
                        popUpTo(AppDestination.AdminDashboard.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppDestination.ManageBanner.route) {
            ManageBannerRoute(onNavigateBack = { navController.navigateUp() })
        }

        composable(AppDestination.ManageTimetable.route) {
            ManageTimetableRoute()
        }

        composable(AppDestination.ManageFaculty.route) {
            ManageFacultyRoute()
        }

        composable(AppDestination.ManageNotice.route) {
            ManageNoticeRoute()
        }

        composable(AppDestination.ManageEvents.route) {
            ManageEventsRoute(
                onClubClick = { clubId ->
                    navController.navigate(AppDestination.ManageClub.createRoute(clubId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = AppDestination.ManageClub.route,
            arguments = listOf(
                navArgument(AppDestination.ManageClub.ARG_CLUB_ID) { type = NavType.StringType }
            )
        ) {
            ManageClubRoute()
        }
    }
}

private fun SessionType.toDestination(): AppDestination =
    when (this) {
        SessionType.ADMIN -> AppDestination.AdminDashboard
        SessionType.USER -> AppDestination.UserMain
        SessionType.NONE -> AppDestination.Login
    }

private fun AdminSection.toDestination(): AppDestination =
    when (this) {
        AdminSection.BANNERS -> AppDestination.ManageBanner
        AdminSection.TIMETABLE -> AppDestination.ManageTimetable
        AdminSection.FACULTY -> AppDestination.ManageFaculty
        AdminSection.NOTICES -> AppDestination.ManageNotice
        AdminSection.EVENTS -> AppDestination.ManageEvents
    }

private fun NavHostController.returnToLogin() {
    if (!popBackStack(AppDestination.Login.route, inclusive = false)) {
        navigate(AppDestination.Login.route) {
            popUpTo(AppDestination.Register.route) { inclusive = true }
            launchSingleTop = true
        }
    }
}

private fun NavHostController.restartAtLogin() {
    navigate(AppDestination.Login.route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
