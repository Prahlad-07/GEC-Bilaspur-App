/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-09
 */
package com.example.gecbadminapp.domain.model

enum class AuthErrorType {
    INVALID_CREDENTIALS,
    NETWORK,
    UNKNOWN
}

class AuthException(
    val type: AuthErrorType,
    message: String?,
    cause: Throwable? = null
) : Exception(message, cause)
