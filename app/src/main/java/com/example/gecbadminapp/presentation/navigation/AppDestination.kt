/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-17
 */
package com.example.gecbadminapp.presentation.navigation

sealed class AppDestination(val route: String) {

    data object Splash : AppDestination("splash")

    data object Login : AppDestination("login")

    data object Register : AppDestination("register")

    data object UserMain : AppDestination("bottom_nav")

    data object AdminDashboard : AppDestination("admin_dashboard")

    data object ManageBanner : AppDestination("manage_banner")

    data object ManageTimetable : AppDestination("manage_timetable")

    data object ManageFaculty : AppDestination("manage_faculty")

    data object ManageNotice : AppDestination("manage_notice")

    data object ManageEvents : AppDestination("manage_events")

    data object ManageClub : AppDestination("manage_club/{clubId}") {
        const val ARG_CLUB_ID = "clubId"

        fun createRoute(clubId: String): String = "manage_club/$clubId"
    }
}

sealed class UserDestination(val route: String) {

    data object Home : UserDestination("home")

    data object Faculty : UserDestination("faculty")

    data object Community : UserDestination("community")

    data object Developer : UserDestination("about_us")

    data object Settings : UserDestination("settings")

    data object Notice : UserDestination("notice")

    data object Timetable : UserDestination("timetable")

    data object Contact : UserDestination("contact")

    data object CommunityDetail : UserDestination("community_detail/{communityId}") {
        const val ARG_COMMUNITY_ID = "communityId"

        fun createRoute(communityId: String): String = "community_detail/$communityId"
    }
}

enum class AdminSection {
    BANNERS,
    TIMETABLE,
    FACULTY,
    NOTICES,
    EVENTS
}
