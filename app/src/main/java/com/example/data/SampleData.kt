package com.example.data

import com.example.model.ChargingSessionDetail
import com.example.model.ChargingStation
import com.example.model.EmergencyContact
import com.example.model.GreenMilesStats
import com.example.model.GreenReward
import com.example.model.LeaderboardEntry
import com.example.model.PresentationSlide
import com.example.model.SlidePoint
import com.example.model.SlideType
import com.example.model.TripLog
import com.example.model.TripLogType
import com.example.model.UserAccount

object SampleData {

    val defaultUsers = listOf(
        UserAccount(
            id = "user_1",
            name = "Priya Sharma",
            email = "priya.sharma@evrider.com",
            phone = "+91 98765 43210",
            evModelName = "Ather 450X Gen 3",
            batteryCapacityKwh = 3.7,
            bloodGroup = "O+",
            medicalNotes = "No allergies. Emergency Contact: Brother (Rohan)",
            emergencyContacts = listOf(
                EmergencyContact("c1", "Rohan Sharma", "Brother", "+91 98765 11111", true),
                EmergencyContact("c2", "Dr. Mehta", "Family Physician", "+91 98220 33445", false)
            )
        ),
        UserAccount(
            id = "user_2",
            name = "Alex Vance",
            email = "alex.vance@techdrive.org",
            phone = "+1 (555) 234-5678",
            evModelName = "Ola S1 Pro Gen 2",
            batteryCapacityKwh = 4.0,
            bloodGroup = "A+",
            medicalNotes = "Penicillin allergy. Emergency Contact: Wife (Sarah)",
            emergencyContacts = listOf(
                EmergencyContact("c3", "Sarah Vance", "Spouse", "+1 (555) 876-5432", true),
                EmergencyContact("c4", "Metro Hospital Dispatch", "Hospital", "911", false)
            )
        ),
        UserAccount(
            id = "user_3",
            name = "David Kim",
            email = "david.kim@mobility.co",
            phone = "+91 99887 76655",
            evModelName = "Revolt RV400 Electric",
            batteryCapacityKwh = 3.24,
            bloodGroup = "B+",
            medicalNotes = "Diabetic. Emergency Contact: Father (James)",
            emergencyContacts = listOf(
                EmergencyContact("c5", "James Kim", "Father", "+91 99887 00000", true)
            )
        )
    )

    val chargingStations = listOf(
        ChargingStation(
            id = "st_1",
            name = "SmartCharge Pulse Station - Tech Park",
            provider = "SmartCharge Network",
            distanceKm = 0.8,
            totalSockets = 6,
            availableSockets = 4,
            chargingPowerKw = 30,
            chargerType = "DC Fast Charger",
            pricePerKwh = 12.50,
            rating = 4.9,
            address = "Gate 2, Cyber City Tech Park, Sector 44",
            phone = "+91 1800 234 567",
            latitude = 12.9716,
            longitude = 77.5946,
            isPartner = true,
            amenities = listOf("Restroom", "Café Express", "High Speed WiFi", "Covered Bay")
        ),
        ChargingStation(
            id = "st_2",
            name = "Ather Grid Fast Hub - Metro Mall",
            provider = "Ather Grid",
            distanceKm = 2.4,
            totalSockets = 4,
            availableSockets = 2,
            chargingPowerKw = 22,
            chargerType = "DC Fast Charger",
            pricePerKwh = 14.00,
            rating = 4.7,
            address = "Basement Parking B2, Metro Central Mall",
            phone = "+91 1800 102 3456",
            latitude = 12.9780,
            longitude = 77.6010,
            isPartner = false,
            amenities = listOf("Shopping", "Food Court", "CCTV Security")
        ),
        ChargingStation(
            id = "st_3",
            name = "Guardian Emergency Solar Charge Point",
            provider = "SmartCharge Safety Network",
            distanceKm = 4.1,
            totalSockets = 8,
            availableSockets = 7,
            chargingPowerKw = 50,
            chargerType = "Supercharger DC",
            pricePerKwh = 10.00,
            rating = 5.0,
            address = "Highway Junction 12, Outer Ring Road",
            phone = "+91 1800 999 000",
            latitude = 12.9650,
            longitude = 77.5820,
            isPartner = true,
            amenities = listOf("24/7 Roadside Station", "First Aid Unit", "Rest Lounge", "Free Water")
        ),
        ChargingStation(
            id = "st_4",
            name = "Ola Hypercharger - Green Square",
            provider = "Ola Electric",
            distanceKm = 5.8,
            totalSockets = 5,
            availableSockets = 1,
            chargingPowerKw = 25,
            chargerType = "DC Fast Charger",
            pricePerKwh = 13.20,
            rating = 4.5,
            address = "Green Square Commercial Hub, 5th Block",
            phone = "+91 1800 555 1234",
            latitude = 12.9820,
            longitude = 77.6150,
            isPartner = false,
            amenities = listOf("Coffee Vending", "Restroom")
        ),
        ChargingStation(
            id = "st_5",
            name = "EcoDrive Community Charging Point",
            provider = "EcoDrive",
            distanceKm = 7.3,
            totalSockets = 3,
            availableSockets = 3,
            chargingPowerKw = 7,
            chargerType = "AC Type 2",
            pricePerKwh = 8.50,
            rating = 4.3,
            address = "Sunrise Residency Compound, Main Gate",
            phone = "+91 98450 12345",
            latitude = 12.9550,
            longitude = 77.5700,
            isPartner = true,
            amenities = listOf("Shaded Park", "Water Dispenser")
        )
    )

    val presentationSlides = listOf(
        PresentationSlide(
            slideNumber = 1,
            title = "SmartCharge Guardian",
            subtitle = "Intelligent EV Charging & Emergency Safety Platform",
            sectionTag = "COVER",
            quoteOrHighlight = "\"Driving Smarter. Charging Safer. Saving Lives.\"",
            slideType = SlideType.COVER,
            keyPoints = listOf(
                SlidePoint("AI-Driven EV Ecosystem", "Combining real-time charging locator with automated safety & accident response."),
                SlidePoint("IoT Connected Vehicle Integration", "Direct telemetry monitoring of battery health, SOH %, cell voltage, and TPMS."),
                SlidePoint("Instant Emergency Dispatch", "15-second collision timer with automated family alerts and rescue team notifications.")
            )
        ),
        PresentationSlide(
            slideNumber = 2,
            title = "The Problem",
            subtitle = "Critical Friction Points in Modern EV Two-Wheeler Ownership",
            sectionTag = "INDUSTRY CHALLENGES",
            slideType = SlideType.PROBLEM,
            keyPoints = listOf(
                SlidePoint("Difficulty Finding Stations", "Fragmented charger networks, out-of-service ports, and lack of real-time availability."),
                SlidePoint("Charging Uncertainty & Range Anxiety", "Unreliable range estimation leading to sudden unexpected battery drainage."),
                SlidePoint("Lack of Bike Health Monitoring", "No early warnings for thermal runaway, cell imbalance, or tire pressure drops."),
                SlidePoint("Slow Emergency Response", "Delayed crash detection and rescue team dispatch during critical golden hour after accidents.")
            )
        ),
        PresentationSlide(
            slideNumber = 3,
            title = "Our Solution",
            subtitle = "One Intelligent Mobile Platform Unifying Energy & Safety",
            sectionTag = "INNOVATION",
            slideType = SlideType.SOLUTION,
            keyPoints = listOf(
                SlidePoint("Smart Station Discovery", "Live socket status, speed filtering (DC/AC), reserve slots, and direct station contact."),
                SlidePoint("Live Vehicle Telemetry", "Real-time battery temp, voltage, SOH % health check, and AI maintenance advisor."),
                SlidePoint("Integrated Roadside Assistance", "1-tap dispatch for tow trucks, mobile charging vans, and partner service centers."),
                SlidePoint("AI Emergency Safety Engine", "Automatic impact detection, family SMS broadcast, and direct hospital rescue alert.")
            )
        ),
        PresentationSlide(
            slideNumber = 4,
            title = "Product Demo",
            subtitle = "Interactive Four-Pillar Application Experience",
            sectionTag = "DEMO PREVIEW",
            slideType = SlideType.DEMO,
            keyPoints = listOf(
                SlidePoint("Home Dashboard", "At-a-glance battery %, range gauge, drive mode toggles, and instant safety actions."),
                SlidePoint("Charging Station Map", "Interactive radius discovery with turn-by-turn navigation and slot reservation."),
                SlidePoint("Battery Health Screen", "Live 12-cell voltage monitor, thermal state, TPMS, and AI predictive lifespan."),
                SlidePoint("Emergency SOS Screen", "Crash sensor simulator, family contact manager, and live location broadcast link.")
            )
        ),
        PresentationSlide(
            slideNumber = 5,
            title = "Key Features",
            subtitle = "End-to-End Capabilities Built for Electric Mobility",
            sectionTag = "CAPABILITIES",
            slideType = SlideType.FEATURES,
            keyPoints = listOf(
                SlidePoint("Smart Station Locator", "Find nearest fast chargers with distance, price/kWh, and verified station ratings."),
                SlidePoint("Direct Station Contact", "In-app calling to station managers to confirm charger availability before arriving."),
                SlidePoint("Real-time Bike Diagnostics", "Continuous sensor polling for temperature spikes, voltage sag, and brake wear."),
                SlidePoint("Smart Navigation Support", "Battery-aware route guidance calculating elevation and eco-speed targets."),
                SlidePoint("Automatic Accident Detection", "6.5G deceleration threshold triggers hands-free emergency alert countdown."),
                SlidePoint("Tri-Tier Notification", "Simultaneous alert dispatch to Family, Nearest Hospital, and Local Rescue Teams.")
            )
        ),
        PresentationSlide(
            slideNumber = 6,
            title = "How It Works",
            subtitle = "Seamless Lifesaving Workflow from Journey Start to Incident Response",
            sectionTag = "OPERATIONAL FLOW",
            slideType = SlideType.HOW_IT_WORKS,
            keyPoints = listOf(
                SlidePoint("Step 1: Rider Starts Journey", "App connects to vehicle IoT Bluetooth/Telemetry & activates background safety monitor."),
                SlidePoint("Step 2: Continuous Telemetry", "App tracks speed, battery temp, route elevation, and accelerometer forces."),
                SlidePoint("Step 3: AI Incident Detection", "In event of high-G impact or fall, 15-second safety countdown is initiated."),
                SlidePoint("Step 4: Automated SOS Dispatch", "If uncancelled, app transmits live GPS coordinates to Family, Hospital, and Rescue Teams.")
            )
        ),
        PresentationSlide(
            slideNumber = 7,
            title = "Technology Stack",
            subtitle = "Next-Generation Architecture Engineered for Ultra-Low Latency",
            sectionTag = "SYSTEM ARCHITECTURE",
            slideType = SlideType.TECH_STACK,
            keyPoints = listOf(
                SlidePoint("GPS & Geo-Fencing", "Sub-meter location accuracy with real-time waypoint navigation."),
                SlidePoint("IoT Edge Sensors", "Continuous BLE socket connection to BMS (Battery Management System) & Accelerometers."),
                SlidePoint("Cloud Microservices", "Scalable cloud pipeline for instant SMS, push notification, and rescue dispatch."),
                SlidePoint("AI Crash Classification", "On-device Machine Learning model filtering false alarms (e.g. dropped phone vs actual crash)."),
                SlidePoint("Real-time Push Engine", "Sub-200ms websocket alerts for emergency contact broadcasting.")
            )
        ),
        PresentationSlide(
            slideNumber = 8,
            title = "Business Model",
            subtitle = "Diverse, High-Margin Revenue Streams Across EV Ecosystem",
            sectionTag = "MONETIZATION",
            slideType = SlideType.BUSINESS,
            keyPoints = listOf(
                SlidePoint("Premium Subscription", "Monthly/Annual plans for advanced AI diagnostics, family tracking & priority SOS."),
                SlidePoint("Charging Station Partnerships", "Commission on slot reservations and featured station listing fees."),
                SlidePoint("Service Center Partnerships", "Lead generation and booking fees for maintenance & repair centers."),
                SlidePoint("Fleet & B2B Solutions", "Enterprise dashboard for delivery fleets (Zomato, Swiggy, Zepto EV fleets)."),
                SlidePoint("Insurance Integrations", "Data-driven telematics risk scoring for discounted rider insurance policies.")
            )
        ),
        PresentationSlide(
            slideNumber = 9,
            title = "Market Opportunity",
            subtitle = "Tapping into the Rapidly Expanding Global EV Two-Wheeler Boom",
            sectionTag = "MARKET POTENTIAL",
            slideType = SlideType.MARKET,
            keyPoints = listOf(
                SlidePoint("Exponential EV Adoption", "Global 2W EV market projected to reach $120B+ by 2030 with 35% CAGR."),
                SlidePoint("Critical Safety Gap", "Over 78% of two-wheeler EV buyers prioritize emergency safety & battery health assurance."),
                SlidePoint("Smart Mobility Demand", "Government mandates for connected vehicles and automated SOS infrastructure."),
                SlidePoint("High LTV & Retention", "Daily app engagement driven by charging locator + continuous peace-of-mind safety.")
            )
        ),
        PresentationSlide(
            slideNumber = 10,
            title = "Future Roadmap",
            subtitle = "Pioneering the Next Era of AI-Driven Electric Mobility",
            sectionTag = "INNOVATION HORIZON",
            slideType = SlideType.ROADMAP,
            keyPoints = listOf(
                SlidePoint("AI Battery Life Prediction", "Deep neural networks predicting exact battery degradation curves over 3-year horizon."),
                SlidePoint("Voice Assistant Companion", "Hands-free helmet headset voice commands (\"Find nearest fast charger\", \"Check battery\")."),
                SlidePoint("Smart Route Optimization", "Dynamic rerouting based on wind speed, hill grade, ambient temp & live charger queues."),
                SlidePoint("Predictive Maintenance", "Proactive part replacement alerts prior to mechanical or electrical failure."),
                SlidePoint("Smartwatch Integration", "Companion Wear OS app for instant wrist haptics and crash SOS trigger.")
            )
        ),
        PresentationSlide(
            slideNumber = 11,
            title = "Why Us?",
            subtitle = "The Most Comprehensive Safety & Energy Ecosystem for Electric Riders",
            sectionTag = "COMPETITIVE ADVANTAGE",
            slideType = SlideType.WHY_US,
            keyPoints = listOf(
                SlidePoint("Comprehensive Platform", "Single app eliminating the need for 4 separate apps (charging, safety, diagnostics, assistance)."),
                SlidePoint("Enhanced Rider Safety", "Patented crash algorithm with automated 3-way notification system."),
                SlidePoint("Real-time Precision", "Direct BMS telemetry monitoring instead of inaccurate estimations."),
                SlidePoint("Seamless Charging Experience", "Zero-friction station booking, direct contact, and turn-by-turn navigation.")
            )
        ),
        PresentationSlide(
            slideNumber = 12,
            title = "Thank You",
            subtitle = "Join Us in Revolutionizing Electric Mobility Safety",
            sectionTag = "CONCLUSION",
            quoteOrHighlight = "\"Driving Smarter. Charging Safer. Saving Lives.\"",
            slideType = SlideType.THANK_YOU,
            keyPoints = listOf(
                SlidePoint("Contact Us", "email: partner@smartchargeguardian.io | web: www.smartchargeguardian.io"),
                SlidePoint("Platform Version", "v2.4 Production Release (AI Studio Build)"),
                SlidePoint("Get Started", "Switch to 'Interactive EV App' tab above to test the live product demo!")
            )
        )
    )

    val sampleTripLogs = listOf(
        TripLog(
            id = "trip_101",
            title = "Tech Park Commute & DC Fast Charge",
            dateFormatted = "Today, 04:30 PM",
            type = TripLogType.ROUTE_AND_CHARGE,
            startLocation = "Residential Sector 12",
            endLocation = "Cyber City Tech Park",
            distanceKm = 18.4,
            durationMinutes = 32,
            startBatteryPercent = 42,
            endBatteryPercent = 95,
            energyConsumedKwh = 1.45,
            avgSpeedKmh = 34,
            chargingSession = ChargingSessionDetail(
                stationName = "SmartCharge Pulse Station - Tech Park",
                stationProvider = "SmartCharge Network",
                energyAddedKwh = 2.1,
                addedRangeKm = 72,
                durationMinutes = 18,
                costAmount = 26.25,
                chargerType = "30kW DC Fast Charger"
            )
        ),
        TripLog(
            id = "trip_102",
            title = "Highway Outer Ring Evening Ride",
            dateFormatted = "Yesterday, 07:15 PM",
            type = TripLogType.ROUTE_ONLY,
            startLocation = "Cyber City Tech Park",
            endLocation = "Indiranagar Central",
            distanceKm = 14.2,
            durationMinutes = 25,
            startBatteryPercent = 95,
            endBatteryPercent = 81,
            energyConsumedKwh = 1.10,
            avgSpeedKmh = 38,
            chargingSession = null
        ),
        TripLog(
            id = "trip_103",
            title = "Ather Grid Express Fast Charge",
            dateFormatted = "30 Jul 2026, 02:10 PM",
            type = TripLogType.CHARGE_ONLY,
            startLocation = "Metro Central Mall",
            endLocation = "Metro Central Mall",
            distanceKm = 0.0,
            durationMinutes = 22,
            startBatteryPercent = 28,
            endBatteryPercent = 85,
            energyConsumedKwh = 0.0,
            avgSpeedKmh = 0,
            chargingSession = ChargingSessionDetail(
                stationName = "Ather Grid Fast Hub - Metro Mall",
                stationProvider = "Ather Grid",
                energyAddedKwh = 2.4,
                addedRangeKm = 80,
                durationMinutes = 22,
                costAmount = 33.60,
                chargerType = "22kW DC Fast Charger"
            )
        ),
        TripLog(
            id = "trip_104",
            title = "Weekend Scenic Lake Highway Route",
            dateFormatted = "28 Jul 2026, 09:45 AM",
            type = TripLogType.ROUTE_AND_CHARGE,
            startLocation = "HSR Layout Sector 1",
            endLocation = "Hebbal Lake Vista",
            distanceKm = 26.8,
            durationMinutes = 48,
            startBatteryPercent = 100,
            endBatteryPercent = 92,
            energyConsumedKwh = 2.20,
            avgSpeedKmh = 42,
            chargingSession = ChargingSessionDetail(
                stationName = "Guardian Emergency Solar Charge Point",
                stationProvider = "SmartCharge Safety Network",
                energyAddedKwh = 1.8,
                addedRangeKm = 60,
                durationMinutes = 14,
                costAmount = 18.00,
                chargerType = "50kW Supercharger DC"
            )
        )
    )

    val sampleLeaderboard = listOf(
        LeaderboardEntry(
            rank = 1,
            userName = "Aarav 'SolarRider' K.",
            avatarInitial = "A",
            co2SavedKg = 342.8,
            points = 2450,
            renewablePercent = 98,
            tier = "Net Zero Legend",
            isCurrentUser = false
        ),
        LeaderboardEntry(
            rank = 2,
            userName = "Dr. Ananya Roy",
            avatarInitial = "D",
            co2SavedKg = 289.4,
            points = 1980,
            renewablePercent = 91,
            tier = "Solar Champion",
            isCurrentUser = false
        ),
        LeaderboardEntry(
            rank = 3,
            userName = "Priya Sharma (You)",
            avatarInitial = "P",
            co2SavedKg = 214.5,
            points = 1450,
            renewablePercent = 82,
            tier = "Solar Champion",
            isCurrentUser = true
        ),
        LeaderboardEntry(
            rank = 4,
            userName = "Vikram 'EcoCommuter' S.",
            avatarInitial = "V",
            co2SavedKg = 194.2,
            points = 1290,
            renewablePercent = 75,
            tier = "Eco Pioneer",
            isCurrentUser = false
        ),
        LeaderboardEntry(
            rank = 5,
            userName = "Kavita Nair",
            avatarInitial = "K",
            co2SavedKg = 168.0,
            points = 1120,
            renewablePercent = 70,
            tier = "Eco Pioneer",
            isCurrentUser = false
        )
    )

    val sampleGreenRewards = listOf(
        GreenReward(
            id = "rew_1",
            title = "100% Free Fast Charge Session (30 min)",
            description = "Valid at all Ather Grid & Solar-backed Supercharger stations.",
            pointsCost = 300,
            category = "Charging Voucher",
            providerName = "GreenGrid Clean Power",
            discountValue = "FREE 30MIN DC",
            isUnlocked = false
        ),
        GreenReward(
            id = "rew_2",
            title = "Ather Lounge Free Specialty Coffee & Snack",
            description = "Enjoy premium lounge access & complimentary espresso while charging.",
            pointsCost = 150,
            category = "Perk & Lounge",
            providerName = "Ather Grid Lounge",
            discountValue = "FREE BEVERAGE",
            isUnlocked = false
        ),
        GreenReward(
            id = "rew,3",
            title = "100 kWh Certified Clean Wind Energy Credits",
            description = "Offset your home grid charging with certified wind renewable energy certificates.",
            pointsCost = 500,
            category = "Clean Energy",
            providerName = "Renewable Energy Board",
            discountValue = "100 kWh REC",
            isUnlocked = false
        ),
        GreenReward(
            id = "rew_4",
            title = "20% Discount on Annual EV Tyre Replacement",
            description = "Redeemable at authorized Michelin & CEAT low-rolling-resistance tyre outlets.",
            pointsCost = 750,
            category = "Voucher",
            providerName = "EcoTyre Green Partner",
            discountValue = "20% OFF",
            isUnlocked = false
        ),
        GreenReward(
            id = "rew_5",
            title = "Plant 5 Native Forest Trees in Your Name",
            description = "Sponsored tree plantation drive with real-time GPS coordinates of your planted trees.",
            pointsCost = 400,
            category = "Eco Impact",
            providerName = "GrowGreen Foundation",
            discountValue = "5 TREES",
            isUnlocked = true,
            redeemCode = "TREE-PRIYA-9821"
        )
    )
}
