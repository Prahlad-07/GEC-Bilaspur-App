/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-17
 */
package com.example.gecbadminapp.presentation.user.timetable

import com.example.gecbadminapp.core.util.DateFormatter

data class TimetableUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val errorMessage: String? = null,
    val dateLabel: String = DateFormatter.todayLabel(),
    val filteredEntries: List<TimetableClass> = emptyList(),
    val availableDepartments: List<String> = emptyList(),
    val availableSemesters: List<String> = emptyList(),
    val selectedDepartment: String = FILTER_ALL,
    val selectedSemester: String = FILTER_ALL,
    val selectedDay: String = DateFormatter.currentDayName()
) {
    companion object {
        const val FILTER_ALL = "All"
    }
}

data class TimetableClass(
    val id: String,
    val department: String,
    val semester: String,
    val day: String,
    val timeSlot: String,
    val subject: String,
    val faculty: String,
    val room: String,
    val type: String
)
