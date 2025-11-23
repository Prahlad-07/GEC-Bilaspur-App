package com.example.gecbadminapp.UserSideScreens.GECB_Communities

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun NSSscreen(navController: NavController) {
    CommunityDetailLayout(
        navController = navController,
        title = "NSS Unit",
        description = "The National Service Scheme (NSS) provides hands-on experience to young students in delivering community service. We organize blood donation camps, tree plantation drives, and village adoption programs.",
        themeColor = Color(0xFF10B981), // Green Theme
        icon = Icons.Default.VolunteerActivism,
        members = "150+",
        location = "Room 101, Admin Block",
        events = listOf(
            "Blood Donation Camp - 25th Nov",
            "Tree Plantation Drive - 1st Dec",
            "Village Survey - 10th Dec"
        )
    )
}