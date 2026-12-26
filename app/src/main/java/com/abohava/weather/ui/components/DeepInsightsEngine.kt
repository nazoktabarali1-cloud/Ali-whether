package com.abohava.weather.ui.components

import com.abohava.weather.data.AirQualityData
import com.abohava.weather.data.CurrentWeather
import com.abohava.weather.data.DailyForecastItem
import com.abohava.weather.data.HistoricalDayItem
import com.abohava.weather.data.HourlyForecastItem
import com.abohava.weather.data.WeatherForecast
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class RainWindowResult(
    val hasRisk: Boolean,
    val startTime: String,
    val peakTime: String,
    val endTime: String,
    val maxProbability: Int,
    val rainyHoursCount: Int
)

data class ThermalTrendResult(
    val tempChange6h: Double,
    val minNext24h: Double,
    val maxNext24h: Double,
    val diurnalSwing: Double,
    val coldestTime: String,
    val warmestTime: String
)

data class WindStabilityResult(
    val avgKmh: Double,
    val maxKmh: Double,
    val peakTime: String,
    val variabilityKmh: Double
)

data class AqiTrendResult(
    val currentAqi: Int,
    val avgAqi: Int,
    val peakAqi: Int,
    val deltaNext6h: Int
)

data class DeepWeatherMetrics(
    val overallScore: Int,
    val comfortSubScore: Int,
    val airSubScore: Int,
    val rainSubScore: Int,
    val windSubScore: Int,
    val wetBulbTempC: Double,
    val saturationVaporHpa: Double,
    val actualVaporHpa: Double,
    val dewPointSpreadC: Double,
    val clearSkyHoursNext24h: Int,
    val bestActivityWindow: String,
    val bestActivityScore: Int,
    val etProxyMm: Double,
    val weeklyAvgTempC: Double,
    val weeklyTempSpreadC: Double,
    val weeklyRainyDays: Int,
    val rainWindow: RainWindowResult,
    val thermalTrend: ThermalTrendResult,
    val windStability: WindStabilityResult,
    val aqiTrend: AqiTrendResult?
)

object DeepInsightsEngine {

    fun analyze(
        forecast: WeatherForecast,
        historyItems: List<HistoricalDayItem>
    ): DeepWeatherMetrics {
        val current: CurrentWeather = forecast.current
        val hourly: List<HourlyForecastItem> = forecast.hourly
        val daily: List<DailyForecastItem> = forecast.daily
        val aqi: AirQualityData? = forecast.airQuality

        val wetBulbC = calculateStullWetBulbC(current.temperatureC, current.humidityPercent.toDouble())
        val satVapor = calculateSaturationVaporPressureHpa(current.temperatureC)
        val actualVapor = satVapor * (current.humidityPercent / 100.0)
        val dewSpread = (current.temperatureC - current.dewPointC).coerceAtLeast(0.0)

        val rainWindow = computeRainWindow(hourly)
        val thermalTrend = computeThermalTrend(current, hourly, daily.firstOrNull())
        val windStability = computeWindStability(current, hourly)
        val aqiTrend = computeAqiTrend(aqi)

        val clearHours = hourly.count { it.weatherCode == 0 || it.weatherCode == 1 }
        val (bestWindow, bestScore) = computeBestActivityWindow(hourly, aqi)

        val etProxy = computeEvapotranspirationProxy(current, daily.firstOrNull())

        val next7 = daily.take(7)
        val weeklyAvg = if (next7.isNotEmpty()) {
            next7.map { (it.minTempC + it.maxTempC) / 2.0 }.average()
        } else {
            current.temperatureC
        }
        val weeklySpread = if (next7.size >= 2) {
            (next7.maxOf { it.maxTempC } - next7.minOf { it.minTempC }).coerceAtLeast(0.0)
        } else {
            thermalTrend.diurnalSwing
        }
        val weeklyRainyDays = next7.count { it.precipitationProbability >= 40 }

        val comfortSub = (100 - (abs(current.feelsLikeC - 21.0) * 3.8).roundToInt()).coerceIn(10, 100)
        val airSub = when {
            aqi == null -> 75
            aqi.europeanAqi <= 20 -> 100
            aqi.europeanAqi <= 40 -> 88
            aqi.europeanAqi <= 60 -> 70
            aqi.europeanAqi <= 80 -> 45
            else -> 20
        }
        val rainSub = (100 - (rainWindow.maxProbability * 0.85).roundToInt()).coerceIn(10, 100)
        val windSub = (100 - (windStability.maxKmh * 1.4).roundToInt()).coerceIn(10, 100)

        val histBonus = if (historyItems.isNotEmpty()) {
            val yesterday = historyItems.first()
            if (abs((daily.firstOrNull()?.maxTempC ?: current.temperatureC) - yesterday.maxTempC) <= 2.5) 4 else 0
        } else {
            0
        }

        val overall = ((comfortSub * 0.35 + airSub * 0.25 + rainSub * 0.22 + windSub * 0.18).roundToInt() + histBonus)
            .coerceIn(5, 100)

        return DeepWeatherMetrics(
            overallScore = overall,
            comfortSubScore = comfortSub,
            airSubScore = airSub,
            rainSubScore = rainSub,
            windSubScore = windSub,
            wetBulbTempC = wetBulbC,
            saturationVaporHpa = satVapor,
            actualVaporHpa = actualVapor,
            dewPointSpreadC = dewSpread,
            clearSkyHoursNext24h = clearHours,
            bestActivityWindow = bestWindow,
            bestActivityScore = bestScore,
            etProxyMm = etProxy,
            weeklyAvgTempC = weeklyAvg,
            weeklyTempSpreadC = weeklySpread,
            weeklyRainyDays = weeklyRainyDays,
            rainWindow = rainWindow,
            thermalTrend = thermalTrend,
            windStability = windStability,
            aqiTrend = aqiTrend
        )
    }

    // Stull (2011) empirical formula for Wet-Bulb temperature (°C)
    private fun calculateStullWetBulbC(tempC: Double, rhPercent: Double): Double {
        val rh = rhPercent.coerceIn(5.0, 99.0)
        val term1 = tempC * atan(0.151977 * sqrt(rh + 8.313659))
        val term2 = atan(tempC + rh) - atan(rh - 1.676331)
        val term3 = 0.00391838 * rh.pow(1.5) * atan(0.023101 * rh)
        return term1 + term2 + term3 - 4.686035
    }

    // Magnus-Tetens saturation vapor pressure (hPa)
    private fun calculateSaturationVaporPressureHpa(tempC: Double): Double {
        return 6.112 * exp((17.67 * tempC) / (tempC + 243.5))
    }

    private fun computeRainWindow(hourly: List<HourlyForecastItem>): RainWindowResult {
        if (hourly.isEmpty()) {
            return RainWindowResult(false, "--:--", "--:--", "--:--", 0, 0)
        }
        val peakItem = hourly.maxByOrNull { it.precipitationProbability } ?: hourly.first()
        val rainyItems = hourly.filter { it.precipitationProbability >= 40 }
        return if (rainyItems.isEmpty()) {
            RainWindowResult(
                hasRisk = false,
                startTime = "--:--",
                peakTime = peakItem.timeLabel,
                endTime = "--:--",
                maxProbability = peakItem.precipitationProbability,
                rainyHoursCount = 0
            )
        } else {
            RainWindowResult(
                hasRisk = true,
                startTime = rainyItems.first().timeLabel,
                peakTime = peakItem.timeLabel,
                endTime = rainyItems.last().timeLabel,
                maxProbability = peakItem.precipitationProbability,
                rainyHoursCount = rainyItems.size
            )
        }
    }

    private fun computeThermalTrend(
        current: CurrentWeather,
        hourly: List<HourlyForecastItem>,
        today: DailyForecastItem?
    ): ThermalTrendResult {
        if (hourly.isEmpty()) {
            val minT = today?.minTempC ?: current.temperatureC
            val maxT = today?.maxTempC ?: current.temperatureC
            return ThermalTrendResult(0.0, minT, maxT, maxT - minT, "--:--", "--:--")
        }
        val target6h = hourly.getOrElse(minOf(6, hourly.lastIndex)) { hourly.last() }
        val minItem = hourly.minByOrNull { it.temperatureC } ?: hourly.first()
        val maxItem = hourly.maxByOrNull { it.temperatureC } ?: hourly.first()
        val swing = (maxItem.temperatureC - minItem.temperatureC).coerceAtLeast(0.0)
        return ThermalTrendResult(
            tempChange6h = target6h.temperatureC - current.temperatureC,
            minNext24h = minItem.temperatureC,
            maxNext24h = maxItem.temperatureC,
            diurnalSwing = swing,
            coldestTime = minItem.timeLabel,
            warmestTime = maxItem.timeLabel
        )
    }

    private fun computeWindStability(
        current: CurrentWeather,
        hourly: List<HourlyForecastItem>
    ): WindStabilityResult {
        if (hourly.isEmpty()) {
            return WindStabilityResult(current.windSpeedKmh, current.windSpeedKmh, "--:--", 0.0)
        }
        val avg = hourly.map { it.windSpeedKmh }.average()
        val peakItem = hourly.maxByOrNull { it.windSpeedKmh } ?: hourly.first()
        val variance = hourly.map { (it.windSpeedKmh - avg).pow(2) }.average()
        return WindStabilityResult(
            avgKmh = avg,
            maxKmh = peakItem.windSpeedKmh,
            peakTime = peakItem.timeLabel,
            variabilityKmh = sqrt(variance)
        )
    }

    private fun computeAqiTrend(aqi: AirQualityData?): AqiTrendResult? {
        if (aqi == null) return null
        val list = aqi.hourlyAqi
        if (list.isEmpty()) {
            return AqiTrendResult(aqi.europeanAqi, aqi.europeanAqi, aqi.europeanAqi, 0)
        }
        val avg = list.average().roundToInt()
        val peak = (list.maxOrNull() ?: aqi.europeanAqi.toDouble()).roundToInt()
        val next6hIdx = minOf(6, list.lastIndex)
        val delta = list[next6hIdx].roundToInt() - aqi.europeanAqi
        return AqiTrendResult(
            currentAqi = aqi.europeanAqi,
            avgAqi = avg,
            peakAqi = peak,
            deltaNext6h = delta
        )
    }

    private fun computeBestActivityWindow(
        hourly: List<HourlyForecastItem>,
        aqi: AirQualityData?
    ): Pair<String, Int> {
        if (hourly.size < 3) return "--:--" to 70
        var bestScore = -1
        var bestLabel = hourly.first().timeLabel
        val aqiPenalty = if ((aqi?.europeanAqi ?: 0) > 65) 25 else if ((aqi?.europeanAqi ?: 0) > 40) 10 else 0

        for (i in 0..(hourly.size - 3)) {
            val window = hourly.subList(i, i + 3)
            val avgTemp = window.map { it.temperatureC }.average()
            val maxRain = window.maxOf { it.precipitationProbability }
            val avgWind = window.map { it.windSpeedKmh }.average()

            var score = 100 - aqiPenalty
            score -= (abs(avgTemp - 20.0) * 2.5).roundToInt()
            score -= (maxRain * 0.7).roundToInt()
            if (avgWind > 20.0) score -= ((avgWind - 20.0) * 1.4).roundToInt()
            score = score.coerceIn(5, 100)

            if (score > bestScore) {
                bestScore = score
                bestLabel = "${window.first().timeLabel} - ${window.last().timeLabel}"
            }
        }
        return bestLabel to bestScore
    }

    // Simplified daily evapotranspiration estimate (mm/day)
    private fun computeEvapotranspirationProxy(
        current: CurrentWeather,
        today: DailyForecastItem?
    ): Double {
        val avgTemp = if (today != null) (today.minTempC + today.maxTempC) / 2.0 else current.temperatureC
        val dryness = (100 - current.humidityPercent).coerceAtLeast(5) / 100.0
        val windFactor = (1.0 + current.windSpeedKmh / 40.0).coerceAtMost(2.0)
        val uvFactor = (0.7 + (today?.uvIndexMax ?: current.uvIndex) / 12.0).coerceAtMost(1.8)
        return ((avgTemp.coerceAtLeast(2.0) * 0.16) * dryness * windFactor * uvFactor).coerceIn(0.4, 9.5)
    }
}
