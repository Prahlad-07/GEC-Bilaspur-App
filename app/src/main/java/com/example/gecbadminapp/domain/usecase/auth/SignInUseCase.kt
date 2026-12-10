/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-02-05
 */
package com.example.gecbadminapp.domain.usecase.auth

import com.example.gecbadminapp.domain.model.AuthErrorType
import com.example.gecbadminapp.domain.model.AuthException
import com.example.gecbadminapp.domain.repository.AuthRepository
import javax.inject.Inject

sealed interface SignInResult {

    data object AdminSignedIn : SignInResult

    data object UserSignedIn : SignInResult

    data object MissingCredentials : SignInResult

    data object InvalidCredentials : SignInResult

    data object NetworkUnavailable : SignInResult
}

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(email: String, password: String): SignInResult {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()

        if (trimmedEmail.isEmpty() || trimmedPassword.isEmpty()) {
            return SignInResult.MissingCredentials
        }
        if (authRepository.signInAsAdmin(trimmedEmail, trimmedPassword)) {
            return SignInResult.AdminSignedIn
        }
        return authRepository.signInAsUser(trimmedEmail, trimmedPassword).fold(
            onSuccess = { SignInResult.UserSignedIn },
            onFailure = { error ->
                if ((error as? AuthException)?.type == AuthErrorType.NETWORK) {
                    SignInResult.NetworkUnavailable
                } else {
                    SignInResult.InvalidCredentials
                }
            }
        )
    }
}
