/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-19
 */
package com.example.gecbadminapp.presentation.user.settings

import androidx.lifecycle.ViewModel
import com.example.gecbadminapp.BuildConfig
import com.example.gecbadminapp.domain.model.UserAccount
import com.example.gecbadminapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val GUEST_EMAIL = "Guest User"
private const val DEFAULT_PROFILE_NAME = "GECB User"

@HiltViewModel
class SettingsViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(authRepository.getCurrentUser().toUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
}

private fun UserAccount?.toUiState(): SettingsUiState =
    SettingsUiState(
        email = this?.email ?: GUEST_EMAIL,
        profileName = this?.displayName ?: DEFAULT_PROFILE_NAME,
        versionText = "v${BuildConfig.VERSION_NAME} (Stable)"
    )
