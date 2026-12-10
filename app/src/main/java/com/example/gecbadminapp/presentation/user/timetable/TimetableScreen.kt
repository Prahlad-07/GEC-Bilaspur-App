/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-07-30
 */
package com.example.gecbadminapp.presentation.user.timetable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.common.components.ErrorState
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.user.timetable.components.FilterRow
import com.example.gecbadminapp.presentation.user.timetable.components.TimetableHeader
import com.example.gecbadminapp.presentation.user.timetable.components.TimetableList

@Composable
internal fun TimetableScreen(
    uiState: TimetableUiState,
    onDaySelected: (String) -> Unit,
    onDepartmentChange: (String) -> Unit,
    onSemesterChange: (String) -> Unit,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.ScreenTwoTone)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TimetableHeader(
                date = uiState.dateLabel,
                totalClasses = uiState.filteredEntries.size,
                selectedDay = uiState.selectedDay,
                onDaySelected = onDaySelected
            )

            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    FilterRow(
                        departments = uiState.availableDepartments,
                        semesters = uiState.availableSemesters,
                        selectedDept = uiState.selectedDepartment,
                        selectedSem = uiState.selectedSemester,
                        onDeptChange = onDepartmentChange,
                        onSemChange = onSemesterChange
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (uiState.isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = BrandIndigo)
                        }
                    } else if (uiState.hasError) {
                        ErrorState(
                            message = uiState.errorMessage,
                            onRetry = onRetry,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (uiState.filteredEntries.isEmpty()) {
                        EmptyTimetableState(uiState.selectedDay)
                    } else {
                        TimetableList(uiState.filteredEntries)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTimetableState(day: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.EventBusy, null, tint = Color.LightGray, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Classes", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Text("Enjoy your $day!", fontSize = 14.sp, color = Color.LightGray)
    }
}
