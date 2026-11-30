package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GatewayTelemetryPayload(
    val nodeId: String = "LORA-NODE-01",
    val temperatureC: Double? = null,
    val humidityPct: Double? = null,
    val soilMoisturePct: Double? = null,
    val soilTempC: Double? = null,
    val rainfallMm: Double? = null,
    val pressureHpa: Double? = null,
    val waterLevelPct: Double? = null,
    val waterFlowLpm: Double? = null,
    val lightLux: Double? = null,
    val solarVoltageV: Double? = null,
    val solarCurrentA: Double? = null,
    val batteryVoltageV: Double? = null,
    val batteryPct: Double? = null,
    val batteryCapacityAh: Double? = null,
    val loadPowerW: Double? = null,
    val rssiDbm: Int? = null
)

/**
 * Communicates with an internet-connected ESP32 LoRa Gateway bridge (Wi-Fi/4G).
 * LoRa RF (~15 km target range, terrain/antenna dependent) runs between field ESP32 nodes
 * and the gateway; the mobile app connects to the gateway via HTTPS/HTTP or Cloud Firestore.
 */
class LoRaGatewayClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(GatewayTelemetryPayload::class.java)

    suspend fun fetchTelemetry(gatewayBaseUrl: String): Result<GatewayTelemetryPayload> =
        withContext(Dispatchers.IO) {
            val cleanBase = gatewayBaseUrl.trim().trimEnd('/')
            if (cleanBase.isBlank() || (!cleanBase.startsWith("http://") && !cleanBase.startsWith("https://"))) {
                return@withContext Result.failure(
                    IllegalArgumentException("Invalid gateway URL. Enter http://<gateway-ip> or https://<domain>")
                )
            }
            try {
                val url = if (cleanBase.endsWith("/telemetry")) cleanBase else "$cleanBase/api/telemetry"
                val request = Request.Builder().url(url).get().build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException("Gateway returned HTTP ${response.code}")
                        )
                    }
                    val body = response.body?.string().orEmpty()
                    val parsed = adapter.fromJson(body)
                        ?: return@withContext Result.failure(IllegalStateException("Empty gateway payload"))
                    Result.success(parsed)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun sendRelayCommand(
        gatewayBaseUrl: String,
        nodeId: String,
        deviceId: String,
        turnOn: Boolean
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanBase = gatewayBaseUrl.trim().trimEnd('/')
        if (cleanBase.isBlank() || (!cleanBase.startsWith("http://") && !cleanBase.startsWith("https://"))) {
            return@withContext Result.failure(
                IllegalStateException("No internet-connected LoRa gateway URL configured.")
            )
        }
        try {
            val url = if (cleanBase.endsWith("/control")) cleanBase else "$cleanBase/api/control"
            val json = JSONObject().apply {
                put("nodeId", nodeId)
                put("deviceId", deviceId)
                put("state", if (turnOn) "ON" else "OFF")
            }.toString()
            val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(url).post(body).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Gateway HTTP ${response.code}"))
                }
                Result.success("Dispatched via LoRa Gateway ($nodeId -> ${if (turnOn) "ON" else "OFF"})")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
