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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AgroStrings
import com.example.data.model.CropPlan
import com.example.data.model.CropSpec
import com.example.data.model.ProfitEstimation
import com.example.ui.components.AgroBarChart
import com.example.ui.components.SectionHeader

@Composable
fun YieldProfitScreen(
    strings: AgroStrings,
    allCrops: List<CropSpec>,
    selectedCrop: CropSpec,
    initialAcres: Double,
    estimate: ProfitEstimation?,
    savedPlans: List<CropPlan>,
    saveMessage: String?,
    onSelectCrop: (CropSpec, Double) -> Unit,
    onCalculate: (CropSpec, Double, Double) -> Unit,
    onSavePlan: () -> Unit,
    onAskAiAboutCrop: (String) -> Unit
) {
    var acresText by remember(initialAcres) { mutableStateOf(initialAcres.toString()) }
    var priceText by remember(selectedCrop.id) { mutableStateOf(selectedCrop.defaultMarketPricePerKgInr.toString()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("yield_profit_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Select Crop to Estimate",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allCrops, key = { it.id }) { crop ->
                    FilterChip(
                        selected = crop.id == selectedCrop.id,
                        onClick = {
                            val acres = acresText.toDoubleOrNull() ?: initialAcres
                            priceText = crop.defaultMarketPricePerKgInr.toString()
                            onSelectCrop(crop, acres)
                        },
                        label = { Text(crop.name) },
                        modifier = Modifier.testTag("profit_crop_chip_${crop.id}")
                    )
                }
            }
        }

        // Inputs: Land Area & Local Market Price
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = acresText,
                            onValueChange = { acresText = it },
                            label = { Text("Land Area (Acres)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profit_acres_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text("Market Price (₹/kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profit_price_input"),
                            singleLine = true
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val acres = acresText.toDoubleOrNull()?.coerceIn(0.1, 10000.0) ?: initialAcres
                            val price = priceText.toDoubleOrNull()?.coerceAtLeast(0.5) ?: selectedCrop.defaultMarketPricePerKgInr
                            onCalculate(selectedCrop, acres, price)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculate_profit_btn")
                    ) {
                        Text(strings.calculateProfitBtn)
                    }
                }
            }
        }

        // Breakdown Card
        if (estimate != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${estimate.cropName} (${estimate.landAreaAcres} acres)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Expected Yield / Acre", style = MaterialTheme.typography.labelMedium)
                                Text("${estimate.expectedYieldPerAcreKg.toInt()} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Total Expected Yield", style = MaterialTheme.typography.labelMedium)
                                Text("${estimate.totalExpectedYieldKg.toInt()} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(10.dp))

                        ExpenseRow("Cultivation Expenses", estimate.cultivationExpensesInr)
                        ExpenseRow("Fertilizer Expenses", estimate.fertilizerExpensesInr)
                        ExpenseRow("Irrigation Expenses", estimate.irrigationExpensesInr)
                        ExpenseRow("Total Estimated Expenses", estimate.totalExpensesInr, bold = true)

                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))

                        ExpenseRow("Estimated Market Revenue", estimate.estimatedRevenueInr, bold = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Estimated Net Profit",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹${estimate.estimatedProfitInr.toInt()}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (estimate.estimatedProfitInr >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        AgroBarChart(
                            values = listOf(
                                estimate.totalExpensesInr.toFloat(),
                                estimate.estimatedRevenueInr.toFloat(),
                                estimate.estimatedProfitInr.coerceAtLeast(0.0).toFloat()
                            ),
                            labels = listOf("Expense", "Revenue", "Profit"),
                            barColor = MaterialTheme.colorScheme.primary
                        )

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = estimate.assumptionsNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.profitDisclaimer,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onSavePlan,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_crop_plan_btn")
                            ) {
                                Text(strings.savePlanBtn)
                            }
                            OutlinedButton(
                                onClick = {
                                    onAskAiAboutCrop(
                                        "If I plant ${estimate.cropName} on ${estimate.landAreaAcres} acres of my land, how much yield and profit can I expect?"
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ask_ai_yield_btn")
                            ) {
                                Text("Ask AI")
                            }
                        }

                        if (!saveMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(saveMessage, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        if (savedPlans.isNotEmpty()) {
            item {
                SectionHeader(title = "Saved Farm Crop Plans")
            }
            items(savedPlans, key = { it.id }) { plan ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.cropName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${plan.landAreaAcres} acres • ${plan.season}", style = MaterialTheme.typography.bodyMedium)
                        }
                        Column {
                            Text("₹${plan.estimatedTotalProfitInr.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("${plan.expectedYieldPerAcreKg.toInt()} kg/ac", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseRow(label: String, amountInr: Double, bold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = "₹${amountInr.toInt()}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}
