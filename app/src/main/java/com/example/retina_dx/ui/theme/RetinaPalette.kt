package com.example.retina_dx.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Standalone medical-tech palette for RETINA-DX screens.
 * Kept separate from the auto-generated Theme.kt so nothing existing is touched.
 */
object RetinaPalette {
    val Background = Color(0xFF0A0E1A)
    val Surface = Color(0xFF141A2B)
    val SurfaceElevated = Color(0xFF1B2338)
    val Border = Color(0xFF2A3350)

    val TextPrimary = Color(0xFFF3F5F9)
    val TextSecondary = Color(0xFF94A0BC)
    val TextMuted = Color(0xFF5F6B85)

    val AccentBlue = Color(0xFF4F7CFF)
    val AccentTeal = Color(0xFF2DD4BF)
    val AccentPurple = Color(0xFF8B6BF2)

    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFF5A524)
    val Danger = Color(0xFFF3616C)

    val GradientStart = AccentBlue
    val GradientEnd = AccentPurple
}
