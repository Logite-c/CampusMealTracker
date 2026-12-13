package com.example.campusmealtracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CampusPrimary = Color(0xFFD95D39)
val CampusPrimaryContainer = Color(0xFFFFEDE6)
val CampusSecondary = Color(0xFF2D6A4F)
val CampusSecondaryContainer = Color(0xFFD8F3DC)
val CampusBackground = Color(0xFFF9F7F4)
val CampusSurface = Color(0xFFFFFFFF)

val CarbColor = Color(0xFFF59E0B)
val ProteinColor = Color(0xFF2563EB)
val FatColor = Color(0xFFE11D48)

private val LightColorScheme = lightColorScheme(
    primary = CampusPrimary,
    onPrimary = Color.White,
    primaryContainer = CampusPrimaryContainer,
    onPrimaryContainer = Color(0xFF5C1D0C),
    secondary = CampusSecondary,
    onSecondary = Color.White,
    secondaryContainer = CampusSecondaryContainer,
    onSecondaryContainer = Color(0xFF0E3824),
    background = CampusBackground,
    surface = CampusSurface,
    surfaceVariant = Color(0xFFF1ECE6)
)

@Composable
fun CampusMealTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
