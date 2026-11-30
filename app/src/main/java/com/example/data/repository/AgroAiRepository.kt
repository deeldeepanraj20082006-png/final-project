package com.example.data.repository

import android.util.Log
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.DataSourceMode
import com.example.data.model.CropSpec
import com.example.data.model.FarmerProfile
import com.example.data.model.SensorReading
import com.example.data.model.WeatherForecast
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiCropPredictionInsight(
    val topCropSummary: String,
    val sowingAdvice: String,
    val irrigationAdvice: String,
    val riskWatch: String
)

class AgroAiRepository {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    private val structuredCropModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "topCropSummary" to Schema.string("Concise recommendation summary in the farmer's language"),
                "sowingAdvice" to Schema.string("Best sowing window and soil prep guidance"),
                "irrigationAdvice" to Schema.string("Water requirement and scheduling advice"),
                "riskWatch" to Schema.string("Weather or pest watchpoints based on dataset")
            )
        )
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    fun streamAssistantReply(
        userQuery: String,
        language: AppLanguage,
        profile: FarmerProfile?,
        sensors: List<SensorReading>,
        weather: WeatherForecast?,
        dataSourceMode: DataSourceMode
    ): Flow<String> = flow {
        val sensorSummary = sensors.joinToString("\n") { s ->
            val v = s.value?.let { String.format("%.1f %s (%s)", it, s.unit, s.status.name) } ?: "UNAVAILABLE"
            "- ${s.type.name}: $v [mode=${s.sourceMode.name}]"
        }
        val weatherSummary = if (weather?.liveWeatherAvailable == true) {
            "Location=${weather.locationName}, Temp=${weather.currentTempC}°C, Humidity=${weather.currentHumidityPct}%, Rain=${weather.currentRainMm}mm"
        } else {
            "Live weather unavailable"
        }

        val prompt = buildString {
            appendLine("You are Agro Chitties, an empathetic, practical smart-agriculture voice assistant for farmers.")
            appendLine("TARGET LANGUAGE: ${language.englishName} (${language.nativeName}).")
            appendLine("IMPORTANT LANGUAGE RULE: Respond primarily in ${language.nativeName} (${language.englishName}). If the farmer writes or speaks mixed regional+English (such as Tanglish or Hinglish), respond warmly and clearly in ${language.nativeName} using simple farmer-friendly words.")
            appendLine("HONESTY RULE: Never invent sensor values. If a reading says UNAVAILABLE, tell the farmer clearly that the LoRa sensor is currently disconnected. If mode is DEMO_SAMPLE, mention gently that sample demonstration values are currently active.")
            appendLine("Never guarantee crop yield or market profit; clearly frame yield/profit as estimates.")
            appendLine()
            appendLine("FARM PROFILE:")
            appendLine("- Farm: ${profile?.farmName ?: "Farm"}, Region: ${profile?.regionName ?: "Unknown"}, Area: ${profile?.landAreaAcres ?: 3.5} acres")
            appendLine("- Soil: ${profile?.soilType ?: "Alluvial"}, Primary Crop: ${profile?.primaryCrop ?: "Paddy"}, Stage: ${profile?.growthStage ?: "VEGETATIVE"}")
            appendLine("- Data Source Mode: ${dataSourceMode.name}")
            appendLine()
            appendLine("LIVE / ACTIVE SENSOR SNAPSHOT:")
            appendLine(sensorSummary)
            appendLine()
            appendLine("WEATHER CONTEXT:")
            appendLine(weatherSummary)
            appendLine()
            appendLine("FARMER QUESTION:")
            appendLine(userQuery)
            appendLine()
            appendLine("Keep the reply clear, concise (3-6 short sentences), spoken-friendly, and directly grounded in the sensor values above.")
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                chatModel.generateContentStream(content { text(prompt) }).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("AI assistant returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI stream timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI stream failed", e)
            throw e
        }
    }

    suspend fun generateCropInsight(
        language: AppLanguage,
        seasonLabel: String,
        topCrop: CropSpec,
        soilType: String,
        landAreaAcres: Double,
        currentTempC: Double,
        soilMoisturePct: Double
    ): Result<AiCropPredictionInsight> {
        return try {
            val prompt = """
                Analyze this smart agriculture crop recommendation for a farmer in ${language.nativeName} (${language.englishName}).
                Season target: $seasonLabel
                Top recommended crop: ${topCrop.name}
                Growth duration: ${topCrop.growthDurationDays} days
                Sowing window: ${topCrop.sowingPeriod}
                Water requirement: ${topCrop.waterRequirementMm}
                Farm soil type: $soilType, Area: $landAreaAcres acres
                Observed temperature: $currentTempC °C, Soil moisture: $soilMoisturePct %
                Write every JSON field in clear, simple ${language.nativeName} (${language.englishName}). Do not guarantee yield.
            """.trimIndent()

            val response = withTimeout(60_000L) {
                structuredCropModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty JSON response from Gemini.")
            val obj = JSONObject(rawJson)
            Result.success(
                AiCropPredictionInsight(
                    topCropSummary = obj.optString("topCropSummary"),
                    sowingAdvice = obj.optString("sowingAdvice"),
                    irrigationAdvice = obj.optString("irrigationAdvice"),
                    riskWatch = obj.optString("riskWatch")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Crop insight timed out", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Crop insight failed", e)
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "AgroAiRepository"
    }
}
