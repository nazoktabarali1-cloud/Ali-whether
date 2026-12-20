package com.abohava.weather.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.sin

@Composable
fun WeatherEffectOverlay(
    weatherCode: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier
) {
    val isRain = weatherCode in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
    val isSnow = weatherCode in listOf(71, 73, 75, 77, 85, 86)
    val isClearSun = isDay && (weatherCode == 0 || weatherCode == 1)

    if (!isRain && !isSnow && !isClearSun) return

    val transition = rememberInfiniteTransition(label = "weather_anim")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isRain) 1200 else 3200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    Canvas(modifier = modifier) {
        if (isRain) {
            val dropCount = 26
            for (i in 0 until dropCount) {
                val xRatio = ((i * 37) % 100) / 100f
                val speedOffset = (i % 5) * 0.17f
                val yRatio = (progress + speedOffset) % 1f
                val startX = xRatio * size.width
                val startY = yRatio * size.height
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(startX, startY),
                    end = Offset(startX - 4f, startY + 18f),
                    strokeWidth = 2.2f
                )
            }
        } else if (isSnow) {
            val flakeCount = 24
            for (i in 0 until flakeCount) {
                val baseX = ((i * 43) % 100) / 100f
                val drift = sin((progress * 6.283f + i).toDouble()).toFloat() * 10f
                val yRatio = (progress + (i * 0.11f)) % 1f
                drawCircle(
                    color = Color.White.copy(alpha = 0.42f),
                    radius = (3f + (i % 3)),
                    center = Offset(baseX * size.width + drift, yRatio * size.height)
                )
            }
        } else if (isClearSun) {
            val pulse = 0.85f + 0.15f * sin((progress * 6.283f).toDouble()).toFloat()
            drawCircle(
                color = Color(0xFFFFE082).copy(alpha = 0.18f),
                radius = size.minDimension * 0.45f * pulse,
                center = Offset(size.width * 0.18f, size.height * 0.22f)
            )
        }
    }
}
