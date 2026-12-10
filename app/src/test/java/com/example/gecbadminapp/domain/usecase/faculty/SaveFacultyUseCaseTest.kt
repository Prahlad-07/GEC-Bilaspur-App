/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-19
 */
package com.example.gecbadminapp.domain.usecase.faculty

import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.testing.FakeFacultyRepository
import com.example.gecbadminapp.testing.FakeMediaRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveFacultyUseCaseTest {

    private val facultyRepository = FakeFacultyRepository()
    private val mediaRepository = FakeMediaRepository()
    private val saveFaculty = SaveFacultyUseCase(facultyRepository, mediaRepository)

    private val existing = Faculty(
        id = "faculty-1",
        name = "Dr. Rao",
        imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/faculty_images/old.jpg"
    )

    @Test
    fun savingWithoutANewImageUploadsNothing() = runTest {
        val result = saveFaculty(existing, newImageUri = null)

        assertEquals(SaveFacultyResult.Success, result)
        assertEquals(listOf(existing), facultyRepository.savedFaculty)
        assertTrue(mediaRepository.uploadedImageUris.isEmpty())
        assertTrue(mediaRepository.deletedImageUrls.isEmpty())
    }

    @Test
    fun newImageIsUploadedSavedAndTheOldOneRemoved() = runTest {
        val result = saveFaculty(existing, newImageUri = "content://images/7")

        assertEquals(SaveFacultyResult.Success, result)
        assertEquals(listOf("content://images/7"), mediaRepository.uploadedImageUris)
        assertEquals(
            listOf(existing.copy(imageUrl = FakeMediaRepository.UPLOADED_IMAGE_URL)),
            facultyRepository.savedFaculty
        )
        assertEquals(listOf(existing.imageUrl), mediaRepository.deletedImageUrls)
    }

    @Test
    fun placeholderOrMissingOldImageIsNeverDeleted() = runTest {
        saveFaculty(existing.copy(imageUrl = ""), newImageUri = "content://images/7")
        saveFaculty(
            existing.copy(imageUrl = "https://via.placeholder.com/150"),
            newImageUri = "content://images/8"
        )

        assertTrue(mediaRepository.deletedImageUrls.isEmpty())
    }

    @Test
    fun failedUploadSavesNothing() = runTest {
        mediaRepository.imageUploadResult = Result.failure(IllegalStateException("too large"))

        val result = saveFaculty(existing, newImageUri = "content://images/7")

        assertEquals(SaveFacultyResult.ImageUploadFailed("too large"), result)
        assertTrue(facultyRepository.savedFaculty.isEmpty())
        assertTrue(mediaRepository.deletedImageUrls.isEmpty())
    }

    @Test
    fun failedSaveRemovesTheFreshlyUploadedImageAndKeepsTheOldOne() = runTest {
        facultyRepository.saveResult = Result.failure(IllegalStateException("permission denied"))

        val result = saveFaculty(existing, newImageUri = "content://images/7")

        assertEquals(SaveFacultyResult.SaveFailed("permission denied"), result)
        assertEquals(listOf(FakeMediaRepository.UPLOADED_IMAGE_URL), mediaRepository.deletedImageUrls)
    }
}
