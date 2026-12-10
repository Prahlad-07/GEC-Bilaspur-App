/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-11
 */
package com.example.gecbadminapp.presentation.admin.notice

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.domain.repository.NoticeRepository
import com.example.gecbadminapp.domain.usecase.notice.DeleteNoticeUseCase
import com.example.gecbadminapp.domain.usecase.notice.SaveNoticeResult
import com.example.gecbadminapp.domain.usecase.notice.SaveNoticeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.runningReduce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ManageNoticeViewModel @Inject constructor(
    noticeRepository: NoticeRepository,
    private val saveNotice: SaveNoticeUseCase,
    private val deleteNotice: DeleteNoticeUseCase
) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    private val _uiState = MutableStateFlow(ManageNoticeUiState())

    private val _effects = Channel<ManageNoticeEffect>(Channel.BUFFERED)
    val effects: Flow<ManageNoticeEffect> = _effects.receiveAsFlow()

    private var editorSession = 0

    private val noticeResource: StateFlow<Resource<List<Notice>>> =
        noticeRepository.observeNotices()
            .asResource()
            .filterNot { it is Resource.Loading }
            .onEach { resource ->
                if (resource is Resource.Error) showError(resource.message)
            }
            .runningReduce { loaded, latest ->
                if (loaded is Resource.Success && latest is Resource.Error) loaded else latest
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), Resource.Loading)

    val uiState: StateFlow<ManageNoticeUiState> = combine(
        noticeResource,
        snapshotFlow { searchQuery },
        _uiState
    ) { resource, query, state ->
        val notices = (resource as? Resource.Success)?.data.orEmpty()
        state.copy(
            isLoading = resource is Resource.Loading,
            noticeList = notices.filter { it.matches(query, state.selectedCategory) }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ManageNoticeUiState())

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun onCategoryChange(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onAddClick() {
        openEditor(null)
    }

    fun onEditClick(notice: Notice) {
        openEditor(notice)
    }

    fun onEditorDismiss() {
        closeEditor()
    }

    fun onPdfPicked(pdfUri: String?) {
        _uiState.update { if (it.isEditorOpen) it.copy(selectedPdfUri = pdfUri) else it }
    }

    fun onSaveClick(form: NoticeForm) {
        val state = _uiState.value
        if (!state.isEditorOpen || state.isOperationLoading) return
        if (form.title.isBlank() || form.description.isBlank() || form.category.isBlank()) {
            _effects.trySend(ManageNoticeEffect.ShowMessage(MESSAGE_REQUIRED_FIELDS))
            return
        }
        val session = editorSession
        val notice = form.toNotice(state.editingNotice)
        _uiState.update { it.copy(isOperationLoading = true) }
        viewModelScope.launch {
            when (val result = saveNotice(notice, state.selectedPdfUri)) {
                SaveNoticeResult.Success -> if (session == editorSession) closeEditor()
                is SaveNoticeResult.PdfUploadFailed -> showError("PDF Upload failed: ${result.message}")
                is SaveNoticeResult.SaveFailed -> showError(result.message)
            }
            _uiState.update { it.copy(isOperationLoading = false) }
        }
    }

    fun onDeleteClick(notice: Notice) {
        _uiState.update { it.copy(noticePendingDelete = notice) }
    }

    fun onDeleteDismiss() {
        _uiState.update { it.copy(noticePendingDelete = null) }
    }

    fun onDeleteConfirm() {
        val state = _uiState.value
        val notice = state.noticePendingDelete ?: return
        if (state.isOperationLoading) return
        _uiState.update { it.copy(noticePendingDelete = null, isOperationLoading = true) }
        viewModelScope.launch {
            deleteNotice(notice).onFailure { failure -> showError(failure.message) }
            _uiState.update { it.copy(isOperationLoading = false) }
        }
    }

    fun onErrorDismiss() {
        _uiState.update { it.copy(error = null) }
    }

    private fun openEditor(notice: Notice?) {
        editorSession++
        _uiState.update { it.copy(isEditorOpen = true, editingNotice = notice, selectedPdfUri = null) }
    }

    private fun closeEditor() {
        _uiState.update { it.copy(isEditorOpen = false, editingNotice = null, selectedPdfUri = null) }
    }

    private fun showError(message: String?) {
        _uiState.update { it.copy(error = message ?: MESSAGE_UNKNOWN_ERROR) }
    }

    private fun Notice.matches(query: String, selectedCategory: String): Boolean {
        val matchesSearch = title.contains(query, ignoreCase = true) ||
            description.contains(query, ignoreCase = true)
        val matchesCategory = selectedCategory == ManageNoticeUiState.CATEGORY_ALL || category == selectedCategory
        return matchesSearch && matchesCategory
    }

    private fun NoticeForm.toNotice(editing: Notice?): Notice {
        if (editing != null) {
            return editing.copy(
                title = title,
                description = description,
                category = category,
                priority = priority,
                publishedBy = publishedBy
            )
        }
        val now = System.currentTimeMillis()
        return Notice(
            title = title,
            description = description,
            category = category,
            priority = priority,
            publishedBy = publishedBy,
            publishDate = now.toString(),
            createdAt = now
        )
    }

    private companion object {
        const val MESSAGE_REQUIRED_FIELDS = "Please fill all required fields"
        const val MESSAGE_UNKNOWN_ERROR = "Something went wrong. Please try again."
    }
}
