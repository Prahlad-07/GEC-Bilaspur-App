/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-14
 */
package com.example.gecbadminapp.presentation.user.developer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConnectWithoutContact
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.DeveloperLink
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.user.developer.components.AnimatedSkillBar
import com.example.gecbadminapp.presentation.user.developer.components.ContactGrid
import com.example.gecbadminapp.presentation.user.developer.components.DeveloperHeader
import com.example.gecbadminapp.presentation.user.developer.components.GlassCard
import com.example.gecbadminapp.presentation.user.developer.components.SectionTitle
import com.example.gecbadminapp.presentation.user.developer.components.TechChip

@Composable
internal fun DeveloperScreen(
    uiState: DeveloperUiState,
    onNavigateBack: () -> Unit,
    onLinkClick: (DeveloperLink) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(AppGradients.Screen)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.1f), radius = 350f, center = Offset(x = size.width, y = 0f))
            drawCircle(Color.White.copy(alpha = 0.05f), radius = 250f, center = Offset(x = 0f, y = size.height))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            item {
                DeveloperHeader(
                    name = uiState.name,
                    role = uiState.role,
                    photoRes = DeveloperVisuals.photoRes,
                    onBack = onNavigateBack
                )
            }

            item {
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionTitle("About Me", Icons.Default.Person)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = uiState.bio,
                            color = Color.White.copy(0.95f),
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Justify
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            "Tech Stack:",
                            fontSize = 12.sp,
                            color = Color.White.copy(0.8f),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.techStack) { tech -> TechChip(tech) }
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionTitle("Expertise", Icons.Default.Stars)
                        Spacer(modifier = Modifier.height(16.dp))
                        uiState.skills.forEachIndexed { index, skill ->
                            AnimatedSkillBar(
                                skill,
                                color = DeveloperVisuals.skillColor(index),
                                delayMillis = index * 100
                            )
                            if (index < uiState.skills.lastIndex) Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionTitle("Get in Touch", Icons.Default.ConnectWithoutContact)
                        Spacer(modifier = Modifier.height(16.dp))
                        ContactGrid(links = uiState.links, onLinkClick = onLinkClick)
                    }
                }
            }

            item {
                Text(
                    text = "Made with ❤️ using Jetpack Compose",
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    textAlign = TextAlign.Center,
                    color = Color.White.copy(0.6f),
                    fontSize = 12.sp
                )
            }
        }
    }
}
