package com.example.gecbadminapp.UserSideScreens.GECB_Communities

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun GDSC(navController: NavController) {
    CommunityDetailLayout(
        navController = navController,
        title = "GDSC",
        description = "Google Developer Student Clubs are university-based community groups for students interested in Google developer technologies. We learn, build, and grow together by solving real-world problems.",
        themeColor = Color(0xFF06B6D4), // Cyan Theme
        icon = Icons.Default.DeveloperMode,
        members = "80+",
        location = "Innovation Lab",
        events = listOf(
            "Android Study Jams - Dec 2023",
            "Cloud Computing Workshop - Jan 2024",
            "Solution Challenge - Feb 2024"
        )
    )
}