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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AgroStrings
import com.example.data.model.CropGrowthStage
import com.example.data.model.CropRecommendation
import com.example.data.model.CropSpec
import com.example.data.model.WeatherForecast
import com.example.ui.components.AgroBarChart
import com.example.ui.components.SectionHeader

@Composable
fun SeasonalRecommendationsScreen(
    strings: AgroStrings,
    allCrops: List<CropSpec>,
    selectedCrop: CropSpec,
    selectedStage: CropGrowthStage,
    weather: WeatherForecast?,
    recommendations: List<CropRecommendation>,
    onSelectCrop: (CropSpec) -> Unit,
    onSelectStage: (CropGrowthStage) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("seasonal_recommendations_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 7-Day Seasonal Weather Outlook
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Current & Upcoming 7-Day Weather",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    if (weather != null && weather.dailyForecasts.isNotEmpty()) {
                        val totalRain7d = weather.dailyForecasts.sumOf { it.rainSumMm }
                        Text(
                            text = "${weather.locationName}: ${weather.currentTempC ?: "--"}°C now • Forecast 7-day rain ${String.format("%.1f", totalRain7d)} mm",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        AgroBarChart(
                            values = weather.dailyForecasts.map { it.rainSumMm.toFloat() },
                            labels = weather.dailyForecasts.map { it.dateLabel },
                            barColor = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Text(
                            text = "Syncing Open-Meteo 7-day weather forecast for your farm region.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Crop & Growth Stage Selector
        item {
            SectionHeader(title = "Select Crop & Growth Stage")
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allCrops, key = { it.id }) { crop ->
                    FilterChip(
                        selected = crop.id == selectedCrop.id,
                        onClick = { onSelectCrop(crop) },
                        label = { Text(crop.name) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CropGrowthStage.entries) { stage ->
                    FilterChip(
                        selected = stage == selectedStage,
                        onClick = { onSelectStage(stage) },
                        label = { Text(stage.displayLabel) },
                        modifier = Modifier.testTag("stage_chip_${stage.name}")
                    )
                }
            }
        }

        // Stage-Specific Guidance Cards
        item {
            GuidanceCard(
                title = "Sowing & Seasonal Window",
                body = "Seasons: ${selectedCrop.seasons.joinToString(", ")}\nRecommended Sowing: ${selectedCrop.sowingPeriod}\nIdeal Soil Moisture: ${selectedCrop.idealSoilMoistureRange.start.toInt()}–${selectedCrop.idealSoilMoistureRange.endInclusive.toInt()}%"
            )
        }

        item {
            GuidanceCard(
                title = "Fertilizer & Nutrition (${selectedStage.displayLabel})",
                body = "${selectedCrop.stageFertilizerGuide[selectedStage] ?: "Follow local soil-test-based organic and mineral balance."}\n\nNote: Always match chemical dosages to your local Krishi Vigyan Kendra (KVK) soil test report."
            )
        }

        item {
            GuidanceCard(
                title = "Irrigation Schedule Guidance",
                body = "Total Crop Water Requirement: ${selectedCrop.waterRequirementMm}.\nAvoid irrigating right before forecasted rain (>8 mm). Monitor root-zone soil moisture before each cycle."
            )
        }

        item {
            GuidanceCard(
                title = "Pest & Disease Risk Watch",
                body = selectedCrop.pestRiskGuide
            )
        }

        item {
            SectionHeader(title = "Top Suitable Crops This Season")
            Spacer(Modifier.height(6.dp))
            recommendations.take(3).forEach { rec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(rec.crop.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("${(rec.confidenceScore * 100).toInt()}% match • ${rec.crop.growthDurationDays} days", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun GuidanceCard(title: String, body: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
