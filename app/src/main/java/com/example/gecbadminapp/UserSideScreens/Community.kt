package com.example.gecbadminapp.UserSideScreens.GECB_Communities

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ============================================================================================
// LAYER 1: DOMAIN & MODEL
// ============================================================================================

data class Community(
    val id: String,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val memberCount: String,
    val upcomingEvents: Int,
    val category: String,
    val isActive: Boolean,
    val rating: Float,
    val route: String
)

data class CommunityStats(
    val totalMembers: Int = 0,
    val activeCommunities: Int = 0,
    val upcomingEvents: Int = 0,
    val totalAchievements: Int = 0
)

// ============================================================================================
// LAYER 2: DATA (Repository)
// ============================================================================================

class CommunityRepository {
    fun getCommunities(): Flow<List<Community>> = flow {
        val data = listOf(
            Community("nss", "NSS", "National Service Scheme - Community service", Icons.Default.VolunteerActivism, Color(0xFF10B981), "150+", 3, "Service", true, 4.8f, "nss_detail"),
            Community("sports", "Sports Club", "Promoting fitness and athletics", Icons.Default.SportsBaseball, Color(0xFF3B82F6), "200+", 5, "Sports", true, 4.7f, "sports_detail"),
            Community("cultural", "Cultural Club", "Celebrating arts and creativity", Icons.Default.MusicVideo, Color(0xFFEF4444), "180+", 4, "Arts", true, 4.9f, "cultural_detail"),
            Community("int64t", "int_64t", "Programming and innovation hub", Icons.Default.Code, Color(0xFF8B5CF6), "120+", 2, "Technology", true, 4.6f, "int64t_detail"),
            Community("tpo", "TPO Cell", "Career guidance and placement", Icons.Default.Work, Color(0xFFF59E0B), "50+", 6, "Career", true, 4.5f, "tpo_detail"),
            Community("gdsc", "GDSC", "Google Developer Student Club", Icons.Default.DeveloperMode, Color(0xFF06B6D4), "80+", 3, "Technology", true, 4.7f, "gdsc_detail")
        )
        emit(data)
    }
}

// ============================================================================================
// LAYER 3: PRESENTATION (ViewModel)
// ============================================================================================

data class CommunityUiState(
    val communities: List<Community> = emptyList(),
    val filteredCommunities: List<Community> = emptyList(),
    val stats: CommunityStats = CommunityStats(),
    val selectedCategory: String = "All",
    val showStats: Boolean = true,
    val isLoading: Boolean = true
)

class CommunityViewModel(
    private val repository: CommunityRepository = CommunityRepository()
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("All")
    private val _showStats = MutableStateFlow(true)
    private val _rawCommunities = MutableStateFlow<List<Community>>(emptyList())

    val uiState: StateFlow<CommunityUiState> = combine(
        _rawCommunities,
        _selectedCategory,
        _showStats
    ) { communities, category, showStats ->
        val filtered = if (category == "All") communities else communities.filter { it.category == category }

        val stats = CommunityStats(
            totalMembers = communities.sumOf { it.memberCount.replace("+", "").toIntOrNull() ?: 0 },
            activeCommunities = communities.count { it.isActive },
            upcomingEvents = communities.sumOf { it.upcomingEvents },
            totalAchievements = communities.size * 3
        )

        CommunityUiState(
            communities = communities,
            filteredCommunities = filtered,
            stats = stats,
            selectedCategory = category,
            showStats = showStats,
            isLoading = communities.isEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CommunityUiState())

    init {
        loadCommunities()
    }

    private fun loadCommunities() {
        viewModelScope.launch {
            repository.getCommunities().collect { _rawCommunities.value = it }
        }
    }

    fun onCategorySelect(category: String) { _selectedCategory.value = category }
    fun toggleStats() { _showStats.value = !_showStats.value }
}

// ============================================================================================
// LAYER 4: UI (High Performance Stateless Composables)
// ============================================================================================

@Composable
fun CommunityScreen(
    navController: NavController,
    viewModel: CommunityViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val categories = remember { listOf("All", "Service", "Sports", "Arts", "Technology", "Career") }

    // Static gradient brush to avoid recomposition overhead
    val bgBrush = remember {
        Brush.verticalGradient(colors = listOf(Color(0xFF667eea), Color(0xFF764ba2), Color(0xFFF093FB)))
    }

    Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // --- Header ---
            CommunityHeader()

            // --- Main Content Card ---
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF667eea))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // 1. Title Section
                        item(key = "header") {
                            PageTitleSection(state.showStats, viewModel::toggleStats)
                        }

                        // 2. Stats Section (Conditional)
                        if (state.showStats) {
                            item(key = "stats") {
                                StatsSection(state.stats)
                            }
                        }

                        // 3. Categories
                        item(key = "categories") {
                            CategoryFilterSection(
                                categories = categories,
                                selectedCategory = state.selectedCategory,
                                onSelect = viewModel::onCategorySelect
                            )
                        }

                        // 4. Section Title
                        item(key = "list_title") {
                            Text(
                                text = "All Communities",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F2937),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        // 5. Grid Items (Optimized)
                        val chunkedItems = state.filteredCommunities.chunked(2)

                        items(chunkedItems, key = { row -> row.first().id }) { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                for (community in rowItems) {
                                    CommunityCard(
                                        community = community,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            navController.navigate(community.route)
                                        }
                                    )
                                }
                                // Spacer for uneven rows to keep grid aligned
                                if (rowItems.size < 2) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // 6. CTA
                        item(key = "cta") {
                            JoinCommunityCTA()
                        }

                        // Bottom padding for scrolling
                        item { Spacer(modifier = Modifier.height(60.dp)) }
                    }
                }
            }
        }
    }
}

// -------------------- OPTIMIZED COMPONENTS --------------------

@Composable
fun CommunityHeader() {
    Column(modifier = Modifier.padding(24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("GECB", fontSize = 16.sp, color = Color.White.copy(0.8f), fontWeight = FontWeight.Medium)
                Text("Communities", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Groups, null, tint = Color(0xFF667eea), modifier = Modifier.size(28.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(0.15f), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Connect, learn, and grow with our vibrant student communities",
                fontSize = 14.sp,
                color = Color.White.copy(0.95f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun PageTitleSection(showStats: Boolean, onToggle: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Explore, null, tint = Color(0xFF667eea), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Explore", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                    Text("Find your circle", fontSize = 12.sp, color = Color.Gray)
                }
            }
            IconButton(onClick = onToggle) {
                Icon(if (showStats) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = Color(0xFF667eea))
            }
        }
    }
}

@Composable
fun StatsSection(stats: CommunityStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatItem("${stats.totalMembers}+", "Members", Icons.Default.People, Color(0xFF10B981))
            StatItem("${stats.activeCommunities}", "Active", Icons.Default.Groups, Color(0xFF3B82F6))
            StatItem("${stats.upcomingEvents}", "Events", Icons.Default.Event, Color(0xFFEF4444))
            StatItem("${stats.totalAchievements}", "Awards", Icons.Default.EmojiEvents, Color(0xFFF59E0B))
        }
    }
}

@Composable
fun StatItem(value: String, label: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color.copy(0.1f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}

@Composable
fun CategoryFilterSection(categories: List<String>, selectedCategory: String, onSelect: (String) -> Unit) {
    Column {
        Text("Categories", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), modifier = Modifier.padding(bottom = 12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) Color(0xFF667eea) else Color.White)
                        .border(1.dp, if (isSelected) Color.Transparent else Color(0xFFE5E7EB), RoundedCornerShape(50))
                        .clickable { onSelect(category) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) Color.White else Color(0xFF6B7280),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun CommunityCard(community: Community, modifier: Modifier = Modifier, onClick: () -> Unit) {
    // Performance: Remember gradient to avoid recreation
    val gradient = remember(community.color) {
        Brush.horizontalGradient(listOf(community.color.copy(0.85f), community.color.copy(0.65f)))
    }

    Card(
        modifier = modifier
            .height(210.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                // FIX: Replaced deprecated rememberRipple with new ripple API
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(75.dp)
                    .background(gradient)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(0.9f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(community.icon, null, tint = community.color, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = community.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (community.isActive) {
                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .size(8.dp)
                            .background(Color(0xFF10B981), CircleShape)
                            .border(1.dp, Color.White, CircleShape)
                            .align(Alignment.TopEnd)
                    )
                }
            }

            // Body
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = community.description,
                    fontSize = 11.sp,
                    color = Color(0xFF6B7280),
                    maxLines = 3,
                    lineHeight = 16.sp,
                    overflow = TextOverflow.Ellipsis
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Badges
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Badge(community.category, community.color.copy(alpha = 0.1f), community.color)
                        Badge(community.rating.toString(), Color(0xFFFFF7ED), Color(0xFFF59E0B), Icons.Default.Star)
                    }

                    // Footer
                    HorizontalDivider(color = Color(0xFFF3F4F6))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.People, null, tint = community.color, modifier = Modifier.size(12.dp))
                            Text(" ${community.memberCount}", fontSize = 10.sp, color = Color.Gray)
                        }
                        if (community.upcomingEvents > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Event, null, tint = Color(0xFFEF4444), modifier = Modifier.size(12.dp))
                                Text(" ${community.upcomingEvents} New", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Badge(text: String, bgColor: Color, textColor: Color, icon: ImageVector? = null) {
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = textColor, modifier = Modifier.size(10.dp))
                Spacer(modifier = Modifier.width(2.dp))
            }
            Text(text, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}

@Composable
fun JoinCommunityCTA() {
    val gradient = remember { Brush.horizontalGradient(colors = listOf(Color(0xFF667eea), Color(0xFF764ba2))) }

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier.clickable { }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Start Your Community", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Have an idea? Let's make it happen.", fontSize = 12.sp, color = Color.White.copy(0.8f))
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(0.2f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create Now", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Icon(Icons.Default.GroupAdd, null, tint = Color.White.copy(0.2f), modifier = Modifier.size(64.dp))
        }
    }
}