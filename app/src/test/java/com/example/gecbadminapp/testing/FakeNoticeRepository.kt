/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-08
 */
package com.example.gecbadminapp.testing

import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.domain.repository.NoticeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNoticeRepository : NoticeRepository {

    var saveResult: Result<Unit> = Result.success(Unit)
    var deleteResult: Result<Unit> = Result.success(Unit)

    val savedNotices = mutableListOf<Notice>()
    val deletedIds = mutableListOf<String>()

    private val notices = MutableStateFlow<List<Notice>>(emptyList())

    fun emit(list: List<Notice>) {
        notices.value = list
    }

    override fun observeNotices(): Flow<List<Notice>> = notices

    override suspend fun saveNotice(notice: Notice): Result<Unit> {
        savedNotices += notice
        return saveResult
    }

    override suspend fun deleteNotice(noticeId: String): Result<Unit> {
        deletedIds += noticeId
        return deleteResult
    }
}
