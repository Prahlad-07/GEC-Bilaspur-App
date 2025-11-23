package com.example.gecbadminapp.AdminSideScreens.Screens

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

// ============================================================================================
// LAYER 1: DOMAIN & MODEL (Pure Data & Logic)
// ============================================================================================

data class TimetableEntry(
    val id: String = "",
    val year: String = "",
    val branch: String = "",
    val day: String = "",
    val timeSlot: String = "",
    val subject: String = "",
    val teacherName: String = "",
    val roomNumber: String = "",
    val subjectCode: String = "",
    val isActive: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

// Helper to sort times (e.g. 9:00 AM before 1:00 PM)
fun parseTimeSlotToMinutes(timeSlot: String): Int {
    return try {
        val startTime = timeSlot.split("-")[0].trim()
        val parts = startTime.split(":")
        var hour = parts[0].toInt()
        val minute = parts[1].toInt()
        // Heuristic: If hour is 1-6, assume PM (13:00+), otherwise AM
        if (hour in 1..6) hour += 12
        hour * 60 + minute
    } catch (e: Exception) {
        0
    }
}

// ============================================================================================
// LAYER 2: DATA (Repository Pattern - Abstraction over Firebase)
// ============================================================================================

interface TimetableRepository {
    fun getTimetableStream(): Flow<List<TimetableEntry>>
    suspend fun saveEntry(entry: TimetableEntry): Result<Unit>
    suspend fun deleteEntry(entryId: String): Result<Unit>
}

class TimetableRepositoryImpl : TimetableRepository {
    private val db = FirebaseFirestore.getInstance().collection("timetable")

    override fun getTimetableStream(): Flow<List<TimetableEntry>> = callbackFlow {
        // Real-time listener
        val listener = db.whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error) // Close flow on error
                    return@addSnapshotListener
                }
                val entries = snapshot?.toObjects(TimetableEntry::class.java) ?: emptyList()
                trySend(entries) // Emit new list to ViewModel
            }
        awaitClose { listener.remove() } // Cleanup when ViewModel clears
    }

    override suspend fun saveEntry(entry: TimetableEntry): Result<Unit> = try {
        val entryMap = mapOf(
            "year" to entry.year, "branch" to entry.branch, "day" to entry.day,
            "timeSlot" to entry.timeSlot, "subject" to entry.subject,
            "teacherName" to entry.teacherName, "roomNumber" to entry.roomNumber,
            "subjectCode" to entry.subjectCode, "isActive" to entry.isActive,
            "lastUpdated" to entry.lastUpdated
        )

        if (entry.id.isEmpty()) {
            db.add(entryMap).await()
        } else {
            db.document(entry.id).set(entryMap).await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteEntry(entryId: String): Result<Unit> = try {
        db.document(entryId).update("isActive", false).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

// ============================================================================================
// LAYER 3: PRESENTATION (ViewModel - State Management)
// ============================================================================================

// The Single Source of Truth for the UI
data class TimetableUiState(
    val isLoading: Boolean = true,
    val entries: List<TimetableEntry> = emptyList(), // Raw data
    val filteredEntries: List<TimetableEntry> = emptyList(), // Data shown to user
    val selectedYear: String = "All",
    val selectedBranch: String = "All",
    val selectedDay: String = "All",
    val error: String? = null
)

// Actions the user can perform
sealed class TimetableEvent {
    data class FilterYear(val year: String) : TimetableEvent()
    data class FilterBranch(val branch: String) : TimetableEvent()
    data class FilterDay(val day: String) : TimetableEvent()
    data class SaveEntry(val entry: TimetableEntry) : TimetableEvent()
    data class DeleteEntry(val id: String) : TimetableEvent()
    data object ClearError : TimetableEvent()
}

class TimetableViewModel(
    private val repository: TimetableRepository = TimetableRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimetableUiState())
    val uiState: StateFlow<TimetableUiState> = _uiState.asStateFlow()

    init {
        loadTimetable()
    }

    private fun loadTimetable() {
        viewModelScope.launch {
            repository.getTimetableStream()
                .catch { e -> _uiState.update { it.copy(error = e.message, isLoading = false) } }
                .collect { entries ->
                    _uiState.update { current ->
                        val newState = current.copy(entries = entries, isLoading = false)
                        applyFilters(newState)
                    }
                }
        }
    }

    fun onEvent(event: TimetableEvent) {
        when (event) {
            is TimetableEvent.FilterYear -> _uiState.update { applyFilters(it.copy(selectedYear = event.year)) }
            is TimetableEvent.FilterBranch -> _uiState.update { applyFilters(it.copy(selectedBranch = event.branch)) }
            is TimetableEvent.FilterDay -> _uiState.update { applyFilters(it.copy(selectedDay = event.day)) }
            is TimetableEvent.SaveEntry -> saveEntry(event.entry)
            is TimetableEvent.DeleteEntry -> deleteEntry(event.id)
            is TimetableEvent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun applyFilters(state: TimetableUiState): TimetableUiState {
        val filtered = state.entries.filter { entry ->
            (state.selectedYear == "All" || entry.year == state.selectedYear) &&
                    (state.selectedBranch == "All" || entry.branch == state.selectedBranch) &&
                    (state.selectedDay == "All" || entry.day == state.selectedDay)
        }.sortedBy { parseTimeSlotToMinutes(it.timeSlot) }
        return state.copy(filteredEntries = filtered)
    }

    private fun saveEntry(entry: TimetableEntry) {
        viewModelScope.launch {
            val entryToSave = if (entry.id.isEmpty()) entry.copy(id = UUID.randomUUID().toString()) else entry
            repository.saveEntry(entryToSave).onFailure { e ->
                _uiState.update { it.copy(error = "Save failed: ${e.message}") }
            }
        }
    }

    private fun deleteEntry(id: String) {
        viewModelScope.launch {
            repository.deleteEntry(id).onFailure { e ->
                _uiState.update { it.copy(error = "Delete failed: ${e.message}") }
            }
        }
    }
}

// ============================================================================================
// LAYER 4: UI (Compose - Stateless Views)
// ============================================================================================

@Composable
fun ManageTimetableScreen(
    viewModel: TimetableViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // UI-only state (Dialog visibility)
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<TimetableEntry?>(null) }
    var entryToDelete by remember { mutableStateOf<TimetableEntry?>(null) }

    // Error Alert
    if (state.error != null) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(TimetableEvent.ClearError) },
            confirmButton = { TextButton(onClick = { viewModel.onEvent(TimetableEvent.ClearError) }) { Text("OK") } },
            title = { Text("Error") },
            text = { Text(state.error ?: "") }
        )
    }

    // Main Content
    Box(modifier = Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(colors = listOf(Color(0xFF667eea), Color(0xFF764ba2), Color(0xFFF093FB))))) {

        Scaffold(
            containerColor = Color.Transparent,
            topBar = { TimetableTopBar { showAddDialog = true } }
        ) { paddingValues ->
            Column(modifier = Modifier.padding(paddingValues).fillMaxSize().padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(16.dp))

                FilterSection(
                    state = state,
                    onEvent = viewModel::onEvent
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                } else if (state.filteredEntries.isEmpty()) {
                    EmptyTimetableView()
                } else {
                    TimetableList(
                        entries = state.filteredEntries,
                        onEdit = { selectedEntry = it },
                        onDelete = { entryToDelete = it }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showAddDialog) {
        AddEditTimetableDialog(null, { showAddDialog = false }) {
            viewModel.onEvent(TimetableEvent.SaveEntry(it))
            showAddDialog = false
        }
    }
    selectedEntry?.let { entry ->
        AddEditTimetableDialog(entry, { selectedEntry = null }) {
            viewModel.onEvent(TimetableEvent.SaveEntry(it))
            selectedEntry = null
        }
    }
    entryToDelete?.let { entry ->
        DeleteConfirmationDialog(entry, {
            viewModel.onEvent(TimetableEvent.DeleteEntry(entry.id))
            entryToDelete = null
        }, { entryToDelete = null })
    }
}

// --- Sub-Components ---

@Composable
fun TimetableTopBar(onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(8.dp),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("GEC Bilaspur", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                Text("Timetable Management", fontSize = 14.sp, color = Color.Gray)
            }
            Card(
                shape = CircleShape,
                colors = CardDefaults.cardColors(containerColor = Color(0xFF667eea)),
                modifier = Modifier.size(48.dp).clickable { onAddClick() }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun FilterSection(state: TimetableUiState, onEvent: (TimetableEvent) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FilterList, null, tint = Color(0xFF667eea), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Filter Timetable", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            FilterRow("Year", listOf("All", "1st Year", "2nd Year", "3rd Year", "4th Year"), state.selectedYear) { onEvent(TimetableEvent.FilterYear(it)) }
            Spacer(modifier = Modifier.height(8.dp))
            FilterRow("Branch", listOf("All", "CSE", "IT", "E&C", "Electrical", "Mech", "Civil"), state.selectedBranch) { onEvent(TimetableEvent.FilterBranch(it)) }
            Spacer(modifier = Modifier.height(8.dp))
            FilterRow("Day", listOf("All", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"), state.selectedDay) { onEvent(TimetableEvent.FilterDay(it)) }
        }
    }
}

@Composable
fun FilterRow(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { option ->
                val isSelected = selected == option
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFF667eea) else Color(0xFFF8FAFC)),
                    modifier = Modifier.clickable { onSelect(option) }
                ) {
                    Text(option, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = if (isSelected) Color.White else Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun TimetableList(entries: List<TimetableEntry>, onEdit: (TimetableEntry) -> Unit, onDelete: (TimetableEntry) -> Unit) {
    val grouped = entries.groupBy { it.day }
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday").filter { grouped.containsKey(it) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        items(days) { day ->
            DaySection(day, grouped[day] ?: emptyList(), onEdit, onDelete)
        }
    }
}

@Composable
fun DaySection(day: String, entries: List<TimetableEntry>, onEdit: (TimetableEntry) -> Unit, onDelete: (TimetableEntry) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF667eea))) {
                    Text(day.uppercase(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("${entries.size} Classes", fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            entries.forEachIndexed { index, entry ->
                EntryCard(entry, onEdit, onDelete)
                if (index < entries.size - 1) Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun EntryCard(entry: TimetableEntry, onEdit: (TimetableEntry) -> Unit, onDelete: (TimetableEntry) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(0.1f)), shape = RoundedCornerShape(8.dp)) {
                Text(entry.timeSlot, color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.subject, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                Text("${entry.teacherName} • ${entry.roomNumber}", fontSize = 12.sp, color = Color.Gray)
                Text("${entry.year} • ${entry.branch}", fontSize = 11.sp, color = Color.Gray)
            }
            IconButton(onClick = { onEdit(entry) }) { Icon(Icons.Default.Edit, null, tint = Color(0xFF667eea), modifier = Modifier.size(20.dp)) }
            IconButton(onClick = { onDelete(entry) }) { Icon(Icons.Default.Delete, null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable
fun EmptyTimetableView() {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f)), modifier = Modifier.size(80.dp)) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.EventBusy, null, tint = Color.White, modifier = Modifier.size(40.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Classes Found", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTimetableDialog(entry: TimetableEntry?, onDismiss: () -> Unit, onSave: (TimetableEntry) -> Unit) {
    var year by remember { mutableStateOf(entry?.year ?: "") }
    var branch by remember { mutableStateOf(entry?.branch ?: "") }
    var day by remember { mutableStateOf(entry?.day ?: "") }
    var timeSlot by remember { mutableStateOf(entry?.timeSlot ?: "") }
    var subject by remember { mutableStateOf(entry?.subject ?: "") }
    var teacherName by remember { mutableStateOf(entry?.teacherName ?: "") }
    var roomNumber by remember { mutableStateOf(entry?.roomNumber ?: "") }
    var subjectCode by remember { mutableStateOf(entry?.subjectCode ?: "") }

    // Define standard colors for all text fields to ensure visibility
    val commonColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF667eea),
        focusedLabelColor = Color(0xFF667eea),
        cursorColor = Color(0xFF667eea),
        focusedTextColor = Color(0xFF1F2937), // Dark Text
        unfocusedTextColor = Color(0xFF1F2937), // Dark Text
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
                        color = Color(0xFF1F2937) // Ensure Title is visible
                    )
                }

                // Dropdowns (using the fixed SimpleDropdown from step 1)
                item { SimpleDropdown("Year", listOf("1st Year", "2nd Year", "3rd Year", "4th Year"), year) { year = it } }
                item { SimpleDropdown("Branch", listOf("Computer Science", "Information Technology", "Electronics & Communication", "Electrical", "Mechanical", "Civil"), branch) { branch = it } }
                item { SimpleDropdown("Day", listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"), day) { day = it } }

                // Manual Text Fields with fixed colors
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
                            border = BorderStroke(1.dp, Color(0xFF6B7280))
                        ) {
                            Text("Cancel", color = Color(0xFF6B7280))
                        }
                        Button(
                            onClick = {
                                onSave(TimetableEntry(entry?.id ?: "", year, branch, day, timeSlot, subject, teacherName, roomNumber, subjectCode))
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF667eea))
                        ) {
                            Text("Save", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(entry: TimetableEntry, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Class?") },
        text = { Text("Are you sure you want to delete ${entry.subject}?") },
        confirmButton = { Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))) { Text("Delete") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdown(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    // Define the colors here to ensure high visibility
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF667eea),
        focusedLabelColor = Color(0xFF667eea),
        cursorColor = Color(0xFF667eea),
        focusedTextColor = Color(0xFF1F2937), // Dark Gray Text
        unfocusedTextColor = Color(0xFF1F2937), // Dark Gray Text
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
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            colors = textFieldColors // <--- Apply the fixed colors
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White) // Ensure menu background is white
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = Color(0xFF1F2937)) }, // Ensure option text is dark
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}