/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-12
 */
package com.example.gecbadminapp.presentation.admin.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.navigation.AdminSection
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AccentViolet
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.theme.TextFaint
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun AdminDashboardScreen(
    uiState: AdminDashboardUiState,
    onLogoutClick: () -> Unit,
    onLogoutConfirm: () -> Unit,
    onLogoutDismiss: () -> Unit,
    onSectionClick: (AdminSection) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.Screen)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AdminHeader(
                adminName = uiState.adminName,
                onLogoutClick = onLogoutClick
            )

            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 24.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item { DashboardOverviewCard() }

                    item {
                        QuickActionsSection(
                            onUploadClick = { onSectionClick(AdminSection.BANNERS) },
                            onEditClick = { onSectionClick(AdminSection.FACULTY) },
                            onUpdateClick = { onSectionClick(AdminSection.NOTICES) },
                            onEventClick = { onSectionClick(AdminSection.EVENTS) }
                        )
                    }

                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, null, tint = AccentGreen, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Management Options", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextStrong)
                        }
                    }

                    items(uiState.menuItems, key = { it.id }) { item ->
                        EnhancedAdminOptionCard(
                            item = item,
                            onClick = { onSectionClick(item.section) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = onLogoutConfirm,
            onDismiss = onLogoutDismiss
        )
    }
}

@Composable
private fun AdminHeader(adminName: String, onLogoutClick: () -> Unit) {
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
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = AccentRed.copy(0.9f)),
                    modifier = Modifier.size(50.dp).clickable { onLogoutClick() }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Logout", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Box(modifier = Modifier.size(60.dp).padding(8.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.AdminPanelSettings, "Admin", modifier = Modifier.size(32.dp), tint = BrandIndigo)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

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
private fun DashboardOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
                Icon(Icons.Default.Dashboard, null, tint = BrandIndigo, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Dashboard Overview", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextStrong)
            }
            Text(
                "Welcome to the control center. Use the quick actions below or select a category to manage content.",
                fontSize = 14.sp, color = TextMuted, lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun QuickActionsSection(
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
            Text("Quick Actions", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextStrong, modifier = Modifier.padding(bottom = 16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                QuickActionButton(Icons.Default.Upload, "Upload", AccentGreen, onUploadClick)
                QuickActionButton(Icons.Default.Edit, "Faculty", AccentBlue, onEditClick)
                QuickActionButton(Icons.Default.Refresh, "Notice", AccentAmber, onUpdateClick)
                QuickActionButton(Icons.AutoMirrored.Filled.EventNote, "Events", AccentViolet, onEventClick)
            }
        }
    }
}

@Composable
private fun QuickActionButton(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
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
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextMuted)
    }
}

@Composable
private fun EnhancedAdminOptionCard(item: AdminMenuItem, onClick: () -> Unit) {
    val visual = AdminSectionVisuals.of(item.section)

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(50.dp).background(visual.color.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(visual.icon, null, tint = visual.color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextStrong)
                Text(item.description, fontSize = 12.sp, color = TextMuted, maxLines = 1)
            }
            Icon(Icons.Default.ChevronRight, null, tint = TextFaint)
        }
    }
}

@Composable
private fun LogoutConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = AccentRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout?", fontWeight = FontWeight.Bold)
            }
        },
        text = { Text("Are you sure you want to logout from the admin panel?", color = Color.Gray) },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = AccentRed)) {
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
