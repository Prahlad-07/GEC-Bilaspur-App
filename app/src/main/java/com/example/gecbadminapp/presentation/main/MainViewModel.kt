/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-01-12
 */
package com.example.gecbadminapp.presentation.main

import androidx.lifecycle.ViewModel
import com.example.gecbadminapp.domain.model.SessionType
import com.example.gecbadminapp.domain.repository.AuthRepository
import com.example.gecbadminapp.presentation.navigation.AppDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    val startDestination: AppDestination =
        when (authRepository.getSessionType()) {
            SessionType.ADMIN -> AppDestination.AdminDashboard
            SessionType.USER -> AppDestination.UserMain
            SessionType.NONE -> AppDestination.Login
        }
}
