/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-24
 */
package com.example.gecbadminapp.presentation.user.community.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.CommunityStats
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun StatsSection(stats: CommunityStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatItem("${stats.totalMembers}+", "Members", Icons.Default.People, AccentGreen)
            StatItem("${stats.activeCommunities}", "Active", Icons.Default.Groups, AccentBlue)
            StatItem("${stats.upcomingEvents}", "Events", Icons.Default.Event, AccentRed)
            StatItem("${stats.totalAchievements}", "Awards", Icons.Default.EmojiEvents, AccentAmber)
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color.copy(0.1f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextStrong)
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}
