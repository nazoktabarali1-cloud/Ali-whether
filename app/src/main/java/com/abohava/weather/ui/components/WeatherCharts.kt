package com.abohava.weather.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.abohava.weather.data.AirQualityData
import com.abohava.weather.data.HourlyForecastItem
import kotlin.math.roundToInt

@Composable
fun WeatherChartsSection(
    hourly: List<HourlyForecastItem>,
    airQuality: AirQualityData?,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    if (hourly.size < 2) return

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (isPersian) "نمودارهای پیش‌بینی ۲۴ ساعته" else "24-Hour Forecast Charts",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        val temps = hourly.map { if (useFahrenheit) (it.temperatureC * 9.0 / 5.0) + 32.0 else it.temperatureC }
        val unit = if (useFahrenheit) "°F" else "°C"
        LineChartCard(
            title = if (isPersian) "روند دما" else "Temperature Trend",
            values = temps,
            minLabel = "${temps.minOrNull()?.roundToInt() ?: 0}$unit",
            maxLabel = "${temps.maxOrNull()?.roundToInt() ?: 0}$unit",
            startTime = hourly.first().timeLabel,
            endTime = hourly.last().timeLabel
        )

        PrecipitationBarChartCard(
            title = if (isPersian) "احتمال بارش (%)" else "Precipitation Probability (%)",
            hourly = hourly
        )

        val winds = hourly.map { it.windSpeedKmh }
        LineChartCard(
            title = if (isPersian) "روند سرعت باد" else "Wind Speed Trend",
            values = winds,
            minLabel = "${winds.minOrNull()?.roundToInt() ?: 0} km/h",
            maxLabel = "${winds.maxOrNull()?.roundToInt() ?: 0} km/h",
            startTime = hourly.first().timeLabel,
            endTime = hourly.last().timeLabel
        )

        if (airQuality != null && airQuality.hourlyAqi.size >= 2) {
            val aqiVals = airQuality.hourlyAqi
            LineChartCard(
                title = if (isPersian) "روند کیفیت هوا (AQI)" else "Air Quality Trend (AQI)",
                values = aqiVals,
                minLabel = "${aqiVals.minOrNull()?.roundToInt() ?: 0}",
                maxLabel = "${aqiVals.maxOrNull()?.roundToInt() ?: 0}",
                startTime = "00:00",
                endTime = "23:00"
            )
        }
    }
}

@Composable
private fun LineChartCard(
    title: String,
    values: List<Double>,
    minLabel: String,
    maxLabel: String,
    startTime: String,
    endTime: String
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "$minLabel - $maxLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
                    val minVal = values.minOrNull() ?: 0.0
                    val maxVal = values.maxOrNull() ?: 1.0
                    val range = (maxVal - minVal).takeIf { it > 0.01 } ?: 1.0
                    val padY = 10f
                    val chartH = size.height - padY * 2
                    val stepX = size.width / (values.size - 1).coerceAtLeast(1)

                    drawLine(
                        color = gridColor,
                        start = Offset(0f, padY),
                        end = Offset(size.width, padY),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, size.height - padY),
                        end = Offset(size.width, size.height - padY),
                        strokeWidth = 1f
                    )

                    val path = Path()
                    values.forEachIndexed { index, value ->
                        val x = index * stepX
                        val norm = ((value - minVal) / range).toFloat()
                        val y = (size.height - padY) - (norm * chartH)
                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                    }

                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = startTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = endTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PrecipitationBarChartCard(
    title: String,
    hourly: List<HourlyForecastItem>
) {
    val barColor = MaterialTheme.colorScheme.primary
    val bgBarColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                val maxProb = hourly.maxOfOrNull { it.precipitationProbability } ?: 0
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "Max $maxProb%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                ) {
                    val count = hourly.size
                    val slotW = size.width / count
                    val barW = slotW * 0.62f

                    hourly.forEachIndexed { index, item ->
                        val left = index * slotW + (slotW - barW) / 2f
                        drawRect(
                            color = bgBarColor,
                            topLeft = Offset(left, 0f),
                            size = Size(barW, size.height)
                        )
                        val ratio = (item.precipitationProbability.coerceIn(0, 100)) / 100f
                        val barH = size.height * ratio
                        if (barH > 0f) {
                            drawRect(
                                color = barColor,
                                topLeft = Offset(left, size.height - barH),
                                size = Size(barW, barH)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = hourly.first().timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = hourly.last().timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
