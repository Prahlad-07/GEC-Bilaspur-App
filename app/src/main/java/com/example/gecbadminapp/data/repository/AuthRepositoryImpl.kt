/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-15
 */
package com.example.gecbadminapp.data.repository

import com.example.gecbadminapp.core.common.safeCall
import com.example.gecbadminapp.data.local.SessionLocalDataSource
import com.example.gecbadminapp.data.security.AdminCredentialVerifier
import com.example.gecbadminapp.domain.model.AuthErrorType
import com.example.gecbadminapp.domain.model.AuthException
import com.example.gecbadminapp.domain.model.SessionType
import com.example.gecbadminapp.domain.model.UserAccount
import com.example.gecbadminapp.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.UserProfileChangeRequest
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val sessionLocalDataSource: SessionLocalDataSource,
    private val adminCredentialVerifier: AdminCredentialVerifier
) : AuthRepository {

    override fun getSessionType(): SessionType =
        when {
            sessionLocalDataSource.isAdmin -> SessionType.ADMIN
            firebaseAuth.currentUser != null -> SessionType.USER
            else -> SessionType.NONE
        }

    override fun getCurrentUser(): UserAccount? =
        firebaseAuth.currentUser?.let { user ->
            UserAccount(
                email = user.email,
                displayName = user.displayName?.takeIf { it.isNotBlank() }
            )
        }

    override suspend fun signInAsAdmin(email: String, password: String): Boolean {
        val isAdmin = adminCredentialVerifier.matches(email, password)
        if (isAdmin) {
            sessionLocalDataSource.isAdmin = true
        }
        return isAdmin
    }

    override suspend fun signInAsUser(email: String, password: String): Result<Unit> =
        safeCall<Unit> {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            sessionLocalDataSource.isAdmin = false
        }.mapAuthFailure()

    override suspend fun register(email: String, password: String, displayName: String): Result<Unit> =
        safeCall<Unit> {
            withContext(NonCancellable) {
                val createdUser = firebaseAuth.createUserWithEmailAndPassword(email, password).await().user
                try {
                    if (createdUser != null && displayName.isNotBlank()) {
                        safeCall {
                            createdUser.updateProfile(
                                UserProfileChangeRequest.Builder().setDisplayName(displayName).build()
                            ).await()
                        }
                    }
                } finally {
                    firebaseAuth.signOut()
                }
            }
        }.mapAuthFailure()

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> =
        safeCall<Unit> {
            firebaseAuth.sendPasswordResetEmail(email.trim()).await()
        }.mapAuthFailure()

    override fun signOutUser() {
        firebaseAuth.signOut()
        sessionLocalDataSource.isAdmin = false
    }

    override fun signOutAdmin() {
        firebaseAuth.signOut()
        sessionLocalDataSource.isAdmin = false
    }

    private fun Result<Unit>.mapAuthFailure(): Result<Unit> =
        fold(
            onSuccess = { Result.success(Unit) },
            onFailure = { error -> Result.failure(error.toAuthException()) }
        )

    private fun Throwable.toAuthException(): AuthException {
        val type = when (this) {
            is FirebaseNetworkException -> AuthErrorType.NETWORK
            is FirebaseAuthInvalidCredentialsException,
            is FirebaseAuthInvalidUserException -> AuthErrorType.INVALID_CREDENTIALS
            else -> AuthErrorType.UNKNOWN
        }
        return AuthException(type = type, message = message, cause = this)
    }
}
