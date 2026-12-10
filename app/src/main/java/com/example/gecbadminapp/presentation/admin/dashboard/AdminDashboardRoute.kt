/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-09
 */
package com.example.gecbadminapp.presentation.admin.dashboard

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.presentation.common.util.ObserveAsEvents
import com.example.gecbadminapp.presentation.navigation.AdminSection

@Composable
fun AdminDashboardRoute(
    onNavigateToSection: (AdminSection) -> Unit,
    onLoggedOut: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(onBack = onNavigateBack)

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is AdminDashboardEffect.NavigateToSection -> onNavigateToSection(effect.section)
            AdminDashboardEffect.LoggedOut -> onLoggedOut()
        }
    }

    AdminDashboardScreen(
        uiState = uiState,
        onLogoutClick = viewModel::onLogoutClick,
        onLogoutConfirm = viewModel::onLogoutConfirm,
        onLogoutDismiss = viewModel::onLogoutDismiss,
        onSectionClick = viewModel::onSectionClick
    )
}
