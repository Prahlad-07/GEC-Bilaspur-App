/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-23
 */
package com.example.gecbadminapp.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _effects = Channel<SplashEffect>(Channel.BUFFERED)
    val effects: Flow<SplashEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MILLIS)
            _effects.send(SplashEffect.SessionResolved(authRepository.getSessionType()))
        }
    }

    private companion object {
        const val SPLASH_DURATION_MILLIS = 2000L
    }
}
