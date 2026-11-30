package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AgroStrings
import com.example.core.i18n.DataSourceMode
import com.example.data.model.FarmAlert
import com.example.data.model.FarmerProfile
import com.example.data.model.IrrigationEvaluation
import com.example.data.model.SensorReading
import com.example.data.model.SolarTelemetry
import com.example.data.model.WeatherForecast
import com.example.ui.components.DataSourceBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.SensorWidgetCard
import com.example.ui.navigation.AgroRoute

@Composable
fun HomeDashboardScreen(
    strings: AgroStrings,
    profile: FarmerProfile?,
    dataSourceMode: DataSourceMode,
    gatewayNote: String?,
    sensors: List<SensorReading>,
    weather: WeatherForecast?,
    solar: SolarTelemetry,
    irrigationEval: IrrigationEvaluation,
    alerts: List<FarmAlert>,
    isRefreshing: Boolean,
    onSwitchMode: (DataSourceMode) -> Unit,
    onRefresh: () -> Unit,
    onReadDashboardAloud: () -> Unit,
    onNavigate: (AgroRoute) -> Unit
) {
    val unackedAlerts = alerts.filter { !it.acknowledged }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Farm Header
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_farm_hero),
                            contentDescription = "Farm Overview Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.42f))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.farmName ?: strings.appTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = "${profile?.regionName ?: "Thanjavur, Tamil Nadu"} • ${profile?.landAreaAcres ?: 3.5} ac • ${profile?.primaryCrop ?: "Paddy"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                                    .testTag("dashboard_refresh_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh Telemetry",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (isRefreshing) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onReadDashboardAloud,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("read_dashboard_aloud_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.readAloudBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onNavigate(AgroRoute.VOICE_ASSISTANT) },
                            modifier = Modifier.testTag("open_voice_assistant_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(strings.tabVoice)
                        }
                    }
                }
            }
        }

        // Data source transparency banner
        item {
            DataSourceBanner(
                mode = dataSourceMode,
                strings = strings,
                gatewayNote = gatewayNote,
                onSwitchMode = onSwitchMode
            )
        }

        // Active Alerts Strip (if any unread)
        if (unackedAlerts.isNotEmpty()) {
            item {
                val topAlert = unackedAlerts.first()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(AgroRoute.NOTIFICATIONS) }
                        .testTag("dashboard_alert_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${topAlert.title} (${unackedAlerts.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = topAlert.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Live Weather Forecast Banner (Open-Meteo)
        if (weather != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = "Live Weather",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (weather.liveWeatherAvailable) {
                                        "Live Weather • ${weather.locationName}"
                                    } else {
                                        "Weather Forecast Offline"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (weather.liveWeatherAvailable) {
                                        "${weather.currentTempC ?: "--"}°C  •  Humidity ${weather.currentHumidityPct?.toInt() ?: "--"}%  •  Rain ${weather.currentRainMm ?: 0.0} mm"
                                    } else {
                                        weather.errorNote ?: "Tap refresh to fetch Open-Meteo weather"
                                    },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        if (weather.liveWeatherAvailable) {
                            Text(
                                text = weather.fetchedAtLabel,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        // Top 4 Key Sensors Grid
        item {
            SectionHeader(
                title = strings.navLiveSensors,
                actionLabel = "All (${sensors.size})",
                onActionClick = { onNavigate(AgroRoute.LIVE_SENSORS) }
            )
            Spacer(Modifier.height(8.dp))
            val topSensors = sensors.take(4)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                topSensors.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { sensor ->
                            SensorWidgetCard(
                                reading = sensor,
                                strings = strings,
                                onClick = { onNavigate(AgroRoute.LIVE_SENSORS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Smart Irrigation & Solar Quick Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AgroRoute.SMART_IRRIGATION) }
                        .testTag("dashboard_irrigation_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (irrigationEval.decisionNeeded) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = strings.navSmartIrrigation,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.navSmartIrrigation,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = irrigationEval.headline,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(AgroRoute.SOLAR_BATTERY) }
                        .testTag("dashboard_solar_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Default.SolarPower,
                            contentDescription = strings.navSolarBattery,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.navSolarBattery,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        val powerText = solar.solarPowerW?.let { "${String.format("%.1f", it)} W PV" } ?: strings.unavailableLabel
                        val battText = solar.batteryPercent?.let { "${it.toInt()}% Bat" }
                            ?: solar.batteryVoltageV?.let { "${String.format("%.1f", it)} V" }
                            ?: strings.unavailableLabel
                        Text(
                            text = "$powerText • $battText",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // All 12 App Modules Quick Access Grid
        item {
            SectionHeader(title = "All Smart Farm Modules")
            Spacer(Modifier.height(8.dp))
            val quickModules = AgroRoute.entries.filter { it != AgroRoute.HOME_DASHBOARD }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quickModules.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { route ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigate(route) }
                                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                                    .testTag("quick_nav_${route.route}"),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = route.icon,
                                        contentDescription = route.title(strings),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = route.title(strings),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
