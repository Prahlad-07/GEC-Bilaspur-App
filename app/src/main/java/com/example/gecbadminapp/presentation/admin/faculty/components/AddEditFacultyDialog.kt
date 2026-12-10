/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-29
 */
package com.example.gecbadminapp.presentation.admin.faculty.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.presentation.admin.faculty.FacultyForm
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextStrong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddEditFacultyDialog(
    faculty: Faculty?,
    selectedImageUri: String?,
    isLoading: Boolean,
    onPickImageClick: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (FacultyForm) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(faculty?.name ?: "") }
    var email by rememberSaveable { mutableStateOf(faculty?.email ?: "") }
    var phone by rememberSaveable { mutableStateOf(faculty?.phone ?: "") }
    var department by rememberSaveable { mutableStateOf(faculty?.department ?: "") }
    var designation by rememberSaveable { mutableStateOf(faculty?.designation ?: "") }
    var qualification by rememberSaveable { mutableStateOf(faculty?.qualification ?: "") }
    var experience by rememberSaveable { mutableStateOf(faculty?.experience ?: "") }
    var specialization by rememberSaveable { mutableStateOf(faculty?.specialization ?: "") }

    val textFieldColors = facultyTextFieldColors()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            LazyColumn(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Text(
                        if (faculty == null) "Add Faculty" else "Edit Faculty",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextStrong
                    )
                }

                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = selectedImageUri
                                ?: faculty?.imageUrl?.ifEmpty { "https://via.placeholder.com/150" }
                                ?: "https://via.placeholder.com/150",
                            contentDescription = null,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(Color.LightGray)
                                .clickable { onPickImageClick() },
                            contentScale = ContentScale.Crop
                        )
                        Icon(Icons.Default.PhotoCamera, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = textFieldColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = textFieldColors
                    )
                }

                item {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = department,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Department") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            colors = textFieldColors
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            listOf(
                                "Computer Engineering",
                                "Electronics",
                                "Mechanical",
                                "Civil",
                                "Electrical",
                                "Information Technology"
                            ).forEach { dept ->
                                DropdownMenuItem(
                                    text = { Text(dept, color = TextStrong) },
                                    onClick = { department = dept; expanded = false }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = designation,
                        onValueChange = { designation = it },
                        label = { Text("Designation") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = qualification,
                        onValueChange = { qualification = it },
                        label = { Text("Qualification") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = experience,
                        onValueChange = { experience = it },
                        label = { Text("Experience") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors
                    )
                }
                item {
                    OutlinedTextField(
                        value = specialization,
                        onValueChange = { specialization = it },
                        label = { Text("Specialization") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading,
                            border = BorderStroke(1.dp, Color.Gray)
                        ) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Button(
                            onClick = {
                                onSave(
                                    FacultyForm(
                                        name = name,
                                        email = email,
                                        phone = phone,
                                        department = department,
                                        designation = designation,
                                        qualification = qualification,
                                        experience = experience,
                                        specialization = specialization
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
