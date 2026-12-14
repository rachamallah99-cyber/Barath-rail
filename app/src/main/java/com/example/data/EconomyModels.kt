package com.example.data

enum class TransactionType(val label: String) {
    EARN_COINS("Earned Coins"),
    CONVERT_TO_CASH("Converted to Cash"),
    SPEND_CASH("Spent Bharat Cash"),
    REFUND_CASH("Refunded Bharat Cash"),
    EVENT_BONUS("Event Bonus"),
    MISSION_REWARD("Mission Reward")
}

data class WalletTransaction(
    val id: String,
    val title: String,
    val type: TransactionType,
    val coinsDelta: Int = 0,
    val cashDelta: Int = 0,
    val timestampLabel: String,
    val journeyRefId: String? = null
)

data class MissionItem(
    val id: String,
    val title: String,
    val description: String,
    val isWeekly: Boolean,
    val current: Int,
    val target: Int,
    val coinReward: Int,
    val xpReward: Int,
    val timeRemaining: String,
    val isClaimed: Boolean = false
) {
    val progress: Float get() = (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isComplete: Boolean get() = current >= target
}

data class SeasonalEvent(
    val id: String,
    val title: String,
    val regionLabel: String,
    val description: String,
    val badgeName: String,
    val bonusCoins: Int,
    val progress: Float,
    val timeRemaining: String,
    val exclusiveReward: String
)

data class StorePackage(
    val productId: String,
    val name: String,
    val priceLabel: String,
    val bharatCashAmount: Int,
    val bonusNote: String
)

object EconomyRepository {

    const val CONVERSION_RATE_COINS_PER_CASH = 1 // 100 Bharat Coins = ₹100 Bharat Cash

    fun levelTitle(level: Int): String = when {
        level >= 100 -> "Bharat Legend"
        level >= 75 -> "Railway Master"
        level >= 50 -> "National Explorer"
        level >= 30 -> "Adventure Traveller"
        level >= 20 -> "Indian Traveller"
        level >= 10 -> "City Explorer"
        level >= 5 -> "Railway Explorer"
        else -> "New Traveller"
    }

    fun calculateLevelFromXp(xp: Int): Int = ((xp / 250) + 1).coerceIn(1, 100)
    fun xpProgressWithinLevel(xp: Int): Float = ((xp % 250) / 250f).coerceIn(0f, 1f)
    fun xpForNextLevel(xp: Int): Int = 250 - (xp % 250)

    val initialMissions = listOf(
        // Daily Missions
        MissionItem("d_km20", "Travel 20 Kilometres", "Ride any train route across India for 20 km.", false, 0, 20, 25, 40, "14h 22m"),
        MissionItem("d_station", "Visit a Railway Station", "Walk on Hassan Junction or any station platform.", false, 0, 1, 10, 20, "14h 22m"),
        MissionItem("d_dest", "Explore a Destination", "Step out and explore a tourist destination scene.", false, 0, 1, 20, 35, "14h 22m"),
        MissionItem("d_journey", "Complete 1 Train Journey", "Reach KSR Bengaluru City Junction without abandoning.", false, 0, 1, 50, 90, "14h 22m"),
        MissionItem("d_photos", "Take 3 Photographs", "Capture 3 destination postcards with the camera.", false, 0, 3, 25, 45, "14h 22m"),
        MissionItem("d_npc", "Passenger Interaction", "Talk to a fellow passenger or TTE onboard.", false, 0, 1, 15, 25, "14h 22m"),
        // Weekly Challenges
        MissionItem("w_km500", "Travel 500 Kilometres", "Accumulate 500 km of railway travel distance.", true, 0, 500, 180, 320, "5d 11h"),
        MissionItem("w_states", "Visit 3 Different Environments", "Explore 3 unique tourism biomes (City, Beach, Hills, etc.).", true, 0, 3, 120, 200, "5d 11h"),
        MissionItem("w_classes", "Ride 3 Coach Classes", "Switch and travel in 3 different Indian coach classes.", true, 1, 3, 100, 180, "5d 11h"),
        MissionItem("w_spots", "Explore 5 Attractions", "Take photos across 5 destination moments.", true, 0, 5, 140, 240, "5d 11h"),
        MissionItem("w_night", "Overnight Sleeper Voyage", "Sleep on a berth while the train is moving at night.", true, 0, 1, 150, 260, "5d 11h")
    )

    val seasonalEvents = listOf(
        SeasonalEvent("ev_kashmir", "Kashmir Winter Expedition", "Jammu & Kashmir", "Journey across snow-dusted valleys via USBRL rail & Gulmarg Gondola.", "Snow Rail Badge", 350, 0.12f, "18 Days Left", "Alpine Winter Jacket"),
        SeasonalEvent("ev_kerala", "Kerala Monsoon Adventure", "Kerala", "Ride the Western Ghats in Monsoon Rain weather mode & visit backwaters.", "Monsoon Mariner", 250, 0.30f, "12 Days Left", "Emerald Livery"),
        SeasonalEvent("ev_rajasthan", "Rajasthan Desert Explorer", "Rajasthan", "Explore Jaipur, Udaipur lakes, and Jaisalmer fort routes.", "Desert Royal", 300, 0.10f, "21 Days Left", "Palace Gold Theme"),
        SeasonalEvent("ev_meghalaya", "Meghalaya Waterfall Challenge", "Meghalaya", "Experience waterfall mist scenes and Northeast hill connectors.", "Cloud Chaser", 220, 0.25f, "9 Days Left", "Mist Explorer Hat"),
        SeasonalEvent("ev_temples", "South India Temple Trail", "Karnataka & TN", "Visit Shravanabelagola, Madurai & Rameswaram heritage sites.", "Heritage Pilgrim", 280, 0.40f, "15 Days Left", "Temple Lantern Pin"),
        SeasonalEvent("ev_coastal", "Coastal India Challenge", "Goa & Konkan", "Complete a coastal beach stop & photograph the sunset ocean.", "Konkan Rider", 200, 0.20f, "10 Days Left", "Coastal Vistadome Trim"),
        SeasonalEvent("ev_vande", "Vande Bharat Explorer", "All-India", "Experience the Vande Bharat Express semi-high-speed coach.", "Aero Pioneer", 250, 0.0f, "25 Days Left", "Vande Blue Avatar"),
        SeasonalEvent("ev_grand", "India Grand Railway Tour", "28 States & 8 UTs", "Plan routes spanning Kashmir to Kanyakumari.", "Grand Odyssey", 500, 0.15f, "45 Days Left", "Bharat Legend Crest")
    )

    // Proposed Google Play Billing packages (display-only until Play Console product IDs & server verification are linked)
    val storePackages = listOf(
        StorePackage("bro_cash_50", "Starter Pack", "₹49", 50, "Virtual in-game spending currency"),
        StorePackage("bro_cash_110", "Explorer Pack", "₹99", 110, "+10 Bonus Bharat Cash"),
        StorePackage("bro_cash_230", "Traveller Pack", "₹199", 230, "+30 Bonus Bharat Cash"),
        StorePackage("bro_cash_600", "Adventure Pack", "₹499", 600, "+100 Bonus Bharat Cash"),
        StorePackage("bro_cash_1250", "Premium Pack", "₹999", 1250, "+250 Bonus Bharat Cash")
    )

    // Sample game economy ticket prices (not real IRCTC fares)
    fun gameCoachBasePrice(coachClass: CoachClass): Int = when (coachClass) {
        CoachClass.GEN -> 40
        CoachClass.SECOND_SITTING -> 60
        CoachClass.SLEEPER -> 100
        CoachClass.DOUBLE_DECKER -> 180
        CoachClass.CC -> 180
        CoachClass.AC_3E -> 220
        CoachClass.AC_3A -> 250
        CoachClass.EC -> 380
        CoachClass.AC_2A -> 400
        CoachClass.VANDE_BHARAT -> 500
        CoachClass.VISTADOME -> 550
        CoachClass.AC_1A -> 600
    }
}
