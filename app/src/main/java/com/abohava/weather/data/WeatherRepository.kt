package com.abohava.weather.data

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CityLocation(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val key: String
        get() = "${name.lowercase()}_${latitude}_${longitude}"
}

data class CurrentWeather(
    val cityName: String,
    val country: String,
    val temperatureC: Double,
    val feelsLikeC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val windDirectionDeg: Int,
    val pressureHpa: Double,
    val visibilityKm: Double,
    val dewPointC: Double,
    val uvIndex: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val lastUpdated: String
)

data class AirQualityData(
    val europeanAqi: Int,
    val pm25: Double,
    val pm10: Double,
    val hourlyAqi: List<Double> = emptyList()
)

data class HourlyForecastItem(
    val timeLabel: String,
    val temperatureC: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val windSpeedKmh: Double
)

data class DailyForecastItem(
    val dateLabel: String,
    val minTempC: Double,
    val maxTempC: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val uvIndexMax: Double,
    val sunriseTime: String,
    val sunsetTime: String
)

data class HistoricalDayItem(
    val dateLabel: String,
    val minTempC: Double,
    val maxTempC: Double,
    val precipitationMm: Double,
    val weatherCode: Int
)

data class WeatherForecast(
    val current: CurrentWeather,
    val airQuality: AirQualityData?,
    val hourly: List<HourlyForecastItem>,
    val daily: List<DailyForecastItem>,
    val isFromCache: Boolean = false
)

class WeatherRepository {

    suspend fun reverseGeocode(
        context: Context,
        latitude: Double,
        longitude: Double,
        language: String
    ): CityLocation = withContext(Dispatchers.IO) {
        val fallbackName = if (language == "fa") "موقعیت من" else "My Location"

        val nominatim = runCatching {
            val url =
                "https://nominatim.openstreetmap.org/reverse?format=json&lat=$latitude&lon=$longitude" +
                    "&zoom=10&addressdetails=1&accept-language=$language"
            val body = httpGet(url, userAgent = "AliWhetherApp/2.2")
            val json = JSONObject(body)
            val addr = json.optJSONObject("address")
            val cityName = addr?.optString("city")
                ?.takeIf { it.isNotBlank() }
                ?: addr?.optString("town")?.takeIf { it.isNotBlank() }
                ?: addr?.optString("village")?.takeIf { it.isNotBlank() }
                ?: addr?.optString("county")?.takeIf { it.isNotBlank() }
                ?: addr?.optString("state")?.takeIf { it.isNotBlank() }
            val countryName = addr?.optString("country").orEmpty()
            if (!cityName.isNullOrBlank()) {
                CityLocation(
                    name = cityName,
                    country = countryName,
                    latitude = latitude,
                    longitude = longitude
                )
            } else {
                null
            }
        }.getOrNull()

        if (nominatim != null) return@withContext nominatim

        val androidCity = runCatching {
            val locale = if (language == "fa") Locale("fa", "IR") else Locale.ENGLISH
            @Suppress("DEPRECATION")
            val results = Geocoder(context, locale).getFromLocation(latitude, longitude, 1)
            val first = results?.firstOrNull()
            val name = first?.locality
                ?: first?.subAdminArea
                ?: first?.adminArea
            val country = first?.countryName.orEmpty()
            if (!name.isNullOrBlank()) {
                CityLocation(
                    name = name,
                    country = country,
                    latitude = latitude,
                    longitude = longitude
                )
            } else {
                null
            }
        }.getOrNull()

        androidCity ?: CityLocation(
            name = fallbackName,
            country = "",
            latitude = latitude,
            longitude = longitude
        )
    }

    suspend fun searchCity(query: String, language: String): Result<CityLocation> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = query.trim()
                val encoded = URLEncoder.encode(trimmed, "UTF-8")

                val openMeteoResult = runCatching {
                    val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=$language&format=json"
                    val response = httpGet(url)
                    val json = JSONObject(response)
                    val results = json.optJSONArray("results")
                    if (results != null && results.length() > 0) {
                        val item = results.getJSONObject(0)
                        CityLocation(
                            name = item.optString("name", trimmed),
                            country = item.optString("country", ""),
                            latitude = item.getDouble("latitude"),
                            longitude = item.getDouble("longitude")
                        )
                    } else {
                        null
                    }
                }.getOrNull()

                if (openMeteoResult != null) {
                    return@runCatching openMeteoResult
                }

                val nominatimUrl =
                    "https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=1&accept-language=$language"
                val nominatimResp = httpGet(nominatimUrl, userAgent = "AliWhetherApp/2.2")
                val arr = JSONArray(nominatimResp)
                if (arr.length() == 0) {
                    throw IllegalStateException("Location not found")
                }
                val item = arr.getJSONObject(0)
                val displayName = item.optString("display_name", trimmed)
                val parts = displayName.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val shortName = parts.take(2).joinToString("، ")
                val countryName = parts.lastOrNull().orEmpty()
                CityLocation(
                    name = if (shortName.isNotBlank()) shortName else trimmed,
                    country = countryName,
                    latitude = item.getString("lat").toDouble(),
                    longitude = item.getString("lon").toDouble()
                )
            }
        }

    suspend fun fetchHistoricalLast7Days(
        city: CityLocation,
        cacheStore: FavoritesStore? = null
    ): Result<List<HistoricalDayItem>> =
        withContext(Dispatchers.IO) {
            val networkResult = runCatching {
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -1)
                val endDate = fmt.format(cal.time)
                cal.add(Calendar.DAY_OF_YEAR, -6)
                val startDate = fmt.format(cal.time)

                val url =
                    "https://archive-api.open-meteo.com/v1/archive?latitude=${city.latitude}&longitude=${city.longitude}" +
                        "&start_date=$startDate&end_date=$endDate" +
                        "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum&timezone=auto"
                val response = httpGet(url)
                cacheStore?.saveCachedHistoryJson(city.key, response)
                parseHistorical(response)
            }

            if (networkResult.isSuccess) {
                networkResult
            } else {
                val cached = cacheStore?.loadCachedHistoryJson(city.key)
                if (cached != null) {
                    runCatching { parseHistorical(cached) }
                } else {
                    networkResult
                }
            }
        }

    private fun parseHistorical(response: String): List<HistoricalDayItem> {
        val daily = JSONObject(response).getJSONObject("daily")
        val dates = daily.getJSONArray("time")
        val maxTemps = daily.getJSONArray("temperature_2m_max")
        val minTemps = daily.getJSONArray("temperature_2m_min")
        val precips = daily.optJSONArray("precipitation_sum")
        val codes = daily.optJSONArray("weather_code")

        val list = mutableListOf<HistoricalDayItem>()
        for (i in 0 until dates.length()) {
            val rawDate = dates.getString(i)
            val shortDate = if (rawDate.length >= 10) rawDate.substring(5, 10) else rawDate
            list.add(
                HistoricalDayItem(
                    dateLabel = shortDate,
                    minTempC = if (!minTemps.isNull(i)) minTemps.getDouble(i) else 0.0,
                    maxTempC = if (!maxTemps.isNull(i)) maxTemps.getDouble(i) else 0.0,
                    precipitationMm = if (precips != null && !precips.isNull(i)) precips.getDouble(i) else 0.0,
                    weatherCode = if (codes != null && !codes.isNull(i)) codes.getInt(i) else 0
                )
            )
        }
        return list.reversed()
    }

    suspend fun fetchWeatherForecast(
        city: CityLocation,
        cacheStore: FavoritesStore? = null
    ): Result<WeatherForecast> =
        withContext(Dispatchers.IO) {
            val networkResult = runCatching {
                val url =
                    "https://api.open-meteo.com/v1/forecast?latitude=${city.latitude}&longitude=${city.longitude}" +
                        "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m,wind_direction_10m,pressure_msl,uv_index,visibility,dew_point_2m" +
                        "&hourly=temperature_2m,weather_code,precipitation_probability,wind_speed_10m" +
                        "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,uv_index_max,sunrise,sunset" +
                        "&forecast_days=15&timezone=auto"
                val weatherResponse = httpGet(url)
                val aqiResponse = fetchAirQualityJsonSafe(city.latitude, city.longitude)
                cacheStore?.saveCachedWeatherJson(city.key, weatherResponse, aqiResponse)
                parseWeatherForecast(city, weatherResponse, aqiResponse, isFromCache = false)
            }

            if (networkResult.isSuccess) {
                networkResult
            } else {
                val cached = cacheStore?.loadCachedWeatherJson(city.key)
                if (cached != null) {
                    runCatching {
                        parseWeatherForecast(city, cached.first, cached.second, isFromCache = true)
                    }
                } else {
                    networkResult
                }
            }
        }

    private fun parseWeatherForecast(
        city: CityLocation,
        weatherResponse: String,
        aqiResponse: String?,
        isFromCache: Boolean
    ): WeatherForecast {
        val root = JSONObject(weatherResponse)
        val currentJson = root.getJSONObject("current")
        val currentTime = currentJson.optString("time", "")

        val visibilityMeters = if (!currentJson.isNull("visibility")) {
            currentJson.optDouble("visibility", 0.0)
        } else {
            0.0
        }

        val current = CurrentWeather(
            cityName = city.name,
            country = city.country,
            temperatureC = currentJson.getDouble("temperature_2m"),
            feelsLikeC = currentJson.getDouble("apparent_temperature"),
            humidityPercent = currentJson.getInt("relative_humidity_2m"),
            windSpeedKmh = currentJson.getDouble("wind_speed_10m"),
            windDirectionDeg = if (!currentJson.isNull("wind_direction_10m")) currentJson.optInt("wind_direction_10m", 0) else 0,
            pressureHpa = if (!currentJson.isNull("pressure_msl")) currentJson.optDouble("pressure_msl", 0.0) else 0.0,
            visibilityKm = visibilityMeters / 1000.0,
            dewPointC = if (!currentJson.isNull("dew_point_2m")) currentJson.optDouble("dew_point_2m", 0.0) else 0.0,
            uvIndex = if (!currentJson.isNull("uv_index")) currentJson.optDouble("uv_index", 0.0) else 0.0,
            weatherCode = currentJson.getInt("weather_code"),
            isDay = currentJson.optInt("is_day", 1) == 1,
            lastUpdated = currentTime
        )

        val hourlyList = mutableListOf<HourlyForecastItem>()
        val hourlyJson = root.optJSONObject("hourly")
        if (hourlyJson != null) {
            val times = hourlyJson.getJSONArray("time")
            val temps = hourlyJson.getJSONArray("temperature_2m")
            val codes = hourlyJson.getJSONArray("weather_code")
            val probs = hourlyJson.optJSONArray("precipitation_probability")
            val winds = hourlyJson.optJSONArray("wind_speed_10m")

            val currentHourPrefix = if (currentTime.length >= 13) currentTime.substring(0, 13) else ""
            var startIndex = 0
            if (currentHourPrefix.isNotEmpty()) {
                for (i in 0 until times.length()) {
                    if (times.getString(i).startsWith(currentHourPrefix)) {
                        startIndex = i
                        break
                    }
                }
            }

            val endIndex = minOf(startIndex + 24, times.length())
            for (i in startIndex until endIndex) {
                val rawTime = times.getString(i)
                val hourLabel = if (rawTime.length >= 16) rawTime.substring(11, 16) else rawTime
                hourlyList.add(
                    HourlyForecastItem(
                        timeLabel = hourLabel,
                        temperatureC = temps.getDouble(i),
                        weatherCode = codes.getInt(i),
                        precipitationProbability = if (probs != null && !probs.isNull(i)) probs.getInt(i) else 0,
                        windSpeedKmh = if (winds != null && !winds.isNull(i)) winds.getDouble(i) else 0.0
                    )
                )
            }
        }

        val dailyList = mutableListOf<DailyForecastItem>()
        val dailyJson = root.optJSONObject("daily")
        if (dailyJson != null) {
            val dates = dailyJson.getJSONArray("time")
            val maxTemps = dailyJson.getJSONArray("temperature_2m_max")
            val minTemps = dailyJson.getJSONArray("temperature_2m_min")
            val codes = dailyJson.getJSONArray("weather_code")
            val probs = dailyJson.optJSONArray("precipitation_probability_max")
            val uvs = dailyJson.optJSONArray("uv_index_max")
            val sunrises = dailyJson.optJSONArray("sunrise")
            val sunsets = dailyJson.optJSONArray("sunset")

            for (i in 0 until dates.length()) {
                val rawDate = dates.getString(i)
                val shortDate = if (rawDate.length >= 10) rawDate.substring(5, 10) else rawDate
                val sunriseRaw = if (sunrises != null && !sunrises.isNull(i)) sunrises.getString(i) else ""
                val sunsetRaw = if (sunsets != null && !sunsets.isNull(i)) sunsets.getString(i) else ""
                dailyList.add(
                    DailyForecastItem(
                        dateLabel = shortDate,
                        minTempC = minTemps.getDouble(i),
                        maxTempC = maxTemps.getDouble(i),
                        weatherCode = codes.getInt(i),
                        precipitationProbability = if (probs != null && !probs.isNull(i)) probs.getInt(i) else 0,
                        uvIndexMax = if (uvs != null && !uvs.isNull(i)) uvs.getDouble(i) else 0.0,
                        sunriseTime = if (sunriseRaw.length >= 16) sunriseRaw.substring(11, 16) else sunriseRaw,
                        sunsetTime = if (sunsetRaw.length >= 16) sunsetRaw.substring(11, 16) else sunsetRaw
                    )
                )
            }
        }

        val airQuality = aqiResponse?.let { parseAirQuality(it) }

        return WeatherForecast(
            current = current,
            airQuality = airQuality,
            hourly = hourlyList,
            daily = dailyList,
            isFromCache = isFromCache
        )
    }

    private fun fetchAirQualityJsonSafe(latitude: Double, longitude: Double): String? {
        return runCatching {
            val url =
                "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$latitude&longitude=$longitude" +
                    "&current=european_aqi,pm2_5,pm10&hourly=european_aqi&forecast_days=1&timezone=auto"
            httpGet(url)
        }.getOrNull()
    }

    private fun parseAirQuality(response: String): AirQualityData? {
        return runCatching {
            val root = JSONObject(response)
            val current = root.optJSONObject("current") ?: return null
            val hourlyAqi = mutableListOf<Double>()
            val hourlyJson = root.optJSONObject("hourly")
            val aqiArr = hourlyJson?.optJSONArray("european_aqi")
            if (aqiArr != null) {
                for (i in 0 until minOf(aqiArr.length(), 24)) {
                    if (!aqiArr.isNull(i)) {
                        hourlyAqi.add(aqiArr.optDouble(i, 0.0))
                    }
                }
            }
            AirQualityData(
                europeanAqi = if (!current.isNull("european_aqi")) current.optInt("european_aqi", 0) else 0,
                pm25 = if (!current.isNull("pm2_5")) current.optDouble("pm2_5", 0.0) else 0.0,
                pm10 = if (!current.isNull("pm10")) current.optDouble("pm10", 0.0) else 0.0,
                hourlyAqi = hourlyAqi
            )
        }.getOrNull()
    }

    private fun httpGet(urlString: String, userAgent: String? = null): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 10000
            if (userAgent != null) {
                setRequestProperty("User-Agent", userAgent)
            }
        }
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            body
        } finally {
            connection.disconnect()
        }
    }
}
