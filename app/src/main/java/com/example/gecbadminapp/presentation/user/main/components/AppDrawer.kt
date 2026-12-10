/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-12
 */
package com.example.gecbadminapp.presentation.user.main.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.R
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.TextStrong
import com.example.gecbadminapp.presentation.user.main.DrawerItem
import com.example.gecbadminapp.presentation.user.main.DrawerItemType

private val signOutItem = DrawerItem("Sign Out", R.drawable.logout, DrawerItemType.Action)

@Composable
internal fun AppDrawer(
    firstName: String?,
    items: List<DrawerItem>,
    onItemClick: (DrawerItem) -> Unit,
    onSignOutClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        drawerContentColor = TextStrong,
        modifier = Modifier.width(300.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(AppGradients.ScreenTwoTone)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Card(shape = CircleShape, colors = CardDefaults.cardColors(Color.White)) {
                    Image(painterResource(R.drawable.logo), null, modifier = Modifier.size(60.dp).padding(8.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("GECB Portal", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (firstName != null) "Welcome $firstName" else "Welcome User",
                    color = Color.White.copy(0.8f),
                    fontSize = 14.sp
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Menu", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))

            items.forEach { item ->
                DrawerItemView(item) { onItemClick(item) }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.LightGray.copy(0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            DrawerItemView(signOutItem, color = AccentRed) {
                onSignOutClick()
            }
        }
    }
}

@Composable
private fun DrawerItemView(item: DrawerItem, color: Color = TextStrong, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(item.iconRes), null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = color)
    }
}
