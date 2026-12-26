package com.abohava.weather.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

private data class RadarModel(
    val key: String,
    val label: String
)

private data class RadarLevel(
    val key: String,
    val labelFa: String,
    val labelEn: String
)

private val radarLayers = listOf(
    RadarLayer("rain", "رادار بارش", "Rain"),
    RadarLayer("wind", "باد", "Wind"),
    RadarLayer("gust", "تندباد", "Gusts"),
    RadarLayer("clouds", "ابر", "Clouds"),
    RadarLayer("temp", "دما", "Temp"),
    RadarLayer("dewpoint", "نقطه شبنم", "Dew Point"),
    RadarLayer("pressure", "فشار هوا", "Pressure"),
    RadarLayer("thunder", "رعد و برق", "Thunder"),
    RadarLayer("snow", "برف", "Snow"),
    RadarLayer("pm2p5", "کیفیت هوا", "PM2.5")
)

private val radarModels = listOf(
    RadarModel("ecmwf", "ECMWF"),
    RadarModel("gfs", "GFS"),
    RadarModel("icon", "ICON")
)

private val radarLevels = listOf(
    RadarLevel("surface", "سطح زمین", "Surface"),
    RadarLevel("850h", "ارتفاع ۱.۵km", "850h (~1.5km)"),
    RadarLevel("500h", "ارتفاع ۵.۵km", "500h (~5.5km)")
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RadarMapSection(
    latitude: Double,
    longitude: Double,
    isPersian: Boolean
) {
    val context = LocalContext.current

    var selectedOverlay: String by remember { mutableStateOf("rain") }
    var selectedModel: String by remember { mutableStateOf("ecmwf") }
    var selectedLevel: String by remember { mutableStateOf("surface") }
    var zoomLevel: Int by remember { mutableIntStateOf(7) }
    var isExpanded: Boolean by remember { mutableStateOf(false) }
    var isLoadingPage: Boolean by remember { mutableStateOf(true) }
    var loadProgress: Int by remember { mutableIntStateOf(0) }
    var reloadNonce: Int by remember { mutableIntStateOf(0) }

    val mapUrl = remember(latitude, longitude, selectedOverlay, selectedModel, selectedLevel, zoomLevel, reloadNonce) {
        "https://embed.windy.com/embed2.html?lat=$latitude&lon=$longitude" +
            "&detailLat=$latitude&detailLon=$longitude&width=650&height=450" +
            "&zoom=$zoomLevel&level=$selectedLevel&overlay=$selectedOverlay&product=$selectedModel" +
            "&menu=&message=true&marker=true&calendar=now&pressure=&type=map&location=coordinates" +
            "&metricWind=km%2Fh&metricTemp=%C2%B0C"
    }

    val externalUrl = remember(latitude, longitude, selectedOverlay, selectedModel, zoomLevel) {
        "https://www.windy.com/$latitude/$longitude?$selectedOverlay,$latitude,$longitude,$zoomLevel"
    }

    val activeLayerLabel = radarLayers.firstOrNull { it.overlayKey == selectedOverlay }
        ?.let { if (isPersian) it.labelFa else it.labelEn } ?: selectedOverlay

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Header + Quick Actions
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
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (isPersian) "رادار و نقشه زنده پیشرفته" else "Advanced Live Radar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassIconButton(
                    onClick = { isExpanded = !isExpanded },
                    size = 34.dp
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                        contentDescription = if (isPersian) "تغییر اندازه" else "Toggle size",
                        modifier = Modifier.size(16.dp)
                    )
                }
                GlassIconButton(
                    onClick = {
                        isLoadingPage = true
                        reloadNonce += 1
                    },
                    size = 34.dp
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = if (isPersian) "بارگذاری مجدد" else "Reload",
                        modifier = Modifier.size(16.dp)
                    )
                }
                GlassIconButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(externalUrl))
                            context.startActivity(intent)
                        }
                    },
                    size = 34.dp,
                    accentColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = if (isPersian) "بازکردن در مرورگر" else "Open in browser",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 10 Weather Layers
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

        // Forecast Model + Altitude Level Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(radarModels) { model ->
                    val isSelected = selectedModel == model.key
                    GlassButton(
                        onClick = { selectedModel = model.key },
                        shape = RoundedCornerShape(12.dp),
                        accentColor = if (isSelected) Color(0xFF4FC3F7) else Color.White,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = model.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Altitude Level row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(radarLevels) { level ->
                val isSelected = selectedLevel == level.key
                GlassButton(
                    onClick = { selectedLevel = level.key },
                    shape = RoundedCornerShape(12.dp),
                    accentColor = if (isSelected) Color(0xFF81C784) else Color.White,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isPersian) level.labelFa else level.labelEn,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // Map Container with Loading Bar and Zoom Overlay Controls
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            accentGlow = MaterialTheme.colorScheme.primary
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isExpanded) 560.dp else 380.dp),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        loadProgress = newProgress
                                        isLoadingPage = newProgress < 100
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        isLoadingPage = true
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoadingPage = false
                                    }
                                }
                                loadUrl(mapUrl)
                            }
                        },
                        update = { webView ->
                            if (webView.tag != mapUrl) {
                                webView.tag = mapUrl
                                webView.loadUrl(mapUrl)
                            }
                        }
                    )
                }

                if (isLoadingPage) {
                    LinearProgressIndicator(
                        progress = { (loadProgress.coerceIn(0, 100)) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = Color.Black.copy(alpha = 0.5f)
                    )
                }

                // Floating Zoom & Reset Controls
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GlassIconButton(
                        onClick = { zoomLevel = (zoomLevel + 1).coerceAtMost(12) },
                        enabled = zoomLevel < 12,
                        size = 34.dp
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Zoom in", modifier = Modifier.size(18.dp))
                    }
                    GlassIconButton(
                        onClick = { zoomLevel = (zoomLevel - 1).coerceAtLeast(4) },
                        enabled = zoomLevel > 4,
                        size = 34.dp
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", modifier = Modifier.size(18.dp))
                    }
                    GlassIconButton(
                        onClick = {
                            zoomLevel = 7
                            selectedLevel = "surface"
                            reloadNonce += 1
                        },
                        size = 34.dp,
                        accentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Reset view", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Info & Coordinates Bar
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isPersian) "لایه فعال: $activeLayerLabel" else "Active: $activeLayerLabel",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "${selectedModel.uppercase()} • $selectedLevel • Z$zoomLevel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "${String.format("%.3f", latitude)}, ${String.format("%.3f", longitude)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
