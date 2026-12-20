package com.abohava.weather.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar

private val PureBlackScheme = darkColorScheme(
    primary = Color(0xFF64B5F6),
    onPrimary = Color(0xFF001D35),
    primaryContainer = Color(0xFF0B1F33),
    onPrimaryContainer = Color(0xFFE3F2FD),
    secondary = Color(0xFF90CAF9),
    onSecondary = Color(0xFF001D35),
    secondaryContainer = Color(0xFF111820),
    onSecondaryContainer = Color(0xFFE0E6ED),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF141418),
    onSurfaceVariant = Color(0xFFB8C0CC)
)

private val DefaultLightColors = lightColorScheme(
    primary = Color(0xFF006399),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDE5FF),
    onPrimaryContainer = Color(0xFF001D32),
    secondary = Color(0xFF51606F),
    onSecondary = Color.White,
    background = Color(0xFFF6FAFE),
    onBackground = Color(0xFF181C20),
    surface = Color(0xFFF6FAFE),
    onSurface = Color(0xFF181C20),
    surfaceVariant = Color(0xFFDDE3EA),
    onSurfaceVariant = Color(0xFF41474E)
)

private fun seasonalPureBlack(primary: Color, container: Color): ColorScheme =
    PureBlackScheme.copy(
        primary = primary,
        primaryContainer = container,
        background = Color(0xFF000000),
        surface = Color(0xFF000000),
        surfaceVariant = Color(0xFF121216)
    )

private fun resolveSeasonKey(season: String): String {
    if (season != "auto") return season
    return when (Calendar.getInstance().get(Calendar.MONTH)) {
        Calendar.MARCH, Calendar.APRIL, Calendar.MAY -> "spring"
        Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> "summer"
        Calendar.SEPTEMBER, Calendar.OCTOBER, Calendar.NOVEMBER -> "autumn"
        else -> "winter"
    }
}

@Composable
fun AbOHavaTheme(
    darkTheme: Boolean = true,
    seasonTheme: String = "default",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val activeSeason = if (seasonTheme == "default") "default" else resolveSeasonKey(seasonTheme)
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme && activeSeason == "spring" -> seasonalPureBlack(Color(0xFF81C784), Color(0xFF102A12))
        darkTheme && activeSeason == "summer" -> seasonalPureBlack(Color(0xFFFFB74D), Color(0xFF2B1A08))
        darkTheme && activeSeason == "autumn" -> seasonalPureBlack(Color(0xFFFFAB91), Color(0xFF2A140C))
        darkTheme && activeSeason == "winter" -> seasonalPureBlack(Color(0xFF81D4FA), Color(0xFF08202D))
        darkTheme -> PureBlackScheme
        else -> DefaultLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
