/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-19
 */
package com.example.gecbadminapp.presentation.user.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.School
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.gecbadminapp.domain.model.CollegeStatType
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentViolet

internal data class CollegeStatVisual(
    val icon: ImageVector,
    val color: Color
)

internal object CollegeStatVisuals {

    fun of(type: CollegeStatType): CollegeStatVisual =
        when (type) {
            CollegeStatType.FACULTY -> CollegeStatVisual(Icons.Default.School, AccentGreen)
            CollegeStatType.STUDENTS -> CollegeStatVisual(Icons.Default.Group, AccentBlue)
            CollegeStatType.DEPARTMENTS -> CollegeStatVisual(Icons.Default.Business, AccentAmber)
            CollegeStatType.LEGACY -> CollegeStatVisual(Icons.Default.EmojiEvents, AccentViolet)
        }
}
