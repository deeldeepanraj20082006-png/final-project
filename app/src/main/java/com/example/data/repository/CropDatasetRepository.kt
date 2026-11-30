package com.example.data.repository

import com.example.data.model.CropGrowthStage
import com.example.data.model.CropRecommendation
import com.example.data.model.CropSpec
import com.example.data.model.ProfitEstimation
import com.example.data.model.RegionPreset
import com.example.data.model.SeasonTarget
import kotlin.math.abs

class CropDatasetRepository {

    val soilTypes: List<String> = listOf(
        "Alluvial",
        "Red Loam",
        "Black Cotton",
        "Clay Loam",
        "Sandy Loam"
    )

    val regionPresets: List<RegionPreset> = listOf(
        RegionPreset("Thanjavur, Tamil Nadu", 10.7870, 79.1378, "Alluvial"),
        RegionPreset("Coimbatore, Tamil Nadu", 11.0168, 76.9558, "Red Loam"),
        RegionPreset("Erode, Tamil Nadu", 11.3410, 77.7172, "Red Loam"),
        RegionPreset("Guntur, Andhra Pradesh", 16.3067, 80.4365, "Black Cotton"),
        RegionPreset("Warangal, Telangana", 17.9689, 79.5941, "Red Loam"),
        RegionPreset("Mandya, Karnataka", 12.5218, 76.8951, "Red Loam"),
        RegionPreset("Palakkad, Kerala", 10.7867, 76.6548, "Clay Loam"),
        RegionPreset("Nashik, Maharashtra", 19.9975, 73.7898, "Black Cotton"),
        RegionPreset("Ludhiana, Punjab", 30.9010, 75.8573, "Alluvial"),
        RegionPreset("Anand, Gujarat", 22.5645, 72.9289, "Sandy Loam"),
        RegionPreset("Bardhaman, West Bengal", 23.2324, 87.8615, "Alluvial"),
        RegionPreset("Cuttack, Odisha", 20.4625, 85.8830, "Alluvial")
    )

    val crops: List<CropSpec> = listOf(
        CropSpec(
            id = "paddy",
            name = "Paddy (Rice)",
            seasons = listOf("Kharif", "Rabi", "Samba / Thaladi"),
            minTempC = 20.0,
            maxTempC = 36.0,
            minRainfallMm = 800.0,
            maxRainfallMm = 2000.0,
            optimalSoils = listOf("Alluvial", "Clay Loam"),
            growthDurationDays = 125,
            sowingPeriod = "Jun–Jul (Kharif) or Sep–Oct (Rabi)",
            waterRequirementMm = "1,100 – 1,400 mm",
            idealSoilMoistureRange = 45.0..80.0,
            baseYieldPerAcreKg = 2300.0,
            defaultMarketPricePerKgInr = 24.0,
            cultivationCostPerAcreInr = 16500.0,
            fertilizerCostPerAcreInr = 4800.0,
            irrigationCostPerAcreInr = 4200.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Apply well-decomposed farmyard manure and green leaf manure during puddling; follow local soil-test recommendations.",
                CropGrowthStage.VEGETATIVE to "Monitor leaf greenness at active tillering; split nitrogen/organic top-dressing per state agriculture university guidelines.",
                CropGrowthStage.FLOWERING to "Maintain thin water film (2–5 cm) at panicle initiation; ensure potassium sufficiency based on soil test.",
                CropGrowthStage.FRUITING to "Avoid moisture stress during milk-grain filling; check for stem borer or brown plant hopper.",
                CropGrowthStage.HARVESTING to "Drain standing water 10–12 days before harvest when 80% panicles turn golden yellow."
            ),
            pestRiskGuide = "High humidity (>80%) increases rice blast and brown plant hopper risk; inspect field bunds weekly."
        ),
        CropSpec(
            id = "groundnut",
            name = "Groundnut",
            seasons = listOf("Kharif", "Rabi", "Zaid"),
            minTempC = 22.0,
            maxTempC = 35.0,
            minRainfallMm = 450.0,
            maxRainfallMm = 1100.0,
            optimalSoils = listOf("Red Loam", "Sandy Loam"),
            growthDurationDays = 105,
            sowingPeriod = "Jun–Jul or Dec–Jan",
            waterRequirementMm = "500 – 700 mm",
            idealSoilMoistureRange = 30.0..55.0,
            baseYieldPerAcreKg = 980.0,
            defaultMarketPricePerKgInr = 66.0,
            cultivationCostPerAcreInr = 14000.0,
            fertilizerCostPerAcreInr = 3500.0,
            irrigationCostPerAcreInr = 2900.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Rhizobium seed treatment improves root nodulation; ensure well-drained friable seedbed.",
                CropGrowthStage.VEGETATIVE to "Inter-cultivation and weeding at 20–25 days; avoid soil compaction before pegging.",
                CropGrowthStage.FLOWERING to "Calcium & sulphur support (gypsum at pegging) is key when guided by local soil test.",
                CropGrowthStage.FRUITING to "Maintain moderate moisture without waterlogging during pod development.",
                CropGrowthStage.HARVESTING to "Harvest when inner shell turns dark and 75% pods mature; dry pods thoroughly to <8% moisture."
            ),
            pestRiskGuide = "Warm dry spells favor leaf miner and thrips; prolonged wetness risks tikka leaf spot."
        ),
        CropSpec(
            id = "maize",
            name = "Maize (Corn)",
            seasons = listOf("Kharif", "Rabi", "Zaid"),
            minTempC = 18.0,
            maxTempC = 35.0,
            minRainfallMm = 450.0,
            maxRainfallMm = 1100.0,
            optimalSoils = listOf("Red Loam", "Alluvial", "Sandy Loam"),
            growthDurationDays = 100,
            sowingPeriod = "Jun–Jul or Oct–Nov",
            waterRequirementMm = "500 – 650 mm",
            idealSoilMoistureRange = 35.0..60.0,
            baseYieldPerAcreKg = 2600.0,
            defaultMarketPricePerKgInr = 22.5,
            cultivationCostPerAcreInr = 13500.0,
            fertilizerCostPerAcreInr = 4200.0,
            irrigationCostPerAcreInr = 2800.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Ridge-and-furrow planting prevents waterlogging and supports germination.",
                CropGrowthStage.VEGETATIVE to "Critical knee-high stage: apply organic compost / soil-test-based basal top-dress.",
                CropGrowthStage.FLOWERING to "Tasseling and silking are highly water-sensitive; avoid drought stress.",
                CropGrowthStage.FRUITING to "Ensure steady moisture during cob filling for plump kernels.",
                CropGrowthStage.HARVESTING to "Harvest when husks dry brown and black layer forms at kernel base."
            ),
            pestRiskGuide = "Monitor whorls early for Fall Armyworm during warm dry weeks."
        ),
        CropSpec(
            id = "cotton",
            name = "Cotton",
            seasons = listOf("Kharif"),
            minTempC = 21.0,
            maxTempC = 38.0,
            minRainfallMm = 500.0,
            maxRainfallMm = 1200.0,
            optimalSoils = listOf("Black Cotton", "Red Loam"),
            growthDurationDays = 160,
            sowingPeriod = "May–Jul",
            waterRequirementMm = "700 – 950 mm",
            idealSoilMoistureRange = 32.0..58.0,
            baseYieldPerAcreKg = 920.0,
            defaultMarketPricePerKgInr = 72.0,
            cultivationCostPerAcreInr = 17500.0,
            fertilizerCostPerAcreInr = 5200.0,
            irrigationCostPerAcreInr = 3600.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Sow after pre-monsoon soaking rain; ensure proper plant spacing for airflow.",
                CropGrowthStage.VEGETATIVE to "Keep field weed-free in first 45 days; apply organic mulch to conserve moisture.",
                CropGrowthStage.FLOWERING to "Square formation and flowering require balanced nutrition per local agronomist advice.",
                CropGrowthStage.FRUITING to "Avoid excess nitrogen during boll development to reduce vegetative overgrowth.",
                CropGrowthStage.HARVESTING to "Pick clean dry open bolls during sunny mornings; avoid mixing trash."
            ),
            pestRiskGuide = "High humidity & cloud cover increase whitefly and pink bollworm pressure; use pheromone traps."
        ),
        CropSpec(
            id = "turmeric",
            name = "Turmeric",
            seasons = listOf("Kharif"),
            minTempC = 20.0,
            maxTempC = 35.0,
            minRainfallMm = 1000.0,
            maxRainfallMm = 2000.0,
            optimalSoils = listOf("Red Loam", "Clay Loam", "Alluvial"),
            growthDurationDays = 240,
            sowingPeriod = "May–Jun",
            waterRequirementMm = "1,200 – 1,500 mm",
            idealSoilMoistureRange = 42.0..68.0,
            baseYieldPerAcreKg = 2400.0,
            defaultMarketPricePerKgInr = 115.0,
            cultivationCostPerAcreInr = 46000.0,
            fertilizerCostPerAcreInr = 11000.0,
            irrigationCostPerAcreInr = 7500.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Raised beds with mulching of green leaves and compost protect mother rhizomes.",
                CropGrowthStage.VEGETATIVE to "Earthing up at 45 and 90 days improves rhizome bulking.",
                CropGrowthStage.FLOWERING to "Maintain uniform drip moisture without stagnation to avoid rhizome rot.",
                CropGrowthStage.FRUITING to "Rhizome bulking phase: maintain potassium balance per soil test report.",
                CropGrowthStage.HARVESTING to "Harvest when leaves turn yellow and dry completely (8–9 months)."
            ),
            pestRiskGuide = "Stagnant water elevates rhizome rot risk; ensure raised-bed drainage during heavy rain."
        ),
        CropSpec(
            id = "tomato",
            name = "Tomato",
            seasons = listOf("Kharif", "Rabi", "Zaid"),
            minTempC = 18.0,
            maxTempC = 32.0,
            minRainfallMm = 400.0,
            maxRainfallMm = 900.0,
            optimalSoils = listOf("Red Loam", "Sandy Loam", "Alluvial"),
            growthDurationDays = 95,
            sowingPeriod = "Jun–Jul, Oct–Nov, Jan–Feb",
            waterRequirementMm = "450 – 650 mm",
            idealSoilMoistureRange = 40.0..65.0,
            baseYieldPerAcreKg = 11500.0,
            defaultMarketPricePerKgInr = 18.0,
            cultivationCostPerAcreInr = 32000.0,
            fertilizerCostPerAcreInr = 9500.0,
            irrigationCostPerAcreInr = 5500.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Prepare raised nursery beds with solarized soil and neem cake.",
                CropGrowthStage.VEGETATIVE to "Stake plants early and use drip irrigation to keep foliage dry.",
                CropGrowthStage.FLOWERING to "Temperatures >35°C reduce fruit set; maintain steady drip scheduling.",
                CropGrowthStage.FRUITING to "Consistent moisture prevents blossom-end rot and fruit cracking.",
                CropGrowthStage.HARVESTING to "Pick at breaker-to-ripe stage in cool morning hours for longer shelf life."
            ),
            pestRiskGuide = "High humidity increases early/late blight; warm dry spells increase leaf curl virus vectors."
        ),
        CropSpec(
            id = "ragi",
            name = "Finger Millet (Ragi)",
            seasons = listOf("Kharif", "Rabi", "Zaid"),
            minTempC = 20.0,
            maxTempC = 36.0,
            minRainfallMm = 350.0,
            maxRainfallMm = 900.0,
            optimalSoils = listOf("Red Loam", "Sandy Loam"),
            growthDurationDays = 105,
            sowingPeriod = "Jun–Aug or Dec–Jan",
            waterRequirementMm = "350 – 500 mm",
            idealSoilMoistureRange = 25.0..50.0,
            baseYieldPerAcreKg = 1150.0,
            defaultMarketPricePerKgInr = 42.0,
            cultivationCostPerAcreInr = 9500.0,
            fertilizerCostPerAcreInr = 2400.0,
            irrigationCostPerAcreInr = 1800.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Drought-resilient millet; enrich seedbed with farmyard compost before sowing.",
                CropGrowthStage.VEGETATIVE to "Light weeding at 20 days; thrives even under limited irrigation.",
                CropGrowthStage.FLOWERING to "One supplemental irrigation at flowering boosts ear-head weight.",
                CropGrowthStage.FRUITING to "Grain filling needs light moisture; avoid waterlogging.",
                CropGrowthStage.HARVESTING to "Harvest ear-heads when fingers turn brownish-red."
            ),
            pestRiskGuide = "Watch for neck blast if prolonged cool mist occurs during ear-head emergence."
        ),
        CropSpec(
            id = "blackgram",
            name = "Black Gram (Urad)",
            seasons = listOf("Kharif", "Rabi", "Zaid"),
            minTempC = 22.0,
            maxTempC = 35.0,
            minRainfallMm = 350.0,
            maxRainfallMm = 800.0,
            optimalSoils = listOf("Black Cotton", "Alluvial", "Clay Loam"),
            growthDurationDays = 75,
            sowingPeriod = "Jun–Jul or Jan–Feb (Rice fallow)",
            waterRequirementMm = "300 – 450 mm",
            idealSoilMoistureRange = 28.0..52.0,
            baseYieldPerAcreKg = 480.0,
            defaultMarketPricePerKgInr = 85.0,
            cultivationCostPerAcreInr = 8200.0,
            fertilizerCostPerAcreInr = 2100.0,
            irrigationCostPerAcreInr = 1600.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Fixes atmospheric nitrogen naturally; ideal short-duration rotation after paddy.",
                CropGrowthStage.VEGETATIVE to "Avoid excess water; gentle hoeing keeps weeds suppressed.",
                CropGrowthStage.FLOWERING to "Ensure light irrigation at pod initiation if soil moisture drops below 28%.",
                CropGrowthStage.FRUITING to "Monitor for pod borer and yellow mosaic vectors.",
                CropGrowthStage.HARVESTING to "Harvest when 80% pods turn black to avoid shattering."
            ),
            pestRiskGuide = "Dry warm weather favors whitefly (Yellow Mosaic Virus); rogue infected plants early."
        ),
        CropSpec(
            id = "sugarcane",
            name = "Sugarcane",
            seasons = listOf("Annual / Spring", "Kharif"),
            minTempC = 20.0,
            maxTempC = 38.0,
            minRainfallMm = 900.0,
            maxRainfallMm = 2000.0,
            optimalSoils = listOf("Alluvial", "Clay Loam", "Black Cotton"),
            growthDurationDays = 330,
            sowingPeriod = "Dec–Mar or Jun–Jul",
            waterRequirementMm = "1,600 – 2,200 mm",
            idealSoilMoistureRange = 45.0..75.0,
            baseYieldPerAcreKg = 42000.0,
            defaultMarketPricePerKgInr = 3.4,
            cultivationCostPerAcreInr = 38000.0,
            fertilizerCostPerAcreInr = 11500.0,
            irrigationCostPerAcreInr = 9800.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Use healthy two-budded setts and organic trash mulching in furrows.",
                CropGrowthStage.VEGETATIVE to "Tillering stage requires consistent drip moisture and earthing up.",
                CropGrowthStage.FLOWERING to "Grand growth phase: maintain adequate potassium and moisture.",
                CropGrowthStage.FRUITING to "Sucrose accumulation improves when irrigation is gradually spaced.",
                CropGrowthStage.HARVESTING to "Withhold irrigation 15 days prior to harvest for higher sugar recovery."
            ),
            pestRiskGuide = "Early shoot borer risk rises in hot dry months; trash mulching helps retain cool soil moisture."
        ),
        CropSpec(
            id = "wheat",
            name = "Wheat",
            seasons = listOf("Rabi"),
            minTempC = 10.0,
            maxTempC = 26.0,
            minRainfallMm = 300.0,
            maxRainfallMm = 750.0,
            optimalSoils = listOf("Alluvial", "Clay Loam"),
            growthDurationDays = 120,
            sowingPeriod = "Nov–Dec (Rabi)",
            waterRequirementMm = "400 – 550 mm",
            idealSoilMoistureRange = 35.0..60.0,
            baseYieldPerAcreKg = 1950.0,
            defaultMarketPricePerKgInr = 25.5,
            cultivationCostPerAcreInr = 13000.0,
            fertilizerCostPerAcreInr = 4100.0,
            irrigationCostPerAcreInr = 3000.0,
            stageFertilizerGuide = mapOf(
                CropGrowthStage.SOWING to "Timely November sowing prevents terminal heat stress during grain filling.",
                CropGrowthStage.VEGETATIVE to "Crown Root Initiation (21 days) is the most critical irrigation stage.",
                CropGrowthStage.FLOWERING to "Avoid waterlogging; moderate moisture supports spike emergence.",
                CropGrowthStage.FRUITING to "Milking and dough stages require light moisture in warm regions.",
                CropGrowthStage.HARVESTING to "Harvest when straw turns golden and grain moisture drops below 14%."
            ),
            pestRiskGuide = "High moisture with cool mornings can favor yellow/brown rust; choose resistant varieties."
        )
    )

    fun recommendCrops(
        seasonTarget: SeasonTarget,
        currentTempC: Double,
        soilMoisturePct: Double,
        soilType: String,
        landAreaAcres: Double,
        forecastRain7dMm: Double
    ): List<CropRecommendation> {
        // Shift effective climate parameters by season horizon
        val effectiveTemp = when (seasonTarget) {
            SeasonTarget.CURRENT -> currentTempC
            SeasonTarget.UPCOMING -> (currentTempC - 2.0).coerceAtLeast(16.0)
            SeasonTarget.FUTURE -> (currentTempC + 1.5).coerceAtMost(37.0)
        }
        val annualEquivalentRain = when (seasonTarget) {
            SeasonTarget.CURRENT -> (forecastRain7dMm * 28.0).coerceIn(350.0, 1800.0)
            SeasonTarget.UPCOMING -> (forecastRain7dMm * 22.0 + 350.0).coerceIn(400.0, 1500.0)
            SeasonTarget.FUTURE -> 850.0
        }

        return crops.map { crop ->
            var score = 0.45
            val reasons = mutableListOf<String>()

            if (effectiveTemp in crop.minTempC..crop.maxTempC) {
                score += 0.22
                reasons.add("Temperature (${effectiveTemp.toInt()}°C) fits optimal ${crop.minTempC.toInt()}–${crop.maxTempC.toInt()}°C band")
            } else {
                val diff = minOf(abs(effectiveTemp - crop.minTempC), abs(effectiveTemp - crop.maxTempC))
                score -= (diff * 0.025).coerceAtMost(0.2)
                reasons.add("Temperature (${effectiveTemp.toInt()}°C) is slightly outside ideal range")
            }

            if (crop.optimalSoils.any { it.equals(soilType, ignoreCase = true) }) {
                score += 0.18
                reasons.add("Matches your $soilType soil profile")
            }

            if (soilMoisturePct in crop.idealSoilMoistureRange) {
                score += 0.10
                reasons.add("Current soil moisture (${soilMoisturePct.toInt()}%) supports establishment")
            }

            if (annualEquivalentRain in crop.minRainfallMm..crop.maxRainfallMm) {
                score += 0.08
                reasons.add("Water demand (${crop.waterRequirementMm}) aligns with seasonal outlook")
            }

            val clampedScore = score.coerceIn(0.35, 0.96)
            val yieldFactor = (0.85 + (clampedScore - 0.5) * 0.45).coerceIn(0.75, 1.15)
            val expectedYieldPerAcre = crop.baseYieldPerAcreKg * yieldFactor
            CropRecommendation(
                crop = crop,
                seasonTarget = seasonTarget,
                matchScore = clampedScore,
                confidenceScore = clampedScore,
                expectedYieldPerAcreKg = expectedYieldPerAcre,
                estimatedProductionKg = expectedYieldPerAcre * landAreaAcres,
                reasons = reasons
            )
        }.sortedByDescending { it.matchScore }
    }

    fun calculateProfit(
        crop: CropSpec,
        landAreaAcres: Double,
        marketPricePerKgInr: Double,
        expectedYieldPerAcreKg: Double = crop.baseYieldPerAcreKg
    ): ProfitEstimation {
        val totalYield = expectedYieldPerAcreKg * landAreaAcres
        val cultivation = crop.cultivationCostPerAcreInr * landAreaAcres
        val fertilizer = crop.fertilizerCostPerAcreInr * landAreaAcres
        val irrigation = crop.irrigationCostPerAcreInr * landAreaAcres
        val totalExpenses = cultivation + fertilizer + irrigation
        val revenue = totalYield * marketPricePerKgInr
        val profit = revenue - totalExpenses
        return ProfitEstimation(
            cropName = crop.name,
            landAreaAcres = landAreaAcres,
            expectedYieldPerAcreKg = expectedYieldPerAcreKg,
            totalExpectedYieldKg = totalYield,
            marketPricePerKgInr = marketPricePerKgInr,
            cultivationExpensesInr = cultivation,
            fertilizerExpensesInr = fertilizer,
            irrigationExpensesInr = irrigation,
            totalExpensesInr = totalExpenses,
            estimatedRevenueInr = revenue,
            estimatedProfitInr = profit,
            assumptionsNote = "Calculated from historical regional yield baseline (${expectedYieldPerAcreKg.toInt()} kg/acre), configured market rate (₹$marketPricePerKgInr/kg), and standard per-acre input averages. Weather, pests, and mandi price fluctuations will affect actual returns."
        )
    }
}
