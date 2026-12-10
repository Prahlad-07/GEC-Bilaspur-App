/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-26
 */
package com.example.gecbadminapp.presentation.user.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.R
import com.example.gecbadminapp.presentation.theme.AccentBrown
import com.example.gecbadminapp.presentation.theme.AccentGreenDark
import com.example.gecbadminapp.presentation.theme.AccentOrange
import com.example.gecbadminapp.presentation.theme.AccentSky
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextStrong

private enum class SettingType {
    HEADER,
    ITEM,
    DIVIDER
}

private data class SettingUiModel(
    val type: SettingType,
    val title: String = "",
    val subtitle: String? = null,
    @DrawableRes val icon: Int? = null,
    val vectorIcon: ImageVector? = null,
    val iconColor: Color = Color.Gray,
    val onClick: () -> Unit = {}
)

@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    onNavigateBack: () -> Unit,
    onNavigateToDeveloper: () -> Unit,
    onFeedbackClick: () -> Unit
) {
    val settingsList = remember(uiState, onNavigateToDeveloper, onFeedbackClick) {
        buildSettingsList(uiState, onNavigateToDeveloper, onFeedbackClick)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.SettingsBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SettingsTopBar(onNavigateBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item { ProfileHeader(uiState.profileName) }

                items(settingsList) { item ->
                    when (item.type) {
                        SettingType.HEADER -> SettingsSectionHeader(item.title)
                        SettingType.ITEM -> SettingsItemRow(item)
                        SettingType.DIVIDER -> HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                            thickness = 0.5.dp,
                            color = Color.LightGray
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(30.dp)) }
            }
        }
    }
}

private fun buildSettingsList(
    uiState: SettingsUiState,
    onNavigateToDeveloper: () -> Unit,
    onFeedbackClick: () -> Unit
): List<SettingUiModel> = listOf(
    SettingUiModel(SettingType.HEADER, title = "Account"),
    SettingUiModel(
        type = SettingType.ITEM,
        title = "Email Address",
        subtitle = uiState.email,
        icon = R.drawable.mail,
        iconColor = AccentGreenDark
    ),
    SettingUiModel(type = SettingType.DIVIDER),
    SettingUiModel(
        type = SettingType.ITEM,
        title = "Account Type",
        subtitle = "Student / Faculty Access",
        icon = R.drawable.target,
        iconColor = AccentBrown
    ),
    SettingUiModel(SettingType.HEADER, title = "Application"),
    SettingUiModel(
        type = SettingType.ITEM,
        title = "About Developer",
        subtitle = "Meet the creator behind the app",
        vectorIcon = Icons.Default.Code,
        iconColor = BrandIndigo,
        onClick = onNavigateToDeveloper
    ),
    SettingUiModel(type = SettingType.DIVIDER),
    SettingUiModel(
        type = SettingType.ITEM,
        title = "Send Feedback",
        subtitle = "Help us improve the app",
        icon = R.drawable.notice,
        iconColor = AccentOrange,
        onClick = onFeedbackClick
    ),
    SettingUiModel(type = SettingType.DIVIDER),
    SettingUiModel(
        type = SettingType.ITEM,
        title = "App Version",
        subtitle = uiState.versionText,
        vectorIcon = Icons.Default.Info,
        iconColor = AccentSky
    )
)

@Composable
private fun SettingsTopBar(onBack: () -> Unit) {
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextStrong)
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextStrong)
    }
}

@Composable
private fun ProfileHeader(profileName: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(AppGradients.BrandHorizontal)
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
                            tint = BrandIndigo
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(profileName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Manage your preferences", fontSize = 14.sp, color = Color.White.copy(0.8f))
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = BrandIndigo,
        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsItemRow(item: SettingUiModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = item.onClick,
                indication = ripple(bounded = true),
                interactionSource = remember { MutableInteractionSource() }
            )
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(item.iconColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (item.icon != null) {
                Icon(
                    painter = painterResource(id = item.icon),
                    contentDescription = null,
                    tint = item.iconColor,
                    modifier = Modifier.size(20.dp)
                )
            } else if (item.vectorIcon != null) {
                Icon(
                    imageVector = item.vectorIcon,
                    contentDescription = null,
                    tint = item.iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextStrong)
            if (item.subtitle != null) {
                Text(text = item.subtitle, fontSize = 13.sp, color = Color.Gray)
            }
        }

        Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
    }
}
