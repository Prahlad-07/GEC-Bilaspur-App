/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-22
 */
package com.example.gecbadminapp.presentation.admin.faculty

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.repository.FacultyRepository
import com.example.gecbadminapp.domain.usecase.faculty.DeleteFacultyUseCase
import com.example.gecbadminapp.domain.usecase.faculty.SaveFacultyResult
import com.example.gecbadminapp.domain.usecase.faculty.SaveFacultyUseCase
import com.example.gecbadminapp.domain.util.DepartmentMatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.runningReduce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ManageFacultyViewModel @Inject constructor(
    facultyRepository: FacultyRepository,
    private val saveFaculty: SaveFacultyUseCase,
    private val deleteFaculty: DeleteFacultyUseCase
) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    private val _uiState = MutableStateFlow(ManageFacultyUiState())

    private val _effects = Channel<ManageFacultyEffect>(Channel.BUFFERED)
    val effects: Flow<ManageFacultyEffect> = _effects.receiveAsFlow()

    private var editorSession = 0

    private val facultyResource: StateFlow<Resource<List<Faculty>>> =
        facultyRepository.observeFaculty()
            .asResource()
            .filterNot { it is Resource.Loading }
            .onEach { resource ->
                if (resource is Resource.Error) showError(resource.message)
            }
            .runningReduce { loaded, latest ->
                if (loaded is Resource.Success && latest is Resource.Error) loaded else latest
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), Resource.Loading)

    val uiState: StateFlow<ManageFacultyUiState> = combine(
        facultyResource,
        snapshotFlow { searchQuery },
        _uiState
    ) { resource, query, state ->
        val faculty = (resource as? Resource.Success)?.data.orEmpty()
        state.copy(
            isLoading = resource is Resource.Loading,
            facultyList = faculty.filter { it.matches(query, state.selectedDepartment) }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ManageFacultyUiState())

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun onDepartmentChange(department: String) {
        _uiState.update { it.copy(selectedDepartment = department) }
    }

    fun onAddClick() {
        openEditor(null)
    }

    fun onEditClick(faculty: Faculty) {
        openEditor(faculty)
    }

    fun onEditorDismiss() {
        closeEditor()
    }

    fun onImagePicked(imageUri: String?) {
        _uiState.update { if (it.isEditorOpen) it.copy(selectedImageUri = imageUri) else it }
    }

    fun onSaveClick(form: FacultyForm) {
        val state = _uiState.value
        if (!state.isEditorOpen || state.isOperationLoading) return
        if (form.name.isEmpty() || form.email.isEmpty() || form.department.isEmpty()) {
            _effects.trySend(ManageFacultyEffect.ShowMessage(MESSAGE_REQUIRED_FIELDS))
            return
        }
        val session = editorSession
        val faculty = form.toFaculty(state.editingFaculty)
        _uiState.update { it.copy(isOperationLoading = true) }
        viewModelScope.launch {
            when (val result = saveFaculty(faculty, state.selectedImageUri)) {
                SaveFacultyResult.Success -> if (session == editorSession) closeEditor()
                is SaveFacultyResult.ImageUploadFailed -> showError("Image upload failed: ${result.message}")
                is SaveFacultyResult.SaveFailed -> showError("Failed to save: ${result.message}")
            }
            _uiState.update { it.copy(isOperationLoading = false) }
        }
    }

    fun onDeleteClick(faculty: Faculty) {
        _uiState.update { it.copy(facultyPendingDelete = faculty) }
    }

    fun onDeleteDismiss() {
        _uiState.update { it.copy(facultyPendingDelete = null) }
    }

    fun onDeleteConfirm() {
        val state = _uiState.value
        val faculty = state.facultyPendingDelete ?: return
        if (state.isOperationLoading) return
        _uiState.update { it.copy(facultyPendingDelete = null, isOperationLoading = true) }
        viewModelScope.launch {
            deleteFaculty(faculty).onFailure { failure -> showError("Delete failed: ${failure.message}") }
            _uiState.update { it.copy(isOperationLoading = false) }
        }
    }

    fun onErrorDismiss() {
        _uiState.update { it.copy(error = null) }
    }

    private fun openEditor(faculty: Faculty?) {
        editorSession++
        _uiState.update { it.copy(isEditorOpen = true, editingFaculty = faculty, selectedImageUri = null) }
    }

    private fun closeEditor() {
        _uiState.update { it.copy(isEditorOpen = false, editingFaculty = null, selectedImageUri = null) }
    }

    private fun showError(message: String?) {
        _uiState.update { it.copy(error = message ?: MESSAGE_UNKNOWN_ERROR) }
    }

    private fun Faculty.matches(query: String, selectedDepartment: String): Boolean {
        val matchesSearch = name.contains(query, ignoreCase = true) ||
            email.contains(query, ignoreCase = true) ||
            designation.contains(query, ignoreCase = true)
        return matchesSearch && DepartmentMatcher.matches(selectedDepartment, department)
    }

    private fun FacultyForm.toFaculty(editing: Faculty?): Faculty =
        Faculty(
            id = editing?.id.orEmpty(),
            name = name,
            email = email,
            phone = phone,
            department = department,
            designation = designation,
            qualification = qualification,
            experience = experience,
            specialization = specialization,
            imageUrl = editing?.imageUrl.orEmpty(),
            joiningDate = editing?.joiningDate ?: System.currentTimeMillis().toString(),
            isActive = editing?.isActive ?: true
        )

    private companion object {
        const val MESSAGE_REQUIRED_FIELDS = "Please fill all required fields"
        const val MESSAGE_UNKNOWN_ERROR = "Something went wrong. Please try again."
    }
}
