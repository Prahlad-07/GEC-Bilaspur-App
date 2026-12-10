/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-28
 */
package com.example.gecbadminapp.presentation.auth.register.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun RegisterFooter(isCompact: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Secure Registration Portal",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = if (isCompact) 10.sp else 12.sp
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Icon(
                Icons.Default.Security,
                contentDescription = "Secure",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(if (isCompact) 10.dp else 12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Protected by Firebase Authentication",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = if (isCompact) 8.sp else 10.sp
            )
        }
    }
}
