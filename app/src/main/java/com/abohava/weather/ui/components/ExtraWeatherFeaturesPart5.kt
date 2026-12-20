package com.abohava.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OutdoorGrill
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
import com.abohava.weather.data.AirQualityData
import com.abohava.weather.data.CurrentWeather
import com.abohava.weather.data.DailyForecastItem

// 21. Picnic & BBQ Index Card
@Composable
fun PicnicBbqIndexCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    val rainProb = today?.precipitationProbability ?: 0
    var score = 10
    if (rainProb >= 40 || data.weatherCode in 51..99) score -= 4
    if (data.windSpeedKmh >= 30.0) score -= 3 else if (data.windSpeedKmh >= 20.0) score -= 1
    if (data.temperatureC < 12.0 || data.temperatureC > 33.0) score -= 2
    if ((airQuality?.europeanAqi ?: 0) > 80) score -= 3
    score = score.coerceIn(1, 10)

    val (advice, color) = when {
        score >= 8 -> (if (isPersian) "شرایط عالی برای پیک‌نیک و باربیکیو" else "Great weather for picnic & BBQ") to Color(0xFF66BB6A)
        score >= 5 -> (if (isPersian) "قابل‌قبول؛ به وزش باد دقت کنید" else "Fair; keep an eye on wind") to Color(0xFFFFCA28)
        else -> (if (isPersian) "مناسب برای پیک‌نیک در فضای باز نیست" else "Not ideal for outdoor picnic") to Color(0xFFEF5350)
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
                Icon(Icons.Rounded.OutdoorGrill, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص پیک‌نیک و باربیکیو" else "Picnic & BBQ Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text("$score/10", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 22. Camping & Tent Index Card
@Composable
fun CampingIndexCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    isPersian: Boolean
) {
    val minTemp = today?.minTempC ?: data.temperatureC
    val rainProb = today?.precipitationProbability ?: 0
    var score = 100
    if (rainProb >= 50 || data.weatherCode in 51..99) score -= 45
    if (data.windSpeedKmh >= 35.0) score -= 30 else if (data.windSpeedKmh >= 22.0) score -= 12
    if (minTemp < 4.0) score -= 25 else if (minTemp < 10.0) score -= 10
    score = score.coerceIn(0, 100)

    val (advice, color) = when {
        score >= 75 -> (if (isPersian) "مناسب برای کمپینگ و شب‌مانی" else "Good conditions for camping") to Color(0xFF66BB6A)
        score >= 45 -> (if (isPersian) "تجهیزات گرم و ضدباد همراه ببرید" else "Bring warm and windproof gear") to Color(0xFFFFCA28)
        else -> (if (isPersian) "نامناسب برای چادرزنی" else "Unsafe or uncomfortable for camping") to Color(0xFFEF5350)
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
                Icon(Icons.Rounded.Forest, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص کمپینگ" else "Camping Index",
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

// 23. Hiking & Trail Safety Card
@Composable
fun HikingIndexCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    var score = 10
    if (data.weatherCode in 95..99) score -= 6
    else if (data.weatherCode in 51..86) score -= 3
    if (data.visibilityKm in 0.1..3.0) score -= 3
    if (data.windSpeedKmh >= 40.0) score -= 3
    if (data.temperatureC < 0.0 || data.temperatureC > 35.0) score -= 2
    score = score.coerceIn(1, 10)

    val (advice, color) = when {
        score >= 8 -> (if (isPersian) "مسیرهای کوهنوردی ایمن و مناسب‌اند" else "Great conditions for hiking") to Color(0xFF66BB6A)
        score >= 5 -> (if (isPersian) "با تجهیزات کامل و احتیاط صعود کنید" else "Hike with caution and proper gear") to Color(0xFFFFCA28)
        else -> (if (isPersian) "صعود توصیه نمی‌شود" else "Hiking is not recommended") to Color(0xFFEF5350)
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
                Icon(Icons.Rounded.Landscape, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص کوهنوردی" else "Hiking Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text("$score/10", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 24. Moon Photography Index Card
@Composable
fun MoonPhotographyCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    var score = 100
    when (data.weatherCode) {
        0 -> score -= 0
        1 -> score -= 15
        2 -> score -= 40
        3 -> score -= 70
        else -> score -= 85
    }
    if (data.humidityPercent > 75) score -= 10
    score = score.coerceIn(0, 100)

    val (advice, color) = when {
        score >= 75 -> (if (isPersian) "آسمان صاف و مناسب عکاسی از ماه" else "Clear skies for moon photography") to Color(0xFF90CAF9)
        score >= 45 -> (if (isPersian) "ابر پراکنده؛ امکان عکاسی محدود" else "Partly cloudy; limited visibility") to Color(0xFFFFCA28)
        else -> (if (isPersian) "نامناسب برای عکاسی از ماه" else "Poor conditions for moon shots") to Color(0xFF90A4AE)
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
                Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "عکاسی از ماه" else "Moon Photography",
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

// 25. Drone Flight Safety Index Card
@Composable
fun DroneFlightIndexCard(
    data: CurrentWeather,
    isPersian: Boolean
) {
    val isSafe = data.windSpeedKmh < 28.0 && data.weatherCode !in 51..99 && data.visibilityKm >= 3.0
    val isMarginal = !isSafe && data.windSpeedKmh < 40.0 && data.weatherCode !in 95..99

    val (label, tip, color) = when {
        isSafe -> Triple(
            if (isPersian) "ایمن" else "Safe",
            if (isPersian) "باد آرام و دید مناسب برای پرواز پهپاد." else "Calm winds and good visibility for flying.",
            Color(0xFF66BB6A)
        )
        isMarginal -> Triple(
            if (isPersian) "احتیاط" else "Caution",
            if (isPersian) "وزش باد یا کاهش دید؛ پرواز در ارتفاع پایین توصیه می‌شود." else "Moderate wind/low visibility; fly cautiously.",
            Color(0xFFFFCA28)
        )
        else -> Triple(
            if (isPersian) "ناایمن" else "Unsafe",
            if (isPersian) "باد شدید، بارش یا طوفان؛ پرواز توصیه نمی‌شود." else "High wind, rain, or storm; avoid flying.",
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
                Icon(Icons.Rounded.Flight, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص پرواز پهپاد" else "Drone Flight Safety",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
