/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-10
 */
package com.example.gecbadminapp.data.repository

import com.example.gecbadminapp.core.common.safeCall
import com.example.gecbadminapp.core.coroutines.ApplicationScope
import com.example.gecbadminapp.core.coroutines.IoDispatcher
import com.example.gecbadminapp.data.local.ContentFileReader
import com.example.gecbadminapp.data.mapper.bannerFields
import com.example.gecbadminapp.data.mapper.toBannerOrNull
import com.example.gecbadminapp.data.remote.cloudinary.CloudinaryConfig
import com.example.gecbadminapp.data.remote.cloudinary.CloudinaryDataSource
import com.example.gecbadminapp.data.remote.cloudinary.CloudinaryException
import com.example.gecbadminapp.data.remote.cloudinary.UnsignedUploadEvent
import com.example.gecbadminapp.data.remote.firestore.FirestoreSchema.Banners
import com.example.gecbadminapp.data.remote.firestore.snapshotFlow
import com.example.gecbadminapp.domain.model.Banner
import com.example.gecbadminapp.domain.model.BannerDeleteStatus
import com.example.gecbadminapp.domain.model.BannerUploadStatus
import com.example.gecbadminapp.domain.repository.BannerRepository
import com.google.firebase.firestore.FirebaseFirestore
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class BannerRepositoryImpl @Inject constructor(
    firestore: FirebaseFirestore,
    private val cloudinaryDataSource: CloudinaryDataSource,
    private val contentFileReader: ContentFileReader,
    @ApplicationScope private val applicationScope: CoroutineScope,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : BannerRepository {

    private val collection = firestore.collection(Banners.COLLECTION)

    override fun observeBanners(): Flow<List<Banner>> =
        collection.orderBy(Banners.TIMESTAMP)
            .snapshotFlow()
            .map { snapshot -> snapshot.documents.mapNotNull { it.toBannerOrNull() } }
            .flowOn(ioDispatcher)

    override fun uploadBanner(imageUri: String): Flow<BannerUploadStatus> =
        channelFlow {
            applicationScope.launch {
                runUpload(imageUri) { status -> trySend(status) }
            }.join()
        }.buffer(Channel.UNLIMITED)

    override fun deleteBanner(banner: Banner): Flow<BannerDeleteStatus> =
        channelFlow {
            applicationScope.launch {
                runDelete(banner) { status -> trySend(status) }
            }.join()
        }.buffer(Channel.UNLIMITED)

    private suspend fun runUpload(imageUri: String, emit: (BannerUploadStatus) -> Unit) {
        emit(BannerUploadStatus.Preparing)
        try {
            val size = contentFileReader.sizeOf(imageUri)
            if (size != null && size > CloudinaryConfig.MAX_UPLOAD_BYTES) {
                emit(BannerUploadStatus.UploadFailed(MESSAGE_IMAGE_TOO_LARGE))
                return
            }
            cloudinaryDataSource
                .uploadUnsignedImage(imageUri, CloudinaryConfig.BANNER_UPLOAD_PRESET)
                .collect { event ->
                    when (event) {
                        UnsignedUploadEvent.Started -> emit(BannerUploadStatus.Starting)
                        is UnsignedUploadEvent.Progress -> emit(BannerUploadStatus.Uploading(event.percent))
                        is UnsignedUploadEvent.Rescheduled -> emit(BannerUploadStatus.Rescheduled(event.reason))
                        is UnsignedUploadEvent.Succeeded -> {
                            emit(BannerUploadStatus.Saving)
                            emit(saveRecord(event.secureUrl, event.publicId))
                        }
                    }
                }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            emit(BannerUploadStatus.UploadFailed(exception.message ?: MESSAGE_UNKNOWN_ERROR))
        }
    }

    private suspend fun saveRecord(imageUrl: String, publicId: String): BannerUploadStatus {
        val timestamp = System.currentTimeMillis()
        return safeCall {
            collection.add(bannerFields(imageUrl, publicId, timestamp)).await()
        }.fold(
            onSuccess = { reference ->
                BannerUploadStatus.Completed(Banner(reference.id, imageUrl, publicId, timestamp))
            },
            onFailure = { BannerUploadStatus.SaveFailed(it.message) }
        )
    }

    private suspend fun runDelete(banner: Banner, emit: (BannerDeleteStatus) -> Unit) {
        emit(BannerDeleteStatus.DeletingImage)
        val imageError = deleteImage(banner.publicId)

        if (imageError == null) {
            emit(BannerDeleteStatus.RemovingRecord)
            deleteRecord(banner.id).fold(
                onSuccess = { emit(BannerDeleteStatus.Completed) },
                onFailure = { emit(BannerDeleteStatus.RecordFailed(it.message)) }
            )
        } else {
            emit(BannerDeleteStatus.RemovingRecordAfterImageFailure)
            deleteRecord(banner.id).fold(
                onSuccess = { emit(BannerDeleteStatus.CompletedWithImageFailure(imageError)) },
                onFailure = { emit(BannerDeleteStatus.BothFailed(imageError, it.message)) }
            )
        }
    }

    private suspend fun deleteImage(publicId: String): String? =
        try {
            cloudinaryDataSource.destroy(CloudinaryConfig.RESOURCE_IMAGE, publicId)
            null
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: CloudinaryException) {
            "Failed to delete from Cloudinary: ${exception.message}"
        } catch (exception: IOException) {
            "Network error: ${exception.message}"
        } catch (exception: Exception) {
            "Error: ${exception.message}"
        }

    private suspend fun deleteRecord(bannerId: String): Result<Unit> =
        safeCall<Unit> {
            collection.document(bannerId).delete().await()
        }

    private companion object {
        const val MESSAGE_IMAGE_TOO_LARGE = "Image is larger than 10MB"
        const val MESSAGE_UNKNOWN_ERROR = "Unknown error"
    }
}
