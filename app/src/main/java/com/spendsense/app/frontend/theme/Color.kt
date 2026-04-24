package com.spendsense.app.frontend.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Modern Interactive Color Palette
val PrimaryIndigo = Color(0xFF6366F1)
val PrimaryPurple = Color(0xFFA855F7)
val SecondaryEmerald = Color(0xFF10B981)
val SecondaryTeal = Color(0xFF06B6D4)
val AccentAmber = Color(0xFFF59E0B)
val ErrorRose = Color(0xFFF43F5E)

val BackgroundSlate = Color(0xFFF8FAFC)
val SurfaceWhite = Color(0xFFFFFFFF)
val TextDark = Color(0xFF0F172A)
val TextGray = Color(0xFF64748B)
val DividerLight = Color(0xFFE2E8F0)

// Interactive Gradients
val MainGradient = Brush.linearGradient(
    colors = listOf(PrimaryIndigo, PrimaryPurple)
)

val SuccessGradient = Brush.linearGradient(
    colors = listOf(SecondaryEmerald, SecondaryTeal)
)

val WarningGradient = Brush.linearGradient(
    colors = listOf(AccentAmber, Color(0xFFFB923C))
)

val ErrorGradient = Brush.linearGradient(
    colors = listOf(ErrorRose, Color(0xFFFB7185))
)

val GlassGradient = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.9f),
        Color.White.copy(alpha = 0.4f)
    )
)

// Legacy compatibility (mapping old names to new vibrant colors if needed)
val PrimaryBlue = PrimaryIndigo
val AccentGreen = SecondaryEmerald
val WarningRed = ErrorRose
val BackgroundGray = BackgroundSlate
val TextPrimary = TextDark
val TextSecondary = TextGray
