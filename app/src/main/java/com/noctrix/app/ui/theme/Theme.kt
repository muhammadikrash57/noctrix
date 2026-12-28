package com.noctrix.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object BloodMoonColors {
    val VoidBlack = Color(0xFF0B0506)
    val DeepSurface = Color(0xFF16090B)
    val CardSurface = Color(0xFF1F0D10)
    val ActiveTileBg = Color(0xFF3A0D14)
    val InputSurface = Color(0xFF1A0B0E)
    val BorderCrimson = Color(0xFF3D151B)
    val BloodRed = Color(0xFFB91C1C)
    val BrightCrimson = Color(0xFFDC2626)
    val CrimsonGlow = Color(0xFFF87171)
    val MoonWhite = Color(0xFFFDF2F4)
    val MutedRose = Color(0xFFA88B90)
}

private val NoctrixColorScheme = darkColorScheme(
    primary = BloodMoonColors.BrightCrimson,
    onPrimary = BloodMoonColors.MoonWhite,
    secondary = BloodMoonColors.CrimsonGlow,
    onSecondary = BloodMoonColors.VoidBlack,
    background = BloodMoonColors.VoidBlack,
    onBackground = BloodMoonColors.MoonWhite,
    surface = BloodMoonColors.DeepSurface,
    onSurface = BloodMoonColors.MoonWhite,
    surfaceVariant = BloodMoonColors.CardSurface,
    onSurfaceVariant = BloodMoonColors.MutedRose,
    outline = BloodMoonColors.BorderCrimson
)

@Composable
fun NoctrixTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NoctrixColorScheme,
        content = content
    )
}
