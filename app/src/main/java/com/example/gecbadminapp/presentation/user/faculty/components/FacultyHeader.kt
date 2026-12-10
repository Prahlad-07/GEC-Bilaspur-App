/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-16
 */
package com.example.gecbadminapp.presentation.user.faculty.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.user.faculty.FacultyDimens
import com.example.gecbadminapp.presentation.user.faculty.FacultyViewMode

@Composable
internal fun FacultyHeader(
    dimens: FacultyDimens,
    viewMode: FacultyViewMode,
    searchQuery: String,
    selectedDepartment: String,
    departments: List<String>,
    onSearchQueryChange: (String) -> Unit,
    onViewModeChange: (FacultyViewMode) -> Unit,
    onDepartmentChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(dimens.padding)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Our Faculty",
                    fontSize = if (dimens.isTablet) 28.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text("Meet our dedicated educators", fontSize = 14.sp, color = Color.White.copy(0.8f))
            }
            Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f))) {
                Row(modifier = Modifier.padding(4.dp)) {
                    IconButton(
                        onClick = { onViewModeChange(FacultyViewMode.GRID) },
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (viewMode == FacultyViewMode.GRID) Color.White else Color.Transparent,
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.GridView,
                            null,
                            tint = if (viewMode == FacultyViewMode.GRID) BrandIndigo else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onViewModeChange(FacultyViewMode.LIST) },
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (viewMode == FacultyViewMode.LIST) Color.White else Color.Transparent,
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ViewList,
                            null,
                            tint = if (viewMode == FacultyViewMode.LIST) BrandIndigo else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search faculty...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = BrandIndigo) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(0.9f),
                unfocusedContainerColor = Color.White.copy(0.9f),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(departments) { dept ->
                val isSelected = selectedDepartment == dept
                FilterChip(
                    selected = isSelected,
                    onClick = { onDepartmentChange(dept) },
                    label = { Text(dept, color = if (isSelected) BrandIndigo else Color.White) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.White,
                        containerColor = Color.White.copy(0.2f)
                    ),
                    border = null
                )
            }
        }
    }
}
