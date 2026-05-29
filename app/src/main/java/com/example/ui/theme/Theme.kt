package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00BCD4),      // Vibrant Cyan
    onPrimary = Color(0xFF00222B),
    primaryContainer = Color(0xFF004D5A),
    onPrimaryContainer = Color(0xFFE0F7FA),
    
    secondary = Color(0xFF26A69A),    // Ocean Teal
    onSecondary = Color(0xFF00201C),
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = Color(0xFFE0F2F1),

    tertiary = Color(0xFFFF7043),     // Warm Coral Accent
    onTertiary = Color(0xFF430E00),
    tertiaryContainer = Color(0xFF801A00),
    onTertiaryContainer = Color(0xFFFFDBD1),

    background = Color(0xFF0C1921),   // Midnight Ocean Depth
    onBackground = Color(0xFFE1E7EA),
    surface = Color(0xFF13232F),      // Deep Surface slate
    onSurface = Color(0xFFECEFF1),
    surfaceVariant = Color(0xFF223644),
    onSurfaceVariant = Color(0xFFB0BEC5),

    outline = Color(0xFF557182),
    error = Color(0xFFEF5350),
    onError = Color(0xFF620002)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF006D80),     // Ocean Blue
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB2EBF2),
    onPrimaryContainer = Color(0xFF002027),
    
    secondary = Color(0xFF00695C),   // Forest Teal
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF80CBC4),
    onSecondaryContainer = Color(0xFF00201A),

    tertiary = Color(0xFFBF360C),    // Deep Coral
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFCCBC),
    onTertiaryContainer = Color(0xFF3E0C00),

    background = Color(0xFFF4F7F9),  // Pure Coastal Breeze
    onBackground = Color(0xFF172024),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF172024),
    surfaceVariant = Color(0xFFECEFF1),
    onSurfaceVariant = Color(0xFF455A64),

    outline = Color(0xFF78909C),
    error = Color(0xFFD32F2F),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun OceanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
