/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-24
 */
package com.example.gecbadminapp.presentation.user.timetable.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.BrandIndigo

private val DAYS_OF_WEEK = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

@Composable
internal fun TimetableHeader(
    date: String,
    totalClasses: Int,
    selectedDay: String,
    onDaySelected: (String) -> Unit
) {
    Column(modifier = Modifier.padding(24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Timetable", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(date, fontSize = 14.sp, color = Color.White.copy(0.8f))
            }

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("$totalClasses", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Classes", fontSize = 10.sp, color = Color.White.copy(0.9f))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(DAYS_OF_WEEK) { day ->
                DayChip(
                    day = day,
                    isSelected = day.equals(selectedDay, ignoreCase = true),
                    onClick = { onDaySelected(day) }
                )
            }
        }
    }
}

@Composable
private fun DayChip(day: String, isSelected: Boolean, onClick: () -> Unit) {
    val bg = if (isSelected) Color.White else Color.White.copy(0.2f)
    val text = if (isSelected) BrandIndigo else Color.White

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(day.take(3), fontWeight = FontWeight.Bold, color = text, fontSize = 14.sp)
    }
}
