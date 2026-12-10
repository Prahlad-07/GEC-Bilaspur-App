/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-03
 */
package com.example.gecbadminapp.domain.repository

import com.example.gecbadminapp.domain.model.Faculty
import kotlinx.coroutines.flow.Flow

interface FacultyRepository {

    fun observeFaculty(): Flow<List<Faculty>>

    suspend fun saveFaculty(faculty: Faculty): Result<Unit>

    suspend fun deleteFaculty(facultyId: String): Result<Unit>
}
