package com.example.gecbadminapp.UserSideScreens.GECB_Communities

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun SportClubScreen(navController: NavController) {
    CommunityDetailLayout(
        navController = navController,
        title = "Sports Club",
        description = "Promoting physical fitness, sportsmanship, and athletic excellence among students. We organize inter-departmental tournaments, train college teams, and maintain sports facilities.",
        themeColor = Color(0xFF3B82F6), // Blue Theme
        icon = Icons.Default.SportsBaseball,
        members = "200+",
        location = "College Playground",
        events = listOf(
            "Cricket Tournament - 5th Dec",
            "Annual Sports Meet - Jan 2024",
            "Football League - Feb 2024"
        )
    )
}