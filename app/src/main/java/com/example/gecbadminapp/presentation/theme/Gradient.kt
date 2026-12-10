/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-10
 */
package com.example.gecbadminapp.presentation.theme

import androidx.compose.ui.graphics.Brush

object AppGradients {

    val Screen: Brush = Brush.verticalGradient(listOf(BrandIndigo, BrandPurple, BrandPink))

    val ScreenTwoTone: Brush = Brush.verticalGradient(listOf(BrandIndigo, BrandPurple))

    val BrandHorizontal: Brush = Brush.horizontalGradient(listOf(BrandIndigo, BrandPurple))

    val SuccessHorizontal: Brush = Brush.horizontalGradient(listOf(AccentGreen, AccentGreenDark))

    val SettingsBackground: Brush = Brush.verticalGradient(listOf(SurfaceSoft, SurfaceCool))
}
