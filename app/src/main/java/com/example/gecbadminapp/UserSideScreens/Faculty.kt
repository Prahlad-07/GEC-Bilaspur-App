package com.example.gecbadminapp.UserSideScreens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ============================================================================================
// LAYER 1: DOMAIN & MODEL
// ============================================================================================

data class FacultyData(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val department: String = "",
    val designation: String = "",
    val qualification: String = "",
    val experience: String = "",
    val specialization: String = "",
    val imageUrl: String = "",
    val joiningDate: String = "",
    val isActive: Boolean = true
)

data class ResponsiveDimens(
    val isTablet: Boolean,
    val gridCells: Int,
    val imageSize: Dp,
    val padding: Dp
)

@Composable
fun rememberResponsiveDimens(): ResponsiveDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp.dp
    return remember(width) {
        val isTablet = width >= 600.dp
        ResponsiveDimens(
            isTablet = isTablet,
            gridCells = if (width >= 840.dp) 4 else if (width >= 600.dp) 3 else 2,
            imageSize = if (isTablet) 100.dp else 80.dp,
            padding = if (isTablet) 24.dp else 16.dp
        )
    }
}

// ============================================================================================
// LAYER 2: DATA (Repository)
// ============================================================================================

class FacultyRepository {
    private val db = FirebaseFirestore.getInstance().collection("faculty")

    fun getFacultyStream(): Flow<List<FacultyData>> = callbackFlow {
        val listener = db.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val facultyList = snapshot?.documents?.mapNotNull { doc ->
                try {
                    val faculty = doc.toObject(FacultyData::class.java)?.copy(id = doc.id)
                    if (faculty?.isActive == true) faculty else null
                } catch (e: Exception) { null }
            } ?: emptyList()
            trySend(facultyList)
        }
        awaitClose { listener.remove() }
    }
}

// ============================================================================================
// LAYER 3: PRESENTATION (ViewModel)
// ============================================================================================

data class FacultyUiState(
    val isLoading: Boolean = true,
    val facultyList: List<FacultyData> = emptyList(),
    val searchQuery: String = "",
    val selectedDepartment: String = "All",
    val viewMode: ViewMode = ViewMode.Grid,
    val selectedFaculty: FacultyData? = null
)

enum class ViewMode { Grid, List }

class FacultyViewModel(
    private val repository: FacultyRepository = FacultyRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedDepartment = MutableStateFlow("All")
    private val _viewMode = MutableStateFlow(ViewMode.Grid)
    private val _selectedFaculty = MutableStateFlow<FacultyData?>(null)

    val uiState: StateFlow<FacultyUiState> = combine(
        repository.getFacultyStream(),
        _searchQuery,
        _selectedDepartment,
        _viewMode,
        _selectedFaculty
    ) { list, query, dept, mode, selected ->
        val filtered = list.filter { faculty ->
            val matchesSearch = faculty.name.contains(query, true) ||
                    faculty.department.contains(query, true) ||
                    faculty.designation.contains(query, true)
            val matchesDept = dept == "All" || faculty.department.equals(dept, true)
            matchesSearch && matchesDept
        }
        FacultyUiState(
            isLoading = false,
            facultyList = filtered,
            searchQuery = query,
            selectedDepartment = dept,
            viewMode = mode,
            selectedFaculty = selected
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FacultyUiState())

    fun onSearchChange(query: String) { _searchQuery.value = query }
    fun onDepartmentChange(dept: String) { _selectedDepartment.value = dept }
    fun onViewModeChange(mode: ViewMode) { _viewMode.value = mode }
    fun onFacultySelect(faculty: FacultyData?) { _selectedFaculty.value = faculty }
}

// ============================================================================================
// LAYER 4: UI (Stateless Composables)
// ============================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Faculty(viewModel: FacultyViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val dimens = rememberResponsiveDimens()

    val departments = remember {
        listOf("All", "Computer Engineering", "Electronics", "Mechanical", "Civil", "Electrical", "IT")
    }
    val bgBrush = remember {
        Brush.verticalGradient(listOf(Color(0xFF667eea), Color(0xFF764ba2), Color(0xFFF093FB)))
    }

    Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderSection(
                dimens = dimens,
                state = state,
                departments = departments,
                onSearchChange = viewModel::onSearchChange,
                onViewModeChange = viewModel::onViewModeChange,
                onDeptChange = viewModel::onDepartmentChange
            )

            Card(
                modifier = Modifier.fillMaxSize().padding(horizontal = if (dimens.isTablet) 24.dp else 0.dp),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
            ) {
                if (state.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF667eea))
                    }
                } else if (state.facultyList.isEmpty()) {
                    EmptyState()
                } else {
                    if (state.viewMode == ViewMode.Grid) {
                        FacultyGrid(state.facultyList, dimens, viewModel::onFacultySelect)
                    } else {
                        FacultyList(state.facultyList, dimens, viewModel::onFacultySelect)
                    }
                }
            }
        }
    }

    state.selectedFaculty?.let { faculty ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.onFacultySelect(null) },
            containerColor = Color.White,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            FacultyDetailContent(faculty)
        }
    }
}

// --- SUB-COMPONENTS ---

@Composable
fun HeaderSection(
    dimens: ResponsiveDimens,
    state: FacultyUiState,
    departments: List<String>,
    onSearchChange: (String) -> Unit,
    onViewModeChange: (ViewMode) -> Unit,
    onDeptChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(dimens.padding)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Our Faculty", fontSize = if (dimens.isTablet) 28.sp else 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Meet our dedicated educators", fontSize = 14.sp, color = Color.White.copy(0.8f))
            }
            Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f))) {
                Row(modifier = Modifier.padding(4.dp)) {
                    IconButton(
                        onClick = { onViewModeChange(ViewMode.Grid) },
                        modifier = Modifier.size(36.dp).background(if (state.viewMode == ViewMode.Grid) Color.White else Color.Transparent, CircleShape)
                    ) {
                        Icon(Icons.Default.GridView, null, tint = if (state.viewMode == ViewMode.Grid) Color(0xFF667eea) else Color.White, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { onViewModeChange(ViewMode.List) },
                        modifier = Modifier.size(36.dp).background(if (state.viewMode == ViewMode.List) Color.White else Color.Transparent, CircleShape)
                    ) {
                        Icon(Icons.Default.ViewList, null, tint = if (state.viewMode == ViewMode.List) Color(0xFF667eea) else Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search faculty...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF667eea)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(0.9f),
                unfocusedContainerColor = Color.White.copy(0.9f),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(departments) { dept ->
                val isSelected = state.selectedDepartment == dept
                FilterChip(
                    selected = isSelected,
                    onClick = { onDeptChange(dept) },
                    label = { Text(dept, color = if (isSelected) Color(0xFF667eea) else Color.White) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.White,
                        containerColor = Color.White.copy(0.2f)
                    ),
                    border = null
                )
            }
        }
    }
}

@Composable
fun FacultyGrid(
    list: List<FacultyData>,
    dimens: ResponsiveDimens,
    onClick: (FacultyData) -> Unit
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(dimens.gridCells),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp
    ) {
        items(list, key = { it.id }) { faculty ->
            FacultyGridCard(faculty, dimens, onClick)
        }
    }
}

@Composable
fun FacultyGridCard(faculty: FacultyData, dimens: ResponsiveDimens, onClick: (FacultyData) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick(faculty) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(faculty.imageUrl.ifEmpty { "https://via.placeholder.com/150" })
                    .crossfade(true)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(dimens.imageSize).clip(CircleShape).background(Color.Gray.copy(0.1f))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(faculty.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(faculty.designation, color = Color(0xFF667eea), fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 1)
            Text(faculty.department, color = Color.Gray, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

@Composable
fun FacultyList(
    list: List<FacultyData>,
    dimens: ResponsiveDimens,
    onClick: (FacultyData) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(list, key = { it.id }) { faculty ->
            FacultyListCard(faculty, onClick)
        }
    }
}

@Composable
fun FacultyListCard(faculty: FacultyData, onClick: (FacultyData) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick(faculty) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(faculty.imageUrl.ifEmpty { "https://via.placeholder.com/150" })
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).clip(CircleShape).background(Color.Gray.copy(0.1f))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(faculty.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(faculty.designation, color = Color(0xFF667eea), fontSize = 12.sp)
                Text(faculty.department, color = Color.Gray, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
        }
    }
}

@Composable
fun FacultyDetailContent(faculty: FacultyData) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = faculty.imageUrl.ifEmpty { "https://via.placeholder.com/150" },
            contentDescription = null,
            modifier = Modifier.size(120.dp).clip(CircleShape).background(Color.Gray.copy(0.1f)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(faculty.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(faculty.designation, color = Color(0xFF667eea), fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Text(faculty.department, color = Color.Gray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(24.dp))

        // Interactive Contact Rows
        if (faculty.email.isNotEmpty()) {
            ContactRow(
                icon = Icons.Default.Email,
                text = faculty.email,
                color = Color(0xFF10B981), // Green
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${faculty.email}"))
                    context.startActivity(intent)
                }
            )
        }

        if (faculty.phone.isNotEmpty()) {
            ContactRow(
                icon = Icons.Default.Phone,
                text = faculty.phone,
                color = Color(0xFF3B82F6), // Blue
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${faculty.phone}"))
                    context.startActivity(intent)
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Professional Details", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                if (faculty.qualification.isNotEmpty()) DetailText("Qualification", faculty.qualification)
                if (faculty.experience.isNotEmpty()) DetailText("Experience", "${faculty.experience} Years")
                if (faculty.specialization.isNotEmpty()) DetailText("Specialization", faculty.specialization)
            }
        }
    }
}

@Composable
fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: Color, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, fontSize = 14.sp, color = Color(0xFF1F2937), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun DetailText(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text("$label: ", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.width(110.dp))
        Text(value, fontSize = 14.sp, color = Color(0xFF1F2937))
    }
}

@Composable
fun EmptyState() {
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