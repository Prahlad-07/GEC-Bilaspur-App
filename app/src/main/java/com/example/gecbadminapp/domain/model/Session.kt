/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-07
 */
package com.example.gecbadminapp.domain.model

enum class SessionType {
    NONE,
    USER,
    ADMIN
}

data class UserAccount(
    val email: String?,
    val displayName: String?
)
