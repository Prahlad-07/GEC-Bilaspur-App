/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-17
 */
package com.example.gecbadminapp.data.remote.cloudinary

internal object CloudinaryUrlParser {

    private const val UPLOAD_SEGMENT = "upload"
    private const val SEGMENTS_BEFORE_PUBLIC_ID = 2

    private val versionedImagePath = Regex("/v\\d+/(.+)\\.[^.]+$")

    fun imagePublicId(url: String): String? = versionedImagePath.find(url)?.groupValues?.get(1)

    fun rawPublicId(url: String): String {
        val segments = url.split("/")
        val uploadIndex = segments.indexOf(UPLOAD_SEGMENT)
        if (uploadIndex == -1 || uploadIndex + SEGMENTS_BEFORE_PUBLIC_ID >= segments.size) {
            return ""
        }
        return segments
            .drop(uploadIndex + SEGMENTS_BEFORE_PUBLIC_ID)
            .joinToString(separator = "/")
            .substringBeforeLast(".")
    }
}
