/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-02
 */
package com.example.gecbadminapp.presentation.auth.login

data class LoginUiState(
    val isLoading: Boolean = false,
    val showResetDialog: Boolean = false
)

sealed interface LoginEffect {

    data class ShowMessage(val text: String, val long: Boolean = false) : LoginEffect

    data object AdminSignedIn : LoginEffect

    data object UserSignedIn : LoginEffect
}
