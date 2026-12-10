/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-08
 */
package com.example.gecbadminapp.data.mapper

import com.example.gecbadminapp.data.remote.firestore.FirestoreSchema.Notices as Fields
import com.example.gecbadminapp.data.remote.firestore.flagOrNull
import com.example.gecbadminapp.data.remote.firestore.long
import com.example.gecbadminapp.data.remote.firestore.text
import com.example.gecbadminapp.data.remote.firestore.textOrNull
import com.example.gecbadminapp.domain.model.Notice
import com.google.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.toNotice(): Notice =
    Notice(
        id = id,
        title = text(Fields.TITLE),
        description = text(Fields.DESCRIPTION),
        category = text(Fields.CATEGORY),
        priority = textOrNull(Fields.PRIORITY)?.takeIf { it.isNotBlank() } ?: Notice.DEFAULT_PRIORITY,
        pdfUrl = text(Fields.PDF_URL),
        publishDate = text(Fields.PUBLISH_DATE),
        publishedBy = text(Fields.PUBLISHED_BY),
        department = text(Fields.DEPARTMENT),
        isActive = flagOrNull(Fields.ACTIVE) ?: flagOrNull(Fields.LEGACY_ACTIVE) ?: true,
        createdAt = long(Fields.CREATED_AT)
    )

internal fun Notice.toFirestoreFields(documentId: String, createdAt: Long): Map<String, Any> =
    mapOf(
        Fields.ID to documentId,
        Fields.TITLE to title,
        Fields.DESCRIPTION to description,
        Fields.CATEGORY to category,
        Fields.PRIORITY to priority,
        Fields.PDF_URL to pdfUrl,
        Fields.PUBLISH_DATE to publishDate,
        Fields.PUBLISHED_BY to publishedBy,
        Fields.ACTIVE to isActive,
        Fields.CREATED_AT to createdAt
    )
