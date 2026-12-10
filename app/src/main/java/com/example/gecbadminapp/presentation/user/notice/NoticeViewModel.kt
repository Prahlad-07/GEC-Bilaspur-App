/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-19
 */
package com.example.gecbadminapp.presentation.user.notice

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.core.common.retainLastSuccess
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.domain.repository.FileDownloadRepository
import com.example.gecbadminapp.domain.repository.NoticeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class NoticeViewModel @Inject constructor(
    private val noticeRepository: NoticeRepository,
    private val fileDownloadRepository: FileDownloadRepository
) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    private val selectedCategory = MutableStateFlow(NoticeUiState.CATEGORY_ALL)
    private val selectedNotice = MutableStateFlow<Notice?>(null)
    private val showSearchBar = MutableStateFlow(false)
    private val retryTrigger = MutableStateFlow(0)

    private val _effects = Channel<NoticeEffect>(Channel.BUFFERED)
    val effects: Flow<NoticeEffect> = _effects.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val noticeResource: Flow<Resource<List<Notice>>> =
        retryTrigger
            .flatMapLatest { observeActiveNotices().asResource() }
            .retainLastSuccess()

    val uiState: StateFlow<NoticeUiState> = combine(
        noticeResource,
        snapshotFlow { searchQuery },
        selectedCategory,
        selectedNotice,
        showSearchBar
    ) { resource, query, category, selected, showSearch ->
        val state = NoticeUiState(
            isLoading = false,
            selectedCategory = category,
            selectedNotice = selected,
            showSearchBar = showSearch
        )
        when (resource) {
            Resource.Loading -> state.copy(isLoading = true)

            is Resource.Success -> state.copy(
                notices = resource.data.filter { it.matches(query, category) }
            )

            is Resource.Error -> state.copy(hasError = true, errorMessage = resource.message)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NoticeUiState())

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun onCategorySelect(category: String) {
        selectedCategory.value = category
    }

    fun onNoticeClick(notice: Notice) {
        selectedNotice.value = notice
    }

    fun onNoticeDismiss() {
        selectedNotice.value = null
    }

    fun onSearchToggle() {
        val isVisible = !showSearchBar.value
        showSearchBar.value = isVisible
        if (!isVisible) {
            searchQuery = ""
        }
    }

    fun onDownloadClick(notice: Notice) {
        viewModelScope.launch {
            val message = fileDownloadRepository.enqueuePdfDownload(notice.pdfUrl, notice.title).fold(
                onSuccess = { MESSAGE_DOWNLOAD_STARTED },
                onFailure = { MESSAGE_DOWNLOAD_FAILED }
            )
            _effects.send(NoticeEffect.ShowMessage(message))
        }
    }

    fun onRetry() {
        retryTrigger.update { it + 1 }
    }

    private fun observeActiveNotices(): Flow<List<Notice>> =
        noticeRepository.observeNotices().map { notices ->
            notices.filter { it.isActive }.map { it.withDefaultCategory() }
        }

    private fun Notice.withDefaultCategory(): Notice =
        if (category.isBlank()) copy(category = Notice.DEFAULT_CATEGORY) else this

    private fun Notice.matches(query: String, categoryFilter: String): Boolean {
        val matchesSearch = query.isEmpty() ||
            title.contains(query, ignoreCase = true) ||
            description.contains(query, ignoreCase = true) ||
            category.contains(query, ignoreCase = true)
        val matchesCategory = categoryFilter == NoticeUiState.CATEGORY_ALL || category == categoryFilter
        return matchesSearch && matchesCategory
    }

    private companion object {
        const val MESSAGE_DOWNLOAD_STARTED = "Download started..."
        const val MESSAGE_DOWNLOAD_FAILED = "Download failed"
    }
}
