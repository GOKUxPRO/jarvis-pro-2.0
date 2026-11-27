package com.jarvispro.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Brand palette from the JARVIS PRO 2.0 spec, plus a few semantic colors the spec does not name.
 * Screens must read colors from here or from MaterialTheme, never from raw hex values.
 */
object JarvisColors {
    val Background = Color(0xFF070B14)
    val SurfaceSecondary = Color(0xFF101827)
    val Primary = Color(0xFF00D9FF)
    val Secondary = Color(0xFF398BFF)
    val Accent = Color(0xFF9B72FF)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA5B2C5)

    /** Semantic: errors. Chosen to keep 4.5:1 contrast against Background. */
    val Error = Color(0xFFFF5C7A)

    /** Semantic: offline indicators. Decorative only; do not use for body text. */
    val Offline = Color(0xFF6B7790)

    /** Semantic: tinted fill behind user message bubbles. */
    val PrimaryContainer = Color(0xFF0A2E3D)

    /** Semantic: hairline borders on cards. */
    val Outline = Color(0xFF243247)
}

private val JarvisDarkColors = darkColorScheme(
    primary = JarvisColors.Primary,
    onPrimary = JarvisColors.Background,
    primaryContainer = JarvisColors.PrimaryContainer,
    onPrimaryContainer = JarvisColors.TextPrimary,
    secondary = JarvisColors.Secondary,
    onSecondary = JarvisColors.TextPrimary,
    tertiary = JarvisColors.Accent,
    onTertiary = JarvisColors.TextPrimary,
    error = JarvisColors.Error,
    onError = JarvisColors.Background,
    background = JarvisColors.Background,
    onBackground = JarvisColors.TextPrimary,
    surface = JarvisColors.Background,
    onSurface = JarvisColors.TextPrimary,
    surfaceVariant = JarvisColors.SurfaceSecondary,
    onSurfaceVariant = JarvisColors.TextSecondary,
    outline = JarvisColors.Outline,
    outlineVariant = JarvisColors.Outline,
)

/**
 * Dark theme is the default and currently the only scheme.
 * A light scheme is optional in the spec and is not implemented yet.
 */
@Composable
fun JarvisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JarvisDarkColors,
        content = content,
    )
}
