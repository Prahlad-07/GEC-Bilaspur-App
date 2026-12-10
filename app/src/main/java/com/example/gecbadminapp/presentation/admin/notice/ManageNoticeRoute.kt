/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-27
 */
package com.example.gecbadminapp.presentation.admin.notice

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.showToast
import com.example.gecbadminapp.presentation.common.util.ObserveAsEvents

@Composable
fun ManageNoticeRoute(viewModel: ManageNoticeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        viewModel.onPdfPicked(it?.toString())
    }

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is ManageNoticeEffect.ShowMessage -> context.showToast(effect.text)
        }
    }

    ManageNoticeScreen(
        uiState = uiState,
        searchQuery = viewModel.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onCategoryChange = viewModel::onCategoryChange,
        onAddClick = viewModel::onAddClick,
        onEditClick = viewModel::onEditClick,
        onDeleteClick = viewModel::onDeleteClick,
        onPickPdfClick = { launcher.launch("application/pdf") },
        onEditorDismiss = viewModel::onEditorDismiss,
        onSaveClick = viewModel::onSaveClick,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onErrorDismiss = viewModel::onErrorDismiss
    )
}
