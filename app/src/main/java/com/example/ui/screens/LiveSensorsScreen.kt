package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AgroStrings
import com.example.core.i18n.DataSourceMode
import com.example.data.model.SensorReading
import com.example.ui.components.DataSourceBanner
import com.example.ui.components.SensorWidgetCard

@Composable
fun LiveSensorsScreen(
    strings: AgroStrings,
    dataSourceMode: DataSourceMode,
    gatewayNote: String?,
    sensors: List<SensorReading>,
    onSwitchMode: (DataSourceMode) -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenReports: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("live_sensors_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DataSourceBanner(
                mode = dataSourceMode,
                strings = strings,
                gatewayNote = gatewayNote,
                onSwitchMode = onSwitchMode
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRefresh,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sensors_refresh_btn")
                ) {
                    Text("Sync Gateway")
                }
                OutlinedButton(
                    onClick = onOpenReports,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sensors_reports_btn")
                ) {
                    Text(strings.navReportsHistory)
                }
            }
        }

        if (dataSourceMode == DataSourceMode.LIVE_GATEWAY && sensors.all { !it.connected }) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Connect Your ESP32 + LoRa Gateway",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "LoRa RF (~15 km target range depending on antenna, terrain, and regulations) bridges field ESP32 sensor nodes to an internet-connected Wi-Fi/4G LoRa Gateway. Configure your Gateway URL in Settings or switch to Demo Mode to inspect sample graphs.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = onOpenSettings) {
                            Text(strings.navSettingsProfile)
                        }
                    }
                }
            }
        }

        sensors.chunked(2).forEach { pair ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { sensor ->
                        SensorWidgetCard(
                            reading = sensor,
                            strings = strings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
