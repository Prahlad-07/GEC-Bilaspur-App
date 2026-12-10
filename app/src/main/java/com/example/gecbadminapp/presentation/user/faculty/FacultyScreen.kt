/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-15
 */
package com.example.gecbadminapp.presentation.user.faculty

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.domain.util.DepartmentMatcher
import com.example.gecbadminapp.presentation.common.components.ErrorState
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.user.faculty.components.FacultyDetailContent
import com.example.gecbadminapp.presentation.user.faculty.components.FacultyGrid
import com.example.gecbadminapp.presentation.user.faculty.components.FacultyHeader
import com.example.gecbadminapp.presentation.user.faculty.components.FacultyList

private val departments = listOf(
    DepartmentMatcher.ALL,
    "Computer Engineering",
    "Electronics",
    "Mechanical",
    "Civil",
    "Electrical",
    "IT"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FacultyScreen(
    uiState: FacultyUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onViewModeChange: (FacultyViewMode) -> Unit,
    onDepartmentChange: (String) -> Unit,
    onFacultyClick: (Faculty) -> Unit,
    onFacultyDetailDismiss: () -> Unit,
    onEmailClick: (String) -> Unit,
    onPhoneClick: (String) -> Unit,
    onRetry: () -> Unit
) {
    val dimens = rememberFacultyDimens()

    Box(modifier = Modifier.fillMaxSize().background(AppGradients.Screen)) {
        Column(modifier = Modifier.fillMaxSize()) {
            FacultyHeader(
                dimens = dimens,
                viewMode = uiState.viewMode,
                searchQuery = searchQuery,
                selectedDepartment = uiState.selectedDepartment,
                departments = departments,
                onSearchQueryChange = onSearchQueryChange,
                onViewModeChange = onViewModeChange,
                onDepartmentChange = onDepartmentChange
            )

            Card(
                modifier = Modifier.fillMaxSize().padding(horizontal = if (dimens.isTablet) 24.dp else 0.dp),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceSoft)
            ) {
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
                } else if (uiState.facultyList.isEmpty()) {
                    EmptyState()
                } else {
                    if (uiState.viewMode == FacultyViewMode.GRID) {
                        FacultyGrid(uiState.facultyList, dimens, onFacultyClick)
                    } else {
                        FacultyList(uiState.facultyList, onFacultyClick)
                    }
                }
            }
        }
    }

    uiState.selectedFaculty?.let { faculty ->
        ModalBottomSheet(
            onDismissRequest = onFacultyDetailDismiss,
            containerColor = Color.White,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            FacultyDetailContent(
                faculty = faculty,
                onEmailClick = { onEmailClick(faculty.email) },
                onPhoneClick = { onPhoneClick(faculty.phone) }
            )
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.SearchOff, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Faculty Found", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
    }
}
