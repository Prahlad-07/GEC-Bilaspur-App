/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-14
 */
package com.example.gecbadminapp.data.remote.cloudinary

import java.security.MessageDigest

internal object CloudinarySigner {

    private const val ALGORITHM = "SHA-1"

    fun sign(parameters: Map<String, String>, apiSecret: String): String {
        val payload = parameters.toSortedMap().entries.joinToString(separator = "&") { (key, value) ->
            "$key=$value"
        }
        return MessageDigest.getInstance(ALGORITHM)
            .digest((payload + apiSecret).toByteArray(Charsets.UTF_8))
            .joinToString(separator = "") { "%02x".format(it) }
    }
}
