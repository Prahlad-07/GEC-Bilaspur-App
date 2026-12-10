/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-10
 */
package com.example.gecbadminapp.data.mapper

import com.example.gecbadminapp.data.remote.firestore.FirestoreSchema.Timetable as Fields
import com.example.gecbadminapp.data.remote.firestore.long
import com.example.gecbadminapp.data.remote.firestore.textOrNull
import com.example.gecbadminapp.data.remote.firestore.trimmedText
import com.example.gecbadminapp.domain.model.TimetableEntry
import com.google.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.toTimetableEntry(): TimetableEntry =
    TimetableEntry(
        id = id,
        year = firstText(Fields.YEAR, Fields.LEGACY_SEMESTER),
        branch = firstText(Fields.BRANCH, Fields.LEGACY_DEPARTMENT),
        day = trimmedText(Fields.DAY),
        timeSlot = trimmedText(Fields.TIME_SLOT),
        subject = trimmedText(Fields.SUBJECT),
        teacherName = trimmedText(Fields.TEACHER_NAME),
        roomNumber = trimmedText(Fields.ROOM_NUMBER),
        subjectCode = trimmedText(Fields.SUBJECT_CODE),
        type = trimmedText(Fields.TYPE).ifEmpty { TimetableEntry.DEFAULT_TYPE },
        isActive = true,
        lastUpdated = long(Fields.LAST_UPDATED)
    )

internal fun TimetableEntry.toFirestoreFields(lastUpdated: Long): Map<String, Any> =
    mapOf(
        Fields.YEAR to year,
        Fields.BRANCH to branch,
        Fields.DAY to day,
        Fields.TIME_SLOT to timeSlot,
        Fields.SUBJECT to subject,
        Fields.TEACHER_NAME to teacherName,
        Fields.ROOM_NUMBER to roomNumber,
        Fields.SUBJECT_CODE to subjectCode,
        Fields.IS_ACTIVE to isActive,
        Fields.LAST_UPDATED to lastUpdated
    )

private fun DocumentSnapshot.firstText(primary: String, fallback: String): String =
    (textOrNull(primary) ?: textOrNull(fallback)).orEmpty().trim()
