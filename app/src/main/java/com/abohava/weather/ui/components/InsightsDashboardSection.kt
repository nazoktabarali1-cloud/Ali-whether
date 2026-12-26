package com.abohava.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abohava.weather.data.HistoricalDayItem
import com.abohava.weather.data.WeatherForecast

private data class InsightCategory(
    val key: String,
    val labelFa: String,
    val labelEn: String
)

private val insightCategories = listOf(
    InsightCategory("all", "همه (۵۴)", "All (54)"),
    InsightCategory("science", "محاسبات علمی", "Scientific"),
    InsightCategory("deep", "تحلیل عمیق", "Deep"),
    InsightCategory("atmos", "جوی", "Weather"),
    InsightCategory("daily", "ورزش و روزمره", "Daily"),
    InsightCategory("outdoor", "طبیعت", "Outdoors"),
    InsightCategory("photo", "عکاسی", "Sky"),
    InsightCategory("energy", "انرژی", "Energy"),
    InsightCategory("health", "سلامتی", "Health")
)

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

    var selectedCategory: String by rememberSaveable { mutableStateOf("all") }

    val deepMetrics = remember(forecast, historyItems) {
        DeepInsightsEngine.analyze(forecast = forecast, historyItems = historyItems)
    }

    val advancedMetrics = remember(forecast, historyItems) {
        AdvancedInsightsEngine.analyze(forecast = forecast, historyItems = historyItems)
    }

    val current = forecast.current
    val today = forecast.daily.firstOrNull()
    val airQuality = forecast.airQuality

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(insightCategories) { category ->
                val isSelected = selectedCategory == category.key
                GlassButton(
                    onClick = { selectedCategory = category.key },
                    shape = RoundedCornerShape(50),
                    accentColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isPersian) category.labelFa else category.labelEn,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (selectedCategory == "all" || selectedCategory == "science") {
            SectionHeader(if (isPersian) "محاسبات دقیق علمی و آماری" else "Precision Scientific & Statistical")
            AirDensityCard(metrics = advancedMetrics, isPersian = isPersian)
            HumidityRatioCard(metrics = advancedMetrics, isPersian = isPersian)
            VaporPressureDeficitCard(metrics = advancedMetrics, isPersian = isPersian)
            GrowingDegreeDaysCard(metrics = advancedMetrics, isPersian = isPersian)
            HeatingCoolingDegreeDaysCard(metrics = advancedMetrics, isPersian = isPersian)
            LinearTempTrend15dCard(metrics = advancedMetrics, useFahrenheit = useFahrenheit, isPersian = isPersian)
            HistoricalAnomalyCard(metrics = advancedMetrics, useFahrenheit = useFahrenheit, isPersian = isPersian)
            PrecipitationAccumulationRiskCard(metrics = advancedMetrics, isPersian = isPersian)
            WindShearVolatilityCard(metrics = advancedMetrics, isPersian = isPersian)
            ComfortZoneDurationCard(metrics = advancedMetrics, isPersian = isPersian)
            VisibilityFogRiskEngineCard(metrics = advancedMetrics, isPersian = isPersian)
            UvExposureDoseCard(metrics = advancedMetrics, isPersian = isPersian)
        }

        if (selectedCategory == "all" || selectedCategory == "deep") {
            SectionHeader(if (isPersian) "تحلیل عمیق و دقیق (محاسبات ساعتی)" else "Deep Hourly Analysis")
            ExecutiveWeatherBriefCard(metrics = deepMetrics, isPersian = isPersian)
            BestActivityWindowCard(metrics = deepMetrics, isPersian = isPersian)
            RainWindowAnalysisCard(metrics = deepMetrics, isPersian = isPersian)
            ThermalTrendCard(metrics = deepMetrics, useFahrenheit = useFahrenheit, isPersian = isPersian)
            WetBulbHeatStressCard(metrics = deepMetrics, useFahrenheit = useFahrenheit, isPersian = isPersian)
            AqiTrendForecastCard(metrics = deepMetrics, isPersian = isPersian)
            WindStabilityCard(metrics = deepMetrics, isPersian = isPersian)
            VaporPressureCard(metrics = deepMetrics, isPersian = isPersian)
            ClearSkyWindowCard(metrics = deepMetrics, isPersian = isPersian)
            EvapotranspirationCard(metrics = deepMetrics, isPersian = isPersian)
            SmartLayeringCard(metrics = deepMetrics, isPersian = isPersian)
            WeeklyStabilityCard(metrics = deepMetrics, useFahrenheit = useFahrenheit, isPersian = isPersian)
        }

        if (selectedCategory == "all" || selectedCategory == "atmos") {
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
        }

        if (selectedCategory == "all" || selectedCategory == "daily") {
            SectionHeader(if (isPersian) "فعالیت‌های روزانه و ورزش" else "Daily & Sports")
            RunningScoreCard(data = current, airQuality = airQuality, isPersian = isPersian)
            CyclingSuitabilityCard(data = current, airQuality = airQuality, isPersian = isPersian)
            CarWashIndexCard(daily = forecast.daily, airQuality = airQuality, isPersian = isPersian)
            LaundryDryingCard(data = current, today = today, isPersian = isPersian)
            PetWalkIndexCard(data = current, airQuality = airQuality, isPersian = isPersian)
            RoadTripIndexCard(data = current, today = today, isPersian = isPersian)
        }

        if (selectedCategory == "all" || selectedCategory == "outdoor") {
            SectionHeader(if (isPersian) "طبیعت و فضای باز" else "Outdoors & Nature")
            PicnicBbqIndexCard(data = current, today = today, airQuality = airQuality, isPersian = isPersian)
            CampingIndexCard(data = current, today = today, isPersian = isPersian)
            HikingIndexCard(data = current, isPersian = isPersian)
            FishingActivityCard(data = current, isPersian = isPersian)
            DroneFlightIndexCard(data = current, isPersian = isPersian)
        }

        if (selectedCategory == "all" || selectedCategory == "photo") {
            SectionHeader(if (isPersian) "عکاسی و آسمان" else "Photography & Sky")
            GoldenHourPhotoCard(today = today, isPersian = isPersian)
            SunsetQualityCard(data = current, isPersian = isPersian)
            StargazingIndexCard(data = current, isPersian = isPersian)
            MoonPhotographyCard(data = current, isPersian = isPersian)
        }

        if (selectedCategory == "all" || selectedCategory == "energy") {
            SectionHeader(if (isPersian) "انرژی و خانه" else "Energy & Home")
            SolarEnergyCard(data = current, today = today, isPersian = isPersian)
            WindPowerEstimateCard(windSpeedKmh = current.windSpeedKmh, isPersian = isPersian)
            HvacEfficiencyCard(data = current, isPersian = isPersian)
            SleepVentilationCard(data = current, airQuality = airQuality, isPersian = isPersian)
            IndoorHumidityComfortCard(humidityPercent = current.humidityPercent, isPersian = isPersian)
        }

        if (selectedCategory == "all" || selectedCategory == "health") {
            SectionHeader(if (isPersian) "سلامتی و آسایش" else "Health & Comfort")
            DehydrationRiskCard(data = current, isPersian = isPersian)
            SunburnTimerCard(uvIndex = current.uvIndex, isDay = current.isDay, isPersian = isPersian)
            MigraineHeadacheRiskCard(data = current, today = today, isPersian = isPersian)
            AllergyComfortCard(data = current, isPersian = isPersian)
        }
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
