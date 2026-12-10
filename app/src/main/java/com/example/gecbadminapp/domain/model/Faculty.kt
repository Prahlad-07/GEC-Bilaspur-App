/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-02
 */
package com.example.gecbadminapp.domain.model

data class Faculty(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val department: String = "",
    val designation: String = "",
    val qualification: String = "",
    val experience: String = "",
    val specialization: String = "",
    val imageUrl: String = "",
    val joiningDate: String = "",
    val isActive: Boolean = true
) {
    val hasUploadedImage: Boolean
        get() = imageUrl.isNotEmpty() && !imageUrl.contains(PLACEHOLDER_MARKER)

    private companion object {
        const val PLACEHOLDER_MARKER = "placeholder"
    }
}
