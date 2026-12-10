/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-15
 */
package com.example.gecbadminapp.data.repository

import com.example.gecbadminapp.core.common.safeCall
import com.example.gecbadminapp.core.coroutines.IoDispatcher
import com.example.gecbadminapp.data.mapper.toFirestoreFields
import com.example.gecbadminapp.data.mapper.toTimetableEntry
import com.example.gecbadminapp.data.remote.firestore.FirestoreSchema.Timetable
import com.example.gecbadminapp.data.remote.firestore.snapshotFlow
import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.domain.repository.TimetableRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TimetableRepositoryImpl @Inject constructor(
    firestore: FirebaseFirestore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : TimetableRepository {

    private val collection = firestore.collection(Timetable.COLLECTION)

    override fun observeActiveEntries(): Flow<List<TimetableEntry>> =
        collection.whereEqualTo(Timetable.IS_ACTIVE, true)
            .snapshotFlow()
            .map { snapshot -> snapshot.documents.map { it.toTimetableEntry() } }
            .flowOn(ioDispatcher)

    override suspend fun saveEntry(entry: TimetableEntry): Result<Unit> =
        safeCall<Unit> {
            val document = if (entry.id.isBlank()) collection.document() else collection.document(entry.id)
            document.set(entry.toFirestoreFields(System.currentTimeMillis()), SetOptions.merge()).await()
        }

    override suspend fun deactivateEntry(entryId: String): Result<Unit> =
        safeCall<Unit> {
            require(entryId.isNotBlank()) { MESSAGE_MISSING_ID }
            collection.document(entryId).update(Timetable.IS_ACTIVE, false).await()
        }

    private companion object {
        const val MESSAGE_MISSING_ID = "Timetable entry has no identifier"
    }
}
