package com.example.hazardx.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val HazardXColorScheme = darkColorScheme(

    primary = DeepNavy,
    onPrimary = SoftPink,

    secondary = DustyMauve,
    onSecondary = DeepCharcoal,

    tertiary = PowderBlue,
    onTertiary = DeepCharcoal,

    background = DeepCharcoal,
    onBackground = SoftPink,

    surface = SlateBlue,
    onSurface = SoftPink,

    surfaceVariant = DustyMauve,
    onSurfaceVariant = DeepCharcoal,

    error = DeepNavy,
    onError = SoftPink
)

@Composable
fun HazardXTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HazardXColorScheme,
        typography = HazardXTypography,
        content = content
    )
}