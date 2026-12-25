package com.abohava.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.abohava.weather.data.AppPreferences
import com.abohava.weather.data.CityLocation

@Composable
fun SettingsDialog(
    isPersian: Boolean,
    useFahrenheit: Boolean,
    themeMode: String,
    seasonTheme: String,
    alertsEnabled: Boolean,
    morningEnabled: Boolean,
    statusBarEnabled: Boolean,
    favorites: List<CityLocation>,
    widgetCityKey: String,
    onDismiss: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleUnit: () -> Unit,
    onCycleTheme: () -> Unit,
    onCycleSeason: () -> Unit,
    onToggleAlerts: () -> Unit,
    onToggleMorning: () -> Unit,
    onToggleStatusBar: () -> Unit,
    onSelectWidgetCity: (CityLocation) -> Unit,
    onOpenCloudSync: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            accentGlow = MaterialTheme.colorScheme.primary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isPersian) "تنظیمات" else "Settings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    GlassIconButton(onClick = onDismiss, size = 32.dp) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = if (isPersian) "بستن" else "Close",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                SettingsActionRow(
                    icon = Icons.Rounded.Language,
                    title = if (isPersian) "زبان برنامه" else "Language",
                    actionLabel = if (isPersian) "فارسی / EN" else "EN / فارسی",
                    onClick = onToggleLanguage
                )

                SettingsActionRow(
                    icon = Icons.Rounded.Thermostat,
                    title = if (isPersian) "واحد دما" else "Temperature Unit",
                    actionLabel = if (useFahrenheit) "°F" else "°C",
                    onClick = onToggleUnit
                )

                SettingsActionRow(
                    icon = Icons.Rounded.Palette,
                    title = if (isPersian) "حالت تم" else "Theme Mode",
                    actionLabel = when (themeMode) {
                        AppPreferences.THEME_DARK -> if (isPersian) "تاریک" else "Dark"
                        AppPreferences.THEME_LIGHT -> if (isPersian) "روشن" else "Light"
                        else -> if (isPersian) "خودکار" else "Auto"
                    },
                    onClick = onCycleTheme
                )

                SettingsActionRow(
                    icon = Icons.Rounded.Palette,
                    title = if (isPersian) "تم فصلی" else "Seasonal Accent",
                    actionLabel = when (seasonTheme) {
                        AppPreferences.SEASON_AUTO -> if (isPersian) "خودکار" else "Auto"
                        AppPreferences.SEASON_SPRING -> if (isPersian) "بهار" else "Spring"
                        AppPreferences.SEASON_SUMMER -> if (isPersian) "تابستان" else "Summer"
                        AppPreferences.SEASON_AUTUMN -> if (isPersian) "پاییز" else "Autumn"
                        AppPreferences.SEASON_WINTER -> if (isPersian) "زمستان" else "Winter"
                        else -> if (isPersian) "پیش‌فرض" else "Default"
                    },
                    onClick = onCycleSeason
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                SettingsSwitchRow(
                    icon = if (alertsEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                    title = if (isPersian) "هشدارهای پس‌زمینه" else "Background Alerts",
                    checked = alertsEnabled,
                    onCheckedChange = { onToggleAlerts() }
                )

                SettingsSwitchRow(
                    icon = Icons.Rounded.Schedule,
                    title = if (isPersian) "خلاصه صبحگاهی (۷ صبح)" else "Morning Summary (7 AM)",
                    checked = morningEnabled,
                    onCheckedChange = { onToggleMorning() }
                )

                SettingsSwitchRow(
                    icon = Icons.Rounded.PushPin,
                    title = if (isPersian) "نمایش دما در نوار وضعیت" else "Status Bar Temperature",
                    checked = statusBarEnabled,
                    onCheckedChange = { onToggleStatusBar() }
                )

                if (favorites.isNotEmpty()) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isPersian) "شهر پیش‌فرض ویجت" else "Default Widget City",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(favorites, key = { it.key }) { city ->
                            val isSelected = if (widgetCityKey.isBlank()) {
                                city.key == favorites.firstOrNull()?.key
                            } else {
                                city.key == widgetCityKey
                            }
                            GlassButton(
                                onClick = { onSelectWidgetCity(city) },
                                shape = RoundedCornerShape(50),
                                accentColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = city.name,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                GlassButton(
                    onClick = {
                        onDismiss()
                        onOpenCloudSync()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudSync,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "همگام‌سازی ابری (Cloud Sync)" else "Cloud Sync",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    actionLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium)
        }
        GlassButton(
            onClick = onClick,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(actionLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
