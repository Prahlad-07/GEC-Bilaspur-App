/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-26
 */
package com.example.gecbadminapp.presentation.user.notice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.openUrl
import com.example.gecbadminapp.core.util.shareText
import com.example.gecbadminapp.core.util.showToast
import com.example.gecbadminapp.presentation.common.util.ObserveAsEvents

@Composable
fun NoticeRoute(viewModel: NoticeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is NoticeEffect.ShowMessage -> context.showToast(effect.text)
        }
    }

    NoticeScreen(
        uiState = uiState,
        searchQuery = viewModel.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSearchToggle = viewModel::onSearchToggle,
        onCategorySelect = viewModel::onCategorySelect,
        onNoticeClick = viewModel::onNoticeClick,
        onNoticeDismiss = viewModel::onNoticeDismiss,
        onOpenPdfClick = { notice ->
            context.openUrl(notice.pdfUrl, failureMessage = "Cannot open browser")
        },
        onDownloadClick = viewModel::onDownloadClick,
        onShareClick = { notice ->
            val title = notice.title
            val url = notice.pdfUrl
            context.shareText(
                subject = "Notice: $title",
                text = "$title\n\nLink: $url",
                chooserTitle = "Share via"
            )
        },
        onRetry = viewModel::onRetry
    )
}
