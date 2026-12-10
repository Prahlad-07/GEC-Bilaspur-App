/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-05-22
 */
package com.example.gecbadminapp.presentation.user.notice

import androidx.compose.ui.graphics.Color
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.BrandIndigo

internal object NoticeConfig {

    val categories = listOf(
        NoticeUiState.CATEGORY_ALL,
        "Academic",
        "Examination",
        "Events",
        "General",
        "Urgent",
        "Placement",
        "Library",
        "Sports"
    )

    fun getCategoryColor(category: String): Color = when (category) {
        "Academic" -> AccentBlue
        "Urgent" -> AccentRed
        "Placement" -> AccentAmber
        "Events" -> AccentGreen
        else -> BrandIndigo
    }
}
