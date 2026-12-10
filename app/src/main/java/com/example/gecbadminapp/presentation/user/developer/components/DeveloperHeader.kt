/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-12
 */
package com.example.gecbadminapp.presentation.user.developer.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.AccentGreen

@Composable
internal fun DeveloperHeader(
    name: String,
    role: String,
    @DrawableRes photoRes: Int,
    onBack: () -> Unit
) {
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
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
                    painter = painterResource(id = photoRes),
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
                    .background(AccentGreen, CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = name,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium.copy(
                shadow = Shadow(Color.Black.copy(0.3f), Offset(2f, 2f), 4f)
            )
        )
        Text(
            text = role,
            fontSize = 16.sp,
            color = Color.White.copy(0.9f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .background(Color.White.copy(0.2f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
