/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-31
 */
package com.example.gecbadminapp.presentation.auth.register

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.showToast
import com.example.gecbadminapp.presentation.common.util.ObserveAsEvents

@Composable
fun RegisterRoute(
    onNavigateToLogin: () -> Unit,
    onRegistered: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is RegisterEffect.ShowMessage -> context.showToast(effect.text)
            RegisterEffect.Registered -> onRegistered()
        }
    }

    RegisterScreen(
        uiState = uiState,
        form = viewModel.form,
        onFirstNameChange = viewModel::onFirstNameChange,
        onLastNameChange = viewModel::onLastNameChange,
        onGraduationYearChange = viewModel::onGraduationYearChange,
        onPassoutYearChange = viewModel::onPassoutYearChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onRegisterClick = viewModel::onRegisterClick,
        onNavigateToLogin = { if (!uiState.isLoading) onNavigateToLogin() }
    )
}
