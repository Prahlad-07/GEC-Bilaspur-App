/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-20
 */
package com.example.gecbadminapp.domain.usecase.faculty

import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.testing.FakeFacultyRepository
import com.example.gecbadminapp.testing.FakeMediaRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteFacultyUseCaseTest {

    private val facultyRepository = FakeFacultyRepository()
    private val mediaRepository = FakeMediaRepository()
    private val deleteFaculty = DeleteFacultyUseCase(facultyRepository, mediaRepository)

    private val faculty = Faculty(
        id = "faculty-1",
        imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/faculty_images/old.jpg"
    )

    @Test
    fun deletingRemovesTheRecordAndItsImage() = runTest {
        val result = deleteFaculty(faculty)

        assertTrue(result.isSuccess)
        assertEquals(listOf("faculty-1"), facultyRepository.deletedIds)
        assertEquals(listOf(faculty.imageUrl), mediaRepository.deletedImageUrls)
    }

    @Test
    fun facultyWithoutAnUploadedImageDeletesOnlyTheRecord() = runTest {
        deleteFaculty(faculty.copy(imageUrl = ""))

        assertEquals(listOf("faculty-1"), facultyRepository.deletedIds)
        assertTrue(mediaRepository.deletedImageUrls.isEmpty())
    }

    @Test
    fun failedRecordDeletionKeepsTheImage() = runTest {
        facultyRepository.deleteResult = Result.failure(IllegalStateException("offline"))

        val result = deleteFaculty(faculty)

        assertTrue(result.isFailure)
        assertTrue(mediaRepository.deletedImageUrls.isEmpty())
    }
}
