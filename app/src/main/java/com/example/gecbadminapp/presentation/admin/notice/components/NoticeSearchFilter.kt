/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-16
 */
package com.example.gecbadminapp.presentation.admin.notice.components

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceMuted
import com.example.gecbadminapp.presentation.theme.TextBody
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun NoticeSearchFilter(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit
) {
    val categories = listOf("All", "Academic", "Examination", "Events", "General", "Urgent", "Placement")
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Search Notices") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = BrandIndigo) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = noticeTextFieldColors()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Category", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextBody)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategoryChange(category) },
                        label = { Text(category, color = if (isSelected) Color.White else TextStrong) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandIndigo,
                            containerColor = SurfaceMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color.Transparent
                        )
                    )
                }
            }
        }
    }
}
