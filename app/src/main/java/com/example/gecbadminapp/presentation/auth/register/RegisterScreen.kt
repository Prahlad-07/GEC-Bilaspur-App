/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-30
 */
package com.example.gecbadminapp.presentation.auth.register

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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.example.gecbadminapp.domain.model.RegistrationForm
import com.example.gecbadminapp.presentation.auth.register.components.EnhancedButton
import com.example.gecbadminapp.presentation.auth.register.components.EnhancedPasswordField
import com.example.gecbadminapp.presentation.auth.register.components.EnhancedTextField
import com.example.gecbadminapp.presentation.auth.register.components.RegisterFooter
import com.example.gecbadminapp.presentation.auth.register.components.RegisterHeader
import com.example.gecbadminapp.presentation.auth.register.components.SignInPrompt
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BorderLight
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun RegisterScreen(
    uiState: RegisterUiState,
    form: RegistrationForm,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onGraduationYearChange: (String) -> Unit,
    onPassoutYearChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val configuration = LocalConfiguration.current

    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    val isCompact = screenWidth < 600.dp
    val isSmallHeight = screenHeight < 700.dp

    val horizontalPadding = if (isCompact) 16.dp else 32.dp
    val cardPadding = if (isCompact) 20.dp else 32.dp
    val headerFontSize = if (isCompact) 22.sp else 26.sp
    val fieldSpacing = if (isSmallHeight) 12.dp else 16.dp

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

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

            RegisterHeader(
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
                        modifier = Modifier.padding(bottom = if (isSmallHeight) 12.dp else 20.dp)
                    ) {
                        Icon(
                            Icons.Default.PersonAdd,
                            contentDescription = "Register",
                            tint = AccentGreen,
                            modifier = Modifier.size(if (isCompact) 24.dp else 28.dp)
                        )
                        Spacer(modifier = Modifier.width(if (isCompact) 8.dp else 12.dp))
                        Text(
                            text = "Create Account",
                            fontSize = headerFontSize,
                            fontWeight = FontWeight.Bold,
                            color = TextStrong
                        )
                    }

                    Text(
                        text = "Join the GECB community today",
                        fontSize = if (isCompact) 14.sp else 16.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = if (isSmallHeight) 16.dp else 24.dp)
                    )

                    if (isCompact) {
                        EnhancedTextField(
                            value = form.firstName,
                            onValueChange = onFirstNameChange,
                            label = "First Name",
                            icon = Icons.Default.Person,
                            iconTint = BrandIndigo,
                            isCompact = isCompact,
                            modifier = Modifier.padding(bottom = fieldSpacing)
                        )

                        EnhancedTextField(
                            value = form.lastName,
                            onValueChange = onLastNameChange,
                            label = "Last Name",
                            icon = Icons.Default.Person,
                            iconTint = BrandIndigo,
                            isCompact = isCompact,
                            modifier = Modifier.padding(bottom = fieldSpacing)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = fieldSpacing),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EnhancedTextField(
                                value = form.firstName,
                                onValueChange = onFirstNameChange,
                                label = "First Name",
                                icon = Icons.Default.Person,
                                iconTint = BrandIndigo,
                                isCompact = isCompact,
                                modifier = Modifier.weight(1f)
                            )

                            EnhancedTextField(
                                value = form.lastName,
                                onValueChange = onLastNameChange,
                                label = "Last Name",
                                icon = Icons.Default.Person,
                                iconTint = BrandIndigo,
                                isCompact = isCompact,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (isCompact) {
                        EnhancedTextField(
                            value = form.graduationYear,
                            onValueChange = onGraduationYearChange,
                            label = "Graduation Year",
                            icon = Icons.Default.School,
                            iconTint = AccentGreen,
                            keyboardType = KeyboardType.Number,
                            isCompact = isCompact,
                            modifier = Modifier.padding(bottom = fieldSpacing)
                        )

                        EnhancedTextField(
                            value = form.passoutYear,
                            onValueChange = onPassoutYearChange,
                            label = "Passout Year",
                            icon = Icons.Default.CalendarToday,
                            iconTint = AccentGreen,
                            keyboardType = KeyboardType.Number,
                            isCompact = isCompact,
                            modifier = Modifier.padding(bottom = fieldSpacing)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = fieldSpacing),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EnhancedTextField(
                                value = form.graduationYear,
                                onValueChange = onGraduationYearChange,
                                label = "Graduation Year",
                                icon = Icons.Default.School,
                                iconTint = AccentGreen,
                                keyboardType = KeyboardType.Number,
                                isCompact = isCompact,
                                modifier = Modifier.weight(1f)
                            )

                            EnhancedTextField(
                                value = form.passoutYear,
                                onValueChange = onPassoutYearChange,
                                label = "Passout Year",
                                icon = Icons.Default.CalendarToday,
                                iconTint = AccentGreen,
                                keyboardType = KeyboardType.Number,
                                isCompact = isCompact,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    EnhancedTextField(
                        value = form.email,
                        onValueChange = onEmailChange,
                        label = "Email Address",
                        icon = Icons.Default.Email,
                        iconTint = BrandIndigo,
                        keyboardType = KeyboardType.Email,
                        isCompact = isCompact,
                        modifier = Modifier.padding(bottom = fieldSpacing)
                    )

                    EnhancedPasswordField(
                        value = form.password,
                        onValueChange = onPasswordChange,
                        label = "Password",
                        isVisible = passwordVisible,
                        onVisibilityToggle = { passwordVisible = !passwordVisible },
                        isCompact = isCompact,
                        modifier = Modifier.padding(bottom = fieldSpacing)
                    )

                    EnhancedPasswordField(
                        value = form.confirmPassword,
                        onValueChange = onConfirmPasswordChange,
                        label = "Confirm Password",
                        isVisible = confirmVisible,
                        onVisibilityToggle = { confirmVisible = !confirmVisible },
                        isCompact = isCompact,
                        modifier = Modifier.padding(bottom = if (isSmallHeight) 16.dp else 24.dp)
                    )

                    EnhancedButton(
                        onClick = onRegisterClick,
                        isLoading = uiState.isLoading,
                        text = "Create Account",
                        icon = Icons.Default.PersonAdd,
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

                    SignInPrompt(
                        isCompact = isCompact,
                        onClick = onNavigateToLogin
                    )
                }
            }

            if (!isSmallHeight) {
                Spacer(modifier = Modifier.height(24.dp))

                RegisterFooter(isCompact = isCompact)

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
