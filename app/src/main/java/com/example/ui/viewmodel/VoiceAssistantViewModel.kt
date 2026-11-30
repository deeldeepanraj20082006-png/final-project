package com.example.ui.viewmodel

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.DataSourceMode
import com.example.data.model.FarmerProfile
import com.example.data.model.SensorReading
import com.example.data.model.SensorType
import com.example.data.model.VoiceChatMessage
import com.example.data.model.WeatherForecast
import com.example.data.repository.AgroAiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class VoiceAssistantViewModel(
    appContext: Context,
    private val aiRepo: AgroAiRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<VoiceChatMessage>>(emptyList())
    val messages: StateFlow<List<VoiceChatMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _autoSpeak = MutableStateFlow(true)
    val autoSpeak: StateFlow<Boolean> = _autoSpeak.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var currentTtsLanguage = AppLanguage.ENGLISH

    init {
        tts = TextToSpeech(appContext.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.language = currentTtsLanguage.toLocale()
            }
        }
    }

    fun setAutoSpeak(enabled: Boolean) {
        _autoSpeak.value = enabled
        if (!enabled) stopSpeaking()
    }

    fun speakText(text: String, language: AppLanguage) {
        if (!ttsReady) return
        currentTtsLanguage = language
        tts?.language = language.toLocale()
        _isSpeaking.value = true
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun sendQuery(
        query: String,
        language: AppLanguage,
        profile: FarmerProfile?,
        sensors: List<SensorReading>,
        weather: WeatherForecast?,
        dataSourceMode: DataSourceMode
    ) {
        val trimmed = query.trim()
        if (trimmed.isBlank() || _isGenerating.value) return

        _errorBanner.value = null
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val userMsg = VoiceChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = trimmed,
            timestampLabel = timeStr
        )
        val assistantId = UUID.randomUUID().toString()
        val placeholderMsg = VoiceChatMessage(
            id = assistantId,
            fromUser = false,
            text = "...",
            timestampLabel = timeStr,
            streaming = true
        )
        _messages.value = _messages.value + userMsg + placeholderMsg
        _isGenerating.value = true

        viewModelScope.launch {
            var finalReply = ""
            try {
                aiRepo.streamAssistantReply(
                    userQuery = trimmed,
                    language = language,
                    profile = profile,
                    sensors = sensors,
                    weather = weather,
                    dataSourceMode = dataSourceMode
                ).collect { partial ->
                    finalReply = partial
                    _messages.value = _messages.value.map {
                        if (it.id == assistantId) it.copy(text = partial, streaming = true) else it
                    }
                }
                _messages.value = _messages.value.map {
                    if (it.id == assistantId) it.copy(text = finalReply, streaming = false) else it
                }
                if (_autoSpeak.value && finalReply.isNotBlank()) {
                    speakText(finalReply, language)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Assistant stream timed out", e)
                val msg = "Assistant timed out after 60 seconds. Please try again."
                _errorBanner.value = msg
                _messages.value = _messages.value.map {
                    if (it.id == assistantId) it.copy(text = msg, streaming = false) else it
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant failed", e)
                val msg = e.localizedMessage ?: "Failed to contact Gemini AI assistant."
                _errorBanner.value = msg
                _messages.value = _messages.value.map {
                    if (it.id == assistantId) it.copy(text = "Error: $msg", streaming = false) else it
                }
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun readDashboardAloud(
        language: AppLanguage,
        profile: FarmerProfile?,
        sensors: List<SensorReading>,
        irrigationHeadline: String,
        dataSourceMode: DataSourceMode
    ) {
        val moisture = sensors.firstOrNull { it.type == SensorType.SOIL_MOISTURE }?.value
        val temp = sensors.firstOrNull { it.type == SensorType.TEMPERATURE }?.value
        val water = sensors.firstOrNull { it.type == SensorType.WATER_LEVEL }?.value

        val prompt = buildString {
            append("Give a warm, 3-sentence spoken dashboard summary for the farmer ")
            append(profile?.farmerName ?: "")
            append(". Mention soil moisture (${moisture?.toInt() ?: "unavailable"}%), ")
            append("temperature (${temp?.toInt() ?: "unavailable"}°C), ")
            append("water level (${water?.toInt() ?: "unavailable"}%), and ")
            append("irrigation advice: $irrigationHeadline. ")
            if (dataSourceMode == DataSourceMode.DEMO_SAMPLE) {
                append("Mention briefly these are demonstration readings.")
            }
        }
        sendQuery(prompt, language, profile, sensors, null, dataSourceMode)
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }

    private companion object {
        const val TAG = "VoiceAssistantVM"
    }
}
