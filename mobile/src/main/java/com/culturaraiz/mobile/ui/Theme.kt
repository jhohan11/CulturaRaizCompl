package com.culturaraiz.mobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CultureGreen = Color(0xFF2F5D3A)
val CultureGreenDark = Color(0xFF1F4329)
val Terracotta = Color(0xFF9B5737)
val Sand = Color(0xFFF0D6AE)
val Cream = Color(0xFFFFF8ED)
val DarkBrown = Color(0xFF32251E)
val SuccessGreen = Color(0xFF3E7B4B)
val SoftRed = Color(0xFFB9473F)

private val CulturaRaizColors = lightColorScheme(
    primary = CultureGreen,
    onPrimary = Color.White,
    secondary = Terracotta,
    onSecondary = Color.White,
    background = Cream,
    onBackground = DarkBrown,
    surface = Color(0xFFFFFCF7),
    onSurface = DarkBrown,
    error = SoftRed
)

@Composable
fun CulturaRaizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CulturaRaizColors,
        content = content
    )
}
