/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-17
 */
package com.example.gecbadminapp.presentation.auth.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.showToast
import com.example.gecbadminapp.presentation.common.util.ObserveAsEvents

@Composable
fun LoginRoute(
    onNavigateToRegister: () -> Unit,
    onAdminSignedIn: () -> Unit,
    onUserSignedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is LoginEffect.ShowMessage -> context.showToast(effect.text, effect.long)
            LoginEffect.AdminSignedIn -> onAdminSignedIn()
            LoginEffect.UserSignedIn -> onUserSignedIn()
        }
    }

    LoginScreen(
        uiState = uiState,
        email = viewModel.email,
        password = viewModel.password,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onForgotPasswordClick = viewModel::onForgotPasswordClick,
        onResetDialogDismiss = viewModel::onResetDialogDismiss,
        onSendResetLinkClick = viewModel::onSendResetLinkClick,
        onSignInClick = viewModel::onSignInClick,
        onNavigateToRegister = { if (!uiState.isLoading) onNavigateToRegister() }
    )
}
