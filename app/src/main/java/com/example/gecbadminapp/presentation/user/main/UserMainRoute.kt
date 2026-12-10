/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-06
 */
package com.example.gecbadminapp.presentation.user.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.openUrl
import com.example.gecbadminapp.presentation.common.util.ObserveAsEvents

private const val COLLEGE_WEBSITE_URL = "https://gecbsp.ac.in/"

@Composable
fun UserMainRoute(
    onSignedOut: () -> Unit,
    viewModel: UserMainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            UserMainEffect.SignedOut -> onSignedOut()
        }
    }

    UserMainScreen(
        uiState = uiState,
        onWebsiteClick = { context.openUrl(COLLEGE_WEBSITE_URL) },
        onSignOutClick = viewModel::onSignOutClick
    )
}
