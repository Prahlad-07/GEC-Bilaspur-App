/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-08
 */
package com.example.gecbadminapp.presentation.user.community.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.TextSoft
import com.example.gecbadminapp.presentation.theme.TextStrong
import com.example.gecbadminapp.presentation.user.community.CommunityVisuals

private val BackArrowCoverScroll = 124.dp

@Composable
internal fun CommunityDetailScreen(
    uiState: CommunityDetailUiState,
    onNavigateBack: () -> Unit
) {
    val community = uiState.community

    if (community == null) {
        CommunityNotFound(onNavigateBack = onNavigateBack)
    } else {
        val visual = CommunityVisuals.forId(community.id)

        CommunityDetailLayout(
            title = community.detailTitle,
            description = community.about,
            themeColor = visual.color,
            icon = visual.icon,
            members = community.memberCount,
            location = community.location,
            events = community.events,
            onNavigateBack = onNavigateBack
        )
    }
}

@Composable
private fun CommunityDetailLayout(
    title: String,
    description: String,
    themeColor: Color,
    icon: ImageVector,
    members: String,
    location: String,
    events: List<String>,
    onNavigateBack: () -> Unit
) {
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val isBackArrowUncovered by remember(listState, density) {
        derivedStateOf {
            val coverScrollPx = with(density) { BackArrowCoverScroll.toPx() }
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < coverScrollPx
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(themeColor, themeColor.copy(alpha = 0.6f))
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(top = 200.dp, bottom = 24.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(Color.White, CircleShape)
                                .border(2.dp, themeColor.copy(alpha = 0.2f), CircleShape)
                                .align(Alignment.CenterHorizontally),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = themeColor,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = title,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextStrong,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Text(
                            text = "$members Members • $location",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text("About Us", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextStrong)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(description, fontSize = 14.sp, color = TextSoft, lineHeight = 20.sp)

                        Spacer(modifier = Modifier.height(24.dp))

                        Text("Upcoming Events", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextStrong)
                        Spacer(modifier = Modifier.height(12.dp))

                        events.forEach { event ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = themeColor.copy(alpha = 0.1f)),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Event, null, tint = themeColor, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(event, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextStrong)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {},
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Join Community", fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        if (isBackArrowUncovered) {
            BackButton(tint = Color.White, onClick = onNavigateBack)
        }
    }
}

@Composable
private fun CommunityNotFound(onNavigateBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        BackButton(tint = TextStrong, onClick = onNavigateBack)

        Text(
            text = "Community not found",
            fontSize = 16.sp,
            color = TextStrong,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun BackButton(tint: Color, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.padding(16.dp).padding(top = 24.dp)
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = tint)
    }
}
