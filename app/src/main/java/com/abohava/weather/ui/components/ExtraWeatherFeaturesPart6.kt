package com.abohava.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.ThermostatAuto
import androidx.compose.material.icons.rounded.WbTwilight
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
import java.util.Calendar
import kotlin.math.roundToInt

// 26. Wind Power Potential Card
@Composable
fun WindPowerEstimateCard(
    windSpeedKmh: Double,
    isPersian: Boolean
) {
    val speedMs = windSpeedKmh / 3.6
    val (level, color) = when {
        speedMs >= 8.0 -> (if (isPersian) "تولید بالا" else "High output") to Color(0xFF66BB6A)
        speedMs >= 4.0 -> (if (isPersian) "تولید متوسط" else "Moderate output") to Color(0xFF4FC3F7)
        else -> (if (isPersian) "تولید کم" else "Low output") to Color(0xFF90A4AE)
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
                Icon(Icons.Rounded.Air, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "پتانسیل انرژی باد" else "Wind Power Potential",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(level, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "${String.format("%.1f", speedMs)} m/s",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}

// 27. HVAC Efficiency & AC/Heater Tip Card
@Composable
fun HvacEfficiencyCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    val (tip, color) = when {
        data.temperatureC >= 28.0 -> (if (isPersian) "پیشنهاد: سرمایش روی ۲۴ تا ۲۶ درجه (صرفه‌جویی)" else "Tip: Set AC to 24–26°C for efficiency") to Color(0xFF4FC3F7)
        data.temperatureC <= 13.0 -> (if (isPersian) "پیشنهاد: گرمایش ملایم و درزگیری پنجره‌ها" else "Tip: Gentle heating & seal drafts") to Color(0xFFFF8A65)
        else -> (if (isPersian) "نیازی به کولر یا بخاری نیست (صرفه‌جویی انرژی)" else "No AC/heater needed right now") to Color(0xFF66BB6A)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.ThermostatAuto, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isPersian) "بهینه‌سازی سرمایش و گرمایش" else "HVAC Efficiency",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// 28. Estimated Allergy / Pollen Comfort Card
@Composable
fun AllergyComfortCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    val month = Calendar.getInstance().get(Calendar.MONTH)
    val isPollenSeason = month in Calendar.MARCH..Calendar.JUNE || month == Calendar.SEPTEMBER
    var risk = if (isPollenSeason) 5 else 2
    if (data.windSpeedKmh >= 20.0) risk += 3
    if (data.humidityPercent < 40) risk += 1
    if (data.weatherCode in 51..82) risk -= 3
    risk = risk.coerceIn(1, 10)

    val (label, color) = when {
        risk >= 7 -> (if (isPersian) "ریسک آلرژی بالا (باد + فصل گرده)" else "High allergy risk (windy/season)") to Color(0xFFFF7043)
        risk >= 4 -> (if (isPersian) "ریسک متوسط" else "Moderate allergy risk") to Color(0xFFFFCA28)
        else -> (if (isPersian) "ریسک پایین" else "Low allergy risk") to Color(0xFF66BB6A)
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
                Icon(Icons.Rounded.Grass, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "تخمین حساسیت و گرده" else "Estimated Allergy Risk",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text("$risk/10", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 29. Sunset Color Quality Card
@Composable
fun SunsetQualityCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    val score = when (data.weatherCode) {
        1, 2 -> 90
        0 -> 72
        3 -> 40
        else -> 20
    }.let { base ->
        if (data.visibilityKm >= 8.0) (base + 5).coerceAtMost(100) else (base - 15).coerceAtLeast(5)
    }

    val (label, color) = when {
        score >= 75 -> (if (isPersian) "غروب احتمالاً بسیار رنگارنگ و زیباست" else "Vibrant sunset likely") to Color(0xFFFF8A65)
        score >= 45 -> (if (isPersian) "غروب معمولی" else "Average sunset") to Color(0xFFFFCA28)
        else -> (if (isPersian) "آسمان ابری؛ رنگ غروب محدود است" else "Cloudy; muted sunset colors") to Color(0xFF90A4AE)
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
                Icon(Icons.Rounded.WbTwilight, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "کیفیت رنگ غروب" else "Sunset Quality",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text("$score%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 30. Road Trip Index Card
@Composable
fun RoadTripIndexCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    isPersian: Boolean
) {
    val rainProb = today?.precipitationProbability ?: 0
    var score = 100
    score -= (rainProb * 0.5).roundToInt()
    if (data.visibilityKm in 0.1..3.0) score -= 35
    if (data.windSpeedKmh >= 45.0) score -= 25 else if (data.windSpeedKmh >= 30.0) score -= 10
    if (data.weatherCode in 95..99) score -= 40
    score = score.coerceIn(0, 100)

    val (advice, color) = when {
        score >= 75 -> (if (isPersian) "شرایط جاده‌ای عالی برای سفر" else "Great conditions for a road trip") to Color(0xFF66BB6A)
        score >= 45 -> (if (isPersian) "مناسب با رعایت سرعت مطمئنه" else "Fair; drive at safe speed") to Color(0xFFFFCA28)
        else -> (if (isPersian) "شرایط سخت جاده‌ای؛ با احتیاط کامل برانید" else "Challenging road conditions") to Color(0xFFEF5350)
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
                Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص سفر جاده‌ای" else "Road Trip Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text("$score%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}
