/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-28
 */
package com.example.gecbadminapp.presentation.user.notice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.presentation.common.components.ErrorState
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceNotice
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.user.notice.components.NoticeDetailDialog
import com.example.gecbadminapp.presentation.user.notice.components.NoticeHeader
import com.example.gecbadminapp.presentation.user.notice.components.NoticeList

@Composable
internal fun NoticeScreen(
    uiState: NoticeUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchToggle: () -> Unit,
    onCategorySelect: (String) -> Unit,
    onNoticeClick: (Notice) -> Unit,
    onNoticeDismiss: () -> Unit,
    onOpenPdfClick: (Notice) -> Unit,
    onDownloadClick: (Notice) -> Unit,
    onShareClick: (Notice) -> Unit,
    onRetry: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(SurfaceNotice)) {
        Column(modifier = Modifier.fillMaxSize()) {
            NoticeHeader(
                count = uiState.notices.size,
                showSearch = uiState.showSearchBar,
                searchQuery = searchQuery,
                onToggleSearch = onSearchToggle,
                onSearchChange = onSearchQueryChange
            )

            AnimatedVisibility(visible = !uiState.showSearchBar) {
                CategoryFilterRow(
                    categories = NoticeConfig.categories,
                    selected = uiState.selectedCategory,
                    onSelect = onCategorySelect
                )
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandIndigo)
                }
            } else if (uiState.hasError) {
                ErrorState(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (uiState.notices.isEmpty()) {
                EmptyNoticeState()
            } else {
                NoticeList(
                    notices = uiState.notices,
                    onNoticeClick = onNoticeClick
                )
            }
        }
    }

    uiState.selectedNotice?.let { notice ->
        NoticeDetailDialog(
            notice = notice,
            onDismiss = onNoticeDismiss,
            onOpenPdf = { onOpenPdfClick(notice) },
            onDownload = { onDownloadClick(notice) },
            onShare = { onShareClick(notice) }
        )
    }
}

@Composable
private fun CategoryFilterRow(categories: List<String>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { cat ->
            val isSelected = selected == cat
            val color = NoticeConfig.getCategoryColor(cat)

            FilterChip(
                selected = isSelected,
                onClick = { onSelect(cat) },
                label = { Text(cat) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = color,
                    selectedLabelColor = Color.White,
                    containerColor = Color.White,
                    labelColor = TextMuted
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun EmptyNoticeState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.NotificationsOff, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Notices Found", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextMuted)
    }
}
