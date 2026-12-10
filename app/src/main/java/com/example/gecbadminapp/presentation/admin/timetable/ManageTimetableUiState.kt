/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-04
 */
package com.example.gecbadminapp.presentation.admin.timetable

import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.domain.util.DepartmentMatcher

data class ManageTimetableUiState(
    val isLoading: Boolean = true,
    val filteredEntries: List<TimetableEntry> = emptyList(),
    val selectedYear: String = FILTER_ALL,
    val selectedBranch: String = FILTER_ALL,
    val selectedDay: String = FILTER_ALL,
    val error: String? = null,
    val isEditorOpen: Boolean = false,
    val editingEntry: TimetableEntry? = null,
    val entryPendingDelete: TimetableEntry? = null
) {
    companion object {
        const val FILTER_ALL = DepartmentMatcher.ALL
    }
}

data class TimetableForm(
    val year: String,
    val branch: String,
    val day: String,
    val timeSlot: String,
    val subject: String,
    val teacherName: String,
    val roomNumber: String,
    val subjectCode: String
)

sealed interface ManageTimetableEffect {

    data class ShowMessage(val text: String) : ManageTimetableEffect
}
