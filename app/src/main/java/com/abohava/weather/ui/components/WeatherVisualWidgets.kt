package com.abohava.weather.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abohava.weather.data.AirQualityData
import com.abohava.weather.data.CityLocation
import com.abohava.weather.data.CurrentWeather
import com.abohava.weather.data.DailyForecastItem
import com.abohava.weather.data.WeatherForecast
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

// 1. Live Sun Path Arc
@Composable
fun SunPathArcCard(
    today: DailyForecastItem?,
    isPersian: Boolean
) {
    if (today == null || today.sunriseTime.isBlank() || today.sunsetTime.isBlank()) return

    val sunriseMin = parseTimeToMinutes(today.sunriseTime)
    val sunsetMin = parseTimeToMinutes(today.sunsetTime)
    val nowCal = Calendar.getInstance()
    val nowMin = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
    val totalDaylight = (sunsetMin - sunriseMin).coerceAtLeast(1)
    val progress = ((nowMin - sunriseMin).toFloat() / totalDaylight.toFloat()).coerceIn(0f, 1f)
    val remainingMin = (sunsetMin - nowMin).coerceAtLeast(0)
    val remHours = remainingMin / 60
    val remMins = remainingMin % 60
    val percent = (progress * 100f).roundToInt()

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        accentGlow = Color(0xFFFFD54F)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Icon(
                        imageVector = Icons.Rounded.WbTwilight,
                        contentDescription = null,
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isPersian) "مسیر خورشید" else "Sun Path",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (nowMin in sunriseMin..sunsetMin) {
                        if (isPersian) "$remHours ساعت و $remMins دقیقه تا غروب" else "${remHours}h ${remMins}m left"
                    } else {
                        if (isPersian) "شب" else "Nighttime"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFE082)
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                ) {
                    val arcWidth = size.width - 36f
                    val arcHeight = (size.height - 20f) * 1.8f
                    val left = 18f
                    val top = 16f

                    // Horizon baseline
                    drawLine(
                        color = Color.White.copy(alpha = 0.2f),
                        start = Offset(0f, top + arcHeight / 2f),
                        end = Offset(size.width, top + arcHeight / 2f),
                        strokeWidth = 2f
                    )

                    // Dashed full path
                    drawArc(
                        color = Color.White.copy(alpha = 0.24f),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(left, top),
                        size = Size(arcWidth, arcHeight),
                        style = Stroke(
                            width = 4f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                        )
                    )

                    // Elapsed glowing path
                    if (progress > 0f) {
                        drawArc(
                            color = Color(0xFFFFCA28),
                            startAngle = 180f,
                            sweepAngle = 180f * progress,
                            useCenter = false,
                            topLeft = Offset(left, top),
                            size = Size(arcWidth, arcHeight),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                    }

                    // Sun marker position
                    val angleRad = PI * (1.0 - progress.toDouble())
                    val centerX = left + arcWidth / 2f
                    val centerY = top + arcHeight / 2f
                    val radiusX = arcWidth / 2f
                    val radiusY = arcHeight / 2f
                    val sunX = centerX + (radiusX * cos(angleRad)).toFloat()
                    val sunY = centerY - (radiusY * sin(angleRad)).toFloat()

                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = 0.30f),
                        radius = 22f,
                        center = Offset(sunX, sunY)
                    )
                    drawCircle(
                        color = Color(0xFFFFEE58),
                        radius = 10f,
                        center = Offset(sunX, sunY)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = today.sunriseTime,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFE082)
                    )
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = today.sunsetTime,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFAB91)
                    )
                }
            }
        }
    }
}

// 2. Live Wind Compass Dial
@Composable
fun WindCompassCard(
    windSpeedKmh: Double,
    windDirectionDeg: Int,
    isPersian: Boolean
) {
    val directionLabel = cardinalLabel(windDirectionDeg)
    val accent = MaterialTheme.colorScheme.primary

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        accentGlow = accent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isPersian) "قطب‌نمای باد" else "Wind Compass",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "${windSpeedKmh.roundToInt()} km/h",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "$directionLabel • ${windDirectionDeg}°",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(92.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension / 2f - 6f

                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = r,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.25f),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.5f)
                        )

                        // Compass tick marks
                        for (deg in 0 until 360 step 30) {
                            val rad = Math.toRadians(deg.toDouble() - 90.0)
                            val inner = if (deg % 90 == 0) r - 12f else r - 6f
                            drawLine(
                                color = if (deg == 0) Color(0xFFFF8A65) else Color.White.copy(alpha = 0.45f),
                                start = Offset(cx + inner * cos(rad).toFloat(), cy + inner * sin(rad).toFloat()),
                                end = Offset(cx + r * cos(rad).toFloat(), cy + r * sin(rad).toFloat()),
                                strokeWidth = if (deg % 90 == 0) 3f else 1.5f
                            )
                        }

                        // Wind direction arrow needle
                        val arrowRad = Math.toRadians(windDirectionDeg.toDouble() - 90.0)
                        val tipX = cx + (r - 12f) * cos(arrowRad).toFloat()
                        val tipY = cy + (r - 12f) * sin(arrowRad).toFloat()
                        val tailRad = arrowRad + PI
                        val tailX = cx + (r * 0.48f) * cos(tailRad).toFloat()
                        val tailY = cy + (r * 0.48f) * sin(tailRad).toFloat()

                        drawLine(
                            color = Color.White.copy(alpha = 0.4f),
                            start = Offset(cx, cy),
                            end = Offset(tailX, tailY),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = accent,
                            start = Offset(cx, cy),
                            end = Offset(tipX, tipY),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 6f,
                            center = Offset(cx, cy)
                        )
                    }

                    Text(
                        text = "N",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF8A65),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

// 3. Thermal Comfort & Heat Index / Wind Chill Gauge
@Composable
fun ThermalComfortCard(
    data: CurrentWeather,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    val heatIndexC = calculateHeatIndexC(data.temperatureC, data.humidityPercent)
    val windChillC = calculateWindChillC(data.temperatureC, data.windSpeedKmh)
    val (indexTitle, indexValueC) = when {
        data.temperatureC >= 26.0 -> {
            (if (isPersian) "شاخص گرما (Heat Index)" else "Heat Index") to heatIndexC
        }
        data.temperatureC <= 10.0 -> {
            (if (isPersian) "سوز سرما (Wind Chill)" else "Wind Chill") to windChillC
        }
        else -> {
            (if (isPersian) "شاخص آسایش دمایی" else "Thermal Comfort") to data.feelsLikeC
        }
    }

    val comfortLabel = when {
        indexValueC < 0 -> if (isPersian) "یخبندان و بسیار سرد" else "Freezing"
        indexValueC < 10 -> if (isPersian) "سرد" else "Cold"
        indexValueC < 18 -> if (isPersian) "خنک و مطبوع" else "Cool"
        indexValueC < 26 -> if (isPersian) "بسیار مطبوع" else "Comfortable"
        indexValueC < 32 -> if (isPersian) "گرم" else "Warm"
        indexValueC < 38 -> if (isPersian) "بسیار گرم" else "Hot"
        else -> if (isPersian) "گرمای خطرناک" else "Extreme Heat"
    }

    val displayVal = if (useFahrenheit) (indexValueC * 9.0 / 5.0) + 32.0 else indexValueC
    val unit = if (useFahrenheit) "°F" else "°C"
    val gaugeRatio = ((indexValueC + 10.0) / 55.0).toFloat().coerceIn(0f, 1f)

    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Icon(
                        imageVector = Icons.Rounded.Thermostat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = indexTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "${displayVal.roundToInt()}$unit",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF42A5F5),
                                    Color(0xFF66BB6A),
                                    Color(0xFFFFCA28),
                                    Color(0xFFEF5350)
                                )
                            )
                        )
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    ) {
                        val markerX = size.width * gaugeRatio
                        drawCircle(
                            color = Color.White,
                            radius = 7f,
                            center = Offset(markerX, size.height / 2f)
                        )
                    }
                }
            }

            Text(
                text = comfortLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// 4. Smart Weather Checklist
@Composable
fun SmartWeatherChecklistCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    val rainProb = today?.precipitationProbability ?: 0
    val items = remember(data.weatherCode, data.temperatureC, data.uvIndex, rainProb, airQuality?.europeanAqi, isPersian) {
        buildList {
            if (rainProb >= 35 || data.weatherCode in 51..82) {
                add(if (isPersian) "چتر یا بارانی همراه داشته باشید" else "Bring an umbrella or raincoat")
            }
            if (data.temperatureC <= 12) {
                add(if (isPersian) "کاپشن یا لباس گرم بپوشید" else "Wear a warm jacket or layers")
            }
            if (data.uvIndex >= 5.0) {
                add(if (isPersian) "ضدآفتاب و عینک آفتابی استفاده کنید" else "Use sunscreen and sunglasses")
            }
            if ((airQuality?.europeanAqi ?: 0) >= 60) {
                add(if (isPersian) "ماسک فیلتردار برای آلودگی هوا" else "Wear a mask for air pollution")
            }
            if (data.temperatureC >= 28.0) {
                add(if (isPersian) "بطری آب همراه ببرید و آب کافی بنوشید" else "Carry water and stay hydrated")
            }
            if (data.windSpeedKmh >= 35.0) {
                add(if (isPersian) "در فضای باز مراقب باد شدید باشید" else "Watch out for strong wind gusts")
            }
            if (data.visibilityKm in 0.1..3.0 || data.weatherCode in listOf(45, 48)) {
                add(if (isPersian) "هنگام رانندگی چراغ مه‌شکن روشن کنید" else "Turn on fog lights when driving")
            }
            if (isEmpty()) {
                add(if (isPersian) "آب‌وهوا متعادل است؛ همراه همیشگی کافیست" else "Pleasant weather; standard essentials are enough")
            }
        }
    }

    val checkedMap = remember(items) { mutableStateMapOf<String, Boolean>() }

    GlassSurface(modifier = Modifier.fillMaxWidth()) {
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
                Icon(
                    imageVector = Icons.Rounded.Checklist,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isPersian) "چک‌لیست هوشمند امروز" else "Smart Weather Checklist",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            items.forEach { label ->
                val isChecked = checkedMap[label] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { checkedMap[label] = !isChecked }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isChecked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                        contentDescription = null,
                        tint = if (isChecked) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isChecked) Color.White.copy(alpha = 0.45f) else Color.White,
                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                    )
                }
            }
        }
    }
}

// 5. Multi-City Comparison Bar Chart
@Composable
fun MultiCityComparisonChartCard(
    favorites: List<CityLocation>,
    dataMap: Map<String, WeatherForecast>,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    val entries = favorites.mapNotNull { city ->
        dataMap[city.key]?.let { forecast -> city.name to forecast.current.temperatureC }
    }
    if (entries.isEmpty()) return

    val minTemp = entries.minOf { it.second }
    val maxTemp = entries.maxOf { it.second }
    val span = (maxTemp - minTemp).coerceAtLeast(1.0)
    val unit = if (useFahrenheit) "°F" else "°C"

    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isPersian) "نمودار مقایسه دمای شهرها" else "City Temperature Comparison",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            entries.forEach { (cityName, tempC) ->
                val ratio = (((tempC - minTemp) / span).toFloat() * 0.72f + 0.28f).coerceIn(0.28f, 1f)
                val barColor = when {
                    tempC <= 5 -> Color(0xFF4FC3F7)
                    tempC <= 18 -> Color(0xFF64B5F6)
                    tempC <= 28 -> Color(0xFFFFD54F)
                    else -> Color(0xFFFF7043)
                }
                val displayTemp = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(86.dp),
                        maxLines = 1
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(barColor)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${displayTemp.roundToInt()}$unit",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = barColor,
                            modifier = Modifier.width(44.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun parseTimeToMinutes(hhmm: String): Int {
    val parts = hhmm.split(":")
    if (parts.size < 2) return 0
    val h = parts[0].toIntOrNull() ?: 0
    val m = parts[1].toIntOrNull() ?: 0
    return h * 60 + m
}

private fun cardinalLabel(degrees: Int): String {
    val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val index = ((degrees + 22.5) / 45.0).toInt() % 8
    return dirs[index]
}

private fun calculateHeatIndexC(tempC: Double, humidity: Int): Double {
    val t = tempC * 9.0 / 5.0 + 32.0
    val r = humidity.toDouble()
    val hiF = -42.379 + 2.04901523 * t + 10.14333127 * r - 0.22475541 * t * r -
        0.00683783 * t * t - 0.05481717 * r * r + 0.00122874 * t * t * r +
        0.00085282 * t * r * r - 0.00000199 * t * t * r * r
    return (hiF - 32.0) * 5.0 / 9.0
}

private fun calculateWindChillC(tempC: Double, windKmh: Double): Double {
    if (windKmh <= 4.8) return tempC
    return 13.12 + 0.6215 * tempC - 11.37 * windKmh.pow(0.16) + 0.3965 * tempC * windKmh.pow(0.16)
}
