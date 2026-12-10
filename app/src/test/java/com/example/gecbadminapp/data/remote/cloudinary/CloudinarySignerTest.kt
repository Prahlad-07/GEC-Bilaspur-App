/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-04-07
 */
package com.example.gecbadminapp.data.remote.cloudinary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CloudinarySignerTest {

    @Test
    fun signatureMatchesTheReferenceVector() {
        val signature = CloudinarySigner.sign(
            parameters = mapOf("public_id" to "sample_image", "timestamp" to "1315060510"),
            apiSecret = "abcd"
        )

        assertEquals("b4ad47fb4e25c7bf5f92a20089f9db59bc302313", signature)
    }

    @Test
    fun parameterOrderDoesNotChangeTheSignature() {
        val ordered = CloudinarySigner.sign(
            parameters = linkedMapOf("public_id" to "sample_image", "timestamp" to "1315060510"),
            apiSecret = "abcd"
        )
        val reversed = CloudinarySigner.sign(
            parameters = linkedMapOf("timestamp" to "1315060510", "public_id" to "sample_image"),
            apiSecret = "abcd"
        )

        assertEquals(ordered, reversed)
    }

    @Test
    fun differentSecretProducesDifferentSignature() {
        val parameters = mapOf("public_id" to "sample_image", "timestamp" to "1315060510")

        assertNotEquals(
            CloudinarySigner.sign(parameters, "abcd"),
            CloudinarySigner.sign(parameters, "abce")
        )
    }
}
