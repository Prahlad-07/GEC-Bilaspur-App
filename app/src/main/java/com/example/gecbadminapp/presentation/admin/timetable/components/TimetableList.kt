/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-18
 */
package com.example.gecbadminapp.presentation.admin.timetable.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun TimetableList(
    entries: List<TimetableEntry>,
    onEdit: (TimetableEntry) -> Unit,
    onDelete: (TimetableEntry) -> Unit
) {
    val grouped = entries.groupBy { it.day }
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        .filter { grouped.containsKey(it) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        items(days) { day ->
            DaySection(day, grouped[day] ?: emptyList(), onEdit, onDelete)
        }
    }
}

@Composable
private fun DaySection(
    day: String,
    entries: List<TimetableEntry>,
    onEdit: (TimetableEntry) -> Unit,
    onDelete: (TimetableEntry) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandIndigo)
                ) {
                    Text(
                        day.uppercase(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("${entries.size} Classes", fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            entries.forEachIndexed { index, entry ->
                EntryCard(entry, onEdit, onDelete)
                if (index < entries.size - 1) Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun EntryCard(entry: TimetableEntry, onEdit: (TimetableEntry) -> Unit, onDelete: (TimetableEntry) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AccentGreen.copy(0.1f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    entry.timeSlot,
                    color = AccentGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.subject, fontWeight = FontWeight.Bold, color = TextStrong)
                Text("${entry.teacherName} • ${entry.roomNumber}", fontSize = 12.sp, color = Color.Gray)
                Text("${entry.year} • ${entry.branch}", fontSize = 11.sp, color = Color.Gray)
            }
            IconButton(onClick = { onEdit(entry) }) {
                Icon(Icons.Default.Edit, null, tint = BrandIndigo, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { onDelete(entry) }) {
                Icon(Icons.Default.Delete, null, tint = AccentRed, modifier = Modifier.size(20.dp))
            }
        }
    }
}
