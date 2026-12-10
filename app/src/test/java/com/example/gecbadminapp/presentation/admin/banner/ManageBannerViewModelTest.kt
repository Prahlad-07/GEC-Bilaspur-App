/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-06-30
 */
package com.example.gecbadminapp.presentation.admin.banner

import com.example.gecbadminapp.domain.model.Banner
import com.example.gecbadminapp.domain.model.BannerDeleteStatus
import com.example.gecbadminapp.domain.model.BannerUploadStatus
import com.example.gecbadminapp.testing.FakeBannerRepository
import com.example.gecbadminapp.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ManageBannerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeBannerRepository()
    private val viewModel by lazy { ManageBannerViewModel(repository) }

    private val banner = Banner(
        id = "banner-1",
        imageUrl = "https://res.cloudinary.com/demo/image/upload/v1/banner.jpg",
        publicId = "banner",
        timestamp = 1L
    )

    @Test
    fun loadedBannersAreShown() = runTest {
        assertTrue(viewModel.uiState.value.banners.isEmpty())

        repository.emit(listOf(banner))
        runCurrent()

        assertEquals(listOf(banner), viewModel.uiState.value.banners)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun uploadWithoutAnImageDoesNothing() = runTest {
        viewModel.onUploadClick()
        runCurrent()

        assertTrue(repository.uploadRequests.isEmpty())
        assertFalse(viewModel.uiState.value.isUploading)
    }

    @Test
    fun secondUploadTapWhileUploadingIsIgnored() = runTest {
        viewModel.onImagePicked("content://banners/1")

        viewModel.onUploadClick()
        viewModel.onUploadClick()
        runCurrent()

        assertEquals(listOf("content://banners/1"), repository.uploadRequests)
        assertTrue(viewModel.uiState.value.isUploading)
        assertEquals("Uploading...", viewModel.uiState.value.uploadStatus)
    }

    @Test
    fun uploadTapWhileTheRecordIsBeingSavedIsIgnored() = runTest {
        viewModel.onImagePicked("content://banners/1")
        viewModel.onUploadClick()
        repository.uploadStatuses.trySend(BannerUploadStatus.Uploading(60))
        runCurrent()

        assertEquals("Uploading... 60%", viewModel.uiState.value.uploadStatus)

        repository.uploadStatuses.trySend(BannerUploadStatus.Saving)
        runCurrent()

        assertFalse(viewModel.uiState.value.isUploading)
        assertEquals("Upload successful! Saving to database...", viewModel.uiState.value.uploadStatus)

        viewModel.onUploadClick()
        runCurrent()

        assertEquals(1, repository.uploadRequests.size)
    }

    @Test
    fun completedUploadClearsTheSelectionAndLaterTheMessage() = runTest {
        viewModel.onImagePicked("content://banners/1")
        viewModel.onUploadClick()
        repository.uploadStatuses.trySend(BannerUploadStatus.Saving)
        repository.uploadStatuses.trySend(BannerUploadStatus.Completed(banner))
        runCurrent()

        assertNull(viewModel.uiState.value.imageUri)
        assertFalse(viewModel.uiState.value.isUploading)
        assertEquals("Banner added successfully!", viewModel.uiState.value.uploadStatus)

        advanceTimeBy(3_001)
        runCurrent()

        assertNull(viewModel.uiState.value.uploadStatus)
    }

    @Test
    fun failedUploadAllowsAnotherAttempt() = runTest {
        viewModel.onImagePicked("content://banners/1")
        viewModel.onUploadClick()
        repository.uploadStatuses.trySend(BannerUploadStatus.UploadFailed("timeout"))
        runCurrent()

        assertFalse(viewModel.uiState.value.isUploading)
        assertEquals("Upload failed: timeout", viewModel.uiState.value.uploadStatus)

        viewModel.onUploadClick()
        runCurrent()

        assertEquals(2, repository.uploadRequests.size)
    }

    @Test
    fun secondDeleteTapWhileDeletingIsIgnored() = runTest {
        viewModel.onDeleteClick(banner)
        viewModel.onDeleteClick(banner)
        runCurrent()

        assertEquals(listOf(banner), repository.deleteRequests)
        assertTrue(viewModel.uiState.value.isDeleting)
        assertEquals("Deleting from Cloudinary...", viewModel.uiState.value.deleteStatus)
    }

    @Test
    fun completedDeleteShowsAMessageThatClearsLater() = runTest {
        viewModel.onDeleteClick(banner)
        repository.deleteStatuses.trySend(BannerDeleteStatus.RemovingRecord)
        repository.deleteStatuses.trySend(BannerDeleteStatus.Completed)
        runCurrent()

        assertFalse(viewModel.uiState.value.isDeleting)
        assertEquals("Banner deleted successfully!", viewModel.uiState.value.deleteStatus)

        advanceTimeBy(3_001)
        runCurrent()

        assertNull(viewModel.uiState.value.deleteStatus)
    }

    @Test
    fun deleteThatFailsOnBothSidesReportsBothReasons() = runTest {
        viewModel.onDeleteClick(banner)
        repository.deleteStatuses.trySend(
            BannerDeleteStatus.BothFailed(imageError = "Network error: timeout", recordError = "permission denied")
        )
        runCurrent()

        assertFalse(viewModel.uiState.value.isDeleting)
        assertEquals(
            "Failed to delete: Network error: timeout AND permission denied",
            viewModel.uiState.value.deleteStatus
        )
    }

    @Test
    fun cancellingClearsTheSelectionAndMessages() = runTest {
        viewModel.onImagePicked("content://banners/1")

        viewModel.onCancelClick()
        runCurrent()

        assertNull(viewModel.uiState.value.imageUri)
        assertNull(viewModel.uiState.value.uploadStatus)
        assertNull(viewModel.uiState.value.deleteStatus)
    }
}
