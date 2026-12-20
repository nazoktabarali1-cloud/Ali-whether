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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DryCleaning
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
import kotlin.math.roundToInt

// 6. Laundry Drying Index Card
@Composable
fun LaundryDryingCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    isPersian: Boolean
) {
    val rainProb = today?.precipitationProbability ?: 0
    var score = 100
    score -= (rainProb * 0.9).roundToInt()
    if (data.humidityPercent > 70) score -= 25 else if (data.humidityPercent > 50) score -= 10
    if (data.temperatureC < 10) score -= 20
    if (data.windSpeedKmh in 10.0..30.0) score += 10
    score = score.coerceIn(0, 100)

    val (status, color) = when {
        score >= 70 -> (if (isPersian) "مناسب برای خشک‌کردن لباس بیرون" else "Good for outdoor drying") to Color(0xFF66BB6A)
        score >= 40 -> (if (isPersian) "خشک‌شدن کند خواهد بود" else "Drying may be slow") to Color(0xFFFFCA28)
        else -> (if (isPersian) "توصیه می‌شود داخل خانه خشک کنید" else "Best to dry clothes indoors") to Color(0xFFEF5350)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.DryCleaning, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "شاخص خشک‌شدن لباس" else "Laundry Drying Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text("$score%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
                }
            }
            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// 7. Frost & Fog Risk Card
@Composable
fun FrostFogRiskCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    val spread = data.temperatureC - data.dewPointC
    val frostRisk = data.temperatureC <= 2.0
    val fogRisk = spread <= 2.5 && data.humidityPercent >= 80

    val (title, detail, color) = when {
        frostRisk -> Triple(
            if (isPersian) "ریسک یخ‌زدگی بالا" else "High Frost Risk",
            if (isPersian) "مراقب لغزندگی جاده و سرمازدگی گیاهان باشید." else "Watch for icy roads and protect plants.",
            Color(0xFF4FC3F7)
        )
        fogRisk -> Triple(
            if (isPersian) "احتمال تشکیل مه" else "Fog Risk",
            if (isPersian) "دما نزدیک نقطه شبنم است؛ کاهش دید محتمل است." else "Temperature is near dew point; low visibility possible.",
            Color(0xFFFFCA28)
        )
        else -> Triple(
            if (isPersian) "بدون خطر مه یا یخ‌زدگی" else "Low Frost & Fog Risk",
            if (isPersian) "شرایط دید و سطح معابر در وضعیت عادی است." else "Normal road and visibility conditions expected.",
            Color(0xFF66BB6A)
        )
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// 8. Pollutant Breakdown Card (PM2.5 & PM10 bars)
@Composable
fun PollutantBreakdownCard(
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    if (airQuality == null) return

    val pm25Ratio = (airQuality.pm25 / 100.0).toFloat().coerceIn(0.05f, 1f)
    val pm10Ratio = (airQuality.pm10 / 150.0).toFloat().coerceIn(0.05f, 1f)

    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Air, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = if (isPersian) "تفکیک ذرات آلاینده" else "Pollutant Breakdown",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            PollutantRow("PM2.5", "${airQuality.pm25.roundToInt()} µg/m³", pm25Ratio, if (airQuality.pm25 > 35) Color(0xFFEF5350) else Color(0xFF66BB6A))
            PollutantRow("PM10", "${airQuality.pm10.roundToInt()} µg/m³", pm10Ratio, if (airQuality.pm10 > 50) Color(0xFFFFCA28) else Color(0xFF4FC3F7))
        }
    }
}

@Composable
private fun PollutantRow(name: String, value: String, ratio: Float, color: Color) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(name, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(52.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.09f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(color)
                )
            }
            Text(value, style = MaterialTheme.typography.labelSmall, color = color, modifier = Modifier.width(68.dp))
        }
    }
}

// 9. Sleep & Room Ventilation Card
@Composable
fun SleepVentilationCard(
    data: CurrentWeather,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    val aqi = airQuality?.europeanAqi ?: 0
    val (advice, color) = when {
        aqi > 65 -> (if (isPersian) "پنجره‌ها را بسته نگه دارید (آلودگی هوا)" else "Keep windows closed (air pollution)") to Color(0xFFEF5350)
        data.temperatureC in 16.0..23.0 && data.humidityPercent in 30..65 -> (if (isPersian) "تهویه طبیعی با بازگذاشتن پنجره عالی است" else "Great night for natural window ventilation") to Color(0xFF66BB6A)
        data.temperatureC < 12.0 -> (if (isPersian) "هوای بیرون سرد است؛ تهویه کوتاه انجام دهید" else "Chilly outside; ventilate briefly") to Color(0xFF4FC3F7)
        else -> (if (isPersian) "پنجره‌ها بسته و استفاده از تهویه مناسب‌تر است" else "Keep windows closed and use AC/fan") to Color(0xFFFFCA28)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isPersian) "تهویه اتاق و خواب" else "Sleep & Ventilation",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// 10. Best Days of Forecast Summary Card
@Composable
fun BestDaysSummaryCard(
    daily: List<DailyForecastItem>,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    if (daily.isEmpty()) return

    val bestDays = daily.sortedBy { day ->
        val tempPenalty = kotlin.math.abs(((day.maxTempC + day.minTempC) / 2.0) - 21.0)
        val rainPenalty = day.precipitationProbability * 0.25
        tempPenalty + rainPenalty
    }.take(3)

    val unit = if (useFahrenheit) "°F" else "°C"

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = MaterialTheme.colorScheme.primary) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = if (isPersian) "بهترین روزهای پیش رو" else "Best Days Ahead",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            bestDays.forEach { day ->
                val maxVal = if (useFahrenheit) (day.maxTempC * 9.0 / 5.0) + 32.0 else day.maxTempC
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(day.dateLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${maxVal.roundToInt()}$unit  •  ${day.precipitationProbability}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
