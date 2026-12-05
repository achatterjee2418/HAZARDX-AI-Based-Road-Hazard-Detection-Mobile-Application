package com.example.hazardx.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
// HazardX — Gradient Color Palette
// ============================================================

val DeepNavy = Color(0xFF0E1B48)
val DustyMauve = Color(0xFFC18DB4)
val SoftPink = Color(0xFFE2CAD8)
val PowderBlue = Color(0xFF87A7D0)
val SlateBlue = Color(0xFF27425D)
val DeepCharcoal = Color(0xFF0E1F2F)

// ============================================================
// Gradient
// ============================================================

val HazardGradientColors = listOf(
    DeepNavy,
    PowderBlue,
    SoftPink,
    DustyMauve,
    SlateBlue,
    DeepCharcoal
)

// ============================================================
// Semantic Colors
// ============================================================

val HazardPrimary = DeepNavy
val HazardSecondary = DustyMauve

val HazardTextPrimary = DeepCharcoal
val HazardTextSecondary = DeepCharcoal.copy(alpha = 0.70f)

val HazardSurface = SoftPink

val HazardSuccess = PowderBlue
val HazardWarning = DustyMauve
val HazardError = DeepNavy