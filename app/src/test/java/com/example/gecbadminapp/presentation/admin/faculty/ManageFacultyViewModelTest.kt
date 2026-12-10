/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-06-23
 */
package com.example.gecbadminapp.presentation.admin.faculty

import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.usecase.faculty.DeleteFacultyUseCase
import com.example.gecbadminapp.domain.usecase.faculty.SaveFacultyUseCase
import com.example.gecbadminapp.testing.FakeFacultyRepository
import com.example.gecbadminapp.testing.FakeMediaRepository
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
class ManageFacultyViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val facultyRepository = FakeFacultyRepository()
    private val mediaRepository = FakeMediaRepository()
    private val viewModel by lazy {
        ManageFacultyViewModel(
            facultyRepository,
            SaveFacultyUseCase(facultyRepository, mediaRepository),
            DeleteFacultyUseCase(facultyRepository, mediaRepository)
        )
    }

    private val form = FacultyForm(
        name = "Dr. Rao",
        email = "rao@gecb.ac.in",
        phone = "9999999999",
        department = "Civil",
        designation = "Professor",
        qualification = "PhD",
        experience = "12",
        specialization = "Structures"
    )

    private val existing = Faculty(
        id = "faculty-1",
        name = "Dr. Sen",
        email = "sen@gecb.ac.in",
        department = "Mechanical",
        imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/faculty_images/old.jpg",
        joiningDate = "1700000000000",
        isActive = false
    )

    @Test
    fun missingNameIsRejectedWithAMessage() = runTest {
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(form.copy(name = ""))
        runCurrent()

        assertTrue(facultyRepository.savedFaculty.isEmpty())
        assertTrue(viewModel.uiState.value.isEditorOpen)
        assertEquals(
            ManageFacultyEffect.ShowMessage("Please fill all required fields"),
            viewModel.effects.first()
        )
    }

    @Test
    fun newFacultyIsSavedActiveWithAJoiningDate() = runTest {
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(form)
        runCurrent()

        val saved = facultyRepository.savedFaculty.single()
        assertEquals("", saved.id)
        assertEquals("Dr. Rao", saved.name)
        assertEquals("Civil", saved.department)
        assertEquals("", saved.imageUrl)
        assertTrue(saved.isActive)
        assertTrue(saved.joiningDate.toLong() > 0L)
        assertFalse(viewModel.uiState.value.isEditorOpen)
        assertFalse(viewModel.uiState.value.isOperationLoading)
    }

    @Test
    fun editingKeepsIdentityJoiningDateImageAndActiveFlag() = runTest {
        viewModel.onEditClick(existing)

        viewModel.onSaveClick(form)

        assertEquals(
            Faculty(
                id = "faculty-1",
                name = "Dr. Rao",
                email = "rao@gecb.ac.in",
                phone = "9999999999",
                department = "Civil",
                designation = "Professor",
                qualification = "PhD",
                experience = "12",
                specialization = "Structures",
                imageUrl = existing.imageUrl,
                joiningDate = "1700000000000",
                isActive = false
            ),
            facultyRepository.savedFaculty.single()
        )
        assertTrue(mediaRepository.uploadedImageUris.isEmpty())
    }

    @Test
    fun pickedImageIsUploadedAndReplacesTheOldOne() = runTest {
        viewModel.onEditClick(existing)
        viewModel.onImagePicked("content://images/7")

        viewModel.onSaveClick(form)

        assertEquals(listOf("content://images/7"), mediaRepository.uploadedImageUris)
        assertEquals(FakeMediaRepository.UPLOADED_IMAGE_URL, facultyRepository.savedFaculty.single().imageUrl)
        assertEquals(listOf(existing.imageUrl), mediaRepository.deletedImageUrls)
    }

    @Test
    fun pickedImageIsIgnoredWhenNoEditorIsOpen() = runTest {
        observeState()

        viewModel.onImagePicked("content://images/7")
        runCurrent()

        assertNull(viewModel.uiState.value.selectedImageUri)
    }

    @Test
    fun failedImageUploadSavesNothingAndShowsTheReason() = runTest {
        mediaRepository.imageUploadResult = Result.failure(IllegalStateException("File is larger than 10MB"))
        observeState()
        viewModel.onAddClick()
        viewModel.onImagePicked("content://images/7")

        viewModel.onSaveClick(form)
        runCurrent()

        assertTrue(facultyRepository.savedFaculty.isEmpty())
        assertEquals("Image upload failed: File is larger than 10MB", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.isEditorOpen)
        assertFalse(viewModel.uiState.value.isOperationLoading)
    }

    @Test
    fun failedSaveKeepsTheEditorOpenAndShowsTheReason() = runTest {
        facultyRepository.saveResult = Result.failure(IllegalStateException("permission denied"))
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(form)
        runCurrent()

        assertEquals("Failed to save: permission denied", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.isEditorOpen)
        assertFalse(viewModel.uiState.value.isOperationLoading)
    }

    @Test
    fun secondSaveTapWhileSavingIsIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        facultyRepository.saveGate = gate
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(form)
        viewModel.onSaveClick(form)
        runCurrent()

        assertEquals(1, facultyRepository.savedFaculty.size)
        assertTrue(viewModel.uiState.value.isOperationLoading)

        gate.complete(Unit)
        runCurrent()

        assertFalse(viewModel.uiState.value.isOperationLoading)
        assertFalse(viewModel.uiState.value.isEditorOpen)
    }

    @Test
    fun saveFinishingAfterAnotherEditorWasOpenedLeavesThatEditorOpen() = runTest {
        val gate = CompletableDeferred<Unit>()
        facultyRepository.saveGate = gate
        observeState()
        viewModel.onAddClick()
        viewModel.onSaveClick(form)

        viewModel.onEditorDismiss()
        viewModel.onEditClick(existing)
        gate.complete(Unit)
        runCurrent()

        assertTrue(viewModel.uiState.value.isEditorOpen)
        assertEquals(existing, viewModel.uiState.value.editingFaculty)
    }

    @Test
    fun confirmedDeleteRemovesTheRecordAndItsImage() = runTest {
        observeState()
        viewModel.onDeleteClick(existing)

        viewModel.onDeleteConfirm()
        runCurrent()

        assertEquals(listOf("faculty-1"), facultyRepository.deletedIds)
        assertEquals(listOf(existing.imageUrl), mediaRepository.deletedImageUrls)
        assertNull(viewModel.uiState.value.facultyPendingDelete)
        assertNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isOperationLoading)
    }

    @Test
    fun failedDeleteShowsTheReason() = runTest {
        facultyRepository.deleteResult = Result.failure(IllegalStateException("permission denied"))
        observeState()
        viewModel.onDeleteClick(existing)

        viewModel.onDeleteConfirm()
        runCurrent()

        assertEquals("Delete failed: permission denied", viewModel.uiState.value.error)
        assertTrue(mediaRepository.deletedImageUrls.isEmpty())
    }

    @Test
    fun listIsFilteredByDepartmentChip() = runTest {
        facultyRepository.emit(
            listOf(
                existing,
                existing.copy(id = "faculty-2", name = "Dr. Iyer", department = "Civil")
            )
        )
        observeState()
        runCurrent()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(listOf("faculty-1", "faculty-2"), viewModel.uiState.value.facultyList.map { it.id })

        viewModel.onDepartmentChange("Civil")
        runCurrent()

        assertEquals(listOf("faculty-2"), viewModel.uiState.value.facultyList.map { it.id })
    }

    private fun TestScope.observeState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }
}
