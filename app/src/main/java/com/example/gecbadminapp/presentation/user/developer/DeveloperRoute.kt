/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-10
 */
package com.example.gecbadminapp.presentation.user.developer

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.composeEmail
import com.example.gecbadminapp.core.util.dialNumber
import com.example.gecbadminapp.core.util.openUrl
import com.example.gecbadminapp.domain.model.DeveloperLink
import com.example.gecbadminapp.domain.model.DeveloperLinkType

@Composable
fun DeveloperRoute(
    onNavigateBack: () -> Unit,
    viewModel: DeveloperViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    DeveloperScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onLinkClick = { link -> context.openDeveloperLink(link) }
    )
}

private fun Context.openDeveloperLink(link: DeveloperLink) {
    when (link.type) {
        DeveloperLinkType.LINKEDIN,
        DeveloperLinkType.GITHUB -> openUrl(link.target)

        DeveloperLinkType.EMAIL -> composeEmail(link.target)
        DeveloperLinkType.PHONE -> dialNumber(link.target)
    }
}
