/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-21
 */
package com.example.gecbadminapp.data.repository

import com.example.gecbadminapp.core.common.safeCall
import com.example.gecbadminapp.data.local.ContentFileReader
import com.example.gecbadminapp.data.remote.cloudinary.CloudinaryConfig
import com.example.gecbadminapp.data.remote.cloudinary.CloudinaryDataSource
import com.example.gecbadminapp.data.remote.cloudinary.CloudinaryUrlParser
import com.example.gecbadminapp.domain.repository.MediaRepository
import java.util.UUID
import javax.inject.Inject

class MediaRepositoryImpl @Inject constructor(
    private val cloudinaryDataSource: CloudinaryDataSource,
    private val contentFileReader: ContentFileReader
) : MediaRepository {

    override suspend fun uploadFacultyImage(imageUri: String): Result<String> =
        safeCall {
            val bytes = contentFileReader.readBytes(imageUri, CloudinaryConfig.MAX_UPLOAD_BYTES)
            cloudinaryDataSource.uploadSignedImage(
                bytes = bytes,
                uploadPreset = CloudinaryConfig.FACULTY_UPLOAD_PRESET,
                folder = CloudinaryConfig.FACULTY_FOLDER
            )
        }

    override suspend fun deleteFacultyImage(imageUrl: String): Result<Unit> =
        safeCall<Unit> {
            val publicId = CloudinaryUrlParser.imagePublicId(imageUrl) ?: return@safeCall
            cloudinaryDataSource.destroy(CloudinaryConfig.RESOURCE_IMAGE, publicId)
        }

    override suspend fun uploadNoticePdf(pdfUri: String): Result<String> =
        safeCall {
            val bytes = contentFileReader.readBytes(pdfUri, CloudinaryConfig.MAX_UPLOAD_BYTES)
            val timestampSeconds = System.currentTimeMillis() / MILLIS_PER_SECOND
            val uniqueSuffix = UUID.randomUUID().toString().take(UNIQUE_SUFFIX_LENGTH)
            cloudinaryDataSource.uploadSignedRawFile(
                bytes = bytes,
                uploadPreset = CloudinaryConfig.NOTICE_UPLOAD_PRESET,
                folder = CloudinaryConfig.NOTICE_FOLDER,
                publicId = "pdf_${timestampSeconds}_$uniqueSuffix",
                fileName = CloudinaryConfig.NOTICE_FILE_NAME,
                mimeType = CloudinaryConfig.NOTICE_MIME_TYPE
            )
        }

    override suspend fun deleteNoticePdf(pdfUrl: String): Result<Unit> =
        safeCall<Unit> {
            val publicId = CloudinaryUrlParser.rawPublicId(pdfUrl)
            if (publicId.isEmpty()) return@safeCall
            cloudinaryDataSource.destroy(CloudinaryConfig.RESOURCE_RAW, publicId)
        }

    private companion object {
        const val MILLIS_PER_SECOND = 1000L
        const val UNIQUE_SUFFIX_LENGTH = 8
    }
}
