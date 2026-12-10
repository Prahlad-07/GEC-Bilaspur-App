/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-19
 */
package com.example.gecbadminapp.data.remote.cloudinary

class CloudinaryException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

sealed interface UnsignedUploadEvent {

    data object Started : UnsignedUploadEvent

    data class Progress(val percent: Int) : UnsignedUploadEvent

    data class Rescheduled(val reason: String) : UnsignedUploadEvent

    data class Succeeded(val secureUrl: String, val publicId: String) : UnsignedUploadEvent
}
