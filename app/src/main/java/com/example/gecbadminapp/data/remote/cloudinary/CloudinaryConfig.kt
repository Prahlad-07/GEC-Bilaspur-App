/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-13
 */
package com.example.gecbadminapp.data.remote.cloudinary

data class CloudinaryConfig(
    val cloudName: String,
    val apiKey: String,
    val apiSecret: String
) {
    val hasCredentials: Boolean
        get() = apiKey.isNotBlank() && apiSecret.isNotBlank()

    companion object {
        const val RESOURCE_IMAGE = "image"
        const val RESOURCE_RAW = "raw"

        const val BANNER_UPLOAD_PRESET = "gecb_unsigned_upload"

        const val FACULTY_UPLOAD_PRESET = "manage_faculty"
        const val FACULTY_FOLDER = "faculty_images"

        const val NOTICE_UPLOAD_PRESET = "manage_notices"
        const val NOTICE_FOLDER = "ManageNotices"
        const val NOTICE_FILE_NAME = "notice.pdf"
        const val NOTICE_MIME_TYPE = "application/pdf"

        const val MAX_UPLOAD_BYTES = 10L * 1024L * 1024L
    }
}
