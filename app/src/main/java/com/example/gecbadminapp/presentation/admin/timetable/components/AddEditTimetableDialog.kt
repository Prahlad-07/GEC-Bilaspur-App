/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-21
 */
package com.example.gecbadminapp.presentation.admin.timetable.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.presentation.admin.timetable.TimetableForm
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun AddEditTimetableDialog(
    entry: TimetableEntry?,
    onDismiss: () -> Unit,
    onSave: (TimetableForm) -> Unit
) {
    var year by rememberSaveable { mutableStateOf(entry?.year ?: "") }
    var branch by rememberSaveable { mutableStateOf(entry?.branch ?: "") }
    var day by rememberSaveable { mutableStateOf(entry?.day ?: "") }
    var timeSlot by rememberSaveable { mutableStateOf(entry?.timeSlot ?: "") }
    var subject by rememberSaveable { mutableStateOf(entry?.subject ?: "") }
    var teacherName by rememberSaveable { mutableStateOf(entry?.teacherName ?: "") }
    var roomNumber by rememberSaveable { mutableStateOf(entry?.roomNumber ?: "") }
    var subjectCode by rememberSaveable { mutableStateOf(entry?.subjectCode ?: "") }

    val commonColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandIndigo,
        focusedLabelColor = BrandIndigo,
        cursorColor = BrandIndigo,
        focusedTextColor = TextStrong,
        unfocusedTextColor = TextStrong,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            LazyColumn(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        if (entry == null) "Add Class" else "Edit Class",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextStrong
                    )
                }

                item {
                    SimpleDropdown("Year", listOf("1st Year", "2nd Year", "3rd Year", "4th Year"), year) { year = it }
                }
                item {
                    SimpleDropdown(
                        "Branch",
                        listOf(
                            "Computer Science",
                            "Information Technology",
                            "Electronics & Communication",
                            "Electrical",
                            "Mechanical",
                            "Civil"
                        ),
                        branch
                    ) { branch = it }
                }
                item {
                    SimpleDropdown(
                        "Day",
                        listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"),
                        day
                    ) { day = it }
                }

                item {
                    OutlinedTextField(
                        value = timeSlot,
                        onValueChange = { timeSlot = it },
                        label = { Text("Time (e.g. 10:00-11:00)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = commonColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = commonColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = teacherName,
                        onValueChange = { teacherName = it },
                        label = { Text("Teacher") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = commonColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = roomNumber,
                        onValueChange = { roomNumber = it },
                        label = { Text("Room No") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = commonColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = { subjectCode = it },
                        label = { Text("Subject Code") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = commonColors
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, TextMuted)
                        ) {
                            Text("Cancel", color = TextMuted)
                        }
                        Button(
                            onClick = {
                                onSave(
                                    TimetableForm(
                                        year = year,
                                        branch = branch,
                                        day = day,
                                        timeSlot = timeSlot,
                                        subject = subject,
                                        teacherName = teacherName,
                                        roomNumber = roomNumber,
                                        subjectCode = subjectCode
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                        ) {
                            Text("Save", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleDropdown(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandIndigo,
        focusedLabelColor = BrandIndigo,
        cursorColor = BrandIndigo,
        focusedTextColor = TextStrong,
        unfocusedTextColor = TextStrong,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
            colors = textFieldColors
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = TextStrong) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}
