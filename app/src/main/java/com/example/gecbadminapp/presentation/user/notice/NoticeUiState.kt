/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-15
 */
package com.example.gecbadminapp.presentation.user.notice

import com.example.gecbadminapp.domain.model.Notice

data class NoticeUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val errorMessage: String? = null,
    val notices: List<Notice> = emptyList(),
    val selectedCategory: String = CATEGORY_ALL,
    val selectedNotice: Notice? = null,
    val showSearchBar: Boolean = false
) {
    companion object {
        const val CATEGORY_ALL = "All"
    }
}

sealed interface NoticeEffect {

    data class ShowMessage(val text: String) : NoticeEffect
}
