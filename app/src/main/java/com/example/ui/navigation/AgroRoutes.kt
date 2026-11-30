package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.i18n.AgroStrings

enum class AgroRoute(
    val route: String,
    val icon: ImageVector
) {
    HOME_DASHBOARD("home_dashboard", Icons.Default.Dashboard),
    LIVE_SENSORS("live_sensors", Icons.Default.Sensors),
    CROP_PREDICTION("crop_prediction", Icons.Default.Agriculture),
    YIELD_PROFIT("yield_profit", Icons.Default.AttachMoney),
    SMART_IRRIGATION("smart_irrigation", Icons.Default.WaterDrop),
    SEASONAL_ADVICE("seasonal_advice", Icons.Default.CalendarMonth),
    NOTIFICATIONS("notifications", Icons.Default.Notifications),
    VOICE_ASSISTANT("voice_assistant", Icons.Default.Mic),
    SOLAR_BATTERY("solar_battery", Icons.Default.SolarPower),
    DEVICE_CONTROL("device_control", Icons.Default.PowerSettingsNew),
    REPORTS_HISTORY("reports_history", Icons.AutoMirrored.Filled.ShowChart),
    SETTINGS_PROFILE("settings_profile", Icons.Default.Settings);

    fun title(s: AgroStrings): String = when (this) {
        HOME_DASHBOARD -> s.navDashboard
        LIVE_SENSORS -> s.navLiveSensors
        CROP_PREDICTION -> s.navCropPrediction
        YIELD_PROFIT -> s.navYieldProfit
        SMART_IRRIGATION -> s.navSmartIrrigation
        SEASONAL_ADVICE -> s.navSeasonalAdvice
        NOTIFICATIONS -> s.navNotifications
        VOICE_ASSISTANT -> s.navVoiceAssistant
        SOLAR_BATTERY -> s.navSolarBattery
        DEVICE_CONTROL -> s.navDeviceControl
        REPORTS_HISTORY -> s.navReportsHistory
        SETTINGS_PROFILE -> s.navSettingsProfile
    }
}
