/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-02-06
 */
package com.example.gecbadminapp.domain.usecase.auth

import com.example.gecbadminapp.domain.model.RegistrationForm
import com.example.gecbadminapp.domain.repository.AuthRepository
import javax.inject.Inject

sealed interface RegistrationResult {

    data object Success : RegistrationResult

    data object IncompleteForm : RegistrationResult

    data object PasswordMismatch : RegistrationResult

    data object PasswordHasOuterSpaces : RegistrationResult

    data class Failure(val message: String?) : RegistrationResult
}

class RegisterUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(form: RegistrationForm): RegistrationResult {
        validate(form)?.let { return it }

        val displayName = "${form.firstName.trim()} ${form.lastName.trim()}"
        return authRepository.register(form.email.trim(), form.password, displayName).fold(
            onSuccess = { RegistrationResult.Success },
            onFailure = { RegistrationResult.Failure(it.message) }
        )
    }

    fun validate(form: RegistrationForm): RegistrationResult? =
        when {
            form.firstName.isBlank() ||
                form.lastName.isBlank() ||
                form.email.isBlank() ||
                form.graduationYear.isBlank() ||
                form.passoutYear.isBlank() ||
                form.password.length < MIN_PASSWORD_LENGTH -> RegistrationResult.IncompleteForm

            form.password != form.confirmPassword -> RegistrationResult.PasswordMismatch

            form.password != form.password.trim() -> RegistrationResult.PasswordHasOuterSpaces

            else -> null
        }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
