/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-07
 */
package com.example.gecbadminapp.presentation.admin.timetable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.domain.repository.TimetableRepository
import com.example.gecbadminapp.domain.util.DepartmentMatcher
import com.example.gecbadminapp.domain.util.TimeSlotParser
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
class ManageTimetableViewModel @Inject constructor(
    private val timetableRepository: TimetableRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageTimetableUiState())

    private val _effects = Channel<ManageTimetableEffect>(Channel.BUFFERED)
    val effects: Flow<ManageTimetableEffect> = _effects.receiveAsFlow()

    private val entriesResource: StateFlow<Resource<List<TimetableEntry>>> =
        timetableRepository.observeActiveEntries()
            .asResource()
            .filterNot { it is Resource.Loading }
            .onEach { resource ->
                if (resource is Resource.Error) showError(resource.message)
            }
            .runningReduce { loaded, latest ->
                if (loaded is Resource.Success && latest is Resource.Error) loaded else latest
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), Resource.Loading)

    val uiState: StateFlow<ManageTimetableUiState> = combine(entriesResource, _uiState) { resource, state ->
        val entries = (resource as? Resource.Success)?.data.orEmpty()
        state.copy(
            isLoading = resource is Resource.Loading,
            filteredEntries = entries
                .filter { it.matches(state) }
                .sortedBy { TimeSlotParser.startMinutes(it.timeSlot) }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ManageTimetableUiState())

    fun onYearChange(year: String) {
        _uiState.update { it.copy(selectedYear = year) }
    }

    fun onBranchChange(branch: String) {
        _uiState.update { it.copy(selectedBranch = branch) }
    }

    fun onDayChange(day: String) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    fun onAddClick() {
        openEditor(null)
    }

    fun onEditClick(entry: TimetableEntry) {
        openEditor(entry)
    }

    fun onEditorDismiss() {
        closeEditor()
    }

    fun onSaveClick(form: TimetableForm) {
        val state = _uiState.value
        if (!state.isEditorOpen) return
        if (!form.hasRequiredFields()) {
            _effects.trySend(ManageTimetableEffect.ShowMessage(MESSAGE_REQUIRED_FIELDS))
            return
        }
        val entry = form.toEntry(state.editingEntry)
        closeEditor()
        viewModelScope.launch {
            timetableRepository.saveEntry(entry)
                .onFailure { failure -> showError("Save failed: ${failure.message}") }
        }
    }

    fun onDeleteClick(entry: TimetableEntry) {
        _uiState.update { it.copy(entryPendingDelete = entry) }
    }

    fun onDeleteDismiss() {
        _uiState.update { it.copy(entryPendingDelete = null) }
    }

    fun onDeleteConfirm() {
        val entry = _uiState.value.entryPendingDelete ?: return
        _uiState.update { it.copy(entryPendingDelete = null) }
        viewModelScope.launch {
            timetableRepository.deactivateEntry(entry.id)
                .onFailure { failure -> showError("Delete failed: ${failure.message}") }
        }
    }

    fun onErrorDismiss() {
        _uiState.update { it.copy(error = null) }
    }

    private fun openEditor(entry: TimetableEntry?) {
        _uiState.update { it.copy(isEditorOpen = true, editingEntry = entry) }
    }

    private fun closeEditor() {
        _uiState.update { it.copy(isEditorOpen = false, editingEntry = null) }
    }

    private fun showError(message: String?) {
        _uiState.update { it.copy(error = message ?: MESSAGE_UNKNOWN_ERROR) }
    }

    private fun TimetableEntry.matches(filters: ManageTimetableUiState): Boolean {
        val matchesYear = filters.selectedYear == ManageTimetableUiState.FILTER_ALL || year == filters.selectedYear
        val matchesBranch = DepartmentMatcher.matches(filters.selectedBranch, branch)
        val matchesDay = filters.selectedDay == ManageTimetableUiState.FILTER_ALL || day == filters.selectedDay
        return matchesYear && matchesBranch && matchesDay
    }

    private fun TimetableForm.hasRequiredFields(): Boolean =
        listOf(year, branch, day, timeSlot, subject).none { it.isBlank() }

    private fun TimetableForm.toEntry(editing: TimetableEntry?): TimetableEntry =
        (editing ?: TimetableEntry()).copy(
            year = year,
            branch = branch,
            day = day,
            timeSlot = timeSlot,
            subject = subject,
            teacherName = teacherName,
            roomNumber = roomNumber,
            subjectCode = subjectCode
        )

    private companion object {
        const val MESSAGE_REQUIRED_FIELDS = "Please fill all required fields"
        const val MESSAGE_UNKNOWN_ERROR = "Something went wrong. Please try again."
    }
}
