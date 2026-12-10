/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-25
 */
package com.example.gecbadminapp.presentation.admin.notice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.presentation.admin.notice.components.AddEditNoticeDialog
import com.example.gecbadminapp.presentation.admin.notice.components.NoticeCard
import com.example.gecbadminapp.presentation.admin.notice.components.NoticeSearchFilter
import com.example.gecbadminapp.presentation.admin.notice.components.NoticeTopBar
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.TextFaint

@Composable
internal fun ManageNoticeScreen(
    uiState: ManageNoticeUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Notice) -> Unit,
    onDeleteClick: (Notice) -> Unit,
    onPickPdfClick: () -> Unit,
    onEditorDismiss: () -> Unit,
    onSaveClick: (NoticeForm) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onErrorDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.ScreenTwoTone)
    ) {
        Scaffold(
            topBar = {
                NoticeTopBar {
                    onAddClick()
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(modifier = Modifier.padding(paddingValues).fillMaxSize().padding(16.dp)) {

                NoticeSearchFilter(
                    searchQuery = searchQuery,
                    onSearchChange = onSearchQueryChange,
                    selectedCategory = uiState.selectedCategory,
                    onCategoryChange = onCategoryChange
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (uiState.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                } else if (uiState.noticeList.isEmpty()) {
                    EmptyNoticeView()
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.noticeList, key = { notice -> notice.id }) { notice ->
                            NoticeCard(
                                notice = notice,
                                onEdit = { onEditClick(notice) },
                                onDelete = { onDeleteClick(notice) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isEditorOpen) {
        key(uiState.editingNotice?.id) {
            AddEditNoticeDialog(
                notice = uiState.editingNotice,
                selectedPdfUri = uiState.selectedPdfUri,
                isLoading = uiState.isOperationLoading,
                onPickPdfClick = onPickPdfClick,
                onDismiss = onEditorDismiss,
                onSave = onSaveClick
            )
        }
    }

    uiState.noticePendingDelete?.let { notice ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isOperationLoading) onDeleteDismiss() },
            title = { Text("Delete Notice?") },
            text = { Text("Are you sure you want to delete \"${notice.title}\"?") },
            confirmButton = {
                Button(
                    onClick = onDeleteConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                    enabled = !uiState.isOperationLoading
                ) {
                    if (uiState.isOperationLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Delete")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteDismiss, enabled = !uiState.isOperationLoading) { Text("Cancel") }
            },
            containerColor = Color.White
        )
    }

    uiState.error?.let { message ->
        AlertDialog(
            onDismissRequest = { onErrorDismiss() },
            title = { Text("Error") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { onErrorDismiss() }) { Text("OK") } },
            containerColor = Color.White
        )
    }
}

@Composable
private fun EmptyNoticeView() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.NotificationsNone, null, modifier = Modifier.size(64.dp), tint = TextFaint)
            Spacer(modifier = Modifier.height(16.dp))
            Text("No Notices Found", fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}
