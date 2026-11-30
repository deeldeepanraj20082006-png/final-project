package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.data.model.CropGrowthStage
import com.example.data.model.CropPlan
import com.example.data.model.CropRecommendation
import com.example.data.model.CropSpec
import com.example.data.model.ProfitEstimation
import com.example.data.model.SeasonTarget
import com.example.data.repository.AgroAiRepository
import com.example.data.repository.AgroFirestoreRepository
import com.example.data.repository.AiCropPredictionInsight
import com.example.data.repository.CropDatasetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CropAiViewModel(
    private val cropDataset: CropDatasetRepository,
    private val aiRepo: AgroAiRepository,
    private val firestoreRepo: AgroFirestoreRepository
) : ViewModel() {

    private val _selectedSeason = MutableStateFlow(SeasonTarget.CURRENT)
    val selectedSeason: StateFlow<SeasonTarget> = _selectedSeason.asStateFlow()

    private val _recommendations = MutableStateFlow<List<CropRecommendation>>(emptyList())
    val recommendations: StateFlow<List<CropRecommendation>> = _recommendations.asStateFlow()

    private val _comparedCropIds = MutableStateFlow<Set<String>>(emptySet())
    val comparedCropIds: StateFlow<Set<String>> = _comparedCropIds.asStateFlow()

    private val _aiInsightState = MutableStateFlow<UiState<AiCropPredictionInsight>?>(null)
    val aiInsightState: StateFlow<UiState<AiCropPredictionInsight>?> = _aiInsightState.asStateFlow()

    private val _selectedCropForProfit = MutableStateFlow(cropDataset.crops.first())
    val selectedCropForProfit: StateFlow<CropSpec> = _selectedCropForProfit.asStateFlow()

    private val _profitEstimate = MutableStateFlow<ProfitEstimation?>(null)
    val profitEstimate: StateFlow<ProfitEstimation?> = _profitEstimate.asStateFlow()

    private val _selectedStage = MutableStateFlow(CropGrowthStage.VEGETATIVE)
    val selectedStage: StateFlow<CropGrowthStage> = _selectedStage.asStateFlow()

    private val _saveMessage = MutableStateFlow<String?>(null)
    val saveMessage: StateFlow<String?> = _saveMessage.asStateFlow()

    init {
        recomputeRecommendations(
            season = SeasonTarget.CURRENT,
            tempC = 30.5,
            soilMoisturePct = 40.0,
            soilType = "Alluvial",
            landAreaAcres = 3.5,
            forecastRain7dMm = 18.0
        )
        calculateProfit(
            crop = cropDataset.crops.first(),
            acres = 3.5,
            marketPriceInr = cropDataset.crops.first().defaultMarketPricePerKgInr
        )
    }

    fun allCrops(): List<CropSpec> = cropDataset.crops

    fun selectSeason(
        season: SeasonTarget,
        tempC: Double,
        soilMoisturePct: Double,
        soilType: String,
        landAreaAcres: Double,
        forecastRain7dMm: Double
    ) {
        _selectedSeason.value = season
        recomputeRecommendations(season, tempC, soilMoisturePct, soilType, landAreaAcres, forecastRain7dMm)
    }

    fun recomputeRecommendations(
        season: SeasonTarget,
        tempC: Double,
        soilMoisturePct: Double,
        soilType: String,
        landAreaAcres: Double,
        forecastRain7dMm: Double
    ) {
        val list = cropDataset.recommendCrops(
            seasonTarget = season,
            currentTempC = tempC,
            soilMoisturePct = soilMoisturePct,
            soilType = soilType,
            landAreaAcres = landAreaAcres,
            forecastRain7dMm = forecastRain7dMm
        )
        _recommendations.value = list
        if (_comparedCropIds.value.isEmpty() && list.size >= 2) {
            _comparedCropIds.value = setOf(list[0].crop.id, list[1].crop.id)
        }
    }

    fun toggleCompareCrop(cropId: String) {
        val current = _comparedCropIds.value.toMutableSet()
        if (current.contains(cropId)) {
            if (current.size > 1) current.remove(cropId)
        } else {
            if (current.size >= 3) {
                current.remove(current.first())
            }
            current.add(cropId)
        }
        _comparedCropIds.value = current
    }

    fun fetchAiCropInsight(
        language: AppLanguage,
        soilType: String,
        landAreaAcres: Double,
        tempC: Double,
        soilMoisturePct: Double
    ) {
        val topCrop = _recommendations.value.firstOrNull()?.crop ?: return
        viewModelScope.launch {
            _aiInsightState.value = UiState.Loading
            val res = aiRepo.generateCropInsight(
                language = language,
                seasonLabel = _selectedSeason.value.name,
                topCrop = topCrop,
                soilType = soilType,
                landAreaAcres = landAreaAcres,
                currentTempC = tempC,
                soilMoisturePct = soilMoisturePct
            )
            res.onSuccess { insight ->
                _aiInsightState.value = UiState.Success(insight)
            }.onFailure { err ->
                _aiInsightState.value = UiState.Error(err.localizedMessage ?: "AI crop insight failed.")
            }
        }
    }

    fun selectCropForProfit(crop: CropSpec, acres: Double) {
        _selectedCropForProfit.value = crop
        calculateProfit(crop, acres, crop.defaultMarketPricePerKgInr)
    }

    fun calculateProfit(crop: CropSpec, acres: Double, marketPriceInr: Double) {
        val rec = _recommendations.value.firstOrNull { it.crop.id == crop.id }
        val yieldPerAcre = rec?.expectedYieldPerAcreKg ?: crop.baseYieldPerAcreKg
        _profitEstimate.value = cropDataset.calculateProfit(
            crop = crop,
            landAreaAcres = acres.coerceIn(0.1, 10000.0),
            marketPricePerKgInr = marketPriceInr.coerceAtLeast(0.5),
            expectedYieldPerAcreKg = yieldPerAcre
        )
    }

    fun saveProfitPlanToCloud() {
        val est = _profitEstimate.value ?: return
        val rec = _recommendations.value.firstOrNull { it.crop.name == est.cropName }
        viewModelScope.launch {
            val plan = CropPlan(
                cropName = est.cropName,
                season = _selectedSeason.value.name,
                landAreaAcres = est.landAreaAcres,
                expectedYieldPerAcreKg = est.expectedYieldPerAcreKg,
                estimatedTotalProfitInr = est.estimatedProfitInr,
                confidenceScore = rec?.confidenceScore ?: 0.78,
                notes = est.assumptionsNote.take(380)
            )
            val res = firestoreRepo.saveCropPlan(plan)
            _saveMessage.value = res.fold(
                onSuccess = { "Crop plan saved to cloud." },
                onFailure = { "Could not save plan: ${it.localizedMessage}" }
            )
        }
    }

    fun selectStage(stage: CropGrowthStage) {
        _selectedStage.value = stage
    }

    fun clearSaveMessage() {
        _saveMessage.value = null
    }
}
