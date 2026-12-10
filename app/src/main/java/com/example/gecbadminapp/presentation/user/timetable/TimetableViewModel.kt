/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-21
 */
package com.example.gecbadminapp.presentation.user.timetable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.core.common.retainLastSuccess
import com.example.gecbadminapp.core.util.DateFormatter
import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.domain.repository.TimetableRepository
import com.example.gecbadminapp.domain.util.TimeSlotParser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
class TimetableViewModel @Inject constructor(
    private val timetableRepository: TimetableRepository
) : ViewModel() {

    private val selectedDepartment = MutableStateFlow(TimetableUiState.FILTER_ALL)
    private val selectedSemester = MutableStateFlow(TimetableUiState.FILTER_ALL)
    private val selectedDay = MutableStateFlow(DateFormatter.currentDayName())
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val entriesResource: Flow<Resource<List<TimetableEntry>>> =
        retryTrigger
            .flatMapLatest { timetableRepository.observeActiveEntries().asResource() }
            .retainLastSuccess()

    val uiState: StateFlow<TimetableUiState> = combine(
        entriesResource,
        selectedDepartment,
        selectedSemester,
        selectedDay
    ) { resource, department, semester, day ->
        val selection = TimetableUiState(
            selectedDepartment = department,
            selectedSemester = semester,
            selectedDay = day
        )
        when (resource) {
            is Resource.Loading -> selection

            is Resource.Error -> selection.copy(
                isLoading = false,
                hasError = true,
                errorMessage = resource.message
            )

            is Resource.Success -> {
                val classes = resource.data.map { it.toTimetableClass() }
                selection.copy(
                    isLoading = false,
                    filteredEntries = classes
                        .filter { it.matches(department, semester, day) }
                        .sortedBy { TimeSlotParser.startMinutes(it.timeSlot) },
                    availableDepartments = filterOptions(classes.map { it.department }),
                    availableSemesters = filterOptions(classes.map { it.semester })
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TimetableUiState())

    fun onDepartmentChange(department: String) {
        selectedDepartment.value = department
    }

    fun onSemesterChange(semester: String) {
        selectedSemester.value = semester
    }

    fun onDayChange(day: String) {
        selectedDay.value = day
    }

    fun onRetry() {
        retryTrigger.update { it + 1 }
    }

    private fun TimetableEntry.toTimetableClass(): TimetableClass =
        TimetableClass(
            id = id,
            department = branch.ifEmpty { UNKNOWN },
            semester = year.ifEmpty { UNKNOWN },
            day = day,
            timeSlot = timeSlot,
            subject = subject,
            faculty = teacherName,
            room = roomNumber,
            type = type
        )

    private fun TimetableClass.matches(
        departmentFilter: String,
        semesterFilter: String,
        dayFilter: String
    ): Boolean {
        val matchesDepartment = departmentFilter == TimetableUiState.FILTER_ALL ||
            department.equals(departmentFilter, ignoreCase = true)
        val matchesSemester = semesterFilter == TimetableUiState.FILTER_ALL ||
            semester.equals(semesterFilter, ignoreCase = true)
        val matchesDay = day.equals(dayFilter, ignoreCase = true)
        return matchesDepartment && matchesSemester && matchesDay
    }

    private fun filterOptions(values: List<String>): List<String> =
        listOf(TimetableUiState.FILTER_ALL) + values.distinct().sorted()

    private companion object {
        const val UNKNOWN = "Unknown"
    }
}
