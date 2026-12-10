/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-30
 */
package com.example.gecbadminapp.presentation.splash

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.gecbadminapp.domain.model.SessionType
import com.example.gecbadminapp.presentation.common.util.ObserveAsEvents

@Composable
fun SplashRoute(
    onSessionResolved: (SessionType) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is SplashEffect.SessionResolved -> onSessionResolved(effect.sessionType)
        }
    }

    SplashScreen()
}
