/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-15
 */
package com.example.gecbadminapp.presentation.auth.login.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceMuted
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun EnhancedForgotPasswordDialog(
    onDismiss: () -> Unit,
    onSendClick: (String) -> Unit,
    isCompact: Boolean = false
) {
    var emailInput by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Card(
                shape = RoundedCornerShape(if (isCompact) 8.dp else 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = BrandIndigo
                ),
                modifier = Modifier.clickable { onSendClick(emailInput) }
            ) {
                Text(
                    "Send Reset Link",
                    color = Color.White,
                    modifier = Modifier.padding(
                        horizontal = if (isCompact) 12.dp else 16.dp,
                        vertical = if (isCompact) 6.dp else 8.dp
                    ),
                    fontWeight = FontWeight.Medium,
                    fontSize = if (isCompact) 12.sp else 14.sp
                )
            }
        },
        dismissButton = {
            Card(
                shape = RoundedCornerShape(if (isCompact) 8.dp else 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceMuted
                ),
                modifier = Modifier.clickable { onDismiss() }
            ) {
                Text(
                    "Cancel",
                    color = TextMuted,
                    modifier = Modifier.padding(
                        horizontal = if (isCompact) 12.dp else 16.dp,
                        vertical = if (isCompact) 6.dp else 8.dp
                    ),
                    fontWeight = FontWeight.Medium,
                    fontSize = if (isCompact) 12.sp else 14.sp
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Email,
                    contentDescription = "Reset Password",
                    tint = BrandIndigo,
                    modifier = Modifier.size(if (isCompact) 20.dp else 24.dp)
                )
                Spacer(modifier = Modifier.width(if (isCompact) 8.dp else 12.dp))
                Text(
                    "Reset Password",
                    color = TextStrong,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 16.sp else 18.sp
                )
            }
        },
        text = {
            Column {
                Text(
                    "Enter your email address and we'll send you a link to reset your password.",
                    color = TextMuted,
                    fontSize = if (isCompact) 12.sp else 14.sp,
                    modifier = Modifier.padding(bottom = if (isCompact) 12.dp else 16.dp)
                )

                Card(
                    shape = RoundedCornerShape(if (isCompact) 8.dp else 12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = {
                            Text(
                                "Email Address",
                                fontSize = if (isCompact) 12.sp else 14.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = "Email",
                                tint = BrandIndigo,
                                modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandIndigo,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TextStrong,
                            unfocusedTextColor = TextStrong
                        ),
                        shape = RoundedCornerShape(if (isCompact) 8.dp else 12.dp),
                        textStyle = TextStyle(fontSize = if (isCompact) 14.sp else 16.sp)
                    )
                }
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(if (isCompact) 16.dp else 20.dp)
    )
}
