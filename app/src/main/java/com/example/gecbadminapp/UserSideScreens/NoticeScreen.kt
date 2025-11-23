package com.example.gecbadminapp.UserSideScreens

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ============================================================================================
// LAYER 1: DOMAIN & DATA
// ============================================================================================

data class NoticeData(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "General",
    val priority: String = "Normal",
    val pdfUrl: String = "",
    val publishDate: String = "",
    val publishedBy: String = "",
    val department: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// Colors & Theme Constants
object NoticeTheme {
    val Primary = Color(0xFF667eea)
    val Secondary = Color(0xFF764ba2)
    val Surface = Color(0xFFFAFBFC)
    val TextPrimary = Color(0xFF1F2937)
    val TextSecondary = Color(0xFF6B7280)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFEF4444)
    val Success = Color(0xFF10B981)
}

// Static Data
object NoticeConfig {
    val categories = listOf("All", "Academic", "Examination", "Events", "General", "Urgent", "Placement", "Library", "Sports")

    fun getCategoryIcon(category: String): ImageVector = when (category) {
        "Academic" -> Icons.Outlined.School
        "Examination" -> Icons.Outlined.Quiz
        "Events" -> Icons.Outlined.Event
        "Urgent" -> Icons.Outlined.PriorityHigh
        "Placement" -> Icons.Outlined.Work
        else -> Icons.Outlined.Info
    }

    fun getCategoryColor(category: String): Color = when (category) {
        "Academic" -> Color(0xFF3B82F6)
        "Urgent" -> Color(0xFFEF4444)
        "Placement" -> Color(0xFFF59E0B)
        "Events" -> Color(0xFF10B981)
        else -> NoticeTheme.Primary
    }
}

// ============================================================================================
// LAYER 2: REPOSITORY (Data Source)
// ============================================================================================

class NoticeRepository {
    private val db = FirebaseFirestore.getInstance().collection("notices")

    // Real-time stream
    fun getNoticesStream(): Flow<List<NoticeData>> = callbackFlow {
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

                // Filter active notices here to reduce processing downstream
                trySend(notices.filter { it.isActive })
            }
        awaitClose { listener.remove() }
    }
}

// ============================================================================================
// LAYER 3: VIEWMODEL (Business Logic)
// ============================================================================================

data class NoticeUiState(
    val isLoading: Boolean = true,
    val notices: List<NoticeData> = emptyList(), // Filtered list
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val selectedNotice: NoticeData? = null,
    val showSearchBar: Boolean = false
)

class NoticeViewModel(
    private val repository: NoticeRepository = NoticeRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _selectedNotice = MutableStateFlow<NoticeData?>(null)
    private val _showSearchBar = MutableStateFlow(false)

    // Combined Flow: Filtering happens on IO dispatcher automatically
    val uiState: StateFlow<NoticeUiState> = combine(
        repository.getNoticesStream(),
        _searchQuery,
        _selectedCategory,
        _selectedNotice,
        _showSearchBar
    ) { notices, query, category, selected, showSearch ->
        val filtered = notices.filter { notice ->
            val matchesSearch = query.isEmpty() ||
                    notice.title.contains(query, true) ||
                    notice.description.contains(query, true) ||
                    notice.category.contains(query, true)

            val matchesCategory = category == "All" || notice.category == category

            matchesSearch && matchesCategory
        }

        NoticeUiState(
            isLoading = false,
            notices = filtered,
            searchQuery = query,
            selectedCategory = category,
            selectedNotice = selected,
            showSearchBar = showSearch
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoticeUiState())

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }
    fun onCategorySelect(category: String) { _selectedCategory.value = category }
    fun onNoticeSelect(notice: NoticeData?) { _selectedNotice.value = notice }
    fun toggleSearchBar() {
        _showSearchBar.value = !_showSearchBar.value
        if (!_showSearchBar.value) _searchQuery.value = "" // Clear search when closing
    }
}

// ============================================================================================
// LAYER 4: UI (Stateless Composables)
// ============================================================================================

@Composable
fun NoticeScreen(viewModel: NoticeViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(NoticeTheme.Surface)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            NoticeHeader(
                count = state.notices.size,
                showSearch = state.showSearchBar,
                searchQuery = state.searchQuery,
                onToggleSearch = viewModel::toggleSearchBar,
                onSearchChange = viewModel::onSearchQueryChange
            )

            // Filters
            AnimatedVisibility(visible = !state.showSearchBar) {
                CategoryFilterRow(
                    categories = NoticeConfig.categories,
                    selected = state.selectedCategory,
                    onSelect = viewModel::onCategorySelect
                )
            }

            // List
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NoticeTheme.Primary)
                }
            } else if (state.notices.isEmpty()) {
                EmptyNoticeState()
            } else {
                NoticeList(
                    notices = state.notices,
                    onNoticeClick = viewModel::onNoticeSelect
                )
            }
        }
    }

    // Detail Dialog
    state.selectedNotice?.let { notice ->
        NoticeDetailDialog(
            notice = notice,
            onDismiss = { viewModel.onNoticeSelect(null) },
            context = context
        )
    }
}

// -------------------- COMPONENT BREAKDOWN --------------------

@Composable
fun NoticeHeader(
    count: Int,
    showSearch: Boolean,
    searchQuery: String,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(NoticeTheme.Primary, NoticeTheme.Secondary)))
                .padding(20.dp)
        ) {
            if (showSearch) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search notices...", color = Color.White.copy(0.7f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(0.5f),
                            cursorColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onToggleSearch) {
                        Icon(Icons.Default.Close, null, tint = Color.White)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Notice Board", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("$count Active Notices", fontSize = 14.sp, color = Color.White.copy(0.8f))
                    }
                    IconButton(onClick = onToggleSearch) {
                        Icon(Icons.Default.Search, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryFilterRow(categories: List<String>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { cat ->
            val isSelected = selected == cat
            val color = NoticeConfig.getCategoryColor(cat)

            FilterChip(
                selected = isSelected,
                onClick = { onSelect(cat) },
                label = { Text(cat) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = color,
                    selectedLabelColor = Color.White,
                    containerColor = Color.White,
                    labelColor = NoticeTheme.TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = isSelected, borderColor = Color.Transparent)
            )
        }
    }
}

@Composable
fun NoticeList(notices: List<NoticeData>, onNoticeClick: (NoticeData) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(notices, key = { it.id }) { notice ->
            NoticeCard(notice, onNoticeClick)
        }
    }
}

@Composable
fun NoticeCard(notice: NoticeData, onClick: (NoticeData) -> Unit) {
    val categoryColor = NoticeConfig.getCategoryColor(notice.category)

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick(notice) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(categoryColor, CircleShape))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(notice.category, fontSize = 12.sp, color = categoryColor, fontWeight = FontWeight.Bold)
                }
                if (notice.priority == "High" || notice.category == "Urgent") {
                    Icon(Icons.Outlined.PriorityHigh, null, tint = NoticeTheme.Error, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(notice.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NoticeTheme.TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(notice.description, fontSize = 14.sp, color = NoticeTheme.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(notice.publishDate, fontSize = 12.sp, color = Color.Gray)
                if (notice.pdfUrl.isNotEmpty()) {
                    Icon(Icons.Default.PictureAsPdf, null, tint = NoticeTheme.Error, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun EmptyNoticeState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.NotificationsOff, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Notices Found", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NoticeTheme.TextSecondary)
    }
}

@Composable
fun NoticeDetailDialog(notice: NoticeData, onDismiss: () -> Unit, context: Context) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.8f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(Color.White)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(NoticeTheme.Primary, NoticeTheme.Secondary)))
                        .padding(20.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notice.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("${notice.category} • ${notice.priority}", fontSize = 12.sp, color = Color.White.copy(0.8f))
                        }
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null, tint = Color.White) }
                    }
                }

                // Body
                Column(modifier = Modifier.padding(20.dp).weight(1f).verticalScroll(rememberScrollState())) {
                    Text("Description", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NoticeTheme.TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(notice.description, fontSize = 14.sp, color = NoticeTheme.TextSecondary, lineHeight = 20.sp)

                    Spacer(modifier = Modifier.height(24.dp))

                    DetailRow("Date", notice.publishDate)
                    DetailRow("Published By", notice.publishedBy)
                    if (notice.department.isNotEmpty()) DetailRow("Department", notice.department)
                }

                // Footer Actions
                if (notice.pdfUrl.isNotEmpty()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Button(
                            onClick = { PdfUtils.openPdfInBrowser(context, notice.pdfUrl) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = NoticeTheme.Primary)
                        ) {
                            Icon(Icons.Default.OpenInBrowser, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open PDF")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { PdfUtils.downloadPdf(context, notice.pdfUrl, notice.title) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Download") }
                            OutlinedButton(
                                onClick = { PdfUtils.sharePdf(context, notice.pdfUrl, notice.title) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Share") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text("$label: ", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = NoticeTheme.TextPrimary)
        Text(value, fontSize = 14.sp, color = NoticeTheme.TextSecondary)
    }
}

// Utility Object for PDF Actions
object PdfUtils {
    fun openPdfInBrowser(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
        }
    }

    fun downloadPdf(context: Context, url: String, title: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle("$title.pdf")
                .setDescription("Downloading notice...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "$title.pdf")

            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            Toast.makeText(context, "Download started...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Download failed", Toast.LENGTH_SHORT).show()
        }
    }

    fun sharePdf(context: Context, url: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Notice: $title")
            putExtra(Intent.EXTRA_TEXT, "$title\n\nLink: $url")
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }
}