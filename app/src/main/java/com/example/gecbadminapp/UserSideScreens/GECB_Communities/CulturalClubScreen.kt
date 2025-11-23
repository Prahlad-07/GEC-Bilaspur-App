package com.example.gecbadminapp.UserSideScreens.GECB_Communities

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicVideo
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun CulturalClubScreen(navController: NavController) {
    CommunityDetailLayout(
        navController = navController,
        title = "Cultural Club",
        description = "The heart of artistic expression in our college. We celebrate music, dance, drama, and fine arts, providing a platform for students to showcase their talents during festivals like 'Utsav' and independence day celebrations.",
        themeColor = Color(0xFFEF4444), // Red Theme
        icon = Icons.Default.MusicVideo,
        members = "180+",
        location = "Auditorium",
        events = listOf(
            "Diwali Celebration - 12th Nov",
            "Talent Hunt 2023 - 15th Dec",
            "Annual Fest 'Utsav' - March 2024"
        )
    )
}