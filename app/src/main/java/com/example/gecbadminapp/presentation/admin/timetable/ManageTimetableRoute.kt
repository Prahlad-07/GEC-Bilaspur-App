/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-28
 */
package com.example.gecbadminapp.presentation.admin.timetable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.showToast
import com.example.gecbadminapp.presentation.common.util.ObserveAsEvents

@Composable
fun ManageTimetableRoute(viewModel: ManageTimetableViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is ManageTimetableEffect.ShowMessage -> context.showToast(effect.text)
        }
    }

    ManageTimetableScreen(
        uiState = uiState,
        onYearChange = viewModel::onYearChange,
        onBranchChange = viewModel::onBranchChange,
        onDayChange = viewModel::onDayChange,
        onAddClick = viewModel::onAddClick,
        onEditClick = viewModel::onEditClick,
        onDeleteClick = viewModel::onDeleteClick,
        onEditorDismiss = viewModel::onEditorDismiss,
        onSaveClick = viewModel::onSaveClick,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onErrorDismiss = viewModel::onErrorDismiss
    )
}
