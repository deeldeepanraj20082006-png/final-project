package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AgroStrings
import com.example.data.model.CropRecommendation
import com.example.data.model.FarmerProfile
import com.example.data.model.SeasonTarget
import com.example.data.repository.AiCropPredictionInsight
import com.example.ui.components.SectionHeader
import com.example.ui.viewmodel.UiState

@Composable
fun CropPredictionScreen(
    strings: AgroStrings,
    profile: FarmerProfile?,
    selectedSeason: SeasonTarget,
    recommendations: List<CropRecommendation>,
    comparedCropIds: Set<String>,
    aiInsightState: UiState<AiCropPredictionInsight>?,
    onSelectSeason: (SeasonTarget) -> Unit,
    onToggleCompare: (String) -> Unit,
    onAnalyzeWithAi: () -> Unit,
    onEstimateProfit: (CropRecommendation) -> Unit
) {
    val compared = recommendations.filter { comparedCropIds.contains(it.crop.id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("crop_prediction_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Season Target Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeasonTarget.entries.forEach { season ->
                    val label = when (season) {
                        SeasonTarget.CURRENT -> strings.currentSeason
                        SeasonTarget.UPCOMING -> strings.upcomingSeason
                        SeasonTarget.FUTURE -> strings.futureSeason
                    }
                    FilterChip(
                        selected = season == selectedSeason,
                        onClick = { onSelectSeason(season) },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("season_chip_${season.name}")
                    )
                }
            }
        }

        // AI Agronomist Deep Analysis Button & Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gemini AI Agronomist Insight",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Soil: ${profile?.soilType ?: "Alluvial"} • Area: ${profile?.landAreaAcres ?: 3.5} acres",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Button(
                            onClick = onAnalyzeWithAi,
                            enabled = aiInsightState !is UiState.Loading,
                            modifier = Modifier.testTag("analyze_crops_ai_btn")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.predictCropsBtn)
                        }
                    }

                    when (aiInsightState) {
                        UiState.Loading -> {
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Generating seasonal AI recommendation...")
                            }
                        }
                        is UiState.Success -> {
                            val insight = aiInsightState.data
                            Spacer(Modifier.height(10.dp))
                            Text(insight.topCropSummary, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text("Sowing: ${insight.sowingAdvice}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("Irrigation: ${insight.irrigationAdvice}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("Risk Watch: ${insight.riskWatch}", style = MaterialTheme.typography.bodyMedium)
                        }
                        is UiState.Error -> {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = aiInsightState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        null -> {}
                    }
                }
            }
        }

        // Side-by-side Crop Comparison
        if (compared.size >= 2) {
            item {
                SectionHeader(title = "${strings.compareCrops} (${compared.size})")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    compared.forEach { item ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = item.crop.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text("${(item.confidenceScore * 100).toInt()}% fit", style = MaterialTheme.typography.labelMedium)
                                Text("${item.crop.growthDurationDays} days", style = MaterialTheme.typography.labelMedium)
                                Text("${item.expectedYieldPerAcreKg.toInt()} kg/ac", style = MaterialTheme.typography.labelMedium)
                                Text(item.crop.waterRequirementMm, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Ranked Recommendations
        item {
            SectionHeader(title = "Suitable Crops Ranked")
        }

        items(recommendations, key = { it.crop.id }) { rec ->
            val isCompared = comparedCropIds.contains(rec.crop.id)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                    .testTag("crop_rec_card_${rec.crop.id}"),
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
                                text = rec.crop.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sowing: ${rec.crop.sowingPeriod} • ${rec.crop.growthDurationDays} days",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "${(rec.confidenceScore * 100).toInt()}% Fit",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { rec.confidenceScore.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(MaterialTheme.shapes.small)
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Temp: ${rec.crop.minTempC.toInt()}–${rec.crop.maxTempC.toInt()}°C", style = MaterialTheme.typography.labelMedium)
                        Text("Water: ${rec.crop.waterRequirementMm}", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Yield/Acre: ${rec.expectedYieldPerAcreKg.toInt()} kg", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text("Est. Total: ${rec.estimatedProductionKg.toInt()} kg", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(Modifier.height(8.dp))
                    rec.reasons.forEach { reason ->
                        Text("• $reason", style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = isCompared,
                            onClick = { onToggleCompare(rec.crop.id) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isCompared) Icons.Default.CheckCircle else Icons.Default.CompareArrows,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = { Text(if (isCompared) "Comparing" else strings.compareCrops) }
                        )
                        Surface(
                            modifier = Modifier
                                .clickable { onEstimateProfit(rec) }
                                .testTag("estimate_profit_${rec.crop.id}"),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = strings.navYieldProfit,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
