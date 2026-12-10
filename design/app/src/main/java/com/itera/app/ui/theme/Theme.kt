package com.itera.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.itera.app.model.ThemeMode

object Itera {
    val colors: IteraColors
        @Composable get() = LocalIteraColors.current
    val type: IteraType
        @Composable get() = LocalIteraType.current
}

@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark, ThemeMode.Black -> true
}

/** Black is a dark theme with the original neutral palette. */
fun ThemeMode.isBlack(): Boolean = this == ThemeMode.Black

/** [black] picks the Black palette for a dark theme; always-dark surfaces inherit it from the active palette. */
@Composable
fun IteraTheme(dark: Boolean = isSystemInDarkTheme(), black: Boolean = LocalIteraColors.current.isBlack, content: @Composable () -> Unit) {
    val reduced = rememberReduceMotion()
    val colors = when {
        dark && black -> BlackColors
        dark -> DarkColors
        else -> LightColors
    }
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent, background = colors.bg, onBackground = colors.ink,
            primaryContainer = colors.accentSoft, onPrimaryContainer = colors.onAccentSoft,
            surface = colors.surface, onSurface = colors.ink, surfaceVariant = colors.surface2, onSurfaceVariant = colors.ink2,
            surfaceContainer = colors.surface, surfaceContainerLow = colors.surface, surfaceContainerHigh = colors.surface,
            surfaceContainerHighest = colors.surface2, outline = colors.line, outlineVariant = colors.line,
            secondary = colors.accent, onSecondary = colors.onAccent, error = colors.danger, scrim = colors.scrim,
        )
    } else {
        lightColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent, background = colors.bg, onBackground = colors.ink,
            primaryContainer = colors.accentSoft, onPrimaryContainer = colors.onAccentSoft,
            surface = colors.surface, onSurface = colors.ink, surfaceVariant = colors.surface2, onSurfaceVariant = colors.ink2,
            surfaceContainer = colors.surface, surfaceContainerLow = colors.surface, surfaceContainerHigh = colors.surface,
            surfaceContainerHighest = colors.surface2, outline = colors.line, outlineVariant = colors.line,
            secondary = colors.accent, onSecondary = colors.onAccent, error = colors.danger, scrim = colors.scrim,
        )
    }
    val type = rememberIteraType()
    CompositionLocalProvider(LocalIteraColors provides colors, LocalIteraType provides type, LocalReduceMotion provides reduced) {
        MaterialTheme(
            colorScheme = scheme,
            typography = androidx.compose.material3.Typography(
                bodyLarge = type.body, bodyMedium = type.bodySmall, bodySmall = type.caption,
                labelLarge = type.label, titleLarge = type.headline, headlineLarge = type.display
            ),
            content = content
        )
    }
}
