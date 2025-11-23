package com.example.gecbadminapp.UserSideScreens

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*

// ============================================================================================
// LAYER 1: DOMAIN & MODEL
// ============================================================================================

data class TimetableEntry(
    val id: String = "",
    val department: String = "",
    val semester: String = "",
    val day: String = "",
    val timeSlot: String = "",
    val subject: String = "",
    val faculty: String = "",
    val room: String = "",
    val type: String = "Lecture",
    val subjectCode: String = "",
    val isActive: Boolean = true
)

object TimetableConstants {
    val DAYS_OF_WEEK = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    val CLASS_TYPES = mapOf(
        "Lecture" to Color(0xFF10B981), // Green
        "Lab" to Color(0xFFF59E0B),     // Amber
        "Tutorial" to Color(0xFF3B82F6), // Blue
        "Seminar" to Color(0xFF8B5CF6)  // Purple
    )
}

// ============================================================================================
// LAYER 2: DATA (Repository)
// ============================================================================================

class TimetableRepository {
    private val db = FirebaseFirestore.getInstance().collection("timetable")

    fun getTimetableStream(): Flow<List<TimetableEntry>> = callbackFlow {
        val listener = db.whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val entries = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val data = doc.data ?: return@mapNotNull null
                        TimetableEntry(
                            id = doc.id,
                            department = normalizeData(data["branch"] ?: data["department"]),
                            semester = normalizeData(data["year"] ?: data["semester"]),
                            day = (data["day"] as? String)?.trim() ?: "",
                            timeSlot = (data["timeSlot"] as? String)?.trim() ?: "",
                            subject = (data["subject"] as? String)?.trim() ?: "",
                            faculty = (data["teacherName"] as? String)?.trim() ?: "",
                            room = (data["roomNumber"] as? String)?.trim() ?: "",
                            type = (data["type"] as? String)?.trim() ?: "Lecture",
                            subjectCode = (data["subjectCode"] as? String)?.trim() ?: "",
                            isActive = true
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                trySend(entries)
            }
        awaitClose { listener.remove() }
    }

    private fun normalizeData(value: Any?): String = value?.toString()?.trim() ?: "Unknown"
}

// ============================================================================================
// LAYER 3: VIEWMODEL (Business Logic)
// ============================================================================================

data class TimetableUiState(
    val isLoading: Boolean = true,
    val entries: List<TimetableEntry> = emptyList(),
    val filteredEntries: List<TimetableEntry> = emptyList(),
    val availableDepartments: List<String> = emptyList(),
    val availableSemesters: List<String> = emptyList(),
    val selectedDepartment: String = "All",
    val selectedSemester: String = "All",
    val selectedDay: String = getCurrentDayName() // Initialize with Today
)

class TimetableViewModel(
    private val repository: TimetableRepository = TimetableRepository()
) : ViewModel() {

    // Initialize StateFlows with default values
    private val _selectedDepartment = MutableStateFlow("All")
    private val _selectedSemester = MutableStateFlow("All")

    // FIX 1: Ensure this is initialized exactly once with the current system day
    private val _selectedDay = MutableStateFlow(getCurrentDayName())

    val uiState: StateFlow<TimetableUiState> = combine(
        repository.getTimetableStream(),
        _selectedDepartment,
        _selectedSemester,
        _selectedDay
    ) { entries, dept, sem, day ->

        // Extract unique options for dropdowns
        val depts = listOf("All") + entries.map { it.department }.distinct().sorted()
        val sems = listOf("All") + entries.map { it.semester }.distinct().sorted()

        // Filter Logic
        val filtered = entries.filter { entry ->
            val matchDept = dept == "All" || entry.department.equals(dept, ignoreCase = true)
            val matchSem = sem == "All" || entry.semester.equals(sem, ignoreCase = true)
            val matchDay = entry.day.equals(day, ignoreCase = true)
            matchDept && matchSem && matchDay
        }.sortedBy { parseTime(it.timeSlot) }

        TimetableUiState(
            isLoading = false,
            entries = entries,
            filteredEntries = filtered,
            availableDepartments = depts,
            availableSemesters = sems,
            selectedDepartment = dept,
            selectedSemester = sem,
            selectedDay = day
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TimetableUiState())

    fun onDepartmentChange(dept: String) { _selectedDepartment.value = dept }
    fun onSemesterChange(sem: String) { _selectedSemester.value = sem }
    fun onDayChange(day: String) { _selectedDay.value = day }
}

// ============================================================================================
// LAYER 4: UI (Stateless Composables)
// ============================================================================================

@Composable
fun TimetableScreen(viewModel: TimetableViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF667eea), Color(0xFF764ba2))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            TimetableHeader(
                date = getCurrentDateString(),
                totalClasses = state.filteredEntries.size,
                selectedDay = state.selectedDay,
                onDaySelected = viewModel::onDayChange
            )

            // Content Card
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Filters
                    FilterRow(
                        departments = state.availableDepartments,
                        semesters = state.availableSemesters,
                        selectedDept = state.selectedDepartment,
                        selectedSem = state.selectedSemester,
                        onDeptChange = viewModel::onDepartmentChange,
                        onSemChange = viewModel::onSemesterChange
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // List Content
                    if (state.isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF667eea))
                        }
                    } else if (state.filteredEntries.isEmpty()) {
                        EmptyTimetableState(state.selectedDay)
                    } else {
                        TimetableList(state.filteredEntries)
                    }
                }
            }
        }
    }
}

// -------------------- COMPONENT BREAKDOWN --------------------

@Composable
fun TimetableHeader(
    date: String,
    totalClasses: Int,
    selectedDay: String,
    onDaySelected: (String) -> Unit
) {
    Column(modifier = Modifier.padding(24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Timetable", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(date, fontSize = 14.sp, color = Color.White.copy(0.8f))
            }

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("$totalClasses", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Classes", fontSize = 10.sp, color = Color.White.copy(0.9f))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Day Selector Scroll
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(TimetableConstants.DAYS_OF_WEEK) { day ->
                DayChip(
                    day = day,
                    isSelected = day.equals(selectedDay, ignoreCase = true),
                    onClick = { onDaySelected(day) }
                )
            }
        }
    }
}

@Composable
fun DayChip(day: String, isSelected: Boolean, onClick: () -> Unit) {
    val bg = if (isSelected) Color.White else Color.White.copy(0.2f)
    val text = if (isSelected) Color(0xFF667eea) else Color.White

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(day.take(3), fontWeight = FontWeight.Bold, color = text, fontSize = 14.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterRow(
    departments: List<String>,
    semesters: List<String>,
    selectedDept: String,
    selectedSem: String,
    onDeptChange: (String) -> Unit,
    onSemChange: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // FIX 2: Department Dropdown with EXPLICIT Colors
        Box(modifier = Modifier.weight(1f)) {
            var expanded by remember { mutableStateOf(false) }
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF1F2937) // Dark text explicitly
                )
            ) {
                Text(
                    text = if(selectedDept == "All") "Department" else selectedDept,
                    color = Color(0xFF1F2937),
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
                        text = { Text(dept, color = Color(0xFF1F2937)) }, // Explicit Dark Text
                        onClick = { onDeptChange(dept); expanded = false }
                    )
                }
            }
        }

        // FIX 2: Semester Dropdown with EXPLICIT Colors
        Box(modifier = Modifier.weight(1f)) {
            var expanded by remember { mutableStateOf(false) }
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF1F2937) // Dark text explicitly
                )
            ) {
                Text(
                    text = if(selectedSem == "All") "Year" else selectedSem,
                    color = Color(0xFF1F2937),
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
                        text = { Text(sem, color = Color(0xFF1F2937)) }, // Explicit Dark Text
                        onClick = { onSemChange(sem); expanded = false }
                    )
                }
            }
        }
    }
}

// --- TIMELINE STYLE LIST ---

@Composable
fun TimetableList(entries: List<TimetableEntry>) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        items(entries, key = { it.id }) { entry ->
            TimelineClassItem(entry)
        }
    }
}

@Composable
fun TimelineClassItem(entry: TimetableEntry) {
    val typeColor = TimetableConstants.CLASS_TYPES[entry.type] ?: Color(0xFF10B981)

    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        // Timeline Indicator
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(50.dp)) {
            Text(
                text = entry.timeSlot.split("-")[0].trim(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(Color.White, CircleShape)
                    .border(2.dp, typeColor, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFE5E7EB))
            )
        }

        // Class Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
            border = BorderStroke(1.dp, Color(0xFFF3F4F6))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(40.dp)
                        .background(typeColor, RoundedCornerShape(2.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.subject, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(entry.faculty, fontSize = 12.sp, color = Color.Gray)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Box(
                        modifier = Modifier
                            .background(typeColor.copy(0.1f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(entry.type, fontSize = 10.sp, color = typeColor, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Room, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Text(entry.room, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyTimetableState(day: String) {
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

// Utility
fun getCurrentDayName(): String {
    val calendar = Calendar.getInstance()
    return when (calendar.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "Monday"
        Calendar.TUESDAY -> "Tuesday"
        Calendar.WEDNESDAY -> "Wednesday"
        Calendar.THURSDAY -> "Thursday"
        Calendar.FRIDAY -> "Friday"
        Calendar.SATURDAY -> "Saturday"
        Calendar.SUNDAY -> "Sunday"
        else -> "Monday"
    }
}

fun getCurrentDateString(): String {
    return SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(Date())
}

fun parseTime(time: String): Int {
    return try {
        val start = time.split("-")[0].trim()
        val parts = start.split(":")
        var h = parts[0].toInt()
        if (h < 7) h += 12 // Heuristic for PM
        h * 60 + (if (parts.size > 1) parts[1].toInt() else 0)
    } catch (e: Exception) { 0 }
}