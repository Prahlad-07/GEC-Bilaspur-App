/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-22
 */
package com.example.gecbadminapp.presentation.user.contact

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.gecbadminapp.domain.model.ContactChannel
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentViolet

internal object ContactVisuals {

    private val departmentColors = listOf(AccentGreen, AccentBlue, AccentAmber)

    fun channelIcon(channel: ContactChannel): ImageVector =
        when (channel) {
            ContactChannel.PHONE -> Icons.Default.Phone
            ContactChannel.EMAIL -> Icons.Default.Email
            ContactChannel.ADDRESS -> Icons.Default.LocationOn
            ContactChannel.WEBSITE -> Icons.Default.Language
        }

    fun channelColor(channel: ContactChannel): Color =
        when (channel) {
            ContactChannel.PHONE -> AccentGreen
            ContactChannel.EMAIL -> AccentBlue
            ContactChannel.ADDRESS -> AccentAmber
            ContactChannel.WEBSITE -> AccentViolet
        }

    fun departmentColor(index: Int): Color = departmentColors[index % departmentColors.size]
}
