package com.abohava.weather.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.abohava.weather.MainActivity
import com.abohava.weather.data.FavoritesStore
import com.abohava.weather.data.WeatherRepository
import com.abohava.weather.widget.WidgetUpdater
import com.abohava.weather.widget.formatWidgetTemp
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt

object StatusBarNotifier {
    private const val CHANNEL_ID = "abohava_status_bar"
    private const val NOTIFICATION_ID = 1003

    fun showOrUpdate(context: Context, title: String, content: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ali whether Status Bar",
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            103,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pendingIntent)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    fun cancel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIFICATION_ID)
    }
}

class WeatherAlertWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = FavoritesStore(applicationContext)
        val prefs = store.loadPreferences()
        val city = store.loadFavorites().firstOrNull() ?: return Result.success()
        val repository = WeatherRepository()

        val forecast = repository.fetchWeatherForecast(city, store).getOrNull() ?: return Result.retry()
        val current = forecast.current
        val tempText = formatWidgetTemp(current.temperatureC, prefs.useFahrenheit)
        val desc = if (prefs.isPersian) codeLabelFa(current.weatherCode) else codeLabelEn(current.weatherCode)
        val details = if (prefs.isPersian) {
            "رطوبت: ${current.humidityPercent}% | باد: ${current.windSpeedKmh.roundToInt()} km/h"
        } else {
            "Humidity: ${current.humidityPercent}% | Wind: ${current.windSpeedKmh.roundToInt()} km/h"
        }

        WidgetUpdater.saveAndRefresh(
            context = applicationContext,
            cityName = city.name,
            temperatureText = tempText,
            description = desc,
            details = details,
            updated = current.lastUpdated
        )

        if (prefs.statusBarEnabled) {
            StatusBarNotifier.showOrUpdate(
                context = applicationContext,
                title = "${city.name}: $tempText — $desc",
                content = details
            )
        }

        val previousTemp = store.loadLastTemp(city.key)
        store.saveLastTemp(city.key, current.temperatureC)

        val alertMessages = mutableListOf<String>()
        if (previousTemp != null && abs(current.temperatureC - previousTemp) >= 5.0) {
            val diff = (current.temperatureC - previousTemp).roundToInt()
            val sign = if (diff > 0) "+" else ""
            alertMessages.add(
                if (prefs.isPersian) "تغییر ناگهانی دما (${sign}${diff}°C)"
                else "Sudden temperature change (${sign}${diff}°C)"
            )
        }
        if (current.weatherCode in 95..99) {
            alertMessages.add(if (prefs.isPersian) "هشدار رعد و برق و طوفان" else "Thunderstorm warning")
        } else if (current.weatherCode in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82)) {
            alertMessages.add(if (prefs.isPersian) "احتمال بارش باران" else "Rain expected")
        } else if (current.weatherCode in listOf(71, 73, 75, 77, 85, 86)) {
            alertMessages.add(if (prefs.isPersian) "احتمال بارش برف" else "Snow expected")
        }
        if (current.windSpeedKmh >= 40) {
            alertMessages.add(if (prefs.isPersian) "وزش باد شدید" else "Strong wind warning")
        }
        if ((forecast.airQuality?.europeanAqi ?: 0) > 80) {
            alertMessages.add(if (prefs.isPersian) "آلودگی هوا بالا است" else "High air pollution")
        }

        if (alertMessages.isNotEmpty() && prefs.alertsEnabled) {
            val title = if (prefs.isPersian) "هشدار آب و هوا - ${city.name}" else "Weather Alert - ${city.name}"
            showAlertNotification(applicationContext, title, alertMessages.joinToString(" • "), NOTIFICATION_ID)
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "abohava_periodic_alerts"
        private const val NOTIFICATION_ID = 1001

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<WeatherAlertWorker>(3, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}

class MorningSummaryWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = FavoritesStore(applicationContext)
        val prefs = store.loadPreferences()
        if (!prefs.morningAlertEnabled) return Result.success()
        val city = store.loadFavorites().firstOrNull() ?: return Result.success()

        val forecast = WeatherRepository().fetchWeatherForecast(city, store).getOrNull() ?: return Result.retry()
        val current = forecast.current
        val today = forecast.daily.firstOrNull()
        val tempText = formatWidgetTemp(current.temperatureC, prefs.useFahrenheit)
        val desc = if (prefs.isPersian) codeLabelFa(current.weatherCode) else codeLabelEn(current.weatherCode)
        val range = if (today != null) {
            "${formatWidgetTemp(today.minTempC, prefs.useFahrenheit)} / ${formatWidgetTemp(today.maxTempC, prefs.useFahrenheit)}"
        } else {
            ""
        }

        val title = if (prefs.isPersian) "خلاصه صبحگاهی - ${city.name}" else "Morning Summary - ${city.name}"
        val body = if (prefs.isPersian) {
            "اکنون: $tempText ($desc)${if (range.isNotEmpty()) " | بازه امروز: $range" else ""}"
        } else {
            "Now: $tempText ($desc)${if (range.isNotEmpty()) " | Today: $range" else ""}"
        }
        showAlertNotification(applicationContext, title, body, NOTIFICATION_ID)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "abohava_morning_summary"
        private const val NOTIFICATION_ID = 1002

        fun scheduleDaily7Am(context: Context) {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 7)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            val initialDelayMs = target.timeInMillis - now.timeInMillis
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<MorningSummaryWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}

private fun showAlertNotification(context: Context, title: String, content: String, id: Int) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            "abohava_weather_alerts",
            "ali whether Alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        manager.createNotificationChannel(channel)
    }
    val intent = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(
        context,
        id,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(context, "abohava_weather_alerts")
        .setSmallIcon(android.R.drawable.ic_menu_compass)
        .setContentTitle(title)
        .setContentText(content)
        .setStyle(NotificationCompat.BigTextStyle().bigText(content))
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()
    manager.notify(id, notification)
}

private fun codeLabelFa(code: Int): String = when (code) {
    0 -> "آسمان صاف"
    1, 2 -> "کمی ابری"
    3 -> "ابری"
    45, 48 -> "مه"
    51, 53, 55, 56, 57 -> "نم‌نم باران"
    61, 63, 65, 66, 67, 80, 81, 82 -> "بارانی"
    71, 73, 75, 77, 85, 86 -> "برفی"
    95, 96, 99 -> "رعد و برق"
    else -> "نامشخص"
}

private fun codeLabelEn(code: Int): String = when (code) {
    0 -> "Clear sky"
    1, 2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Foggy"
    51, 53, 55, 56, 57 -> "Drizzle"
    61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
    71, 73, 75, 77, 85, 86 -> "Snow"
    95, 96, 99 -> "Thunderstorm"
    else -> "Unknown"
}
