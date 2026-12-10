/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-04
 */
package com.example.gecbadminapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.gecbadminapp.presentation.user.community.CommunityRoute
import com.example.gecbadminapp.presentation.user.community.detail.CommunityDetailRoute
import com.example.gecbadminapp.presentation.user.contact.ContactRoute
import com.example.gecbadminapp.presentation.user.developer.DeveloperRoute
import com.example.gecbadminapp.presentation.user.faculty.FacultyRoute
import com.example.gecbadminapp.presentation.user.home.HomeRoute
import com.example.gecbadminapp.presentation.user.notice.NoticeRoute
import com.example.gecbadminapp.presentation.user.settings.SettingsRoute
import com.example.gecbadminapp.presentation.user.timetable.TimetableRoute

@Composable
fun UserNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = UserDestination.Home.route,
        modifier = modifier
    ) {
        composable(UserDestination.Home.route) {
            HomeRoute()
        }

        composable(UserDestination.Faculty.route) {
            FacultyRoute()
        }

        composable(UserDestination.Community.route) {
            CommunityRoute(
                onCommunityClick = { communityId ->
                    navController.navigate(UserDestination.CommunityDetail.createRoute(communityId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = UserDestination.CommunityDetail.route,
            arguments = listOf(
                navArgument(UserDestination.CommunityDetail.ARG_COMMUNITY_ID) { type = NavType.StringType }
            )
        ) {
            CommunityDetailRoute(onNavigateBack = { navController.navigateUp() })
        }

        composable(UserDestination.Developer.route) {
            DeveloperRoute(onNavigateBack = { navController.popBackStack() })
        }

        composable(UserDestination.Settings.route) {
            SettingsRoute(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDeveloper = {
                    navController.navigate(UserDestination.Developer.route) { launchSingleTop = true }
                }
            )
        }

        composable(UserDestination.Notice.route) {
            NoticeRoute()
        }

        composable(UserDestination.Timetable.route) {
            TimetableRoute()
        }

        composable(UserDestination.Contact.route) {
            ContactRoute()
        }
    }
}
