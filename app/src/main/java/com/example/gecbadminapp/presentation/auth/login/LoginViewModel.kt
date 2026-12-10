/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-06
 */
package com.example.gecbadminapp.presentation.auth.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.domain.repository.AuthRepository
import com.example.gecbadminapp.domain.usecase.auth.SignInResult
import com.example.gecbadminapp.domain.usecase.auth.SignInUseCase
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
class LoginViewModel @Inject constructor(
    private val signIn: SignInUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects: Flow<LoginEffect> = _effects.receiveAsFlow()

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    fun onEmailChange(email: String) {
        this.email = email
    }

    fun onPasswordChange(password: String) {
        this.password = password
    }

    fun onForgotPasswordClick() {
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun onResetDialogDismiss() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun onSendResetLinkClick(enteredEmail: String) {
        val resetEmail = enteredEmail.trim()
        viewModelScope.launch {
            if (resetEmail.isEmpty()) {
                _effects.send(LoginEffect.ShowMessage(MESSAGE_INVALID_RESET_EMAIL))
                return@launch
            }

            _uiState.update { it.copy(showResetDialog = false) }
            val message = authRepository.sendPasswordResetEmail(resetEmail).fold(
                onSuccess = { "Reset link sent to $resetEmail" },
                onFailure = { error -> "Failed: ${error.message}" }
            )
            _effects.send(LoginEffect.ShowMessage(message, long = true))
        }
    }

    fun onSignInClick() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            when (signIn(email, password)) {
                SignInResult.AdminSignedIn -> {
                    _effects.send(LoginEffect.ShowMessage(MESSAGE_ADMIN_SIGNED_IN))
                    _effects.send(LoginEffect.AdminSignedIn)
                }

                SignInResult.UserSignedIn -> {
                    _effects.send(LoginEffect.ShowMessage(MESSAGE_USER_SIGNED_IN))
                    _effects.send(LoginEffect.UserSignedIn)
                }

                SignInResult.InvalidCredentials ->
                    _effects.send(LoginEffect.ShowMessage(MESSAGE_INVALID_CREDENTIALS))

                SignInResult.MissingCredentials ->
                    _effects.send(LoginEffect.ShowMessage(MESSAGE_MISSING_CREDENTIALS))

                SignInResult.NetworkUnavailable ->
                    _effects.send(LoginEffect.ShowMessage(MESSAGE_NETWORK_UNAVAILABLE))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private companion object {
        const val MESSAGE_ADMIN_SIGNED_IN = "Admin login successful"
        const val MESSAGE_USER_SIGNED_IN = "User login successful"
        const val MESSAGE_INVALID_CREDENTIALS = "Invalid credentials"
        const val MESSAGE_MISSING_CREDENTIALS = "Please enter email and password"
        const val MESSAGE_NETWORK_UNAVAILABLE = "No internet connection. Please try again."
        const val MESSAGE_INVALID_RESET_EMAIL = "Please enter a valid email"
    }
}
