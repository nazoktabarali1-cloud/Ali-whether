package com.abohava.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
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
import kotlin.math.abs
import kotlin.math.roundToInt

// 43. Moist Air Density Card
@Composable
fun AirDensityCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val rho = metrics.airDensityKgM3
    val note = when {
        rho >= 1.28 -> if (isPersian) "هوای چگال‌تر (مقاومت بیشتر در برابر باد/پهپاد)" else "Denser air (stronger lift & drag)"
        rho <= 1.15 -> if (isPersian) "هوای رقیق‌تر (مناسب‌تر برای دویدن با مقاومت کم)" else "Thinner air (less aerodynamic drag)"
        else -> if (isPersian) "چگالی استاندارد نزدیک سطح دریا" else "Near standard sea-level density"
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.Science,
        title = if (isPersian) "چگالی هوای مرطوب" else "Moist Air Density",
        subtitle = note,
        valueText = "${String.format("%.3f", rho)} kg/m³",
        accent = Color(0xFF90CAF9)
    )
}

// 44. Humidity Mixing Ratio Card
@Composable
fun HumidityRatioCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val ratio = metrics.humidityRatioGKg
    val note = when {
        ratio >= 14.0 -> if (isPersian) "محتوای بخار آب بالا (هوای شرجی)" else "High moisture content (muggy)"
        ratio <= 4.0 -> if (isPersian) "محتوای بخار آب کم (هوای خشک)" else "Low moisture content (dry air)"
        else -> if (isPersian) "میزان رطوبت مطلق در بازه متعادل" else "Moderate absolute moisture"
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.WaterDrop,
        title = if (isPersian) "نسبت اختلاط رطوبت" else "Humidity Ratio",
        subtitle = note,
        valueText = "${String.format("%.1f", ratio)} g/kg",
        accent = Color(0xFF4FC3F7)
    )
}

// 45. Vapor Pressure Deficit (VPD) Card
@Composable
fun VaporPressureDeficitCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val vpd = metrics.vpdKpa
    val (note, color) = when {
        vpd < 0.4 -> (if (isPersian) "خیلی مرطوب؛ تبخیر گیاه کند است" else "Very humid; slow transpiration") to Color(0xFF4FC3F7)
        vpd <= 1.2 -> (if (isPersian) "محدوده ایده‌آل برای رشد گیاهان و گلخانه" else "Optimal range for plant growth") to Color(0xFF66BB6A)
        vpd <= 1.8 -> (if (isPersian) "نسبتاً خشک؛ نیاز آبی گیاهان بالاتر می‌رود" else "Moderately dry; higher water demand") to Color(0xFFFFCA28)
        else -> (if (isPersian) "تنش خشکی بالا برای گیاهان" else "High drying stress for plants") to Color(0xFFEF5350)
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.Eco,
        title = if (isPersian) "کمبود فشار بخار (VPD)" else "Vapor Pressure Deficit (VPD)",
        subtitle = note,
        valueText = "${String.format("%.2f", vpd)} kPa",
        accent = color
    )
}

// 46. Growing Degree Days (GDD) Card
@Composable
fun GrowingDegreeDaysCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val gdd = metrics.growingDegreeDays
    val note = if (gdd > 0.0) {
        if (isPersian) "دمای فعال برای رشد گیاهان (پایه ۱۰°C)" else "Active thermal units for growth (base 10°C)"
    } else {
        if (isPersian) "زیر دمای پایه رشد؛ فعالیت گیاهی حداقل است" else "Below base temp; minimal growth activity"
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.Eco,
        title = if (isPersian) "درجه-روز رشد (GDD)" else "Growing Degree Days",
        subtitle = note,
        valueText = String.format("%.1f", gdd),
        accent = Color(0xFF81C784)
    )
}

// 47. Heating & Cooling Degree Days (HDD / CDD) Card
@Composable
fun HeatingCoolingDegreeDaysCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val isHeating = metrics.heatingDegreeDays >= metrics.coolingDegreeDays
    val value = if (isHeating) metrics.heatingDegreeDays else metrics.coolingDegreeDays
    val title = if (isPersian) "بار انرژی (HDD / CDD)" else "Energy Degree Days"
    val note = if (isHeating) {
        if (isPersian) "نیاز به گرمایش (پایه ۱۸°C)" else "Heating demand (base 18°C)"
    } else {
        if (isPersian) "نیاز به سرمایش (پایه ۱۸°C)" else "Cooling demand (base 18°C)"
    }
    val tag = if (isHeating) "HDD ${String.format("%.1f", value)}" else "CDD ${String.format("%.1f", value)}"
    MetricInsightRowCard(
        icon = Icons.Rounded.Bolt,
        title = title,
        subtitle = note,
        valueText = tag,
        accent = if (isHeating) Color(0xFFFF8A65) else Color(0xFF4FC3F7)
    )
}

// 48. 15-Day Linear Regression Temperature Trend Card
@Composable
fun LinearTempTrend15dCard(metrics: AdvancedWeatherMetrics, useFahrenheit: Boolean, isPersian: Boolean) {
    val slope = if (useFahrenheit) metrics.linearSlopePerDayC * 9.0 / 5.0 else metrics.linearSlopePerDayC
    val total = if (useFahrenheit) metrics.linearTempDelta15dC * 9.0 / 5.0 else metrics.linearTempDelta15dC
    val unit = if (useFahrenheit) "°F" else "°C"
    val sign = if (total >= 0.0) "+" else ""
    val (label, color) = when {
        metrics.linearSlopePerDayC >= 0.25 -> (if (isPersian) "روند افزایشی دما در ۱۵ روز آینده" else "Warming trend over next 15 days") to Color(0xFFFF8A65)
        metrics.linearSlopePerDayC <= -0.25 -> (if (isPersian) "روند کاهشی دما در ۱۵ روز آینده" else "Cooling trend over next 15 days") to Color(0xFF4FC3F7)
        else -> (if (isPersian) "روند دمایی نسبتاً ثابت" else "Flat / steady 15-day trend") to Color(0xFF66BB6A)
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.ShowChart,
        title = if (isPersian) "رگرسیون خطی ۱۵ روزه" else "15-Day Linear Trend",
        subtitle = label,
        valueText = "$sign${String.format("%.1f", total)}$unit (${String.format("%.2f", slope)}/d)",
        accent = color
    )
}

// 49. Historical Temperature Anomaly Card
@Composable
fun HistoricalAnomalyCard(metrics: AdvancedWeatherMetrics, useFahrenheit: Boolean, isPersian: Boolean) {
    val diff = if (useFahrenheit) metrics.anomalyVsHistoryC * 9.0 / 5.0 else metrics.anomalyVsHistoryC
    val avg = if (useFahrenheit) metrics.historicalAvgHighC * 9.0 / 5.0 + 32.0 else metrics.historicalAvgHighC
    val unit = if (useFahrenheit) "°F" else "°C"
    val sign = if (diff >= 0.0) "+" else ""
    val subtitle = if (metrics.hasHistoricalBaseline) {
        if (isPersian) "میانگین بیشینه ۷ روز قبل: ${avg.roundToInt()}$unit" else "7-day avg high: ${avg.roundToInt()}$unit"
    } else {
        if (isPersian) "داده تاریخی هنوز بارگذاری نشده است" else "Historical baseline loading..."
    }
    val color = when {
        abs(metrics.anomalyVsHistoryC) < 1.5 -> Color(0xFF66BB6A)
        metrics.anomalyVsHistoryC > 0 -> Color(0xFFFF8A65)
        else -> Color(0xFF4FC3F7)
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.CompareArrows,
        title = if (isPersian) "انحراف دمای امروز" else "Temperature Anomaly",
        subtitle = subtitle,
        valueText = if (metrics.hasHistoricalBaseline) "$sign${String.format("%.1f", diff)}$unit" else "--",
        accent = color
    )
}

// 50. Precipitation Balance & Drought/Flood Risk Card
@Composable
fun PrecipitationAccumulationRiskCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val pastRain = metrics.past7dPrecipMm
    val upcomingDays = metrics.upcomingRainyDaysCount
    val (status, color) = when {
        pastRain >= 35.0 || upcomingDays >= 6 -> (if (isPersian) "رطوبت خاک بالا / ریسک آبگرفتگی" else "Wet balance / runoff risk") to Color(0xFF4FC3F7)
        pastRain <= 1.0 && upcomingDays == 0 -> (if (isPersian) "بیلان خشک / نیاز به آبیاری" else "Dry balance / irrigation advised") to Color(0xFFFFB74D)
        else -> (if (isPersian) "تعادل بارش متعادل" else "Balanced precipitation outlook") to Color(0xFF66BB6A)
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.Grain,
        title = if (isPersian) "بیلان بارش (گذشته + پیش رو)" else "Precipitation Balance",
        subtitle = status,
        valueText = "${String.format("%.1f", pastRain)}mm • ${upcomingDays}d",
        accent = color
    )
}

// 51. Wind Shear / Volatility (CV% & Gust Factor) Card
@Composable
fun WindShearVolatilityCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val cv = metrics.windCvPercent
    val gf = metrics.windGustProxyFactor
    val (label, color) = when {
        cv >= 55.0 || gf >= 2.2 -> (if (isPersian) "تلاطم زیاد باد در طول روز" else "High wind volatility") to Color(0xFFEF5350)
        cv >= 30.0 -> (if (isPersian) "تغییرات متوسط باد" else "Moderate wind volatility") to Color(0xFFFFCA28)
        else -> (if (isPersian) "جریان باد پایدار و کم‌نوسان" else "Steady, predictable wind") to Color(0xFF66BB6A)
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.Air,
        title = if (isPersian) "ضریب تلاطم باد (CV%)" else "Wind Volatility",
        subtitle = label,
        valueText = "${cv.roundToInt()}% • x${String.format("%.1f", gf)}",
        accent = color
    )
}

// 52. Comfort Zone Duration Card
@Composable
fun ComfortZoneDurationCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val h = metrics.comfortZoneHours
    val color = when {
        h >= 12 -> Color(0xFF66BB6A)
        h >= 6 -> Color(0xFFFFCA28)
        else -> Color(0xFFFF8A65)
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.Schedule,
        title = if (isPersian) "ساعات آسایش دمایی (۱۸–۲۶°)" else "Comfort Zone Hours",
        subtitle = if (isPersian) "تعداد ساعات مطبوع و بدون بارش سنگین" else "Pleasant, dry hours in next 24h",
        valueText = "${h}h / 24h",
        accent = color
    )
}

// 53. Visibility & Fog Index Card
@Composable
fun VisibilityFogRiskEngineCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val score = metrics.visibilityScore
    val (note, color) = when {
        score >= 80 -> (if (isPersian) "دید افقی عالی" else "Excellent visibility") to Color(0xFF66BB6A)
        score >= 50 -> (if (isPersian) "دید متوسط؛ احتمال غبار یا مه رقیق" else "Moderate; slight haze/mist possible") to Color(0xFFFFCA28)
        else -> (if (isPersian) "دید محدود؛ احتیاط در رانندگی" else "Reduced visibility; drive cautiously") to Color(0xFFEF5350)
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.Visibility,
        title = if (isPersian) "شاخص شفافیت و دید" else "Visibility Clarity Index",
        subtitle = note,
        valueText = "$score / 100",
        accent = color
    )
}

// 54. Approximate Daily UV Dose Card
@Composable
fun UvExposureDoseCard(metrics: AdvancedWeatherMetrics, isPersian: Boolean) {
    val dose = metrics.uvDailyDoseApprox
    val (label, color) = when {
        dose >= 45.0 -> (if (isPersian) "بار پرتویی بسیار بالا (محافظت قوی)" else "Very high cumulative UV load") to Color(0xFFEF5350)
        dose >= 25.0 -> (if (isPersian) "بار پرتویی متوسط تا زیاد" else "Moderate-high daily UV load") to Color(0xFFFFB74D)
        else -> (if (isPersian) "بار پرتویی کم" else "Low cumulative UV load") to Color(0xFF66BB6A)
    }
    MetricInsightRowCard(
        icon = Icons.Rounded.WbSunny,
        title = if (isPersian) "دوز تجمعی اشعه UV" else "Daily UV Dose Est.",
        subtitle = label,
        valueText = "${String.format("%.1f", dose)} • ${String.format("%.1f", metrics.daylightHours)}h",
        accent = color
    )
}

@Composable
private fun MetricInsightRowCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    valueText: String,
    accent: Color
) {
    GlassSurface(modifier = Modifier.fillMaxWidth(), accentGlow = accent) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}
