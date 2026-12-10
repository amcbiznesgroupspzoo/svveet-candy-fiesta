package com.Caksata5.Xumfip.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FiestaColorScheme = lightColorScheme(
    primary = FiestaPrimary,
    onPrimary = TextOnAccent,
    primaryContainer = FiestaSurfaceSunken,
    onPrimaryContainer = TextPrimary,
    secondary = FiestaSecondary,
    onSecondary = TextOnAccent,
    secondaryContainer = FiestaSurfaceAlt,
    onSecondaryContainer = TextPrimary,
    tertiary = StarGold,
    onTertiary = TextPrimary,
    background = FiestaBackground,
    onBackground = TextPrimary,
    surface = FiestaSurface,
    onSurface = TextPrimary,
    surfaceVariant = FiestaSurfaceAlt,
    onSurfaceVariant = TextSecondary,
    outline = FiestaSurfaceSunken,
    error = FiestaDanger,
    onError = TextOnAccent
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FiestaColorScheme,
        typography = FiestaTypography,
        content = content
    )
}
