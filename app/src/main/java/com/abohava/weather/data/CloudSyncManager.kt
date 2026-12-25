package com.abohava.weather.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CloudSyncResult(
    val syncedCitiesCount: Int,
    val appliedRemoteData: Boolean,
    val updatedAt: Long,
    val favorites: List<CityLocation>,
    val preferences: AppPreferences
)

class CloudSyncManager(private val store: FavoritesStore) {

    suspend fun push(
        serverUrl: String,
        userId: String,
        apiKey: String
    ): Result<CloudSyncResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = serverUrl.trim().trimEnd('/').ifEmpty { SyncSettings.DEFAULT_SERVER_URL }
            val cleanUser = userId.trim().ifEmpty { SyncSettings.DEFAULT_USER_ID }
            val cleanKey = apiKey.trim()
            store.saveSyncSettings(cleanUrl, cleanUser, cleanKey)

            val favorites = store.loadFavorites()
            val prefs = store.loadPreferences()
            val now = System.currentTimeMillis()

            val dataArray = JSONArray()
            favorites.forEach { city ->
                dataArray.put(
                    JSONObject()
                        .put("type", TYPE_CITY)
                        .put("name", city.name)
                        .put("country", city.country)
                        .put("latitude", city.latitude)
                        .put("longitude", city.longitude)
                )
            }
            dataArray.put(
                JSONObject()
                    .put("type", TYPE_SETTINGS)
                    .put("themeMode", prefs.themeMode)
                    .put("seasonTheme", prefs.seasonTheme)
                    .put("isPersian", prefs.isPersian)
                    .put("useFahrenheit", prefs.useFahrenheit)
                    .put("alertsEnabled", prefs.alertsEnabled)
                    .put("morningAlertEnabled", prefs.morningAlertEnabled)
                    .put("statusBarEnabled", prefs.statusBarEnabled)
                    .put("updatedAt", now)
            )

            val payload = JSONObject()
                .put("app", APP_NAME)
                .put("userId", cleanUser)
                .put("updatedAt", now)
                .put("data", dataArray)

            val endpoint = buildEndpoint(cleanUrl, cleanUser)
            executeRequest(
                urlString = endpoint,
                method = "POST",
                userId = cleanUser,
                apiKey = cleanKey,
                body = payload.toString()
            )

            store.saveSyncTimestamps(lastSyncAt = now, dataUpdatedAt = now)

            CloudSyncResult(
                syncedCitiesCount = favorites.size,
                appliedRemoteData = false,
                updatedAt = now,
                favorites = favorites,
                preferences = prefs
            )
        }
    }

    suspend fun pull(
        serverUrl: String,
        userId: String,
        apiKey: String
    ): Result<CloudSyncResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = serverUrl.trim().trimEnd('/').ifEmpty { SyncSettings.DEFAULT_SERVER_URL }
            val cleanUser = userId.trim().ifEmpty { SyncSettings.DEFAULT_USER_ID }
            val cleanKey = apiKey.trim()
            store.saveSyncSettings(cleanUrl, cleanUser, cleanKey)

            val endpoint = buildEndpoint(cleanUrl, cleanUser)
            val responseText = executeRequest(
                urlString = endpoint,
                method = "GET",
                userId = cleanUser,
                apiKey = cleanKey,
                body = null
            )

            val root = JSONObject(responseText)
            val remoteUpdatedAt = root.optLong("updatedAt", 0L)
            val dataArray = root.optJSONArray(APP_NAME) ?: root.optJSONArray("data") ?: JSONArray()

            val localFavorites = store.loadFavorites()
            val localPrefs = store.loadPreferences()
            val localUpdatedAt = store.loadSyncSettings().dataUpdatedAt

            val remoteCities = mutableListOf<CityLocation>()
            var remotePrefs: AppPreferences? = null

            for (i in 0 until dataArray.length()) {
                val item = dataArray.optJSONObject(i) ?: continue
                when (item.optString("type", "")) {
                    TYPE_SETTINGS -> {
                        remotePrefs = AppPreferences(
                            themeMode = item.optString("themeMode", localPrefs.themeMode),
                            seasonTheme = item.optString("seasonTheme", localPrefs.seasonTheme),
                            isPersian = item.optBoolean("isPersian", localPrefs.isPersian),
                            useFahrenheit = item.optBoolean("useFahrenheit", localPrefs.useFahrenheit),
                            alertsEnabled = item.optBoolean("alertsEnabled", localPrefs.alertsEnabled),
                            morningAlertEnabled = item.optBoolean("morningAlertEnabled", localPrefs.morningAlertEnabled),
                            statusBarEnabled = item.optBoolean("statusBarEnabled", localPrefs.statusBarEnabled)
                        )
                    }
                    else -> {
                        val name = item.optString("name", "").trim()
                        if (name.isNotEmpty() && item.has("latitude") && item.has("longitude")) {
                            remoteCities.add(
                                CityLocation(
                                    name = name,
                                    country = item.optString("country", ""),
                                    latitude = item.optDouble("latitude"),
                                    longitude = item.optDouble("longitude")
                                )
                            )
                        }
                    }
                }
            }

            val shouldPreferRemote = remoteUpdatedAt == 0L || remoteUpdatedAt >= localUpdatedAt
            val now = System.currentTimeMillis()

            val finalFavorites = if (shouldPreferRemote && remoteCities.isNotEmpty()) {
                remoteCities
            } else if (remoteCities.isNotEmpty()) {
                mergeCities(localFavorites, remoteCities)
            } else {
                localFavorites
            }

            val finalPrefs = if (shouldPreferRemote && remotePrefs != null) {
                remotePrefs
            } else {
                localPrefs
            }

            val appliedRemote = (shouldPreferRemote && (remoteCities.isNotEmpty() || remotePrefs != null)) ||
                finalFavorites.size != localFavorites.size

            if (appliedRemote) {
                store.saveFavorites(finalFavorites, updateTimestamp = false)
                store.saveAllPreferences(finalPrefs, updateTimestamp = false)
            }

            val effectiveUpdatedAt = maxOf(remoteUpdatedAt, localUpdatedAt, now)
            store.saveSyncTimestamps(
                lastSyncAt = now,
                dataUpdatedAt = if (remoteUpdatedAt > localUpdatedAt) remoteUpdatedAt else localUpdatedAt
            )

            CloudSyncResult(
                syncedCitiesCount = finalFavorites.size,
                appliedRemoteData = appliedRemote,
                updatedAt = effectiveUpdatedAt,
                favorites = finalFavorites,
                preferences = finalPrefs
            )
        }
    }

    private fun mergeCities(
        local: List<CityLocation>,
        remote: List<CityLocation>
    ): List<CityLocation> {
        val merged = linkedMapOf<String, CityLocation>()
        local.forEach { merged[it.key] = it }
        remote.forEach { merged.putIfAbsent(it.key, it) }
        return merged.values.toList()
    }

    private fun buildEndpoint(baseUrl: String, userId: String): String {
        val encodedUser = URLEncoder.encode(userId, "UTF-8")
        return "$baseUrl/api/v1/$APP_NAME?userId=$encodedUser"
    }

    private fun executeRequest(
        urlString: String,
        method: String,
        userId: String,
        apiKey: String,
        body: String?
    ): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 20000
            readTimeout = 25000
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("X-App-Name", "ali-$APP_NAME")
            setRequestProperty("X-User-Id", userId)
            if (apiKey.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer $apiKey")
            }
            if (body != null) {
                doOutput = true
            }
        }

        return try {
            if (body != null) {
                connection.outputStream.use { out ->
                    out.write(body.toByteArray(Charsets.UTF_8))
                }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val detail = response.take(160).ifBlank { "HTTP $code" }
                throw IllegalStateException("HTTP $code: $detail")
            }
            response
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val APP_NAME = "weather"
        private const val TYPE_CITY = "city"
        private const val TYPE_SETTINGS = "settings"
    }
}
