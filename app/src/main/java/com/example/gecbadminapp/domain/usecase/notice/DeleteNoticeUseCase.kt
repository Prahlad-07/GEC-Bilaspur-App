/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-02-19
 */
package com.example.gecbadminapp.domain.usecase.notice

import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.domain.repository.MediaRepository
import com.example.gecbadminapp.domain.repository.NoticeRepository
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class DeleteNoticeUseCase @Inject constructor(
    private val noticeRepository: NoticeRepository,
    private val mediaRepository: MediaRepository
) {

    suspend operator fun invoke(notice: Notice): Result<Unit> =
        withContext(NonCancellable) {
            val result = noticeRepository.deleteNotice(notice.id)
            if (result.isSuccess && notice.hasAttachment) {
                mediaRepository.deleteNoticePdf(notice.pdfUrl)
            }
            result
        }
}
