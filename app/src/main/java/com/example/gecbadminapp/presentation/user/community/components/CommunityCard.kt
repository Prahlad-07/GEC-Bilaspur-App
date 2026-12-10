/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-26
 */
package com.example.gecbadminapp.presentation.user.community.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.Community
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AmberTint
import com.example.gecbadminapp.presentation.theme.SurfaceMuted
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.user.community.CommunityVisuals

@Composable
internal fun CommunityCard(community: Community, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val visual = CommunityVisuals.forId(community.id)
    val gradient = remember(visual.color) {
        Brush.horizontalGradient(listOf(visual.color.copy(0.85f), visual.color.copy(0.65f)))
    }

    Card(
        modifier = modifier
            .height(210.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(75.dp)
                    .background(gradient)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(0.9f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(visual.icon, null, tint = visual.color, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = community.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (community.isActive) {
                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .size(8.dp)
                            .background(AccentGreen, CircleShape)
                            .border(1.dp, Color.White, CircleShape)
                            .align(Alignment.TopEnd)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = community.tagline,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 3,
                    lineHeight = 16.sp,
                    overflow = TextOverflow.Ellipsis
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Badge(community.category, visual.color.copy(alpha = 0.1f), visual.color)
                        Badge(community.rating.toString(), AmberTint, AccentAmber, Icons.Default.Star)
                    }

                    HorizontalDivider(color = SurfaceMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.People, null, tint = visual.color, modifier = Modifier.size(12.dp))
                            Text(" ${community.memberCount}", fontSize = 10.sp, color = Color.Gray)
                        }
                        if (community.upcomingEventCount > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Event, null, tint = AccentRed, modifier = Modifier.size(12.dp))
                                Text(" ${community.upcomingEventCount} New", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Badge(text: String, bgColor: Color, textColor: Color, icon: ImageVector? = null) {
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = textColor, modifier = Modifier.size(10.dp))
                Spacer(modifier = Modifier.width(2.dp))
            }
            Text(text, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}
