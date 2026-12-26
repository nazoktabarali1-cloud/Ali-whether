package com.abohava.weather.ui.components

import com.abohava.weather.data.CurrentWeather
import com.abohava.weather.data.DailyForecastItem
import com.abohava.weather.data.HistoricalDayItem
import com.abohava.weather.data.HourlyForecastItem
import com.abohava.weather.data.WeatherForecast
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt

data class AdvancedWeatherMetrics(
    val airDensityKgM3: Double,
    val humidityRatioGKg: Double,
    val vpdKpa: Double,
    val growingDegreeDays: Double,
    val heatingDegreeDays: Double,
    val coolingDegreeDays: Double,
    val linearSlopePerDayC: Double,
    val linearTempDelta15dC: Double,
    val hasHistoricalBaseline: Boolean,
    val historicalAvgHighC: Double,
    val anomalyVsHistoryC: Double,
    val past7dPrecipMm: Double,
    val upcomingRainyDaysCount: Int,
    val windCvPercent: Double,
    val windGustProxyFactor: Double,
    val comfortZoneHours: Int,
    val visibilityScore: Int,
    val uvDailyDoseApprox: Double,
    val daylightHours: Double
)

object AdvancedInsightsEngine {

    private const val RD = 287.058 // Dry air gas constant J/(kg·K)
    private const val RV = 461.495 // Water vapor gas constant J/(kg·K)

    fun analyze(
        forecast: WeatherForecast,
        historyItems: List<HistoricalDayItem>
    ): AdvancedWeatherMetrics {
        val current: CurrentWeather = forecast.current
        val hourly: List<HourlyForecastItem> = forecast.hourly
        val daily: List<DailyForecastItem> = forecast.daily
        val today: DailyForecastItem? = daily.firstOrNull()

        val tempK = current.temperatureC + 273.15
        val pressurePa = (if (current.pressureHpa > 800.0) current.pressureHpa else 1013.25) * 100.0
        val satVaporHpa = 6.112 * exp((17.67 * current.temperatureC) / (current.temperatureC + 243.5))
        val actualVaporHpa = satVaporHpa * (current.humidityPercent.coerceIn(1, 100) / 100.0)
        val vaporPa = actualVaporHpa * 100.0
        val dryPa = (pressurePa - vaporPa).coerceAtLeast(1000.0)

        // Exact moist air density (kg/m^3)
        val airDensity = (dryPa / (RD * tempK)) + (vaporPa / (RV * tempK))

        // Humidity / Mixing ratio (g of water vapor per kg of dry air)
        val pressureHpaSafe = (pressurePa / 100.0).coerceAtLeast(500.0)
        val humidityRatio = (621.97 * (actualVaporHpa / (pressureHpaSafe - actualVaporHpa).coerceAtLeast(1.0)))
            .coerceIn(0.0, 50.0)

        // Vapor Pressure Deficit (kPa)
        val vpdKpa = ((satVaporHpa - actualVaporHpa) / 10.0).coerceAtLeast(0.0)

        // Degree Days (GDD base 10°C, HDD/CDD base 18°C)
        val tMeanToday = if (today != null) (today.minTempC + today.maxTempC) / 2.0 else current.temperatureC
        val gdd = (tMeanToday - 10.0).coerceAtLeast(0.0)
        val hdd = (18.0 - tMeanToday).coerceAtLeast(0.0)
        val cdd = (tMeanToday - 18.0).coerceAtLeast(0.0)

        // Linear Regression slope over available daily forecast (up to 15 days)
        val slope = computeLinearSlope(daily.map { (it.minTempC + it.maxTempC) / 2.0 })
        val delta15d = slope * (daily.size - 1).coerceAtLeast(0)

        // Historical anomaly (compare today's max vs 7-day average max)
        val hasHistory = historyItems.isNotEmpty()
        val histAvgHigh = if (hasHistory) historyItems.map { it.maxTempC }.average() else (today?.maxTempC ?: current.temperatureC)
        val anomaly = (today?.maxTempC ?: current.temperatureC) - histAvgHigh
        val past7dRain = historyItems.sumOf { it.precipitationMm }
        val upcomingRainyDays = daily.count { it.precipitationProbability >= 40 }

        // Wind volatility (CV% and Gust Proxy Factor)
        val (cvPercent, gustFactor) = if (hourly.size >= 2) {
            val winds = hourly.map { it.windSpeedKmh }
            val avg = winds.average().coerceAtLeast(0.5)
            val stdDev = sqrt(winds.map { (it - avg).pow(2) }.average())
            val maxW = winds.maxOrNull() ?: avg
            ((stdDev / avg) * 100.0).coerceIn(0.0, 200.0) to (maxW / avg).coerceIn(1.0, 5.0)
        } else {
            0.0 to 1.0
        }

        // Comfort zone hours in next 24h (18°C to 26°C, low rain prob)
        val comfortHours = hourly.count { it.temperatureC in 18.0..26.0 && it.precipitationProbability < 40 }

        // Visibility & dew-point spread score (0-100)
        val spread = (current.temperatureC - current.dewPointC).coerceAtLeast(0.0)
        val visScore = when {
            current.visibilityKm >= 10.0 -> 95
            current.visibilityKm >= 6.0 -> 80
            current.visibilityKm >= 3.0 -> 55
            current.visibilityKm > 0.0 -> 25
            else -> if (spread <= 2.0) 40 else 75
        }.let { base -> if (spread <= 2.0) (base - 15).coerceAtLeast(10) else base }

        // Daylight duration & approximate UV dose
        val daylight = computeDaylightHours(today)
        val uvMax = today?.uvIndexMax ?: current.uvIndex
        val uvDose = (uvMax * (daylight * 0.48)).coerceAtLeast(0.0)

        return AdvancedWeatherMetrics(
            airDensityKgM3 = airDensity,
            humidityRatioGKg = humidityRatio,
            vpdKpa = vpdKpa,
            growingDegreeDays = gdd,
            heatingDegreeDays = hdd,
            coolingDegreeDays = cdd,
            linearSlopePerDayC = slope,
            linearTempDelta15dC = delta15d,
            hasHistoricalBaseline = hasHistory,
            historicalAvgHighC = histAvgHigh,
            anomalyVsHistoryC = anomaly,
            past7dPrecipMm = past7dRain,
            upcomingRainyDaysCount = upcomingRainyDays,
            windCvPercent = cvPercent,
            windGustProxyFactor = gustFactor,
            comfortZoneHours = comfortHours,
            visibilityScore = visScore,
            uvDailyDoseApprox = uvDose,
            daylightHours = daylight
        )
    }

    private fun computeLinearSlope(values: List<Double>): Double {
        val n = values.size
        if (n < 2) return 0.0
        val meanX = (n - 1) / 2.0
        val meanY = values.average()
        var num = 0.0
        var den = 0.0
        for (i in 0 until n) {
            val dx = i - meanX
            num += dx * (values[i] - meanY)
            den += dx * dx
        }
        return if (den > 0.0) num / den else 0.0
    }

    private fun computeDaylightHours(today: DailyForecastItem?): Double {
        if (today == null || today.sunriseTime.isBlank() || today.sunsetTime.isBlank()) return 12.0
        val sr = parseToMinutes(today.sunriseTime)
        val ss = parseToMinutes(today.sunsetTime)
        return ((ss - sr).coerceAtLeast(60)) / 60.0
    }

    private fun parseToMinutes(hhmm: String): Int {
        val p = hhmm.split(":")
        if (p.size < 2) return 0
        return (p[0].toIntOrNull() ?: 0) * 60 + (p[1].toIntOrNull() ?: 0)
    }
}
