package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FarmerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val farmerName: String = "",
    val email: String? = null,
    val phoneNumber: String? = null,
    val farmName: String = "Green Valley Farm",
    val regionName: String = "Thanjavur, Tamil Nadu",
    val latitude: Double = 10.7870,
    val longitude: Double = 79.1378,
    val landAreaAcres: Double = 3.5,
    val soilType: String = "Alluvial",
    val primaryCrop: String = "Paddy (Rice)",
    val growthStage: String = "VEGETATIVE",
    val preferredLanguage: String = "en",
    val gatewayUrl: String? = null,
    val loraNodeId: String? = "LORA-NODE-01",
    val autoIrrigationEnabled: Boolean = true,
    val soilMoistureThresholdPct: Double = 38.0,
    val lowBatteryAlertPct: Double = 20.0,
    val alertsMoisture: Boolean = true,
    val alertsWeather: Boolean = true,
    val alertsFertilizer: Boolean = true,
    val alertsSolar: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mapOf<String, Any?>(
            "userId" to uid,
            "farmerName" to farmerName.ifBlank { "Farmer" }.take(60),
            "email" to email?.takeIf { it.isNotBlank() }?.take(120),
            "phoneNumber" to phoneNumber?.takeIf { it.isNotBlank() }?.take(20),
            "farmName" to farmName.ifBlank { "My Farm" }.take(80),
            "regionName" to regionName.ifBlank { "Thanjavur, Tamil Nadu" }.take(80),
            "latitude" to latitude.coerceIn(-90.0, 90.0),
            "longitude" to longitude.coerceIn(-180.0, 180.0),
            "landAreaAcres" to landAreaAcres.coerceIn(0.1, 10000.0),
            "soilType" to soilType.ifBlank { "Alluvial" }.take(40),
            "primaryCrop" to primaryCrop.ifBlank { "Paddy (Rice)" }.take(50),
            "growthStage" to growthStage.ifBlank { "VEGETATIVE" }.take(30),
            "preferredLanguage" to preferredLanguage.ifBlank { "en" }.take(10),
            "gatewayUrl" to gatewayUrl?.takeIf { it.isNotBlank() }?.take(200),
            "loraNodeId" to loraNodeId?.takeIf { it.isNotBlank() }?.take(64),
            "autoIrrigationEnabled" to autoIrrigationEnabled,
            "soilMoistureThresholdPct" to soilMoistureThresholdPct.coerceIn(5.0, 95.0),
            "lowBatteryAlertPct" to lowBatteryAlertPct.coerceIn(5.0, 50.0),
            "alertsMoisture" to alertsMoisture,
            "alertsWeather" to alertsWeather,
            "alertsFertilizer" to alertsFertilizer,
            "alertsSolar" to alertsSolar,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class IoTDevice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val deviceType: String = "WATER_PUMP",
    val loraNodeId: String = "LORA-NODE-01",
    val operatingMode: String = "MANUAL",
    val desiredStateOn: Boolean = false,
    val reportedStateOn: Boolean = false,
    val connectionStatus: String = "DEMO",
    val powerWatts: Double = 0.0,
    val lastCommandNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mapOf<String, Any?>(
            "userId" to uid,
            "name" to name.ifBlank { "Device" }.take(60),
            "deviceType" to deviceType,
            "loraNodeId" to loraNodeId.ifBlank { "LORA-NODE-01" }.take(64),
            "operatingMode" to operatingMode,
            "desiredStateOn" to desiredStateOn,
            "reportedStateOn" to reportedStateOn,
            "connectionStatus" to connectionStatus,
            "powerWatts" to powerWatts.coerceIn(0.0, 50000.0),
            "lastCommandNote" to lastCommandNote?.takeIf { it.isNotBlank() }?.take(160),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class IrrigationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cropName: String = "",
    val zoneName: String = "",
    val triggerSource: String = "AUTOMATIC",
    val actionTaken: String = "STARTED",
    val durationMinutes: Long = 0L,
    val waterLiters: Double = 0.0,
    val soilMoistureBeforePct: Double = 0.0,
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "cropName" to cropName.ifBlank { "Crop" }.take(60),
        "zoneName" to zoneName.ifBlank { "Main Zone" }.take(60),
        "triggerSource" to triggerSource,
        "actionTaken" to actionTaken,
        "durationMinutes" to durationMinutes.coerceIn(0L, 1440L),
        "waterLiters" to waterLiters.coerceIn(0.0, 1000000.0),
        "soilMoistureBeforePct" to soilMoistureBeforePct.coerceIn(0.0, 100.0),
        "reason" to reason.ifBlank { "Irrigation event" }.take(200),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SensorSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sourceType: String = "DEMO_SAMPLE",
    val temperatureC: Double = 0.0,
    val humidityPct: Double = 0.0,
    val soilMoisturePct: Double = 0.0,
    val soilTempC: Double = 0.0,
    val rainfallMm: Double = 0.0,
    val pressureHpa: Double = 1013.0,
    val waterLevelPct: Double = 0.0,
    val waterFlowLpm: Double = 0.0,
    val lightLux: Double = 0.0,
    val solarVoltageV: Double = 0.0,
    val solarCurrentA: Double = 0.0,
    val batteryVoltageV: Double = 0.0,
    val rssiDbm: Long = -80L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "sourceType" to sourceType,
        "temperatureC" to temperatureC.coerceIn(-30.0, 70.0),
        "humidityPct" to humidityPct.coerceIn(0.0, 100.0),
        "soilMoisturePct" to soilMoisturePct.coerceIn(0.0, 100.0),
        "soilTempC" to soilTempC.coerceIn(-20.0, 70.0),
        "rainfallMm" to rainfallMm.coerceIn(0.0, 1000.0),
        "pressureHpa" to pressureHpa.coerceIn(800.0, 1150.0),
        "waterLevelPct" to waterLevelPct.coerceIn(0.0, 100.0),
        "waterFlowLpm" to waterFlowLpm.coerceIn(0.0, 5000.0),
        "lightLux" to lightLux.coerceIn(0.0, 200000.0),
        "solarVoltageV" to solarVoltageV.coerceIn(0.0, 100.0),
        "solarCurrentA" to solarCurrentA.coerceIn(0.0, 100.0),
        "batteryVoltageV" to batteryVoltageV.coerceIn(0.0, 100.0),
        "rssiDbm" to rssiDbm.coerceIn(-150L, 0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class FarmAlert(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "SOIL_MOISTURE",
    val severity: String = "INFO",
    val title: String = "",
    val message: String = "",
    val acknowledged: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "category" to category,
        "severity" to severity,
        "title" to title.ifBlank { "Farm Notice" }.take(100),
        "message" to message.ifBlank { "Check field status" }.take(400),
        "acknowledged" to acknowledged,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CropPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cropName: String = "",
    val season: String = "CURRENT",
    val landAreaAcres: Double = 1.0,
    val expectedYieldPerAcreKg: Double = 0.0,
    val estimatedTotalProfitInr: Double = 0.0,
    val confidenceScore: Double = 0.75,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mapOf<String, Any?>(
            "userId" to uid,
            "cropName" to cropName.ifBlank { "Crop" }.take(60),
            "season" to season,
            "landAreaAcres" to landAreaAcres.coerceIn(0.1, 10000.0),
            "expectedYieldPerAcreKg" to expectedYieldPerAcreKg.coerceIn(0.0, 200000.0),
            "estimatedTotalProfitInr" to estimatedTotalProfitInr.coerceIn(-10000000.0, 100000000.0),
            "confidenceScore" to confidenceScore.coerceIn(0.0, 1.0),
            "notes" to notes?.takeIf { it.isNotBlank() }?.take(400),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}
