/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-23
 */
package com.example.gecbadminapp.presentation.admin.notice.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.presentation.admin.notice.NoticeForm
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextStrong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddEditNoticeDialog(
    notice: Notice?,
    selectedPdfUri: String?,
    isLoading: Boolean,
    onPickPdfClick: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (NoticeForm) -> Unit
) {
    var title by rememberSaveable { mutableStateOf(notice?.title ?: "") }
    var description by rememberSaveable { mutableStateOf(notice?.description ?: "") }
    var category by rememberSaveable { mutableStateOf(notice?.category ?: "") }
    var priority by rememberSaveable { mutableStateOf(notice?.priority ?: "Normal") }
    var publishedBy by rememberSaveable { mutableStateOf(notice?.publishedBy ?: "") }

    val categories = listOf("Academic", "Examination", "Events", "General", "Urgent", "Placement")
    val priorities = listOf("Low", "Normal", "Medium", "High")

    val textFieldColors = noticeTextFieldColors()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            LazyColumn(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Text(
                        if (notice == null) "Add Notice" else "Edit Notice",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextStrong
                    )
                }

                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4,
                        colors = textFieldColors
                    )
                }

                item {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            colors = textFieldColors
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat, color = Color.Black) },
                                    onClick = { category = cat; expanded = false }
                                )
                            }
                        }
                    }
                }

                item {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = priority,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Priority") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            colors = textFieldColors
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            priorities.forEach { pri ->
                                DropdownMenuItem(
                                    text = { Text(pri, color = Color.Black) },
                                    onClick = { priority = pri; expanded = false }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = publishedBy,
                        onValueChange = { publishedBy = it },
                        label = { Text("Published By") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { if (!isLoading) onPickPdfClick() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        Icon(Icons.Default.PictureAsPdf, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (selectedPdfUri != null) {
                                "New PDF Selected"
                            } else if (notice?.pdfUrl?.isNotEmpty() == true) {
                                "PDF Attached (Click to change)"
                            } else {
                                "Attach PDF (Optional)"
                            }
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), enabled = !isLoading) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Button(
                            onClick = {
                                onSave(
                                    NoticeForm(
                                        title = title,
                                        description = description,
                                        category = category,
                                        priority = priority,
                                        publishedBy = publishedBy
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                            } else {
                                Text("Save")
                            }
                        }
                    }
                }
            }
        }
    }
}
