package com.example.gecbadminapp.UserSideScreens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.R

// ============================================================================================
// LAYER 1: DOMAIN & DATA
// ============================================================================================

data class DevProfile(
    val name: String,
    val role: String,
    val bio: String,
    val imageRes: Int
)

data class SkillSet(
    val name: String,
    val level: Float,
    val color: Color
)

data class ContactLink(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val color: Color,
    val intentAction: (Context) -> Unit
)

object DeveloperData {
    val profile = DevProfile(
        name = "Prahlad Yadav",
        role = "Software Engineer (MIDAS)",
        bio = "Hey! I'm an Android and backend-focused Software Engineer who loves building clean, intuitive apps with scalable backends. I'm currently studying IT at GEC Bilaspur, and I'm ranked in the top 1% of competitive programmers.",
        imageRes = R.drawable.prahlad // Ensure this image exists
    )

    val skills = listOf(
        SkillSet("Competitive Programming", 0.95f, Color(0xFF10B981)), // Emerald
        SkillSet("Android (Jetpack Compose)", 0.90f, Color(0xFF3B82F6)), // Blue
        SkillSet("Backend & System Design", 0.85f, Color(0xFFF59E0B)), // Amber
        SkillSet("Problem Solving (DSA)", 0.92f, Color(0xFF8B5CF6))  // Violet
    )

    val techStack = listOf("Kotlin", "Jetpack Compose", "Firebase", "MVVM", "Material 3", "Coroutines")

    fun getLinks(context: Context) = listOf(
        ContactLink("LinkedIn", "Connect professionally", Icons.Default.Link, Color(0xFF0077B5)) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.linkedin.com/in/prahlad-yadav-478040257/")))
        },
        ContactLink("GitHub", "Check my code", Icons.Default.Code, Color(0xFF1F2937)) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Prahlad-07")))
        },
        ContactLink("Email", "prahlady444@gmail.com", Icons.Default.Email, Color(0xFFEA580C)) {
            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:prahlady444@gmail.com")))
        },
        ContactLink("Phone", "+91 89485 72025", Icons.Default.Phone, Color(0xFF10B981)) {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+918948572025")))
        }
    )
}

// ============================================================================================
// LAYER 2: UI COMPONENTS
// ============================================================================================

@Composable
fun Developer(onNavigateBack: () -> Unit) {

    // FIX: MATCHING GRADIENT WITH OTHER SCREENS
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF667eea),
            Color(0xFF764ba2),
            Color(0xFFF093FB) // Pinkish end to match app theme
        )
    )

    Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
        // Subtle Background Particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.1f), radius = 350f, center = Offset(x = size.width, y = 0f))
            drawCircle(Color.White.copy(alpha = 0.05f), radius = 250f, center = Offset(x = 0f, y = size.height))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            // 1. Header Section
            item { DeveloperHeader(onBack = onNavigateBack) }

            // 2. Bio Section (Glassmorphism)
            item {
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionTitle("About Me", Icons.Default.Person)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = DeveloperData.profile.bio,
                            color = Color.White.copy(0.95f), // Slightly brighter for better contrast on lighter gradient
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Justify
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Tech Stack:", fontSize = 12.sp, color = Color.White.copy(0.8f), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DeveloperData.techStack) { tech -> TechChip(tech) }
                        }
                    }
                }
            }

            // 3. Skills Section
            item {
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionTitle("Expertise", Icons.Default.Stars)
                        Spacer(modifier = Modifier.height(16.dp))
                        DeveloperData.skills.forEachIndexed { index, skill ->
                            AnimatedSkillBar(skill, delayMillis = index * 100)
                            if (index < DeveloperData.skills.lastIndex) Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }

            // 4. Connect Section
            item {
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionTitle("Get in Touch", Icons.Default.ConnectWithoutContact)
                        Spacer(modifier = Modifier.height(16.dp))
                        ContactGrid()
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

// -------------------- SUB-COMPONENTS --------------------

@Composable
fun DeveloperHeader(onBack: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_float")
    val dy by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dy"
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 40.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(Color.White.copy(0.2f), CircleShape).size(40.dp)
            ) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.offset(y = dy.dp)) {
            Card(
                shape = CircleShape,
                elevation = CardDefaults.cardElevation(10.dp),
                border = BorderStroke(3.dp, Color.White),
                modifier = Modifier.size(140.dp)
            ) {
                Image(
                    painter = painterResource(id = DeveloperData.profile.imageRes),
                    contentDescription = "Dev",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(20.dp)
                    .background(Color(0xFF10B981), CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = DeveloperData.profile.name,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium.copy(
                shadow = Shadow(Color.Black.copy(0.3f), Offset(2f, 2f), 4f)
            )
        )
        Text(
            text = DeveloperData.profile.role,
            fontSize = 16.sp,
            color = Color.White.copy(0.9f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.background(Color.White.copy(0.2f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        // Slightly more opaque for better readability on lighter background
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
    ) {
        Box(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun SectionTitle(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun AnimatedSkillBar(skill: SkillSet, delayMillis: Int) {
    var isVisible by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (isVisible) skill.level else 0f,
        animationSpec = tween(durationMillis = 1000, delayMillis = delayMillis, easing = FastOutSlowInEasing),
        label = "progress"
    )

    LaunchedEffect(Unit) { isVisible = true }

    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(skill.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("${(skill.level * 100).toInt()}%", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(0.3f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(4.dp))
                    .background(skill.color) // Use skill color directly for pop
            )
        }
    }
}

@Composable
fun TechChip(text: String) {
    Box(
        modifier = Modifier
            .background(Color.White.copy(0.2f), RoundedCornerShape(8.dp))
            .border(1.dp, Color.White.copy(0.3f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ContactGrid() {
    val context = LocalContext.current
    val links = remember { DeveloperData.getLinks(context) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        links.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { link ->
                    ContactCard(link = link, modifier = Modifier.weight(1f))
                }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ContactCard(link: ContactLink, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Card(
        modifier = modifier
            .height(80.dp)
            .clickable { link.intentAction(context) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(link.color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(link.icon, null, tint = link.color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(link.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                Text("Tap to open", fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}