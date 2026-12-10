/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-28
 */
package com.example.gecbadminapp.presentation.user.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentViolet
import com.example.gecbadminapp.presentation.theme.TextStrong
import com.example.gecbadminapp.presentation.user.home.HomeDimens

private val quickLinks = listOf(
    Triple(Icons.Default.School, "Academics", AccentGreen),
    Triple(Icons.Default.People, "Admissions", AccentBlue),
    Triple(Icons.AutoMirrored.Filled.MenuBook, "Library", AccentAmber),
    Triple(Icons.Default.Computer, "Facilities", AccentViolet)
)

@Composable
internal fun QuickLinksGrid(dimens: HomeDimens) {
    val rows = remember(dimens.gridCells) { quickLinks.chunked(dimens.gridCells) }

    Column(verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
        rows.forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
                rowItems.forEach { link ->
                    QuickLinkCard(link, Modifier.weight(1f))
                }
                repeat(dimens.gridCells - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickLinkCard(link: Triple<ImageVector, String, Color>, modifier: Modifier) {
    Card(
        modifier = modifier
            .height(82.dp)
            .clickable { },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, link.third.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(link.first, null, tint = link.third, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = link.second,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextStrong,
                textAlign = TextAlign.Center
            )
        }
    }
}
