/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-04-14
 */
package com.example.gecbadminapp.data.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AdminCredentialVerifierTest {

    private val verifier = AdminCredentialVerifier()

    @Test
    fun digestMatchesTheSha256ReferenceVector() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            verifier.digest("abc")
        )
    }

    @Test
    fun digestIsLowercaseHexOfFixedLength() {
        val digest = verifier.digest("any value")

        assertEquals(64, digest.length)
        assertEquals(digest.lowercase(), digest)
    }

    @Test
    fun unknownCredentialsAreRejected() {
        assertFalse(verifier.matches("student@example.com", "password123"))
        assertFalse(verifier.matches("", ""))
        assertFalse(verifier.matches("admin@example.com", ""))
    }
}
