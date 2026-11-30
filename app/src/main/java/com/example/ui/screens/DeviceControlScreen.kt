package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Router
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AgroStrings
import com.example.core.i18n.DataSourceMode
import com.example.data.model.IoTDevice

@Composable
fun DeviceControlScreen(
    strings: AgroStrings,
    dataSourceMode: DataSourceMode,
    gatewayUrl: String?,
    devices: List<IoTDevice>,
    onToggleDevice: (IoTDevice, Boolean) -> Unit,
    onSetMode: (IoTDevice, String) -> Unit
) {
    var pendingConfirm by remember { mutableStateOf<Pair<IoTDevice, Boolean>?>(null) }

    if (pendingConfirm != null) {
        val (dev, targetOn) = pendingConfirm!!
        AlertDialog(
            onDismissRequest = { pendingConfirm = null },
            title = { Text(strings.confirmDeviceTitle) },
            text = {
                Text(
                    "${dev.name} (${dev.loraNodeId}) -> ${if (targetOn) "ON" else "OFF"}\n\n${strings.confirmDeviceAction}"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleDevice(dev, targetOn)
                        pendingConfirm = null
                    },
                    modifier = Modifier.testTag("confirm_device_dialog_btn")
                ) {
                    Text(strings.confirmBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingConfirm = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("device_control_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Router,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "ESP32 + LoRa Gateway Architecture",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Mobile App <-> Cloud / Internet <-> LoRa Gateway (Wi-Fi/4G) <--(up to ~15 km LoRa RF, subject to antenna, terrain & regulations)--> ESP32 Field Relays.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    val gwLabel = when {
                        dataSourceMode == DataSourceMode.DEMO_SAMPLE -> "Mode: Demonstration Control Sync (Cloud State)"
                        !gatewayUrl.isNullOrBlank() -> "Gateway Endpoint: $gatewayUrl"
                        else -> "Live Gateway URL not set (Commands queued in Cloud)"
                    }
                    Text(
                        text = gwLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        items(devices, key = { it.id }) { device ->
            val isOn = device.reportedStateOn
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                    .testTag("device_card_${device.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = device.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${device.loraNodeId} • ${device.powerWatts.toInt()} W • ${device.connectionStatus}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (isOn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = if (isOn) "RUNNING" else "STOPPED",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (!device.lastCommandNote.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = device.lastCommandNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = device.operatingMode == "MANUAL",
                                onClick = { onSetMode(device, "MANUAL") },
                                label = { Text(strings.manualMode) },
                                modifier = Modifier.testTag("device_manual_${device.id}")
                            )
                            FilterChip(
                                selected = device.operatingMode == "AUTOMATIC",
                                onClick = { onSetMode(device, "AUTOMATIC") },
                                label = { Text(strings.autoMode) },
                                modifier = Modifier.testTag("device_auto_${device.id}")
                            )
                        }

                        if (isOn) {
                            OutlinedButton(
                                onClick = { pendingConfirm = device to false },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.testTag("device_toggle_${device.id}")
                            ) {
                                Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.turnOff)
                            }
                        } else {
                            Button(
                                onClick = { pendingConfirm = device to true },
                                modifier = Modifier.testTag("device_toggle_${device.id}")
                            ) {
                                Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.turnOn)
                            }
                        }
                    }
                }
            }
        }
    }
}
