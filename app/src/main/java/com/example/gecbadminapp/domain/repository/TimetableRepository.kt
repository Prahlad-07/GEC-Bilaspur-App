/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-09
 */
package com.example.gecbadminapp.domain.repository

import com.example.gecbadminapp.domain.model.TimetableEntry
import kotlinx.coroutines.flow.Flow

interface TimetableRepository {

    fun observeActiveEntries(): Flow<List<TimetableEntry>>

    suspend fun saveEntry(entry: TimetableEntry): Result<Unit>

    suspend fun deactivateEntry(entryId: String): Result<Unit>
}
