/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-25
 */
package com.example.gecbadminapp.presentation.user.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.R
import com.example.gecbadminapp.presentation.user.home.HomeDimens

@Composable
internal fun HomeHeader(dimens: HomeDimens) {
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
