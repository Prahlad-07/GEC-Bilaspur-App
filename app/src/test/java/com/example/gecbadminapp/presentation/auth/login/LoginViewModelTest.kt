/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-07-01
 */
package com.example.gecbadminapp.presentation.auth.login

import com.example.gecbadminapp.domain.model.AuthErrorType
import com.example.gecbadminapp.domain.model.AuthException
import com.example.gecbadminapp.domain.usecase.auth.SignInUseCase
import com.example.gecbadminapp.testing.FakeAuthRepository
import com.example.gecbadminapp.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val viewModel by lazy { LoginViewModel(SignInUseCase(authRepository), authRepository) }

    @Test
    fun emptyCredentialsShowAMessageAndNeverReachTheServer() = runTest {
        viewModel.onSignInClick()

        assertEquals(
            LoginEffect.ShowMessage("Please enter email and password"),
            viewModel.effects.first()
        )
        assertTrue(authRepository.adminSignInAttempts.isEmpty())
        assertTrue(authRepository.userSignInAttempts.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun adminCredentialsOpenTheDashboard() = runTest {
        authRepository.adminEmail = "admin@gecb.ac.in"
        authRepository.adminPassword = "secret"
        viewModel.onEmailChange("  admin@gecb.ac.in ")
        viewModel.onPasswordChange("secret")

        viewModel.onSignInClick()

        assertEquals(
            listOf(LoginEffect.ShowMessage("Admin login successful"), LoginEffect.AdminSignedIn),
            viewModel.effects.take(2).toList()
        )
        assertTrue(authRepository.userSignInAttempts.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun studentCredentialsOpenTheUserArea() = runTest {
        viewModel.onEmailChange("student@gecb.ac.in")
        viewModel.onPasswordChange("secret1")

        viewModel.onSignInClick()

        assertEquals(
            listOf(LoginEffect.ShowMessage("User login successful"), LoginEffect.UserSignedIn),
            viewModel.effects.take(2).toList()
        )
        assertEquals(
            listOf(FakeAuthRepository.Credentials("student@gecb.ac.in", "secret1")),
            authRepository.userSignInAttempts
        )
    }

    @Test
    fun rejectedCredentialsShowInvalidCredentials() = runTest {
        authRepository.userSignInResult = Result.failure(
            AuthException(AuthErrorType.INVALID_CREDENTIALS, "The password is invalid")
        )
        viewModel.onEmailChange("student@gecb.ac.in")
        viewModel.onPasswordChange("wrong-password")

        viewModel.onSignInClick()

        assertEquals(LoginEffect.ShowMessage("Invalid credentials"), viewModel.effects.first())
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun networkFailureShowsANoInternetMessage() = runTest {
        authRepository.userSignInResult = Result.failure(
            AuthException(AuthErrorType.NETWORK, "A network error has occurred")
        )
        viewModel.onEmailChange("student@gecb.ac.in")
        viewModel.onPasswordChange("secret1")

        viewModel.onSignInClick()

        assertEquals(
            LoginEffect.ShowMessage("No internet connection. Please try again."),
            viewModel.effects.first()
        )
    }

    @Test
    fun blankResetEmailIsRejectedAndTheDialogStaysOpen() = runTest {
        viewModel.onForgotPasswordClick()

        viewModel.onSendResetLinkClick("   ")

        assertEquals(LoginEffect.ShowMessage("Please enter a valid email"), viewModel.effects.first())
        assertTrue(authRepository.passwordResetRequests.isEmpty())
        assertTrue(viewModel.uiState.value.showResetDialog)
    }

    @Test
    fun resetLinkIsSentToTheTrimmedEmailAndTheDialogCloses() = runTest {
        viewModel.onForgotPasswordClick()

        viewModel.onSendResetLinkClick(" student@gecb.ac.in ")

        assertEquals(
            LoginEffect.ShowMessage("Reset link sent to student@gecb.ac.in", long = true),
            viewModel.effects.first()
        )
        assertEquals(listOf("student@gecb.ac.in"), authRepository.passwordResetRequests)
        assertFalse(viewModel.uiState.value.showResetDialog)
    }

    @Test
    fun failedResetShowsTheReason() = runTest {
        authRepository.passwordResetResult = Result.failure(
            AuthException(AuthErrorType.UNKNOWN, "There is no user record for this email")
        )
        viewModel.onForgotPasswordClick()

        viewModel.onSendResetLinkClick("nobody@gecb.ac.in")

        assertEquals(
            LoginEffect.ShowMessage("Failed: There is no user record for this email", long = true),
            viewModel.effects.first()
        )
    }
}
