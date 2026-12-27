package com.hamidiqbal.quransalah.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CleanMinDarkPrimary,
    onPrimary = Color(0xFF0F1E0E),
    primaryContainer = CleanMinDarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFD8E7D1),
    secondary = Color(0xFFA8B5A5),
    onSecondary = Color(0xFF192218),
    secondaryContainer = Color(0xFF243022),
    onSecondaryContainer = Color(0xFFDCE5D8),
    tertiary = Color(0xFF86A789),
    background = CleanMinDarkBackground,
    onBackground = CleanMinDarkTextPrimary,
    surface = CleanMinDarkSurface,
    onSurface = CleanMinDarkTextPrimary,
    surfaceVariant = CleanMinDarkSurfaceVariant,
    onSurfaceVariant = CleanMinDarkTextSecondary,
    outline = CleanMinDarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = CleanMinPrimary,
    onPrimary = CleanMinOnPrimary,
    primaryContainer = CleanMinPrimaryContainer,
    onPrimaryContainer = CleanMinOnPrimaryContainer,
    secondary = CleanMinSecondary,
    onSecondary = CleanMinOnSecondary,
    secondaryContainer = CleanMinSecondaryContainer,
    onSecondaryContainer = CleanMinOnSecondaryContainer,
    tertiary = Color(0xFF4A7C43),
    background = CleanMinBackground,
    onBackground = CleanMinOnBackground,
    surface = CleanMinSurface,
    onSurface = CleanMinOnBackground,
    surfaceVariant = CleanMinSurfaceVariant,
    onSurfaceVariant = CleanMinTextSecondary,
    outline = CleanMinBorder
)

@Composable
fun QuranSalahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use intentional Islamic Emerald theme by default
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

// Backwards compatibility alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = QuranSalahTheme(darkTheme, dynamicColor, content)

