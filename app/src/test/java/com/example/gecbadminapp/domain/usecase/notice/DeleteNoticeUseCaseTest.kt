/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-27
 */
package com.example.gecbadminapp.domain.usecase.notice

import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.testing.FakeMediaRepository
import com.example.gecbadminapp.testing.FakeNoticeRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteNoticeUseCaseTest {

    private val noticeRepository = FakeNoticeRepository()
    private val mediaRepository = FakeMediaRepository()
    private val deleteNotice = DeleteNoticeUseCase(noticeRepository, mediaRepository)

    private val notice = Notice(
        id = "notice-1",
        pdfUrl = "https://res.cloudinary.com/demo/raw/upload/v1/ManageNotices/old"
    )

    @Test
    fun deletingRemovesTheRecordAndItsPdf() = runTest {
        val result = deleteNotice(notice)

        assertTrue(result.isSuccess)
        assertEquals(listOf("notice-1"), noticeRepository.deletedIds)
        assertEquals(listOf(notice.pdfUrl), mediaRepository.deletedPdfUrls)
    }

    @Test
    fun noticeWithoutAPdfDeletesOnlyTheRecord() = runTest {
        deleteNotice(notice.copy(pdfUrl = ""))

        assertEquals(listOf("notice-1"), noticeRepository.deletedIds)
        assertTrue(mediaRepository.deletedPdfUrls.isEmpty())
    }

    @Test
    fun failedRecordDeletionKeepsThePdf() = runTest {
        noticeRepository.deleteResult = Result.failure(IllegalStateException("offline"))

        val result = deleteNotice(notice)

        assertTrue(result.isFailure)
        assertTrue(mediaRepository.deletedPdfUrls.isEmpty())
    }
}
