package com.example.gecbadminapp.UserSideScreens.GECB_Communities

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun topCellScreen(navController: NavController) {
    CommunityDetailLayout(
        navController = navController,
        title = "TPO Cell",
        description = "The Training and Placement Office bridges the gap between students and industry. We provide career guidance, resume building workshops, soft skills training, and facilitate campus placements.",
        themeColor = Color(0xFFF59E0B), // Amber/Orange Theme
        icon = Icons.Default.Work,
        members = "50+",
        location = "Placement Cell Office",
        events = listOf(
            "Resume Building Session - 18th Nov",
            "Mock Interviews - 2nd Dec",
            "TCS Recruitment Drive - 15th Dec"
        )
    )
}