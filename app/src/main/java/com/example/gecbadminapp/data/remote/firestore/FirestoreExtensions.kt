/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-06
 */
package com.example.gecbadminapp.data.remote.firestore

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

internal fun Query.snapshotFlow(): Flow<QuerySnapshot> =
    callbackFlow {
        val registration = addSnapshotListener { snapshot, error ->
            when {
                error != null -> close(error)
                snapshot != null -> trySend(snapshot)
            }
        }
        awaitClose { registration.remove() }
    }.conflate()

internal fun DocumentSnapshot.textOrNull(field: String): String? = get(field)?.toString()

internal fun DocumentSnapshot.text(field: String): String = textOrNull(field).orEmpty()

internal fun DocumentSnapshot.trimmedText(field: String): String = text(field).trim()

internal fun DocumentSnapshot.long(field: String, default: Long = 0L): Long =
    (get(field) as? Number)?.toLong() ?: default

internal fun DocumentSnapshot.flagOrNull(field: String): Boolean? = get(field) as? Boolean
