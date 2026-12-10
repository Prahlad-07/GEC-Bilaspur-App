/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-08
 */
package com.example.gecbadminapp.domain.model

data class TimetableEntry(
    val id: String = "",
    val year: String = "",
    val branch: String = "",
    val day: String = "",
    val timeSlot: String = "",
    val subject: String = "",
    val teacherName: String = "",
    val roomNumber: String = "",
    val subjectCode: String = "",
    val type: String = DEFAULT_TYPE,
    val isActive: Boolean = true,
    val lastUpdated: Long = 0L
) {
    companion object {
        const val DEFAULT_TYPE = "Lecture"
    }
}
