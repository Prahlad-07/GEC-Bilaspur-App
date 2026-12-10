/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-16
 */
package com.example.gecbadminapp.presentation.auth.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.presentation.auth.login.components.CreateAccountPrompt
import com.example.gecbadminapp.presentation.auth.login.components.EnhancedForgotPasswordDialog
import com.example.gecbadminapp.presentation.auth.login.components.EnhancedLoginButton
import com.example.gecbadminapp.presentation.auth.login.components.EnhancedLoginPasswordField
import com.example.gecbadminapp.presentation.auth.login.components.EnhancedLoginTextField
import com.example.gecbadminapp.presentation.auth.login.components.LoginFooter
import com.example.gecbadminapp.presentation.auth.login.components.LoginHeader
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BorderLight
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun LoginScreen(
    uiState: LoginUiState,
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onForgotPasswordClick: () -> Unit,
    onResetDialogDismiss: () -> Unit,
    onSendResetLinkClick: (String) -> Unit,
    onSignInClick: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val configuration = LocalConfiguration.current

    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    val isCompact = screenWidth < 600.dp
    val isSmallHeight = screenHeight < 700.dp

    val horizontalPadding = if (isCompact) 16.dp else 32.dp
    val cardPadding = if (isCompact) 20.dp else 32.dp
    val headerFontSize = if (isCompact) 20.sp else 26.sp
    val fieldSpacing = if (isSmallHeight) 12.dp else 20.dp

    var passwordVisible by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    if (uiState.showResetDialog) {
        EnhancedForgotPasswordDialog(
            onDismiss = onResetDialogDismiss,
            onSendClick = onSendResetLinkClick,
            isCompact = isCompact
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.Screen)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = horizontalPadding)
                .padding(vertical = if (isSmallHeight) 16.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isSmallHeight) {
                Spacer(modifier = Modifier.height(16.dp))
            }

            LoginHeader(
                isCompact = isCompact,
                isSmallHeight = isSmallHeight
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(if (isCompact) 16.dp else 20.dp, RoundedCornerShape(if (isCompact) 24.dp else 30.dp)),
                shape = RoundedCornerShape(if (isCompact) 24.dp else 30.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(if (isCompact) 12.dp else 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(cardPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = if (isSmallHeight) 16.dp else 24.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Login,
                            contentDescription = "Login",
                            tint = BrandIndigo,
                            modifier = Modifier.size(if (isCompact) 24.dp else 28.dp)
                        )
                        Spacer(modifier = Modifier.width(if (isCompact) 8.dp else 12.dp))
                        Text(
                            text = "Welcome Back",
                            fontSize = headerFontSize,
                            fontWeight = FontWeight.Bold,
                            color = TextStrong
                        )
                    }

                    Text(
                        text = "Sign in to access your GECB portal",
                        fontSize = if (isCompact) 14.sp else 16.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = if (isSmallHeight) 20.dp else 32.dp)
                    )

                    EnhancedLoginTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = "Email Address",
                        icon = Icons.Default.Email,
                        iconTint = BrandIndigo,
                        keyboardType = KeyboardType.Email,
                        isCompact = isCompact,
                        modifier = Modifier.padding(bottom = fieldSpacing)
                    )

                    EnhancedLoginPasswordField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = "Password",
                        isVisible = passwordVisible,
                        onVisibilityToggle = { passwordVisible = !passwordVisible },
                        isCompact = isCompact,
                        modifier = Modifier.padding(bottom = if (isSmallHeight) 8.dp else 12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (isSmallHeight) 16.dp else 24.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onForgotPasswordClick
                        ) {
                            Text(
                                "Forgot Password?",
                                color = BrandIndigo,
                                fontSize = if (isCompact) 12.sp else 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    EnhancedLoginButton(
                        onClick = onSignInClick,
                        isLoading = uiState.isLoading,
                        text = "Sign In",
                        icon = Icons.AutoMirrored.Filled.Login,
                        isCompact = isCompact
                    )

                    Spacer(modifier = Modifier.height(if (isSmallHeight) 16.dp else 24.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isSmallHeight) 8.dp else 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(BorderLight)
                        )
                        Text(
                            text = "or",
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            fontSize = if (isCompact) 12.sp else 14.sp
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(BorderLight)
                        )
                    }

                    CreateAccountPrompt(
                        isCompact = isCompact,
                        onClick = onNavigateToRegister
                    )
                }
            }

            if (!isSmallHeight) {
                Spacer(modifier = Modifier.height(24.dp))

                LoginFooter(isCompact = isCompact)

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
