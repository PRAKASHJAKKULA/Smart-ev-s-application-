package com.example.model

data class UserAccount(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val evModelName: String,
    val batteryCapacityKwh: Double,
    val profileAvatarUrl: String = "",
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val savedStationIds: List<String> = emptyList(),
    val bloodGroup: String = "O+",
    val medicalNotes: String = "No known allergies"
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val relationship: String,
    val phone: String,
    val isPrimary: Boolean = false
)

data class EvVehicle(
    val batteryPercent: Int = 84,
    val estimatedRangeKm: Int = 126,
    val maxRangeKm: Int = 150,
    val batteryTempC: Double = 31.5,
    val voltageV: Double = 51.2,
    val sohPercent: Int = 96, // State of Health
    val cellBalanceOk: Boolean = true,
    val tpmsFrontBar: Double = 2.3, // Bar pressure
    val tpmsRearBar: Double = 2.5,
    val motorTempC: Double = 42.0,
    val isCharging: Boolean = false,
    val currentSpeedKmh: Int = 0,
    val odometerKm: Double = 4280.5,
    val isRiding: Boolean = false,
    val currentDriveMode: String = "ECO" // ECO, RIDE, SPORT
)

data class ChargingStation(
    val id: String,
    val name: String,
    val provider: String,
    val distanceKm: Double,
    val totalSockets: Int,
    val availableSockets: Int,
    val chargingPowerKw: Int, // e.g. 30kW DC, 7.4kW AC
    val chargerType: String, // "DC Fast Charger", "AC Type 2", "Supercharger"
    val pricePerKwh: Double,
    val rating: Double,
    val address: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double,
    val isPartner: Boolean = false,
    val amenities: List<String> = listOf("Restroom", "Café", "WiFi", "24/7 Security")
)

data class RoadsideRequest(
    val id: String,
    val serviceType: String, // "Mobile Battery Unit", "Tow Truck", "Tire Service", "On-site Tech"
    val requestTime: String,
    val status: String, // "Requested", "Dispatched", "Arrived", "Completed"
    val etaMinutes: Int,
    val technicianName: String,
    val technicianPhone: String,
    val vehicleLoc: String
)

data class TripLog(
    val id: String,
    val title: String,
    val dateFormatted: String,
    val type: TripLogType,
    val startLocation: String,
    val endLocation: String,
    val distanceKm: Double,
    val durationMinutes: Int,
    val startBatteryPercent: Int,
    val endBatteryPercent: Int,
    val energyConsumedKwh: Double,
    val avgSpeedKmh: Int,
    val chargingSession: ChargingSessionDetail? = null
)

data class ChargingSessionDetail(
    val stationName: String,
    val stationProvider: String,
    val energyAddedKwh: Double,
    val addedRangeKm: Int,
    val durationMinutes: Int,
    val costAmount: Double,
    val chargerType: String
)

enum class TripLogType {
    ROUTE_AND_CHARGE,
    ROUTE_ONLY,
    CHARGE_ONLY
}

enum class AppMode {
    INTERACTIVE_APP,
    PRESENTATION_DECK
}

enum class NavigationTab {
    DASHBOARD,
    STATIONS,
    DIAGNOSTICS,
    EMERGENCY_SOS,
    ROADSIDE,
    PROFILE
}

data class PresentationSlide(
    val slideNumber: Int,
    val title: String,
    val subtitle: String,
    val sectionTag: String,
    val keyPoints: List<SlidePoint>,
    val quoteOrHighlight: String = "",
    val slideType: SlideType = SlideType.STANDARD
)

data class SlidePoint(
    val boldText: String,
    val description: String,
    val iconName: String = ""
)

enum class SlideType {
    STANDARD,
    COVER,
    PROBLEM,
    SOLUTION,
    DEMO,
    FEATURES,
    HOW_IT_WORKS,
    TECH_STACK,
    BUSINESS,
    MARKET,
    ROADMAP,
    WHY_US,
    THANK_YOU
}
