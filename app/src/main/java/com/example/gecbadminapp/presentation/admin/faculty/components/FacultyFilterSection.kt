/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-25
 */
package com.example.gecbadminapp.presentation.admin.faculty.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceMuted
import com.example.gecbadminapp.presentation.theme.TextBody
import com.example.gecbadminapp.presentation.theme.TextMuted

@Composable
internal fun FacultyFilterSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedDepartment: String,
    onDepartmentChange: (String) -> Unit
) {
    val departments = listOf("All", "Computer Engineering", "Electronics", "Mechanical", "Civil", "Electrical")

    Card(
        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Search Faculty") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = BrandIndigo) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = facultyTextFieldColors()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Filter by Department", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextBody)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(departments) { dept ->
                    val isSelected = selectedDepartment == dept
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) BrandIndigo else SurfaceMuted
                        ),
                        modifier = Modifier.clickable { onDepartmentChange(dept) }
                    ) {
                        Text(
                            dept,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            color = if (isSelected) Color.White else TextMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
