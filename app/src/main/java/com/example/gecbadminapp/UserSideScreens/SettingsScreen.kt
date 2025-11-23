package com.example.gecbadminapp.UserSideScreens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gecbadminapp.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// ============================================================================================
// LAYER 1: DOMAIN & MODEL
// ============================================================================================

enum class SettingType {
    Header, Item, Divider
}

data class SettingUIModel(
    val type: SettingType,
    val title: String = "",
    val subtitle: String? = null,
    val icon: Int? = null, // Resource ID
    val vectorIcon: ImageVector? = null, // Vector alternative
    val iconColor: Color = Color.Gray,
    val onClick: () -> Unit = {}
)

// ============================================================================================
// LAYER 2: PRESENTATION (ViewModel)
// ============================================================================================

class SettingsViewModel : ViewModel() {
    private val _settingsList = MutableStateFlow<List<SettingUIModel>>(emptyList())
    val settingsList = _settingsList.asStateFlow()

    private val auth = FirebaseAuth.getInstance()

    fun loadSettings(context: android.content.Context, onNavigateToDev: () -> Unit) {
        val email = auth.currentUser?.email ?: "Guest User"

        val list = listOf(
            // --- ACCOUNT SECTION ---
            SettingUIModel(SettingType.Header, title = "Account"),
            SettingUIModel(
                type = SettingType.Item,
                title = "Email Address",
                subtitle = email,
                icon = R.drawable.mail,
                iconColor = Color(0xFF059669),
                onClick = {} // No action
            ),
            SettingUIModel(type = SettingType.Divider),
            SettingUIModel(
                type = SettingType.Item,
                title = "Account Type",
                subtitle = "Student / Faculty Access",
                icon = R.drawable.target,
                iconColor = Color(0xFF7C2D12)
            ),

            // --- APP INFO SECTION ---
            SettingUIModel(SettingType.Header, title = "Application"),
            SettingUIModel(
                type = SettingType.Item,
                title = "About Developer",
                subtitle = "Meet the creator behind the app",
                vectorIcon = Icons.Default.Code, // Using Vector for this one
                iconColor = Color(0xFF667eea),
                onClick = onNavigateToDev
            ),
            SettingUIModel(type = SettingType.Divider),
            SettingUIModel(
                type = SettingType.Item,
                title = "Send Feedback",
                subtitle = "Help us improve the app",
                icon = R.drawable.notice,
                iconColor = Color(0xFFEA580C),
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:prahlady444@gmail.com?subject=Feedback for GECB App"))
                    context.startActivity(intent)
                }
            ),
            SettingUIModel(type = SettingType.Divider),
            SettingUIModel(
                type = SettingType.Item,
                title = "App Version",
                subtitle = "v1.0.0 (Stable)",
                vectorIcon = Icons.Default.Info,
                iconColor = Color(0xFF0284C7)
            )
        )
        _settingsList.value = list
    }
}

// ============================================================================================
// LAYER 3: UI (Stateless)
// ============================================================================================

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDeveloper: () -> Unit, // New Callback
    viewModel: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val settingsList by viewModel.settingsList.collectAsState()

    // Load settings once
    LaunchedEffect(Unit) {
        viewModel.loadSettings(context, onNavigateToDeveloper)
    }

    val bgBrush = remember {
        Brush.verticalGradient(colors = listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Custom Top Bar
            SettingsTopBar(onNavigateBack)

            // Scalable Lazy List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Profile Header Card
                item { ProfileHeader() }

                // Dynamic List Items
                items(settingsList) { item ->
                    when (item.type) {
                        SettingType.Header -> SettingsSectionHeader(item.title)
                        SettingType.Item -> SettingsItemRow(item)
                        SettingType.Divider -> HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                            thickness = 0.5.dp,
                            color = Color.LightGray
                        )
                    }
                }

                // Footer Spacing
                item { Spacer(modifier = Modifier.height(30.dp)) }
            }
        }
    }
}

// --- COMPONENTS ---

@Composable
fun SettingsTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier.size(44.dp).clickable { onBack() }
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF1F2937))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
    }
}

@Composable
fun ProfileHeader() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(Color(0xFF667eea), Color(0xFF764ba2))))
                .padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.size(70.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.person),
                            contentDescription = null,
                            modifier = Modifier.size(35.dp),
                            tint = Color(0xFF667eea)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("GECB User", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Manage your preferences", fontSize = 14.sp, color = Color.White.copy(0.8f))
                }
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF667eea),
        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp)
    )
}

@Composable
fun SettingsItemRow(item: SettingUIModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = item.onClick,
                indication = ripple(bounded = true), // Using new Ripple API
                interactionSource = remember { MutableInteractionSource() }
            )
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon Box
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(item.iconColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (item.icon != null) {
                Icon(painter = painterResource(id = item.icon), contentDescription = null, tint = item.iconColor, modifier = Modifier.size(20.dp))
            } else if (item.vectorIcon != null) {
                Icon(imageVector = item.vectorIcon, contentDescription = null, tint = item.iconColor, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1F2937))
            if (item.subtitle != null) {
                Text(text = item.subtitle, fontSize = 13.sp, color = Color.Gray)
            }
        }

        // Show arrow if it's clickable logic (simple heuristic)
        Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
    }
}