package com.example.gecbadminapp.AdminSideScreens.Screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

// ============================================================================================
// LAYER 1: DOMAIN & MODEL
// ============================================================================================

data class NoticeData(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val priority: String = "Normal",
    val pdfUrl: String = "",
    val publishDate: String = "",
    val publishedBy: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// Shared styling constants for consistency
@Composable
fun getNoticeTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color(0xFF667eea),
    focusedLabelColor = Color(0xFF667eea),
    cursorColor = Color(0xFF667eea),
    focusedTextColor = Color(0xFF1F2937), // Dark Text
    unfocusedTextColor = Color(0xFF1F2937),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)

// ============================================================================================
// LAYER 2: DATA (Repositories)
// ============================================================================================

class NoticeRepository {
    private val db = FirebaseFirestore.getInstance().collection("notices")

    // Real-time stream
    fun getNoticeStream(): Flow<List<NoticeData>> = callbackFlow {
        val listener = db.orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val notices = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        doc.toObject(NoticeData::class.java)?.copy(id = doc.id)
                    } catch (e: Exception) { null }
                } ?: emptyList()
                trySend(notices)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveNotice(notice: NoticeData): Result<Unit> = try {
        if (notice.id.isEmpty()) {
            db.add(notice).await()
        } else {
            db.document(notice.id).set(notice).await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> = try {
        db.document(noticeId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

class FileRepository {
    private val CLOUD_NAME = "dmjori0fh"
    private val API_KEY = "665783445794731"
    private val API_SECRET = "JG0TcrTAN4f-uCCwW8CkFEDlb0o"
    private val UPLOAD_PRESET = "manage_notices"
    private val FOLDER = "ManageNotices"

    suspend fun uploadPdf(uri: Uri, context: Context): Result<String> = withContext(Dispatchers.IO) {
        var inputStream: InputStream? = null
        try {
            inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes() ?: throw Exception("Failed to read file")

            val timestamp = System.currentTimeMillis() / 1000
            val publicId = "pdf_${timestamp}_${UUID.randomUUID().toString().take(8)}"

            // Sorting parameters strictly alphabetically for signature
            val paramsToSign = "folder=$FOLDER&public_id=$publicId&timestamp=$timestamp&upload_preset=$UPLOAD_PRESET$API_SECRET"
            val signature = generateSignature(paramsToSign)

            val boundary = "----WebKitFormBoundary${System.currentTimeMillis()}"
            val url = URL("https://api.cloudinary.com/v1_1/$CLOUD_NAME/raw/upload")

            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                doInput = true
                useCaches = false
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            }

            connection.outputStream.bufferedWriter().use { writer ->
                // Helper to write parts
                fun writePart(name: String, value: String) {
                    writer.write("--$boundary\r\n")
                    writer.write("Content-Disposition: form-data; name=\"$name\"\r\n\r\n")
                    writer.write("$value\r\n")
                }

                // Write File Part
                writer.write("--$boundary\r\n")
                writer.write("Content-Disposition: form-data; name=\"file\"; filename=\"notice.pdf\"\r\n")
                writer.write("Content-Type: application/pdf\r\n\r\n")
                writer.flush()
                connection.outputStream.write(bytes)
                writer.write("\r\n")

                // Write Params
                writePart("upload_preset", UPLOAD_PRESET)
                writePart("public_id", publicId)
                writePart("folder", FOLDER)
                writePart("timestamp", timestamp.toString())
                writePart("api_key", API_KEY)
                writePart("signature", signature)

                writer.write("--$boundary--\r\n")
            }

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                val secureUrl = JSONObject(response).getString("secure_url")
                Result.success(secureUrl)
            } else {
                Result.failure(Exception("Upload failed: ${connection.responseMessage}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            inputStream?.close()
        }
    }

    suspend fun deletePdf(pdfUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val publicId = extractPublicIdFromUrl(pdfUrl)
            if (publicId.isEmpty()) return@withContext Result.success(Unit)

            val timestamp = System.currentTimeMillis() / 1000
            val paramsToSign = "public_id=$publicId&timestamp=$timestamp$API_SECRET"
            val signature = generateSignature(paramsToSign)

            val url = URL("https://api.cloudinary.com/v1_1/$CLOUD_NAME/raw/destroy")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            }

            val postData = "public_id=$publicId&timestamp=$timestamp&api_key=$API_KEY&signature=$signature"
            connection.outputStream.write(postData.toByteArray())

            if (connection.responseCode == HttpURLConnection.HTTP_OK) Result.success(Unit)
            else Result.failure(Exception("Delete failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateSignature(params: String): String {
        return MessageDigest.getInstance("SHA-1")
            .digest(params.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    private fun extractPublicIdFromUrl(url: String): String {
        // URL: .../upload/v123/ManageNotices/pdf_123.pdf
        // Extract: ManageNotices/pdf_123.pdf (without extension sometimes depending on resource type)
        // For raw files, usually includes path after version.
        return try {
            val parts = url.split("/")
            val uploadIndex = parts.indexOf("upload")
            if (uploadIndex != -1 && uploadIndex + 2 < parts.size) {
                val pathParts = parts.drop(uploadIndex + 2) // Skip upload and version
                pathParts.joinToString("/").substringBeforeLast(".") // Removed extension for destroy
            } else ""
        } catch (e: Exception) { "" }
    }
}

// ============================================================================================
// LAYER 3: PRESENTATION (ViewModel)
// ============================================================================================

data class NoticeUiState(
    val isLoading: Boolean = true,
    val noticeList: List<NoticeData> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val error: String? = null,
    val isOperationLoading: Boolean = false
)

class NoticeViewModel(
    private val noticeRepo: NoticeRepository = NoticeRepository(),
    private val fileRepo: FileRepository = FileRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _error = MutableStateFlow<String?>(null)
    private val _isOperationLoading = MutableStateFlow(false)

    // Reactive filtering happening off the main thread
    val uiState: StateFlow<NoticeUiState> = combine(
        noticeRepo.getNoticeStream(),
        _searchQuery,
        _selectedCategory,
        _error,
        _isOperationLoading
    ) { notices, query, category, error, isOpLoading ->
        val filtered = notices.filter { notice ->
            val matchesSearch = notice.title.contains(query, true) || notice.description.contains(query, true)
            val matchesCategory = category == "All" || notice.category == category
            matchesSearch && matchesCategory
        }
        NoticeUiState(
            isLoading = false,
            noticeList = filtered,
            searchQuery = query,
            selectedCategory = category,
            error = error,
            isOperationLoading = isOpLoading
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoticeUiState())

    fun onSearchChange(query: String) { _searchQuery.value = query }
    fun onCategoryChange(category: String) { _selectedCategory.value = category }
    fun clearError() { _error.value = null }

    fun saveNotice(notice: NoticeData, pdfUri: Uri?, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isOperationLoading.value = true
            var finalNotice = notice

            if (pdfUri != null) {
                // Delete old if exists
                if (notice.pdfUrl.isNotEmpty()) fileRepo.deletePdf(notice.pdfUrl)

                // Upload new
                val uploadResult = fileRepo.uploadPdf(pdfUri, context)
                if (uploadResult.isSuccess) {
                    finalNotice = finalNotice.copy(pdfUrl = uploadResult.getOrThrow())
                } else {
                    _error.value = "PDF Upload failed: ${uploadResult.exceptionOrNull()?.message}"
                    _isOperationLoading.value = false
                    return@launch
                }
            }

            val result = noticeRepo.saveNotice(finalNotice)
            if (result.isSuccess) onSuccess()
            else _error.value = result.exceptionOrNull()?.message

            _isOperationLoading.value = false
        }
    }

    fun deleteNotice(notice: NoticeData) {
        viewModelScope.launch {
            _isOperationLoading.value = true
            if (notice.pdfUrl.isNotEmpty()) {
                fileRepo.deletePdf(notice.pdfUrl)
            }
            val result = noticeRepo.deleteNotice(notice.id)
            if (result.isFailure) _error.value = result.exceptionOrNull()?.message
            _isOperationLoading.value = false
        }
    }
}

// ============================================================================================
// LAYER 4: UI (Stateless Composables)
// ============================================================================================

@Composable
fun ManageNotice(viewModel: NoticeViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedNotice by remember { mutableStateOf<NoticeData?>(null) }
    var noticeToDelete by remember { mutableStateOf<NoticeData?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(Color(0xFF667eea), Color(0xFF764ba2))))
    ) {
        Scaffold(
            topBar = {
                NoticeTopBar {
                    selectedNotice = null
                    showAddDialog = true
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(modifier = Modifier.padding(paddingValues).fillMaxSize().padding(16.dp)) {

                NoticeSearchFilter(
                    searchQuery = state.searchQuery,
                    onSearchChange = viewModel::onSearchChange,
                    selectedCategory = state.selectedCategory,
                    onCategoryChange = viewModel::onCategoryChange
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (state.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color.White) }
                } else if (state.noticeList.isEmpty()) {
                    EmptyNoticeView()
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.noticeList, key = { notice -> notice.id }) { notice ->
                            NoticeCard(
                                notice = notice,
                                onEdit = { selectedNotice = notice; showAddDialog = true },
                                onDelete = { noticeToDelete = notice }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditNoticeDialog(
            notice = selectedNotice,
            isLoading = state.isOperationLoading,
            onDismiss = { showAddDialog = false; selectedNotice = null },
            onSave = { data, uri ->
                viewModel.saveNotice(data, uri, context) {
                    showAddDialog = false
                    selectedNotice = null
                }
            }
        )
    }

    noticeToDelete?.let { notice ->
        AlertDialog(
            onDismissRequest = { if (!state.isOperationLoading) noticeToDelete = null },
            title = { Text("Delete Notice?") },
            text = { Text("Are you sure you want to delete \"${notice.title}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteNotice(notice)
                        noticeToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    enabled = !state.isOperationLoading
                ) {
                    if (state.isOperationLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp)) else Text("Delete")
                }
            },
            dismissButton = { TextButton(onClick = { noticeToDelete = null }, enabled = !state.isOperationLoading) { Text("Cancel") } },
            containerColor = Color.White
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

@Composable
fun NoticeTopBar(onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(8.dp),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
    ) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, null, tint = Color(0xFF667eea), modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Manage Notices", color = Color(0xFF1F2937), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            FloatingActionButton(onClick = onAddClick, modifier = Modifier.size(48.dp), containerColor = Color(0xFF667eea)) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }
    }
}

@Composable
fun NoticeSearchFilter(searchQuery: String, onSearchChange: (String) -> Unit, selectedCategory: String, onCategoryChange: (String) -> Unit) {
    val categories = listOf("All", "Academic", "Examination", "Events", "General", "Urgent", "Placement")
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Search Bar using consistent colors
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Search Notices") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF667eea)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = getNoticeTextFieldColors() // <--- APPLIED CONSTANT COLORS
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Category", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF374151))
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategoryChange(category) },
                        label = { Text(category, color = if(isSelected) Color.White else Color(0xFF1F2937)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF667eea),
                            containerColor = Color(0xFFF3F4F6)
                        ),
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = isSelected, borderColor = Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
fun NoticeCard(notice: NoticeData, onEdit: () -> Unit, onDelete: () -> Unit) {
    val dateStr = remember(notice.publishDate) {
        try {
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(notice.publishDate.toLong()))
        } catch (e: Exception) { notice.publishDate }
    }

    Card(modifier = Modifier.fillMaxWidth().clickable { onEdit() }, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    // Priority Chip
                    Box(
                        modifier = Modifier
                            .background(
                                when (notice.priority) {
                                    "High" -> Color(0xFFEF4444).copy(0.1f)
                                    "Medium" -> Color(0xFFF59E0B).copy(0.1f)
                                    else -> Color(0xFF10B981).copy(0.1f)
                                }, RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(notice.priority, fontSize = 10.sp, color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(notice.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(notice.category, fontSize = 12.sp, color = Color(0xFF667eea), fontWeight = FontWeight.Medium)
                }
                Column {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, tint = Color(0xFF10B981)) }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = Color(0xFFEF4444)) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(notice.description, fontSize = 14.sp, color = Color(0xFF6B7280), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(dateStr, fontSize = 12.sp, color = Color(0xFF6B7280))
                if (notice.pdfUrl.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(16.dp), tint = Color(0xFFDC2626))
                        Text(" PDF", fontSize = 12.sp, color = Color(0xFFDC2626))
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyNoticeView() {
    Card(modifier = Modifier.fillMaxWidth().padding(32.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.NotificationsNone, null, modifier = Modifier.size(64.dp), tint = Color(0xFF9CA3AF))
            Spacer(modifier = Modifier.height(16.dp))
            Text("No Notices Found", fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditNoticeDialog(notice: NoticeData?, isLoading: Boolean, onDismiss: () -> Unit, onSave: (NoticeData, Uri?) -> Unit) {
    var title by remember { mutableStateOf(notice?.title ?: "") }
    var description by remember { mutableStateOf(notice?.description ?: "") }
    var category by remember { mutableStateOf(notice?.category ?: "") }
    var priority by remember { mutableStateOf(notice?.priority ?: "Normal") }
    var publishedBy by remember { mutableStateOf(notice?.publishedBy ?: "") }
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { selectedPdfUri = it }
    val categories = listOf("Academic", "Examination", "Events", "General", "Urgent", "Placement")
    val priorities = listOf("Low", "Normal", "Medium", "High")

    // Use Constant Colors
    val textFieldColors = getNoticeTextFieldColors()

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            LazyColumn(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { Text(if (notice == null) "Add Notice" else "Edit Notice", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937)) }

                item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors) }
                item { OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), maxLines = 4, colors = textFieldColors) }

                item {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(value = category, onValueChange = {}, readOnly = true, label = { Text("Category") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = textFieldColors)
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(Color.White)) {
                            categories.forEach { cat -> DropdownMenuItem(text = { Text(cat, color = Color.Black) }, onClick = { category = cat; expanded = false }) }
                        }
                    }
                }

                item {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(value = priority, onValueChange = {}, readOnly = true, label = { Text("Priority") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = textFieldColors)
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(Color.White)) {
                            priorities.forEach { pri -> DropdownMenuItem(text = { Text(pri, color = Color.Black) }, onClick = { priority = pri; expanded = false }) }
                        }
                    }
                }

                item { OutlinedTextField(value = publishedBy, onValueChange = { publishedBy = it }, label = { Text("Published By") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors) }

                item {
                    OutlinedButton(onClick = { if(!isLoading) launcher.launch("application/pdf") }, modifier = Modifier.fillMaxWidth(), enabled = !isLoading) {
                        Icon(Icons.Default.PictureAsPdf, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (selectedPdfUri != null) "New PDF Selected" else if(notice?.pdfUrl?.isNotEmpty() == true) "PDF Attached (Click to change)" else "Attach PDF (Optional)")
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), enabled = !isLoading) { Text("Cancel", color = Color.Gray) }
                        Button(
                            onClick = {
                                if (title.isNotBlank() && description.isNotBlank() && category.isNotBlank()) {
                                    val baseNotice = notice?.copy(title = title, description = description, category = category, priority = priority, publishedBy = publishedBy)
                                        ?: NoticeData(title = title, description = description, category = category, priority = priority, publishedBy = publishedBy, publishDate = System.currentTimeMillis().toString())
                                    onSave(baseNotice, selectedPdfUri)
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