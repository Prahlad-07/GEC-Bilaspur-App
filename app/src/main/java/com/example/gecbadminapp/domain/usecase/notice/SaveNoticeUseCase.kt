/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-02-18
 */
package com.example.gecbadminapp.domain.usecase.notice

import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.domain.repository.MediaRepository
import com.example.gecbadminapp.domain.repository.NoticeRepository
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

sealed interface SaveNoticeResult {

    data object Success : SaveNoticeResult

    data class PdfUploadFailed(val message: String?) : SaveNoticeResult

    data class SaveFailed(val message: String?) : SaveNoticeResult
}

class SaveNoticeUseCase @Inject constructor(
    private val noticeRepository: NoticeRepository,
    private val mediaRepository: MediaRepository
) {

    suspend operator fun invoke(notice: Notice, newPdfUri: String?): SaveNoticeResult {
        if (newPdfUri == null) {
            return persist(notice)
        }

        val uploadedPdfUrl = mediaRepository.uploadNoticePdf(newPdfUri)
            .getOrElse { return SaveNoticeResult.PdfUploadFailed(it.message) }

        return withContext(NonCancellable) {
            val result = persist(notice.copy(pdfUrl = uploadedPdfUrl))
            if (result is SaveNoticeResult.Success) {
                if (notice.hasAttachment) {
                    mediaRepository.deleteNoticePdf(notice.pdfUrl)
                }
            } else {
                mediaRepository.deleteNoticePdf(uploadedPdfUrl)
            }
            result
        }
    }

    private suspend fun persist(notice: Notice): SaveNoticeResult =
        noticeRepository.saveNotice(notice).fold(
            onSuccess = { SaveNoticeResult.Success },
            onFailure = { SaveNoticeResult.SaveFailed(it.message) }
        )
}
