/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-10
 */
package com.example.gecbadminapp.presentation.user.community.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CommunityDetailRoute(
    onNavigateBack: () -> Unit,
    viewModel: CommunityDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CommunityDetailScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack
    )
}
