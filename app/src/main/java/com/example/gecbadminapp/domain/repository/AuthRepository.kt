/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-08
 */
package com.example.gecbadminapp.domain.repository

import com.example.gecbadminapp.domain.model.SessionType
import com.example.gecbadminapp.domain.model.UserAccount

interface AuthRepository {

    fun getSessionType(): SessionType

    fun getCurrentUser(): UserAccount?

    suspend fun signInAsAdmin(email: String, password: String): Boolean

    suspend fun signInAsUser(email: String, password: String): Result<Unit>

    suspend fun register(email: String, password: String, displayName: String): Result<Unit>

    suspend fun sendPasswordResetEmail(email: String): Result<Unit>

    fun signOutUser()

    fun signOutAdmin()
}
