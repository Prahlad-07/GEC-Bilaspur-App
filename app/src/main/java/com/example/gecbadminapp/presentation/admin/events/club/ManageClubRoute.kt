/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-24
 */
package com.example.gecbadminapp.presentation.admin.events.club

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ManageClubRoute(
    viewModel: ManageClubViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ManageClubScreen(uiState = uiState)
}
