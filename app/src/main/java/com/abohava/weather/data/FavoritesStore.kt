package com.abohava.weather.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class AppPreferences(
    val themeMode: String = THEME_DARK,
    val seasonTheme: String = SEASON_DEFAULT,
    val isPersian: Boolean = true,
    val useFahrenheit: Boolean = false,
    val alertsEnabled: Boolean = false,
    val morningAlertEnabled: Boolean = false,
    val statusBarEnabled: Boolean = false
) {
    companion object {
        const val THEME_AUTO = "auto"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        const val SEASON_DEFAULT = "default"
        const val SEASON_AUTO = "auto"
        const val SEASON_SPRING = "spring"
        const val SEASON_SUMMER = "summer"
        const val SEASON_AUTUMN = "autumn"
        const val SEASON_WINTER = "winter"
    }
}

class FavoritesStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadFavorites(): List<CityLocation> {
        val raw = prefs.getString(KEY_FAVORITES, null) ?: return defaultCities()
        return runCatching {
            val array = JSONArray(raw)
            val list = mutableListOf<CityLocation>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    CityLocation(
                        name = obj.getString("name"),
                        country = obj.optString("country", ""),
                        latitude = obj.getDouble("latitude"),
                        longitude = obj.getDouble("longitude")
                    )
                )
            }
            if (list.isEmpty()) defaultCities() else list
        }.getOrDefault(defaultCities())
    }

    fun saveFavorites(cities: List<CityLocation>) {
        val array = JSONArray()
        cities.forEach { city ->
            val obj = JSONObject()
                .put("name", city.name)
                .put("country", city.country)
                .put("latitude", city.latitude)
                .put("longitude", city.longitude)
            array.put(obj)
        }
        prefs.edit().putString(KEY_FAVORITES, array.toString()).apply()
    }

    fun loadPreferences(): AppPreferences {
        val savedMode = prefs.getString(KEY_THEME_MODE, AppPreferences.THEME_DARK)
            ?: AppPreferences.THEME_DARK
        val savedSeason = prefs.getString(KEY_SEASON_THEME, AppPreferences.SEASON_DEFAULT)
            ?: AppPreferences.SEASON_DEFAULT
        return AppPreferences(
            themeMode = savedMode,
            seasonTheme = savedSeason,
            isPersian = prefs.getBoolean(KEY_PERSIAN, true),
            useFahrenheit = prefs.getBoolean(KEY_FAHRENHEIT, false),
            alertsEnabled = prefs.getBoolean(KEY_ALERTS_ENABLED, false),
            morningAlertEnabled = prefs.getBoolean(KEY_MORNING_ENABLED, false),
            statusBarEnabled = prefs.getBoolean(KEY_STATUS_BAR_ENABLED, false)
        )
    }

    fun saveThemeMode(mode: String) {
        prefs.edit().putString(KEY_THEME_MODE, mode).apply()
    }

    fun saveSeasonTheme(season: String) {
        prefs.edit().putString(KEY_SEASON_THEME, season).apply()
    }

    fun savePersian(isPersian: Boolean) {
        prefs.edit().putBoolean(KEY_PERSIAN, isPersian).apply()
    }

    fun saveUseFahrenheit(useFahrenheit: Boolean) {
        prefs.edit().putBoolean(KEY_FAHRENHEIT, useFahrenheit).apply()
    }

    fun saveAlertsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ALERTS_ENABLED, enabled).apply()
    }

    fun saveMorningAlertEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MORNING_ENABLED, enabled).apply()
    }

    fun saveStatusBarEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_STATUS_BAR_ENABLED, enabled).apply()
    }

    fun saveLastTemp(cityKey: String, tempC: Double) {
        prefs.edit().putString(KEY_LAST_TEMP_PREFIX + cityKey, tempC.toString()).apply()
    }

    fun loadLastTemp(cityKey: String): Double? {
        return prefs.getString(KEY_LAST_TEMP_PREFIX + cityKey, null)?.toDoubleOrNull()
    }

    fun saveCachedWeatherJson(cityKey: String, weatherJson: String, aqiJson: String?) {
        val editor = prefs.edit()
        editor.putString(KEY_CACHE_PREFIX + cityKey, weatherJson)
        if (aqiJson != null) {
            editor.putString(KEY_AQI_CACHE_PREFIX + cityKey, aqiJson)
        }
        editor.apply()
    }

    fun loadCachedWeatherJson(cityKey: String): Pair<String, String?>? {
        val weatherJson = prefs.getString(KEY_CACHE_PREFIX + cityKey, null) ?: return null
        val aqiJson = prefs.getString(KEY_AQI_CACHE_PREFIX + cityKey, null)
        return weatherJson to aqiJson
    }

    private fun defaultCities(): List<CityLocation> = listOf(
        CityLocation(name = "Tehran", country = "Iran", latitude = 35.6892, longitude = 51.3890)
    )

    companion object {
        private const val PREFS_NAME = "abohava_prefs"
        private const val KEY_FAVORITES = "favorite_cities"
        private const val KEY_THEME_MODE = "theme_mode_v2"
        private const val KEY_SEASON_THEME = "season_theme_v2"
        private const val KEY_PERSIAN = "is_persian"
        private const val KEY_FAHRENHEIT = "use_fahrenheit"
        private const val KEY_ALERTS_ENABLED = "alerts_enabled"
        private const val KEY_MORNING_ENABLED = "morning_alert_enabled"
        private const val KEY_STATUS_BAR_ENABLED = "status_bar_enabled"
        private const val KEY_LAST_TEMP_PREFIX = "last_temp_"
        private const val KEY_CACHE_PREFIX = "cache_weather_"
        private const val KEY_AQI_CACHE_PREFIX = "cache_aqi_"
    }
}
