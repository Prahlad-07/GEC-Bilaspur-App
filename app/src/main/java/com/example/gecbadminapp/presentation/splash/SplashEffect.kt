/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-19
 */
package com.example.gecbadminapp.presentation.splash

import com.example.gecbadminapp.domain.model.SessionType

sealed interface SplashEffect {

    data class SessionResolved(val sessionType: SessionType) : SplashEffect
}
