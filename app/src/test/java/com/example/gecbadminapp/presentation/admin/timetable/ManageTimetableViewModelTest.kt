/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-06-17
 */
package com.example.gecbadminapp.presentation.admin.timetable

import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.testing.FakeTimetableRepository
import com.example.gecbadminapp.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ManageTimetableViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeTimetableRepository()
    private val viewModel by lazy { ManageTimetableViewModel(repository) }

    private val completeForm = TimetableForm(
        year = "2nd Year",
        branch = "Computer Science",
        day = "Tuesday",
        timeSlot = "10:00-11:00",
        subject = "Data Structures",
        teacherName = "Dr. Rao",
        roomNumber = "204",
        subjectCode = "CS201"
    )

    private val existing = TimetableEntry(
        id = "class-1",
        year = "1st Year",
        branch = "Civil",
        day = "Monday",
        timeSlot = "9:00-10:00",
        subject = "Mathematics",
        teacherName = "Dr. Sen",
        roomNumber = "101",
        subjectCode = "MA101",
        type = "Lab",
        lastUpdated = 42L
    )

    @Test
    fun classWithoutADayIsRejectedWithAMessage() = runTest {
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(completeForm.copy(day = ""))
        runCurrent()

        assertTrue(repository.savedEntries.isEmpty())
        assertTrue(viewModel.uiState.value.isEditorOpen)
        assertEquals(
            ManageTimetableEffect.ShowMessage("Please fill all required fields"),
            viewModel.effects.first()
        )
    }

    @Test
    fun optionalDetailsMayBeLeftBlank() = runTest {
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(completeForm.copy(teacherName = "", roomNumber = "", subjectCode = ""))
        runCurrent()

        assertEquals(1, repository.savedEntries.size)
        assertFalse(viewModel.uiState.value.isEditorOpen)
    }

    @Test
    fun savingClosesTheEditorBeforeTheServerAnswers() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.saveGate = gate
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(completeForm)
        runCurrent()

        assertFalse(viewModel.uiState.value.isEditorOpen)
        assertNull(viewModel.uiState.value.error)
        val saved = repository.savedEntries.single()
        assertEquals("", saved.id)
        assertEquals("2nd Year", saved.year)
        assertEquals("Computer Science", saved.branch)
        assertEquals("Tuesday", saved.day)
        assertEquals("10:00-11:00", saved.timeSlot)
        assertEquals("Data Structures", saved.subject)
        assertEquals(TimetableEntry.DEFAULT_TYPE, saved.type)
        assertTrue(saved.isActive)

        gate.complete(Unit)
    }

    @Test
    fun secondSaveTapIsIgnored() = runTest {
        viewModel.onAddClick()

        viewModel.onSaveClick(completeForm)
        viewModel.onSaveClick(completeForm)

        assertEquals(1, repository.savedEntries.size)
    }

    @Test
    fun failedSaveShowsTheReason() = runTest {
        repository.saveResult = Result.failure(IllegalStateException("permission denied"))
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(completeForm)
        runCurrent()

        assertEquals("Save failed: permission denied", viewModel.uiState.value.error)

        viewModel.onErrorDismiss()
        runCurrent()

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun editingKeepsIdentityClassTypeAndActiveFlag() = runTest {
        viewModel.onEditClick(existing)

        viewModel.onSaveClick(completeForm)

        assertEquals(
            existing.copy(
                year = "2nd Year",
                branch = "Computer Science",
                day = "Tuesday",
                timeSlot = "10:00-11:00",
                subject = "Data Structures",
                teacherName = "Dr. Rao",
                roomNumber = "204",
                subjectCode = "CS201"
            ),
            repository.savedEntries.single()
        )
    }

    @Test
    fun confirmedDeleteDeactivatesTheEntry() = runTest {
        observeState()
        viewModel.onDeleteClick(existing)
        runCurrent()

        assertEquals(existing, viewModel.uiState.value.entryPendingDelete)

        viewModel.onDeleteConfirm()
        runCurrent()

        assertEquals(listOf("class-1"), repository.deactivatedIds)
        assertNull(viewModel.uiState.value.entryPendingDelete)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun dismissedDeleteChangesNothing() = runTest {
        observeState()
        viewModel.onDeleteClick(existing)

        viewModel.onDeleteDismiss()
        runCurrent()

        assertTrue(repository.deactivatedIds.isEmpty())
        assertNull(viewModel.uiState.value.entryPendingDelete)
    }

    @Test
    fun failedDeleteShowsTheReason() = runTest {
        repository.deactivateResult = Result.failure(IllegalStateException("offline"))
        observeState()
        viewModel.onDeleteClick(existing)

        viewModel.onDeleteConfirm()
        runCurrent()

        assertEquals("Delete failed: offline", viewModel.uiState.value.error)
    }

    @Test
    fun branchChipMatchesTheStoredFullNameAndClassesAreSortedByStartTime() = runTest {
        repository.emit(
            listOf(
                existing.copy(id = "afternoon", branch = "Computer Science", timeSlot = "1:00-2:00"),
                existing.copy(id = "late-morning", branch = "Computer Science", timeSlot = "10:00-11:00"),
                existing.copy(id = "other-branch", branch = "Civil", timeSlot = "9:00-10:00"),
                existing.copy(id = "early-morning", branch = "Computer Science", timeSlot = "9:00-10:00")
            )
        )
        observeState()

        viewModel.onBranchChange("CSE")
        runCurrent()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            listOf("early-morning", "late-morning", "afternoon"),
            viewModel.uiState.value.filteredEntries.map { it.id }
        )
    }

    @Test
    fun yearAndDayFiltersNarrowTheList() = runTest {
        repository.emit(
            listOf(
                existing.copy(id = "first-monday", year = "1st Year", day = "Monday"),
                existing.copy(id = "first-friday", year = "1st Year", day = "Friday"),
                existing.copy(id = "second-monday", year = "2nd Year", day = "Monday")
            )
        )
        observeState()

        viewModel.onYearChange("1st Year")
        viewModel.onDayChange("Monday")
        runCurrent()

        assertEquals(listOf("first-monday"), viewModel.uiState.value.filteredEntries.map { it.id })
    }

    private fun TestScope.observeState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }
}
