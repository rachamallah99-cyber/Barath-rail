package com.example.data

enum class AtlasCategory(val label: String) {
    TEMPLE("Temple"),
    FORT("Fort"),
    PALACE("Palace"),
    UNESCO_MONUMENT("UNESCO / Monument"),
    BEACH("Beach"),
    WATERFALL("Waterfall"),
    MOUNTAIN("Hill / Mountain"),
    NATIONAL_PARK("National Park / Wildlife"),
    LAKE("Lake / Backwater"),
    PILGRIMAGE("Pilgrimage"),
    MARKET_HERITAGE("Market / Village")
}

enum class VisualisationStatus(val label: String, val isPlayableNow: Boolean) {
    DETAILED_REGIONAL_3D("Playable Regional Slice", true),
    BASIC_EXPLORABLE("Playable Biome Scene", true),
    PENDING_3D_WORLD("3D World Pending", false)
}

data class AtlasDestination(
    val id: String,
    val name: String,
    val stateOrUt: String,
    val district: String,
    val cityOrTown: String,
    val region: IndiaRegion,
    val category: AtlasCategory,
    val lat: Double,
    val lng: Double,
    val hasDirectRail: Boolean,
    val nearestStationCode: String,
    val nearestStationName: String,
    val distanceFromStationKm: Float,
    val lastMileMode: String,
    val estimatedTravelNote: String,
    val sourceAttribution: String,
    val status: VisualisationStatus,
    val launchEnv: DestinationEnvironment? = null,
    val launchMysuruId: String? = null
)

data class NationalCoverageStats(
    val totalRecords: Int,
    val statesAndUtsCovered: Int,
    val verifiedCoordinatesCount: Int,
    val directRailCount: Int,
    val lastMileCount: Int,
    val playableNowCount: Int,
    val pending3dCount: Int,
    val unescoCount: Int
)

/**
 * Expandable master India tourism database schema covering all 28 States and 8 Union Territories.
 * Ready to ingest thousands of records via remote GIS/GeoJSON packs or local Room tables.
 * Adheres strictly to the No Fake Coverage Rule via explicit VisualisationStatus per record.
 */
object NationalAtlasDatabase {

    val destinations: List<AtlasDestination> = listOf(
        // === KARNATAKA (Connected Vertical Slice + State Gems) ===
        AtlasDestination("IN-KA-MYS-01", "Mysore Palace", "Karnataka", "Mysuru", "Mysuru", IndiaRegion.SOUTH, AtlasCategory.PALACE, 12.3052, 76.6552, true, "MYS", "Mysuru Jn", 2.2f, "Walk / Auto", "26 min walk", "ASI / Karnataka Tourism", VisualisationStatus.DETAILED_REGIONAL_3D, launchMysuruId = "mys_palace"),
        AtlasDestination("IN-KA-MYS-02", "Devaraja Market", "Karnataka", "Mysuru", "Mysuru", IndiaRegion.SOUTH, AtlasCategory.MARKET_HERITAGE, 12.3133, 76.6512, true, "MYS", "Mysuru Jn", 1.8f, "Walk / Auto", "22 min walk", "OSM / State Tourism", VisualisationStatus.DETAILED_REGIONAL_3D, launchMysuruId = "mys_market"),
        AtlasDestination("IN-KA-MYS-03", "St. Philomena's Church", "Karnataka", "Mysuru", "Mysuru", IndiaRegion.SOUTH, AtlasCategory.PILGRIMAGE, 12.3210, 76.6584, true, "MYS", "Mysuru Jn", 2.9f, "Auto / Bus", "12 min auto", "Karnataka Tourism", VisualisationStatus.DETAILED_REGIONAL_3D, launchMysuruId = "mys_church"),
        AtlasDestination("IN-KA-MYS-04", "Chamundeshwari Temple & Hills", "Karnataka", "Mysuru", "Mysuru", IndiaRegion.SOUTH, AtlasCategory.TEMPLE, 12.2724, 76.6703, false, "MYS", "Mysuru Jn", 13.2f, "City Bus / Taxi / 1000 Steps", "35 min bus", "Incredible India / ASI", VisualisationStatus.DETAILED_REGIONAL_3D, launchMysuruId = "mys_chamundi"),
        AtlasDestination("IN-KA-BLR-01", "Vidhana Soudha & Cubbon Park", "Karnataka", "Bengaluru Urban", "Bengaluru", IndiaRegion.SOUTH, AtlasCategory.PALACE, 12.9797, 77.5909, true, "SBC", "KSR Bengaluru", 2.9f, "Metro / Walk / Auto", "12 min Metro", "Karnataka Tourism / OSM", VisualisationStatus.DETAILED_REGIONAL_3D, launchEnv = DestinationEnvironment.CITY_BENGALURU),
        AtlasDestination("IN-KA-HAS-01", "Shravanabelagola Gomateshwara", "Karnataka", "Hassan", "Shravanabelagola", IndiaRegion.SOUTH, AtlasCategory.PILGRIMAGE, 12.8576, 76.4876, true, "SBGA", "Shravanabelagola", 2.0f, "Walk / Auto", "8 min auto", "ASI / Jain Heritage", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-KA-HAS-02", "Chennakeshava Temple, Belur", "Karnataka", "Hassan", "Belur", IndiaRegion.SOUTH, AtlasCategory.UNESCO_MONUMENT, 13.1623, 75.8599, false, "HAS", "Hassan Jn", 38.0f, "KSRTC Bus / Taxi", "55 min road", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-KA-VJN-01", "Hampi Group of Monuments", "Karnataka", "Vijayanagara", "Hampi", IndiaRegion.SOUTH, AtlasCategory.UNESCO_MONUMENT, 15.3350, 76.4600, false, "HPT", "Hosapete Jn", 13.0f, "Auto / Bus", "25 min road", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-KA-BGK-01", "Badami Cave Temples", "Karnataka", "Bagalkote", "Badami", IndiaRegion.SOUTH, AtlasCategory.TEMPLE, 15.9149, 75.6768, true, "BDM", "Badami", 5.0f, "Auto / Bus", "12 min auto", "ASI / Incredible India", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-KA-UKN-01", "Om Beach, Gokarna", "Karnataka", "Uttara Kannada", "Gokarna", IndiaRegion.SOUTH, AtlasCategory.BEACH, 14.5194, 74.3220, false, "GOK", "Gokarna Road", 10.5f, "Auto / Taxi", "22 min road", "OSM / Karnataka Tourism", VisualisationStatus.BASIC_EXPLORABLE, launchEnv = DestinationEnvironment.BEACH),
        AtlasDestination("IN-KA-SMG-01", "Jog Falls", "Karnataka", "Shivamogga", "Sagara", IndiaRegion.SOUTH, AtlasCategory.WATERFALL, 14.2294, 74.8125, false, "SRF", "Sagar Jambagaru", 30.0f, "Bus / Taxi", "45 min road", "Incredible India / OSM", VisualisationStatus.BASIC_EXPLORABLE, launchEnv = DestinationEnvironment.WATERFALL),
        AtlasDestination("IN-KA-KDG-01", "Coorg (Madikeri) Abbey Falls", "Karnataka", "Kodagu", "Madikeri", IndiaRegion.SOUTH, AtlasCategory.MOUNTAIN, 12.4586, 75.7163, false, "MYS", "Mysuru Jn", 120.0f, "KSRTC Bus / Taxi", "3 hr hill road", "Karnataka Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-KA-CKM-01", "Mullayanagiri Peak", "Karnataka", "Chikkamagaluru", "Chikkamagaluru", IndiaRegion.SOUTH, AtlasCategory.MOUNTAIN, 13.3909, 75.7213, false, "CMGR", "Chikkamagaluru", 22.0f, "Jeep / Taxi", "45 min ghat", "OSM / State Tourism", VisualisationStatus.PENDING_3D_WORLD),

        // === JAMMU & KASHMIR + LADAKH ===
        AtlasDestination("IN-JK-SXR-01", "Dal Lake & Houseboats", "Jammu & Kashmir", "Srinagar", "Srinagar", IndiaRegion.NORTH, AtlasCategory.LAKE, 34.1116, 74.8723, false, "SINA", "Srinagar", 12.0f, "Taxi / Shikara", "25 min road", "Incredible India / J&K Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-JK-BAR-01", "Gulmarg Gondola & Peaks", "Jammu & Kashmir", "Baramulla", "Gulmarg", IndiaRegion.NORTH, AtlasCategory.MOUNTAIN, 34.0484, 74.3805, false, "SINA", "Srinagar", 51.0f, "Taxi + Ropeway", "1 hr 40 min", "J&K Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-JK-REA-01", "Vaishno Devi Shrine, Katra", "Jammu & Kashmir", "Reasi", "Katra", IndiaRegion.NORTH, AtlasCategory.PILGRIMAGE, 33.0308, 74.9490, true, "SVDK", "S.M.V.D. Katra", 1.5f, "Foot Trek / Pony / Ropeway", "12 km uphill trek", "Indian Railways / Shrine Board", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-LA-LEH-01", "Pangong Tso Lake", "Ladakh", "Leh", "Spangmik", IndiaRegion.NORTH, AtlasCategory.LAKE, 33.7595, 78.6674, false, "JAT", "Jammu Tawi", 815.0f, "Multi-day Highway / Flight", "No direct rail", "Incredible India / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-LA-LEH-02", "Thiksey Monastery", "Ladakh", "Leh", "Thiksey", IndiaRegion.NORTH, AtlasCategory.PILGRIMAGE, 34.0563, 77.6669, false, "JAT", "Jammu Tawi", 690.0f, "Highway / Flight", "No direct rail", "Ladakh Tourism / ASI", VisualisationStatus.PENDING_3D_WORLD),

        // === HIMACHAL PRADESH & UTTARAKHAND ===
        AtlasDestination("IN-HP-SML-01", "The Ridge & Christ Church, Shimla", "Himachal Pradesh", "Shimla", "Shimla", IndiaRegion.NORTH, AtlasCategory.MOUNTAIN, 31.1048, 77.1734, true, "SML", "Shimla (Toy Train)", 1.2f, "Walk / Lift", "15 min walk", "UNESCO Kalka-Shimla / OSM", VisualisationStatus.BASIC_EXPLORABLE, launchEnv = DestinationEnvironment.MOUNTAIN),
        AtlasDestination("IN-HP-KUL-01", "Manali & Hadimba Devi Temple", "Himachal Pradesh", "Kullu", "Manali", IndiaRegion.NORTH, AtlasCategory.MOUNTAIN, 32.2484, 77.1806, false, "CDG", "Chandigarh", 310.0f, "Volvo Bus / Taxi", "8 hr mountain highway", "HP Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-HP-KNG-01", "Dharamshala & McLeod Ganj", "Himachal Pradesh", "Kangra", "Dharamshala", IndiaRegion.NORTH, AtlasCategory.PILGRIMAGE, 32.2396, 76.3213, false, "PTKC", "Pathankot Cantt", 85.0f, "Bus / Taxi", "2.5 hr road", "HP Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-UK-HRD-01", "Har Ki Pauri, Haridwar", "Uttarakhand", "Haridwar", "Haridwar", IndiaRegion.NORTH, AtlasCategory.PILGRIMAGE, 29.9567, 78.1710, true, "HW", "Haridwar Jn", 2.1f, "Walk / E-Rickshaw", "10 min auto", "Incredible India / UK Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-UK-DEH-01", "Laxman Jhula & Rishikesh", "Uttarakhand", "Dehradun", "Rishikesh", IndiaRegion.NORTH, AtlasCategory.PILGRIMAGE, 30.1260, 78.3298, true, "YNRK", "Yog Nagari Rishikesh", 4.5f, "Auto / Bus", "15 min road", "Indian Railways / UK Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-UK-RUD-01", "Kedarnath Temple (Jyotirlinga)", "Uttarakhand", "Rudraprayag", "Kedarnath", IndiaRegion.NORTH, AtlasCategory.TEMPLE, 30.7352, 79.0669, false, "YNRK", "Rishikesh", 220.0f, "Road + 16 km Trek / Heli", "Seasonal pilgrimage", "ASI / Char Dham", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-UK-CHA-01", "Badrinath Temple", "Uttarakhand", "Chamoli", "Badrinath", IndiaRegion.NORTH, AtlasCategory.TEMPLE, 30.7433, 79.4938, false, "YNRK", "Rishikesh", 295.0f, "Mountain Highway", "10 hr road", "Char Dham / UK Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-UK-NAI-01", "Jim Corbett National Park", "Uttarakhand", "Nainital", "Ramnagar", IndiaRegion.NORTH, AtlasCategory.NATIONAL_PARK, 29.5300, 78.7747, true, "RMR", "Ramnagar", 14.0f, "Safari Gypsy", "25 min road", "NTCA / Incredible India", VisualisationStatus.PENDING_3D_WORLD),

        // === PUNJAB, CHANDIGARH, HARYANA, DELHI, UP ===
        AtlasDestination("IN-PB-ASR-01", "Sri Harmandir Sahib (Golden Temple)", "Punjab", "Amritsar", "Amritsar", IndiaRegion.NORTH, AtlasCategory.PILGRIMAGE, 31.6200, 74.8765, true, "ASR", "Amritsar Jn", 2.3f, "Heritage Street Walk / Auto", "10 min walk/auto", "Incredible India / Sikh Heritage", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-CH-CHD-01", "Rock Garden & Sukhna Lake", "Chandigarh", "Chandigarh", "Chandigarh", IndiaRegion.NORTH, AtlasCategory.LAKE, 30.7525, 76.8101, true, "CDG", "Chandigarh Jn", 6.5f, "Auto / Bus", "18 min road", "Chandigarh Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-HR-KRK-01", "Brahma Sarovar, Kurukshetra", "Haryana", "Kurukshetra", "Kurukshetra", IndiaRegion.NORTH, AtlasCategory.PILGRIMAGE, 29.9616, 76.8321, true, "KKDE", "Kurukshetra Jn", 3.5f, "Auto / E-Rickshaw", "12 min road", "Haryana Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-DL-NDL-01", "Red Fort & Chandni Chowk", "Delhi (NCT)", "Central Delhi", "New Delhi", IndiaRegion.NORTH, AtlasCategory.UNESCO_MONUMENT, 28.6562, 77.2410, true, "DLI", "Old Delhi Jn", 1.8f, "Metro / Walk", "8 min Metro", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-DL-NDL-02", "Qutub Minar", "Delhi (NCT)", "South Delhi", "New Delhi", IndiaRegion.NORTH, AtlasCategory.UNESCO_MONUMENT, 28.5245, 77.1855, true, "NZM", "H. Nizamuddin", 11.0f, "Delhi Metro", "28 min Metro", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-UP-AGR-01", "Taj Mahal", "Uttar Pradesh", "Agra", "Agra", IndiaRegion.NORTH, AtlasCategory.UNESCO_MONUMENT, 27.1751, 78.0421, true, "AGC", "Agra Cantt", 6.0f, "Auto / Battery Bus", "15 min road", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-UP-VNS-01", "Kashi Vishwanath (Jyotirlinga) & Ghats", "Uttar Pradesh", "Varanasi", "Varanasi", IndiaRegion.NORTH, AtlasCategory.TEMPLE, 25.3109, 83.0107, true, "BSB", "Varanasi Jn", 4.2f, "E-Rickshaw / Walk", "18 min road", "Incredible India / UP Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-UP-AYO-01", "Shri Ram Janmabhoomi, Ayodhya", "Uttar Pradesh", "Ayodhya", "Ayodhya", IndiaRegion.NORTH, AtlasCategory.TEMPLE, 26.7956, 82.1944, true, "AY", "Ayodhya Dham Jn", 1.5f, "Walk / E-Cart", "12 min walk", "UP Tourism / Indian Railways", VisualisationStatus.PENDING_3D_WORLD),

        // === RAJASTHAN, GUJARAT, MP, CHHATTISGARH ===
        AtlasDestination("IN-RJ-JAI-01", "Amer Fort & Hawa Mahal", "Rajasthan", "Jaipur", "Jaipur", IndiaRegion.NORTH, AtlasCategory.FORT, 26.9855, 75.8513, true, "JP", "Jaipur Jn", 11.0f, "City Bus / Auto / Metro", "28 min road", "UNESCO / Rajasthan Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-RJ-JSM-01", "Jaisalmer Sonar Quila (Living Fort)", "Rajasthan", "Jaisalmer", "Jaisalmer", IndiaRegion.NORTH, AtlasCategory.FORT, 26.9124, 70.9126, true, "JSM", "Jaisalmer", 2.0f, "Auto / Walk", "10 min road", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-RJ-UDZ-01", "City Palace & Lake Pichola", "Rajasthan", "Udaipur", "Udaipur", IndiaRegion.NORTH, AtlasCategory.PALACE, 24.5764, 73.6835, true, "UDZ", "Udaipur City", 3.5f, "Auto / Taxi", "12 min road", "Rajasthan Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-RJ-JOD-01", "Mehrangarh Fort", "Rajasthan", "Jodhpur", "Jodhpur", IndiaRegion.NORTH, AtlasCategory.FORT, 26.2983, 73.0188, true, "JU", "Jodhpur Jn", 5.5f, "Auto / Taxi", "18 min uphill", "ASI / Rajasthan Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-GJ-DWK-01", "Dwarkadhish Temple", "Gujarat", "Devbhumi Dwarka", "Dwarka", IndiaRegion.WEST, AtlasCategory.TEMPLE, 22.2376, 68.9674, true, "DWK", "Dwarka", 2.0f, "Auto / Walk", "10 min road", "Gujarat Tourism / Char Dham", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-GJ-SMN-01", "Somnath Temple (Jyotirlinga)", "Gujarat", "Gir Somnath", "Veraval", IndiaRegion.WEST, AtlasCategory.TEMPLE, 20.8880, 70.4012, true, "VRL", "Veraval Jn", 7.0f, "Auto / Bus", "15 min road", "Gujarat Tourism / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-GJ-EKV-01", "Statue of Unity", "Gujarat", "Narmada", "Ekta Nagar", IndiaRegion.WEST, AtlasCategory.UNESCO_MONUMENT, 21.8380, 73.7191, true, "EKNR", "Ekta Nagar", 7.0f, "Free Shuttle Bus", "15 min road", "Gujarat Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-GJ-KTC-01", "Great Rann of Kutch", "Gujarat", "Kutch", "Dhordo", IndiaRegion.WEST, AtlasCategory.LAKE, 23.7337, 69.8597, false, "BHUJ", "Bhuj", 85.0f, "Bus / Taxi", "2 hr road", "Incredible India / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-MP-CHP-01", "Khajuraho Group of Monuments", "Madhya Pradesh", "Chhatarpur", "Khajuraho", IndiaRegion.WEST, AtlasCategory.UNESCO_MONUMENT, 24.8318, 79.9199, true, "KURJ", "Khajuraho", 8.0f, "Auto / Taxi", "15 min road", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-MP-RSN-01", "Sanchi Stupa", "Madhya Pradesh", "Raisen", "Sanchi", IndiaRegion.WEST, AtlasCategory.UNESCO_MONUMENT, 23.4793, 77.7396, true, "SCI", "Sanchi", 1.5f, "Walk / Auto", "10 min walk", "UNESCO / ASI / Buddhist", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-MP-UJJ-01", "Mahakaleshwar (Jyotirlinga)", "Madhya Pradesh", "Ujjain", "Ujjain", IndiaRegion.WEST, AtlasCategory.TEMPLE, 23.1828, 75.7682, true, "UJN", "Ujjain Jn", 2.0f, "Walk / E-Rickshaw", "10 min road", "MP Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-CG-BST-01", "Chitrakote Waterfalls", "Chhattisgarh", "Bastar", "Jagdalpur", IndiaRegion.EAST, AtlasCategory.WATERFALL, 19.2072, 81.7001, false, "JDB", "Jagdalpur", 39.0f, "Bus / Taxi", "1 hr road", "CG Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),

        // === MAHARASHTRA, GOA, DNH/DD ===
        AtlasDestination("IN-MH-MUM-01", "Gateway of India & CSMT", "Maharashtra", "Mumbai", "Mumbai", IndiaRegion.WEST, AtlasCategory.UNESCO_MONUMENT, 18.9220, 72.8347, true, "CSMT", "Mumbai CSMT", 2.8f, "Local Bus / Taxi / Walk", "12 min road", "UNESCO / Indian Railways", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-MH-CSN-01", "Ajanta & Ellora Caves", "Maharashtra", "Chh. Sambhajinagar", "Ellora", IndiaRegion.WEST, AtlasCategory.UNESCO_MONUMENT, 20.0268, 75.1790, false, "AWB", "Aurangabad", 30.0f, "MSRTC Bus / Taxi", "50 min road", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-MH-RAI-01", "Raigad Fort", "Maharashtra", "Raigad", "Mahad", IndiaRegion.WEST, AtlasCategory.FORT, 18.2347, 73.4464, false, "MNI", "Mangaon", 38.0f, "Bus / Taxi + Ropeway", "1 hr + ropeway", "ASI / Maharashtra Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-MH-PUN-01", "Shaniwar Wada & Lonavala Forts", "Maharashtra", "Pune", "Pune", IndiaRegion.WEST, AtlasCategory.FORT, 18.5196, 73.8553, true, "PUNE", "Pune Jn", 3.2f, "Metro / Auto", "12 min road", "ASI / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-GA-SGO-01", "Calangute, Baga & Dudhsagar", "Goa", "North Goa", "Panaji", IndiaRegion.WEST, AtlasCategory.BEACH, 15.5439, 73.7553, true, "MAO", "Madgaon / Thivim", 18.0f, "Taxi / Bus", "30 min road", "Goa Tourism / OSM", VisualisationStatus.BASIC_EXPLORABLE, launchEnv = DestinationEnvironment.BEACH),
        AtlasDestination("IN-DD-DIU-01", "Diu Fort & Nagoa Beach", "Dadra & Nagar Haveli & Daman & Diu", "Diu", "Diu", IndiaRegion.WEST, AtlasCategory.FORT, 20.7144, 70.9874, false, "VRL", "Veraval Jn", 90.0f, "Bus / Taxi", "2 hr coast road", "UT Tourism / ASI", VisualisationStatus.PENDING_3D_WORLD),

        // === KERALA, TAMIL NADU, AP, TELANGANA, PUDUCHERRY, LAKSHADWEEP ===
        AtlasDestination("IN-KL-ALP-01", "Alleppey Backwaters", "Kerala", "Alappuzha", "Alappuzha", IndiaRegion.SOUTH, AtlasCategory.LAKE, 9.4981, 76.3388, true, "ALLP", "Alappuzha", 3.5f, "Auto + Houseboat Ferry", "15 min road", "Kerala Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-KL-IDK-01", "Munnar Tea Hills", "Kerala", "Idukki", "Munnar", IndiaRegion.SOUTH, AtlasCategory.MOUNTAIN, 10.0889, 77.0595, false, "AWY", "Aluva", 110.0f, "KSRTC Hill Bus / Taxi", "3.5 hr ghat", "Kerala Tourism", VisualisationStatus.BASIC_EXPLORABLE, launchEnv = DestinationEnvironment.MOUNTAIN),
        AtlasDestination("IN-KL-ERN-01", "Fort Kochi & Chinese Nets", "Kerala", "Ernakulam", "Kochi", IndiaRegion.SOUTH, AtlasCategory.MARKET_HERITAGE, 9.9658, 76.2421, true, "ERS", "Ernakulam Jn", 11.0f, "Water Metro Ferry / Bus", "20 min ferry", "Kerala Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-TN-MDU-01", "Meenakshi Amman Temple", "Tamil Nadu", "Madurai", "Madurai", IndiaRegion.SOUTH, AtlasCategory.TEMPLE, 9.9195, 78.1193, true, "MDU", "Madurai Jn", 1.8f, "Walk / Auto", "10 min walk", "TN Tourism / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-TN-RMM-01", "Ramanathaswamy Temple (Jyotirlinga)", "Tamil Nadu", "Ramanathapuram", "Rameswaram", IndiaRegion.SOUTH, AtlasCategory.TEMPLE, 9.2881, 79.3174, true, "RMM", "Rameswaram", 1.6f, "Walk / Auto", "8 min walk", "Pamban Rail / TN Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-TN-KKM-01", "Vivekananda Rock, Kanyakumari", "Tamil Nadu", "Kanniyakumari", "Kanyakumari", IndiaRegion.SOUTH, AtlasCategory.BEACH, 8.0780, 77.5554, true, "CAPE", "Kanyakumari", 1.4f, "Walk + Ferry", "10 min ferry", "Incredible India / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-TN-NLG-01", "Ooty (Nilgiri Mountain Rail)", "Tamil Nadu", "Nilgiris", "Udhagamandalam", IndiaRegion.SOUTH, AtlasCategory.MOUNTAIN, 11.4064, 76.6932, true, "UAM", "Udhagamandalam", 1.0f, "Walk / Bus", "UNESCO Toy Train", "UNESCO / Indian Railways", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-AP-TPT-01", "Tirumala Venkateswara Temple", "Andhra Pradesh", "Tirupati", "Tirumala", IndiaRegion.SOUTH, AtlasCategory.TEMPLE, 13.6833, 79.3474, false, "TPTY", "Tirupati Main", 22.0f, "TTD Ghat Bus / Foot Trail", "45 min hill bus", "TTD / AP Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-AP-ASR-01", "Araku Valley & Borra Caves", "Andhra Pradesh", "Alluri Sitharama Raju", "Araku", IndiaRegion.SOUTH, AtlasCategory.MOUNTAIN, 18.3273, 82.8775, true, "ARK", "Araku", 2.5f, "Auto / Bus", "Vistadome scenic line", "AP Tourism / Indian Railways", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-TS-HYD-01", "Charminar & Golconda Fort", "Telangana", "Hyderabad", "Hyderabad", IndiaRegion.SOUTH, AtlasCategory.FORT, 17.3616, 78.4747, true, "HYB", "Hyderabad Deccan", 4.5f, "Metro / Auto", "18 min road", "ASI / Telangana Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-PY-PYD-01", "Promenade Beach & French Quarter", "Puducherry", "Puducherry", "Puducherry", IndiaRegion.SOUTH, AtlasCategory.BEACH, 11.9340, 79.8359, true, "PDY", "Puducherry", 1.2f, "Walk / Auto", "10 min walk", "UT Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-LD-AGA-01", "Agatti & Bangaram Lagoon", "Lakshadweep", "Lakshadweep", "Agatti", IndiaRegion.SOUTH, AtlasCategory.BEACH, 10.8586, 72.1945, false, "ERS", "Ernakulam (Kochi)", 450.0f, "Ship / Flight from Kochi", "No rail connectivity", "Incredible India", VisualisationStatus.PENDING_3D_WORLD),

        // === EAST & ISLANDS ===
        AtlasDestination("IN-WB-KOL-01", "Victoria Memorial & Howrah Bridge", "West Bengal", "Kolkata", "Kolkata", IndiaRegion.EAST, AtlasCategory.PALACE, 22.5448, 88.3426, true, "HWH", "Howrah Jn", 5.8f, "Ferry / Metro / Bus", "20 min transit", "ASI / WB Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-WB-DJL-01", "Darjeeling Tiger Hill & Loop", "West Bengal", "Darjeeling", "Darjeeling", IndiaRegion.EAST, AtlasCategory.MOUNTAIN, 27.0360, 88.2627, true, "DJ", "Darjeeling (DHR)", 11.0f, "Toy Train + Jeep", "UNESCO heritage line", "UNESCO / Indian Railways", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-OD-PUR-01", "Jagannath Temple, Puri", "Odisha", "Puri", "Puri", IndiaRegion.EAST, AtlasCategory.TEMPLE, 19.8049, 85.8179, true, "PURI", "Puri", 2.8f, "Auto / Walk", "12 min road", "Char Dham / Odisha Tourism", VisualisationStatus.BASIC_EXPLORABLE, launchEnv = DestinationEnvironment.PILGRIMAGE),
        AtlasDestination("IN-OD-KON-01", "Konark Sun Temple", "Odisha", "Puri", "Konark", IndiaRegion.EAST, AtlasCategory.UNESCO_MONUMENT, 19.8876, 86.0945, false, "PURI", "Puri", 35.0f, "Marine Drive Bus / Taxi", "55 min coast", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-BR-GYA-01", "Mahabodhi Temple, Bodh Gaya", "Bihar", "Gaya", "Bodh Gaya", IndiaRegion.EAST, AtlasCategory.UNESCO_MONUMENT, 24.6961, 84.9914, false, "GAYA", "Gaya Jn", 16.0f, "Auto / Bus", "30 min road", "UNESCO / Buddhist Heritage", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-BR-NAL-01", "Nalanda University Ruins", "Bihar", "Nalanda", "Nalanda", IndiaRegion.EAST, AtlasCategory.UNESCO_MONUMENT, 25.1357, 85.4449, true, "NLD", "Nalanda", 2.0f, "Auto / Walk", "10 min road", "UNESCO / ASI", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-JH-RNC-01", "Hundru Falls", "Jharkhand", "Ranchi", "Ranchi", IndiaRegion.EAST, AtlasCategory.WATERFALL, 23.4500, 85.6500, false, "RNC", "Ranchi Jn", 45.0f, "Taxi / Bus", "1.5 hr road", "Jharkhand Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-SK-GTK-01", "Gangtok & Tsomgo Lake", "Sikkim", "East Sikkim", "Gangtok", IndiaRegion.EAST, AtlasCategory.MOUNTAIN, 27.3389, 88.6065, false, "NJP", "New Jalpaiguri", 120.0f, "Hill Taxi / Ropeway", "4 hr mountain drive", "Sikkim Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-AN-HVL-01", "Radhanagar Beach, Havelock", "Andaman & Nicobar Islands", "South Andaman", "Swaraj Dweep", IndiaRegion.EAST, AtlasCategory.BEACH, 11.9844, 92.9508, false, "MAS", "Chennai / Kolkata", 1370.0f, "Flight / Ship + Ferry", "No rail connectivity", "Incredible India / UT Tourism", VisualisationStatus.PENDING_3D_WORLD),

        // === NORTHEAST (All Seven Sisters!) ===
        AtlasDestination("IN-AS-GHY-01", "Kamakhya Temple (Shakti Peetha)", "Assam", "Kamrup Metro", "Guwahati", IndiaRegion.NORTHEAST, AtlasCategory.TEMPLE, 26.1664, 91.7055, true, "KYQ", "Kamakhya Jn", 3.8f, "Bus / Taxi", "15 min uphill", "Assam Tourism / Incredible India", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-AS-GOL-01", "Kaziranga National Park", "Assam", "Golaghat", "Kohora", IndiaRegion.NORTHEAST, AtlasCategory.NATIONAL_PARK, 26.5775, 93.1711, false, "JTTN", "Jorhat / Guwahati", 96.0f, "Bus / Taxi + Safari", "2.5 hr road", "UNESCO / NTCA", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-ML-EKH-01", "Nohkalikai Falls, Cherrapunji", "Meghalaya", "East Khasi Hills", "Sohra", IndiaRegion.NORTHEAST, AtlasCategory.WATERFALL, 25.2759, 91.6860, false, "GHY", "Guwahati", 148.0f, "Shared Sumo / Taxi", "4.5 hr hill road", "Meghalaya Tourism / OSM", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-ML-WJH-01", "Dawki Umngot River", "Meghalaya", "West Jaintia Hills", "Dawki", IndiaRegion.NORTHEAST, AtlasCategory.LAKE, 25.1846, 92.0209, false, "GHY", "Guwahati", 172.0f, "Hill Highway + Boat", "5 hr road", "Incredible India", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-AR-TWG-01", "Tawang Monastery", "Arunachal Pradesh", "Tawang", "Tawang", IndiaRegion.NORTHEAST, AtlasCategory.PILGRIMAGE, 27.5861, 91.8594, false, "TZTB", "Tezpur / Naharlagun", 320.0f, "Sela Pass Mountain Road", "11 hr highway", "Arunachal Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-NL-KOH-01", "Dzukou Valley & Kohima", "Nagaland", "Kohima", "Kohima", IndiaRegion.NORTHEAST, AtlasCategory.MOUNTAIN, 25.5653, 94.0725, false, "DMV", "Dimapur", 74.0f, "Hill Taxi + Trek", "3 hr road", "Nagaland Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-MN-BPR-01", "Loktak Lake & Keibul Lamjao", "Manipur", "Bishnupur", "Moirang", IndiaRegion.NORTHEAST, AtlasCategory.NATIONAL_PARK, 24.5316, 93.8113, false, "DMV", "Dimapur / Jiribam", 255.0f, "Highway / Bus", "No rail to valley", "Manipur Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-MZ-AIZ-01", "Vantawng Falls & Aizawl", "Mizoram", "Serchhip", "Aizawl", IndiaRegion.NORTHEAST, AtlasCategory.WATERFALL, 23.2974, 92.7681, false, "BHRB", "Bairabi", 128.0f, "Winding Ridge Road", "4 hr road", "Mizoram Tourism", VisualisationStatus.PENDING_3D_WORLD),
        AtlasDestination("IN-TR-AGT-01", "Neermahal & Ujjayanta Palace", "Tripura", "West Tripura", "Agartala", IndiaRegion.NORTHEAST, AtlasCategory.PALACE, 23.8371, 91.2818, true, "AGTL", "Agartala", 5.2f, "Auto / Bus", "15 min road", "Tripura Tourism / Indian Railways", VisualisationStatus.PENDING_3D_WORLD)
    )

    fun computeStats(records: List<AtlasDestination> = destinations): NationalCoverageStats {
        val states = records.map { it.stateOrUt }.toSet().size
        val verifiedCoords = records.count { it.lat != 0.0 && it.lng != 0.0 }
        val directRail = records.count { it.hasDirectRail }
        val lastMile = records.size - directRail
        val playable = records.count { it.status.isPlayableNow }
        val pending = records.size - playable
        val unesco = records.count { it.category == AtlasCategory.UNESCO_MONUMENT }
        return NationalCoverageStats(
            totalRecords = records.size,
            statesAndUtsCovered = states,
            verifiedCoordinatesCount = verifiedCoords,
            directRailCount = directRail,
            lastMileCount = lastMile,
            playableNowCount = playable,
            pending3dCount = pending,
            unescoCount = unesco
        )
    }

    fun search(
        query: String,
        region: IndiaRegion? = null,
        category: AtlasCategory? = null,
        railOnly: Boolean = false
    ): List<AtlasDestination> {
        val q = query.trim().lowercase()
        return destinations.filter { d ->
            val matchesRegion = region == null || d.region == region
            val matchesCat = category == null || d.category == category
            val matchesRail = !railOnly || d.hasDirectRail
            val matchesQuery = q.isEmpty() ||
                d.name.lowercase().contains(q) ||
                d.stateOrUt.lowercase().contains(q) ||
                d.district.lowercase().contains(q) ||
                d.cityOrTown.lowercase().contains(q) ||
                d.category.label.lowercase().contains(q) ||
                d.nearestStationName.lowercase().contains(q) ||
                d.nearestStationCode.lowercase().contains(q) ||
                d.sourceAttribution.lowercase().contains(q)
            matchesRegion && matchesCat && matchesRail && matchesQuery
        }
    }
}
