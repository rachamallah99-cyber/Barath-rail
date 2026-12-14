package com.example.data

enum class LocalTransportMode(
    val label: String,
    val speedFactor: Float, // relative progress per tick
    val farePerKmCash: Int
) {
    WALK("Walk", 1.0f, 0),
    AUTO("Auto-Rickshaw", 3.2f, 15),
    CITY_BUS("City Bus", 2.8f, 6),
    TAXI("Taxi / Cab", 4.2f, 22)
}

enum class CityLandmarkType(val label: String) {
    RAILWAY_STATION("Railway Station"),
    PALACE("Heritage Palace"),
    MARKET("Local Market"),
    CHURCH("Heritage Church"),
    LAKE_ZOO("Lake & Zoo"),
    HILL_TEMPLE("Hilltop Temple")
}

data class CityLandmark(
    val id: String,
    val name: String,
    val type: CityLandmarkType,
    val categoryTag: String,
    val mapX: Float, // 0..1 normalized city minimap position
    val mapY: Float,
    val description: String,
    val historicalNote: String,
    val localNpcRole: String,
    val localNpcDialogue: String,
    val snackName: String,
    val snackCostCash: Int,
    val stampName: String
)

data class CityRouteEdge(
    val fromId: String,
    val toId: String,
    val distanceKm: Float,
    val roadName: String,
    val walkMinutes: Int,
    val landmarkCue: String,
    val crossingsCount: Int,
    val recommendedMode: LocalTransportMode
)

data class ActiveCityTransit(
    val fromId: String,
    val toId: String,
    val mode: LocalTransportMode,
    val roadName: String,
    val totalDistanceKm: Float,
    val distanceTraveledKm: Float = 0f,
    val fareCash: Int = 0
) {
    val progress: Float get() = (distanceTraveledKm / totalDistanceKm.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
    val remainingKm: Float get() = (totalDistanceKm - distanceTraveledKm).coerceAtLeast(0f)
}

data class CityExplorationState(
    val cityName: String = "Mysuru",
    val stateName: String = "Karnataka",
    val currentLandmarkId: String = "mys_station",
    val selectedTargetId: String = "mys_palace",
    val activeTransit: ActiveCityTransit? = null,
    val playerWalkX: Float = 0.25f, // local street/courtyard walk pos
    val facingRight: Boolean = true,
    val collectedStamps: Set<String> = emptySet(),
    val visitedLandmarkIds: Set<String> = setOf("mys_station"),
    val completedRoutesCount: Int = 0,
    val completedMysuruSteps: Set<Int> = setOf(1)
)

object MysuruCityRepository {

    val landmarks = listOf(
        CityLandmark(
            id = "mys_station",
            name = "Mysuru Railway Station",
            type = CityLandmarkType.RAILWAY_STATION,
            categoryTag = "Rail Hub • MYS",
            mapX = 0.22f,
            mapY = 0.36f,
            description = "Historic 1870 heritage station with cream-and-terracotta facades, platform canopies, and city bus plaza.",
            historicalNote = "Gateway to royal Mysuru under South Western Railway. Connected by Jhansi Lakshmibai Road.",
            localNpcRole = "Station Master",
            localNpcDialogue = "Welcome to Mysuru! Walk east along Jhansi Lakshmibai Rd (2.2 km) or take an auto to Mysore Palace.",
            snackName = "Mysuru Filter Coffee",
            snackCostCash = 20,
            stampName = "MYS Rail Stamp"
        ),
        CityLandmark(
            id = "mys_palace",
            name = "Mysore Palace",
            type = CityLandmarkType.PALACE,
            categoryTag = "UNESCO Nominee / Palace",
            mapX = 0.44f,
            mapY = 0.48f,
            description = "Grand Indo-Saracenic royal palace featuring golden domes, stained-glass halls, carved pillars, and sprawling courtyards.",
            historicalNote = "Seat of the Wadiyar dynasty, rebuilt in 1912. Illuminated by nearly 97,000 bulbs on Sunday evenings.",
            localNpcRole = "Heritage Guide",
            localNpcDialogue = "Look up at the Kalyan Mantapa peacock dome! Devaraja Market is just a 0.9 km walk north on Sayyaji Rao Rd.",
            snackName = "Mysore Pak Sweet",
            snackCostCash = 35,
            stampName = "Royal Palace Stamp"
        ),
        CityLandmark(
            id = "mys_market",
            name = "Devaraja Market",
            type = CityLandmarkType.MARKET,
            categoryTag = "Historic Bazaar",
            mapX = 0.40f,
            mapY = 0.30f,
            description = "Century-old vibrant marketplace filled with pyramids of kumkum powder, jasmine garlands, silk sarees, and spices.",
            historicalNote = "Dating back to the 1880s, over 800 local stalls anchor Mysuru's daily trade and street culture.",
            localNpcRole = "Flower Vendor",
            localNpcDialogue = "Fresh Mysuru mallige garlands! Head 2.1 km northeast via Ashoka Rd to see St. Philomena's twin Gothic spires.",
            snackName = "Fresh Tender Coconut",
            snackCostCash = 30,
            stampName = "Devaraja Bazaar Stamp"
        ),
        CityLandmark(
            id = "mys_church",
            name = "St. Philomena's Church",
            type = CityLandmarkType.CHURCH,
            categoryTag = "Neo-Gothic Cathedral",
            mapX = 0.58f,
            mapY = 0.22f,
            description = "Soaring 175-foot twin Neo-Gothic spires inspired by Cologne Cathedral with intricate French stained-glass windows.",
            historicalNote = "Built in 1936 under Maharaja Krishnaraja Wadiyar IV, one of Asia's tallest churches.",
            localNpcRole = "Local Historian",
            localNpcDialogue = "From here, Mysuru Zoo & Karanji Lake are 2.8 km south, or take a City Bus / Auto uphill to Chamundi Hills.",
            snackName = "Bakery Bun & Chai",
            snackCostCash = 25,
            stampName = "Gothic Spire Stamp"
        ),
        CityLandmark(
            id = "mys_zoo",
            name = "Mysuru Zoo & Karanji Lake",
            type = CityLandmarkType.LAKE_ZOO,
            categoryTag = "Wildlife & Lake",
            mapX = 0.66f,
            mapY = 0.56f,
            description = "Lush shaded walkways around Chamarajendra Zoological Gardens and tranquil Karanji Lake butterfly park.",
            historicalNote = "Established in 1892, one of India's oldest and best-maintained heritage zoological parks.",
            localNpcRole = "Park Ranger",
            localNpcDialogue = "Enjoy the lakeside breeze! The winding climb to Chamundi Hills starts just ahead along Chamundi Hill Rd.",
            snackName = "Roasted Peanuts",
            snackCostCash = 20,
            stampName = "Karanji Lake Stamp"
        ),
        CityLandmark(
            id = "mys_chamundi",
            name = "Chamundi Hills & Temple",
            type = CityLandmarkType.HILL_TEMPLE,
            categoryTag = "Hilltop Temple • 1,062m",
            mapX = 0.80f,
            mapY = 0.82f,
            description = "Sacred hilltop sanctuary featuring the towering 7-tier Dravidian gopuram of Chamundeshwari Temple and panoramic city views.",
            historicalNote = "Accessible via the historic 1,000-step stone trail or winding 11.5 km hill road. Home to the monolith Nandi statue.",
            localNpcRole = "Temple Priest & Volunteer",
            localNpcDialogue = "The whole valley of Mysuru glows from this viewpoint! Take a bus or taxi back (13.2 km) to Mysuru Railway Station.",
            snackName = "Prasadam & Warm Milk",
            snackCostCash = 20,
            stampName = "Chamundi Summit Stamp"
        )
    )

    val routes = listOf(
        CityRouteEdge("mys_station", "mys_palace", 2.2f, "Jhansi Lakshmibai Rd → Albert Victor Rd", 26, "KR Circle Clock Tower", 3, LocalTransportMode.WALK),
        CityRouteEdge("mys_palace", "mys_market", 0.9f, "Sayyaji Rao Rd (North Footpath)", 11, "Chamarajendra Circle", 1, LocalTransportMode.WALK),
        CityRouteEdge("mys_market", "mys_church", 2.1f, "Ashoka Rd Heritage Spine", 25, "Fountain Circle", 2, LocalTransportMode.WALK),
        CityRouteEdge("mys_church", "mys_zoo", 2.8f, "Ittigegud Rd → Indiranagar Blvd", 34, "Race Course Crossing", 3, LocalTransportMode.AUTO),
        CityRouteEdge("mys_zoo", "mys_chamundi", 11.5f, "Chamundi Hill Ghat Rd (1,000-Step Link)", 135, "Mahishasura Statue & Nandi", 2, LocalTransportMode.CITY_BUS),
        CityRouteEdge("mys_chamundi", "mys_station", 13.2f, "Chamundi Hill Rd → Sayyaji Rao Rd", 155, "Hardinge Circle → MYS Plaza", 4, LocalTransportMode.TAXI),
        // Convenient bidirectional links
        CityRouteEdge("mys_palace", "mys_station", 2.2f, "Albert Victor Rd → Jhansi Lakshmibai Rd", 26, "Town Hall", 3, LocalTransportMode.WALK),
        CityRouteEdge("mys_palace", "mys_church", 2.7f, "Ashoka Rd Northbound", 32, "St. Philomena Arch", 3, LocalTransportMode.AUTO),
        CityRouteEdge("mys_palace", "mys_chamundi", 12.1f, "Race Course → Chamundi Ghat Rd", 145, "Hill Base Arch", 3, LocalTransportMode.CITY_BUS),
        CityRouteEdge("mys_market", "mys_station", 1.8f, "Sayyaji Rao Rd → Railway Plaza", 22, "KSRTC Stand", 2, LocalTransportMode.WALK),
        CityRouteEdge("mys_church", "mys_chamundi", 13.0f, "Ring Rd → Chamundi Hill Rd", 155, "Hill Viewpoint Curve", 3, LocalTransportMode.TAXI)
    )

    fun findLandmark(id: String): CityLandmark =
        landmarks.find { it.id == id } ?: landmarks.first()

    fun findRoute(fromId: String, toId: String): CityRouteEdge {
        routes.find { it.fromId == fromId && it.toId == toId }?.let { return it }
        routes.find { it.fromId == toId && it.toId == fromId }?.let {
            return it.copy(fromId = fromId, toId = toId)
        }
        val a = findLandmark(fromId)
        val b = findLandmark(toId)
        val estDist = kotlin.math.max(1.2f, kotlin.math.hypot(a.mapX - b.mapX, a.mapY - b.mapY) * 18f)
        return CityRouteEdge(
            fromId = fromId,
            toId = toId,
            distanceKm = (estDist * 10).toInt() / 10f,
            roadName = "Mysuru Connecting Avenue (Est.)",
            walkMinutes = (estDist * 12).toInt(),
            landmarkCue = "City Junction",
            crossingsCount = 2,
            recommendedMode = if (estDist > 5f) LocalTransportMode.AUTO else LocalTransportMode.WALK
        )
    }

    // Required Mysuru round-trip sequence tracking steps
    val mysuruTestChecklist = listOf(
        1 to "Arrive at Mysuru Railway Station",
        2 to "Select Mysore Palace on city map",
        3 to "Walk/travel to Mysore Palace",
        4 to "Explore & collect Palace stamp",
        5 to "Travel to Devaraja Market",
        6 to "Travel to St. Philomena's Church",
        7 to "Travel uphill to Chamundi Hills",
        8 to "Return to Mysuru Railway Station"
    )
}
