package com.example.gecbadminapp.AdminSideScreens.Screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// ============================================================================================
// LAYER 1: DOMAIN & MODEL (Data Definitions)
// ============================================================================================

data class AdminItemModel(
    val id: String,
    val title: String,
    val route: String,
    val icon: ImageVector,
    val color: Color,
    val description: String
)

// Helper for Session Management (Keeps SharedPreferences out of UI code)
class AdminSessionManager(private val context: Context) {
    fun logout() {
        val sharedPreferences = context.getSharedPreferences("admin_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().apply {
            putBoolean("is_admin_logged_in", false)
            remove("admin_email")
            apply()
        }
    }
}

// ============================================================================================
// LAYER 2: PRESENTATION (ViewModel - State & Logic)
// ============================================================================================

// Single Source of Truth for UI State
data class AdminDashboardUiState(
    val adminName: String = "Admin",
    val showLogoutDialog: Boolean = false,
    val menuItems: List<AdminItemModel> = emptyList()
)

// All User Actions
sealed class AdminDashboardEvent {
    data object LogoutClicked : AdminDashboardEvent()
    data object LogoutConfirmed : AdminDashboardEvent()
    data object LogoutCancelled : AdminDashboardEvent()
    data class MenuItemClicked(val route: String) : AdminDashboardEvent()
}

// Side Effects (One-time actions like Navigation)
sealed class AdminEffect {
    data object NavigateToLogin : AdminEffect()
    data class NavigateToScreen(val route: String) : AdminEffect()
}

class AdminDashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState = _uiState.asStateFlow()

    // Channel/Flow for one-time events (Navigation)
    private val _effect = MutableStateFlow<AdminEffect?>(null)
    val effect = _effect.asStateFlow()

    init {
        loadMenuItems()
    }

    private fun loadMenuItems() {
        val items = listOf(
            AdminItemModel("1", "Manage Banner", Routes.ManageBanner.route, Icons.Default.Photo, Color(0xFF10B981), "Upload and manage college banners"),
            AdminItemModel("2", "Manage Timetable", Routes.ManageTimetable.route, Icons.Default.PhotoLibrary, Color(0xFF3B82F6), "Organize college timetable"),
            AdminItemModel("3", "Manage Faculty", Routes.ManageFaculty.route, Icons.Default.Group, Color(0xFFF59E0B), "Add and update faculty information"),
            AdminItemModel("4", "Manage Notices", Routes.manageNotice.route, Icons.Default.AddCircle, Color(0xFF8B5CF6), "Update college details and information"),
            AdminItemModel("5", "Manage Events", Routes.ManageEvents.route, Icons.Default.Event, Color(0xFFEF4444), "Create and manage college events")
        )
        _uiState.update { it.copy(menuItems = items) }
    }

    fun onEvent(event: AdminDashboardEvent) {
        when (event) {
            AdminDashboardEvent.LogoutClicked -> _uiState.update { it.copy(showLogoutDialog = true) }
            AdminDashboardEvent.LogoutCancelled -> _uiState.update { it.copy(showLogoutDialog = false) }
            AdminDashboardEvent.LogoutConfirmed -> {
                _uiState.update { it.copy(showLogoutDialog = false) }
                _effect.value = AdminEffect.NavigateToLogin
            }
            is AdminDashboardEvent.MenuItemClicked -> {
                _effect.value = AdminEffect.NavigateToScreen(event.route)
            }
        }
    }

    fun consumeEffect() {
        _effect.value = null
    }
}

// ============================================================================================
// LAYER 3: UI (Stateless Composables)
// ============================================================================================

@Composable
fun AdminDashBoard(
    navController: NavController,
    viewModel: AdminDashboardViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val effect by viewModel.effect.collectAsState()
    val context = LocalContext.current
    val sessionManager = remember { AdminSessionManager(context) }

    // Handle Back Press
    BackHandler {
        navController.navigate(Routes.Login.route) {
            popUpTo(Routes.AdminDashBoard.route) { inclusive = true }
        }
    }

    // Handle Side Effects (Navigation/Logout)
    LaunchedEffect(effect) {
        when (val currentEffect = effect) {
            is AdminEffect.NavigateToLogin -> {
                sessionManager.logout()
                navController.navigate(Routes.Login.route) {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                }
                viewModel.consumeEffect()
            }
            is AdminEffect.NavigateToScreen -> {
                navController.navigate(currentEffect.route)
                viewModel.consumeEffect()
            }
            null -> {}
        }
    }

    // Main UI Container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF667eea), Color(0xFF764ba2), Color(0xFFF093FB))
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Header Section
            AdminHeader(
                adminName = state.adminName,
                onLogoutClick = { viewModel.onEvent(AdminDashboardEvent.LogoutClicked) }
            )

            // 2. Content Section (Draggable/Scrollable Sheet look)
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                elevation = CardDefaults.cardElevation(0.dp) // Flat to blend with background logic if needed
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 24.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Overview Card
                    item { DashboardOverviewCard() }

                    // Quick Actions
                    item {
                        QuickActionsSection(
                            onUploadClick = { viewModel.onEvent(AdminDashboardEvent.MenuItemClicked(Routes.ManageBanner.route)) },
                            onEditClick = { viewModel.onEvent(AdminDashboardEvent.MenuItemClicked(Routes.ManageFaculty.route)) },
                            onUpdateClick = { viewModel.onEvent(AdminDashboardEvent.MenuItemClicked(Routes.manageNotice.route)) },
                            onEventClick = { viewModel.onEvent(AdminDashboardEvent.MenuItemClicked(Routes.ManageEvents.route)) }
                        )
                    }

                    // Section Title
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, null, tint = Color(0xFF10B981), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Management Options", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                        }
                    }

                    // Dynamic Menu Items
                    items(state.menuItems, key = { it.id }) { item ->
                        EnhancedAdminOptionCard(
                            item = item,
                            onClick = { viewModel.onEvent(AdminDashboardEvent.MenuItemClicked(item.route)) }
                        )
                    }
                }
            }
        }
    }

    // Logout Dialog Overlay
    if (state.showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = { viewModel.onEvent(AdminDashboardEvent.LogoutConfirmed) },
            onDismiss = { viewModel.onEvent(AdminDashboardEvent.LogoutCancelled) }
        )
    }
}

// -------------------- SUB-COMPONENTS --------------------

@Composable
fun AdminHeader(adminName: String, onLogoutClick: () -> Unit) {
    Column(modifier = Modifier.padding(24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Welcome $adminName", fontSize = 16.sp, color = Color.White.copy(0.8f), fontWeight = FontWeight.Medium)
                Text("Admin Portal", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Logout Button
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444).copy(0.9f)),
                    modifier = Modifier.size(50.dp).clickable { onLogoutClick() }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Logout, "Logout", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                // Badge
                Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Box(modifier = Modifier.size(60.dp).padding(8.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.AdminPanelSettings, "Admin", modifier = Modifier.size(32.dp), tint = Color(0xFF667eea))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        // Info Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.15f))
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("GECB Management System", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f))) {
                    Text("Manage • Monitor • Maintain", fontSize = 12.sp, color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                }
            }
        }
    }
}

@Composable
fun DashboardOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
                Icon(Icons.Default.Dashboard, null, tint = Color(0xFF667eea), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Dashboard Overview", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
            }
            Text(
                "Welcome to the control center. Use the quick actions below or select a category to manage content.",
                fontSize = 14.sp, color = Color(0xFF6B7280), lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun QuickActionsSection(
    onUploadClick: () -> Unit,
    onEditClick: () -> Unit,
    onUpdateClick: () -> Unit,
    onEventClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Quick Actions", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), modifier = Modifier.padding(bottom = 16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                QuickActionButton(Icons.Default.Upload, "Upload", Color(0xFF10B981), onUploadClick)
                QuickActionButton(Icons.Default.Edit, "Faculty", Color(0xFF3B82F6), onEditClick)
                QuickActionButton(Icons.Default.Refresh, "Notice", Color(0xFFF59E0B), onUpdateClick)
                QuickActionButton(Icons.Default.EventNote, "Events", Color(0xFF8B5CF6), onEventClick)
            }
        }
    }
}

@Composable
fun QuickActionButton(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Card(
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF6B7280))
    }
}

@Composable
fun EnhancedAdminOptionCard(item: AdminItemModel, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(50.dp).background(item.color.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, null, tint = item.color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                Text(item.description, fontSize = 12.sp, color = Color(0xFF6B7280), maxLines = 1)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF9CA3AF))
        }
    }
}

@Composable
fun LogoutConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Logout, null, tint = Color(0xFFEF4444))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout?", fontWeight = FontWeight.Bold)
            }
        },
        text = { Text("Are you sure you want to logout from the admin panel?", color = Color.Gray) },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))) {
                Text("Logout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}