/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-19
 */
package com.example.gecbadminapp.presentation.admin.events

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AccentViolet
import com.example.gecbadminapp.presentation.theme.GoogleGreen

internal data class ClubVisual(
    val icon: ImageVector,
    val color: Color
)

internal object ClubVisuals {

    fun of(key: ClubKey): ClubVisual =
        when (key) {
            ClubKey.NSS -> ClubVisual(Icons.Default.VolunteerActivism, AccentGreen)
            ClubKey.INT64T -> ClubVisual(Icons.Default.Code, AccentBlue)
            ClubKey.CULTURAL -> ClubVisual(Icons.Default.MusicNote, AccentAmber)
            ClubKey.SPORTS -> ClubVisual(Icons.Default.SportsBaseball, AccentRed)
            ClubKey.TPO -> ClubVisual(Icons.Default.Business, AccentViolet)
            ClubKey.GDSC -> ClubVisual(Icons.Default.DeveloperMode, GoogleGreen)
        }
}
