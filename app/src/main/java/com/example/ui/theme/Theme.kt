package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

fun parseHexColor(hex: String, fallback: Color = EmeraldPrimary): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        fallback
    }
}

@Composable
fun WaferTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColorHex: String = "#10B981",
    content: @Composable () -> Unit
) {
    val primaryAccent = parseHexColor(accentColorHex, EmeraldPrimary)

    val darkColorScheme = darkColorScheme(
        primary = primaryAccent,
        onPrimary = Color.White,
        primaryContainer = primaryAccent.copy(alpha = 0.35f),
        onPrimaryContainer = Color.White,
        secondary = primaryAccent,
        onSecondary = Color.White,
        secondaryContainer = primaryAccent.copy(alpha = 0.2f),
        onSecondaryContainer = Color.White,
        tertiary = GoldAccent,
        background = DarkBackground,
        onBackground = DarkTextPrimary,
        surface = DarkSurface,
        onSurface = DarkTextPrimary,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkTextSecondary,
        outline = primaryAccent.copy(alpha = 0.5f),
        error = RedAlert,
        onError = Color.White
    )

    val lightColorScheme = lightColorScheme(
        primary = primaryAccent,
        onPrimary = Color.White,
        primaryContainer = primaryAccent.copy(alpha = 0.22f),
        onPrimaryContainer = LightTextPrimary,
        secondary = primaryAccent,
        onSecondary = Color.White,
        secondaryContainer = primaryAccent.copy(alpha = 0.12f),
        onSecondaryContainer = LightTextPrimary,
        tertiary = GoldAccent,
        background = LightBackground,
        onBackground = LightTextPrimary,
        surface = LightSurface,
        onSurface = LightTextPrimary,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightTextSecondary,
        outline = primaryAccent.copy(alpha = 0.4f),
        error = RedAlert,
        onError = Color.White
    )

    val colorScheme = if (darkTheme) darkColorScheme else lightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
