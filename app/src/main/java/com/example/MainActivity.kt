package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppMode
import com.example.model.NavigationTab
import com.example.ui.components.AccountAuthModal
import com.example.ui.components.BottomNavBar
import com.example.ui.components.HeaderTopBar
import com.example.ui.screens.BatteryDiagnosticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmergencySafetyScreen
import com.example.ui.screens.PitchPresentationScreen
import com.example.ui.screens.RoadsideServiceScreen
import com.example.ui.screens.StationLocatorScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.SmartChargeTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SmartChargeApplication.ensureFirebaseInitialized(applicationContext)
        enableEdgeToEdge()
        setContent {
            SmartChargeApp()
        }
    }
}

@Composable
fun SmartChargeApp(viewModel: MainViewModel = viewModel()) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val appMode by viewModel.appMode.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val userAccounts by viewModel.userAccounts.collectAsStateWithLifecycle()
    val authUiState by viewModel.authUiState.collectAsStateWithLifecycle()
    val vehicle by viewModel.vehicleState.collectAsStateWithLifecycle()
    val stations by viewModel.stations.collectAsStateWithLifecycle()
    val selectedStation by viewModel.selectedStation.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val chargerFilter by viewModel.chargerTypeFilter.collectAsStateWithLifecycle()

    val isSosActive by viewModel.isSosActive.collectAsStateWithLifecycle()
    val sosCountdown by viewModel.sosCountdown.collectAsStateWithLifecycle()
    val incidentReason by viewModel.incidentReason.collectAsStateWithLifecycle()
    val familyNotified by viewModel.familyNotified.collectAsStateWithLifecycle()
    val hospitalNotified by viewModel.hospitalNotified.collectAsStateWithLifecycle()
    val rescueNotified by viewModel.rescueNotified.collectAsStateWithLifecycle()

    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()
    val roadsideRequests by viewModel.roadsideRequests.collectAsStateWithLifecycle()

    val slides by viewModel.slides.collectAsStateWithLifecycle()
    val currentSlideIndex by viewModel.currentSlideIndex.collectAsStateWithLifecycle()
    val isAutoPlayingSlides by viewModel.isAutoPlayingSlides.collectAsStateWithLifecycle()

    val lowBatteryNotification by viewModel.lowBatteryNotification.collectAsStateWithLifecycle()
    val accidentSensorData by viewModel.accidentSensorData.collectAsStateWithLifecycle()
    val isStationsLoading by viewModel.isStationsLoading.collectAsStateWithLifecycle()
    val isProfileLoading by viewModel.isProfileLoading.collectAsStateWithLifecycle()
    val tripLogs by viewModel.tripLogs.collectAsStateWithLifecycle()
    val weatherImpact by viewModel.weatherImpact.collectAsStateWithLifecycle()
    val isWeatherLoading by viewModel.isWeatherLoading.collectAsStateWithLifecycle()
    val greenMilesStats by viewModel.greenMilesStats.collectAsStateWithLifecycle()
    val greenLeaderboard by viewModel.greenLeaderboard.collectAsStateWithLifecycle()
    val greenRewards by viewModel.greenRewards.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showAccountDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.initAccidentSensors(context.applicationContext)
    }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    SmartChargeTheme(themeMode = themeMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                HeaderTopBar(
                    currentMode = appMode,
                    activeUser = activeUser,
                    batteryPercent = vehicle.batteryPercent,
                    isSosActive = isSosActive,
                    themeMode = themeMode,
                    onModeChange = { viewModel.setAppMode(it) },
                    onOpenAccountDialog = { showAccountDialog = true },
                    onTriggerSos = {
                        viewModel.setAppMode(AppMode.INTERACTIVE_APP)
                        viewModel.setNavigationTab(NavigationTab.EMERGENCY_SOS)
                        viewModel.triggerSosIncident("Manual Emergency SOS Button Pressed")
                    },
                    onCycleThemeMode = { viewModel.cycleThemeMode() }
                )
            },
        bottomBar = {
            AnimatedVisibility(
                visible = appMode == AppMode.INTERACTIVE_APP,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                BottomNavBar(
                    currentTab = currentTab,
                    isSosActive = isSosActive,
                    onTabSelected = { viewModel.setNavigationTab(it) }
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (appMode == AppMode.PRESENTATION_DECK) {
                PitchPresentationScreen(
                    slides = slides,
                    currentSlideIndex = currentSlideIndex,
                    isAutoPlaying = isAutoPlayingSlides,
                    onNextSlide = { viewModel.nextSlide() },
                    onPrevSlide = { viewModel.prevSlide() },
                    onGoToSlide = { viewModel.goToSlide(it) },
                    onToggleAutoPlay = { viewModel.toggleSlideshowAutoPlay() },
                    onSwitchToInteractiveApp = { tab ->
                        viewModel.setAppMode(AppMode.INTERACTIVE_APP)
                        viewModel.setNavigationTab(tab)
                    }
                )
            } else {
                when (currentTab) {
                    NavigationTab.DASHBOARD -> DashboardScreen(
                        user = activeUser,
                        vehicle = vehicle,
                        isSosActive = isSosActive,
                        sosCountdown = sosCountdown,
                        lowBatteryNotification = lowBatteryNotification,
                        tripLogs = tripLogs,
                        weatherImpact = weatherImpact,
                        isWeatherLoading = isWeatherLoading,
                        greenMilesStats = greenMilesStats,
                        greenLeaderboard = greenLeaderboard,
                        greenRewards = greenRewards,
                        onNavigateTab = { viewModel.setNavigationTab(it) },
                        onToggleCharging = { viewModel.toggleCharging() },
                        onToggleRiding = { viewModel.toggleRidingSimulation() },
                        onSetDriveMode = { viewModel.setDriveMode(it) },
                        onTriggerSos = { reason ->
                            viewModel.setNavigationTab(NavigationTab.EMERGENCY_SOS)
                            viewModel.triggerSosIncident(reason)
                        },
                        onCancelSos = { viewModel.cancelSos() },
                        onDismissLowBatteryAlert = { viewModel.dismissLowBatteryNotification() },
                        onSimulateLowBattery = { viewModel.simulateLowBattery() },
                        onRecordNewTrip = { viewModel.recordSimulatedTrip() },
                        onFetchWeatherByCity = { city -> viewModel.fetchWeatherByCity(city) },
                        onSimulateTempScenario = { temp -> viewModel.simulateTempScenario(temp) },
                        onPreconditionBattery = { viewModel.preconditionBattery() },
                        onCallEmergencyServices = { viewModel.callEmergencyServicesDirectly() },
                        onSendSosToFamily = { msg -> viewModel.sendInstantSosToFamily(msg) },
                        onClaimGreenBonus = { viewModel.claimGreenBonus() },
                        onRedeemReward = { rewardId -> viewModel.redeemGreenReward(rewardId) },
                        onShowMessage = { viewModel.showUserMessage(it) }
                    )

                    NavigationTab.STATIONS -> StationLocatorScreen(
                        stations = stations,
                        searchQuery = searchQuery,
                        chargerFilter = chargerFilter,
                        selectedStation = selectedStation,
                        isLoading = isStationsLoading,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onFilterChange = { viewModel.setChargerTypeFilter(it) },
                        onSelectStation = { viewModel.selectStation(it) },
                        onReserveSlot = { st, slot -> viewModel.reserveChargingSlot(st, slot) },
                        onShowMessage = { viewModel.showUserMessage(it) },
                        onRefresh = { viewModel.refreshStationsData() }
                    )

                    NavigationTab.DIAGNOSTICS -> BatteryDiagnosticsScreen(
                        vehicle = vehicle,
                        onNavigateTab = { viewModel.setNavigationTab(it) },
                        onShowMessage = { viewModel.showUserMessage(it) }
                    )

                    NavigationTab.EMERGENCY_SOS -> EmergencySafetyScreen(
                        user = activeUser,
                        isSosActive = isSosActive,
                        sosCountdown = sosCountdown,
                        incidentReason = incidentReason,
                        familyNotified = familyNotified,
                        hospitalNotified = hospitalNotified,
                        rescueNotified = rescueNotified,
                        sensorData = accidentSensorData,
                        onTriggerSos = { reason -> viewModel.triggerSosIncident(reason) },
                        onCancelSos = { viewModel.cancelSos() },
                        onSimulateSensorImpact = { viewModel.simulateAccidentImpact() },
                        onAddContact = { name, rel, phone -> viewModel.addEmergencyContact(name, rel, phone) },
                        onRemoveContact = { id -> viewModel.removeEmergencyContact(id) }
                    )

                    NavigationTab.ROADSIDE -> RoadsideServiceScreen(
                        roadsideRequests = roadsideRequests,
                        onRequestService = { type, note -> viewModel.requestRoadsideService(type, note) },
                        onShowMessage = { viewModel.showUserMessage(it) }
                    )

                    NavigationTab.PROFILE -> UserProfileScreen(
                        user = activeUser,
                        vehicle = vehicle,
                        authUiState = authUiState,
                        themeMode = themeMode,
                        isLoading = isProfileLoading,
                        onUpdateProfile = { name, email, phone, evModel, capacity, blood, notes ->
                            viewModel.updateActiveUserProfile(name, email, phone, evModel, capacity, blood, notes)
                        },
                        onOpenAuthModal = { showAccountDialog = true },
                        onSignOutFirebase = { viewModel.signOutFirebase() },
                        onNavigateTab = { viewModel.setNavigationTab(it) },
                        onShowMessage = { viewModel.showUserMessage(it) },
                        onSelectThemeMode = { viewModel.setThemeMode(it) },
                        onRefresh = { viewModel.refreshProfileData() }
                    )
                }
            }
        }

        // User Account Switcher / Firebase Auth Modal Dialog
        if (showAccountDialog) {
            AccountAuthModal(
                activeUser = activeUser,
                userAccounts = userAccounts,
                authUiState = authUiState,
                onSelectUser = { viewModel.selectUserAccount(it) },
                onCreateAccount = { name, email, phone, evModel ->
                    viewModel.createNewUserAccount(name, email, phone, evModel)
                },
                onSignUpFirebase = { email, pass, name, phone, evModel, onDone ->
                    viewModel.signUpWithFirebase(email, pass, name, phone, evModel, onDone)
                },
                onSignInFirebase = { email, pass, onDone ->
                    viewModel.signInWithFirebase(email, pass, onDone)
                },
                onSendPasswordResetFirebase = { email, onDone ->
                    viewModel.sendPasswordResetFirebase(email, onDone)
                },
                onSignOutFirebase = { viewModel.signOutFirebase() },
                onClearAuthError = { viewModel.clearAuthError() },
                onDismiss = { showAccountDialog = false }
            )
        }
    }
}
}
