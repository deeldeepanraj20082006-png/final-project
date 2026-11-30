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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AgroStrings
import com.example.data.model.FarmerProfile
import com.example.data.model.IrrigationEvaluation
import com.example.data.model.IrrigationLog
import com.example.ui.components.SectionHeader

@Composable
fun SmartIrrigationScreen(
    strings: AgroStrings,
    profile: FarmerProfile?,
    evaluation: IrrigationEvaluation,
    logs: List<IrrigationLog>,
    onToggleAutoIrrigation: (Boolean) -> Unit,
    onRunSmartCheck: () -> Unit,
    onManualOverride: () -> Unit
) {
    val autoEnabled = profile?.autoIrrigationEnabled ?: true
    val totalLiters = logs.sumOf { it.waterLiters }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("smart_irrigation_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Decision Engine Summary
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (evaluation.decisionNeeded) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (evaluation.decisionNeeded) Icons.Default.WaterDrop else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (evaluation.decisionNeeded) strings.irrigationNeeded else strings.irrigationSkipped,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = evaluation.headline,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = evaluation.explanation,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Soil: ${evaluation.soilMoisturePct?.let { "${it.toInt()}%" } ?: "--"}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Tank: ${evaluation.waterLevelPct?.let { "${it.toInt()}%" } ?: "--"}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "24h Rain: ${evaluation.rainExpectedMm24h?.let { "${String.format("%.1f", it)} mm" } ?: "--"}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Auto-Irrigation Toggle & Manual Override
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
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
                                text = strings.autoIrrigation,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Crop: ${profile?.primaryCrop ?: "Paddy"} (${profile?.growthStage ?: "VEGETATIVE"}) • Threshold ${profile?.soilMoistureThresholdPct?.toInt() ?: 38}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoEnabled,
                            onCheckedChange = onToggleAutoIrrigation,
                            modifier = Modifier.testTag("auto_irrigation_switch")
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRunSmartCheck,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("run_smart_irrigation_btn")
                        ) {
                            Text("Evaluate & Run")
                        }
                        OutlinedButton(
                            onClick = onManualOverride,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manual_override_irrigation_btn")
                        ) {
                            Text(strings.manualOverride)
                        }
                    }
                }
            }
        }

        // Consumption summary + History
        item {
            SectionHeader(
                title = "Irrigation History",
                actionLabel = "Total: ${totalLiters.toInt()} L"
            )
        }

        if (logs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No irrigation events recorded yet. Tap 'Evaluate & Run' or toggle a pump to record history.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${log.actionTaken} • ${log.zoneName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${log.waterLiters.toInt()} L",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${log.triggerSource} • ${log.durationMinutes} min • Soil before: ${log.soilMoistureBeforePct.toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = log.reason,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
