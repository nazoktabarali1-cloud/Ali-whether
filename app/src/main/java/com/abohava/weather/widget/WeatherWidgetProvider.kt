package com.abohava.weather.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.abohava.weather.MainActivity
import com.abohava.weather.R
import com.abohava.weather.data.FavoritesStore
import com.abohava.weather.worker.WeatherAlertWorker
import kotlin.math.roundToInt

class AbOHavaSmallWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAllWidgets(context)
    }
}

class AbOHavaLargeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAllWidgets(context)
    }
}

class AbOHavaProWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAllWidgets(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val refreshRequest = OneTimeWorkRequestBuilder<WeatherAlertWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueue(refreshRequest)
            updateAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.abohava.weather.ACTION_REFRESH_WIDGET"
    }
}

object WidgetUpdater {
    private const val PREFS = "abohava_widget_prefs"
    private const val KEY_CITY = "city"
    private const val KEY_TEMP = "temp"
    private const val KEY_DESC = "desc"
    private const val KEY_DETAILS = "details"
    private const val KEY_UPDATED = "updated"

    fun saveAndRefresh(
        context: Context,
        cityName: String,
        temperatureText: String,
        description: String,
        details: String,
        updated: String
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_CITY, cityName)
            .putString(KEY_TEMP, temperatureText)
            .putString(KEY_DESC, description)
            .putString(KEY_DETAILS, details)
            .putString(KEY_UPDATED, updated)
            .apply()
        updateAllWidgets(context)
    }

    fun readSnapshot(context: Context): WidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val fallbackCity = FavoritesStore(context).loadFavorites().firstOrNull()?.name ?: "Tehran"
        return WidgetSnapshot(
            city = prefs.getString(KEY_CITY, fallbackCity) ?: fallbackCity,
            temp = prefs.getString(KEY_TEMP, "--°") ?: "--°",
            desc = prefs.getString(KEY_DESC, "--") ?: "--",
            details = prefs.getString(KEY_DETAILS, "Humidity: --% | Wind: -- km/h") ?: "",
            updated = prefs.getString(KEY_UPDATED, "") ?: ""
        )
    }
}

data class WidgetSnapshot(
    val city: String,
    val temp: String,
    val desc: String,
    val details: String,
    val updated: String
)

private fun updateAllWidgets(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    val snapshot = WidgetUpdater.readSnapshot(context)
    val launchIntent = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(
        context,
        0,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val refreshIntent = Intent(context, AbOHavaProWidgetProvider::class.java).apply {
        action = AbOHavaProWidgetProvider.ACTION_REFRESH_WIDGET
    }
    val refreshPendingIntent = PendingIntent.getBroadcast(
        context,
        201,
        refreshIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val smallComponent = ComponentName(context, AbOHavaSmallWidgetProvider::class.java)
    val smallIds = manager.getAppWidgetIds(smallComponent)
    smallIds.forEach { id ->
        val views = RemoteViews(context.packageName, R.layout.widget_small).apply {
            setTextViewText(R.id.widget_small_city, snapshot.city)
            setTextViewText(R.id.widget_small_temp, snapshot.temp)
            setTextViewText(R.id.widget_small_desc, snapshot.desc)
            setOnClickPendingIntent(R.id.widget_small_root, pendingIntent)
        }
        manager.updateAppWidget(id, views)
    }

    val largeComponent = ComponentName(context, AbOHavaLargeWidgetProvider::class.java)
    val largeIds = manager.getAppWidgetIds(largeComponent)
    largeIds.forEach { id ->
        val views = RemoteViews(context.packageName, R.layout.widget_large).apply {
            setTextViewText(R.id.widget_large_city, snapshot.city)
            setTextViewText(R.id.widget_large_temp, snapshot.temp)
            setTextViewText(R.id.widget_large_desc, snapshot.desc)
            setTextViewText(R.id.widget_large_details, snapshot.details)
            setTextViewText(R.id.widget_large_updated, snapshot.updated.replace("T", " "))
            setOnClickPendingIntent(R.id.widget_large_root, pendingIntent)
        }
        manager.updateAppWidget(id, views)
    }

    val proComponent = ComponentName(context, AbOHavaProWidgetProvider::class.java)
    val proIds = manager.getAppWidgetIds(proComponent)
    proIds.forEach { id ->
        val views = RemoteViews(context.packageName, R.layout.widget_pro).apply {
            setTextViewText(R.id.widget_pro_city, snapshot.city)
            setTextViewText(R.id.widget_pro_temp, snapshot.temp)
            setTextViewText(R.id.widget_pro_desc, snapshot.desc)
            setTextViewText(R.id.widget_pro_details, snapshot.details)
            setTextViewText(R.id.widget_pro_updated, snapshot.updated.replace("T", " "))
            setOnClickPendingIntent(R.id.widget_pro_root, pendingIntent)
            setOnClickPendingIntent(R.id.widget_pro_refresh, refreshPendingIntent)
        }
        manager.updateAppWidget(id, views)
    }
}

fun formatWidgetTemp(tempC: Double, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
    val unit = if (useFahrenheit) "°F" else "°C"
    return "${value.roundToInt()}$unit"
}
