/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-06
 */
package com.example.gecbadminapp.domain.model

data class Notice(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val priority: String = DEFAULT_PRIORITY,
    val pdfUrl: String = "",
    val publishDate: String = "",
    val publishedBy: String = "",
    val department: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = 0L
) {
    val hasAttachment: Boolean
        get() = pdfUrl.isNotEmpty()

    companion object {
        const val DEFAULT_PRIORITY = "Normal"
        const val DEFAULT_CATEGORY = "General"
    }
}
