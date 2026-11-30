package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AgroStrings
import com.example.core.i18n.DataSourceMode
import com.example.data.model.FarmerProfile
import com.example.data.model.IrrigationLog
import com.example.data.model.ReportGranularity
import com.example.data.model.SensorReading
import com.example.data.model.SensorType
import com.example.ui.components.AgroBarChart
import com.example.ui.components.AgroSparklineChart
import com.example.ui.components.localizedTitle

@Composable
fun ReportsHistoryScreen(
    strings: AgroStrings,
    profile: FarmerProfile?,
    dataSourceMode: DataSourceMode,
    sensors: List<SensorReading>,
    irrigationLogs: List<IrrigationLog>
) {
    val context = LocalContext.current
    var granularity by remember { mutableStateOf(ReportGranularity.REALTIME_24H) }

    val soilSensor = sensors.firstOrNull { it.type == SensorType.SOIL_MOISTURE }
    val tempSensor = sensors.firstOrNull { it.type == SensorType.TEMPERATURE }
    val rainSensor = sensors.firstOrNull { it.type == SensorType.RAINFALL }

    fun SensorReading?.seriesFor(g: ReportGranularity): List<Float> = when (g) {
        ReportGranularity.REALTIME_24H -> this?.history24h.orEmpty()
        ReportGranularity.DAILY_7D -> this?.daily7d.orEmpty()
        ReportGranularity.WEEKLY_4W -> this?.weekly4w.orEmpty()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("reports_history_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportGranularity.entries.forEach { g ->
                    val label = when (g) {
                        ReportGranularity.REALTIME_24H -> "Real-Time 24h"
                        ReportGranularity.DAILY_7D -> "Daily 7d"
                        ReportGranularity.WEEKLY_4W -> "Weekly 4w"
                    }
                    FilterChip(
                        selected = granularity == g,
                        onClick = { granularity = g },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("report_gran_${g.name}")
                    )
                }
            }
        }

        // Share Report Button
        item {
            Button(
                onClick = {
                    val reportText = buildString {
                        appendLine("Agro Chitties Farm Report (${dataSourceMode.name})")
                        appendLine("Farm: ${profile?.farmName ?: "My Farm"} (${profile?.regionName ?: ""})")
                        appendLine("Crop: ${profile?.primaryCrop ?: "Paddy"} • Area: ${profile?.landAreaAcres ?: 3.5} acres")
                        sensors.forEach { s ->
                            val v = s.value?.let { String.format("%.1f %s", it, s.unit) } ?: "Unavailable"
                            appendLine("- ${s.type.localizedTitle(strings)}: $v")
                        }
                        appendLine("Irrigation Events Logged: ${irrigationLogs.size} (${irrigationLogs.sumOf { it.waterLiters }.toInt()} L total)")
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Agro Chitties Farm Report")
                        putExtra(Intent.EXTRA_TEXT, reportText)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Farm Report"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("share_report_btn")
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Share Farm Report")
            }
        }

        // Soil Moisture Trend
        item {
            ReportChartCard(
                title = "${strings.sensorSoilMoisture} (${soilSensor?.unit ?: "%"})",
                points = soilSensor.seriesFor(granularity),
                emptyLabel = strings.unavailableLabel
            ) { pts ->
                AgroSparklineChart(
                    points = pts,
                    lineColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
            }
        }

        // Temperature Trend
        item {
            ReportChartCard(
                title = "${strings.sensorTemp} (${tempSensor?.unit ?: "°C"})",
                points = tempSensor.seriesFor(granularity),
                emptyLabel = strings.unavailableLabel
            ) { pts ->
                AgroSparklineChart(
                    points = pts,
                    lineColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
            }
        }

        // Rainfall Bar Chart
        item {
            ReportChartCard(
                title = "${strings.sensorRainfall} (${rainSensor?.unit ?: "mm"})",
                points = rainSensor.seriesFor(granularity),
                emptyLabel = strings.unavailableLabel
            ) { pts ->
                AgroBarChart(
                    values = pts,
                    labels = pts.indices.map { "${it + 1}" },
                    barColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Water Consumption Summary
        item {
            val totalLiters = irrigationLogs.sumOf { it.waterLiters }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Water Consumption Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${irrigationLogs.size} irrigation events • ${totalLiters.toInt()} L delivered",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportChartCard(
    title: String,
    points: List<Float>,
    emptyLabel: String,
    content: @Composable (List<Float>) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            if (points.size >= 2) {
                content(points)
            } else {
                Text(
                    text = "$emptyLabel — Connect LoRa Gateway or switch to Demo Mode.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
