package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Data class representing an individual star in the cosmic night sky.
 */
data class CosmicStar(
    val xFraction: Float,
    val yFraction: Float,
    val baseRadius: Float,
    val maxRadius: Float,
    val baseAlpha: Float,
    val maxAlpha: Float,
    val speed: Float,
    val phase: Float,
    val tint: Color,
    val isFourPoint: Boolean
)

/**
 * Animated glowing night-sky background with twinkling, pulsing stars,
 * ethereal nebular glows, and deep cosmic black space.
 * Only active in dark mode.
 */
@Composable
fun StarrySkyBackground(
    modifier: Modifier = Modifier,
    starCount: Int = 90
) {
    // Generate static deterministic properties for stars so they don't jump on recomposition
    val stars = remember(starCount) {
        val random = Random(42) // Fixed seed for pleasing starry distribution
        val colors = listOf(
            Color(0xFFFFFFFF),       // Pure brilliant white
            Color(0xFFE0F2FE),       // Ice celestial blue
            Color(0xFFBAE6FD),       // Sapphire glint
            Color(0xFFDDD6FE),       // Lavender starlight
            Color(0xFFFEF3C7),       // Warm golden dwarf
            Color(0xFFA5F3FC)        // Aquamarine glow
        )

        List(starCount) { i ->
            val isProminent = i % 7 == 0
            val isFourPoint = i % 14 == 0

            val baseRadius = if (isProminent) 2.2f else if (i % 3 == 0) 1.5f else 0.9f
            val maxRadius = if (isProminent) 4.2f else if (i % 3 == 0) 2.6f else 1.6f
            val baseAlpha = if (isProminent) 0.35f else 0.15f
            val maxAlpha = if (isProminent) 0.95f else 0.75f
            val speed = 0.8f + random.nextFloat() * 1.6f
            val phase = random.nextFloat() * (2f * PI.toFloat())
            val tint = colors[random.nextInt(colors.size)]

            CosmicStar(
                xFraction = random.nextFloat(),
                yFraction = random.nextFloat(),
                baseRadius = baseRadius,
                maxRadius = maxRadius,
                baseAlpha = baseAlpha,
                maxAlpha = maxAlpha,
                speed = speed,
                phase = phase,
                tint = tint,
                isFourPoint = isFourPoint
            )
        }
    }

    // Infinite transition drives the smooth twinkling pulse
    val infiniteTransition = rememberInfiniteTransition(label = "StarTwinkleTransition")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "StarTwinkleTime"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 1. Draw subtle deep cosmic nebular glows
        drawCircle(
            color = Color(0xFF1E1B4B).copy(alpha = 0.28f),
            radius = width * 0.55f,
            center = Offset(width * 0.2f, height * 0.25f)
        )
        drawCircle(
            color = Color(0xFF1E3A8A).copy(alpha = 0.20f),
            radius = width * 0.65f,
            center = Offset(width * 0.85f, height * 0.70f)
        )
        drawCircle(
            color = Color(0xFF3B0764).copy(alpha = 0.18f),
            radius = width * 0.45f,
            center = Offset(width * 0.5f, height * 0.5f)
        )

        // 2. Render each twinkling star
        stars.forEach { star ->
            val cx = star.xFraction * width
            val cy = star.yFraction * height

            // Compute sinusoidal twinkle intensity based on speed and individual phase
            val progress = (sin((time * star.speed + star.phase).toDouble()).toFloat() + 1f) / 2f
            val currentRadius = star.baseRadius + (star.maxRadius - star.baseRadius) * progress
            val currentAlpha = star.baseAlpha + (star.maxAlpha - star.baseAlpha) * progress

            val starColor = star.tint.copy(alpha = currentAlpha)

            // Outer soft atmospheric glow for larger / prominent stars
            if (currentRadius > 1.8f) {
                drawCircle(
                    color = star.tint.copy(alpha = currentAlpha * 0.25f),
                    radius = currentRadius * 3.2f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = star.tint.copy(alpha = currentAlpha * 0.45f),
                    radius = currentRadius * 1.8f,
                    center = Offset(cx, cy)
                )
            }

            // Core brilliant point of the star
            drawCircle(
                color = starColor,
                radius = currentRadius,
                center = Offset(cx, cy)
            )

            // Distinctive 4-point celestial glint for brightest stars
            if (star.isFourPoint && progress > 0.4f) {
                val glintLength = currentRadius * 3.6f * progress
                val glintColor = starColor.copy(alpha = currentAlpha * 0.65f)

                // Horizontal beam
                drawLine(
                    color = glintColor,
                    start = Offset(cx - glintLength, cy),
                    end = Offset(cx + glintLength, cy),
                    strokeWidth = 1.0f
                )
                // Vertical beam
                drawLine(
                    color = glintColor,
                    start = Offset(cx, cy - glintLength),
                    end = Offset(cx, cy + glintLength),
                    strokeWidth = 1.0f
                )
            }
        }
    }
}
