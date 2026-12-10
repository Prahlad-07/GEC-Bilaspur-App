/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-22
 */
package com.example.gecbadminapp.presentation.auth.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.domain.model.RegistrationForm
import com.example.gecbadminapp.domain.usecase.auth.RegisterUserUseCase
import com.example.gecbadminapp.domain.usecase.auth.RegistrationResult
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
class RegisterViewModel @Inject constructor(
    private val registerUser: RegisterUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effects = Channel<RegisterEffect>(Channel.BUFFERED)
    val effects: Flow<RegisterEffect> = _effects.receiveAsFlow()

    var form by mutableStateOf(RegistrationForm())
        private set

    fun onFirstNameChange(firstName: String) {
        form = form.copy(firstName = firstName)
    }

    fun onLastNameChange(lastName: String) {
        form = form.copy(lastName = lastName)
    }

    fun onGraduationYearChange(graduationYear: String) {
        form = form.copy(graduationYear = graduationYear)
    }

    fun onPassoutYearChange(passoutYear: String) {
        form = form.copy(passoutYear = passoutYear)
    }

    fun onEmailChange(email: String) {
        form = form.copy(email = email)
    }

    fun onPasswordChange(password: String) {
        form = form.copy(password = password)
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        form = form.copy(confirmPassword = confirmPassword)
    }

    fun onRegisterClick() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            when (val result = registerUser(form)) {
                RegistrationResult.IncompleteForm ->
                    _effects.send(RegisterEffect.ShowMessage(MESSAGE_INCOMPLETE_FORM))

                RegistrationResult.PasswordMismatch ->
                    _effects.send(RegisterEffect.ShowMessage(MESSAGE_PASSWORD_MISMATCH))

                RegistrationResult.PasswordHasOuterSpaces ->
                    _effects.send(RegisterEffect.ShowMessage(MESSAGE_PASSWORD_OUTER_SPACES))

                RegistrationResult.Success -> {
                    _effects.send(RegisterEffect.ShowMessage(MESSAGE_REGISTRATION_SUCCESS))
                    _effects.send(RegisterEffect.Registered)
                }

                is RegistrationResult.Failure ->
                    _effects.send(RegisterEffect.ShowMessage(result.message ?: MESSAGE_REGISTRATION_FAILED))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private companion object {
        const val MESSAGE_INCOMPLETE_FORM = "Please fill all fields properly"
        const val MESSAGE_PASSWORD_MISMATCH = "Passwords do not match"
        const val MESSAGE_PASSWORD_OUTER_SPACES = "Password cannot start or end with a space"
        const val MESSAGE_REGISTRATION_SUCCESS = "Registration successful! Welcome to GECB"
        const val MESSAGE_REGISTRATION_FAILED = "Registration failed"
    }
}
