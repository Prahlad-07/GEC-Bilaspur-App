package com.example.gecbadminapp.AdminSideScreens.Screens

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.*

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

// ============================================================================================
// LAYER 2: DATA (Repositories)
// ============================================================================================

class FacultyRepository {
    private val db = FirebaseFirestore.getInstance().collection("faculty")

    fun getFacultyStream(): Flow<List<FacultyData>> = callbackFlow {
        val listener = db.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val faculty = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(FacultyData::class.java)?.copy(id = doc.id)
            } ?: emptyList()
            trySend(faculty)
        }
        awaitClose { listener.remove() }
    }

    suspend fun saveFaculty(faculty: FacultyData): Result<Unit> = try {
        if (faculty.id.isEmpty() || faculty.id == "null") {
            db.add(faculty).await()
        } else {
            db.document(faculty.id).set(faculty).await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteFaculty(facultyId: String): Result<Unit> = try {
        db.document(facultyId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

class ImageRepository {
    private val CLOUD_NAME = "dmjori0fh"
    private val API_KEY = "665783445794731"
    private val API_SECRET = "JG0TcrTAN4f-uCCwW8CkFEDlb0o"
    private val UPLOAD_PRESET = "manage_faculty"

    suspend fun uploadImage(uri: Uri, context: Context): Result<String> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes() ?: throw Exception("Could not read image")
            inputStream?.close()

            val base64Image = Base64.encodeToString(bytes, Base64.DEFAULT)
            val imageData = "data:image/jpeg;base64,$base64Image"
            val timestamp = System.currentTimeMillis() / 1000
            val signature = generateSignature(timestamp)

            val boundary = "----WebKitFormBoundary${System.currentTimeMillis()}"
            val body = buildMultipartBody(imageData, boundary, timestamp, signature)

            val url = URL("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
                doOutput = true
            }

            connection.outputStream.use { it.write(body.toByteArray()) }

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val urlStr = JSONObject(response).getString("secure_url")
                Result.success(urlStr)
            } else {
                Result.failure(Exception("Upload failed: ${connection.responseMessage}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteImage(imageUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val publicId = extractPublicId(imageUrl) ?: return@withContext Result.success(Unit)
            val timestamp = System.currentTimeMillis() / 1000
            val strToSign = "public_id=$publicId&timestamp=$timestamp$API_SECRET"
            val signature = MessageDigest.getInstance("SHA-1").digest(strToSign.toByteArray()).joinToString("") { "%02x".format(it) }

            val url = URL("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/destroy")
            val postData = "public_id=$publicId&timestamp=$timestamp&api_key=$API_KEY&signature=$signature"

            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                doOutput = true
            }
            connection.outputStream.use { it.write(postData.toByteArray()) }

            if (connection.responseCode == HttpURLConnection.HTTP_OK) Result.success(Unit)
            else Result.failure(Exception("Delete failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateSignature(timestamp: Long): String {
        val params = "folder=faculty_images&timestamp=$timestamp&upload_preset=$UPLOAD_PRESET$API_SECRET"
        return MessageDigest.getInstance("SHA-1").digest(params.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    private fun buildMultipartBody(imageData: String, boundary: String, timestamp: Long, signature: String): String {
        return "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"file\"\r\n\r\n$imageData\r\n" +
                "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n$UPLOAD_PRESET\r\n" +
                "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"api_key\"\r\n\r\n$API_KEY\r\n" +
                "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"timestamp\"\r\n\r\n$timestamp\r\n" +
                "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"signature\"\r\n\r\n$signature\r\n" +
                "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"folder\"\r\n\r\nfaculty_images\r\n" +
                "--$boundary--\r\n"
    }

    private fun extractPublicId(url: String): String? {
        return Regex("/v\\d+/(.+)\\.[^.]+$").find(url)?.groupValues?.get(1)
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
    val error: String? = null,
    val isOperationLoading: Boolean = false
)

class FacultyViewModel(
    private val facultyRepo: FacultyRepository = FacultyRepository(),
    private val imageRepo: ImageRepository = ImageRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedDepartment = MutableStateFlow("All")
    private val _error = MutableStateFlow<String?>(null)
    private val _isOperationLoading = MutableStateFlow(false)

    val uiState: StateFlow<FacultyUiState> = combine(
        facultyRepo.getFacultyStream(),
        _searchQuery,
        _selectedDepartment,
        _error,
        _isOperationLoading
    ) { list, query, dept, err, opLoading ->
        val filtered = list.filter { faculty ->
            val matchesSearch = faculty.name.contains(query, true) ||
                    faculty.email.contains(query, true) ||
                    faculty.designation.contains(query, true)
            val matchesDept = dept == "All" || faculty.department == dept
            matchesSearch && matchesDept
        }
        FacultyUiState(
            isLoading = false,
            facultyList = filtered,
            searchQuery = query,
            selectedDepartment = dept,
            error = err,
            isOperationLoading = opLoading
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FacultyUiState())

    fun onSearchChange(query: String) { _searchQuery.value = query }
    fun onDepartmentChange(dept: String) { _selectedDepartment.value = dept }
    fun clearError() { _error.value = null }

    fun saveFaculty(faculty: FacultyData, newImageUri: Uri?, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isOperationLoading.value = true
            var finalFaculty = faculty

            if (newImageUri != null) {
                val uploadResult = imageRepo.uploadImage(newImageUri, context)
                if (uploadResult.isSuccess) {
                    if (faculty.imageUrl.isNotEmpty() && !faculty.imageUrl.contains("placeholder")) {
                        imageRepo.deleteImage(faculty.imageUrl)
                    }
                    finalFaculty = finalFaculty.copy(imageUrl = uploadResult.getOrThrow())
                } else {
                    _error.value = "Image upload failed: ${uploadResult.exceptionOrNull()?.message}"
                    _isOperationLoading.value = false
                    return@launch
                }
            }

            val result = facultyRepo.saveFaculty(finalFaculty.copy(id = if(faculty.id.isEmpty()) UUID.randomUUID().toString() else faculty.id))
            if (result.isSuccess) onSuccess()
            else _error.value = "Failed to save: ${result.exceptionOrNull()?.message}"

            _isOperationLoading.value = false
        }
    }

    fun deleteFaculty(faculty: FacultyData) {
        viewModelScope.launch {
            _isOperationLoading.value = true
            if (faculty.imageUrl.isNotEmpty() && !faculty.imageUrl.contains("placeholder")) {
                imageRepo.deleteImage(faculty.imageUrl)
            }
            val result = facultyRepo.deleteFaculty(faculty.id)
            if (result.isFailure) _error.value = "Delete failed: ${result.exceptionOrNull()?.message}"
            _isOperationLoading.value = false
        }
    }
}

// ============================================================================================
// LAYER 4: UI (Stateless Composables)
// ============================================================================================

@Composable
fun ManageFaculty(viewModel: FacultyViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFaculty by remember { mutableStateOf<FacultyData?>(null) }
    var facultyToDelete by remember { mutableStateOf<FacultyData?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(Color(0xFF667eea), Color(0xFF764ba2), Color(0xFFF093FB))))) {
        Scaffold(
            topBar = {
                FacultyTopBar {
                    selectedFaculty = null
                    showAddDialog = true
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(16.dp))

                FacultyFilterSection(
                    searchQuery = state.searchQuery,
                    onSearchChange = viewModel::onSearchChange,
                    selectedDepartment = state.selectedDepartment,
                    onDepartmentChange = viewModel::onDepartmentChange
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (state.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color.White) }
                } else if (state.facultyList.isEmpty()) {
                    EmptyFacultyView()
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(state.facultyList, key = { item -> item.id }) { faculty ->
                            FacultyCard(
                                faculty = faculty,
                                onEdit = { selectedFaculty = faculty; showAddDialog = true },
                                onDelete = { facultyToDelete = faculty }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditFacultyDialog(
            faculty = selectedFaculty,
            isLoading = state.isOperationLoading,
            onDismiss = { showAddDialog = false; selectedFaculty = null },
            onSave = { data, uri ->
                viewModel.saveFaculty(data, uri, context) {
                    showAddDialog = false
                    selectedFaculty = null
                }
            }
        )
    }

    facultyToDelete?.let { faculty ->
        AlertDialog(
            onDismissRequest = { if (!state.isOperationLoading) facultyToDelete = null },
            title = { Text("Delete Faculty?", fontWeight = FontWeight.Bold) },
            text = { Text("This will permanently delete ${faculty.name} and their image.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFaculty(faculty)
                        facultyToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    enabled = !state.isOperationLoading
                ) {
                    if (state.isOperationLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp)) else Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { facultyToDelete = null }, enabled = !state.isOperationLoading) { Text("Cancel") }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (state.error != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Error") },
            text = { Text(state.error ?: "") },
            confirmButton = { TextButton(onClick = { viewModel.clearError() }) { Text("OK") } },
            containerColor = Color.White
        )
    }
}

// --- SUB COMPONENTS ---

// *** CONSTANT TEXT FIELD COLORS (Fix for visibility issue) ***
@Composable
fun getCommonTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color(0xFF667eea),
    focusedLabelColor = Color(0xFF667eea),
    cursorColor = Color(0xFF667eea),
    focusedTextColor = Color(0xFF1F2937), // Dark Text on White
    unfocusedTextColor = Color(0xFF1F2937),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)

@Composable
fun FacultyTopBar(onAddClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().shadow(8.dp), shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Groups, null, tint = Color(0xFF667eea), modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Manage Faculty", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
            }
            Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = Color(0xFF667eea)), modifier = Modifier.size(48.dp).clickable { onAddClick() }) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, null, tint = Color.White) }
            }
        }
    }
}

@Composable
fun FacultyFilterSection(searchQuery: String, onSearchChange: (String) -> Unit, selectedDepartment: String, onDepartmentChange: (String) -> Unit) {
    val departments = listOf("All", "Computer Engineering", "Electronics", "Mechanical", "Civil", "Electrical")

    Card(modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(24.dp)) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Apply Constant Colors Here
            OutlinedTextField(
                value = searchQuery, onValueChange = onSearchChange,
                label = { Text("Search Faculty") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF667eea)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = getCommonTextFieldColors() // <--- FIXED
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Filter by Department", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF374151))
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(departments) { dept ->
                    val isSelected = selectedDepartment == dept
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFF667eea) else Color(0xFFF3F4F6)),
                        modifier = Modifier.clickable { onDepartmentChange(dept) }
                    ) {
                        Text(dept, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = if (isSelected) Color.White else Color(0xFF6B7280), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun FacultyCard(faculty: FacultyData, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onEdit() }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(faculty.imageUrl.ifEmpty { "https://via.placeholder.com/150" }).crossfade(true).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(70.dp).clip(CircleShape).background(Color.Gray.copy(0.1f))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(faculty.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF667eea).copy(0.1f)), shape = RoundedCornerShape(6.dp)) {
                    Text(faculty.designation, color = Color(0xFF667eea), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
                Text(faculty.department, fontSize = 13.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(faculty.email, fontSize = 12.sp, color = Color.Gray)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallActionIcon(Icons.Default.Edit, Color(0xFF10B981)) { onEdit() }
                SmallActionIcon(Icons.Default.Delete, Color(0xFFEF4444)) { onDelete() }
            }
        }
    }
}

@Composable
fun SmallActionIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = color.copy(0.1f)), modifier = Modifier.size(36.dp).clickable { onClick() }) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(18.dp)) }
    }
}

@Composable
fun EmptyFacultyView() {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f)), modifier = Modifier.size(80.dp)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.Groups, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Faculty Found", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditFacultyDialog(faculty: FacultyData?, isLoading: Boolean, onDismiss: () -> Unit, onSave: (FacultyData, Uri?) -> Unit) {
    var name by remember { mutableStateOf(faculty?.name ?: "") }
    var email by remember { mutableStateOf(faculty?.email ?: "") }
    var phone by remember { mutableStateOf(faculty?.phone ?: "") }
    var department by remember { mutableStateOf(faculty?.department ?: "") }
    var designation by remember { mutableStateOf(faculty?.designation ?: "") }
    var qualification by remember { mutableStateOf(faculty?.qualification ?: "") }
    var experience by remember { mutableStateOf(faculty?.experience ?: "") }
    var specialization by remember { mutableStateOf(faculty?.specialization ?: "") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> selectedImageUri = uri }

    // Use the Constant Colors here
    val textFieldColors = getCommonTextFieldColors()

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            LazyColumn(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { Text(if (faculty == null) "Add Faculty" else "Edit Faculty", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937)) }

                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = selectedImageUri ?: faculty?.imageUrl?.ifEmpty { "https://via.placeholder.com/150" } ?: "https://via.placeholder.com/150",
                            contentDescription = null,
                            modifier = Modifier.size(100.dp).clip(CircleShape).background(Color.LightGray).clickable { launcher.launch("image/*") },
                            contentScale = ContentScale.Crop
                        )
                        Icon(Icons.Default.PhotoCamera, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors) }
                item { OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), colors = textFieldColors) }
                item { OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), colors = textFieldColors) }

                item {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = department, onValueChange = {}, readOnly = true,
                            label = { Text("Department") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            colors = textFieldColors
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(Color.White)) {
                            listOf("Computer Engineering", "Electronics", "Mechanical", "Civil", "Electrical", "Information Technology").forEach { dept ->
                                DropdownMenuItem(text = { Text(dept, color = Color(0xFF1F2937)) }, onClick = { department = dept; expanded = false })
                            }
                        }
                    }
                }

                item { OutlinedTextField(value = designation, onValueChange = { designation = it }, label = { Text("Designation") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors) }
                item { OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Qualification") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors) }
                item { OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Experience") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = textFieldColors) }
                item { OutlinedTextField(value = specialization, onValueChange = { specialization = it }, label = { Text("Specialization") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors) }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), enabled = !isLoading, border = BorderStroke(1.dp, Color.Gray)) { Text("Cancel", color = Color.Gray) }
                        Button(
                            onClick = {
                                if (name.isNotEmpty() && email.isNotEmpty() && department.isNotEmpty()) {
                                    onSave(
                                        FacultyData(
                                            id = faculty?.id ?: "", name = name, email = email, phone = phone,
                                            department = department, designation = designation, qualification = qualification,
                                            experience = experience, specialization = specialization, imageUrl = faculty?.imageUrl ?: "",
                                            joiningDate = faculty?.joiningDate ?: System.currentTimeMillis().toString()
                                        ), selectedImageUri
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF667eea))
                        ) {
                            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp)) else Text("Save")
                        }
                    }
                }
            }
        }
    }
}