package com.abohava.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Phishing
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.abohava.weather.data.CurrentWeather
import com.abohava.weather.data.DailyForecastItem
import kotlin.math.roundToInt

// 16. Dehydration Risk & Water Intake Card
@Composable
fun DehydrationRiskCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    val baseLiters = when {
        data.temperatureC >= 35.0 -> 3.5
        data.temperatureC >= 28.0 -> 2.8
        data.temperatureC >= 20.0 -> 2.2
        else -> 1.8
    }
    val dryBonus = if (data.humidityPercent < 30) 0.4 else 0.0
    val targetLiters = baseLiters + dryBonus

    val (riskLabel, color) = when {
        data.temperatureC >= 33.0 && data.humidityPercent < 40 -> (if (isPersian) "ریسک کم‌آبی بالا" else "High dehydration risk") to Color(0xFFEF5350)
        data.temperatureC >= 26.0 -> (if (isPersian) "ریسک متوسط" else "Moderate risk") to Color(0xFFFFCA28)
        else -> (if (isPersian) "ریسک پایین" else "Low risk") to Color(0xFF4FC3F7)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.LocalDrink, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "نیاز تقریبی به آب" else "Hydration Target",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = riskLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "~${String.format("%.1f", targetLiters)} L",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}

// 17. Fishing Activity Index Card
@Composable
fun FishingActivityCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    var score = 70
    if (data.pressureHpa in 1010.0..1020.0) score += 20
    else if (data.pressureHpa < 1002.0) score -= 20
    if (data.windSpeedKmh in 5.0..18.0) score += 10
    else if (data.windSpeedKmh >= 35.0) score -= 25
    if (data.weatherCode in 95..99) score -= 45
    score = score.coerceIn(0, 100)

    val (label, color) = when {
        score >= 75 -> (if (isPersian) "فعالیت عالی (بهترین زمان: سپیده‌دم/غروب)" else "High activity (best at dawn/dusk)") to Color(0xFF66BB6A)
        score >= 45 -> (if (isPersian) "متوسط" else "Moderate activity") to Color(0xFFFFCA28)
        else -> (if (isPersian) "فعالیت کم یا ناایمن" else "Low or unsafe conditions") to Color(0xFFEF5350)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Phishing, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص ماهیگیری" else "Fishing Activity",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "$score%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 18. Approximate Sunburn Timer Card
@Composable
fun SunburnTimerCard(
    uvIndex: Double,
    isDay: Boolean,
    isPersian: Boolean
) {
    val (minutesText, tip, color) = when {
        !isDay || uvIndex < 2.0 -> Triple(
            if (isPersian) "امن" else "Safe",
            if (isPersian) "در حال حاضر خطر آفتاب‌سوختگی ناچیز است." else "Minimal UV risk right now.",
            Color(0xFF66BB6A)
        )
        uvIndex < 5.0 -> Triple(
            "~45-60 min",
            if (isPersian) "برای قرارگیری طولانی از ضدآفتاب استفاده کنید." else "Use sunscreen for extended stays.",
            Color(0xFFFFCA28)
        )
        uvIndex < 8.0 -> Triple(
            "~20-35 min",
            if (isPersian) "کلاه، عینک و ضدآفتاب SPF30+ توصیه می‌شود." else "Hat, sunglasses, and SPF30+ advised.",
            Color(0xFFFF8A65)
        )
        else -> Triple(
            "~10-20 min",
            if (isPersian) "تابش بسیار شدید؛ از سایه و ضدآفتاب SPF50+ استفاده کنید." else "Very strong UV; seek shade and use SPF50+.",
            Color(0xFFEF5350)
        )
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "زمان تقریبی آفتاب‌سوختگی" else "Sunburn Risk Timer",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = minutesText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 19. Indoor Humidity Comfort Card
@Composable
fun IndoorHumidityComfortCard(
    humidityPercent: Int,
    isPersian: Boolean
) {
    val (status, tip, color) = when {
        humidityPercent < 30 -> Triple(
            if (isPersian) "خیلی خشک" else "Too Dry",
            if (isPersian) "استفاده از دستگاه بخور می‌تواند راحتی تنفس را بیشتر کند." else "A humidifier may improve indoor comfort.",
            Color(0xFFFFB74D)
        )
        humidityPercent > 65 -> Triple(
            if (isPersian) "مرطوب" else "Humid",
            if (isPersian) "تهویه یا رطوبت‌گیر به جلوگیری از نم کمک می‌کند." else "Ventilation or a dehumidifier may help.",
            Color(0xFF4FC3F7)
        )
        else -> Triple(
            if (isPersian) "ایده‌آل" else "Ideal",
            if (isPersian) "میزان رطوبت در بازه‌ی راحت قرار دارد." else "Humidity is within a comfortable range.",
            Color(0xFF66BB6A)
        )
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "رطوبت داخل خانه" else "Indoor Humidity",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(text = status, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

// 20. Weekend Preview Card (shows days 5 & 6 as upcoming weekend/end-of-week preview)
@Composable
fun WeekendPreviewCard(
    daily: List<DailyForecastItem>,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    val previewDays = daily.drop(4).take(2)
    if (previewDays.isEmpty()) return
    val unit = if (useFahrenheit) "°F" else "°C"

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = MaterialTheme.colorScheme.primary) {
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
                Icon(Icons.Rounded.Weekend, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = if (isPersian) "چشم‌انداز آخر هفته" else "Weekend Preview",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            previewDays.forEach { day ->
                val minVal = if (useFahrenheit) (day.minTempC * 9.0 / 5.0) + 32.0 else day.minTempC
                val maxVal = if (useFahrenheit) (day.maxTempC * 9.0 / 5.0) + 32.0 else day.maxTempC
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(text = day.dateLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${day.precipitationProbability}%  •  ${minVal.roundToInt()}° / ${maxVal.roundToInt()}$unit",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
