/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-30
 */
package com.example.gecbadminapp.presentation.admin.faculty

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.presentation.admin.faculty.components.AddEditFacultyDialog
import com.example.gecbadminapp.presentation.admin.faculty.components.FacultyCard
import com.example.gecbadminapp.presentation.admin.faculty.components.FacultyFilterSection
import com.example.gecbadminapp.presentation.admin.faculty.components.FacultyTopBar
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AppGradients

@Composable
internal fun ManageFacultyScreen(
    uiState: ManageFacultyUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onDepartmentChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Faculty) -> Unit,
    onDeleteClick: (Faculty) -> Unit,
    onPickImageClick: () -> Unit,
    onEditorDismiss: () -> Unit,
    onSaveClick: (FacultyForm) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onErrorDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(AppGradients.Screen)) {
        Scaffold(
            topBar = {
                FacultyTopBar {
                    onAddClick()
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(16.dp))

                FacultyFilterSection(
                    searchQuery = searchQuery,
                    onSearchChange = onSearchQueryChange,
                    selectedDepartment = uiState.selectedDepartment,
                    onDepartmentChange = onDepartmentChange
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (uiState.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                } else if (uiState.facultyList.isEmpty()) {
                    EmptyFacultyView()
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(uiState.facultyList, key = { item -> item.id }) { faculty ->
                            FacultyCard(
                                faculty = faculty,
                                onEdit = { onEditClick(faculty) },
                                onDelete = { onDeleteClick(faculty) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isEditorOpen) {
        key(uiState.editingFaculty?.id) {
            AddEditFacultyDialog(
                faculty = uiState.editingFaculty,
                selectedImageUri = uiState.selectedImageUri,
                isLoading = uiState.isOperationLoading,
                onPickImageClick = onPickImageClick,
                onDismiss = onEditorDismiss,
                onSave = onSaveClick
            )
        }
    }

    uiState.facultyPendingDelete?.let { faculty ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isOperationLoading) onDeleteDismiss() },
            title = { Text("Delete Faculty?", fontWeight = FontWeight.Bold) },
            text = { Text("This will permanently delete ${faculty.name} and their image.") },
            confirmButton = {
                Button(
                    onClick = onDeleteConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                    enabled = !uiState.isOperationLoading
                ) {
                    if (uiState.isOperationLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Delete")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteDismiss, enabled = !uiState.isOperationLoading) { Text("Cancel") }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    uiState.error?.let { message ->
        AlertDialog(
            onDismissRequest = { onErrorDismiss() },
            title = { Text("Error") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { onErrorDismiss() }) { Text("OK") } },
            containerColor = Color.White
        )
    }
}

@Composable
private fun EmptyFacultyView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f)),
            modifier = Modifier.size(80.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Groups, null, tint = Color.White, modifier = Modifier.size(40.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Faculty Found", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
