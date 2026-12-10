/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-29
 */
package com.example.gecbadminapp.presentation.auth.register.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.theme.TextMuted

@Composable
internal fun SignInPrompt(
    isCompact: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(if (isCompact) 12.dp else 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceSoft
        ),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompact) 12.dp else 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Login,
                contentDescription = "Login",
                tint = BrandIndigo,
                modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Already have an account? ",
                color = TextMuted,
                fontSize = if (isCompact) 12.sp else 14.sp
            )
            Text(
                "Sign In",
                color = BrandIndigo,
                fontSize = if (isCompact) 12.sp else 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
