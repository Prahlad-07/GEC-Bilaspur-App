/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-08
 */
package com.example.gecbadminapp.data.repository

import com.example.gecbadminapp.core.common.safeCall
import com.example.gecbadminapp.core.coroutines.IoDispatcher
import com.example.gecbadminapp.data.mapper.toFaculty
import com.example.gecbadminapp.data.mapper.toFirestoreFields
import com.example.gecbadminapp.data.remote.firestore.FirestoreSchema
import com.example.gecbadminapp.data.remote.firestore.snapshotFlow
import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.repository.FacultyRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FacultyRepositoryImpl @Inject constructor(
    firestore: FirebaseFirestore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : FacultyRepository {

    private val collection = firestore.collection(FirestoreSchema.Faculty.COLLECTION)

    override fun observeFaculty(): Flow<List<Faculty>> =
        collection.snapshotFlow()
            .map { snapshot -> snapshot.documents.map { it.toFaculty() } }
            .flowOn(ioDispatcher)

    override suspend fun saveFaculty(faculty: Faculty): Result<Unit> =
        safeCall<Unit> {
            val document = if (faculty.id.isBlank() || faculty.id == NULL_ID) {
                collection.document()
            } else {
                collection.document(faculty.id)
            }
            document.set(faculty.toFirestoreFields(document.id), SetOptions.merge()).await()
        }

    override suspend fun deleteFaculty(facultyId: String): Result<Unit> =
        safeCall<Unit> {
            require(facultyId.isNotBlank()) { MESSAGE_MISSING_ID }
            collection.document(facultyId).delete().await()
        }

    private companion object {
        const val NULL_ID = "null"
        const val MESSAGE_MISSING_ID = "Faculty record has no identifier"
    }
}
