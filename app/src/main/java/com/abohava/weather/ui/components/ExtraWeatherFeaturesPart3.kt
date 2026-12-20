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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SolarPower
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

// 11. Solar Panel Energy Estimate Card
@Composable
fun SolarEnergyCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    isPersian: Boolean
) {
    val uvFactor = (data.uvIndex / 10.0).coerceIn(0.0, 1.0)
    val skyFactor = when (data.weatherCode) {
        0 -> 1.0
        1 -> 0.85
        2 -> 0.65
        3 -> 0.35
        45, 48 -> 0.25
        else -> 0.2
    }
    val efficiencyPercent = if (!data.isDay) 0 else (uvFactor * 60.0 + skyFactor * 40.0).roundToInt().coerceIn(0, 100)
    val maxUv = today?.uvIndexMax ?: data.uvIndex
    val estKwhPerKwPanel = ((maxUv * 0.45) + (skyFactor * 1.8)).coerceIn(0.5, 6.2)

    val color = when {
        efficiencyPercent >= 70 -> Color(0xFFFFD54F)
        efficiencyPercent >= 35 -> Color(0xFFFFB74D)
        else -> Color(0xFF90A4AE)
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
                    Icon(Icons.Rounded.SolarPower, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "تولید پنل خورشیدی" else "Solar Energy Estimate",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "$efficiencyPercent%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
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
                        .fillMaxWidth(efficiencyPercent / 100f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(color)
                )
            }
            Text(
                text = if (isPersian) {
                    "برآورد تقریبی امروز: ~${String.format("%.1f", estKwhPerKwPanel)} kWh به ازای هر ۱ کیلووات پنل"
                } else {
                    "Daily estimate: ~${String.format("%.1f", estKwhPerKwPanel)} kWh per 1 kW panel"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// 12. Stargazing Index Card
@Composable
fun StargazingIndexCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    var score = 100
    when (data.weatherCode) {
        0 -> score -= 0
        1 -> score -= 12
        2 -> score -= 35
        3 -> score -= 65
        45, 48 -> score -= 75
        else -> score -= 85
    }
    if (data.humidityPercent > 80) score -= 15 else if (data.humidityPercent > 65) score -= 8
    if (data.visibilityKm in 0.1..5.0) score -= 20
    score = score.coerceIn(0, 100)

    val (label, color) = when {
        score >= 75 -> (if (isPersian) "عالی برای رصد آسمان" else "Excellent for stargazing") to Color(0xFF9575CD)
        score >= 45 -> (if (isPersian) "متوسط (کمی ابر یا رطوبت)" else "Fair (some clouds/haze)") to Color(0xFFFFCA28)
        else -> (if (isPersian) "مناسب برای رصد نیست" else "Poor stargazing conditions") to Color(0xFF90A4AE)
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
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص رصد ستارگان" else "Stargazing Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "$score/100", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 13. Migraine / Weather Headache Risk Card
@Composable
fun MigraineHeadacheRiskCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    isPersian: Boolean
) {
    val tempSwing = if (today != null) today.maxTempC - today.minTempC else 0.0
    var risk = 1
    if (data.pressureHpa < 1008.0 || data.pressureHpa > 1024.0) risk += 3
    if (tempSwing >= 12.0) risk += 3 else if (tempSwing >= 8.0) risk += 1
    if (data.humidityPercent > 78 || data.humidityPercent < 25) risk += 2
    if (data.weatherCode in 95..99) risk += 1
    risk = risk.coerceIn(1, 10)

    val (label, color) = when {
        risk >= 7 -> (if (isPersian) "ریسک بالا (تغییر فشار/دما)" else "High risk (pressure/temp swing)") to Color(0xFFEF5350)
        risk >= 4 -> (if (isPersian) "ریسک متوسط" else "Moderate risk") to Color(0xFFFFCA28)
        else -> (if (isPersian) "ریسک پایین" else "Low risk") to Color(0xFF66BB6A)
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
                Icon(Icons.Rounded.Healing, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "ریسک سردرد جوی" else "Migraine Weather Risk",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "$risk/10", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 14. Pet Walk Index Card
@Composable
fun PetWalkIndexCard(
    data: CurrentWeather,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    var score = 10
    if (data.temperatureC >= 32.0) score -= 4 else if (data.temperatureC >= 28.0) score -= 2
    if (data.temperatureC <= 0.0) score -= 3
    if (data.weatherCode in 51..99) score -= 3
    if (data.windSpeedKmh >= 35.0) score -= 2
    if ((airQuality?.europeanAqi ?: 0) > 80) score -= 3
    score = score.coerceIn(1, 10)

    val (advice, color) = when {
        data.temperatureC >= 32.0 -> (if (isPersian) "زمین ممکن است داغ باشد؛ عصر پیاده‌روی کنید" else "Pavement may be hot; walk in evening") to Color(0xFFFF7043)
        score >= 8 -> (if (isPersian) "زمان مناسب برای پیاده‌روی" else "Great time for a pet walk") to Color(0xFF66BB6A)
        score >= 5 -> (if (isPersian) "پیاده‌روی کوتاه با احتیاط مناسب است" else "Short walk with care is okay") to Color(0xFFFFCA28)
        else -> (if (isPersian) "بهتر است پیاده‌روی را به تعویق بیندازید" else "Better to delay outdoor walk") to Color(0xFFEF5350)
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
                Icon(Icons.Rounded.Pets, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص پیاده‌روی حیوان خانگی" else "Pet Walk Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "$score/10", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 15. Cycling Suitability Card
@Composable
fun CyclingSuitabilityCard(
    data: CurrentWeather,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    var score = 10
    if (data.windSpeedKmh >= 35.0) score -= 4 else if (data.windSpeedKmh >= 22.0) score -= 2
    if (data.weatherCode in 51..99) score -= 3
    if (data.visibilityKm in 0.1..3.0) score -= 3
    if (data.temperatureC < 4.0 || data.temperatureC > 33.0) score -= 2
    if ((airQuality?.europeanAqi ?: 0) > 75) score -= 2
    score = score.coerceIn(1, 10)

    val (advice, color) = when {
        score >= 8 -> (if (isPersian) "شرایط عالی برای دوچرخه‌سواری" else "Ideal conditions for cycling") to Color(0xFF66BB6A)
        score >= 5 -> (if (isPersian) "قابل‌قبول؛ به باد و دید دقت کنید" else "Fair; mind the wind and visibility") to Color(0xFFFFCA28)
        else -> (if (isPersian) "نامناسب برای دوچرخه‌سواری در مسیر باز" else "Not recommended for open-road cycling") to Color(0xFFEF5350)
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
                Icon(Icons.Rounded.DirectionsBike, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص دوچرخه‌سواری" else "Cycling Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "$score/10", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}
