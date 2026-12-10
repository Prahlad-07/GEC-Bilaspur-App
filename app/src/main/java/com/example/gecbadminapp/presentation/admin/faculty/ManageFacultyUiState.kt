/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-21
 */
package com.example.gecbadminapp.presentation.admin.faculty

import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.util.DepartmentMatcher

data class ManageFacultyUiState(
    val isLoading: Boolean = true,
    val facultyList: List<Faculty> = emptyList(),
    val selectedDepartment: String = DepartmentMatcher.ALL,
    val error: String? = null,
    val isOperationLoading: Boolean = false,
    val isEditorOpen: Boolean = false,
    val editingFaculty: Faculty? = null,
    val selectedImageUri: String? = null,
    val facultyPendingDelete: Faculty? = null
)

data class FacultyForm(
    val name: String,
    val email: String,
    val phone: String,
    val department: String,
    val designation: String,
    val qualification: String,
    val experience: String,
    val specialization: String
)

sealed interface ManageFacultyEffect {

    data class ShowMessage(val text: String) : ManageFacultyEffect
}
