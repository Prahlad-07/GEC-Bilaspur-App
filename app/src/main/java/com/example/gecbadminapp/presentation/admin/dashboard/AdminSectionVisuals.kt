/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-05
 */
package com.example.gecbadminapp.presentation.admin.dashboard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.gecbadminapp.presentation.navigation.AdminSection
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AccentViolet

internal data class AdminSectionVisual(
    val icon: ImageVector,
    val color: Color
)

internal object AdminSectionVisuals {

    fun of(section: AdminSection): AdminSectionVisual =
        when (section) {
            AdminSection.BANNERS -> AdminSectionVisual(Icons.Default.Photo, AccentGreen)
            AdminSection.TIMETABLE -> AdminSectionVisual(Icons.Default.PhotoLibrary, AccentBlue)
            AdminSection.FACULTY -> AdminSectionVisual(Icons.Default.Group, AccentAmber)
            AdminSection.NOTICES -> AdminSectionVisual(Icons.Default.AddCircle, AccentViolet)
            AdminSection.EVENTS -> AdminSectionVisual(Icons.Default.Event, AccentRed)
        }
}
