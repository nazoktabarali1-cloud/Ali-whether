package com.abohava.weather.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.abohava.weather.data.AirQualityData
import com.abohava.weather.data.CurrentWeather
import com.abohava.weather.data.DailyForecastItem
import com.abohava.weather.data.HistoricalDayItem
import kotlin.math.abs
import kotlin.math.roundToInt

// 1. Barometric Pressure Trend Card
@Composable
fun BarometricTrendCard(
    pressureHpa: Double,
    isPersian: Boolean
) {
    val (status, hint, accent) = when {
        pressureHpa >= 1020.0 -> Triple(
            if (isPersian) "پرفشار (پایدار)" else "High (Stable)",
            if (isPersian) "احتمال آسمان صاف و هوای پایدار بالاست." else "Clear skies and stable weather are likely.",
            Color(0xFF66BB6A)
        )
        pressureHpa <= 1005.0 -> Triple(
            if (isPersian) "کم‌فشار (ناپایدار)" else "Low (Unstable)",
            if (isPersian) "احتمال افزایش ابر، باد یا بارش وجود دارد." else "Cloudiness, wind, or precipitation is possible.",
            Color(0xFFFF7043)
        )
        else -> Triple(
            if (isPersian) "فشار متعادل" else "Normal Pressure",
            if (isPersian) "تغییر ناگهانی جوی در کوتاه‌مدت بعید است." else "Sudden weather shifts are unlikely soon.",
            MaterialTheme.colorScheme.primary
        )
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = accent) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "تحلیل فشار هوا" else "Barometric Trend",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "${pressureHpa.roundToInt()} hPa",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }
            Text(text = status, style = MaterialTheme.typography.labelLarge, color = Color.White)
            Text(text = hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// 2. Car Wash Index Card
@Composable
fun CarWashIndexCard(
    daily: List<DailyForecastItem>,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    val maxRainNext3Days = daily.take(3).maxOfOrNull { it.precipitationProbability } ?: 0
    val pm10 = airQuality?.pm10 ?: 0.0
    var score = 100
    score -= (maxRainNext3Days * 0.7).roundToInt()
    if (pm10 > 80) score -= 25 else if (pm10 > 45) score -= 10
    score = score.coerceIn(0, 100)

    val (label, color) = when {
        score >= 75 -> (if (isPersian) "عالی برای شست‌وشو" else "Great for a wash") to Color(0xFF66BB6A)
        score >= 45 -> (if (isPersian) "متوسط" else "Moderate") to Color(0xFFFFCA28)
        else -> (if (isPersian) "بهتر است صبر کنید" else "Better to wait") to Color(0xFFEF5350)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "شاخص کارواش" else "Car Wash Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(text = "$score / 100", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(score / 100f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(color)
                )
            }
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// 3. Photography Golden Hour Card
@Composable
fun GoldenHourPhotoCard(
    today: DailyForecastItem?,
    isPersian: Boolean
) {
    if (today == null || today.sunriseTime.isBlank() || today.sunsetTime.isBlank()) return

    val sunriseMin = parseHhMm(today.sunriseTime)
    val sunsetMin = parseHhMm(today.sunsetTime)
    val morningGoldenEnd = formatHhMm(sunriseMin + 60)
    val eveningGoldenStart = formatHhMm(sunsetMin - 60)
    val eveningBlueStart = formatHhMm(sunsetMin + 10)
    val eveningBlueEnd = formatHhMm(sunsetMin + 40)

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = Color(0xFFFFCA28)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color(0xFFFFCA28), modifier = Modifier.size(20.dp))
                Text(
                    text = if (isPersian) "ساعت طلایی عکاسی" else "Golden Hour",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isPersian) "ساعت طلایی صبح" else "Morning Golden", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text("${today.sunriseTime} - $morningGoldenEnd", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFFE082))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isPersian) "ساعت طلایی عصر" else "Evening Golden", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text("$eveningGoldenStart - ${today.sunsetTime}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFFB74D))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isPersian) "ساعت آبی عصر" else "Evening Blue", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text("$eveningBlueStart - $eveningBlueEnd", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF81D4FA))
                }
            }
        }
    }
}

// 4. Running & Cardio Score Card
@Composable
fun RunningScoreCard(
    data: CurrentWeather,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    var score = 10
    if (data.temperatureC < 5 || data.temperatureC > 30) score -= 3
    else if (data.temperatureC < 10 || data.temperatureC > 25) score -= 1
    if (data.windSpeedKmh > 35) score -= 3 else if (data.windSpeedKmh > 20) score -= 1
    if (data.humidityPercent > 80) score -= 2
    if (data.weatherCode in 51..99) score -= 3
    val aqi = airQuality?.europeanAqi ?: 0
    if (aqi > 80) score -= 4 else if (aqi > 50) score -= 2
    score = score.coerceIn(1, 10)

    val (advice, color) = when {
        score >= 8 -> (if (isPersian) "شرایط عالی برای دویدن و تمرین بیرون" else "Ideal conditions for outdoor running") to Color(0xFF66BB6A)
        score >= 5 -> (if (isPersian) "قابل‌قبول؛ آب کافی همراه داشته باشید" else "Decent; stay hydrated") to Color(0xFFFFCA28)
        else -> (if (isPersian) "بهتر است تمرین را داخل سالن انجام دهید" else "Better suited for indoor workout") to Color(0xFFEF5350)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.DirectionsRun, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "شاخص دویدن" else "Running Score",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(text = "$score / 10", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
                }
            }
            Text(text = advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// 5. Temperature Delta vs Yesterday Card
@Composable
fun TempDeltaBadgeCard(
    today: DailyForecastItem?,
    historyItems: List<HistoricalDayItem>,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    val yesterday = historyItems.firstOrNull() ?: return
    if (today == null) return

    val diffC = today.maxTempC - yesterday.maxTempC
    val absDiff = if (useFahrenheit) abs(diffC * 9.0 / 5.0) else abs(diffC)
    val unit = if (useFahrenheit) "°F" else "°C"
    val color = when {
        diffC >= 1.0 -> Color(0xFFFF8A65)
        diffC <= -1.0 -> Color(0xFF4FC3F7)
        else -> Color(0xFF81C784)
    }

    val message = when {
        diffC >= 1.0 -> if (isPersian) "امروز حدود ${absDiff.roundToInt()}$unit گرم‌تر از دیروز است" else "Today is about ${absDiff.roundToInt()}$unit warmer than yesterday"
        diffC <= -1.0 -> if (isPersian) "امروز حدود ${absDiff.roundToInt()}$unit سردتر از دیروز است" else "Today is about ${absDiff.roundToInt()}$unit cooler than yesterday"
        else -> if (isPersian) "دمای بیشینه امروز تقریباً مثل دیروز است" else "Today's high is similar to yesterday"
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            Text(text = message, style = MaterialTheme.typography.bodySmall, color = Color.White)
        }
    }
}

private fun parseHhMm(value: String): Int {
    val parts = value.split(":")
    if (parts.size < 2) return 0
    return (parts[0].toIntOrNull() ?: 0) * 60 + (parts[1].toIntOrNull() ?: 0)
}

private fun formatHhMm(totalMinutes: Int): String {
    val safe = ((totalMinutes % 1440) + 1440) % 1440
    val h = safe / 60
    val m = safe % 60
    return String.format("%02d:%02d", h, m)
}
