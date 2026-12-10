/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-31
 */
package com.example.gecbadminapp.presentation.admin.banner

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private const val BANNER_IMAGE_MIME_TYPE = "image/*"

@Composable
fun ManageBannerRoute(
    onNavigateBack: () -> Unit,
    viewModel: ManageBannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        viewModel.onImagePicked(uri?.toString())
    }

    ManageBannerScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onSelectImage = { launcher.launch(BANNER_IMAGE_MIME_TYPE) },
        onUpload = viewModel::onUploadClick,
        onCancel = viewModel::onCancelClick,
        onDelete = viewModel::onDeleteClick
    )
}
