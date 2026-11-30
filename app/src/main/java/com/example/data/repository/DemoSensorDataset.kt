package com.example.data.repository

import com.example.core.i18n.DataSourceMode
import com.example.data.model.SensorReading
import com.example.data.model.SensorStatus
import com.example.data.model.SensorType
import com.example.data.model.SolarTelemetry
import com.example.data.model.WeatherForecast

/**
 * Provides clearly labeled SAMPLE / DEMONSTRATION telemetry when the user selects Demo Mode.
 * Never impersonates live hardware: in Live Gateway mode, sensor readings come strictly from
 * the ESP32 LoRa Gateway / Firestore snapshots (or show Unavailable when disconnected).
 */
object DemoSensorDataset {

    fun buildDemoSensors(weather: WeatherForecast?): List<SensorReading> {
        val temp = weather?.currentTempC ?: 30.8
        val humidity = weather?.currentHumidityPct ?: 64.0
        val rain = weather?.currentRainMm ?: 1.2
        val pressure = weather?.pressureHpa ?: 1009.4
        val soilMoisture = 34.5
        val soilTemp = (temp - 3.6).coerceAtLeast(18.0)
        val waterLevel = 72.0
        val waterFlow = 0.0
        val lightLux = ((weather?.solarRadiationWm2 ?: 580.0) * 110.0).coerceIn(1200.0, 95000.0)
        val rssi = -79.0

        return listOf(
            SensorReading(
                type = SensorType.SOIL_MOISTURE,
                value = soilMoisture,
                unit = "%",
                status = SensorStatus.LOW,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(46f, 44f, 42f, 40f, 38f, 37f, 35.5f, 34.5f),
                daily7d = listOf(58f, 54f, 50f, 46f, 42f, 38f, 34.5f),
                weekly4w = listOf(62f, 55f, 47f, 39f)
            ),
            SensorReading(
                type = SensorType.TEMPERATURE,
                value = temp,
                unit = "°C",
                status = if (temp > 36.0) SensorStatus.HIGH else SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(25.2f, 24.8f, 26.5f, 29.1f, 31.4f, 32.0f, 31.2f, temp.toFloat()),
                daily7d = listOf(29.8f, 30.2f, 31.0f, 29.5f, 30.4f, 31.1f, temp.toFloat()),
                weekly4w = listOf(28.5f, 29.9f, 30.6f, temp.toFloat())
            ),
            SensorReading(
                type = SensorType.HUMIDITY,
                value = humidity,
                unit = "%",
                status = if (humidity > 85.0) SensorStatus.HIGH else if (humidity < 35.0) SensorStatus.LOW else SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(78f, 80f, 75f, 68f, 62f, 60f, 63f, humidity.toFloat()),
                daily7d = listOf(70f, 68f, 66f, 72f, 69f, 65f, humidity.toFloat()),
                weekly4w = listOf(74f, 71f, 68f, humidity.toFloat())
            ),
            SensorReading(
                type = SensorType.WATER_LEVEL,
                value = waterLevel,
                unit = "%",
                status = SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(78f, 77f, 76f, 75f, 74f, 73f, 72.5f, 72f),
                daily7d = listOf(88f, 85f, 81f, 79f, 76f, 74f, 72f),
                weekly4w = listOf(92f, 86f, 78f, 72f)
            ),
            SensorReading(
                type = SensorType.SOIL_TEMPERATURE,
                value = soilTemp,
                unit = "°C",
                status = SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(23.5f, 23.2f, 24.0f, 25.4f, 26.8f, 27.5f, 27.4f, soilTemp.toFloat()),
                daily7d = listOf(26.0f, 26.4f, 26.9f, 25.8f, 26.5f, 27.0f, soilTemp.toFloat()),
                weekly4w = listOf(25.2f, 26.1f, 26.8f, soilTemp.toFloat())
            ),
            SensorReading(
                type = SensorType.RAINFALL,
                value = rain,
                unit = "mm",
                status = if (rain > 25.0) SensorStatus.HIGH else SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(0f, 0f, 0.4f, 0.8f, 0f, 0f, 0f, rain.toFloat()),
                daily7d = listOf(4.2f, 0f, 0f, 8.5f, 2.0f, 0f, rain.toFloat()),
                weekly4w = listOf(22f, 14f, 18f, 14.7f)
            ),
            SensorReading(
                type = SensorType.ATMOSPHERIC_PRESSURE,
                value = pressure,
                unit = "hPa",
                status = SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(1011f, 1011f, 1010.5f, 1010f, 1009.5f, 1009.2f, 1009.4f, pressure.toFloat()),
                daily7d = listOf(1012f, 1011f, 1010f, 1008f, 1009f, 1010f, pressure.toFloat()),
                weekly4w = listOf(1013f, 1011f, 1010f, pressure.toFloat())
            ),
            SensorReading(
                type = SensorType.WATER_FLOW,
                value = waterFlow,
                unit = "L/min",
                status = SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(0f, 22f, 24f, 0f, 0f, 18f, 0f, 0f),
                daily7d = listOf(24f, 20f, 0f, 25f, 22f, 18f, 0f),
                weekly4w = listOf(160f, 140f, 110f, 85f)
            ),
            SensorReading(
                type = SensorType.LIGHT_INTENSITY,
                value = lightLux,
                unit = "lux",
                status = SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(150f, 400f, 18000f, 45000f, 68000f, 72000f, 64000f, lightLux.toFloat()),
                daily7d = listOf(58000f, 62000f, 64000f, 41000f, 55000f, 61000f, lightLux.toFloat()),
                weekly4w = listOf(52000f, 56000f, 60000f, lightLux.toFloat())
            ),
            SensorReading(
                type = SensorType.LORA_SIGNAL,
                value = rssi,
                unit = "dBm",
                status = SensorStatus.NORMAL,
                connected = true,
                sourceMode = DataSourceMode.DEMO_SAMPLE,
                lastUpdatedLabel = "Sample • Just now",
                history24h = listOf(-82f, -81f, -80f, -79f, -78f, -80f, -79f, -79f),
                daily7d = listOf(-80f, -79f, -81f, -83f, -79f, -78f, -79f),
                weekly4w = listOf(-81f, -80f, -79f, -79f)
            )
        )
    }

    fun buildDemoSolarTelemetry(activeLoadWatts: Double): SolarTelemetry {
        val pvVoltage = 18.6
        val pvCurrent = 4.4
        val pvPower = pvVoltage * pvCurrent // 81.84 W
        val battVoltage = 13.15
        val battPct = 78.0 // Reference sample BMS: 12.8V 100Ah LiFePO4 (1280 Wh total, ~998 Wh usable)
        val totalLoadW = 14.0 + activeLoadWatts // ESP32 + LoRa + active relay/valve load
        val usableWh = 1280.0 * (battPct / 100.0) * 0.85
        val runtimeHours = if (totalLoadW > 0.1) usableWh / totalLoadW else null

        return SolarTelemetry(
            panelVoltageV = pvVoltage,
            panelCurrentA = pvCurrent,
            solarPowerW = pvPower,
            batteryVoltageV = battVoltage,
            batteryPercent = battPct,
            chargingStatus = if (pvPower > totalLoadW) "Charging (MPPT Bulk)" else "Discharging",
            estimatedRuntimeHours = runtimeHours,
            loadPowerW = totalLoadW,
            systemEnergyStatus = "Healthy • Net Surplus",
            bmsSpecsAvailable = true,
            batterySpecNote = "Demo Spec: 12.8V 100Ah LiFePO4 + INA226 BMS (1,280 Wh nominal)",
            sourceMode = DataSourceMode.DEMO_SAMPLE,
            generationHistory24h = listOf(0f, 0f, 18f, 52f, 78f, 89f, 84f, pvPower.toFloat())
        )
    }
}
