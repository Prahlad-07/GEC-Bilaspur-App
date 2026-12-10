/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-12
 */
package com.example.gecbadminapp.presentation.admin.notice.components

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun noticeTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BrandIndigo,
    focusedLabelColor = BrandIndigo,
    cursorColor = BrandIndigo,
    focusedTextColor = TextStrong,
    unfocusedTextColor = TextStrong,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
