/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-14
 */
package com.example.gecbadminapp.presentation.user.faculty

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.composeEmail
import com.example.gecbadminapp.core.util.dialNumber

@Composable
fun FacultyRoute(viewModel: FacultyViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    FacultyScreen(
        uiState = uiState,
        searchQuery = viewModel.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onViewModeChange = viewModel::onViewModeChange,
        onDepartmentChange = viewModel::onDepartmentChange,
        onFacultyClick = viewModel::onFacultyClick,
        onFacultyDetailDismiss = viewModel::onFacultyDetailDismiss,
        onEmailClick = { email -> context.composeEmail(email) },
        onPhoneClick = { phone -> context.dialNumber(phone) },
        onRetry = viewModel::onRetry
    )
}
