package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

val SalonShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LarasSalonTheme(
    preset: SalonThemePreset = SalonThemePreset.MAKARIZO,
    appearanceMode: ThemeAppearanceMode = ThemeAppearanceMode.LIGHT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (appearanceMode) {
        ThemeAppearanceMode.SYSTEM -> systemDark
        ThemeAppearanceMode.LIGHT -> false
        ThemeAppearanceMode.DARK -> true
    }
    val colorScheme = remember(preset, useDark) { buildColorScheme(preset, useDark) }
    val extendedColors = remember(preset, useDark) { buildExtendedColors(preset, useDark) }

    CompositionLocalProvider(LocalSalonColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = SalonShapes,
            content = content
        )
    }
}
