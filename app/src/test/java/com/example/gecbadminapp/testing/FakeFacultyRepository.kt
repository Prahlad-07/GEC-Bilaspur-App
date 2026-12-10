/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-07
 */
package com.example.gecbadminapp.testing

import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.repository.FacultyRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeFacultyRepository : FacultyRepository {

    var saveResult: Result<Unit> = Result.success(Unit)
    var deleteResult: Result<Unit> = Result.success(Unit)
    var saveGate: CompletableDeferred<Unit>? = null

    val savedFaculty = mutableListOf<Faculty>()
    val deletedIds = mutableListOf<String>()

    private val faculty = MutableStateFlow<List<Faculty>>(emptyList())

    fun emit(list: List<Faculty>) {
        faculty.value = list
    }

    override fun observeFaculty(): Flow<List<Faculty>> = faculty

    override suspend fun saveFaculty(faculty: Faculty): Result<Unit> {
        savedFaculty += faculty
        saveGate?.await()
        return saveResult
    }

    override suspend fun deleteFaculty(facultyId: String): Result<Unit> {
        deletedIds += facultyId
        return deleteResult
    }
}
