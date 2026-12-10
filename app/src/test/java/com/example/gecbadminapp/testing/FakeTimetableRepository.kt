/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-06-10
 */
package com.example.gecbadminapp.testing

import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.domain.repository.TimetableRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTimetableRepository : TimetableRepository {

    var saveResult: Result<Unit> = Result.success(Unit)
    var deactivateResult: Result<Unit> = Result.success(Unit)
    var saveGate: CompletableDeferred<Unit>? = null

    val savedEntries = mutableListOf<TimetableEntry>()
    val deactivatedIds = mutableListOf<String>()

    private val entries = MutableStateFlow<List<TimetableEntry>>(emptyList())

    fun emit(list: List<TimetableEntry>) {
        entries.value = list
    }

    override fun observeActiveEntries(): Flow<List<TimetableEntry>> = entries

    override suspend fun saveEntry(entry: TimetableEntry): Result<Unit> {
        savedEntries += entry
        saveGate?.await()
        return saveResult
    }

    override suspend fun deactivateEntry(entryId: String): Result<Unit> {
        deactivatedIds += entryId
        return deactivateResult
    }
}
