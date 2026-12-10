/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-13
 */
package com.example.gecbadminapp.presentation.user.developer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.DeveloperLink
import com.example.gecbadminapp.presentation.theme.TextStrong
import com.example.gecbadminapp.presentation.user.developer.DeveloperVisuals

private const val LINK_CARD_HINT = "Tap to open"

@Composable
internal fun ContactGrid(links: List<DeveloperLink>, onLinkClick: (DeveloperLink) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        links.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { link ->
                    ContactCard(link = link, onClick = { onLinkClick(link) }, modifier = Modifier.weight(1f))
                }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ContactCard(link: DeveloperLink, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val icon = DeveloperVisuals.linkIcon(link.type)
    val color = DeveloperVisuals.linkColor(link.type)

    Card(
        modifier = modifier
            .height(80.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(link.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextStrong)
                Text(LINK_CARD_HINT, fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}
