/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-10
 */
package com.example.gecbadminapp.presentation.auth.login.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.R

@Composable
internal fun LoginHeader(
    isCompact: Boolean,
    isSmallHeight: Boolean
) {
    val logoSize = if (isCompact) 70.dp else 100.dp
    val titleFontSize = if (isCompact) 18.sp else 24.sp
    val subtitleFontSize = if (isCompact) 14.sp else 18.sp
    val verticalSpacing = if (isSmallHeight) 8.dp else 16.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(bottom = if (isSmallHeight) 24.dp else 40.dp)
    ) {
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(if (isCompact) 12.dp else 16.dp),
            modifier = Modifier.shadow(if (isCompact) 16.dp else 24.dp, CircleShape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "GECB Logo",
                modifier = Modifier
                    .size(logoSize)
                    .padding(if (isCompact) 10.dp else 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(if (isCompact) 16.dp else 24.dp))

        Text(
            text = "Government Engineering College",
            fontSize = titleFontSize,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            lineHeight = if (isCompact) 20.sp else 28.sp,
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        Text(
            text = "Bilaspur (C.G.)",
            fontSize = subtitleFontSize,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(verticalSpacing))

        Card(
            shape = RoundedCornerShape(if (isCompact) 16.dp else 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.2f)
            )
        ) {
            Text(
                text = "योग कर्मसु कौशलम",
                fontSize = if (isCompact) 12.sp else 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(
                    horizontal = if (isCompact) 16.dp else 24.dp,
                    vertical = if (isCompact) 8.dp else 12.dp
                )
            )
        }
    }
}
