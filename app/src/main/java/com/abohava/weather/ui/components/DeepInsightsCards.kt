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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt

// 31. Executive Daily Weather Briefing Card
@Composable
fun ExecutiveWeatherBriefCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val accent = when {
        metrics.overallScore >= 75 -> Color(0xFF66BB6A)
        metrics.overallScore >= 50 -> Color(0xFFFFCA28)
        else -> Color(0xFFEF5350)
    }
    val verdict = when {
        metrics.overallScore >= 80 -> if (isPersian) "روز عالی با شرایط متعادل و دلپذیر" else "Excellent, well-balanced weather conditions"
        metrics.overallScore >= 60 -> if (isPersian) "شرایط مناسب با چند نکته قابل‌توجه" else "Generally favorable with minor caveats"
        metrics.overallScore >= 40 -> if (isPersian) "شرایط متغیر؛ قبل از خروج برنامه‌ریزی کنید" else "Mixed conditions; plan outdoor trips carefully"
        else -> if (isPersian) "شرایط نامساعد جوی؛ احتیاط توصیه می‌شود" else "Challenging weather; extra caution advised"
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = accent) {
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Insights, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                    Text(
                        text = if (isPersian) "خلاصه تحلیلی هوشمند" else "Executive Weather Brief",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "${metrics.overallScore} / 100",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }
            }

            Text(text = verdict, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniScoreBar(Modifier.weight(1f), if (isPersian) "آسایش" else "Comfort", metrics.comfortSubScore, Color(0xFF64B5F6))
                MiniScoreBar(Modifier.weight(1f), if (isPersian) "هوا" else "Air", metrics.airSubScore, Color(0xFF81C784))
                MiniScoreBar(Modifier.weight(1f), if (isPersian) "بارش" else "Dry", metrics.rainSubScore, Color(0xFF4FC3F7))
                MiniScoreBar(Modifier.weight(1f), if (isPersian) "باد" else "Calm", metrics.windSubScore, Color(0xFFFFD54F))
            }
        }
    }
}

@Composable
private fun MiniScoreBar(modifier: Modifier, label: String, score: Int, color: Color) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((score / 100f).coerceIn(0.06f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(text = "$score", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

// 32. Rain Window Timing Card
@Composable
fun RainWindowAnalysisCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val rw = metrics.rainWindow
    val color = if (rw.hasRisk) Color(0xFF4FC3F7) else Color(0xFF66BB6A)

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Grain, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "پنجره زمانی بارش (۲۴ ساعت)" else "24h Rain Window",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(text = "Max ${rw.maxProbability}%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
                }
            }

            if (rw.hasRisk) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isPersian) "شروع تا پایان:" else "Window:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text("${rw.startTime} → ${rw.endTime} (${rw.rainyHoursCount}h)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isPersian) "اوج احتمال بارش:" else "Peak chance:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(rw.peakTime, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color)
                    }
                }
            } else {
                Text(
                    text = if (isPersian) "در ۲۴ ساعت آینده احتمال بارش معنادار (≥۴۰٪) پیش‌بینی نمی‌شود." else "No significant rain window (≥40%) expected in the next 24 hours.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 33. Thermal Trend & Diurnal Swing Card
@Composable
fun ThermalTrendCard(
    metrics: DeepWeatherMetrics,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    val tt = metrics.thermalTrend
    val unit = if (useFahrenheit) "°F" else "°C"
    val changeVal = if (useFahrenheit) tt.tempChange6h * 9.0 / 5.0 else tt.tempChange6h
    val swingVal = if (useFahrenheit) tt.diurnalSwing * 9.0 / 5.0 else tt.diurnalSwing
    val sign = if (changeVal >= 0.5) "+" else ""
    val color = when {
        tt.tempChange6h >= 2.0 -> Color(0xFFFF8A65)
        tt.tempChange6h <= -2.0 -> Color(0xFF4FC3F7)
        else -> Color(0xFF81C784)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "روند دما و نوسان شبانه‌روزی" else "Thermal Trend & Swing",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(text = "6h: $sign${changeVal.roundToInt()}$unit", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isPersian) "دامنه نوسان ۲۴ ساعته:" else "Diurnal swing:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text("${swingVal.roundToInt()}$unit", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isPersian) "خنک‌ترین / گرم‌ترین ساعت:" else "Coldest / Warmest:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text("${tt.coldestTime} / ${tt.warmestTime}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

// 34. Wet-Bulb Heat Stress Card
@Composable
fun WetBulbHeatStressCard(
    metrics: DeepWeatherMetrics,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    val wb = metrics.wetBulbTempC
    val disp = if (useFahrenheit) wb * 9.0 / 5.0 + 32.0 else wb
    val unit = if (useFahrenheit) "°F" else "°C"
    val (level, color) = when {
        wb >= 28.0 -> (if (isPersian) "تنش گرمایی شدید (خطرناک)" else "Extreme heat stress") to Color(0xFFEF5350)
        wb >= 24.0 -> (if (isPersian) "فشار گرمایی محسوس" else "Elevated heat stress") to Color(0xFFFF8A65)
        wb >= 18.0 -> (if (isPersian) "تنش کم" else "Low stress") to Color(0xFFFFCA28)
        else -> (if (isPersian) "کاملاً راحت" else "Comfortable") to Color(0xFF66BB6A)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "دمای تر (Wet-Bulb)" else "Wet-Bulb Heat Stress",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = level, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "${String.format("%.1f", disp)}$unit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 35. Air Quality Trend Forecast Card
@Composable
fun AqiTrendForecastCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val tr = metrics.aqiTrend ?: return
    val trendLabel = when {
        tr.deltaNext6h >= 8 -> if (isPersian) "افزایش آلودگی در ۶ ساعت آینده" else "Rising pollution next 6h"
        tr.deltaNext6h <= -8 -> if (isPersian) "بهبود کیفیت هوا در ۶ ساعت آینده" else "Improving air quality next 6h"
        else -> if (isPersian) "کیفیت هوا نسبتاً پایدار است" else "Air quality looks stable"
    }
    val color = when {
        tr.deltaNext6h >= 8 -> Color(0xFFEF5350)
        tr.deltaNext6h <= -8 -> Color(0xFF66BB6A)
        else -> Color(0xFF4FC3F7)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Air, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "روند ۲۴ ساعته کیفیت هوا" else "24h Air Quality Trend",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                val sign = if (tr.deltaNext6h > 0) "+" else ""
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(text = "6h: $sign${tr.deltaNext6h}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
                }
            }
            Text(text = trendLabel, style = MaterialTheme.typography.bodySmall, color = Color.White)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "Avg: ${tr.avgAqi}  •  Peak: ${tr.peakAqi}  •  Now: ${tr.currentAqi}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 36. Wind Stability & Gustiness Card
@Composable
fun WindStabilityCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val ws = metrics.windStability
    val (stability, color) = when {
        ws.variabilityKmh >= 10.0 -> (if (isPersian) "باد ناپایدار و متغیر" else "Gusty / variable winds") to Color(0xFFFF7043)
        ws.variabilityKmh >= 5.0 -> (if (isPersian) "نوسان متوسط" else "Moderate variation") to Color(0xFFFFCA28)
        else -> (if (isPersian) "جریان باد یکنواخت" else "Steady wind flow") to Color(0xFF66BB6A)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Air, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "پایداری و اوج سرعت باد" else "Wind Stability & Peak",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(text = "Max ${ws.maxKmh.roundToInt()} km/h", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
                }
            }
            Text(text = stability, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "Avg: ${ws.avgKmh.roundToInt()} km/h  •  Peak: ${ws.peakTime}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// 37. Vapor Pressure & Condensation Card
@Composable
fun VaporPressureCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val condRisk = metrics.dewPointSpreadC <= 2.5
    val color = if (condRisk) Color(0xFFFFCA28) else Color(0xFF4FC3F7)

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Text(
                    text = if (isPersian) "فشار بخار و خطر شبنم" else "Vapor Pressure & Condensation",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "Actual: ${String.format("%.1f", metrics.actualVaporHpa)} hPa / Sat: ${String.format("%.1f", metrics.saturationVaporHpa)} hPa",
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
            }
            Text(
                text = if (condRisk) {
                    if (isPersian) "اختلاف دما و نقطه شبنم کم است؛ شبنم و مه‌گرفتگی محتمل است." else "Small dew-point spread; dew or fog formation likely."
                } else {
                    if (isPersian) "اختلاف دما و نقطه شبنم (${String.format("%.1f", metrics.dewPointSpreadC)}°C) مناسب است." else "Healthy dew-point spread (${String.format("%.1f", metrics.dewPointSpreadC)}°C)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// 38. Clear Sky Window Card
@Composable
fun ClearSkyWindowCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val h = metrics.clearSkyHoursNext24h
    val color = if (h >= 12) Color(0xFFFFD54F) else if (h >= 6) Color(0xFF81D4FA) else Color(0xFF90A4AE)

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "ساعات آسمان صاف (۲۴ ساعت)" else "Clear Sky Hours (24h)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPersian) "مناسب برای عکاسی، آفتاب و انرژی خورشیدی" else "Ideal for sunlight, sky shots & solar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "${h}h / 24h", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 39. Evapotranspiration / Watering Need Proxy Card
@Composable
fun EvapotranspirationCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val et = metrics.etProxyMm
    val (advice, color) = when {
        et >= 5.0 -> (if (isPersian) "تبخیر بالا؛ آبیاری منظم‌تر در ساعات خنک" else "High evaporation; water during cool hours") to Color(0xFFFF8A65)
        et >= 2.5 -> (if (isPersian) "تبخیر متوسط؛ آبیاری عادی کافیست" else "Moderate evaporation; standard watering") to Color(0xFFFFCA28)
        else -> (if (isPersian) "تبخیر کم؛ نیاز آبی پایین است" else "Low evaporation; minimal watering needed") to Color(0xFF66BB6A)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Eco, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "شاخص تبخیر و آبیاری (ET₀)" else "Evapotranspiration (ET₀)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "${String.format("%.1f", et)} mm", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 40. Smart Layering Advice Card
@Composable
fun SmartLayeringCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val swing = metrics.thermalTrend.diurnalSwing
    val rainRisk = metrics.rainWindow.hasRisk
    val tip = buildString {
        append(
            when {
                swing >= 11.0 -> if (isPersian) "نوسان دمای امروز زیاد است؛ لباس لایه‌ای بپوشید." else "Large temperature swing today; dress in layers."
                metrics.thermalTrend.maxNext24h <= 10.0 -> if (isPersian) "هوای سرد؛ پالتو و لایه عایق توصیه می‌شود." else "Cold day ahead; warm coat & insulating layer advised."
                metrics.thermalTrend.minNext24h >= 24.0 -> if (isPersian) "هوای گرم؛ لباس نازک و تنفس‌پذیر مناسب است." else "Warm throughout; breathable light clothing is best."
                else -> if (isPersian) "دمای متعادل؛ پوشش روزمره سبک کافیست." else "Mild temperatures; standard light wear works well."
            }
        )
        if (rainRisk) {
            append(if (isPersian) " لایه بیرونی ضدآب یا چتر همراه داشته باشید." else " Bring a waterproof outer layer or umbrella.")
        }
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = MaterialTheme.colorScheme.primary) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Checkroom, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isPersian) "پیشنهاد لایه‌بندی لباس" else "Smart Layering Guide",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(text = tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// 41. Best 3-Hour Outdoor Activity Window Card
@Composable
fun BestActivityWindowCard(
    metrics: DeepWeatherMetrics,
    isPersian: Boolean
) {
    val color = when {
        metrics.bestActivityScore >= 75 -> Color(0xFF66BB6A)
        metrics.bestActivityScore >= 50 -> Color(0xFFFFCA28)
        else -> Color(0xFFFF7043)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "بهترین بازه ۳ ساعته امروز" else "Best 3-Hour Window",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(text = metrics.bestActivityWindow, style = MaterialTheme.typography.bodySmall, color = color, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text = "${metrics.bestActivityScore}/100", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// 42. Weekly Stability & Trend Card
@Composable
fun WeeklyStabilityCard(
    metrics: DeepWeatherMetrics,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    val unit = if (useFahrenheit) "°F" else "°C"
    val avgDisp = if (useFahrenheit) metrics.weeklyAvgTempC * 9.0 / 5.0 + 32.0 else metrics.weeklyAvgTempC
    val spreadDisp = if (useFahrenheit) metrics.weeklyTempSpreadC * 9.0 / 5.0 else metrics.weeklyTempSpreadC
    val (stabilityText, color) = when {
        abs(metrics.weeklyTempSpreadC) >= 14.0 -> (if (isPersian) "هفته پرنوسان" else "Volatile week") to Color(0xFFFF7043)
        metrics.weeklyRainyDays >= 3 -> (if (isPersian) "هفته پربارش" else "Rainy week") to Color(0xFF4FC3F7)
        else -> (if (isPersian) "هفته پایدار" else "Stable week") to Color(0xFF66BB6A)
    }

    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = color) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPersian) "پایداری ۷ روز پیش رو" else "7-Day Stability Analysis",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(text = stabilityText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "Avg: ${avgDisp.roundToInt()}$unit  •  Spread: ${spreadDisp.roundToInt()}$unit  •  Rainy days: ${metrics.weeklyRainyDays}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
