/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-23
 */
package com.example.gecbadminapp.presentation.user.timetable

import androidx.compose.ui.graphics.Color
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentViolet

internal object TimetableVisuals {

    private val defaultClassTypeColor = AccentGreen

    private val classTypeColors = mapOf(
        "Lecture" to AccentGreen,
        "Lab" to AccentAmber,
        "Tutorial" to AccentBlue,
        "Seminar" to AccentViolet
    )

    fun classTypeColor(type: String): Color = classTypeColors[type] ?: defaultClassTypeColor
}
