/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-25
 */
package com.example.gecbadminapp.presentation.user.timetable.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.BorderLight
import com.example.gecbadminapp.presentation.theme.TextStrong
import com.example.gecbadminapp.presentation.user.timetable.TimetableUiState

@Composable
internal fun FilterRow(
    departments: List<String>,
    semesters: List<String>,
    selectedDept: String,
    selectedSem: String,
    onDeptChange: (String) -> Unit,
    onSemChange: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.weight(1f)) {
            var expanded by remember { mutableStateOf(false) }
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = TextStrong
                )
            ) {
                Text(
                    text = if (selectedDept == TimetableUiState.FILTER_ALL) "Department" else selectedDept,
                    color = TextStrong,
                    maxLines = 1,
                    fontSize = 13.sp
                )
                Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                departments.forEach { dept ->
                    DropdownMenuItem(
                        text = { Text(dept, color = TextStrong) },
                        onClick = {
                            onDeptChange(dept)
                            expanded = false
                        }
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            var expanded by remember { mutableStateOf(false) }
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = TextStrong
                )
            ) {
                Text(
                    text = if (selectedSem == TimetableUiState.FILTER_ALL) "Year" else selectedSem,
                    color = TextStrong,
                    maxLines = 1,
                    fontSize = 13.sp
                )
                Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                semesters.forEach { sem ->
                    DropdownMenuItem(
                        text = { Text(sem, color = TextStrong) },
                        onClick = {
                            onSemChange(sem)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
