/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-26
 */
package com.example.gecbadminapp.presentation.admin.timetable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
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
import com.example.gecbadminapp.domain.model.TimetableEntry
import com.example.gecbadminapp.presentation.admin.timetable.components.AddEditTimetableDialog
import com.example.gecbadminapp.presentation.admin.timetable.components.TimetableFilterSection
import com.example.gecbadminapp.presentation.admin.timetable.components.TimetableList
import com.example.gecbadminapp.presentation.admin.timetable.components.TimetableTopBar
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AppGradients

@Composable
internal fun ManageTimetableScreen(
    uiState: ManageTimetableUiState,
    onYearChange: (String) -> Unit,
    onBranchChange: (String) -> Unit,
    onDayChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (TimetableEntry) -> Unit,
    onDeleteClick: (TimetableEntry) -> Unit,
    onEditorDismiss: () -> Unit,
    onSaveClick: (TimetableForm) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onErrorDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.Screen)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { TimetableTopBar { onAddClick() } }
        ) { paddingValues ->
            Column(modifier = Modifier.padding(paddingValues).fillMaxSize().padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(16.dp))

                TimetableFilterSection(
                    selectedYear = uiState.selectedYear,
                    selectedBranch = uiState.selectedBranch,
                    selectedDay = uiState.selectedDay,
                    onYearChange = onYearChange,
                    onBranchChange = onBranchChange,
                    onDayChange = onDayChange
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                } else if (uiState.filteredEntries.isEmpty()) {
                    EmptyTimetableView()
                } else {
                    TimetableList(
                        entries = uiState.filteredEntries,
                        onEdit = onEditClick,
                        onDelete = onDeleteClick
                    )
                }
            }
        }
    }

    if (uiState.isEditorOpen) {
        key(uiState.editingEntry?.id) {
            AddEditTimetableDialog(
                entry = uiState.editingEntry,
                onDismiss = onEditorDismiss,
                onSave = onSaveClick
            )
        }
    }
    uiState.entryPendingDelete?.let { entry ->
        DeleteConfirmationDialog(entry, onDeleteConfirm, onDeleteDismiss)
    }
    uiState.error?.let { message ->
        AlertDialog(
            onDismissRequest = { onErrorDismiss() },
            confirmButton = { TextButton(onClick = { onErrorDismiss() }) { Text("OK") } },
            title = { Text("Error") },
            text = { Text(message) }
        )
    }
}

@Composable
private fun EmptyTimetableView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f)),
            modifier = Modifier.size(80.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.EventBusy, null, tint = Color.White, modifier = Modifier.size(40.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Classes Found", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DeleteConfirmationDialog(entry: TimetableEntry, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Class?") },
        text = { Text("Are you sure you want to delete ${entry.subject}?") },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = AccentRed)) {
                Text("Delete")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
