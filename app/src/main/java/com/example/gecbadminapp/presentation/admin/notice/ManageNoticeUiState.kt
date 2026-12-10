/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-09
 */
package com.example.gecbadminapp.presentation.admin.notice

import com.example.gecbadminapp.domain.model.Notice

data class ManageNoticeUiState(
    val isLoading: Boolean = true,
    val noticeList: List<Notice> = emptyList(),
    val selectedCategory: String = CATEGORY_ALL,
    val error: String? = null,
    val isOperationLoading: Boolean = false,
    val isEditorOpen: Boolean = false,
    val editingNotice: Notice? = null,
    val selectedPdfUri: String? = null,
    val noticePendingDelete: Notice? = null
) {
    companion object {
        const val CATEGORY_ALL = "All"
    }
}

data class NoticeForm(
    val title: String,
    val description: String,
    val category: String,
    val priority: String,
    val publishedBy: String
)

sealed interface ManageNoticeEffect {

    data class ShowMessage(val text: String) : ManageNoticeEffect
}
