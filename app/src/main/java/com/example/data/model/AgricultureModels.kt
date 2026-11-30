package com.example.data.model

import com.example.core.i18n.DataSourceMode

enum class SensorType {
    TEMPERATURE,
    HUMIDITY,
    SOIL_MOISTURE,
    SOIL_TEMPERATURE,
    RAINFALL,
    ATMOSPHERIC_PRESSURE,
    WATER_LEVEL,
    WATER_FLOW,
    LIGHT_INTENSITY,
    LORA_SIGNAL
}

enum class SensorStatus {
    NORMAL,
    LOW,
    HIGH,
    UNAVAILABLE
}

data class SensorReading(
    val type: SensorType,
    val value: Double?,
    val unit: String,
    val status: SensorStatus,
    val connected: Boolean,
    val sourceMode: DataSourceMode,
    val lastUpdatedLabel: String,
    val history24h: List<Float>,
    val daily7d: List<Float>,
    val weekly4w: List<Float>
)

data class SolarTelemetry(
    val panelVoltageV: Double?,
    val panelCurrentA: Double?,
    val solarPowerW: Double?,
    val batteryVoltageV: Double?,
    val batteryPercent: Double?,
    val chargingStatus: String,
    val estimatedRuntimeHours: Double?,
    val loadPowerW: Double?,
    val systemEnergyStatus: String,
    val bmsSpecsAvailable: Boolean,
    val batterySpecNote: String,
    val sourceMode: DataSourceMode,
    val generationHistory24h: List<Float>
)

data class DailyWeatherPoint(
    val dateLabel: String,
    val tempMaxC: Double,
    val tempMinC: Double,
    val rainSumMm: Double
)

data class WeatherForecast(
    val locationName: String,
    val currentTempC: Double?,
    val currentHumidityPct: Double?,
    val currentRainMm: Double?,
    val pressureHpa: Double?,
    val solarRadiationWm2: Double?,
    val dailyForecasts: List<DailyWeatherPoint>,
    val fetchedAtLabel: String,
    val liveWeatherAvailable: Boolean,
    val errorNote: String? = null
)

enum class SeasonTarget {
    CURRENT,
    UPCOMING,
    FUTURE
}

enum class CropGrowthStage(val displayLabel: String) {
    SOWING("Sowing & Germination"),
    VEGETATIVE("Vegetative Growth"),
    FLOWERING("Flowering & Panicle"),
    FRUITING("Grain Filling / Fruiting"),
    HARVESTING("Maturation & Harvest")
}

data class CropSpec(
    val id: String,
    val name: String,
    val seasons: List<String>,
    val minTempC: Double,
    val maxTempC: Double,
    val minRainfallMm: Double,
    val maxRainfallMm: Double,
    val optimalSoils: List<String>,
    val growthDurationDays: Int,
    val sowingPeriod: String,
    val waterRequirementMm: String,
    val idealSoilMoistureRange: ClosedFloatingPointRange<Double>,
    val baseYieldPerAcreKg: Double,
    val defaultMarketPricePerKgInr: Double,
    val cultivationCostPerAcreInr: Double,
    val fertilizerCostPerAcreInr: Double,
    val irrigationCostPerAcreInr: Double,
    val stageFertilizerGuide: Map<CropGrowthStage, String>,
    val pestRiskGuide: String
)

data class CropRecommendation(
    val crop: CropSpec,
    val seasonTarget: SeasonTarget,
    val matchScore: Double,
    val confidenceScore: Double,
    val expectedYieldPerAcreKg: Double,
    val estimatedProductionKg: Double,
    val reasons: List<String>,
    val aiExplanation: String? = null
)

data class ProfitEstimation(
    val cropName: String,
    val landAreaAcres: Double,
    val expectedYieldPerAcreKg: Double,
    val totalExpectedYieldKg: Double,
    val marketPricePerKgInr: Double,
    val cultivationExpensesInr: Double,
    val fertilizerExpensesInr: Double,
    val irrigationExpensesInr: Double,
    val totalExpensesInr: Double,
    val estimatedRevenueInr: Double,
    val estimatedProfitInr: Double,
    val assumptionsNote: String
)

data class IrrigationEvaluation(
    val decisionNeeded: Boolean,
    val headline: String,
    val explanation: String,
    val recommendedDurationMin: Int,
    val soilMoisturePct: Double?,
    val waterLevelPct: Double?,
    val rainExpectedMm24h: Double?
)

data class RegionPreset(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val dominantSoil: String
)

data class VoiceChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val timestampLabel: String,
    val streaming: Boolean = false
)

enum class ReportGranularity {
    REALTIME_24H,
    DAILY_7D,
    WEEKLY_4W
}
