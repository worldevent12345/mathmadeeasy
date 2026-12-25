package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Electric Indigo & Sapphire Blue
val MathBlueLight = Color(0xFF2563EB)
val MathBlueDark = Color(0xFF60A5FA)
val MathIndigoLight = Color(0xFF4F46E5)
val MathIndigoDark = Color(0xFF818CF8)

// Secondary Royal Purple & Luminous Orchid
val MathPurpleLight = Color(0xFF7C3AED)
val MathPurpleDark = Color(0xFFA78BFA)
val MathVioletLight = Color(0xFF6D28D9)
val MathVioletDark = Color(0xFFC084FC)

// Tertiary Cyan & Aqua Glow
val MathCyanLight = Color(0xFF0284C7)
val MathCyanDark = Color(0xFF38BDF8)
val NeonCyan = Color(0xFF06B6D4)

// Background & Surface
val BackgroundLight = Color(0xFFF8FAFC)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1F5F9)

val BackgroundDark = Color(0xFF030712) // Pure midnight starry sky black
val SurfaceDark = Color(0xFF0F172A).copy(alpha = 0.92f) // Sleek translucent dark slate
val SurfaceVariantDark = Color(0xFF1E293B).copy(alpha = 0.85f)

// Accent badges & states
val EmeraldGreen = Color(0xFF10B981)
val EmeraldLight = Color(0xFFD1FAE5)
val GoldYellow = Color(0xFFF59E0B)
val GoldAmber = Color(0xFFD97706)
val RoseRed = Color(0xFFF43F5E)
val DeepViolet = Color(0xFF2E1065)

// Gradients for graceful, eye-catching UI cards
val HeroGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF1E1B4B), Color(0xFF1E3A8A), Color(0xFF0F172A))
)

val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF2563EB), Color(0xFF7C3AED))
)

val CyanPurpleGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF06B6D4), Color(0xFF6366F1), Color(0xFF8B5CF6))
)

val GoldenGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFF59E0B), Color(0xFFEF4444))
)

val CardGlowBorder = Brush.linearGradient(
    colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.5f), Color(0xFFA78BFA).copy(alpha = 0.5f))
)
