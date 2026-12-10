/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-11
 */
package com.example.gecbadminapp.presentation.user.faculty

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.core.common.retainLastSuccess
import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.repository.FacultyRepository
import com.example.gecbadminapp.domain.util.DepartmentMatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
class FacultyViewModel @Inject constructor(
    private val facultyRepository: FacultyRepository
) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    private val selectedDepartment = MutableStateFlow(DepartmentMatcher.ALL)
    private val viewMode = MutableStateFlow(FacultyViewMode.GRID)
    private val selectedFaculty = MutableStateFlow<Faculty?>(null)
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val facultyResource: Flow<Resource<List<Faculty>>> =
        retryTrigger
            .flatMapLatest { observeActiveFaculty().asResource() }
            .retainLastSuccess()

    val uiState: StateFlow<FacultyUiState> = combine(
        facultyResource,
        snapshotFlow { searchQuery },
        selectedDepartment,
        viewMode,
        selectedFaculty
    ) { resource, query, department, mode, selected ->
        val state = FacultyUiState(
            isLoading = false,
            selectedDepartment = department,
            viewMode = mode,
            selectedFaculty = selected
        )
        when (resource) {
            Resource.Loading -> state.copy(isLoading = true)

            is Resource.Success -> state.copy(
                facultyList = resource.data.filter { it.matches(query, department) }
            )

            is Resource.Error -> state.copy(hasError = true, errorMessage = resource.message)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FacultyUiState())

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun onDepartmentChange(department: String) {
        selectedDepartment.value = department
    }

    fun onViewModeChange(mode: FacultyViewMode) {
        viewMode.value = mode
    }

    fun onFacultyClick(faculty: Faculty) {
        selectedFaculty.value = faculty
    }

    fun onFacultyDetailDismiss() {
        selectedFaculty.value = null
    }

    fun onRetry() {
        retryTrigger.update { it + 1 }
    }

    private fun observeActiveFaculty(): Flow<List<Faculty>> =
        facultyRepository.observeFaculty().map { faculty -> faculty.filter { it.isActive } }

    private fun Faculty.matches(query: String, departmentFilter: String): Boolean {
        val matchesSearch = name.contains(query, ignoreCase = true) ||
            department.contains(query, ignoreCase = true) ||
            designation.contains(query, ignoreCase = true)
        return matchesSearch && DepartmentMatcher.matches(departmentFilter, department)
    }
}
