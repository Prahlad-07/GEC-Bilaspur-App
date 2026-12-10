/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-26
 */
package com.example.gecbadminapp.domain.usecase.notice

import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.testing.FakeMediaRepository
import com.example.gecbadminapp.testing.FakeNoticeRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveNoticeUseCaseTest {

    private val noticeRepository = FakeNoticeRepository()
    private val mediaRepository = FakeMediaRepository()
    private val saveNotice = SaveNoticeUseCase(noticeRepository, mediaRepository)

    private val existing = Notice(
        id = "notice-1",
        title = "Mid semester exam",
        pdfUrl = "https://res.cloudinary.com/demo/raw/upload/v1/ManageNotices/old"
    )

    @Test
    fun savingWithoutANewPdfUploadsNothing() = runTest {
        val result = saveNotice(existing, newPdfUri = null)

        assertEquals(SaveNoticeResult.Success, result)
        assertEquals(listOf(existing), noticeRepository.savedNotices)
        assertTrue(mediaRepository.uploadedPdfUris.isEmpty())
        assertTrue(mediaRepository.deletedPdfUrls.isEmpty())
    }

    @Test
    fun newPdfIsUploadedSavedAndTheOldOneRemoved() = runTest {
        val result = saveNotice(existing, newPdfUri = "content://documents/3")

        assertEquals(SaveNoticeResult.Success, result)
        assertEquals(listOf("content://documents/3"), mediaRepository.uploadedPdfUris)
        assertEquals(
            listOf(existing.copy(pdfUrl = FakeMediaRepository.UPLOADED_PDF_URL)),
            noticeRepository.savedNotices
        )
        assertEquals(listOf(existing.pdfUrl), mediaRepository.deletedPdfUrls)
    }

    @Test
    fun firstPdfOfANoticeDeletesNothing() = runTest {
        saveNotice(existing.copy(pdfUrl = ""), newPdfUri = "content://documents/3")

        assertTrue(mediaRepository.deletedPdfUrls.isEmpty())
    }

    @Test
    fun failedUploadSavesNothing() = runTest {
        mediaRepository.pdfUploadResult = Result.failure(IllegalStateException("too large"))

        val result = saveNotice(existing, newPdfUri = "content://documents/3")

        assertEquals(SaveNoticeResult.PdfUploadFailed("too large"), result)
        assertTrue(noticeRepository.savedNotices.isEmpty())
    }

    @Test
    fun failedSaveRemovesTheFreshlyUploadedPdfAndKeepsTheOldOne() = runTest {
        noticeRepository.saveResult = Result.failure(IllegalStateException("permission denied"))

        val result = saveNotice(existing, newPdfUri = "content://documents/3")

        assertEquals(SaveNoticeResult.SaveFailed("permission denied"), result)
        assertEquals(listOf(FakeMediaRepository.UPLOADED_PDF_URL), mediaRepository.deletedPdfUrls)
    }
}
