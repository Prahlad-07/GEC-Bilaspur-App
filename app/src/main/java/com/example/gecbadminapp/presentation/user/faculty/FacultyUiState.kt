/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-10
 */
package com.example.gecbadminapp.presentation.user.faculty

import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.util.DepartmentMatcher

data class FacultyUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val errorMessage: String? = null,
    val facultyList: List<Faculty> = emptyList(),
    val selectedDepartment: String = DepartmentMatcher.ALL,
    val viewMode: FacultyViewMode = FacultyViewMode.GRID,
    val selectedFaculty: Faculty? = null
)

enum class FacultyViewMode {
    GRID,
    LIST
}
