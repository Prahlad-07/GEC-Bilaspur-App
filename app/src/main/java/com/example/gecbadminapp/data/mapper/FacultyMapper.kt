/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-04
 */
package com.example.gecbadminapp.data.mapper

import com.example.gecbadminapp.data.remote.firestore.FirestoreSchema.Faculty as Fields
import com.example.gecbadminapp.data.remote.firestore.flagOrNull
import com.example.gecbadminapp.data.remote.firestore.text
import com.example.gecbadminapp.domain.model.Faculty
import com.google.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.toFaculty(): Faculty =
    Faculty(
        id = id,
        name = text(Fields.NAME),
        email = text(Fields.EMAIL),
        phone = text(Fields.PHONE),
        department = text(Fields.DEPARTMENT),
        designation = text(Fields.DESIGNATION),
        qualification = text(Fields.QUALIFICATION),
        experience = text(Fields.EXPERIENCE),
        specialization = text(Fields.SPECIALIZATION),
        imageUrl = text(Fields.IMAGE_URL),
        joiningDate = text(Fields.JOINING_DATE),
        isActive = flagOrNull(Fields.ACTIVE) ?: flagOrNull(Fields.LEGACY_ACTIVE) ?: true
    )

internal fun Faculty.toFirestoreFields(documentId: String): Map<String, Any> =
    mapOf(
        Fields.ID to documentId,
        Fields.NAME to name,
        Fields.EMAIL to email,
        Fields.PHONE to phone,
        Fields.DEPARTMENT to department,
        Fields.DESIGNATION to designation,
        Fields.QUALIFICATION to qualification,
        Fields.EXPERIENCE to experience,
        Fields.SPECIALIZATION to specialization,
        Fields.IMAGE_URL to imageUrl,
        Fields.JOINING_DATE to joiningDate,
        Fields.ACTIVE to isActive
    )
