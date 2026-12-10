/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-20
 */
package com.example.gecbadminapp.presentation.auth.register

data class RegisterUiState(
    val isLoading: Boolean = false
)

sealed interface RegisterEffect {

    data class ShowMessage(val text: String) : RegisterEffect

    data object Registered : RegisterEffect
}
