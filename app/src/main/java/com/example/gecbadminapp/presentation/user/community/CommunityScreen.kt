/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-29
 */
package com.example.gecbadminapp.presentation.user.community

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.common.components.ErrorState
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.theme.TextStrong
import com.example.gecbadminapp.presentation.user.community.components.CategoryFilterSection
import com.example.gecbadminapp.presentation.user.community.components.CommunityCard
import com.example.gecbadminapp.presentation.user.community.components.CommunityHeader
import com.example.gecbadminapp.presentation.user.community.components.JoinCommunityCTA
import com.example.gecbadminapp.presentation.user.community.components.PageTitleSection
import com.example.gecbadminapp.presentation.user.community.components.StatsSection

@Composable
internal fun CommunityScreen(
    uiState: CommunityUiState,
    onToggleStats: () -> Unit,
    onCategorySelect: (String) -> Unit,
    onCommunityClick: (String) -> Unit,
    onRetry: () -> Unit
) {
    val categories = remember {
        listOf(CommunityUiState.CATEGORY_ALL, "Service", "Sports", "Arts", "Technology", "Career")
    }

    Box(modifier = Modifier.fillMaxSize().background(AppGradients.Screen)) {
        Column(modifier = Modifier.fillMaxSize()) {
            CommunityHeader()

            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandIndigo)
                    }
                } else if (uiState.hasError) {
                    ErrorState(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item(key = "header") {
                            PageTitleSection(uiState.showStats, onToggleStats)
                        }

                        if (uiState.showStats) {
                            item(key = "stats") {
                                StatsSection(uiState.stats)
                            }
                        }

                        item(key = "categories") {
                            CategoryFilterSection(
                                categories = categories,
                                selectedCategory = uiState.selectedCategory,
                                onSelect = onCategorySelect
                            )
                        }

                        item(key = "list_title") {
                            Text(
                                text = "All Communities",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextStrong,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        val chunkedItems = uiState.filteredCommunities.chunked(2)

                        items(chunkedItems, key = { row -> row.first().id }) { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                for (community in rowItems) {
                                    CommunityCard(
                                        community = community,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onCommunityClick(community.id) }
                                    )
                                }
                                if (rowItems.size < 2) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        item(key = "cta") {
                            JoinCommunityCTA()
                        }

                        item { Spacer(modifier = Modifier.height(60.dp)) }
                    }
                }
            }
        }
    }
}
