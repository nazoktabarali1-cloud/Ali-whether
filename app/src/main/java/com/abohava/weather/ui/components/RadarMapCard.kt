package com.abohava.weather.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private data class RadarLayer(
    val overlayKey: String,
    val labelFa: String,
    val labelEn: String
)

private val radarLayers = listOf(
    RadarLayer("rain", "رادار بارش", "Radar / Rain"),
    RadarLayer("wind", "باد", "Wind"),
    RadarLayer("clouds", "ابر", "Clouds"),
    RadarLayer("temp", "دما", "Temp"),
    RadarLayer("pm2p5", "کیفیت هوا", "PM2.5")
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RadarMapSection(
    latitude: Double,
    longitude: Double,
    isPersian: Boolean
) {
    var selectedOverlay: String by remember { mutableStateOf("rain") }

    val mapUrl = remember(latitude, longitude, selectedOverlay) {
        "https://embed.windy.com/embed2.html?lat=$latitude&lon=$longitude" +
            "&detailLat=$latitude&detailLon=$longitude&width=650&height=450" +
            "&zoom=7&level=surface&overlay=$selectedOverlay&product=ecmwf" +
            "&menu=&message=true&marker=true&calendar=now&pressure=&type=map&location=coordinates&metricWind=km%2Fh&metricTemp=%C2%B0C"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (isPersian) "نقشه و رادار زنده" else "Live Weather Radar & Map",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(radarLayers) { layer ->
                val isSelected = selectedOverlay == layer.overlayKey
                GlassButton(
                    onClick = { selectedOverlay = layer.overlayKey },
                    shape = RoundedCornerShape(50),
                    accentColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isPersian) layer.labelFa else layer.labelEn,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp
                    )
                }
            }
        }

        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            accentGlow = MaterialTheme.colorScheme.primary
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    factory = { context ->
                        WebView(context).apply {
                            webViewClient = WebViewClient()
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            loadUrl(mapUrl)
                        }
                    },
                    update = { webView ->
                        if (webView.url != mapUrl) {
                            webView.loadUrl(mapUrl)
                        }
                    }
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = "embed.windy.com",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
