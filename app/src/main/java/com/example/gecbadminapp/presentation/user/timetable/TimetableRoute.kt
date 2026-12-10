/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-01
 */
package com.example.gecbadminapp.presentation.user.timetable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TimetableRoute(
    viewModel: TimetableViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TimetableScreen(
        uiState = uiState,
        onDaySelected = viewModel::onDayChange,
        onDepartmentChange = viewModel::onDepartmentChange,
        onSemesterChange = viewModel::onSemesterChange,
        onRetry = viewModel::onRetry
    )
}
