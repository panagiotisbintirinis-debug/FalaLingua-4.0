package com.falalingua.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// FalaLingua Mockup Brand Palette (Turquoise-Teal + Warm Coral + Deep Ocean Navy)
val BrandTeal = Color(0xFF0E9AA7)
val BrandCoral = Color(0xFFF26B4E)
val BrandNavy = Color(0xFF154C79)
val BrandCream = Color(0xFFFAF8F5)

private val LightColors = lightColorScheme(
    primary = BrandTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0F0F4),
    onPrimaryContainer = Color(0xFF00363D),
    secondary = BrandNavy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E4F5),
    onSecondaryContainer = Color(0xFF0B2545),
    tertiary = BrandCoral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBD2),
    onTertiaryContainer = Color(0xFF3E0A00),
    background = BrandCream,
    onBackground = Color(0xFF191C1D),
    surface = BrandCream,
    onSurface = Color(0xFF191C1D),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF1EFEA)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5AD5E2),
    onPrimary = Color(0xFF00363D),
    primaryContainer = Color(0xFF004F58),
    onPrimaryContainer = Color(0xFFD0F0F4),
    secondary = Color(0xFFA4C9F5),
    onSecondary = Color(0xFF0B2545),
    secondaryContainer = Color(0xFF1E3C61),
    onSecondaryContainer = Color(0xFFD6E4F5),
    tertiary = Color(0xFFFFB4A1),
    onTertiary = Color(0xFF5D1808),
    tertiaryContainer = Color(0xFF832A16),
    onTertiaryContainer = Color(0xFFFFDBD2)
)

@Composable
fun FalaLinguaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
