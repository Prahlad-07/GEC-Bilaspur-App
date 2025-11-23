package com.example.gecbadminapp.UserSideScreens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.gecbadminapp.R
import com.example.gecbadminapp.UserSideScreens.GECB_Communities.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// ============================================================================================
// LAYER 1: DATA & STATE MANAGEMENT
// ============================================================================================

data class DrawerItem(
    val title: String,
    val iconRes: Int,
    val type: DrawerItemType = DrawerItemType.Navigation
)

enum class DrawerItemType { Navigation, ExternalLink, Action }

data class BottomBarItem(
    val label: String,
    val iconRes: Int,
    val route: String
)

class BottomNavState(
    val navController: NavHostController, // Root Controller
    val innerNavController: NavHostController, // Internal Controller
    val drawerState: DrawerState,
    val scope: CoroutineScope,
    val context: Context
) {
    val bottomItems = listOf(
        BottomBarItem("Home", R.drawable.home, Routes.Home.route),
        BottomBarItem("Faculty", R.drawable.faculty, Routes.Faculty.route),
        BottomBarItem("Community", R.drawable.group, Routes.Community.route),
        BottomBarItem("Developer", R.drawable.coding, Routes.AboutUs.route)
    )

    val drawerItems = listOf(
        DrawerItem("Website", R.drawable.website, DrawerItemType.ExternalLink),
        DrawerItem("Notice", R.drawable.notice),
        DrawerItem("Timetable", R.drawable.timetable),
        DrawerItem("Contact", R.drawable.contact)
    )

    fun onBottomItemClicked(route: String) {
        // FIX: Logic to handle Home click correctly from Sidebar items
        val isHome = route == Routes.Home.route

        innerNavController.navigate(route) {
            // Pop up to the start destination of the graph to
            // avoid building up a large stack of destinations
            popUpTo(innerNavController.graph.findStartDestination().id) {
                saveState = !isHome // Don't save state if going Home (resets stack)
            }

            // Avoid multiple copies of the same destination when
            // reselecting the same item
            launchSingleTop = true

            // Restore state ONLY if NOT going Home (this fixes the "stuck" issue)
            restoreState = !isHome
        }
    }

    fun onDrawerItemClicked(item: DrawerItem) {
        scope.launch { drawerState.close() }
        when (item.type) {
            DrawerItemType.ExternalLink -> {
                val intent = Intent(Intent.ACTION_VIEW, "https://gecbsp.ac.in/".toUri())
                context.startActivity(intent)
            }
            DrawerItemType.Navigation -> {
                val route = when (item.title) {
                    "Notice" -> Routes.Notice.route
                    "Timetable" -> Routes.Timetable.route
                    "Contact" -> Routes.Contact.route
                    else -> Routes.Home.route
                }
                innerNavController.navigate(route) {
                    // When navigating from Drawer, we push to stack.
                    // launchSingleTop ensures we don't stack "Notice" on top of "Notice"
                    launchSingleTop = true
                }
            }
            else -> {}
        }
    }

    fun onSignOut() {
        FirebaseAuth.getInstance().signOut()
        navController.navigate(Routes.Login.route) { popUpTo(0) }
    }

    fun onSettingsClicked() {
        innerNavController.navigate(Routes.Settings.route) {
            launchSingleTop = true
        }
    }
}

@Composable
fun rememberBottomNavState(
    navController: NavHostController,
    innerNavController: NavHostController = rememberNavController(),
    drawerState: DrawerState = rememberDrawerState(DrawerValue.Closed),
    scope: CoroutineScope = rememberCoroutineScope(),
    context: Context = LocalContext.current
) = remember(navController, innerNavController, drawerState, scope, context) {
    BottomNavState(navController, innerNavController, drawerState, scope, context)
}

// ============================================================================================
// LAYER 2: UI COMPOSABLES
// ============================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomNav(navController: NavHostController) {
    val state = rememberBottomNavState(navController)

    ModalNavigationDrawer(
        drawerState = state.drawerState,
        drawerContent = { AppDrawer(state) },
        content = {
            Scaffold(
                containerColor = Color.White,
                topBar = {
                    GradientTopBar(
                        onMenuClick = { state.scope.launch { state.drawerState.open() } },
                        onSettingsClick = state::onSettingsClicked
                    )
                },
                bottomBar = {
                    FloatingBottomBar(
                        navController = state.innerNavController,
                        items = state.bottomItems,
                        onItemClick = state::onBottomItemClicked
                    )
                }
            ) { padding ->
                // Main Content Area
                MainNavHost(state.innerNavController, padding)
            }
        }
    )
}

// --- 1. The Gradient Top Bar ---
@Composable
fun GradientTopBar(onMenuClick: () -> Unit, onSettingsClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(Brush.verticalGradient(colors = listOf(Color(0xFF667eea), Color(0xFF764ba2))))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GlassIconButton(R.drawable.menu, onMenuClick)
            Text(
                text = "GEC Bilaspur",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            GlassIconButton(R.drawable.settings, onSettingsClick)
        }
    }
}

@Composable
fun GlassIconButton(iconRes: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.2f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(id = iconRes), contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

// --- 2. The Floating Bottom Bar ---
@Composable
fun FloatingBottomBar(
    navController: NavHostController,
    items: List<BottomBarItem>,
    onItemClick: (String) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp)
            .height(70.dp)
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route

                // Animation for selection
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.1f else 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "scale"
                )

                val color = if (selected) Color(0xFF667eea) else Color(0xFF9CA3AF)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .scale(scale)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onItemClick(item.route) }
                        .padding(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.label,
                        tint = color,
                        modifier = Modifier.size(26.dp)
                    )
                    if (selected) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(color, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

// --- 3. The Modern Drawer ---
@Composable
fun AppDrawer(state: BottomNavState) {
    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        drawerContentColor = Color(0xFF1F2937),
        modifier = Modifier.width(300.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFF667eea), Color(0xFF764ba2))))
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
                Text("Welcome User", color = Color.White.copy(0.8f), fontSize = 14.sp)
            }
        }

        // Items
        Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Menu", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))

            state.drawerItems.forEach { item ->
                DrawerItemView(item) { state.onDrawerItemClicked(item) }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.LightGray.copy(0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            DrawerItemView(DrawerItem("Sign Out", R.drawable.logout, DrawerItemType.Action), color = Color(0xFFEF4444)) {
                state.onSignOut()
            }
        }
    }
}

@Composable
fun DrawerItemView(item: DrawerItem, color: Color = Color(0xFF1F2937), onClick: () -> Unit) {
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

// --- 4. Navigation Graph (Logic) ---
@Composable
fun MainNavHost(navController: NavHostController, padding: PaddingValues) {
    NavHost(
        navController = navController,
        startDestination = Routes.Home.route,
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        composable(Routes.Home.route) { Home() }
        composable(Routes.Faculty.route) { Faculty() }

        composable(Routes.Community.route) {
            CommunityScreen(navController = navController)
        }

        // Developer Profile
        composable(Routes.AboutUs.route) {
            Developer(onNavigateBack = { navController.popBackStack() })
        }

        // Settings with Developer Navigation
        composable(Routes.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDeveloper = { navController.navigate(Routes.AboutUs.route) }
            )
        }

        composable(Routes.Notice.route) { NoticeScreen() }
        composable(Routes.Timetable.route) { TimetableScreen() }
        composable(Routes.Contact.route) { ContactScreen() }

        // Community Details
        composable("nss_detail") { NSSscreen(navController) }
        composable("sports_detail") { SportClubScreen(navController) }
        composable("cultural_detail") { CulturalClubScreen(navController) }
        composable("int64t_detail") { int64_t(navController) }
        composable("tpo_detail") { topCellScreen(navController) }
        composable("gdsc_detail") { GDSC(navController) }
    }
}