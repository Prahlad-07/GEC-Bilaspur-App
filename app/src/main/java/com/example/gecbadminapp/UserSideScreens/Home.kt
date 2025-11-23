package com.example.gecbadminapp.UserSideScreens

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.gecbadminapp.R
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class BannerItem(
    val id: String = "",
    val imageUrl: String,
    val publicId: String
)

data class CollegeStats(
    val icon: ImageVector,
    val count: String,
    val title: String,
    val color: Color
)

data class AppDimens(
    val isTablet: Boolean,
    val paddingSmall: Dp,
    val paddingMedium: Dp,
    val paddingLarge: Dp,
    val bannerHeight: Dp,
    val gridCells: Int,
    val titleSize: Int,
    val bodySize: Int
)

@Composable
fun rememberAppDimens(): AppDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp.dp
    val isTablet = width >= 600.dp

    return remember(width) {
        AppDimens(
            isTablet = isTablet,
            paddingSmall = if (isTablet) 12.dp else 8.dp,
            paddingMedium = if (isTablet) 24.dp else 16.dp,
            paddingLarge = if (isTablet) 32.dp else 24.dp,
            bannerHeight = if (isTablet) 280.dp else 200.dp,
            gridCells = if (width >= 840.dp) 4 else if (width >= 600.dp) 3 else 2,
            titleSize = if (isTablet) 26 else 22,
            bodySize = if (isTablet) 16 else 14
        )
    }
}

class HomeRepository {
    private val db = FirebaseFirestore.getInstance().collection("banners")

    suspend fun getBanners(): List<BannerItem> {
        return try {
            val snapshot = db.orderBy("timestamp").get().await()
            snapshot.documents.mapNotNull { doc ->
                val url = doc.getString("imageUrl")
                val publicId = doc.getString("publicId")
                if (url != null && publicId != null) {
                    BannerItem(doc.id, url, publicId)
                } else null
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val banners: List<BannerItem> = emptyList(),
    val stats: List<CollegeStats> = listOf(
        CollegeStats(Icons.Default.School, "100+", "Faculty", Color(0xFF10B981)),
        CollegeStats(Icons.Default.Group, "2000+", "Students", Color(0xFF3B82F6)),
        CollegeStats(Icons.Default.Business, "8", "Departments", Color(0xFFF59E0B)),
        CollegeStats(Icons.Default.EmojiEvents, "75+", "Years of Legacy", Color(0xFF8B5CF6))
    )
)

class HomeViewModel(private val repository: HomeRepository = HomeRepository()) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val banners = repository.getBanners()
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                banners = banners
            )
        }
    }
}

@Composable
fun Home(viewModel: HomeViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val dimens = rememberAppDimens()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF667eea),
                        Color(0xFF764ba2),
                        Color(0xFFF093FB)
                    )
                )
            )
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
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.paddingMedium)
                    ) {
                        if (state.isLoading) {
                            ShimmerBanner(dimens)
                        } else {
                            BannerCarousel(state.banners, dimens)
                        }

                        Spacer(modifier = Modifier.height(dimens.paddingLarge))

                        HomeSectionTitle("Overview", Icons.Default.Analytics, dimens)
                        Spacer(modifier = Modifier.height(dimens.paddingSmall))
                        StatsGrid(state.stats, dimens)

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
fun HomeHeader(dimens: AppDimens) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimens.paddingMedium)
            .padding(top = 16.dp, bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Welcome to",
                    fontSize = (dimens.titleSize * 0.6f).sp,
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "GECB Portal",
                    fontSize = dimens.titleSize.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Card(
                shape = CircleShape,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(60.dp)
                        .padding(8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(dimens.paddingMedium))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(0.16f))
                .padding(dimens.paddingMedium)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Government Engineering College Bilaspur",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    fontSize = (dimens.bodySize + 2).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "योगः कर्मसु कौशलम्",
                    color = Color.White.copy(0.9f),
                    fontWeight = FontWeight.Medium,
                    fontSize = dimens.bodySize.sp
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun BannerCarousel(banners: List<BannerItem>, dimens: AppDimens) {
    if (banners.isEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.bannerHeight),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Image, null, tint = Color.LightGray, modifier = Modifier.size(40.dp))
                    Text("No banners available", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        if (banners.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(3500)
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.bannerHeight)
        ) { page ->
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .shadow(6.dp, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(banners[page].imageUrl)
                        .crossfade(true)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            repeat(banners.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(3.dp)
                        .size(if (isSelected) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color(0xFF667eea) else Color.LightGray.copy(alpha = 0.6f))
                )
            }
        }
    }
}

@Composable
fun ShimmerBanner(dimens: AppDimens) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerAnim"
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            Color.LightGray.copy(0.5f),
            Color.LightGray.copy(0.25f),
            Color.LightGray.copy(0.5f)
        ),
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimens.bannerHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(brush)
    )
}

@Composable
fun HomeSectionTitle(title: String, icon: ImageVector, dimens: AppDimens) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF667eea),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = (dimens.titleSize * 0.7f).sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )
    }
}

@Composable
fun StatsGrid(stats: List<CollegeStats>, dimens: AppDimens) {
    val rows = remember(stats) { stats.chunked(2) }
    Column(verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
        rows.forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
                rowItems.forEach { stat ->
                    StatCard(stat, Modifier.weight(1f))
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun StatCard(stat: CollegeStats, modifier: Modifier) {
    Card(
        modifier = modifier.aspectRatio(1.5f),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, stat.color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(stat.color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(stat.icon, null, tint = stat.color, modifier = Modifier.size(20.dp))
            }
            Text(
                text = stat.count,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = stat.color
            )
            Text(
                text = stat.title,
                fontSize = 12.sp,
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AboutSection(dimens: AppDimens) {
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
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Justify,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun QuickLinksGrid(dimens: AppDimens) {
    val links = listOf(
        Triple(Icons.Default.School, "Academics", Color(0xFF10B981)),
        Triple(Icons.Default.People, "Admissions", Color(0xFF3B82F6)),
        Triple(Icons.Default.MenuBook, "Library", Color(0xFFF59E0B)),
        Triple(Icons.Default.Computer, "Facilities", Color(0xFF8B5CF6))
    )

    val rows = remember(links, dimens.gridCells) { links.chunked(dimens.gridCells) }

    Column(verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
        rows.forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
                rowItems.forEach { link ->
                    QuickLinkCard(link, Modifier.weight(1f))
                }
                repeat(dimens.gridCells - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun QuickLinkCard(link: Triple<ImageVector, String, Color>, modifier: Modifier) {
    Card(
        modifier = modifier
            .height(82.dp)
            .clickable { },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, link.third.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(link.first, null, tint = link.third, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = link.second,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1F2937),
                textAlign = TextAlign.Center
            )
        }
    }
}
