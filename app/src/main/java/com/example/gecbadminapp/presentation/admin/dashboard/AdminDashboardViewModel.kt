/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-03
 */
package com.example.gecbadminapp.presentation.admin.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.domain.repository.AuthRepository
import com.example.gecbadminapp.presentation.navigation.AdminSection
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState(menuItems = MENU_ITEMS))
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    private val _effects = Channel<AdminDashboardEffect>(Channel.BUFFERED)
    val effects: Flow<AdminDashboardEffect> = _effects.receiveAsFlow()

    fun onSectionClick(section: AdminSection) {
        sendEffect(AdminDashboardEffect.NavigateToSection(section))
    }

    fun onLogoutClick() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun onLogoutDismiss() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    fun onLogoutConfirm() {
        _uiState.update { it.copy(showLogoutDialog = false) }
        authRepository.signOutAdmin()
        sendEffect(AdminDashboardEffect.LoggedOut)
    }

    private fun sendEffect(effect: AdminDashboardEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        val MENU_ITEMS = listOf(
            AdminMenuItem("1", "Manage Banner", AdminSection.BANNERS, "Upload and manage college banners"),
            AdminMenuItem("2", "Manage Timetable", AdminSection.TIMETABLE, "Organize college timetable"),
            AdminMenuItem("3", "Manage Faculty", AdminSection.FACULTY, "Add and update faculty information"),
            AdminMenuItem("4", "Manage Notices", AdminSection.NOTICES, "Update college details and information"),
            AdminMenuItem("5", "Manage Events", AdminSection.EVENTS, "Create and manage college events")
        )
    }
}
