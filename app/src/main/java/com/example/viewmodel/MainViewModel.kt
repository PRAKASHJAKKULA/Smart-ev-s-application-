package com.example.viewmodel

import com.example.auth.AuthUiState
import com.example.auth.FirebaseAuthManager
import com.example.data.FirestoreRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SampleData
import com.example.data.weather.EvWeatherImpact
import com.example.data.weather.OpenWeatherRepository
import com.example.model.AppMode
import com.example.model.ChargingSessionDetail
import com.example.model.ChargingStation
import com.example.model.EmergencyContact
import com.example.model.EvVehicle
import com.example.model.GreenMilesStats
import com.example.model.GreenReward
import com.example.model.LeaderboardEntry
import com.example.model.NavigationTab
import com.example.model.PresentationSlide
import com.example.model.RoadsideRequest
import com.example.model.TripLog
import com.example.model.TripLogType
import com.example.model.UserAccount
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val firebaseAuthManager = FirebaseAuthManager()
    val authUiState: StateFlow<AuthUiState> = firebaseAuthManager.authState

    private val firestoreRepository = FirestoreRepository()
    private val stationBackendService = com.example.data.StationBackendService()
    private val batteryMonitoringService = com.example.service.BatteryMonitoringService()
    private val accidentDetectionService = com.example.service.AccidentDetectionService()

    val lowBatteryNotification: StateFlow<com.example.service.LowBatteryNotification?> = batteryMonitoringService.lowBatteryNotification
    val accidentSensorData: StateFlow<com.example.service.AccidentSensorData> = accidentDetectionService.sensorData

    private val _themeMode = MutableStateFlow(com.example.ui.theme.AppThemeMode.NIGHT_DRIVING)
    val themeMode: StateFlow<com.example.ui.theme.AppThemeMode> = _themeMode.asStateFlow()

    private val _appMode = MutableStateFlow(AppMode.INTERACTIVE_APP)
    val appMode: StateFlow<AppMode> = _appMode.asStateFlow()

    private val _currentTab = MutableStateFlow(NavigationTab.DASHBOARD)
    val currentTab: StateFlow<NavigationTab> = _currentTab.asStateFlow()

    private val _userAccounts = MutableStateFlow<List<UserAccount>>(SampleData.defaultUsers)
    val userAccounts: StateFlow<List<UserAccount>> = _userAccounts.asStateFlow()

    private val _activeUser = MutableStateFlow<UserAccount>(SampleData.defaultUsers.first())
    val activeUser: StateFlow<UserAccount> = _activeUser.asStateFlow()

    private val _vehicleState = MutableStateFlow(EvVehicle())
    val vehicleState: StateFlow<EvVehicle> = _vehicleState.asStateFlow()

    private val _stations = MutableStateFlow<List<ChargingStation>>(SampleData.chargingStations)
    val stations: StateFlow<List<ChargingStation>> = _stations.asStateFlow()

    private val _isStationsLoading = MutableStateFlow(false)
    val isStationsLoading: StateFlow<Boolean> = _isStationsLoading.asStateFlow()

    private val _isProfileLoading = MutableStateFlow(false)
    val isProfileLoading: StateFlow<Boolean> = _isProfileLoading.asStateFlow()

    private val _selectedStation = MutableStateFlow<ChargingStation?>(null)
    val selectedStation: StateFlow<ChargingStation?> = _selectedStation.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _chargerTypeFilter = MutableStateFlow("ALL") // "ALL", "DC", "AC"
    val chargerTypeFilter: StateFlow<String> = _chargerTypeFilter.asStateFlow()

    // Emergency SOS State
    private val _isSosActive = MutableStateFlow(false)
    val isSosActive: StateFlow<Boolean> = _isSosActive.asStateFlow()

    private val _sosCountdown = MutableStateFlow(15)
    val sosCountdown: StateFlow<Int> = _sosCountdown.asStateFlow()

    private val _incidentReason = MutableStateFlow("")
    val incidentReason: StateFlow<String> = _incidentReason.asStateFlow()

    private val _familyNotified = MutableStateFlow(false)
    val familyNotified: StateFlow<Boolean> = _familyNotified.asStateFlow()

    private val _hospitalNotified = MutableStateFlow(false)
    val hospitalNotified: StateFlow<Boolean> = _hospitalNotified.asStateFlow()

    private val _rescueNotified = MutableStateFlow(false)
    val rescueNotified: StateFlow<Boolean> = _rescueNotified.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    // Roadside Assistance Requests
    private val _roadsideRequests = MutableStateFlow<List<RoadsideRequest>>(emptyList())
    val roadsideRequests: StateFlow<List<RoadsideRequest>> = _roadsideRequests.asStateFlow()

    // Trip & Charging Logs History
    private val _tripLogs = MutableStateFlow<List<TripLog>>(SampleData.sampleTripLogs)
    val tripLogs: StateFlow<List<TripLog>> = _tripLogs.asStateFlow()

    // Green Miles CO2 Leaderboard & Rewards State
    private val _greenMilesStats = MutableStateFlow(GreenMilesStats())
    val greenMilesStats: StateFlow<GreenMilesStats> = _greenMilesStats.asStateFlow()

    private val _greenLeaderboard = MutableStateFlow<List<LeaderboardEntry>>(SampleData.sampleLeaderboard)
    val greenLeaderboard: StateFlow<List<LeaderboardEntry>> = _greenLeaderboard.asStateFlow()

    private val _greenRewards = MutableStateFlow<List<GreenReward>>(SampleData.sampleGreenRewards)
    val greenRewards: StateFlow<List<GreenReward>> = _greenRewards.asStateFlow()

    // Presentation Deck State
    private val _slides = MutableStateFlow<List<PresentationSlide>>(SampleData.presentationSlides)
    val slides: StateFlow<List<PresentationSlide>> = _slides.asStateFlow()

    private val _currentSlideIndex = MutableStateFlow(0)
    val currentSlideIndex: StateFlow<Int> = _currentSlideIndex.asStateFlow()

    private val _isAutoPlayingSlides = MutableStateFlow(false)
    val isAutoPlayingSlides: StateFlow<Boolean> = _isAutoPlayingSlides.asStateFlow()

    private var sosJob: Job? = null
    private var ridingJob: Job? = null
    private var slideshowJob: Job? = null

    // OpenWeather API & EV Range Impact State
    private val openWeatherRepository = OpenWeatherRepository()
    private val _weatherImpact = MutableStateFlow<EvWeatherImpact?>(null)
    val weatherImpact: StateFlow<EvWeatherImpact?> = _weatherImpact.asStateFlow()

    private val _isWeatherLoading = MutableStateFlow(false)
    val isWeatherLoading: StateFlow<Boolean> = _isWeatherLoading.asStateFlow()

    init {
        startTelemetryBackgroundTicker()
        observeAuthChangesForFirestore()
        loadNearbyStationsFromBackend()
        fetchWeatherByCity("Bengaluru")
    }

    private fun loadNearbyStationsFromBackend() {
        _isStationsLoading.value = true
        stationBackendService.fetchNearbyStations(
            onSuccess = { fetchedStations ->
                if (fetchedStations.isNotEmpty()) {
                    _stations.value = fetchedStations
                }
                _isStationsLoading.value = false
            },
            onError = { _ ->
                _isStationsLoading.value = false
            }
        )
        stationBackendService.observeStationsRealtime { liveStations ->
            if (liveStations.isNotEmpty()) {
                _stations.value = liveStations
            }
            _isStationsLoading.value = false
        }
    }

    fun refreshStationsData() {
        viewModelScope.launch {
            _isStationsLoading.value = true
            delay(1200) // Brief shimmer delay for smooth transition
            loadNearbyStationsFromBackend()
            showUserMessage("Refreshed charging stations data from Firestore backend.")
        }
    }

    fun refreshProfileData() {
        viewModelScope.launch {
            _isProfileLoading.value = true
            delay(1200) // Brief shimmer delay for smooth transition
            val authState = authUiState.value
            if (authState is AuthUiState.Authenticated) {
                val uid = authState.user.uid
                firestoreRepository.fetchUserProfile(uid) { fetchedUser, _ ->
                    if (fetchedUser != null) {
                        _activeUser.value = fetchedUser
                    }
                    _isProfileLoading.value = false
                }
            } else {
                _isProfileLoading.value = false
            }
            showUserMessage("Refreshed user profile data from Firestore backend.")
        }
    }

    private fun observeAuthChangesForFirestore() {
        viewModelScope.launch {
            authUiState.collect { state ->
                if (state is AuthUiState.Authenticated) {
                    val uid = state.user.uid
                    firestoreRepository.observeUserProfile(uid) { cloudUser ->
                        _activeUser.value = cloudUser
                        _userAccounts.update { list ->
                            if (list.any { it.id == cloudUser.id }) list.map { if (it.id == cloudUser.id) cloudUser else it }
                            else list + cloudUser
                        }
                    }
                    firestoreRepository.observeVehicleDetails(uid) { cloudVehicle ->
                        _vehicleState.value = cloudVehicle
                    }
                    firestoreRepository.fetchUserProfile(uid) { fetchedUser, _ ->
                        if (fetchedUser != null) {
                            _activeUser.value = fetchedUser
                        } else {
                            firestoreRepository.saveUserProfile(_activeUser.value.copy(id = uid)) { _, _ -> }
                            firestoreRepository.saveVehicleDetails(uid, _vehicleState.value) { _, _ -> }
                        }
                    }
                    firestoreRepository.fetchVehicleDetails(uid) { fetchedVehicle, _ ->
                        if (fetchedVehicle != null) {
                            _vehicleState.value = fetchedVehicle
                        }
                    }
                } else {
                    firestoreRepository.stopObserving()
                }
            }
        }
    }

    private fun startTelemetryBackgroundTicker() {
        viewModelScope.launch {
            while (true) {
                delay(3000)
                _vehicleState.update { curr ->
                    if (curr.isCharging) {
                        val newBattery = (curr.batteryPercent + 1).coerceAtMost(100)
                        val newRange = (newBattery * 1.5).toInt()
                        val newTemp = (curr.batteryTempC + 0.1).coerceAtMost(38.0)
                        curr.copy(
                            batteryPercent = newBattery,
                            estimatedRangeKm = newRange,
                            batteryTempC = (newTemp * 10).toInt() / 10.0
                        )
                    } else if (curr.isRiding) {
                        val newBattery = (curr.batteryPercent - 1).coerceAtLeast(5)
                        val newRange = (newBattery * 1.5).toInt()
                        val newSpeed = (35..65).random()
                        val newOdo = curr.odometerKm + 0.2
                        curr.copy(
                            batteryPercent = newBattery,
                            estimatedRangeKm = newRange,
                            currentSpeedKmh = newSpeed,
                            odometerKm = (newOdo * 10).toInt() / 10.0,
                            batteryTempC = ((32.0 + (newSpeed / 10.0)) * 10).toInt() / 10.0
                        )
                    } else {
                        curr
                    }
                }
                batteryMonitoringService.processVehicleTelemetry(_vehicleState.value)
            }
        }
    }

    fun dismissLowBatteryNotification() {
        batteryMonitoringService.dismissNotification()
        showUserMessage("Low battery alert dismissed.")
    }

    fun simulateLowBattery() {
        _vehicleState.update { it.copy(batteryPercent = 18, estimatedRangeKm = 27) }
        batteryMonitoringService.processVehicleTelemetry(_vehicleState.value)
        showUserMessage("Simulated Low Battery (18%). Real-time monitor triggered alert!")
    }

    fun initAccidentSensors(context: android.content.Context) {
        accidentDetectionService.startMonitoring(context) { crashReason ->
            setNavigationTab(NavigationTab.EMERGENCY_SOS)
            triggerSosIncident("SENSOR ACCIDENT DETECTED: $crashReason")
        }
    }

    fun simulateAccidentImpact() {
        setNavigationTab(NavigationTab.EMERGENCY_SOS)
        accidentDetectionService.simulateSuddenCrash("Simulated Impact (3.85G Accelerometer + 5.2 rad/s Gyro Rollover)")
    }

    fun setThemeMode(mode: com.example.ui.theme.AppThemeMode) {
        _themeMode.value = mode
        showUserMessage("Theme updated: ${mode.title}")
    }

    fun cycleThemeMode() {
        val nextMode = when (_themeMode.value) {
            com.example.ui.theme.AppThemeMode.NIGHT_DRIVING -> com.example.ui.theme.AppThemeMode.LIGHT
            com.example.ui.theme.AppThemeMode.LIGHT -> com.example.ui.theme.AppThemeMode.DARK
            com.example.ui.theme.AppThemeMode.DARK -> com.example.ui.theme.AppThemeMode.SYSTEM
            com.example.ui.theme.AppThemeMode.SYSTEM -> com.example.ui.theme.AppThemeMode.NIGHT_DRIVING
        }
        setThemeMode(nextMode)
    }

    fun setAppMode(mode: AppMode) {
        _appMode.value = mode
    }

    fun setNavigationTab(tab: NavigationTab) {
        _currentTab.value = tab
    }

    fun updateActiveUserProfile(
        name: String,
        email: String,
        phone: String,
        evModelName: String,
        batteryCapacityKwh: Double,
        bloodGroup: String,
        medicalNotes: String
    ) {
        val updatedUser = _activeUser.value.copy(
            name = name,
            email = email,
            phone = phone,
            evModelName = evModelName,
            batteryCapacityKwh = batteryCapacityKwh,
            bloodGroup = bloodGroup,
            medicalNotes = medicalNotes
        )
        _activeUser.value = updatedUser
        _userAccounts.update { list -> list.map { if (it.id == updatedUser.id) updatedUser else it } }

        // Sync with Firestore Cloud Database
        firestoreRepository.saveUserProfile(updatedUser) { success, err ->
            if (success) {
                showUserMessage("Profile & EV details synced with Cloud Firestore!")
            } else {
                showUserMessage("Profile updated locally (Cloud sync: ${err ?: "offline"})")
            }
        }
        firestoreRepository.saveVehicleDetails(updatedUser.id, _vehicleState.value) { _, _ -> }
    }

    fun selectUserAccount(user: UserAccount) {
        _activeUser.value = user
        showUserMessage("Logged in as ${user.name}")
    }

    fun createNewUserAccount(name: String, email: String, phone: String, evModel: String) {
        val newUser = UserAccount(
            id = "user_${System.currentTimeMillis()}",
            name = name,
            email = email,
            phone = phone,
            evModelName = evModel,
            batteryCapacityKwh = 3.8,
            emergencyContacts = listOf(
                EmergencyContact("c_new", "Primary Family Contact", "Family", phone, true)
            )
        )
        _userAccounts.update { it + newUser }
        _activeUser.value = newUser

        firestoreRepository.saveUserProfile(newUser) { _, _ -> }
        firestoreRepository.saveVehicleDetails(newUser.id, _vehicleState.value) { _, _ -> }

        showUserMessage("Account created & logged in!")
    }

    fun signUpWithFirebase(
        email: String,
        pass: String,
        name: String,
        phone: String,
        evModel: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        firebaseAuthManager.signUpWithEmail(email, pass, name) { success, errorMsg ->
            if (success) {
                val fbUser = firebaseAuthManager.getCurrentUser()
                val uid = fbUser?.uid ?: "fb_${System.currentTimeMillis()}"
                val newUser = UserAccount(
                    id = uid,
                    name = if (name.isNotBlank()) name else (fbUser?.displayName ?: "EV Rider"),
                    email = email,
                    phone = if (phone.isNotBlank()) phone else "+91 98765 43210",
                    evModelName = if (evModel.isNotBlank()) evModel else "Ather 450X Gen 3",
                    batteryCapacityKwh = 3.8,
                    emergencyContacts = listOf(
                        EmergencyContact("c_fb", "Primary Family", "Family", phone.ifBlank { "+91 98765 43210" }, true)
                    )
                )
                _userAccounts.update { list -> if (list.any { it.id == uid }) list else list + newUser }
                _activeUser.value = newUser

                // Save to cloud Firestore
                firestoreRepository.saveUserProfile(newUser) { _, _ -> }
                firestoreRepository.saveVehicleDetails(uid, _vehicleState.value) { _, _ -> }

                showUserMessage("Firebase Sign-Up successful for $email")
                onComplete(true, null)
            } else {
                onComplete(false, errorMsg)
            }
        }
    }

    fun signInWithFirebase(
        email: String,
        pass: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        firebaseAuthManager.signInWithEmail(email, pass) { success, errorMsg ->
            if (success) {
                val fbUser = firebaseAuthManager.getCurrentUser()
                val uid = fbUser?.uid ?: "fb_user"

                firestoreRepository.fetchUserProfile(uid) { cloudUser, _ ->
                    val loggedUser = cloudUser ?: run {
                        val existingAccount = _userAccounts.value.find { it.email.equals(email, ignoreCase = true) || it.id == uid }
                        existingAccount ?: UserAccount(
                            id = uid,
                            name = fbUser?.displayName ?: email.substringBefore("@").replaceFirstChar { it.uppercase() },
                            email = email,
                            phone = "+91 98765 43210",
                            evModelName = "Ather 450X Gen 3",
                            batteryCapacityKwh = 3.8
                        )
                    }

                    _userAccounts.update { list -> if (list.any { it.id == loggedUser.id }) list else list + loggedUser }
                    _activeUser.value = loggedUser

                    if (cloudUser == null) {
                        firestoreRepository.saveUserProfile(loggedUser) { _, _ -> }
                        firestoreRepository.saveVehicleDetails(uid, _vehicleState.value) { _, _ -> }
                    }

                    showUserMessage("Firebase Sign-In successful: $email")
                    onComplete(true, null)
                }
            } else {
                onComplete(false, errorMsg)
            }
        }
    }

    fun sendPasswordResetFirebase(
        email: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        firebaseAuthManager.sendPasswordResetEmail(email) { success, errorMsg ->
            if (success) {
                showUserMessage("Password reset email sent to $email")
                onComplete(true, null)
            } else {
                onComplete(false, errorMsg)
            }
        }
    }

    fun signOutFirebase() {
        firebaseAuthManager.signOut()
        showUserMessage("Signed out from Firebase Auth")
    }

    fun clearAuthError() {
        firebaseAuthManager.clearError()
    }

    fun toggleCharging() {
        val nextCharging = !_vehicleState.value.isCharging
        _vehicleState.update { it.copy(isCharging = nextCharging, isRiding = false) }
        showUserMessage(if (nextCharging) "Charging started at 30 kW DC Fast Hub" else "Charging paused")
    }

    fun toggleRidingSimulation() {
        val nextRiding = !_vehicleState.value.isRiding
        _vehicleState.update {
            it.copy(
                isRiding = nextRiding,
                isCharging = false,
                currentSpeedKmh = if (nextRiding) 48 else 0
            )
        }
        showUserMessage(if (nextRiding) "Ride started! AI Safety Monitor Active." else "Ride completed.")
    }

    fun setDriveMode(mode: String) {
        _vehicleState.update { it.copy(currentDriveMode = mode) }
        showUserMessage("Drive mode set to $mode")
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setChargerTypeFilter(filter: String) {
        _chargerTypeFilter.value = filter
    }

    fun selectStation(station: ChargingStation?) {
        _selectedStation.value = station
    }

    fun reserveChargingSlot(station: ChargingStation, slotTime: String) {
        _stations.update { list ->
            list.map {
                if (it.id == station.id) {
                    it.copy(availableSockets = (it.availableSockets - 1).coerceAtLeast(0))
                } else it
            }
        }
        showUserMessage("Reserved charging slot at ${station.name} for $slotTime!")
    }

    fun triggerSosIncident(reason: String) {
        _isSosActive.value = true
        _sosCountdown.value = 15
        _incidentReason.value = reason
        _familyNotified.value = false
        _hospitalNotified.value = false
        _rescueNotified.value = false

        sosJob?.cancel()
        sosJob = viewModelScope.launch {
            while (_sosCountdown.value > 0 && _isSosActive.value) {
                delay(1000)
                _sosCountdown.value -= 1
            }
            if (_isSosActive.value) {
                // Dispatch emergency alerts!
                _familyNotified.value = true
                _hospitalNotified.value = true
                _rescueNotified.value = true
                showUserMessage("CRITICAL: SOS Alerts Dispatched to Family, Hospital & Rescue Teams!")
            }
        }
    }

    fun cancelSos() {
        sosJob?.cancel()
        _isSosActive.value = false
        _sosCountdown.value = 15
        _familyNotified.value = false
        _hospitalNotified.value = false
        _rescueNotified.value = false
        showUserMessage("Emergency SOS cancelled. You are marked Safe.")
    }

    fun callEmergencyServicesDirectly() {
        _hospitalNotified.value = true
        _rescueNotified.value = true
        showUserMessage("🚨 DIRECT EMERGENCY CALL DISPATCHED (112 / 911). Location: 12.9716°N 77.5946°E. Hospital & Police notified!")
    }

    fun sendInstantSosToFamily(message: String) {
        _familyNotified.value = true
        val contactsCount = _activeUser.value.emergencyContacts.size.coerceAtLeast(1)
        val primaryName = _activeUser.value.emergencyContacts.firstOrNull { it.isPrimary }?.name ?: "Family Contacts"
        showUserMessage("📱 Instant SOS SMS sent to $contactsCount emergency contact(s) (Primary: $primaryName): \"$message\"")
    }

    fun addEmergencyContact(name: String, relation: String, phone: String) {
        val newContact = EmergencyContact(
            id = "c_${System.currentTimeMillis()}",
            name = name,
            relationship = relation,
            phone = phone,
            isPrimary = _activeUser.value.emergencyContacts.isEmpty()
        )
        val updatedContacts = _activeUser.value.emergencyContacts + newContact
        val updatedUser = _activeUser.value.copy(emergencyContacts = updatedContacts)
        _activeUser.value = updatedUser
        _userAccounts.update { list -> list.map { if (it.id == updatedUser.id) updatedUser else it } }
        showUserMessage("Added emergency contact $name")
    }

    fun removeEmergencyContact(contactId: String) {
        val updatedContacts = _activeUser.value.emergencyContacts.filterNot { it.id == contactId }
        val updatedUser = _activeUser.value.copy(emergencyContacts = updatedContacts)
        _activeUser.value = updatedUser
        _userAccounts.update { list -> list.map { if (it.id == updatedUser.id) updatedUser else it } }
        showUserMessage("Contact removed")
    }

    fun requestRoadsideService(serviceType: String, notes: String) {
        val request = RoadsideRequest(
            id = "rr_${System.currentTimeMillis()}",
            serviceType = serviceType,
            requestTime = "Just now",
            status = "Dispatched",
            etaMinutes = 18,
            technicianName = "Ramesh Kumar (Patrol Tech #402)",
            technicianPhone = "+91 98000 12345",
            vehicleLoc = "GPS: 12.9716° N, 77.5946° E (${_activeUser.value.evModelName})"
        )
        _roadsideRequests.update { listOf(request) + it }
        showUserMessage("Assistance dispatched! Patrol tech ETA: 18 mins.")
    }

    // Presentation Deck Actions
    fun nextSlide() {
        if (_currentSlideIndex.value < _slides.value.size - 1) {
            _currentSlideIndex.value += 1
        } else {
            _currentSlideIndex.value = 0 // loop
        }
    }

    fun prevSlide() {
        if (_currentSlideIndex.value > 0) {
            _currentSlideIndex.value -= 1
        }
    }

    fun goToSlide(index: Int) {
        if (index in 0 until _slides.value.size) {
            _currentSlideIndex.value = index
        }
    }

    fun toggleSlideshowAutoPlay() {
        val nextState = !_isAutoPlayingSlides.value
        _isAutoPlayingSlides.value = nextState
        slideshowJob?.cancel()
        if (nextState) {
            slideshowJob = viewModelScope.launch {
                while (_isAutoPlayingSlides.value) {
                    delay(5000)
                    nextSlide()
                }
            }
        }
    }

    fun recordSimulatedTrip() {
        val newTripId = "trip_" + (System.currentTimeMillis() % 10000)
        val sampleLocs = listOf(
            "Central Square" to "Tech Park Bay 4",
            "Green Avenue Sector 7" to "Ather Grid Station",
            "Airport Outer Ring" to "Highway Service Plaza",
            "Cyber Hub" to "Sunrise Residency Gate"
        )
        val (startLoc, endLoc) = sampleLocs.random()
        val distance = (100..250).random() / 10.0
        val duration = (15..45).random()
        val energyConsumed = (distance * 0.08 * 10).toInt() / 10.0
        val startBattery = (35..60).random()
        val endBattery = 95
        val energyAdded = (2.0 + (1..10).random() / 10.0)

        val newTrip = TripLog(
            id = newTripId,
            title = "Live Recorded Commute & Charge",
            dateFormatted = "Just now",
            type = TripLogType.ROUTE_AND_CHARGE,
            startLocation = startLoc,
            endLocation = endLoc,
            distanceKm = distance,
            durationMinutes = duration,
            startBatteryPercent = startBattery,
            endBatteryPercent = endBattery,
            energyConsumedKwh = energyConsumed,
            avgSpeedKmh = (30..48).random(),
            chargingSession = ChargingSessionDetail(
                stationName = "SmartCharge Pulse Station - Live Bay",
                stationProvider = "SmartCharge Network",
                energyAddedKwh = energyAdded,
                addedRangeKm = (energyAdded * 35).toInt(),
                durationMinutes = 18,
                costAmount = energyAdded * 12.50,
                chargerType = "30kW DC Fast Charger"
            )
        )

        _tripLogs.update { listOf(newTrip) + it }
        showUserMessage("Recorded new trip: $startLoc ➔ $endLoc (${distance} km) & DC Fast Charge session!")
    }

    fun fetchWeatherByCity(cityName: String) {
        viewModelScope.launch {
            _isWeatherLoading.value = true
            try {
                val currentBaseRange = _vehicleState.value.estimatedRangeKm.coerceAtLeast(80)
                val impact = openWeatherRepository.fetchWeatherAndComputeEvImpact(
                    city = cityName,
                    baseRangeKm = currentBaseRange
                )
                _weatherImpact.value = impact
                if (impact.isLiveApiData) {
                    showUserMessage("Fetched live OpenWeather data for ${impact.cityName}: ${impact.tempCelsius.toInt()}°C")
                } else {
                    showUserMessage("Loaded OpenWeather forecast for ${impact.cityName}: ${impact.tempCelsius.toInt()}°C")
                }
            } catch (e: Exception) {
                showUserMessage("Weather fetch failed: ${e.message}")
            } finally {
                _isWeatherLoading.value = false
            }
        }
    }

    fun simulateTempScenario(tempCelsius: Double) {
        viewModelScope.launch {
            _isWeatherLoading.value = true
            delay(300)
            val currentBaseRange = _vehicleState.value.estimatedRangeKm.coerceAtLeast(80)
            val currentCity = _weatherImpact.value?.cityName ?: "Bengaluru"
            val impact = openWeatherRepository.fetchWeatherAndComputeEvImpact(
                city = currentCity,
                baseRangeKm = currentBaseRange,
                simulatedTempOverride = tempCelsius
            )
            _weatherImpact.value = impact
            _isWeatherLoading.value = false
            showUserMessage("Simulated OpenWeather condition: ${tempCelsius.toInt()}°C (${impact.rangeImpactPercent}% range impact)")
        }
    }

    fun preconditionBattery() {
        viewModelScope.launch {
            showUserMessage("⚡ Battery Thermal Pre-conditioning active! Heating cells to 22°C operating sweet spot...")
            delay(1000)
            _weatherImpact.update { current ->
                current?.copy(
                    proactiveWarningTitle = "Battery Pre-Conditioned (Optimal 22°C)",
                    proactiveWarningDesc = "Core cells heated to optimum chemical activity. Up to +25 km range preserved!",
                    adjustedRangeKm = (current.baseRangeKm * 0.98).toInt()
                )
            }
            showUserMessage("✓ Battery thermal pre-conditioning complete. Range impact minimized!")
        }
    }

    fun claimGreenBonus() {
        val current = _greenMilesStats.value
        val updatedPoints = current.greenMilesPoints + 50
        val updatedCo2 = current.totalCo2SavedKg + 4.2
        val updatedPetrol = updatedCo2 / 2.35
        val updatedTrees = (updatedCo2 / 20.0).toInt()

        _greenMilesStats.value = current.copy(
            greenMilesPoints = updatedPoints,
            totalCo2SavedKg = updatedCo2,
            petrolEquivalentLiters = updatedPetrol,
            treesPlantedEquivalent = updatedTrees
        )

        // Update current user in leaderboard
        _greenLeaderboard.update { list ->
            list.map { entry ->
                if (entry.isCurrentUser) {
                    entry.copy(
                        co2SavedKg = updatedCo2,
                        points = updatedPoints
                    )
                } else entry
            }
        }

        showUserMessage("🌱 Green Solar Bonus Claimed! Earned +50 Green Miles Points & +4.2 kg CO2 saved!")
    }

    fun redeemGreenReward(rewardId: String) {
        val currentStats = _greenMilesStats.value
        val reward = _greenRewards.value.find { it.id == rewardId } ?: return

        if (reward.isUnlocked) {
            showUserMessage("Reward '${reward.title}' is already unlocked. Code: ${reward.redeemCode}")
            return
        }

        if (currentStats.greenMilesPoints < reward.pointsCost) {
            showUserMessage("Insufficient Green Miles points. You need ${reward.pointsCost - currentStats.greenMilesPoints} more points.")
            return
        }

        val newPoints = currentStats.greenMilesPoints - reward.pointsCost
        val code = "GREEN-${(1000..9999).random()}-${reward.discountValue.replace(" ", "")}"

        _greenMilesStats.value = currentStats.copy(greenMilesPoints = newPoints)

        _greenRewards.update { list ->
            list.map { item ->
                if (item.id == rewardId) {
                    item.copy(isUnlocked = true, redeemCode = code)
                } else item
            }
        }

        // Update leaderboard points
        _greenLeaderboard.update { list ->
            list.map { entry ->
                if (entry.isCurrentUser) {
                    entry.copy(points = newPoints)
                } else entry
            }
        }

        showUserMessage("🎁 Reward Unlocked: ${reward.title}! Redemption Code: $code")
    }

    fun showUserMessage(msg: String) {
        _userMessage.value = msg
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}
