package com.example.gecbadminapp.UserSideScreens.GECB_Communities

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun int64_t(navController: NavController) {
    CommunityDetailLayout(
        navController = navController,
        title = "int_64t",
        description = "The official coding club of GECB. We are a community of passionate programmers, developers, and tech enthusiasts dedicated to mastering Data Structures, Algorithms, and Competitive Programming.",
        themeColor = Color(0xFF8B5CF6), // Purple Theme
        icon = Icons.Default.Code,
        members = "120+",
        location = "Computer Lab 2",
        events = listOf(
            "Hackathon 2023 - 20th Nov",
            "DSA Bootcamp - Every Weekend",
            "Web Dev Workshop - 5th Dec"
        )
    )
}