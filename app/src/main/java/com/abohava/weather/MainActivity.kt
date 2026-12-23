package com.abohava.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.abohava.weather.data.AirQualityData
import com.abohava.weather.data.AppPreferences
import com.abohava.weather.data.CityLocation
import com.abohava.weather.data.CurrentWeather
import com.abohava.weather.data.DailyForecastItem
import com.abohava.weather.data.FavoritesStore
import com.abohava.weather.data.HistoricalDayItem
import com.abohava.weather.data.HourlyForecastItem
import com.abohava.weather.data.WeatherForecast
import com.abohava.weather.data.WeatherRepository
import com.abohava.weather.ui.components.GlassButton
import com.abohava.weather.ui.components.GlassIconButton
import com.abohava.weather.ui.components.GlassSurface
import com.abohava.weather.ui.components.InsightsDashboardSection
import com.abohava.weather.ui.components.MultiCityComparisonChartCard
import com.abohava.weather.ui.components.RadarMapSection
import com.abohava.weather.ui.components.SmartWeatherChecklistCard
import com.abohava.weather.ui.components.SunPathArcCard
import com.abohava.weather.ui.components.ThermalComfortCard
import com.abohava.weather.ui.components.WeatherChartsSection
import com.abohava.weather.ui.components.WeatherEffectOverlay
import com.abohava.weather.ui.components.WindCompassCard
import com.abohava.weather.ui.theme.AbOHavaTheme
import com.abohava.weather.widget.WidgetUpdater
import com.abohava.weather.worker.MorningSummaryWorker
import com.abohava.weather.worker.StatusBarNotifier
import com.abohava.weather.worker.WeatherAlertWorker
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialTab = intent?.getStringExtra("open_tab") ?: "home"
        setContent {
            val context = LocalContext.current
            val store = remember(context) { FavoritesStore(context) }
            val savedPrefs = remember(store) { store.loadPreferences() }

            var themeMode by rememberSaveable { mutableStateOf(savedPrefs.themeMode) }
            var seasonTheme by rememberSaveable { mutableStateOf(savedPrefs.seasonTheme) }
            var isPersian by rememberSaveable { mutableStateOf(savedPrefs.isPersian) }
            var useFahrenheit by rememberSaveable { mutableStateOf(savedPrefs.useFahrenheit) }

            val systemDark = isSystemInDarkTheme()
            val isDark = when (themeMode) {
                AppPreferences.THEME_DARK -> true
                AppPreferences.THEME_LIGHT -> false
                else -> systemDark
            }

            val layoutDirection = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr

            AbOHavaTheme(darkTheme = isDark, seasonTheme = seasonTheme) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        WeatherScreen(
                            favoritesStore = store,
                            initialTab = initialTab,
                            isPersian = isPersian,
                            themeMode = themeMode,
                            seasonTheme = seasonTheme,
                            useFahrenheit = useFahrenheit,
                            onToggleLanguage = {
                                val next = !isPersian
                                isPersian = next
                                store.savePersian(next)
                            },
                            onCycleTheme = {
                                val next = when (themeMode) {
                                    AppPreferences.THEME_DARK -> AppPreferences.THEME_LIGHT
                                    AppPreferences.THEME_LIGHT -> AppPreferences.THEME_AUTO
                                    else -> AppPreferences.THEME_DARK
                                }
                                themeMode = next
                                store.saveThemeMode(next)
                            },
                            onCycleSeason = {
                                val next = when (seasonTheme) {
                                    AppPreferences.SEASON_DEFAULT -> AppPreferences.SEASON_SPRING
                                    AppPreferences.SEASON_SPRING -> AppPreferences.SEASON_SUMMER
                                    AppPreferences.SEASON_SUMMER -> AppPreferences.SEASON_AUTUMN
                                    AppPreferences.SEASON_AUTUMN -> AppPreferences.SEASON_WINTER
                                    AppPreferences.SEASON_WINTER -> AppPreferences.SEASON_AUTO
                                    else -> AppPreferences.SEASON_DEFAULT
                                }
                                seasonTheme = next
                                store.saveSeasonTheme(next)
                            },
                            onToggleUnit = {
                                val next = !useFahrenheit
                                useFahrenheit = next
                                store.saveUseFahrenheit(next)
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherScreen(
    favoritesStore: FavoritesStore,
    initialTab: String,
    isPersian: Boolean,
    themeMode: String,
    seasonTheme: String,
    useFahrenheit: Boolean,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onCycleSeason: () -> Unit,
    onToggleUnit: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { WeatherRepository() }
    val savedPrefs = remember(favoritesStore) { favoritesStore.loadPreferences() }
    val scope = rememberCoroutineScope()

    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    var query by rememberSaveable { mutableStateOf("") }
    var favorites: List<CityLocation> by remember { mutableStateOf(favoritesStore.loadFavorites()) }
    var currentCity by remember {
        mutableStateOf(
            favorites.firstOrNull()
                ?: CityLocation(name = "Tehran", country = "Iran", latitude = 35.6892, longitude = 51.3890)
        )
    }
    var forecast: WeatherForecast? by remember { mutableStateOf(null) }
    var historyItems: List<HistoricalDayItem> by remember { mutableStateOf(emptyList()) }
    var isLoadingHistory by remember { mutableStateOf(false) }
    var multiCityMap: Map<String, WeatherForecast> by remember { mutableStateOf(emptyMap()) }
    var isLoading by remember { mutableStateOf(false) }
    var isLoadingMulti by remember { mutableStateOf(false) }
    var alertsEnabled by rememberSaveable { mutableStateOf(savedPrefs.alertsEnabled) }
    var morningEnabled by rememberSaveable { mutableStateOf(savedPrefs.morningAlertEnabled) }
    var statusBarEnabled by rememberSaveable { mutableStateOf(savedPrefs.statusBarEnabled) }
    var errorMessage: String? by remember { mutableStateOf(null) }

    val isCurrentFavorite = favorites.any { it.key == currentCity.key }

    fun toggleFavorite(city: CityLocation) {
        val updated = if (favorites.any { it.key == city.key }) {
            favorites.filterNot { it.key == city.key }
        } else {
            favorites + city
        }
        favorites = updated
        favoritesStore.saveFavorites(updated)
    }

    fun removeFavorite(city: CityLocation) {
        val updated = favorites.filterNot { it.key == city.key }
        favorites = updated
        favoritesStore.saveFavorites(updated)
        multiCityMap = multiCityMap - city.key
    }

    fun updateStatusBarIfEnabled(data: WeatherForecast) {
        if (!statusBarEnabled) return
        val desc = weatherCodeLabel(data.current.weatherCode, isPersian)
        val tempText = formatTemperature(data.current.temperatureC, useFahrenheit)
        val details = if (isPersian) {
            "رطوبت: ${data.current.humidityPercent}% | باد: ${data.current.windSpeedKmh.roundToInt()} km/h"
        } else {
            "Humidity: ${data.current.humidityPercent}% | Wind: ${data.current.windSpeedKmh.roundToInt()} km/h"
        }
        StatusBarNotifier.showOrUpdate(
            context = context,
            title = "${data.current.cityName}: $tempText — $desc",
            content = details
        )
    }

    fun loadHistoryFor(city: CityLocation) {
        scope.launch {
            isLoadingHistory = true
            repository.fetchHistoricalLast7Days(city)
                .onSuccess { historyItems = it }
            isLoadingHistory = false
        }
    }

    fun loadWeather(city: CityLocation) {
        scope.launch {
            isLoading = true
            errorMessage = null
            repository.fetchWeatherForecast(city, favoritesStore)
                .onSuccess { data ->
                    forecast = data
                    favoritesStore.saveLastTemp(city.key, data.current.temperatureC)
                    val desc = weatherCodeLabel(data.current.weatherCode, isPersian)
                    val details = if (isPersian) {
                        "رطوبت: ${data.current.humidityPercent}% | باد: ${data.current.windSpeedKmh.roundToInt()} km/h"
                    } else {
                        "Humidity: ${data.current.humidityPercent}% | Wind: ${data.current.windSpeedKmh.roundToInt()} km/h"
                    }
                    WidgetUpdater.saveAndRefresh(
                        context = context,
                        cityName = data.current.cityName,
                        temperatureText = formatTemperature(data.current.temperatureC, useFahrenheit),
                        description = desc,
                        details = details,
                        updated = data.current.lastUpdated
                    )
                    updateStatusBarIfEnabled(data)
                    loadHistoryFor(city)
                }
                .onFailure {
                    errorMessage = if (isPersian) {
                        "دریافت اطلاعات آب‌وهوا ناموفق بود. اتصال اینترنت را بررسی کنید."
                    } else {
                        "Failed to load weather data. Please check your internet connection."
                    }
                }
            isLoading = false
        }
    }

    fun loadMultiCityWeather() {
        scope.launch {
            isLoadingMulti = true
            val resultMap = mutableMapOf<String, WeatherForecast>()
            favorites.forEach { city ->
                repository.fetchWeatherForecast(city, favoritesStore).onSuccess {
                    resultMap[city.key] = it
                }
            }
            multiCityMap = resultMap
            isLoadingMulti = false
        }
    }

    fun applyGpsLocation(location: Location) {
        scope.launch {
            isLoading = true
            errorMessage = null
            val lang = if (isPersian) "fa" else "en"
            val resolvedCity = repository.reverseGeocode(
                context = context,
                latitude = location.latitude,
                longitude = location.longitude,
                language = lang
            )
            currentCity = resolvedCity
            selectedTab = "home"
            loadWeather(resolvedCity)
        }
    }

    fun useDeviceLocation() {
        isLoading = true
        errorMessage = null
        requestFreshOrLastLocation(
            context = context,
            onResult = { location ->
                if (location != null) {
                    applyGpsLocation(location)
                } else {
                    isLoading = false
                    errorMessage = if (isPersian) {
                        "موقعیت مکانی دریافت نشد. مطمئن شوید GPS گوشی روشن است."
                    } else {
                        "Could not get device location. Please ensure GPS is turned on."
                    }
                }
            }
        )
    }

    var pendingNotificationAction: String? by remember { mutableStateOf(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            when (pendingNotificationAction) {
                "alerts" -> {
                    alertsEnabled = true
                    favoritesStore.saveAlertsEnabled(true)
                    WeatherAlertWorker.schedule(context)
                }
                "morning" -> {
                    morningEnabled = true
                    favoritesStore.saveMorningAlertEnabled(true)
                    MorningSummaryWorker.scheduleDaily7Am(context)
                }
                "statusbar" -> {
                    statusBarEnabled = true
                    favoritesStore.saveStatusBarEnabled(true)
                    forecast?.let { updateStatusBarIfEnabled(it) }
                }
            }
        }
        pendingNotificationAction = null
    }

    fun ensureNotificationPermissionAndRun(actionKey: String, onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onGranted()
            } else {
                pendingNotificationAction = actionKey
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onGranted()
        }
    }

    fun toggleBackgroundAlerts() {
        if (alertsEnabled) {
            alertsEnabled = false
            favoritesStore.saveAlertsEnabled(false)
            WeatherAlertWorker.cancel(context)
        } else {
            ensureNotificationPermissionAndRun("alerts") {
                alertsEnabled = true
                favoritesStore.saveAlertsEnabled(true)
                WeatherAlertWorker.schedule(context)
            }
        }
    }

    fun toggleMorningSummary() {
        if (morningEnabled) {
            morningEnabled = false
            favoritesStore.saveMorningAlertEnabled(false)
            MorningSummaryWorker.cancel(context)
        } else {
            ensureNotificationPermissionAndRun("morning") {
                morningEnabled = true
                favoritesStore.saveMorningAlertEnabled(true)
                MorningSummaryWorker.scheduleDaily7Am(context)
            }
        }
    }

    fun toggleStatusBarTemp() {
        if (statusBarEnabled) {
            statusBarEnabled = false
            favoritesStore.saveStatusBarEnabled(false)
            StatusBarNotifier.cancel(context)
        } else {
            ensureNotificationPermissionAndRun("statusbar") {
                statusBarEnabled = true
                favoritesStore.saveStatusBarEnabled(true)
                forecast?.let { updateStatusBarIfEnabled(it) }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            useDeviceLocation()
        } else {
            errorMessage = if (isPersian) {
                "مجوز دسترسی به موقعیت مکانی رد شد."
            } else {
                "Location permission was denied."
            }
        }
    }

    fun requestGpsLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            useDeviceLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    fun searchAndLoad() {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        scope.launch {
            isLoading = true
            errorMessage = null
            val lang = if (isPersian) "fa" else "en"
            repository.searchCity(trimmed, lang)
                .onSuccess { city ->
                    currentCity = city
                    selectedTab = "home"
                    loadWeather(city)
                }
                .onFailure {
                    isLoading = false
                    errorMessage = if (isPersian) {
                        "مکان مورد نظر پیدا نشد."
                    } else {
                        "Location not found."
                    }
                }
        }
    }

    fun shareWeatherReport(data: WeatherForecast) {
        val current = data.current
        val temp = formatTemperature(current.temperatureC, useFahrenheit)
        val feels = formatTemperature(current.feelsLikeC, useFahrenheit)
        val desc = weatherCodeLabel(current.weatherCode, isPersian)
        val text = if (isPersian) {
            "ali whether - ${current.cityName}\n" +
                "وضعیت: $desc\n" +
                "دما: $temp (احساس واقعی: $feels)\n" +
                "رطوبت: ${current.humidityPercent}%\n" +
                "باد: ${current.windSpeedKmh.roundToInt()} km/h (${windDirectionLabel(current.windDirectionDeg)})\n" +
                "فشار: ${current.pressureHpa.roundToInt()} hPa\n" +
                "شاخص UV: ${String.format("%.1f", current.uvIndex)}"
        } else {
            "ali whether - ${current.cityName}\n" +
                "Condition: $desc\n" +
                "Temperature: $temp (Feels like: $feels)\n" +
                "Humidity: ${current.humidityPercent}%\n" +
                "Wind: ${current.windSpeedKmh.roundToInt()} km/h (${windDirectionLabel(current.windDirectionDeg)})\n" +
                "Pressure: ${current.pressureHpa.roundToInt()} hPa\n" +
                "UV Index: ${String.format("%.1f", current.uvIndex)}"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, if (isPersian) "اشتراک‌گذاری" else "Share"))
    }

    fun exportCsvReport(data: WeatherForecast) {
        val sb = StringBuilder()
        sb.appendLine("type,time_or_date,temp_c,min_c,max_c,precip_prob,wind_kmh,weather_code")
        sb.appendLine(
            "current,${data.current.lastUpdated},${data.current.temperatureC},,,0,${data.current.windSpeedKmh},${data.current.weatherCode}"
        )
        data.hourly.forEach {
            sb.appendLine("hourly,${it.timeLabel},${it.temperatureC},,,${it.precipitationProbability},${it.windSpeedKmh},${it.weatherCode}")
        }
        data.daily.forEach {
            sb.appendLine("daily,${it.dateLabel},,${it.minTempC},${it.maxTempC},${it.precipitationProbability},,${it.weatherCode}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "ali_whether_${data.current.cityName}.csv")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        context.startActivity(Intent.createChooser(intent, if (isPersian) "خروجی CSV" else "Export CSV"))
    }

    fun exportJsonReport(data: WeatherForecast) {
        val root = JSONObject()
            .put("app", "ali whether")
            .put("city", data.current.cityName)
            .put("country", data.current.country)
            .put("updated", data.current.lastUpdated)
            .put(
                "current",
                JSONObject()
                    .put("temp_c", data.current.temperatureC)
                    .put("feels_like_c", data.current.feelsLikeC)
                    .put("humidity", data.current.humidityPercent)
                    .put("wind_kmh", data.current.windSpeedKmh)
                    .put("wind_dir_deg", data.current.windDirectionDeg)
                    .put("pressure_hpa", data.current.pressureHpa)
                    .put("visibility_km", data.current.visibilityKm)
                    .put("dew_point_c", data.current.dewPointC)
                    .put("uv_index", data.current.uvIndex)
                    .put("weather_code", data.current.weatherCode)
            )
        val dailyArr = JSONArray()
        data.daily.forEach {
            dailyArr.put(
                JSONObject()
                    .put("date", it.dateLabel)
                    .put("min_c", it.minTempC)
                    .put("max_c", it.maxTempC)
                    .put("precip_prob", it.precipitationProbability)
                    .put("uv_max", it.uvIndexMax)
            )
        }
        root.put("daily", dailyArr)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "ali_whether_${data.current.cityName}.json")
            putExtra(Intent.EXTRA_TEXT, root.toString(2))
        }
        context.startActivity(Intent.createChooser(intent, if (isPersian) "خروجی JSON" else "Export JSON"))
    }

    LaunchedEffect(Unit) {
        loadWeather(currentCity)
    }

    LaunchedEffect(selectedTab, favorites) {
        if (selectedTab == "cities") {
            loadMultiCityWeather()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "ali whether",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        )
                    }
                },
                actions = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        GlassButton(
                            onClick = onToggleUnit,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = if (useFahrenheit) "°F" else "°C",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        GlassIconButton(onClick = { requestGpsLocation() }, size = 34.dp) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                        GlassIconButton(onClick = onToggleLanguage, size = 34.dp) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                        GlassIconButton(onClick = onCycleTheme, size = 34.dp) {
                            Icon(
                                imageVector = when (themeMode) {
                                    AppPreferences.THEME_DARK -> Icons.Rounded.DarkMode
                                    AppPreferences.THEME_LIGHT -> Icons.Rounded.LightMode
                                    else -> Icons.Rounded.BrightnessAuto
                                },
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        GlassIconButton(
                            onClick = { loadWeather(currentCity) },
                            enabled = !isLoading,
                            size = 34.dp
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF060608),
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == "home",
                    onClick = { selectedTab = "home" },
                    icon = { Icon(Icons.Rounded.WbSunny, contentDescription = null) },
                    label = { Text(if (isPersian) "آب و هوا" else "Weather") }
                )
                NavigationBarItem(
                    selected = selectedTab == "insights",
                    onClick = { selectedTab = "insights" },
                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                    label = { Text(if (isPersian) "تحلیل" else "Insights") }
                )
                NavigationBarItem(
                    selected = selectedTab == "radar",
                    onClick = { selectedTab = "radar" },
                    icon = { Icon(Icons.Rounded.Map, contentDescription = null) },
                    label = { Text(if (isPersian) "رادار" else "Radar") }
                )
                NavigationBarItem(
                    selected = selectedTab == "cities",
                    onClick = { selectedTab = "cities" },
                    icon = { Icon(Icons.Rounded.LocationCity, contentDescription = null) },
                    label = { Text(if (isPersian) "شهرها" else "Cities") }
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    "insights" -> {
                        InsightsDashboardSection(
                            forecast = forecast,
                            historyItems = historyItems,
                            useFahrenheit = useFahrenheit,
                            isPersian = isPersian
                        )
                    }

                    "radar" -> {
                        RadarMapSection(
                            latitude = currentCity.latitude,
                            longitude = currentCity.longitude,
                            isPersian = isPersian
                        )
                    }

                    "cities" -> {
                        MultiCitySection(
                            favorites = favorites,
                            dataMap = multiCityMap,
                            isLoading = isLoadingMulti,
                            isPersian = isPersian,
                            useFahrenheit = useFahrenheit,
                            onSelectCity = { city ->
                                currentCity = city
                                selectedTab = "home"
                                loadWeather(city)
                            },
                            onRemoveCity = { city -> removeFavorite(city) },
                            onRefreshAll = { loadMultiCityWeather() }
                        )
                    }

                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                                ),
                                placeholder = {
                                    Text(if (isPersian) "نام شهر، محله یا خیابان..." else "City, neighborhood, or street...")
                                },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { searchAndLoad() })
                            )
                            GlassButton(
                                onClick = { searchAndLoad() },
                                enabled = !isLoading && query.isNotBlank(),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = if (isPersian) "جستجو" else "Search"
                                )
                            }
                        }

                        if (favorites.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp)
                            ) {
                                items(favorites, key = { it.key }) { city ->
                                    val isSelected = city.key == currentCity.key
                                    GlassButton(
                                        onClick = {
                                            currentCity = city
                                            loadWeather(city)
                                        },
                                        shape = RoundedCornerShape(50),
                                        accentColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = city.name,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            item {
                                GlassButton(
                                    onClick = { toggleBackgroundAlerts() },
                                    shape = RoundedCornerShape(50),
                                    accentColor = if (alertsEnabled) MaterialTheme.colorScheme.primary else Color.White,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        if (alertsEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isPersian) "هشدارها" else "Alerts", fontSize = 12.sp)
                                }
                            }
                            item {
                                GlassButton(
                                    onClick = { toggleMorningSummary() },
                                    shape = RoundedCornerShape(50),
                                    accentColor = if (morningEnabled) MaterialTheme.colorScheme.primary else Color.White,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isPersian) "اعلان صبح" else "7 AM", fontSize = 12.sp)
                                }
                            }
                            item {
                                GlassButton(
                                    onClick = { toggleStatusBarTemp() },
                                    shape = RoundedCornerShape(50),
                                    accentColor = if (statusBarEnabled) MaterialTheme.colorScheme.primary else Color.White,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isPersian) "نوار وضعیت" else "Status Bar", fontSize = 12.sp)
                                }
                            }
                            item {
                                GlassButton(
                                    onClick = onCycleSeason,
                                    shape = RoundedCornerShape(50),
                                    accentColor = if (seasonTheme != AppPreferences.SEASON_DEFAULT) MaterialTheme.colorScheme.primary else Color.White,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(seasonLabel(seasonTheme, isPersian), fontSize = 12.sp)
                                }
                            }
                        }

                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else if (errorMessage != null) {
                            GlassSurface(
                                modifier = Modifier.fillMaxWidth(),
                                accentGlow = MaterialTheme.colorScheme.error
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = errorMessage.orEmpty(),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    GlassButton(
                                        onClick = { loadWeather(currentCity) },
                                        accentColor = MaterialTheme.colorScheme.error
                                    ) {
                                        Text(if (isPersian) "تلاش مجدد" else "Retry")
                                    }
                                }
                            }
                        } else {
                            forecast?.let { data ->
                                if (data.isFromCache) {
                                    OfflineBanner(isPersian = isPersian)
                                }

                                if (isWideScreen) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            CurrentWeatherCard(
                                                data = data.current,
                                                today = data.daily.firstOrNull(),
                                                isPersian = isPersian,
                                                useFahrenheit = useFahrenheit,
                                                isFavorite = isCurrentFavorite,
                                                onToggleFavorite = { toggleFavorite(currentCity) }
                                            )
                                            ExportActionsRow(
                                                isPersian = isPersian,
                                                onShare = { shareWeatherReport(data) },
                                                onCsv = { exportCsvReport(data) },
                                                onJson = { exportJsonReport(data) }
                                            )
                                            val alerts = buildWeatherAlerts(data, isPersian)
                                            if (alerts.isNotEmpty()) {
                                                AlertsCard(alerts = alerts, isPersian = isPersian)
                                            }
                                            WeatherMetricsGrid(
                                                data = data.current,
                                                isPersian = isPersian,
                                                useFahrenheit = useFahrenheit
                                            )
                                            ThermalComfortCard(
                                                data = data.current,
                                                useFahrenheit = useFahrenheit,
                                                isPersian = isPersian
                                            )
                                            WindCompassCard(
                                                windSpeedKmh = data.current.windSpeedKmh,
                                                windDirectionDeg = data.current.windDirectionDeg,
                                                isPersian = isPersian
                                            )
                                            SunPathArcCard(
                                                today = data.daily.firstOrNull(),
                                                isPersian = isPersian
                                            )
                                            AstronomyCard(today = data.daily.firstOrNull(), isPersian = isPersian)
                                            AirQualityAndUvCard(
                                                uvIndex = data.current.uvIndex,
                                                airQuality = data.airQuality,
                                                isPersian = isPersian
                                            )
                                            SmartWeatherChecklistCard(
                                                data = data.current,
                                                today = data.daily.firstOrNull(),
                                                airQuality = data.airQuality,
                                                isPersian = isPersian
                                            )
                                            RecommendationsCard(
                                                data = data.current,
                                                today = data.daily.firstOrNull(),
                                                airQuality = data.airQuality,
                                                isPersian = isPersian
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            if (data.hourly.isNotEmpty()) {
                                                HourlyForecastSection(
                                                    hourly = data.hourly,
                                                    isPersian = isPersian,
                                                    useFahrenheit = useFahrenheit
                                                )
                                                WeatherChartsSection(
                                                    hourly = data.hourly,
                                                    airQuality = data.airQuality,
                                                    useFahrenheit = useFahrenheit,
                                                    isPersian = isPersian
                                                )
                                            }
                                            if (data.daily.isNotEmpty()) {
                                                DailyForecastSection(
                                                    daily = data.daily,
                                                    isPersian = isPersian,
                                                    useFahrenheit = useFahrenheit
                                                )
                                            }
                                            HistoricalReportSection(
                                                items = historyItems,
                                                isLoading = isLoadingHistory,
                                                isPersian = isPersian,
                                                useFahrenheit = useFahrenheit,
                                                onLoad = { loadHistoryFor(currentCity) }
                                            )
                                        }
                                    }
                                } else {
                                    CurrentWeatherCard(
                                        data = data.current,
                                        today = data.daily.firstOrNull(),
                                        isPersian = isPersian,
                                        useFahrenheit = useFahrenheit,
                                        isFavorite = isCurrentFavorite,
                                        onToggleFavorite = { toggleFavorite(currentCity) }
                                    )
                                    ExportActionsRow(
                                        isPersian = isPersian,
                                        onShare = { shareWeatherReport(data) },
                                        onCsv = { exportCsvReport(data) },
                                        onJson = { exportJsonReport(data) }
                                    )
                                    val alerts = buildWeatherAlerts(data, isPersian)
                                    if (alerts.isNotEmpty()) {
                                        AlertsCard(alerts = alerts, isPersian = isPersian)
                                    }
                                    WeatherMetricsGrid(
                                        data = data.current,
                                        isPersian = isPersian,
                                        useFahrenheit = useFahrenheit
                                    )
                                    ThermalComfortCard(
                                        data = data.current,
                                        useFahrenheit = useFahrenheit,
                                        isPersian = isPersian
                                    )
                                    WindCompassCard(
                                        windSpeedKmh = data.current.windSpeedKmh,
                                        windDirectionDeg = data.current.windDirectionDeg,
                                        isPersian = isPersian
                                    )
                                    SunPathArcCard(
                                        today = data.daily.firstOrNull(),
                                        isPersian = isPersian
                                    )
                                    AstronomyCard(today = data.daily.firstOrNull(), isPersian = isPersian)
                                    AirQualityAndUvCard(
                                        uvIndex = data.current.uvIndex,
                                        airQuality = data.airQuality,
                                        isPersian = isPersian
                                    )
                                    SmartWeatherChecklistCard(
                                        data = data.current,
                                        today = data.daily.firstOrNull(),
                                        airQuality = data.airQuality,
                                        isPersian = isPersian
                                    )
                                    RecommendationsCard(
                                        data = data.current,
                                        today = data.daily.firstOrNull(),
                                        airQuality = data.airQuality,
                                        isPersian = isPersian
                                    )
                                    if (data.hourly.isNotEmpty()) {
                                        HourlyForecastSection(
                                            hourly = data.hourly,
                                            isPersian = isPersian,
                                            useFahrenheit = useFahrenheit
                                        )
                                        WeatherChartsSection(
                                            hourly = data.hourly,
                                            airQuality = data.airQuality,
                                            useFahrenheit = useFahrenheit,
                                            isPersian = isPersian
                                        )
                                    }
                                    if (data.daily.isNotEmpty()) {
                                        DailyForecastSection(
                                            daily = data.daily,
                                            isPersian = isPersian,
                                            useFahrenheit = useFahrenheit
                                        )
                                    }
                                    HistoricalReportSection(
                                        items = historyItems,
                                        isLoading = isLoadingHistory,
                                        isPersian = isPersian,
                                        useFahrenheit = useFahrenheit,
                                        onLoad = { loadHistoryFor(currentCity) }
                                    )
                                }

                                if (data.current.lastUpdated.isNotBlank()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = if (isPersian) "آخرین بروزرسانی: " else "Last updated: ",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = data.current.lastUpdated.replace("T", " "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "ali whether • v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportActionsRow(
    isPersian: Boolean,
    onShare: () -> Unit,
    onCsv: () -> Unit,
    onJson: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlassButton(
            onClick = onShare,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isPersian) "اشتراک" else "Share", maxLines = 1, fontSize = 13.sp)
        }
        GlassButton(
            onClick = onCsv,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("CSV", maxLines = 1, fontSize = 13.sp)
        }
        GlassButton(
            onClick = onJson,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("JSON", maxLines = 1, fontSize = 13.sp)
        }
    }
}

@Composable
private fun HistoricalReportSection(
    items: List<HistoricalDayItem>,
    isLoading: Boolean,
    isPersian: Boolean,
    useFahrenheit: Boolean,
    onLoad: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isPersian) "گزارش تاریخی (۷ روز قبل)" else "Historical Report (Last 7 Days)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            GlassButton(
                onClick = onLoad,
                enabled = !isLoading,
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (items.isEmpty()) {
                        if (isPersian) "دریافت" else "Load"
                    } else {
                        if (isPersian) "بروزرسانی" else "Refresh"
                    },
                    fontSize = 12.sp
                )
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
        } else if (items.isNotEmpty()) {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    items.forEachIndexed { index, day ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = day.dateLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = weatherCodeLabel(day.weatherCode, isPersian),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = String.format("%.1f mm", day.precipitationMm),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "${formatTemperatureShort(day.minTempC, useFahrenheit)} / ${formatTemperatureShort(day.maxTempC, useFahrenheit)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (index < items.lastIndex) {
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.08f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiCitySection(
    favorites: List<CityLocation>,
    dataMap: Map<String, WeatherForecast>,
    isLoading: Boolean,
    isPersian: Boolean,
    useFahrenheit: Boolean,
    onSelectCity: (CityLocation) -> Unit,
    onRemoveCity: (CityLocation) -> Unit,
    onRefreshAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isPersian) "مقایسه شهرهای منتخب" else "Favorite Cities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            GlassButton(
                onClick = onRefreshAll,
                enabled = !isLoading,
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(if (isPersian) "بروزرسانی همه" else "Refresh all", fontSize = 12.sp)
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (favorites.isEmpty()) {
            Text(
                text = if (isPersian) "هنوز شهری ذخیره نشده است." else "No favorite cities saved yet.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            MultiCityComparisonChartCard(
                favorites = favorites,
                dataMap = dataMap,
                useFahrenheit = useFahrenheit,
                isPersian = isPersian
            )
            favorites.forEach { city ->
                val item = dataMap[city.key]
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onSelectCity(city) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item?.let { weatherCodeLabel(it.current.weatherCode, isPersian) }
                                    ?: if (isPersian) "در حال انتظار..." else "Pending...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (item != null) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = formatTemperature(item.current.temperatureC, useFahrenheit),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            GlassIconButton(
                                onClick = { onRemoveCity(city) },
                                size = 34.dp,
                                accentColor = MaterialTheme.colorScheme.error
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = if (isPersian) "حذف شهر" else "Remove city",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineBanner(isPersian: Boolean) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        accentGlow = MaterialTheme.colorScheme.secondary
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = if (isPersian) "حالت آفلاین: نمایش آخرین داده ذخیره‌شده" else "Offline mode: showing last cached data",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun CurrentWeatherCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    isPersian: Boolean,
    useFahrenheit: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    val description = weatherCodeLabel(data.weatherCode, isPersian)
    val icon = weatherCodeIcon(data.weatherCode)
    val gradientColors = weatherGradientColors(data.weatherCode, data.isDay)

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        accentGlow = MaterialTheme.colorScheme.primary
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(gradientColors))
        ) {
            WeatherEffectOverlay(
                weatherCode = data.weatherCode,
                isDay = data.isDay,
                modifier = Modifier.matchParentSize()
            )

            GlassIconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                size = 38.dp
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = if (isPersian) "ذخیره در منتخب‌ها" else "Toggle favorite",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (data.country.isNotBlank()) "${data.cityName}, ${data.country}" else data.cityName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Icon(
                    imageVector = icon,
                    contentDescription = description,
                    modifier = Modifier.size(66.dp),
                    tint = Color.White
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formatTemperature(data.temperatureC, useFahrenheit),
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.92f)
                )
                if (today != null) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "H: ${formatTemperatureShort(today.maxTempC, useFahrenheit)}  •  L: ${formatTemperatureShort(today.minTempC, useFahrenheit)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertsCard(alerts: List<String>, isPersian: Boolean) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        accentGlow = MaterialTheme.colorScheme.error
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isPersian) "هشدارهای آب و هوا" else "Weather Alerts",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            alerts.forEach { alert ->
                Text(
                    text = "• $alert",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun WeatherMetricsGrid(
    data: CurrentWeather,
    isPersian: Boolean,
    useFahrenheit: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Thermostat,
                label = if (isPersian) "احساس واقعی" else "Feels like",
                value = formatTemperature(data.feelsLikeC, useFahrenheit)
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.WaterDrop,
                label = if (isPersian) "رطوبت" else "Humidity",
                value = "${data.humidityPercent}%"
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Air,
                label = if (isPersian) "باد" else "Wind",
                value = "${data.windSpeedKmh.roundToInt()} km/h ${windDirectionLabel(data.windDirectionDeg)}"
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Speed,
                label = if (isPersian) "فشار هوا" else "Pressure",
                value = "${data.pressureHpa.roundToInt()} hPa"
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Visibility,
                label = if (isPersian) "دید افقی" else "Visibility",
                value = String.format("%.1f km", data.visibilityKm)
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.WaterDrop,
                label = if (isPersian) "نقطه شبنم" else "Dew point",
                value = formatTemperature(data.dewPointC, useFahrenheit)
            )
        }
    }
}

@Composable
private fun AstronomyCard(today: DailyForecastItem?, isPersian: Boolean) {
    val moonPhase = calculateMoonPhaseLabel(isPersian)
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbTwilight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isPersian) "طلوع / غروب خورشید" else "Sunrise / Sunset",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = if (today != null && today.sunriseTime.isNotBlank()) {
                            "${today.sunriseTime}  /  ${today.sunsetTime}"
                        } else {
                            "--:-- / --:--"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isPersian) "فاز ماه" else "Moon Phase",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = moonPhase,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AirQualityAndUvCard(
    uvIndex: Double,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (isPersian) "کیفیت هوا و شاخص UV" else "Air Quality & UV Index",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassSurface(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isPersian) "شاخص UV" else "UV Index",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = String.format("%.1f", uvIndex),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = uvLevelLabel(uvIndex, isPersian),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            GlassSurface(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isPersian) "کیفیت هوا (AQI)" else "Air Quality (AQI)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (airQuality != null) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = airQuality.europeanAqi.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = aqiLabel(airQuality.europeanAqi, isPersian),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "PM2.5: ${airQuality.pm25.roundToInt()} | PM10: ${airQuality.pm10.roundToInt()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = if (isPersian) "در دسترس نیست" else "Unavailable",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendationsCard(
    data: CurrentWeather,
    today: DailyForecastItem?,
    airQuality: AirQualityData?,
    isPersian: Boolean
) {
    val clothing = when {
        data.temperatureC <= 8 -> if (isPersian) "لباس گرم، کاپشن و دستکش" else "Heavy coat, warm layers, and gloves"
        data.temperatureC <= 18 -> if (isPersian) "لباس لایه‌ای یا ژاکت سبک" else "Light jacket or layered clothing"
        data.temperatureC <= 28 -> if (isPersian) "لباس سبک و نخی مناسب است" else "Comfortable light cotton clothing"
        else -> if (isPersian) "لباس خنک، کلاه و عینک آفتابی" else "Breathable wear, hat, and sunglasses"
    }

    val outdoor = when {
        data.weatherCode in 95..99 -> if (isPersian) "از فعالیت در فضای باز خودداری کنید" else "Avoid outdoor activities due to storm"
        airQuality != null && airQuality.europeanAqi > 80 -> if (isPersian) "هوا ناسالم است؛ ورزش بیرون توصیه نمی‌شود" else "Poor air quality; avoid outdoor exercise"
        data.weatherCode in listOf(51, 53, 55, 61, 63, 65, 71, 73, 75, 80, 81, 82) -> if (isPersian) "مناسب برای فعالیت داخل سالن" else "Better suited for indoor activities"
        else -> if (isPersian) "شرایط برای پیاده‌روی و ورزش مناسب است" else "Good conditions for outdoor exercise"
    }

    val driving = when {
        data.visibilityKm in 0.1..2.0 || data.weatherCode in listOf(45, 48) -> if (isPersian) "دید محدود؛ با احتیاط و چراغ مه‌شکن برانید" else "Low visibility; drive carefully with fog lights"
        data.weatherCode in 51..99 -> if (isPersian) "سطح جاده لغزنده است؛ فاصله ایمن را رعایت کنید" else "Wet or stormy roads; keep safe distance"
        data.windSpeedKmh >= 40 -> if (isPersian) "باد شدید؛ در جاده‌های باز مراقب باشید" else "Strong winds; stay cautious on open roads"
        else -> if (isPersian) "شرایط جاده برای رانندگی عادی است" else "Normal driving conditions"
    }

    val rainProb = today?.precipitationProbability ?: 0
    val agriculture = when {
        data.temperatureC <= 2 -> if (isPersian) "خطر سرمازدگی گیاهان؛ پوشش محافظ توصیه می‌شود" else "Frost risk for crops; protective cover advised"
        rainProb >= 60 -> if (isPersian) "احتمال بارش بالاست؛ آبیاری و سم‌پاشی را به تعویق بیندازید" else "High rain chance; delay watering and spraying"
        data.windSpeedKmh >= 30 -> if (isPersian) "باد نسبتا شدید؛ برای سم‌پاشی مناسب نیست" else "Windy conditions; avoid spraying"
        data.humidityPercent < 35 && data.temperatureC >= 26 -> if (isPersian) "هوا خشک و گرم است؛ آبیاری در ساعات خنک انجام شود" else "Warm and dry; water plants during cooler hours"
        else -> if (isPersian) "شرایط برای باغبانی و رسیدگی به گیاهان مناسب است" else "Good conditions for gardening and planting"
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (isPersian) "توصیه‌های کاربردی" else "Recommendations",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RecommendationRow(Icons.Rounded.Checkroom, if (isPersian) "لباس" else "Clothing", clothing)
                RecommendationRow(Icons.Rounded.DirectionsRun, if (isPersian) "ورزش و فضای باز" else "Outdoor", outdoor)
                RecommendationRow(Icons.Rounded.DirectionsCar, if (isPersian) "رانندگی" else "Driving", driving)
                RecommendationRow(Icons.Rounded.Eco, if (isPersian) "کشاورزی و باغبانی" else "Gardening & Farming", agriculture)
            }
        }
    }
}

@Composable
private fun RecommendationRow(icon: ImageVector, title: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HourlyForecastSection(
    hourly: List<HourlyForecastItem>,
    isPersian: Boolean,
    useFahrenheit: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (isPersian) "پیش‌بینی ۲۴ ساعت آینده" else "Next 24 Hours",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(hourly) { item ->
                GlassSurface(
                    modifier = Modifier.width(82.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = item.timeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = weatherCodeIcon(item.weatherCode),
                            contentDescription = weatherCodeLabel(item.weatherCode, isPersian),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = formatTemperatureShort(item.temperatureC, useFahrenheit),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${item.precipitationProbability}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyForecastSection(
    daily: List<DailyForecastItem>,
    isPersian: Boolean,
    useFahrenheit: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (isPersian) "پیش‌بینی ۱۵ روز آینده" else "15-Day Forecast",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                daily.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = item.dateLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.width(58.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = weatherCodeIcon(item.weatherCode),
                                contentDescription = weatherCodeLabel(item.weatherCode, isPersian),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = weatherCodeLabel(item.weatherCode, isPersian),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${item.precipitationProbability}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(36.dp)
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${formatTemperatureShort(item.minTempC, useFahrenheit)} / ${formatTemperatureShort(item.maxTempC, useFahrenheit)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (index < daily.lastIndex) {
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String
) {
    GlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun seasonLabel(season: String, isPersian: Boolean): String {
    return when (season) {
        AppPreferences.SEASON_AUTO -> if (isPersian) "فصل: خودکار" else "Auto"
        AppPreferences.SEASON_SPRING -> if (isPersian) "بهار" else "Spring"
        AppPreferences.SEASON_SUMMER -> if (isPersian) "تابستان" else "Summer"
        AppPreferences.SEASON_AUTUMN -> if (isPersian) "پاییز" else "Autumn"
        AppPreferences.SEASON_WINTER -> if (isPersian) "زمستان" else "Winter"
        else -> if (isPersian) "تم عادی" else "Default"
    }
}

private fun buildWeatherAlerts(data: WeatherForecast, isPersian: Boolean): List<String> {
    val alerts = mutableListOf<String>()
    val c = data.current
    if (c.weatherCode in 95..99) {
        alerts.add(if (isPersian) "هشدار رعد و برق و طوفان فعال است." else "Thunderstorm warning is active.")
    }
    if (c.temperatureC >= 38) {
        alerts.add(if (isPersian) "هشدار گرمای شدید: مصرف آب را افزایش دهید." else "Extreme heat alert: stay hydrated.")
    } else if (c.temperatureC <= 0) {
        alerts.add(if (isPersian) "هشدار یخبندان و دمای زیر صفر." else "Freezing temperature alert.")
    }
    if (c.windSpeedKmh >= 40) {
        alerts.add(if (isPersian) "هشدار وزش باد شدید." else "Strong wind warning.")
    }
    if (c.uvIndex >= 8) {
        alerts.add(if (isPersian) "شاخص UV بسیار بالا؛ از ضدآفتاب استفاده کنید." else "High UV alert; use sun protection.")
    }
    val aqi = data.airQuality?.europeanAqi ?: 0
    if (aqi > 80) {
        alerts.add(if (isPersian) "هشدار آلودگی هوا: کیفیت هوا ضعیف است." else "Air quality alert: pollution is elevated.")
    }
    return alerts
}

private fun weatherGradientColors(code: Int, isDay: Boolean): List<Color> {
    if (!isDay) {
        return listOf(Color(0xFF0A1424), Color(0xFF000000))
    }
    return when (code) {
        0, 1 -> listOf(Color(0xFF0D2B4E), Color(0xFF050A12))
        2, 3, 45, 48 -> listOf(Color(0xFF1A2630), Color(0xFF080A0D))
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> listOf(Color(0xFF102A36), Color(0xFF05090D))
        71, 73, 75, 77, 85, 86 -> listOf(Color(0xFF1C2D36), Color(0xFF080C0F))
        95, 96, 99 -> listOf(Color(0xFF181A20), Color(0xFF000000))
        else -> listOf(Color(0xFF0C223A), Color(0xFF000000))
    }
}

private fun windDirectionLabel(degrees: Int): String {
    val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val index = ((degrees + 22.5) / 45.0).toInt() % 8
    return directions[index]
}

private fun calculateMoonPhaseLabel(isPersian: Boolean): String {
    val cal = Calendar.getInstance()
    val knownNewMoonMillis = 1704974220000L
    val lunarCycleDays = 29.53058867
    val diffDays = (cal.timeInMillis - knownNewMoonMillis) / (1000.0 * 60.0 * 60.0 * 24.0)
    val phase = ((diffDays % lunarCycleDays) + lunarCycleDays) % lunarCycleDays
    return when {
        phase < 1.84 -> if (isPersian) "ماه نو" else "New Moon"
        phase < 5.53 -> if (isPersian) "هلال فزاینده" else "Waxing Crescent"
        phase < 9.22 -> if (isPersian) "تربیع اول" else "First Quarter"
        phase < 12.91 -> if (isPersian) "احدب فزاینده" else "Waxing Gibbous"
        phase < 16.61 -> if (isPersian) "ماه کامل (بدر)" else "Full Moon"
        phase < 20.30 -> if (isPersian) "احدب کاهنده" else "Waning Gibbous"
        phase < 23.99 -> if (isPersian) "تربیع آخر" else "Last Quarter"
        phase < 27.68 -> if (isPersian) "هلال کاهنده" else "Waning Crescent"
        else -> if (isPersian) "ماه نو" else "New Moon"
    }
}

private fun formatTemperature(tempC: Double, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
    val unit = if (useFahrenheit) "°F" else "°C"
    return "${value.roundToInt()}$unit"
}

private fun formatTemperatureShort(tempC: Double, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
    return "${value.roundToInt()}°"
}

@SuppressLint("MissingPermission")
private fun requestFreshOrLastLocation(
    context: Context,
    onResult: (Location?) -> Unit
) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (manager == null) {
        onResult(null)
        return
    }

    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    )

    var bestLocation: Location? = null
    for (provider in providers) {
        val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
        if (bestLocation == null || loc.time > bestLocation.time) {
            bestLocation = loc
        }
    }

    if (bestLocation != null) {
        onResult(bestLocation)
        return
    }

    val activeProvider = when {
        runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
            LocationManager.NETWORK_PROVIDER
        runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
            LocationManager.GPS_PROVIDER
        else -> null
    }

    if (activeProvider == null) {
        onResult(null)
        return
    }

    runCatching {
        @Suppress("DEPRECATION")
        manager.requestSingleUpdate(
            activeProvider,
            object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    onResult(location)
                }

                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            },
            Looper.getMainLooper()
        )
    }.onFailure {
        onResult(null)
    }
}

private fun uvLevelLabel(uv: Double, isPersian: Boolean): String {
    return when {
        uv < 3.0 -> if (isPersian) "کم" else "Low"
        uv < 6.0 -> if (isPersian) "متوسط" else "Moderate"
        uv < 8.0 -> if (isPersian) "زیاد" else "High"
        uv < 11.0 -> if (isPersian) "بسیار زیاد" else "Very High"
        else -> if (isPersian) "شدید" else "Extreme"
    }
}

private fun aqiLabel(aqi: Int, isPersian: Boolean): String {
    return when {
        aqi <= 20 -> if (isPersian) "عالی" else "Good"
        aqi <= 40 -> if (isPersian) "خوب" else "Fair"
        aqi <= 60 -> if (isPersian) "متوسط" else "Moderate"
        aqi <= 80 -> if (isPersian) "ضعیف" else "Poor"
        aqi <= 100 -> if (isPersian) "بسیار ضعیف" else "Very Poor"
        else -> if (isPersian) "خطرناک" else "Extremely Poor"
    }
}

private fun weatherCodeIcon(code: Int): ImageVector {
    return when (code) {
        0, 1 -> Icons.Rounded.WbSunny
        2, 3, 45, 48 -> Icons.Rounded.WbCloudy
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Rounded.Grain
        71, 73, 75, 77, 85, 86 -> Icons.Rounded.AcUnit
        95, 96, 99 -> Icons.Rounded.Thunderstorm
        else -> Icons.Rounded.WbCloudy
    }
}

private fun weatherCodeLabel(code: Int, isPersian: Boolean): String {
    return when (code) {
        0 -> if (isPersian) "آسمان صاف" else "Clear sky"
        1, 2 -> if (isPersian) "کمی ابری" else "Partly cloudy"
        3 -> if (isPersian) "ابری" else "Overcast"
        45, 48 -> if (isPersian) "مه" else "Foggy"
        51, 53, 55, 56, 57 -> if (isPersian) "نم‌نم باران" else "Drizzle"
        61, 63, 65, 66, 67, 80, 81, 82 -> if (isPersian) "بارانی" else "Rain"
        71, 73, 75, 77, 85, 86 -> if (isPersian) "برفی" else "Snow"
        95, 96, 99 -> if (isPersian) "رعد و برق" else "Thunderstorm"
        else -> if (isPersian) "نامشخص" else "Unknown"
    }
}
