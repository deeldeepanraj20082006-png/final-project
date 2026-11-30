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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import com.example.core.i18n.AppLanguage
import com.example.data.model.CropGrowthStage
import com.example.data.model.CropSpec
import com.example.data.model.FarmerProfile
import com.example.data.model.RegionPreset

@Composable
fun SettingsProfileScreen(
    language: AppLanguage,
    strings: AgroStrings,
    profile: FarmerProfile?,
    regionPresets: List<RegionPreset>,
    soilTypes: List<String>,
    crops: List<CropSpec>,
    onLanguageChange: (AppLanguage) -> Unit,
    onSaveProfile: (FarmerProfile) -> Unit,
    onSignOut: () -> Unit
) {
    val base = profile ?: FarmerProfile(preferredLanguage = language.code)
    var farmerName by remember(base.farmerName) { mutableStateOf(base.farmerName) }
    var phoneNumber by remember(base.phoneNumber) { mutableStateOf(base.phoneNumber.orEmpty()) }
    var farmName by remember(base.farmName) { mutableStateOf(base.farmName) }
    var acresText by remember(base.landAreaAcres) { mutableStateOf(base.landAreaAcres.toString()) }
    var selectedRegion by remember(base.regionName) { mutableStateOf(base.regionName) }
    var lat by remember(base.latitude) { mutableStateOf(base.latitude) }
    var lon by remember(base.longitude) { mutableStateOf(base.longitude) }
    var selectedSoil by remember(base.soilType) { mutableStateOf(base.soilType) }
    var selectedCrop by remember(base.primaryCrop) { mutableStateOf(base.primaryCrop) }
    var selectedStage by remember(base.growthStage) { mutableStateOf(base.growthStage) }
    var gatewayUrl by remember(base.gatewayUrl) { mutableStateOf(base.gatewayUrl.orEmpty()) }
    var loraNodeId by remember(base.loraNodeId) { mutableStateOf(base.loraNodeId ?: "LORA-NODE-01") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_profile_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language Switcher
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.chooseLanguageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppLanguage.entries, key = { it.code }) { lang ->
                            FilterChip(
                                selected = lang == language,
                                onClick = { onLanguageChange(lang) },
                                label = { Text("${lang.nativeName} (${lang.englishName})") },
                                modifier = Modifier.testTag("settings_lang_${lang.code}")
                            )
                        }
                    }
                }
            }
        }

        // Farmer & Land Profile Form
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Farmer & Land Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (!base.email.isNullOrBlank()) {
                        Text(
                            text = "Google Account: ${base.email}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = farmerName,
                        onValueChange = { farmerName = it },
                        label = { Text("Farmer Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Mobile Number (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = farmName,
                        onValueChange = { farmName = it },
                        label = { Text("Farm / Plot Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = acresText,
                        onValueChange = { acresText = it },
                        label = { Text("Land Area (Acres)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("District (Weather Forecast Location)", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(regionPresets, key = { it.name }) { preset ->
                            FilterChip(
                                selected = selectedRegion == preset.name,
                                onClick = {
                                    selectedRegion = preset.name
                                    lat = preset.latitude
                                    lon = preset.longitude
                                    selectedSoil = preset.dominantSoil
                                },
                                label = { Text(preset.name) }
                            )
                        }
                    }

                    Text("Soil Type", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(soilTypes) { soil ->
                            FilterChip(
                                selected = selectedSoil == soil,
                                onClick = { selectedSoil = soil },
                                label = { Text(soil) }
                            )
                        }
                    }

                    Text("Primary Crop", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(crops, key = { it.id }) { crop ->
                            FilterChip(
                                selected = selectedCrop == crop.name,
                                onClick = { selectedCrop = crop.name },
                                label = { Text(crop.name) }
                            )
                        }
                    }

                    Text("Growth Stage", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CropGrowthStage.entries) { st ->
                            FilterChip(
                                selected = selectedStage == st.name,
                                onClick = { selectedStage = st.name },
                                label = { Text(st.displayLabel) }
                            )
                        }
                    }
                }
            }
        }

        // ESP32 LoRa Gateway Integration Settings
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("ESP32 + LoRa Gateway Integration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Enter your internet-connected LoRa Gateway REST base URL (e.g., http://192.168.1.50 or https://gateway.yourdomain.com) to poll live telemetry and dispatch pump commands.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = gatewayUrl,
                        onValueChange = { gatewayUrl = it },
                        label = { Text("LoRa Gateway Endpoint URL") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = loraNodeId,
                        onValueChange = { loraNodeId = it },
                        label = { Text("ESP32 LoRa Node ID") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }

        // Save & Sign Out
        item {
            Button(
                onClick = {
                    val acres = acresText.toDoubleOrNull()?.coerceIn(0.1, 10000.0) ?: base.landAreaAcres
                    onSaveProfile(
                        base.copy(
                            farmerName = farmerName.ifBlank { "Farmer" },
                            phoneNumber = phoneNumber.ifBlank { null },
                            farmName = farmName.ifBlank { "My Farm" },
                            regionName = selectedRegion,
                            latitude = lat,
                            longitude = lon,
                            landAreaAcres = acres,
                            soilType = selectedSoil,
                            primaryCrop = selectedCrop,
                            growthStage = selectedStage,
                            preferredLanguage = language.code,
                            gatewayUrl = gatewayUrl.ifBlank { null },
                            loraNodeId = loraNodeId.ifBlank { "LORA-NODE-01" }
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_btn")
            ) {
                Text(strings.saveSettingsBtn, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.signOutBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}
