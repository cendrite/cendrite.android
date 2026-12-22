package com.cendrite.presentation.common.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalCendriteColors = staticCompositionLocalOf { DarkColors }

object CendriteTheme {
    val colors: CendriteColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCendriteColors.current
}

@Composable
fun CendriteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(colorScheme = toColorScheme(colors), typography = Typography) {
        CompositionLocalProvider(
            LocalCendriteColors provides colors,
            LocalContentColor provides colors.fg,
            content = content,
        )
    }
}

private fun toColorScheme(colors: CendriteColors): ColorScheme {
    val base = if (colors.isDark) darkColorScheme() else lightColorScheme()

    return base.copy(
        primary = colors.accent,
        onPrimary = colors.fgOnAccent,
        primaryContainer = colors.accentSoft,
        onPrimaryContainer = colors.accentSoftFg,
        background = colors.canvas,
        onBackground = colors.fg,
        surface = colors.surface,
        onSurface = colors.fg,
        surfaceVariant = colors.overlay,
        onSurfaceVariant = colors.fgSubtle,
        outline = colors.lineStrong,
        outlineVariant = colors.line,
        error = colors.danger,
        onError = colors.fgOnAccent,
        scrim = colors.scrim,
    )
}
