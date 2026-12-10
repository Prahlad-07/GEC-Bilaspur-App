/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-04
 */
package com.example.gecbadminapp.presentation.user.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel
class UserMainViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UserMainUiState(displayName = authRepository.getCurrentUser()?.displayName)
    )
    val uiState: StateFlow<UserMainUiState> = _uiState.asStateFlow()

    private val _effects = Channel<UserMainEffect>(Channel.BUFFERED)
    val effects: Flow<UserMainEffect> = _effects.receiveAsFlow()

    fun onSignOutClick() {
        authRepository.signOutUser()
        viewModelScope.launch { _effects.send(UserMainEffect.SignedOut) }
    }
}
