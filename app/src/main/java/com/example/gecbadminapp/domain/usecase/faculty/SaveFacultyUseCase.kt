/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-02-13
 */
package com.example.gecbadminapp.domain.usecase.faculty

import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.repository.FacultyRepository
import com.example.gecbadminapp.domain.repository.MediaRepository
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

sealed interface SaveFacultyResult {

    data object Success : SaveFacultyResult

    data class ImageUploadFailed(val message: String?) : SaveFacultyResult

    data class SaveFailed(val message: String?) : SaveFacultyResult
}

class SaveFacultyUseCase @Inject constructor(
    private val facultyRepository: FacultyRepository,
    private val mediaRepository: MediaRepository
) {

    suspend operator fun invoke(faculty: Faculty, newImageUri: String?): SaveFacultyResult {
        if (newImageUri == null) {
            return persist(faculty)
        }

        val uploadedImageUrl = mediaRepository.uploadFacultyImage(newImageUri)
            .getOrElse { return SaveFacultyResult.ImageUploadFailed(it.message) }

        return withContext(NonCancellable) {
            val result = persist(faculty.copy(imageUrl = uploadedImageUrl))
            if (result is SaveFacultyResult.Success) {
                if (faculty.hasUploadedImage) {
                    mediaRepository.deleteFacultyImage(faculty.imageUrl)
                }
            } else {
                mediaRepository.deleteFacultyImage(uploadedImageUrl)
            }
            result
        }
    }

    private suspend fun persist(faculty: Faculty): SaveFacultyResult =
        facultyRepository.saveFaculty(faculty).fold(
            onSuccess = { SaveFacultyResult.Success },
            onFailure = { SaveFacultyResult.SaveFailed(it.message) }
        )
}
