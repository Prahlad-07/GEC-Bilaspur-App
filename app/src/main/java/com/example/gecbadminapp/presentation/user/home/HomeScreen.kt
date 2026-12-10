/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-24
 */
package com.example.gecbadminapp.presentation.user.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong
import com.example.gecbadminapp.presentation.user.home.components.BannerCarousel
import com.example.gecbadminapp.presentation.user.home.components.HomeHeader
import com.example.gecbadminapp.presentation.user.home.components.QuickLinksGrid
import com.example.gecbadminapp.presentation.user.home.components.ShimmerBanner
import com.example.gecbadminapp.presentation.user.home.components.StatsGrid

@Composable
internal fun HomeScreen(uiState: HomeUiState) {
    val dimens = rememberHomeDimens()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.Screen)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                HomeHeader(dimens)
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.paddingSmall),
                    shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.paddingMedium)
                    ) {
                        if (uiState.isLoading) {
                            ShimmerBanner(dimens)
                        } else {
                            BannerCarousel(uiState.banners, dimens)
                        }

                        Spacer(modifier = Modifier.height(dimens.paddingLarge))

                        HomeSectionTitle("Overview", Icons.Default.Analytics, dimens)
                        Spacer(modifier = Modifier.height(dimens.paddingSmall))
                        StatsGrid(uiState.stats, dimens)

                        Spacer(modifier = Modifier.height(dimens.paddingLarge))

                        AboutSection(dimens)

                        Spacer(modifier = Modifier.height(dimens.paddingLarge))

                        HomeSectionTitle("Quick Access", Icons.Default.Link, dimens)
                        Spacer(modifier = Modifier.height(dimens.paddingSmall))
                        QuickLinksGrid(dimens)

                        Spacer(modifier = Modifier.height(dimens.paddingLarge))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSectionTitle(title: String, icon: ImageVector, dimens: HomeDimens) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BrandIndigo,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = (dimens.titleSize * 0.7f).sp,
            fontWeight = FontWeight.Bold,
            color = TextStrong
        )
    }
}

@Composable
private fun AboutSection(dimens: HomeDimens) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(dimens.paddingMedium)) {
            HomeSectionTitle("About GECB", Icons.Default.Info, dimens)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Government Engineering College Bilaspur is a leading technical institute in Chhattisgarh, offering quality engineering education with modern infrastructure and experienced faculty, focused on creating skilled and responsible engineers.",
                fontSize = dimens.bodySize.sp,
                color = TextMuted,
                textAlign = TextAlign.Justify,
                lineHeight = 20.sp
            )
        }
    }
}
