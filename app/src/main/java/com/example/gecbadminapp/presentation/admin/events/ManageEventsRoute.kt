/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-22
 */
package com.example.gecbadminapp.presentation.admin.events

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ManageEventsRoute(
    onClubClick: (String) -> Unit,
    viewModel: ManageEventsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ManageEventsScreen(
        uiState = uiState,
        onClubClick = onClubClick
    )
}
