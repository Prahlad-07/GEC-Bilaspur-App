/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-07
 */
package com.example.gecbadminapp.domain.repository

import com.example.gecbadminapp.domain.model.Notice
import kotlinx.coroutines.flow.Flow

interface NoticeRepository {

    fun observeNotices(): Flow<List<Notice>>

    suspend fun saveNotice(notice: Notice): Result<Unit>

    suspend fun deleteNotice(noticeId: String): Result<Unit>
}
