/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-22
 */
package com.example.gecbadminapp.presentation.user.community

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MusicVideo
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentCyan
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AccentViolet
import com.example.gecbadminapp.presentation.theme.BrandIndigo

internal data class CommunityVisual(
    val icon: ImageVector,
    val color: Color
)

internal object CommunityVisuals {

    private val fallback = CommunityVisual(Icons.Default.Groups, BrandIndigo)

    private val byCommunityId = mapOf(
        "nss" to CommunityVisual(Icons.Default.VolunteerActivism, AccentGreen),
        "sports" to CommunityVisual(Icons.Default.SportsBaseball, AccentBlue),
        "cultural" to CommunityVisual(Icons.Default.MusicVideo, AccentRed),
        "int64t" to CommunityVisual(Icons.Default.Code, AccentViolet),
        "tpo" to CommunityVisual(Icons.Default.Work, AccentAmber),
        "gdsc" to CommunityVisual(Icons.Default.DeveloperMode, AccentCyan)
    )

    fun forId(communityId: String): CommunityVisual = byCommunityId[communityId] ?: fallback
}
