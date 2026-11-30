package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.DataSourceMode
import com.example.core.i18n.LanguagePreferences
import com.example.data.model.CropPlan
import com.example.data.model.DailyWeatherPoint
import com.example.data.model.FarmAlert
import com.example.data.model.FarmerProfile
import com.example.data.model.IoTDevice
import com.example.data.model.IrrigationEvaluation
import com.example.data.model.IrrigationLog
import com.example.data.model.SensorReading
import com.example.data.model.SensorSnapshot
import com.example.data.model.SensorStatus
import com.example.data.model.SensorType
import com.example.data.model.SolarTelemetry
import com.example.data.model.WeatherForecast
import com.example.data.remote.GatewayTelemetryPayload
import com.example.data.remote.LoRaGatewayClient
import com.example.data.remote.OpenMeteoApi
import com.example.data.repository.AgroFirestoreRepository
import com.example.data.repository.CropDatasetRepository
import com.example.data.repository.DemoSensorDataset
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MainViewModel(
    private val firestoreRepo: AgroFirestoreRepository,
    private val languagePrefs: LanguagePreferences,
    private val cropDataset: CropDatasetRepository,
    private val weatherApi: OpenMeteoApi,
    private val gatewayClient: LoRaGatewayClient,
    private val currentUserId: String,
    private val initialLanguage: AppLanguage,
    private val userDisplayName: String?,
    private val userEmail: String?
) : ViewModel() {

    private val _weather = MutableStateFlow<WeatherForecast?>(null)
    val weather: StateFlow<WeatherForecast?> = _weather.asStateFlow()

    private val _gatewayPayload = MutableStateFlow<GatewayTelemetryPayload?>(null)
    private val _gatewayStatusNote = MutableStateFlow<String?>(null)
    val gatewayStatusNote: StateFlow<String?> = _gatewayStatusNote.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val dataSourceMode: StateFlow<DataSourceMode> = languagePrefs.dataSourceModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataSourceMode.DEMO_SAMPLE)

    val profileState: StateFlow<UiState<FarmerProfile?>> = firestoreRepo.observeProfile(currentUserId)
        .map<FarmerProfile?, UiState<FarmerProfile?>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreUiError("profile", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val devicesState: StateFlow<UiState<List<IoTDevice>>> = firestoreRepo.observeDevices(currentUserId)
        .map<List<IoTDevice>, UiState<List<IoTDevice>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreUiError("devices", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val irrigationLogsState: StateFlow<UiState<List<IrrigationLog>>> = firestoreRepo.observeIrrigationLogs(currentUserId)
        .map<List<IrrigationLog>, UiState<List<IrrigationLog>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreUiError("irrigation_logs", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val sensorSnapshotsState: StateFlow<UiState<List<SensorSnapshot>>> = firestoreRepo.observeSensorSnapshots(currentUserId)
        .map<List<SensorSnapshot>, UiState<List<SensorSnapshot>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreUiError("sensor_snapshots", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val alertsState: StateFlow<UiState<List<FarmAlert>>> = firestoreRepo.observeAlerts(currentUserId)
        .map<List<FarmAlert>, UiState<List<FarmAlert>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreUiError("alerts", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val cropPlansState: StateFlow<UiState<List<CropPlan>>> = firestoreRepo.observeCropPlans(currentUserId)
        .map<List<CropPlan>, UiState<List<CropPlan>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreUiError("crop_plans", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val sensors: StateFlow<List<SensorReading>> = combine(
        dataSourceMode,
        _weather,
        _gatewayPayload,
        sensorSnapshotsState
    ) { mode, weatherForecast, gateway, snapshotsUi ->
        val snapshots = (snapshotsUi as? UiState.Success)?.data.orEmpty()
        when (mode) {
            DataSourceMode.DEMO_SAMPLE -> DemoSensorDataset.buildDemoSensors(weatherForecast)
            DataSourceMode.LIVE_GATEWAY -> buildLiveSensors(gateway, snapshots)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val solarTelemetry: StateFlow<SolarTelemetry> = combine(
        dataSourceMode,
        _gatewayPayload,
        devicesState
    ) { mode, gateway, devicesUi ->
        val devices = (devicesUi as? UiState.Success)?.data.orEmpty()
        val activeLoad = devices.filter { it.reportedStateOn }.sumOf { it.powerWatts }
        when (mode) {
            DataSourceMode.DEMO_SAMPLE -> DemoSensorDataset.buildDemoSolarTelemetry(activeLoad)
            DataSourceMode.LIVE_GATEWAY -> buildLiveSolar(gateway, activeLoad)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        DemoSensorDataset.buildDemoSolarTelemetry(0.0)
    )

    val irrigationEvaluation: StateFlow<IrrigationEvaluation> = combine(
        profileState,
        sensors,
        _weather
    ) { profileUi, sensorList, weatherForecast ->
        val profile = (profileUi as? UiState.Success)?.data
        evaluateIrrigation(profile, sensorList, weatherForecast)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        IrrigationEvaluation(
            decisionNeeded = false,
            headline = "Analyzing field conditions...",
            explanation = "Checking soil moisture, tank water level, crop stage, and rainfall forecast.",
            recommendedDurationMin = 0,
            soilMoisturePct = null,
            waterLevelPct = null,
            rainExpectedMm24h = null
        )
    )

    init {
        viewModelScope.launch {
            firestoreRepo.ensureInitialUserWorkspace(
                preferredLanguageCode = initialLanguage.code,
                displayName = userDisplayName,
                email = userEmail
            )
            refreshAll()
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val profile = (profileState.value as? UiState.Success)?.data
            val lat = profile?.latitude ?: 10.7870
            val lon = profile?.longitude ?: 79.1378
            val region = profile?.regionName ?: "Thanjavur, Tamil Nadu"
            fetchOpenMeteoWeather(region, lat, lon)

            val gatewayUrl = profile?.gatewayUrl.orEmpty()
            if (dataSourceMode.value == DataSourceMode.LIVE_GATEWAY && gatewayUrl.isNotBlank()) {
                pollGateway(gatewayUrl)
            }
            _isRefreshing.value = false
        }
    }

    private suspend fun fetchOpenMeteoWeather(region: String, lat: Double, lon: Double) {
        try {
            val response = weatherApi.getForecast(latitude = lat, longitude = lon)
            val daily = response.daily
            val dates = daily?.time.orEmpty()
            val maxTemps = daily?.temperature2mMax.orEmpty()
            val minTemps = daily?.temperature2mMin.orEmpty()
            val rains = daily?.precipitationSum.orEmpty()
            val points = dates.indices.map { i ->
                DailyWeatherPoint(
                    dateLabel = dates[i].takeLast(5),
                    tempMaxC = maxTemps.getOrNull(i) ?: 0.0,
                    tempMinC = minTemps.getOrNull(i) ?: 0.0,
                    rainSumMm = rains.getOrNull(i) ?: 0.0
                )
            }
            val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            _weather.value = WeatherForecast(
                locationName = region,
                currentTempC = response.current?.temperature2m,
                currentHumidityPct = response.current?.relativeHumidity2m,
                currentRainMm = response.current?.precipitation,
                pressureHpa = response.current?.surfacePressure,
                solarRadiationWm2 = response.current?.shortwaveRadiation,
                dailyForecasts = points,
                fetchedAtLabel = nowTime,
                liveWeatherAvailable = response.current != null
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Open-Meteo weather fetch failed: ${e.message}")
            _weather.value = WeatherForecast(
                locationName = region,
                currentTempC = null,
                currentHumidityPct = null,
                currentRainMm = null,
                pressureHpa = null,
                solarRadiationWm2 = null,
                dailyForecasts = emptyList(),
                fetchedAtLabel = "--",
                liveWeatherAvailable = false,
                errorNote = "Weather API unreachable (${e.localizedMessage ?: "offline"})"
            )
        }
    }

    private suspend fun pollGateway(gatewayUrl: String) {
        val result = gatewayClient.fetchTelemetry(gatewayUrl)
        result.onSuccess { payload ->
            _gatewayPayload.value = payload
            _gatewayStatusNote.value = "Connected to ${payload.nodeId}"
            val snap = SensorSnapshot(
                sourceType = "LIVE_GATEWAY",
                temperatureC = payload.temperatureC ?: 0.0,
                humidityPct = payload.humidityPct ?: 0.0,
                soilMoisturePct = payload.soilMoisturePct ?: 0.0,
                soilTempC = payload.soilTempC ?: 0.0,
                rainfallMm = payload.rainfallMm ?: 0.0,
                pressureHpa = payload.pressureHpa ?: 1013.0,
                waterLevelPct = payload.waterLevelPct ?: 0.0,
                waterFlowLpm = payload.waterFlowLpm ?: 0.0,
                lightLux = payload.lightLux ?: 0.0,
                solarVoltageV = payload.solarVoltageV ?: 0.0,
                solarCurrentA = payload.solarCurrentA ?: 0.0,
                batteryVoltageV = payload.batteryVoltageV ?: 0.0,
                rssiDbm = (payload.rssiDbm ?: -90).toLong()
            )
            firestoreRepo.addSensorSnapshot(snap)
        }.onFailure { err ->
            _gatewayStatusNote.value = "Gateway unreachable: ${err.localizedMessage ?: "error"}"
        }
    }

    fun setDataSourceMode(mode: DataSourceMode) {
        viewModelScope.launch {
            languagePrefs.setDataSourceMode(mode)
            if (mode == DataSourceMode.LIVE_GATEWAY) {
                val url = (profileState.value as? UiState.Success)?.data?.gatewayUrl.orEmpty()
                if (url.isNotBlank()) pollGateway(url)
            }
        }
    }

    fun toggleDevice(device: IoTDevice, targetOn: Boolean) {
        viewModelScope.launch {
            val profile = (profileState.value as? UiState.Success)?.data
            val gatewayUrl = profile?.gatewayUrl.orEmpty()
            var note = if (targetOn) "Activated by farmer" else "Stopped by farmer"
            var status = if (dataSourceMode.value == DataSourceMode.DEMO_SAMPLE) "DEMO" else "OFFLINE"

            if (dataSourceMode.value == DataSourceMode.LIVE_GATEWAY && gatewayUrl.isNotBlank()) {
                val gwRes = gatewayClient.sendRelayCommand(gatewayUrl, device.loraNodeId, device.id, targetOn)
                gwRes.onSuccess { msg ->
                    note = msg
                    status = "ONLINE"
                }.onFailure { err ->
                    note = "Queued in cloud (Gateway offline: ${err.localizedMessage})"
                }
            }

            val res = firestoreRepo.updateDeviceState(
                deviceId = device.id,
                desiredOn = targetOn,
                reportedOn = targetOn,
                operatingMode = device.operatingMode,
                connectionStatus = status,
                note = note
            )
            res.onSuccess {
                _actionFeedback.value = "${device.name}: ${if (targetOn) "ON" else "OFF"} ($note)"
                if (device.deviceType == "WATER_PUMP" || device.deviceType == "IRRIGATION_VALVE") {
                    val moisture = sensors.value.firstOrNull { it.type == SensorType.SOIL_MOISTURE }?.value ?: 35.0
                    firestoreRepo.addIrrigationLog(
                        IrrigationLog(
                            cropName = profile?.primaryCrop ?: "Paddy (Rice)",
                            zoneName = device.name,
                            triggerSource = "MANUAL_OVERRIDE",
                            actionTaken = if (targetOn) "STARTED" else "STOPPED",
                            durationMinutes = if (targetOn) 20L else 0L,
                            waterLiters = if (targetOn) 480.0 else 0.0,
                            soilMoistureBeforePct = moisture,
                            reason = note
                        )
                    )
                }
            }.onFailure { err ->
                _actionFeedback.value = "Failed to update device: ${err.localizedMessage}"
            }
        }
    }

    fun setDeviceMode(device: IoTDevice, mode: String) {
        viewModelScope.launch {
            firestoreRepo.updateDeviceState(
                deviceId = device.id,
                desiredOn = device.desiredStateOn,
                reportedOn = device.reportedStateOn,
                operatingMode = mode,
                connectionStatus = device.connectionStatus,
                note = "Mode changed to $mode"
            )
        }
    }

    fun toggleAutoIrrigation(enabled: Boolean) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            firestoreRepo.updateProfile(current.copy(autoIrrigationEnabled = enabled))
            _actionFeedback.value = if (enabled) "Automatic irrigation enabled" else "Automatic irrigation paused"
        }
    }

    fun runSmartIrrigationCheck(manualOverride: Boolean = false) {
        viewModelScope.launch {
            val profile = (profileState.value as? UiState.Success)?.data ?: return@launch
            val eval = irrigationEvaluation.value
            val moisture = eval.soilMoisturePct ?: 0.0
            val action = when {
                manualOverride -> "STARTED"
                eval.decisionNeeded -> "STARTED"
                (eval.rainExpectedMm24h ?: 0.0) >= 8.0 -> "SKIPPED_RAIN"
                else -> "SKIPPED_MOISTURE"
            }
            val duration = if (action == "STARTED") eval.recommendedDurationMin.coerceAtLeast(15) else 0
            val liters = if (action == "STARTED") duration * 24.0 else 0.0

            firestoreRepo.addIrrigationLog(
                IrrigationLog(
                    cropName = profile.primaryCrop,
                    zoneName = profile.farmName,
                    triggerSource = if (manualOverride) "MANUAL_OVERRIDE" else "AUTOMATIC",
                    actionTaken = action,
                    durationMinutes = duration.toLong(),
                    waterLiters = liters,
                    soilMoistureBeforePct = moisture,
                    reason = if (manualOverride) "Farmer manual irrigation override triggered" else eval.explanation
                )
            )

            if (action == "STARTED") {
                val pump = (devicesState.value as? UiState.Success)?.data?.firstOrNull { it.deviceType == "WATER_PUMP" }
                if (pump != null) {
                    toggleDevice(pump, true)
                }
            } else {
                _actionFeedback.value = eval.headline
            }
        }
    }

    fun acknowledgeAlert(alertId: String) {
        viewModelScope.launch {
            firestoreRepo.acknowledgeAlert(alertId)
        }
    }

    fun saveFarmProfile(updated: FarmerProfile) {
        viewModelScope.launch {
            val res = firestoreRepo.updateProfile(updated)
            res.onSuccess {
                _actionFeedback.value = "Farm profile saved."
                refreshAll()
            }.onFailure { err ->
                _actionFeedback.value = "Could not save profile: ${err.localizedMessage}"
            }
        }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            languagePrefs.setLanguage(language)
            firestoreRepo.updatePreferredLanguage(language.code)
        }
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    private fun evaluateIrrigation(
        profile: FarmerProfile?,
        sensors: List<SensorReading>,
        weatherForecast: WeatherForecast?
    ): IrrigationEvaluation {
        val moisture = sensors.firstOrNull { it.type == SensorType.SOIL_MOISTURE }?.value
        val waterLevel = sensors.firstOrNull { it.type == SensorType.WATER_LEVEL }?.value
        val temp = sensors.firstOrNull { it.type == SensorType.TEMPERATURE }?.value ?: weatherForecast?.currentTempC
        val rain24h = weatherForecast?.dailyForecasts?.firstOrNull()?.rainSumMm
        val threshold = profile?.soilMoistureThresholdPct ?: 38.0
        val cropName = profile?.primaryCrop ?: "Paddy (Rice)"
        val cropSpec = cropDataset.crops.firstOrNull { it.name.equals(cropName, ignoreCase = true) }
        val targetMin = cropSpec?.idealSoilMoistureRange?.start ?: threshold

        if (moisture == null) {
            return IrrigationEvaluation(
                decisionNeeded = false,
                headline = "Waiting for Soil Moisture Sensor",
                explanation = "Connect your LoRa soil moisture probe or switch to Demo Mode to evaluate irrigation automatically.",
                recommendedDurationMin = 0,
                soilMoisturePct = null,
                waterLevelPct = waterLevel,
                rainExpectedMm24h = rain24h
            )
        }

        if (rain24h != null && rain24h >= 8.0) {
            return IrrigationEvaluation(
                decisionNeeded = false,
                headline = "Irrigation Paused — Rain Expected",
                explanation = "Forecast shows ${String.format("%.1f", rain24h)} mm rainfall in next 24h. Skipping irrigation saves water and prevents waterlogging.",
                recommendedDurationMin = 0,
                soilMoisturePct = moisture,
                waterLevelPct = waterLevel,
                rainExpectedMm24h = rain24h
            )
        }

        if (waterLevel != null && waterLevel < 15.0) {
            return IrrigationEvaluation(
                decisionNeeded = false,
                headline = "Water Tank / Sump Critically Low",
                explanation = "Water level is ${waterLevel.toInt()}%. Protecting pump from dry run until source refills.",
                recommendedDurationMin = 0,
                soilMoisturePct = moisture,
                waterLevelPct = waterLevel,
                rainExpectedMm24h = rain24h
            )
        }

        return if (moisture < targetMin) {
            val deficit = (targetMin - moisture).coerceAtLeast(2.0)
            val mins = (15 + (deficit * 1.5).toInt()).coerceIn(15, 45)
            IrrigationEvaluation(
                decisionNeeded = true,
                headline = "Irrigation Recommended ($mins min)",
                explanation = "Soil moisture (${moisture.toInt()}%) is below target (${targetMin.toInt()}%) for $cropName at ${temp?.toInt() ?: "--"}°C with minimal rain forecast.",
                recommendedDurationMin = mins,
                soilMoisturePct = moisture,
                waterLevelPct = waterLevel,
                rainExpectedMm24h = rain24h
            )
        } else {
            IrrigationEvaluation(
                decisionNeeded = false,
                headline = "Soil Moisture Optimal — No Irrigation Needed",
                explanation = "Current soil moisture (${moisture.toInt()}%) satisfies $cropName target (${targetMin.toInt()}%+).",
                recommendedDurationMin = 0,
                soilMoisturePct = moisture,
                waterLevelPct = waterLevel,
                rainExpectedMm24h = rain24h
            )
        }
    }

    private fun buildLiveSensors(
        gateway: GatewayTelemetryPayload?,
        snapshots: List<SensorSnapshot>
    ): List<SensorReading> {
        val latest = snapshots.firstOrNull { it.sourceType == "LIVE_GATEWAY" }
        val updatedLabel = if (gateway != null) "Gateway • Live" else if (latest != null) "Cloud Sync" else "Not connected"

        fun makeReading(
            type: SensorType,
            gwVal: Double?,
            snapVal: Double?,
            unit: String,
            low: Double,
            high: Double,
            hist: List<Float>
        ): SensorReading {
            val v = gwVal ?: snapVal
            val status = when {
                v == null -> SensorStatus.UNAVAILABLE
                v < low -> SensorStatus.LOW
                v > high -> SensorStatus.HIGH
                else -> SensorStatus.NORMAL
            }
            return SensorReading(
                type = type,
                value = v,
                unit = unit,
                status = status,
                connected = v != null,
                sourceMode = DataSourceMode.LIVE_GATEWAY,
                lastUpdatedLabel = updatedLabel,
                history24h = hist,
                daily7d = hist,
                weekly4w = hist
            )
        }

        val rev = snapshots.filter { it.sourceType == "LIVE_GATEWAY" }.reversed()
        return listOf(
            makeReading(SensorType.SOIL_MOISTURE, gateway?.soilMoisturePct, latest?.soilMoisturePct, "%", 35.0, 80.0, rev.map { it.soilMoisturePct.toFloat() }),
            makeReading(SensorType.TEMPERATURE, gateway?.temperatureC, latest?.temperatureC, "°C", 15.0, 38.0, rev.map { it.temperatureC.toFloat() }),
            makeReading(SensorType.HUMIDITY, gateway?.humidityPct, latest?.humidityPct, "%", 35.0, 88.0, rev.map { it.humidityPct.toFloat() }),
            makeReading(SensorType.WATER_LEVEL, gateway?.waterLevelPct, latest?.waterLevelPct, "%", 20.0, 92.0, rev.map { it.waterLevelPct.toFloat() }),
            makeReading(SensorType.SOIL_TEMPERATURE, gateway?.soilTempC, latest?.soilTempC, "°C", 15.0, 34.0, rev.map { it.soilTempC.toFloat() }),
            makeReading(SensorType.RAINFALL, gateway?.rainfallMm, latest?.rainfallMm, "mm", 0.0, 30.0, rev.map { it.rainfallMm.toFloat() }),
            makeReading(SensorType.ATMOSPHERIC_PRESSURE, gateway?.pressureHpa, latest?.pressureHpa, "hPa", 990.0, 1025.0, rev.map { it.pressureHpa.toFloat() }),
            makeReading(SensorType.WATER_FLOW, gateway?.waterFlowLpm, latest?.waterFlowLpm, "L/min", 0.0, 60.0, rev.map { it.waterFlowLpm.toFloat() }),
            makeReading(SensorType.LIGHT_INTENSITY, gateway?.lightLux, latest?.lightLux, "lux", 500.0, 110000.0, rev.map { it.lightLux.toFloat() }),
            makeReading(SensorType.LORA_SIGNAL, gateway?.rssiDbm?.toDouble(), latest?.rssiDbm?.toDouble(), "dBm", -115.0, -30.0, rev.map { it.rssiDbm.toFloat() })
        )
    }

    private fun buildLiveSolar(gateway: GatewayTelemetryPayload?, activeLoadWatts: Double): SolarTelemetry {
        val pvV = gateway?.solarVoltageV
        val pvA = gateway?.solarCurrentA
        val pvW = if (pvV != null && pvA != null) pvV * pvA else null
        val battV = gateway?.batteryVoltageV
        val battPct = gateway?.batteryPct
        val loadW = gateway?.loadPowerW ?: if (gateway != null) 12.0 + activeLoadWatts else null
        val capAh = gateway?.batteryCapacityAh

        // Never fabricate battery % or runtime without BMS measurements & battery capacity specs
        val runtimeHours = if (battPct != null && battV != null && capAh != null && loadW != null && loadW > 0.5) {
            (battV * capAh * (battPct / 100.0) * 0.85) / loadW
        } else null

        val bmsAvailable = battPct != null && capAh != null
        return SolarTelemetry(
            panelVoltageV = pvV,
            panelCurrentA = pvA,
            solarPowerW = pvW,
            batteryVoltageV = battV,
            batteryPercent = battPct,
            chargingStatus = when {
                pvW == null -> "Unavailable"
                loadW != null && pvW > loadW -> "Charging"
                else -> "Standby / Discharging"
            },
            estimatedRuntimeHours = runtimeHours,
            loadPowerW = loadW,
            systemEnergyStatus = if (gateway == null) "Gateway Offline" else "Live Telemetry",
            bmsSpecsAvailable = bmsAvailable,
            batterySpecNote = if (bmsAvailable) {
                "BMS Verified (${capAh}Ah @ ${String.format("%.1f", battV ?: 12.0)}V)"
            } else {
                "Battery % and runtime unavailable until BMS SoC & Ah capacity specs are supplied by gateway."
            },
            sourceMode = DataSourceMode.LIVE_GATEWAY,
            generationHistory24h = emptyList()
        )
    }

    private fun <T> unwrapFirestoreUiError(tagName: String, error: Throwable): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Error observing $tagName", root)
        return UiState.Error(root.localizedMessage ?: "Failed to load $tagName")
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
