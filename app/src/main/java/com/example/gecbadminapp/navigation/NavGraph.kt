package com.example.gecbadminapp.navigation

import Routes
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gecbadminapp.AdminSideScreens.Screens.*
import com.example.gecbadminapp.AdminSideScreens.Screens.Club.ManageCulturalClub
import com.example.gecbadminapp.AdminSideScreens.Screens.Club.ManageGDSC
import com.example.gecbadminapp.AdminSideScreens.Screens.Club.ManageINT64_T
import com.example.gecbadminapp.AdminSideScreens.Screens.Club.ManageNSS
import com.example.gecbadminapp.AdminSideScreens.Screens.Club.ManageSportClub
import com.example.gecbadminapp.AdminSideScreens.Screens.Club.ManageTpoCell
import com.example.gecbadminapp.UserSideScreens.*
import com.example.gecbadminapp.UserSideScreens.GECB_Communities.CommunityScreen
import com.example.gecbadminapp.UserSideScreens.GECB_Communities.*
import com.google.firebase.auth.FirebaseAuth

@Composable
fun NavGraph(navController: NavHostController) {

    // 👉 Decide start screen based on saved state
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
    val isAdmin = sharedPref.getBoolean("isAdmin", false)

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val startDestination = when {
        isAdmin -> Routes.AdminDashBoard.route      // admin logged in
        currentUser != null -> Routes.BottomNav.route // normal user logged in
        else -> Routes.Login.route                  // no one logged in
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ========================================================================
        // AUTHENTICATION & SPLASH
        // ========================================================================
        composable(Routes.Splash.route) {
            SplashScreen(navController)
        }

        composable(Routes.Login.route) {
            LoginScreen(navController)
        }

        composable(Routes.Register.route) {
            RegisterScreen(navController)
        }

        // ========================================================================
        // USER SIDE SCREENS
        // ========================================================================
        composable(Routes.BottomNav.route) {
            BottomNav(navController)
        }

        composable(Routes.Home.route) { Home() }

        composable(Routes.Faculty.route) { Faculty() }

        // Pass navController to handle clicks on community cards
        composable(Routes.Community.route) {
            CommunityScreen(navController = navController)
        }

        // FIX: Pass onNavigateBack to Developer screen
        composable(Routes.AboutUs.route) {
            Developer(onNavigateBack = { navController.navigateUp() })
        }

        composable(Routes.Website.route) { WebsiteScreen() }

        composable(Routes.Notice.route) { NoticeScreen() }

        composable(Routes.Timetable.route) { TimetableScreen() }

        composable(Routes.Contact.route) { ContactScreen() }

        // ========================================================================
        // COMMUNITY DETAIL SCREENS (USER SIDE)
        // ========================================================================
        composable("nss_detail") { NSSscreen(navController) }
        composable("sports_detail") { SportClubScreen(navController) }
        composable("cultural_detail") { CulturalClubScreen(navController) }
        composable("int64t_detail") { int64_t(navController) }
        composable("tpo_detail") { topCellScreen(navController) }
        composable("gdsc_detail") { GDSC(navController) }

        // ========================================================================
        // ADMIN SIDE SCREENS
        // ========================================================================
        composable(Routes.AdminDashBoard.route) {
            AdminDashBoard(navController)
        }

        composable(Routes.ManageTimetable.route) {
            ManageTimetableScreen()
        }

        composable(Routes.ManageBanner.route) {
            ManageBanner(navController)
        }

        composable(Routes.manageNotice.route) {
            ManageNotice()
        }

        composable(Routes.ManageFaculty.route) {
            ManageFaculty()
        }

        composable(Routes.ManageEvents.route) {
            ManageEvents(navController)
        }

        // ========================================================================
        // ADMIN COMMUNITY MANAGEMENT (CRUD)
        // ========================================================================
        composable("ManageNSS") { ManageNSS() }
        composable("ManageINT64_T") { ManageINT64_T() }
        composable("ManageCulturalClub") { ManageCulturalClub() }
        composable("ManageSportClub") { ManageSportClub() }
        composable("ManageTpoCell") { ManageTpoCell() }
        composable("ManageGDSC") { ManageGDSC() }

        // ========================================================================
        // SETTINGS
        // ========================================================================
        composable(Routes.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToDeveloper = { navController.navigate(Routes.AboutUs.route) } // FIX: Added this
            )
        }
    }
}