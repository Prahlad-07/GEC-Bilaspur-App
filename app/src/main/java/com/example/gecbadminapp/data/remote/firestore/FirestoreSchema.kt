/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-05
 */
package com.example.gecbadminapp.data.remote.firestore

internal object FirestoreSchema {

    object Banners {
        const val COLLECTION = "banners"
        const val IMAGE_URL = "imageUrl"
        const val PUBLIC_ID = "publicId"
        const val TIMESTAMP = "timestamp"
    }

    object Faculty {
        const val COLLECTION = "faculty"
        const val ID = "id"
        const val NAME = "name"
        const val EMAIL = "email"
        const val PHONE = "phone"
        const val DEPARTMENT = "department"
        const val DESIGNATION = "designation"
        const val QUALIFICATION = "qualification"
        const val EXPERIENCE = "experience"
        const val SPECIALIZATION = "specialization"
        const val IMAGE_URL = "imageUrl"
        const val JOINING_DATE = "joiningDate"
        const val ACTIVE = "active"
        const val LEGACY_ACTIVE = "isActive"
    }

    object Notices {
        const val COLLECTION = "notices"
        const val ID = "id"
        const val TITLE = "title"
        const val DESCRIPTION = "description"
        const val CATEGORY = "category"
        const val PRIORITY = "priority"
        const val PDF_URL = "pdfUrl"
        const val PUBLISH_DATE = "publishDate"
        const val PUBLISHED_BY = "publishedBy"
        const val DEPARTMENT = "department"
        const val ACTIVE = "active"
        const val LEGACY_ACTIVE = "isActive"
        const val CREATED_AT = "createdAt"
    }

    object Timetable {
        const val COLLECTION = "timetable"
        const val YEAR = "year"
        const val BRANCH = "branch"
        const val DAY = "day"
        const val TIME_SLOT = "timeSlot"
        const val SUBJECT = "subject"
        const val TEACHER_NAME = "teacherName"
        const val ROOM_NUMBER = "roomNumber"
        const val SUBJECT_CODE = "subjectCode"
        const val TYPE = "type"
        const val IS_ACTIVE = "isActive"
        const val LAST_UPDATED = "lastUpdated"
        const val LEGACY_DEPARTMENT = "department"
        const val LEGACY_SEMESTER = "semester"
    }
}
