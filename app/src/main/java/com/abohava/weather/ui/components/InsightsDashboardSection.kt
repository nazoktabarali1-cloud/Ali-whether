package com.abohava.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abohava.weather.data.HistoricalDayItem
import com.abohava.weather.data.WeatherForecast

@Composable
fun InsightsDashboardSection(
    forecast: WeatherForecast?,
    historyItems: List<HistoricalDayItem>,
    useFahrenheit: Boolean,
    isPersian: Boolean
) {
    if (forecast == null) {
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (isPersian) {
                    "ابتدا اطلاعات آب‌وهوا را در تب اصلی دریافت کنید."
                } else {
                    "Load weather data from the Weather tab first."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    val current = forecast.current
    val today = forecast.daily.firstOrNull()
    val airQuality = forecast.airQuality

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(if (isPersian) "تحلیل جوی و پیش‌بینی" else "Atmospheric & Forecast")
        BarometricTrendCard(pressureHpa = current.pressureHpa, isPersian = isPersian)
        TempDeltaBadgeCard(
            today = today,
            historyItems = historyItems,
            useFahrenheit = useFahrenheit,
            isPersian = isPersian
        )
        FrostFogRiskCard(data = current, isPersian = isPersian)
        PollutantBreakdownCard(airQuality = airQuality, isPersian = isPersian)
        BestDaysSummaryCard(daily = forecast.daily, useFahrenheit = useFahrenheit, isPersian = isPersian)
        WeekendPreviewCard(daily = forecast.daily, useFahrenheit = useFahrenheit, isPersian = isPersian)

        SectionHeader(if (isPersian) "فعالیت‌های روزانه و ورزش" else "Daily & Sports")
        RunningScoreCard(data = current, airQuality = airQuality, isPersian = isPersian)
        CyclingSuitabilityCard(data = current, airQuality = airQuality, isPersian = isPersian)
        CarWashIndexCard(daily = forecast.daily, airQuality = airQuality, isPersian = isPersian)
        LaundryDryingCard(data = current, today = today, isPersian = isPersian)
        PetWalkIndexCard(data = current, airQuality = airQuality, isPersian = isPersian)
        RoadTripIndexCard(data = current, today = today, isPersian = isPersian)

        SectionHeader(if (isPersian) "طبیعت و فضای باز" else "Outdoors & Nature")
        PicnicBbqIndexCard(data = current, today = today, airQuality = airQuality, isPersian = isPersian)
        CampingIndexCard(data = current, today = today, isPersian = isPersian)
        HikingIndexCard(data = current, isPersian = isPersian)
        FishingActivityCard(data = current, isPersian = isPersian)
        DroneFlightIndexCard(data = current, isPersian = isPersian)

        SectionHeader(if (isPersian) "عکاسی و آسمان" else "Photography & Sky")
        GoldenHourPhotoCard(today = today, isPersian = isPersian)
        SunsetQualityCard(data = current, isPersian = isPersian)
        StargazingIndexCard(data = current, isPersian = isPersian)
        MoonPhotographyCard(data = current, isPersian = isPersian)

        SectionHeader(if (isPersian) "انرژی و خانه" else "Energy & Home")
        SolarEnergyCard(data = current, today = today, isPersian = isPersian)
        WindPowerEstimateCard(windSpeedKmh = current.windSpeedKmh, isPersian = isPersian)
        HvacEfficiencyCard(data = current, isPersian = isPersian)
        SleepVentilationCard(data = current, airQuality = airQuality, isPersian = isPersian)
        IndoorHumidityComfortCard(humidityPercent = current.humidityPercent, isPersian = isPersian)

        SectionHeader(if (isPersian) "سلامتی و آسایش" else "Health & Comfort")
        DehydrationRiskCard(data = current, isPersian = isPersian)
        SunburnTimerCard(uvIndex = current.uvIndex, isDay = current.isDay, isPersian = isPersian)
        MigraineHeadacheRiskCard(data = current, today = today, isPersian = isPersian)
        AllergyComfortCard(data = current, isPersian = isPersian)
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp)
    )
}
