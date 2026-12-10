/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-14
 */
package com.example.gecbadminapp.data.security

import java.security.MessageDigest
import java.util.Locale
import javax.inject.Inject

class AdminCredentialVerifier @Inject constructor() {

    fun matches(email: String, password: String): Boolean {
        val candidate = digest("$SALT|${email.trim().lowercase(Locale.ROOT)}|$password")
        return MessageDigest.isEqual(
            candidate.toByteArray(Charsets.UTF_8),
            ADMIN_DIGEST.toByteArray(Charsets.UTF_8)
        )
    }

    internal fun digest(value: String): String =
        MessageDigest.getInstance(ALGORITHM)
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString(separator = "") { "%02x".format(it) }

    private companion object {
        const val ALGORITHM = "SHA-256"
        const val SALT = "gecb.admin.v1"
        const val ADMIN_DIGEST = "6a56e3a034b8fb2b2dab5b04fc23ec7b26058f4bd23249138264f765f8fd3321"
    }
}
