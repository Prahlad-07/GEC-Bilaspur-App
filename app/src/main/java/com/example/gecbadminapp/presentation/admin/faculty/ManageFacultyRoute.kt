/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-02
 */
package com.example.gecbadminapp.presentation.admin.faculty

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
fun ManageFacultyRoute(viewModel: ManageFacultyViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        viewModel.onImagePicked(uri?.toString())
    }

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is ManageFacultyEffect.ShowMessage -> context.showToast(effect.text)
        }
    }

    ManageFacultyScreen(
        uiState = uiState,
        searchQuery = viewModel.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onDepartmentChange = viewModel::onDepartmentChange,
        onAddClick = viewModel::onAddClick,
        onEditClick = viewModel::onEditClick,
        onDeleteClick = viewModel::onDeleteClick,
        onPickImageClick = { launcher.launch("image/*") },
        onEditorDismiss = viewModel::onEditorDismiss,
        onSaveClick = viewModel::onSaveClick,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onErrorDismiss = viewModel::onErrorDismiss
    )
}
