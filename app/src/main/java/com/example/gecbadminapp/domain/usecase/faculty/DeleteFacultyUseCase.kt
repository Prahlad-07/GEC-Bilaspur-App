/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-02-16
 */
package com.example.gecbadminapp.domain.usecase.faculty

import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.repository.FacultyRepository
import com.example.gecbadminapp.domain.repository.MediaRepository
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class DeleteFacultyUseCase @Inject constructor(
    private val facultyRepository: FacultyRepository,
    private val mediaRepository: MediaRepository
) {

    suspend operator fun invoke(faculty: Faculty): Result<Unit> =
        withContext(NonCancellable) {
            val result = facultyRepository.deleteFaculty(faculty.id)
            if (result.isSuccess && faculty.hasUploadedImage) {
                mediaRepository.deleteFacultyImage(faculty.imageUrl)
            }
            result
        }
}
