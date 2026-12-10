/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-27
 */
package com.example.gecbadminapp.presentation.admin.banner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.domain.model.Banner
import com.example.gecbadminapp.domain.model.BannerDeleteStatus
import com.example.gecbadminapp.domain.model.BannerUploadStatus
import com.example.gecbadminapp.domain.repository.BannerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ManageBannerViewModel @Inject constructor(
    private val bannerRepository: BannerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageBannerUiState())
    val uiState: StateFlow<ManageBannerUiState> = _uiState.asStateFlow()

    private var uploadStatusClearJob: Job? = null
    private var deleteStatusClearJob: Job? = null
    private var isSavingUpload = false

    init {
        observeBanners()
    }

    fun onImagePicked(imageUri: String?) {
        _uiState.update { it.copy(imageUri = imageUri, uploadStatus = null, deleteStatus = null) }
    }

    fun onUploadClick() {
        val state = _uiState.value
        val imageUri = state.imageUri ?: return
        if (state.isUploading || isSavingUpload) return

        onUploadStatus(BannerUploadStatus.Preparing)
        viewModelScope.launch {
            bannerRepository.uploadBanner(imageUri).collect { status -> onUploadStatus(status) }
        }
    }

    fun onCancelClick() {
        _uiState.update { it.copy(imageUri = null, uploadStatus = null, deleteStatus = null) }
    }

    fun onDeleteClick(banner: Banner) {
        if (_uiState.value.isDeleting) return

        onDeleteStatus(BannerDeleteStatus.DeletingImage)
        viewModelScope.launch {
            bannerRepository.deleteBanner(banner).collect { status -> onDeleteStatus(status) }
        }
    }

    private fun observeBanners() {
        viewModelScope.launch {
            bannerRepository.observeBanners().asResource().collect { resource ->
                when (resource) {
                    Resource.Loading -> _uiState.update { it.copy(isLoading = true) }

                    is Resource.Success -> _uiState.update {
                        it.copy(banners = resource.data, isLoading = false)
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(uploadStatus = "Failed to load banners: ${resource.message}", isLoading = false)
                    }
                }
            }
        }
    }

    private fun onUploadStatus(status: BannerUploadStatus) {
        isSavingUpload = status == BannerUploadStatus.Saving
        when (status) {
            BannerUploadStatus.Preparing -> _uiState.update {
                it.copy(isUploading = true, uploadStatus = "Uploading...", deleteStatus = null)
            }

            BannerUploadStatus.Starting ->
                showUploadStatus("Starting upload...", isUploading = true)

            is BannerUploadStatus.Uploading ->
                showUploadStatus("Uploading... ${status.percent}%", isUploading = true)

            is BannerUploadStatus.Rescheduled ->
                showUploadStatus("Upload rescheduled: ${status.reason}", isUploading = false)

            BannerUploadStatus.Saving ->
                showUploadStatus("Upload successful! Saving to database...", isUploading = false)

            is BannerUploadStatus.Completed -> {
                _uiState.update {
                    it.copy(isUploading = false, uploadStatus = UPLOAD_COMPLETED_MESSAGE, imageUri = null)
                }
                clearUploadStatusLater()
            }

            is BannerUploadStatus.UploadFailed ->
                showUploadStatus("Upload failed: ${status.reason}", isUploading = false)

            is BannerUploadStatus.SaveFailed ->
                showUploadStatus("Failed to save to database: ${status.reason}", isUploading = false)
        }
    }

    private fun onDeleteStatus(status: BannerDeleteStatus) {
        when (status) {
            BannerDeleteStatus.DeletingImage -> _uiState.update {
                it.copy(isDeleting = true, deleteStatus = "Deleting from Cloudinary...", uploadStatus = null)
            }

            BannerDeleteStatus.RemovingRecord ->
                showDeleteStatus("Deleted from Cloudinary. Removing from database...", isDeleting = true)

            BannerDeleteStatus.RemovingRecordAfterImageFailure ->
                showDeleteStatus("Cloudinary deletion failed. Removing from database anyway...", isDeleting = true)

            BannerDeleteStatus.Completed -> {
                showDeleteStatus(DELETE_COMPLETED_MESSAGE, isDeleting = false)
                clearDeleteStatusLater()
            }

            is BannerDeleteStatus.CompletedWithImageFailure ->
                showDeleteStatus(
                    "Removed from database (Cloudinary deletion failed: ${status.imageError})",
                    isDeleting = false
                )

            is BannerDeleteStatus.RecordFailed ->
                showDeleteStatus("Failed to remove from database: ${status.reason}", isDeleting = false)

            is BannerDeleteStatus.BothFailed ->
                showDeleteStatus(
                    "Failed to delete: ${status.imageError} AND ${status.recordError}",
                    isDeleting = false
                )
        }
    }

    private fun showUploadStatus(message: String, isUploading: Boolean) {
        _uiState.update { it.copy(uploadStatus = message, isUploading = isUploading) }
    }

    private fun showDeleteStatus(message: String, isDeleting: Boolean) {
        _uiState.update { it.copy(deleteStatus = message, isDeleting = isDeleting) }
    }

    private fun clearUploadStatusLater() {
        uploadStatusClearJob?.cancel()
        uploadStatusClearJob = viewModelScope.launch {
            delay(STATUS_CLEAR_DELAY_MILLIS)
            _uiState.update { state ->
                if (state.uploadStatus == UPLOAD_COMPLETED_MESSAGE) state.copy(uploadStatus = null) else state
            }
        }
    }

    private fun clearDeleteStatusLater() {
        deleteStatusClearJob?.cancel()
        deleteStatusClearJob = viewModelScope.launch {
            delay(STATUS_CLEAR_DELAY_MILLIS)
            _uiState.update { state ->
                if (state.deleteStatus == DELETE_COMPLETED_MESSAGE) state.copy(deleteStatus = null) else state
            }
        }
    }

    private companion object {
        const val UPLOAD_COMPLETED_MESSAGE = "Banner added successfully!"
        const val DELETE_COMPLETED_MESSAGE = "Banner deleted successfully!"
        const val STATUS_CLEAR_DELAY_MILLIS = 3_000L
    }
}
