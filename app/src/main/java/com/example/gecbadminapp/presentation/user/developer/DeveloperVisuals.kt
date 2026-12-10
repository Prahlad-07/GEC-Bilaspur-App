/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-07
 */
package com.example.gecbadminapp.presentation.user.developer

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Phone
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.gecbadminapp.R
import com.example.gecbadminapp.domain.model.DeveloperLinkType
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentOrange
import com.example.gecbadminapp.presentation.theme.AccentViolet
import com.example.gecbadminapp.presentation.theme.LinkedInBlue
import com.example.gecbadminapp.presentation.theme.TextStrong

internal object DeveloperVisuals {

    @DrawableRes
    val photoRes: Int = R.drawable.prahlad

    private val skillColors = listOf(AccentGreen, AccentBlue, AccentAmber, AccentViolet)

    fun skillColor(index: Int): Color = skillColors[index % skillColors.size]

    fun linkIcon(type: DeveloperLinkType): ImageVector =
        when (type) {
            DeveloperLinkType.LINKEDIN -> Icons.Default.Link
            DeveloperLinkType.GITHUB -> Icons.Default.Code
            DeveloperLinkType.EMAIL -> Icons.Default.Email
            DeveloperLinkType.PHONE -> Icons.Default.Phone
        }

    fun linkColor(type: DeveloperLinkType): Color =
        when (type) {
            DeveloperLinkType.LINKEDIN -> LinkedInBlue
            DeveloperLinkType.GITHUB -> TextStrong
            DeveloperLinkType.EMAIL -> AccentOrange
            DeveloperLinkType.PHONE -> AccentGreen
        }
}
