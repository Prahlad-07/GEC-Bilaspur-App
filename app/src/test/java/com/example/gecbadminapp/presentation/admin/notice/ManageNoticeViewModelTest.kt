/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-06-24
 */
package com.example.gecbadminapp.presentation.admin.notice

import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.domain.usecase.notice.DeleteNoticeUseCase
import com.example.gecbadminapp.domain.usecase.notice.SaveNoticeUseCase
import com.example.gecbadminapp.testing.FakeMediaRepository
import com.example.gecbadminapp.testing.FakeNoticeRepository
import com.example.gecbadminapp.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ManageNoticeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val noticeRepository = FakeNoticeRepository()
    private val mediaRepository = FakeMediaRepository()
    private val viewModel by lazy {
        ManageNoticeViewModel(
            noticeRepository,
            SaveNoticeUseCase(noticeRepository, mediaRepository),
            DeleteNoticeUseCase(noticeRepository, mediaRepository)
        )
    }

    private val form = NoticeForm(
        title = "Exam schedule",
        description = "Mid semester exams start on Monday",
        category = "Examination",
        priority = "High",
        publishedBy = "Exam Cell"
    )

    private val existing = Notice(
        id = "notice-1",
        title = "Holiday",
        description = "College closed on Friday",
        category = "General",
        priority = "Low",
        pdfUrl = "https://res.cloudinary.com/demo/raw/upload/v1/ManageNotices/old",
        publishDate = "1700000000000",
        publishedBy = "Office",
        department = "All",
        isActive = false,
        createdAt = 1_700_000_000_000L
    )

    @Test
    fun blankTitleIsRejectedWithAMessage() = runTest {
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(form.copy(title = "   "))
        runCurrent()

        assertTrue(noticeRepository.savedNotices.isEmpty())
        assertTrue(viewModel.uiState.value.isEditorOpen)
        assertEquals(
            ManageNoticeEffect.ShowMessage("Please fill all required fields"),
            viewModel.effects.first()
        )
    }

    @Test
    fun newNoticeGetsAPublishDateAndCreationTime() = runTest {
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(form)
        runCurrent()

        val saved = noticeRepository.savedNotices.single()
        assertEquals("", saved.id)
        assertEquals("Exam schedule", saved.title)
        assertEquals("Examination", saved.category)
        assertEquals("High", saved.priority)
        assertEquals("Exam Cell", saved.publishedBy)
        assertTrue(saved.createdAt > 0L)
        assertEquals(saved.createdAt.toString(), saved.publishDate)
        assertTrue(saved.isActive)
        assertFalse(viewModel.uiState.value.isEditorOpen)
        assertFalse(viewModel.uiState.value.isOperationLoading)
    }

    @Test
    fun editingKeepsAttachmentDatesAndActiveFlag() = runTest {
        viewModel.onEditClick(existing)

        viewModel.onSaveClick(form)

        assertEquals(
            existing.copy(
                title = "Exam schedule",
                description = "Mid semester exams start on Monday",
                category = "Examination",
                priority = "High",
                publishedBy = "Exam Cell"
            ),
            noticeRepository.savedNotices.single()
        )
        assertTrue(mediaRepository.uploadedPdfUris.isEmpty())
        assertTrue(mediaRepository.deletedPdfUrls.isEmpty())
    }

    @Test
    fun pickedPdfIsUploadedAndReplacesTheOldOne() = runTest {
        viewModel.onEditClick(existing)
        viewModel.onPdfPicked("content://documents/3")

        viewModel.onSaveClick(form)

        assertEquals(listOf("content://documents/3"), mediaRepository.uploadedPdfUris)
        assertEquals(FakeMediaRepository.UPLOADED_PDF_URL, noticeRepository.savedNotices.single().pdfUrl)
        assertEquals(listOf(existing.pdfUrl), mediaRepository.deletedPdfUrls)
    }

    @Test
    fun failedPdfUploadSavesNothingAndShowsTheReason() = runTest {
        mediaRepository.pdfUploadResult = Result.failure(IllegalStateException("File is larger than 10MB"))
        observeState()
        viewModel.onAddClick()
        viewModel.onPdfPicked("content://documents/3")

        viewModel.onSaveClick(form)
        runCurrent()

        assertTrue(noticeRepository.savedNotices.isEmpty())
        assertEquals("PDF Upload failed: File is larger than 10MB", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.isEditorOpen)
    }

    @Test
    fun failedSaveShowsItsReason() = runTest {
        noticeRepository.saveResult = Result.failure(IllegalStateException("permission denied"))
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(form)
        runCurrent()

        assertEquals("permission denied", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.isEditorOpen)
        assertFalse(viewModel.uiState.value.isOperationLoading)
    }

    @Test
    fun failedSaveWithoutAReasonStillShowsAnError() = runTest {
        noticeRepository.saveResult = Result.failure(IllegalStateException())
        observeState()
        viewModel.onAddClick()

        viewModel.onSaveClick(form)
        runCurrent()

        assertEquals("Something went wrong. Please try again.", viewModel.uiState.value.error)
    }

    @Test
    fun confirmedDeleteRemovesTheNoticeAndItsPdf() = runTest {
        observeState()
        viewModel.onDeleteClick(existing)

        viewModel.onDeleteConfirm()
        runCurrent()

        assertEquals(listOf("notice-1"), noticeRepository.deletedIds)
        assertEquals(listOf(existing.pdfUrl), mediaRepository.deletedPdfUrls)
        assertNull(viewModel.uiState.value.noticePendingDelete)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun failedDeleteWithoutAReasonStillShowsAnError() = runTest {
        noticeRepository.deleteResult = Result.failure(IllegalStateException())
        observeState()
        viewModel.onDeleteClick(existing)

        viewModel.onDeleteConfirm()
        runCurrent()

        assertEquals("Something went wrong. Please try again.", viewModel.uiState.value.error)
        assertTrue(mediaRepository.deletedPdfUrls.isEmpty())
    }

    @Test
    fun listIsFilteredByCategory() = runTest {
        noticeRepository.emit(
            listOf(
                existing,
                existing.copy(id = "notice-2", title = "Placement drive", category = "Placement")
            )
        )
        observeState()
        runCurrent()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(listOf("notice-1", "notice-2"), viewModel.uiState.value.noticeList.map { it.id })

        viewModel.onCategoryChange("Placement")
        runCurrent()

        assertEquals(listOf("notice-2"), viewModel.uiState.value.noticeList.map { it.id })
    }

    private fun TestScope.observeState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }
}
