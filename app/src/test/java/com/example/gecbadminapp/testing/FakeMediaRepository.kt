/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-06
 */
package com.example.gecbadminapp.testing

import com.example.gecbadminapp.domain.repository.MediaRepository

class FakeMediaRepository : MediaRepository {

    var imageUploadResult: Result<String> = Result.success(UPLOADED_IMAGE_URL)
    var pdfUploadResult: Result<String> = Result.success(UPLOADED_PDF_URL)

    val uploadedImageUris = mutableListOf<String>()
    val deletedImageUrls = mutableListOf<String>()
    val uploadedPdfUris = mutableListOf<String>()
    val deletedPdfUrls = mutableListOf<String>()

    override suspend fun uploadFacultyImage(imageUri: String): Result<String> {
        uploadedImageUris += imageUri
        return imageUploadResult
    }

    override suspend fun deleteFacultyImage(imageUrl: String): Result<Unit> {
        deletedImageUrls += imageUrl
        return Result.success(Unit)
    }

    override suspend fun uploadNoticePdf(pdfUri: String): Result<String> {
        uploadedPdfUris += pdfUri
        return pdfUploadResult
    }

    override suspend fun deleteNoticePdf(pdfUrl: String): Result<Unit> {
        deletedPdfUrls += pdfUrl
        return Result.success(Unit)
    }

    companion object {
        const val UPLOADED_IMAGE_URL = "https://res.cloudinary.com/demo/image/upload/v2/faculty_images/new.jpg"
        const val UPLOADED_PDF_URL = "https://res.cloudinary.com/demo/raw/upload/v2/ManageNotices/new"
    }
}
