package com.example.ledger

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCEBE6),
    onPrimaryContainer = Color(0xFF00201D),
    background = Color(0xFFF4F7F6),
    onBackground = Color(0xFF161C1B),
    surface = Color.White,
    onSurface = Color(0xFF161C1B),
    surfaceVariant = Color(0xFFE3ECEA),
    onSurfaceVariant = Color(0xFF55615F),
    outlineVariant = Color(0xFFD0DAD8)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4FD1C5),
    onPrimary = Color(0xFF003732),
    primaryContainer = Color(0xFF004F49),
    onPrimaryContainer = Color(0xFFB2F0E8),
    background = Color(0xFF0F1413),
    onBackground = Color(0xFFE1E8E6),
    surface = Color(0xFF182020),
    onSurface = Color(0xFFE1E8E6),
    surfaceVariant = Color(0xFF2A3534),
    onSurfaceVariant = Color(0xFFA9B6B3),
    outlineVariant = Color(0xFF3A4745)
)

@Composable
fun HisabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}

/** Semantic colours: red = I owe, green = I will receive. */
object Pal {
    val pay: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFFFF8A80) else Color(0xFFB91C1C)
    val get: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF7DDB9A) else Color(0xFF15803D)
}
