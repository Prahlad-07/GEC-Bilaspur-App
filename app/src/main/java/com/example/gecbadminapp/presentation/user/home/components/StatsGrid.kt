/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-27
 */
package com.example.gecbadminapp.presentation.user.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.CollegeStat
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.user.home.CollegeStatVisuals
import com.example.gecbadminapp.presentation.user.home.HomeDimens

@Composable
internal fun StatsGrid(stats: List<CollegeStat>, dimens: HomeDimens) {
    val rows = remember(stats) { stats.chunked(2) }
    Column(verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
        rows.forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
                rowItems.forEach { stat ->
                    StatCard(stat, Modifier.weight(1f))
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatCard(stat: CollegeStat, modifier: Modifier) {
    val visual = CollegeStatVisuals.of(stat.type)

    Card(
        modifier = modifier.aspectRatio(1.5f),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, visual.color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(visual.color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(visual.icon, null, tint = visual.color, modifier = Modifier.size(20.dp))
            }
            Text(
                text = stat.count,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = visual.color
            )
            Text(
                text = stat.title,
                fontSize = 12.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
