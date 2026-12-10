/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-13
 */
package com.example.gecbadminapp.presentation.admin.timetable.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft

@Composable
internal fun TimetableFilterSection(
    selectedYear: String,
    selectedBranch: String,
    selectedDay: String,
    onYearChange: (String) -> Unit,
    onBranchChange: (String) -> Unit,
    onDayChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FilterList, null, tint = BrandIndigo, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Filter Timetable", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            FilterRow(
                "Year",
                listOf("All", "1st Year", "2nd Year", "3rd Year", "4th Year"),
                selectedYear
            ) { onYearChange(it) }
            Spacer(modifier = Modifier.height(8.dp))
            FilterRow(
                "Branch",
                listOf("All", "CSE", "IT", "E&C", "Electrical", "Mech", "Civil"),
                selectedBranch
            ) { onBranchChange(it) }
            Spacer(modifier = Modifier.height(8.dp))
            FilterRow(
                "Day",
                listOf("All", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"),
                selectedDay
            ) { onDayChange(it) }
        }
    }
}

@Composable
private fun FilterRow(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { option ->
                val isSelected = selected == option
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) BrandIndigo else SurfaceSoft
                    ),
                    modifier = Modifier.clickable { onSelect(option) }
                ) {
                    Text(
                        option,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = if (isSelected) Color.White else Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
