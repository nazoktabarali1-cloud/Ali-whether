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

data class SyncSettings(
    val serverUrl: String = DEFAULT_SERVER_URL,
    val userId: String = DEFAULT_USER_ID,
    val apiKey: String = "",
    val lastSyncAt: Long = 0L,
    val dataUpdatedAt: Long = 0L
) {
    companion object {
        const val DEFAULT_SERVER_URL = "https://ali-office.onrender.com"
        const val DEFAULT_USER_ID = "ali"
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

    fun saveFavorites(cities: List<CityLocation>, updateTimestamp: Boolean = true) {
        val array = JSONArray()
        cities.forEach { city ->
            val obj = JSONObject()
                .put("name", city.name)
                .put("country", city.country)
                .put("latitude", city.latitude)
                .put("longitude", city.longitude)
            array.put(obj)
        }
        val editor = prefs.edit().putString(KEY_FAVORITES, array.toString())
        if (updateTimestamp) {
            editor.putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
        }
        editor.apply()
    }

    fun loadWidgetCityKey(): String {
        return prefs.getString(KEY_WIDGET_CITY_KEY, "") ?: ""
    }

    fun saveWidgetCityKey(cityKey: String) {
        prefs.edit().putString(KEY_WIDGET_CITY_KEY, cityKey).apply()
    }

    fun resolveWidgetCity(): CityLocation? {
        val favorites = loadFavorites()
        val key = loadWidgetCityKey()
        if (key.isNotBlank()) {
            favorites.firstOrNull { it.key == key }?.let { return it }
        }
        return favorites.firstOrNull()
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

    fun saveAllPreferences(appPrefs: AppPreferences, updateTimestamp: Boolean = true) {
        val editor = prefs.edit()
            .putString(KEY_THEME_MODE, appPrefs.themeMode)
            .putString(KEY_SEASON_THEME, appPrefs.seasonTheme)
            .putBoolean(KEY_PERSIAN, appPrefs.isPersian)
            .putBoolean(KEY_FAHRENHEIT, appPrefs.useFahrenheit)
            .putBoolean(KEY_ALERTS_ENABLED, appPrefs.alertsEnabled)
            .putBoolean(KEY_MORNING_ENABLED, appPrefs.morningAlertEnabled)
            .putBoolean(KEY_STATUS_BAR_ENABLED, appPrefs.statusBarEnabled)
        if (updateTimestamp) {
            editor.putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
        }
        editor.apply()
    }

    fun saveThemeMode(mode: String) {
        prefs.edit()
            .putString(KEY_THEME_MODE, mode)
            .putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun saveSeasonTheme(season: String) {
        prefs.edit()
            .putString(KEY_SEASON_THEME, season)
            .putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun savePersian(isPersian: Boolean) {
        prefs.edit()
            .putBoolean(KEY_PERSIAN, isPersian)
            .putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun saveUseFahrenheit(useFahrenheit: Boolean) {
        prefs.edit()
            .putBoolean(KEY_FAHRENHEIT, useFahrenheit)
            .putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun saveAlertsEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_ALERTS_ENABLED, enabled)
            .putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun saveMorningAlertEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_MORNING_ENABLED, enabled)
            .putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun saveStatusBarEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_STATUS_BAR_ENABLED, enabled)
            .putLong(KEY_DATA_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun loadSyncSettings(): SyncSettings {
        val url = prefs.getString(KEY_SYNC_SERVER_URL, SyncSettings.DEFAULT_SERVER_URL)
            ?.trim()
            .takeIf { !it.isNullOrEmpty() }
            ?: SyncSettings.DEFAULT_SERVER_URL
        val user = prefs.getString(KEY_SYNC_USER_ID, SyncSettings.DEFAULT_USER_ID)
            ?.trim()
            .takeIf { !it.isNullOrEmpty() }
            ?: SyncSettings.DEFAULT_USER_ID
        return SyncSettings(
            serverUrl = url,
            userId = user,
            apiKey = prefs.getString(KEY_SYNC_API_KEY, "") ?: "",
            lastSyncAt = prefs.getLong(KEY_SYNC_LAST_AT, 0L),
            dataUpdatedAt = prefs.getLong(KEY_DATA_UPDATED_AT, 0L)
        )
    }

    fun saveSyncSettings(serverUrl: String, userId: String, apiKey: String) {
        val cleanUrl = serverUrl.trim().trimEnd('/').ifEmpty { SyncSettings.DEFAULT_SERVER_URL }
        val cleanUser = userId.trim().ifEmpty { SyncSettings.DEFAULT_USER_ID }
        prefs.edit()
            .putString(KEY_SYNC_SERVER_URL, cleanUrl)
            .putString(KEY_SYNC_USER_ID, cleanUser)
            .putString(KEY_SYNC_API_KEY, apiKey.trim())
            .apply()
    }

    fun saveSyncTimestamps(lastSyncAt: Long, dataUpdatedAt: Long) {
        prefs.edit()
            .putLong(KEY_SYNC_LAST_AT, lastSyncAt)
            .putLong(KEY_DATA_UPDATED_AT, dataUpdatedAt)
            .apply()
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

    fun saveCachedHistoryJson(cityKey: String, historyJson: String) {
        prefs.edit().putString(KEY_HISTORY_CACHE_PREFIX + cityKey, historyJson).apply()
    }

    fun loadCachedHistoryJson(cityKey: String): String? {
        return prefs.getString(KEY_HISTORY_CACHE_PREFIX + cityKey, null)
    }

    private fun defaultCities(): List<CityLocation> = listOf(
        CityLocation(name = "Tehran", country = "Iran", latitude = 35.6892, longitude = 51.3890)
    )

    companion object {
        private const val PREFS_NAME = "abohava_prefs"
        private const val KEY_FAVORITES = "favorite_cities"
        private const val KEY_WIDGET_CITY_KEY = "widget_city_key"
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
        private const val KEY_HISTORY_CACHE_PREFIX = "cache_history_"
        private const val KEY_SYNC_SERVER_URL = "sync_server_url"
        private const val KEY_SYNC_USER_ID = "sync_user_id"
        private const val KEY_SYNC_API_KEY = "sync_api_key"
        private const val KEY_SYNC_LAST_AT = "sync_last_at"
        private const val KEY_DATA_UPDATED_AT = "data_updated_at"
    }
}
