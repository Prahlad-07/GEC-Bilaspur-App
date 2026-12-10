/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-12
 */
package com.example.gecbadminapp.domain.usecase.auth

import com.example.gecbadminapp.domain.model.AuthErrorType
import com.example.gecbadminapp.domain.model.AuthException
import com.example.gecbadminapp.testing.FakeAuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignInUseCaseTest {

    private val authRepository = FakeAuthRepository().apply {
        adminEmail = "admin@example.com"
        adminPassword = "admin-pass"
    }
    private val signIn = SignInUseCase(authRepository)

    @Test
    fun blankCredentialsAreRejectedWithoutCallingTheRepository() = runTest {
        assertEquals(SignInResult.MissingCredentials, signIn("", "secret"))
        assertEquals(SignInResult.MissingCredentials, signIn("user@example.com", "   "))
        assertEquals(SignInResult.MissingCredentials, signIn("  ", ""))

        assertTrue(authRepository.adminSignInAttempts.isEmpty())
        assertTrue(authRepository.userSignInAttempts.isEmpty())
    }

    @Test
    fun adminCredentialsSignInAsAdminWithoutTryingTheUserAccount() = runTest {
        val result = signIn(" admin@example.com ", "admin-pass")

        assertEquals(SignInResult.AdminSignedIn, result)
        assertTrue(authRepository.userSignInAttempts.isEmpty())
    }

    @Test
    fun userCredentialsAreTrimmedBeforeSigningIn() = runTest {
        val result = signIn("  user@example.com ", " secret1 ")

        assertEquals(SignInResult.UserSignedIn, result)
        assertEquals(
            listOf(FakeAuthRepository.Credentials("user@example.com", "secret1")),
            authRepository.userSignInAttempts
        )
    }

    @Test
    fun networkFailureIsReportedSeparately() = runTest {
        authRepository.userSignInResult =
            Result.failure(AuthException(AuthErrorType.NETWORK, "offline"))

        assertEquals(SignInResult.NetworkUnavailable, signIn("user@example.com", "secret1"))
    }

    @Test
    fun otherFailuresAreInvalidCredentials() = runTest {
        authRepository.userSignInResult =
            Result.failure(AuthException(AuthErrorType.INVALID_CREDENTIALS, "wrong password"))
        assertEquals(SignInResult.InvalidCredentials, signIn("user@example.com", "secret1"))

        authRepository.userSignInResult = Result.failure(IllegalStateException("unexpected"))
        assertEquals(SignInResult.InvalidCredentials, signIn("user@example.com", "secret1"))
    }
}
