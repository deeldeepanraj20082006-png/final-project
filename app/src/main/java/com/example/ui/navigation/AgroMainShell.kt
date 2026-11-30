package com.example.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.firebase.signOut
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.stringsFor
import com.example.data.model.SensorType
import com.example.data.repository.CropDatasetRepository
import com.example.ui.screens.CropPredictionScreen
import com.example.ui.screens.DeviceControlScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LiveSensorsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ReportsHistoryScreen
import com.example.ui.screens.SeasonalRecommendationsScreen
import com.example.ui.screens.SettingsProfileScreen
import com.example.ui.screens.SmartIrrigationScreen
import com.example.ui.screens.SolarMonitoringScreen
import com.example.ui.screens.VoiceAssistantScreen
import com.example.ui.screens.YieldProfitScreen
import com.example.ui.viewmodel.CropAiViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiState
import com.example.ui.viewmodel.VoiceAssistantViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgroMainShell(
    language: AppLanguage,
    mainVm: MainViewModel,
    cropVm: CropAiViewModel,
    voiceVm: VoiceAssistantViewModel,
    cropDataset: CropDatasetRepository
) {
    val strings = stringsFor(language)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteString = backStackEntry?.destination?.route ?: AgroRoute.HOME_DASHBOARD.route
    val currentRoute = AgroRoute.entries.firstOrNull { it.route == currentRouteString } ?: AgroRoute.HOME_DASHBOARD

    val profileState by mainVm.profileState.collectAsStateWithLifecycle()
    val devicesState by mainVm.devicesState.collectAsStateWithLifecycle()
    val irrigationLogsState by mainVm.irrigationLogsState.collectAsStateWithLifecycle()
    val alertsState by mainVm.alertsState.collectAsStateWithLifecycle()
    val cropPlansState by mainVm.cropPlansState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val devices = (devicesState as? UiState.Success)?.data.orEmpty()
    val irrigationLogs = (irrigationLogsState as? UiState.Success)?.data.orEmpty()
    val alerts = (alertsState as? UiState.Success)?.data.orEmpty()
    val cropPlans = (cropPlansState as? UiState.Success)?.data.orEmpty()
    val unreadAlertCount = alerts.count { !it.acknowledged }

    val dataSourceMode by mainVm.dataSourceMode.collectAsStateWithLifecycle()
    val gatewayNote by mainVm.gatewayStatusNote.collectAsStateWithLifecycle()
    val sensors by mainVm.sensors.collectAsStateWithLifecycle()
    val weather by mainVm.weather.collectAsStateWithLifecycle()
    val solar by mainVm.solarTelemetry.collectAsStateWithLifecycle()
    val irrigationEval by mainVm.irrigationEvaluation.collectAsStateWithLifecycle()
    val isRefreshing by mainVm.isRefreshing.collectAsStateWithLifecycle()
    val actionFeedback by mainVm.actionFeedback.collectAsStateWithLifecycle()

    val selectedSeason by cropVm.selectedSeason.collectAsStateWithLifecycle()
    val recommendations by cropVm.recommendations.collectAsStateWithLifecycle()
    val comparedCropIds by cropVm.comparedCropIds.collectAsStateWithLifecycle()
    val aiInsightState by cropVm.aiInsightState.collectAsStateWithLifecycle()
    val selectedCropForProfit by cropVm.selectedCropForProfit.collectAsStateWithLifecycle()
    val profitEstimate by cropVm.profitEstimate.collectAsStateWithLifecycle()
    val selectedStage by cropVm.selectedStage.collectAsStateWithLifecycle()
    val savePlanMessage by cropVm.saveMessage.collectAsStateWithLifecycle()

    val voiceMessages by voiceVm.messages.collectAsStateWithLifecycle()
    val voiceGenerating by voiceVm.isGenerating.collectAsStateWithLifecycle()
    val voiceAutoSpeak by voiceVm.autoSpeak.collectAsStateWithLifecycle()
    val voiceSpeaking by voiceVm.isSpeaking.collectAsStateWithLifecycle()
    val voiceError by voiceVm.errorBanner.collectAsStateWithLifecycle()

    LaunchedEffect(actionFeedback) {
        val msg = actionFeedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainVm.clearFeedback()
        }
    }

    LaunchedEffect(profile, sensors, weather) {
        val temp = sensors.firstOrNull { it.type == SensorType.TEMPERATURE }?.value
            ?: weather?.currentTempC ?: 30.5
        val moisture = sensors.firstOrNull { it.type == SensorType.SOIL_MOISTURE }?.value ?: 40.0
        val rain7d = weather?.dailyForecasts?.sumOf { it.rainSumMm } ?: 18.0
        cropVm.recomputeRecommendations(
            season = selectedSeason,
            tempC = temp,
            soilMoisturePct = moisture,
            soilType = profile?.soilType ?: "Alluvial",
            landAreaAcres = profile?.landAreaAcres ?: 3.5,
            forecastRain7dMm = rain7d
        )
    }

    val navigateTo: (AgroRoute) -> Unit = { target ->
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val primaryBottomTabs = listOf(
        AgroRoute.HOME_DASHBOARD to strings.tabHome,
        AgroRoute.LIVE_SENSORS to strings.tabSensors,
        AgroRoute.VOICE_ASSISTANT to strings.tabVoice,
        AgroRoute.CROP_PREDICTION to strings.tabCrops,
        AgroRoute.DEVICE_CONTROL to strings.tabControl
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                Text(
                    text = profile?.farmName ?: "Smart Farm",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    AgroRoute.entries.forEach { route ->
                        NavigationDrawerItem(
                            label = { Text(route.title(strings)) },
                            icon = { Icon(route.icon, contentDescription = null) },
                            selected = route == currentRoute,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navigateTo(route)
                            },
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("drawer_item_${route.route}")
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = currentRoute.title(strings),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_drawer_button")
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "Open Menu")
                            }
                        },
                        actions = {
                            Surface(
                                onClick = { navigateTo(AgroRoute.SETTINGS_PROFILE) },
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .testTag("topbar_language_pill")
                            ) {
                                Text(
                                    text = language.shortBadge,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(
                                onClick = { navigateTo(AgroRoute.NOTIFICATIONS) },
                                modifier = Modifier.testTag("topbar_notifications_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadAlertCount > 0) {
                                            Badge { Text(unreadAlertCount.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = strings.navNotifications)
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            primaryBottomTabs.forEach { (route, shortLabel) ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = { navigateTo(route) },
                                    icon = { Icon(route.icon, contentDescription = shortLabel) },
                                    label = { Text(shortLabel, maxLines = 1) },
                                    modifier = Modifier.testTag("bottom_tab_${route.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail {
                            primaryBottomTabs.forEach { (route, shortLabel) ->
                                NavigationRailItem(
                                    selected = currentRoute == route,
                                    onClick = { navigateTo(route) },
                                    icon = { Icon(route.icon, contentDescription = shortLabel) },
                                    label = { Text(shortLabel, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AgroRoute.HOME_DASHBOARD.route,
                            modifier = Modifier
                                .widthIn(max = 860.dp)
                                .fillMaxSize()
                        ) {
                            composable(AgroRoute.HOME_DASHBOARD.route) {
                                HomeDashboardScreen(
                                    strings = strings,
                                    profile = profile,
                                    dataSourceMode = dataSourceMode,
                                    gatewayNote = gatewayNote,
                                    sensors = sensors,
                                    weather = weather,
                                    solar = solar,
                                    irrigationEval = irrigationEval,
                                    alerts = alerts,
                                    isRefreshing = isRefreshing,
                                    onSwitchMode = mainVm::setDataSourceMode,
                                    onRefresh = mainVm::refreshAll,
                                    onReadDashboardAloud = {
                                        voiceVm.readDashboardAloud(
                                            language = language,
                                            profile = profile,
                                            sensors = sensors,
                                            irrigationHeadline = irrigationEval.headline,
                                            dataSourceMode = dataSourceMode
                                        )
                                        navigateTo(AgroRoute.VOICE_ASSISTANT)
                                    },
                                    onNavigate = navigateTo
                                )
                            }

                            composable(AgroRoute.LIVE_SENSORS.route) {
                                LiveSensorsScreen(
                                    strings = strings,
                                    dataSourceMode = dataSourceMode,
                                    gatewayNote = gatewayNote,
                                    sensors = sensors,
                                    onSwitchMode = mainVm::setDataSourceMode,
                                    onRefresh = mainVm::refreshAll,
                                    onOpenSettings = { navigateTo(AgroRoute.SETTINGS_PROFILE) },
                                    onOpenReports = { navigateTo(AgroRoute.REPORTS_HISTORY) }
                                )
                            }

                            composable(AgroRoute.CROP_PREDICTION.route) {
                                val temp = sensors.firstOrNull { it.type == SensorType.TEMPERATURE }?.value
                                    ?: weather?.currentTempC ?: 30.5
                                val moisture = sensors.firstOrNull { it.type == SensorType.SOIL_MOISTURE }?.value ?: 40.0
                                val rain7d = weather?.dailyForecasts?.sumOf { it.rainSumMm } ?: 18.0
                                CropPredictionScreen(
                                    strings = strings,
                                    profile = profile,
                                    selectedSeason = selectedSeason,
                                    recommendations = recommendations,
                                    comparedCropIds = comparedCropIds,
                                    aiInsightState = aiInsightState,
                                    onSelectSeason = { season ->
                                        cropVm.selectSeason(
                                            season = season,
                                            tempC = temp,
                                            soilMoisturePct = moisture,
                                            soilType = profile?.soilType ?: "Alluvial",
                                            landAreaAcres = profile?.landAreaAcres ?: 3.5,
                                            forecastRain7dMm = rain7d
                                        )
                                    },
                                    onToggleCompare = cropVm::toggleCompareCrop,
                                    onAnalyzeWithAi = {
                                        cropVm.fetchAiCropInsight(
                                            language = language,
                                            soilType = profile?.soilType ?: "Alluvial",
                                            landAreaAcres = profile?.landAreaAcres ?: 3.5,
                                            tempC = temp,
                                            soilMoisturePct = moisture
                                        )
                                    },
                                    onEstimateProfit = { rec ->
                                        cropVm.selectCropForProfit(rec.crop, profile?.landAreaAcres ?: 3.5)
                                        navigateTo(AgroRoute.YIELD_PROFIT)
                                    }
                                )
                            }

                            composable(AgroRoute.YIELD_PROFIT.route) {
                                YieldProfitScreen(
                                    strings = strings,
                                    allCrops = cropVm.allCrops(),
                                    selectedCrop = selectedCropForProfit,
                                    initialAcres = profile?.landAreaAcres ?: 3.5,
                                    estimate = profitEstimate,
                                    savedPlans = cropPlans,
                                    saveMessage = savePlanMessage,
                                    onSelectCrop = cropVm::selectCropForProfit,
                                    onCalculate = cropVm::calculateProfit,
                                    onSavePlan = cropVm::saveProfitPlanToCloud,
                                    onAskAiAboutCrop = { prompt ->
                                        voiceVm.sendQuery(
                                            query = prompt,
                                            language = language,
                                            profile = profile,
                                            sensors = sensors,
                                            weather = weather,
                                            dataSourceMode = dataSourceMode
                                        )
                                        navigateTo(AgroRoute.VOICE_ASSISTANT)
                                    }
                                )
                            }

                            composable(AgroRoute.SMART_IRRIGATION.route) {
                                SmartIrrigationScreen(
                                    strings = strings,
                                    profile = profile,
                                    evaluation = irrigationEval,
                                    logs = irrigationLogs,
                                    onToggleAutoIrrigation = mainVm::toggleAutoIrrigation,
                                    onRunSmartCheck = { mainVm.runSmartIrrigationCheck(manualOverride = false) },
                                    onManualOverride = { mainVm.runSmartIrrigationCheck(manualOverride = true) }
                                )
                            }

                            composable(AgroRoute.SEASONAL_ADVICE.route) {
                                SeasonalRecommendationsScreen(
                                    strings = strings,
                                    allCrops = cropVm.allCrops(),
                                    selectedCrop = selectedCropForProfit,
                                    selectedStage = selectedStage,
                                    weather = weather,
                                    recommendations = recommendations,
                                    onSelectCrop = { crop ->
                                        cropVm.selectCropForProfit(crop, profile?.landAreaAcres ?: 3.5)
                                    },
                                    onSelectStage = cropVm::selectStage
                                )
                            }

                            composable(AgroRoute.NOTIFICATIONS.route) {
                                NotificationsScreen(
                                    strings = strings,
                                    profile = profile,
                                    alerts = alerts,
                                    onAcknowledgeAlert = mainVm::acknowledgeAlert,
                                    onUpdateAlertPrefs = mainVm::saveFarmProfile
                                )
                            }

                            composable(AgroRoute.VOICE_ASSISTANT.route) {
                                VoiceAssistantScreen(
                                    language = language,
                                    strings = strings,
                                    messages = voiceMessages,
                                    isGenerating = voiceGenerating,
                                    autoSpeak = voiceAutoSpeak,
                                    isSpeaking = voiceSpeaking,
                                    errorBanner = voiceError,
                                    onToggleAutoSpeak = voiceVm::setAutoSpeak,
                                    onStopSpeaking = voiceVm::stopSpeaking,
                                    onReplayMessage = { msg -> voiceVm.speakText(msg, language) },
                                    onSendQuery = { q ->
                                        voiceVm.sendQuery(
                                            query = q,
                                            language = language,
                                            profile = profile,
                                            sensors = sensors,
                                            weather = weather,
                                            dataSourceMode = dataSourceMode
                                        )
                                    }
                                )
                            }

                            composable(AgroRoute.SOLAR_BATTERY.route) {
                                SolarMonitoringScreen(
                                    strings = strings,
                                    solar = solar
                                )
                            }

                            composable(AgroRoute.DEVICE_CONTROL.route) {
                                DeviceControlScreen(
                                    strings = strings,
                                    dataSourceMode = dataSourceMode,
                                    gatewayUrl = profile?.gatewayUrl,
                                    devices = devices,
                                    onToggleDevice = mainVm::toggleDevice,
                                    onSetMode = mainVm::setDeviceMode
                                )
                            }

                            composable(AgroRoute.REPORTS_HISTORY.route) {
                                ReportsHistoryScreen(
                                    strings = strings,
                                    profile = profile,
                                    dataSourceMode = dataSourceMode,
                                    sensors = sensors,
                                    irrigationLogs = irrigationLogs
                                )
                            }

                            composable(AgroRoute.SETTINGS_PROFILE.route) {
                                SettingsProfileScreen(
                                    language = language,
                                    strings = strings,
                                    profile = profile,
                                    regionPresets = cropDataset.regionPresets,
                                    soilTypes = cropDataset.soilTypes,
                                    crops = cropDataset.crops,
                                    onLanguageChange = mainVm::updateLanguage,
                                    onSaveProfile = { updated ->
                                        mainVm.saveFarmProfile(updated)
                                        Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                                    },
                                    onSignOut = {
                                        signOut(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
