package com.example.data

enum class GameScreen {
    MAIN_MENU,
    INDIA_MAP,
    BOOKING,
    STATION,
    TRAIN_JOURNEY,
    DESTINATION,
    CITY_EXPLORER,
    TOURISM_GUIDE,
    OFFLINE_MAPS,
    REWARDS_WALLET,
    PROFILE_ACHIEVEMENTS,
    SETTINGS
}

enum class IndiaRegion(val label: String) {
    NORTH("North"),
    SOUTH("South"),
    EAST("East"),
    WEST("West"),
    NORTHEAST("Northeast")
}

enum class ConnectivityType(val label: String) {
    DIRECT_RAIL("Direct Rail"),
    RAIL_PLUS_ROAD("Rail + Road"),
    RAIL_PLUS_ROPEWAY("Rail + Ropeway"),
    RAIL_PLUS_FERRY("Rail + Ferry"),
    HERITAGE_RAIL("Heritage Mountain Rail")
}

enum class DestinationEnvironment(val label: String) {
    CITY_BENGALURU("City & Heritage"),
    BEACH("Coastal Beach"),
    WATERFALL("Waterfall Mist"),
    MOUNTAIN("Mountain Hills"),
    PILGRIMAGE("Pilgrimage Temple")
}

enum class CoachClass(
    val code: String,
    val title: String,
    val fareMultiplier: Float,
    val seatSummary: String,
    val features: String
) {
    GEN("GN", "General Unreserved", 0.35f, "Open Bench Seating", "Bustling commuter vibe, open windows, affordable"),
    SECOND_SITTING("2S", "Second Sitting", 0.50f, "Reserved Bench Seats", "Window seats, ceiling fans, quick daytime hops"),
    SLEEPER("SL", "Sleeper Class", 1.0f, "72 Berths (LB/MB/UB/SL/SU)", "Open barred windows, fans, iconic overnight travel"),
    AC_3E("3E", "AC 3 Economy", 1.85f, "83 AC Berths", "Climate control, reading lamps, bottle holders"),
    AC_3A("3A", "AC 3 Tier", 2.25f, "64 AC Berths", "Curtained bays, bedding, chilled air, serene sleep"),
    AC_2A("2A", "AC 2 Tier", 3.1f, "46 Spacious Berths", "Curtain privacy, wide berths, personal reading light"),
    AC_1A("1A", "First AC Cabin", 5.2f, "Private 2/4-Berth Coupe", "Lockable door, plush berths, priority pantry service"),
    CC("CC", "AC Chair Car", 1.95f, "Reclining 3×2 Seats", "Overhead racks, tray table, wide glass windows"),
    EC("EC", "Executive Chair Car", 3.3f, "2×2 Rotating Recliner", "Extra legroom, premium meal service, panoramic glass"),
    VANDE_BHARAT("VB", "Vande Bharat Express", 2.9f, "Semi-High Speed Recliner", "Automatic doors, LED PID screens, sleek aerocar"),
    DOUBLE_DECKER("DD", "AC Double Decker", 2.0f, "Upper & Lower Deck Seats", "Two-level coach view, elevated horizon scenery"),
    VISTADOME("VD", "Vistadome Coach", 3.8f, "Glass Roof Observatory", "360° glass roof, rotating seats, rear viewing lounge")
}

enum class BerthPreference(val code: String, val label: String) {
    LOWER("LB", "Lower Berth"),
    MIDDLE("MB", "Middle Berth"),
    UPPER("UB", "Upper Berth"),
    SIDE_LOWER("SL", "Side Lower"),
    SIDE_UPPER("SU", "Side Upper"),
    WINDOW("WS", "Window Seat")
}

enum class TicketStatus(val label: String) {
    CONFIRMED("CNF"),
    RAC("RAC"),
    WAITLIST("WL"),
    CANCELLED("CAN")
}

enum class WeatherMode(val label: String) {
    GOLDEN_HOUR("Golden Hour"),
    SUNNY_DAY("Sunny"),
    MONSOON("Monsoon Rain"),
    SUNSET("Sunset"),
    NIGHT("Night"),
    FOGGY("Misty Fog")
}

enum class TrainViewMode(val label: String) {
    WINDOW("Window View"),
    INTERIOR("Coach Interior"),
    CORRIDOR("Corridor Walk")
}

data class StationNode(
    val code: String,
    val name: String,
    val stateOrUt: String,
    val region: IndiaRegion,
    val mapX: Float, // 0..1 normalized stylized India map coordinate
    val mapY: Float, // 0..1 normalized stylized India map coordinate
    val connectivity: ConnectivityType,
    val transferNote: String,
    val highlights: String,
    val environment: DestinationEnvironment,
    val isVerticalSlice: Boolean = false
)

data class RouteStop(
    val stationCode: String,
    val stationName: String,
    val distanceKm: Int,
    val scheduledTime: String,
    val haltMinutes: Int,
    val platform: Int
)

data class RailCorridor(
    val id: String,
    val name: String,
    val stationCodes: List<String>,
    val distanceKm: Int,
    val isHighlighted: Boolean = false,
    val isSimulatedData: Boolean = false
)

data class TrainService(
    val number: String,
    val name: String,
    val originCode: String,
    val destCode: String,
    val departureTime: String,
    val arrivalTime: String,
    val durationLabel: String,
    val distanceKm: Int,
    val baseSleeperFare: Int,
    val platform: Int,
    val locomotive: String,
    val supportedClasses: List<CoachClass>,
    val routeNote: String,
    val isVerticalSlice: Boolean = false
)

data class TicketBooking(
    val pnr: String,
    val trainNumber: String,
    val trainName: String,
    val originCode: String,
    val originName: String,
    val destCode: String,
    val destName: String,
    val travelDate: String,
    val passengers: Int,
    val coachClass: CoachClass,
    val berthPref: BerthPreference,
    val coachNumber: String,
    val seatNumbers: String,
    val farePaid: Int,
    val platform: Int,
    val departureTime: String,
    val arrivalTime: String,
    val isTatkal: Boolean,
    val status: TicketStatus,
    val bookedAtMillis: Long = System.currentTimeMillis()
)

data class StateDestinationInfo(
    val name: String,
    val isUnionTerritory: Boolean,
    val region: IndiaRegion,
    val keySpots: String,
    val nearestStation: String,
    val connectivity: ConnectivityType,
    val transferDetail: String,
    val environment: DestinationEnvironment
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val rewardRupees: Int,
    val progress: Float, // 0..1
    val isUnlocked: Boolean
)

data class OfflinePack(
    val id: String,
    val title: String,
    val category: String,
    val sizeMb: Int,
    val description: String,
    val isDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val progress: Float = 0f
)

data class PhotoCapture(
    val id: String,
    val title: String,
    val location: String,
    val weather: String,
    val timestampLabel: String,
    val environment: DestinationEnvironment
)

data class PlayerNeeds(
    val energy: Float = 0.86f,
    val hunger: Float = 0.78f,
    val thirst: Float = 0.74f,
    val sleep: Float = 0.88f,
    val budgetRupees: Int = 6500
)

data class JourneyState(
    val activeTrainNumber: String = "16516",
    val activeTrainName: String = "Karwar – Yesvantpur Express",
    val originCode: String = "HAS",
    val destCode: String = "SBC",
    val coachClass: CoachClass = CoachClass.SLEEPER,
    val coachNumber: String = "S4",
    val selectedBerth: BerthPreference = BerthPreference.SIDE_LOWER,
    val seatNumber: Int = 31,
    val isMoving: Boolean = false,
    val targetSpeedKmh: Int = 92,
    val currentSpeedKmh: Float = 0f,
    val distanceCoveredKm: Float = 0f,
    val totalDistanceKm: Float = 181f,
    val currentStopIndex: Int = 0,
    val lastAnnouncement: String = "Platform 1: Train 16516 ready for departure from Hassan Junction to KSR Bengaluru.",
    val isSleeping: Boolean = false,
    val isSeated: Boolean = true,
    val viewMode: TrainViewMode = TrainViewMode.WINDOW,
    val weather: WeatherMode = WeatherMode.GOLDEN_HOUR,
    val arrivalComplete: Boolean = false,
    val inTunnel: Boolean = false,
    val onBridge: Boolean = false
)

data class RoadmapItem(
    val phase: String,
    val feature: String,
    val status: String // "Implemented", "Simulated", "Planned (UE5/Unity)"
)
