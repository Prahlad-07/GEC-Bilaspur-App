/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-01
 */
package com.example.gecbadminapp.presentation.admin.dashboard

import com.example.gecbadminapp.presentation.navigation.AdminSection

data class AdminDashboardUiState(
    val adminName: String = "Admin",
    val showLogoutDialog: Boolean = false,
    val menuItems: List<AdminMenuItem> = emptyList()
)

data class AdminMenuItem(
    val id: String,
    val title: String,
    val section: AdminSection,
    val description: String
)

sealed interface AdminDashboardEffect {

    data class NavigateToSection(val section: AdminSection) : AdminDashboardEffect

    data object LoggedOut : AdminDashboardEffect
}
