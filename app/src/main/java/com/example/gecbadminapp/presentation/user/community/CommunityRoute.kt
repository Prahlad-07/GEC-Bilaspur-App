/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-30
 */
package com.example.gecbadminapp.presentation.user.community

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CommunityRoute(
    onCommunityClick: (String) -> Unit,
    viewModel: CommunityViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CommunityScreen(
        uiState = uiState,
        onToggleStats = viewModel::onToggleStats,
        onCategorySelect = viewModel::onCategorySelect,
        onCommunityClick = onCommunityClick,
        onRetry = viewModel::onRetry
    )
}
