/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-21
 */
package com.example.gecbadminapp.presentation.user.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.composeEmail

private const val FEEDBACK_EMAIL = "prahlady444@gmail.com"
private const val FEEDBACK_SUBJECT = "Feedback for GECB App"

@Composable
fun SettingsRoute(
    onNavigateBack: () -> Unit,
    onNavigateToDeveloper: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    SettingsScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onNavigateToDeveloper = onNavigateToDeveloper,
        onFeedbackClick = { context.composeEmail(FEEDBACK_EMAIL, subject = FEEDBACK_SUBJECT) }
    )
}
