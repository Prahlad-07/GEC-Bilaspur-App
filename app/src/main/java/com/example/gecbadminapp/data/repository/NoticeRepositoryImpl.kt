/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-13
 */
package com.example.gecbadminapp.data.repository

import com.example.gecbadminapp.core.common.safeCall
import com.example.gecbadminapp.core.coroutines.IoDispatcher
import com.example.gecbadminapp.data.mapper.toFirestoreFields
import com.example.gecbadminapp.data.mapper.toNotice
import com.example.gecbadminapp.data.remote.firestore.FirestoreSchema.Notices
import com.example.gecbadminapp.data.remote.firestore.snapshotFlow
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.domain.repository.NoticeRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NoticeRepositoryImpl @Inject constructor(
    firestore: FirebaseFirestore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : NoticeRepository {

    private val collection = firestore.collection(Notices.COLLECTION)

    override fun observeNotices(): Flow<List<Notice>> =
        collection.orderBy(Notices.CREATED_AT, Query.Direction.DESCENDING)
            .snapshotFlow()
            .map { snapshot -> snapshot.documents.map { it.toNotice() } }
            .flowOn(ioDispatcher)

    override suspend fun saveNotice(notice: Notice): Result<Unit> =
        safeCall<Unit> {
            val document = if (notice.id.isBlank()) collection.document() else collection.document(notice.id)
            val createdAt = notice.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis()
            document.set(notice.toFirestoreFields(document.id, createdAt), SetOptions.merge()).await()
        }

    override suspend fun deleteNotice(noticeId: String): Result<Unit> =
        safeCall<Unit> {
            require(noticeId.isNotBlank()) { MESSAGE_MISSING_ID }
            collection.document(noticeId).delete().await()
        }

    private companion object {
        const val MESSAGE_MISSING_ID = "Notice has no identifier"
    }
}
