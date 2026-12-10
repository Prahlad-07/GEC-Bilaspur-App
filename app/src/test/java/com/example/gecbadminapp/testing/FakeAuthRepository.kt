/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-05
 */
package com.example.gecbadminapp.testing

import com.example.gecbadminapp.domain.model.SessionType
import com.example.gecbadminapp.domain.model.UserAccount
import com.example.gecbadminapp.domain.repository.AuthRepository

class FakeAuthRepository : AuthRepository {

    var adminEmail: String? = null
    var adminPassword: String? = null
    var userSignInResult: Result<Unit> = Result.success(Unit)
    var registerResult: Result<Unit> = Result.success(Unit)
    var passwordResetResult: Result<Unit> = Result.success(Unit)
    var activeSession: SessionType = SessionType.NONE
    var signedInUser: UserAccount? = null

    val adminSignInAttempts = mutableListOf<Credentials>()
    val userSignInAttempts = mutableListOf<Credentials>()
    val registrations = mutableListOf<Registration>()
    val passwordResetRequests = mutableListOf<String>()

    override fun getSessionType(): SessionType = activeSession

    override fun getCurrentUser(): UserAccount? = signedInUser

    override suspend fun signInAsAdmin(email: String, password: String): Boolean {
        adminSignInAttempts += Credentials(email, password)
        val isAdmin = email == adminEmail && password == adminPassword
        if (isAdmin) {
            activeSession = SessionType.ADMIN
        }
        return isAdmin
    }

    override suspend fun signInAsUser(email: String, password: String): Result<Unit> {
        userSignInAttempts += Credentials(email, password)
        if (userSignInResult.isSuccess) {
            activeSession = SessionType.USER
        }
        return userSignInResult
    }

    override suspend fun register(email: String, password: String, displayName: String): Result<Unit> {
        registrations += Registration(email, password, displayName)
        return registerResult
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        passwordResetRequests += email
        return passwordResetResult
    }

    override fun signOutUser() {
        activeSession = SessionType.NONE
        signedInUser = null
    }

    override fun signOutAdmin() {
        activeSession = SessionType.NONE
    }

    data class Credentials(val email: String, val password: String)

    data class Registration(val email: String, val password: String, val displayName: String)
}
