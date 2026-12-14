package com.example.data

object IndiaRailRepository {

    // Hassan -> KSR Bengaluru realistic vertical slice route stops
    val hassanToBengaluruStops = listOf(
        RouteStop("HAS", "Hassan Junction", 0, "08:15", 0, 1),
        RouteStop("SBGA", "Shravanabelagola", 41, "08:52", 2, 1),
        RouteStop("BGNR", "B.G. Nagar", 69, "09:18", 1, 2),
        RouteStop("KIGL", "Kunigal", 107, "09:50", 2, 1),
        RouteStop("NMGA", "Nelamangala", 149, "10:28", 2, 2),
        RouteStop("YPR", "Yesvantpur Junction", 175, "10:58", 5, 4),
        RouteStop("SBC", "KSR Bengaluru City", 181, "11:20", 0, 6)
    )

    // Key railway & tourism nodes across India (normalized 0..1 map coords)
    val stations = listOf(
        StationNode("SVDK", "Srinagar / Katra", "Jammu & Kashmir", IndiaRegion.NORTH, 0.34f, 0.12f, ConnectivityType.RAIL_PLUS_ROAD, "Udhampur-Srinagar-Baramulla rail + highway to Gulmarg & Pahalgam", "Dal Lake, Gulmarg Gondola, Pahalgam valleys", DestinationEnvironment.MOUNTAIN),
        StationNode("LEH", "Leh & Ladakh", "Ladakh", IndiaRegion.NORTH, 0.44f, 0.10f, ConnectivityType.RAIL_PLUS_ROAD, "No direct rail; highway from Jammu/Manali or flight", "Pangong Lake, Nubra Valley, Khardung La", DestinationEnvironment.MOUNTAIN),
        StationNode("SML", "Shimla", "Himachal Pradesh", IndiaRegion.NORTH, 0.38f, 0.21f, ConnectivityType.HERITAGE_RAIL, "Kalka–Shimla UNESCO toy train (narrow gauge)", "The Ridge, Mall Road, Kufri pine peaks", DestinationEnvironment.MOUNTAIN),
        StationNode("HW", "Haridwar / Rishikesh", "Uttarakhand", IndiaRegion.NORTH, 0.43f, 0.26f, ConnectivityType.RAIL_PLUS_ROAD, "Direct rail to Rishikesh; road to Kedarnath/Badrinath", "Ganga Aarti, Laxman Jhula, Nainital lakes", DestinationEnvironment.PILGRIMAGE),
        StationNode("ASR", "Amritsar", "Punjab", IndiaRegion.NORTH, 0.28f, 0.21f, ConnectivityType.DIRECT_RAIL, "Major Northern Railway junction", "Golden Temple, Wagah Border, Jallianwala Bagh", DestinationEnvironment.PILGRIMAGE),
        StationNode("CDG", "Chandigarh", "Chandigarh", IndiaRegion.NORTH, 0.35f, 0.24f, ConnectivityType.DIRECT_RAIL, "Vande Bharat & Shatabdi hub", "Rock Garden, Sukhna Lake", DestinationEnvironment.CITY_BENGALURU),
        StationNode("NDLS", "New Delhi", "Delhi", IndiaRegion.NORTH, 0.38f, 0.31f, ConnectivityType.DIRECT_RAIL, "Heart of Indian Railways", "India Gate, Red Fort, Qutub Minar", DestinationEnvironment.CITY_BENGALURU),
        StationNode("AGC", "Agra Cantt", "Uttar Pradesh", IndiaRegion.NORTH, 0.42f, 0.35f, ConnectivityType.DIRECT_RAIL, "Gatimaan / Vande Bharat corridor", "Taj Mahal, Agra Fort, Fatehpur Sikri", DestinationEnvironment.PILGRIMAGE),
        StationNode("JP", "Jaipur", "Rajasthan", IndiaRegion.NORTH, 0.31f, 0.37f, ConnectivityType.DIRECT_RAIL, "Major NWR Junction", "Hawa Mahal, Amer Fort, Pink City", DestinationEnvironment.CITY_BENGALURU),
        StationNode("JSM", "Jaisalmer", "Rajasthan", IndiaRegion.NORTH, 0.19f, 0.38f, ConnectivityType.DIRECT_RAIL, "Desert terminus", "Sonar Quila, Sam Sand Dunes, camel rides", DestinationEnvironment.CITY_BENGALURU),
        StationNode("UDZ", "Udaipur", "Rajasthan", IndiaRegion.NORTH, 0.25f, 0.44f, ConnectivityType.DIRECT_RAIL, "Scenic Mewar rail link", "Lake Pichola, City Palace, Aravalli hills", DestinationEnvironment.CITY_BENGALURU),
        StationNode("ADI", "Ahmedabad", "Gujarat", IndiaRegion.WEST, 0.21f, 0.50f, ConnectivityType.DIRECT_RAIL, "Western Railway hub", "Sabarmati Ashram, Statue of Unity link", DestinationEnvironment.CITY_BENGALURU),
        StationNode("DWK", "Dwarka / Somnath", "Gujarat", IndiaRegion.WEST, 0.12f, 0.53f, ConnectivityType.DIRECT_RAIL, "Coastal Saurashtra rail line", "Dwarkadhish Temple, Somnath coast", DestinationEnvironment.PILGRIMAGE),
        StationNode("CSMT", "Mumbai CSMT", "Maharashtra", IndiaRegion.WEST, 0.25f, 0.62f, ConnectivityType.DIRECT_RAIL, "UNESCO heritage terminus", "Gateway of India, Marine Drive, Lonavala", DestinationEnvironment.CITY_BENGALURU),
        StationNode("PUNE", "Pune", "Maharashtra", IndiaRegion.WEST, 0.30f, 0.64f, ConnectivityType.DIRECT_RAIL, "Deccan Queen & Expressway link", "Shaniwar Wada, Mahabaleshwar, Ajanta link", DestinationEnvironment.CITY_BENGALURU),
        StationNode("MAO", "Madgaon / Goa", "Goa", IndiaRegion.WEST, 0.27f, 0.72f, ConnectivityType.DIRECT_RAIL, "Konkan Railway coastal gem", "Calangute, Baga, Panaji, Dudhsagar Falls", DestinationEnvironment.BEACH),
        StationNode("HAS", "Hassan Junction", "Karnataka", IndiaRegion.SOUTH, 0.35f, 0.80f, ConnectivityType.DIRECT_RAIL, "Vertical Slice Origin • South Western Railway", "Gateway to Sakleshpur, Belur & Shravanabelagola", DestinationEnvironment.MOUNTAIN, isVerticalSlice = true),
        StationNode("SBC", "KSR Bengaluru City", "Karnataka", IndiaRegion.SOUTH, 0.41f, 0.81f, ConnectivityType.DIRECT_RAIL, "Vertical Slice Destination • Metro linked", "Cubbon Park, Vidhana Soudha, Lalbagh, MG Road", DestinationEnvironment.CITY_BENGALURU, isVerticalSlice = true),
        StationNode("MYS", "Mysuru", "Karnataka", IndiaRegion.SOUTH, 0.37f, 0.84f, ConnectivityType.DIRECT_RAIL, "Shatabdi & Vande Bharat terminus", "Mysore Palace, Chamundi Hill, Coorg road link", DestinationEnvironment.CITY_BENGALURU),
        StationNode("GOK", "Gokarna Road", "Karnataka", IndiaRegion.SOUTH, 0.30f, 0.76f, ConnectivityType.RAIL_PLUS_ROAD, "Konkan Rail + 9 km coastal road", "Om Beach, Kudle Beach, Jog Falls excursion", DestinationEnvironment.BEACH),
        StationNode("ERS", "Kochi / Ernakulam", "Kerala", IndiaRegion.SOUTH, 0.34f, 0.90f, ConnectivityType.RAIL_PLUS_FERRY, "Direct rail + Water Metro & Alleppey ferries", "Fort Kochi, Alleppey Backwaters, Munnar road", DestinationEnvironment.WATERFALL),
        StationNode("TVC", "Thiruvananthapuram", "Kerala", IndiaRegion.SOUTH, 0.36f, 0.95f, ConnectivityType.DIRECT_RAIL, "Southern coastal terminus", "Kovalam Beach, Padmanabhaswamy Temple", DestinationEnvironment.BEACH),
        StationNode("CAPE", "Kanyakumari", "Tamil Nadu", IndiaRegion.SOUTH, 0.40f, 0.97f, ConnectivityType.DIRECT_RAIL, "Land's End — Kashmir to Kanyakumari finish", "Vivekananda Rock ferry, triveni sunrise", DestinationEnvironment.BEACH),
        StationNode("MAS", "Chennai Central", "Tamil Nadu", IndiaRegion.SOUTH, 0.49f, 0.80f, ConnectivityType.DIRECT_RAIL, "Southern Railway headquarters", "Marina Beach, Mylapore, Mahabalipuram", DestinationEnvironment.BEACH),
        StationNode("MDU", "Madurai / Rameswaram", "Tamil Nadu", IndiaRegion.SOUTH, 0.43f, 0.91f, ConnectivityType.DIRECT_RAIL, "Pamban sea bridge approach", "Meenakshi Temple, Pamban Bridge, Ooty link", DestinationEnvironment.PILGRIMAGE),
        StationNode("SC", "Hyderabad", "Telangana", IndiaRegion.SOUTH, 0.43f, 0.68f, ConnectivityType.DIRECT_RAIL, "Major South Central hub", "Charminar, Golconda Fort, Warangal", DestinationEnvironment.CITY_BENGALURU),
        StationNode("VSKP", "Visakhapatnam", "Andhra Pradesh", IndiaRegion.SOUTH, 0.58f, 0.68f, ConnectivityType.DIRECT_RAIL, "Vistadome to Araku Valley", "Araku Coffee Hills, RK Beach, Tirupati link", DestinationEnvironment.WATERFALL),
        StationNode("PURI", "Puri / Bhubaneswar", "Odisha", IndiaRegion.EAST, 0.65f, 0.58f, ConnectivityType.DIRECT_RAIL, "East Coast Railway terminus", "Jagannath Temple, Konark Sun Temple, Golden Beach", DestinationEnvironment.PILGRIMAGE),
        StationNode("HWH", "Howrah / Kolkata", "West Bengal", IndiaRegion.EAST, 0.69f, 0.50f, ConnectivityType.DIRECT_RAIL, "23-platform historic mega junction", "Howrah Bridge, Victoria Memorial, Sundarbans ferry", DestinationEnvironment.CITY_BENGALURU),
        StationNode("DJ", "Darjeeling", "West Bengal", IndiaRegion.EAST, 0.71f, 0.34f, ConnectivityType.HERITAGE_RAIL, "UNESCO Darjeeling Himalayan Railway (NJP link)", "Tiger Hill sunrise, tea gardens, Gangtok road", DestinationEnvironment.MOUNTAIN),
        StationNode("PNBE", "Patna / Nalanda", "Bihar", IndiaRegion.EAST, 0.60f, 0.39f, ConnectivityType.DIRECT_RAIL, "East Central corridor", "Nalanda University ruins, Mahabodhi Temple", DestinationEnvironment.PILGRIMAGE),
        StationNode("RNC", "Ranchi", "Jharkhand", IndiaRegion.EAST, 0.60f, 0.49f, ConnectivityType.DIRECT_RAIL, "Chota Nagpur plateau rail", "Hundru Falls, Dassam Falls, Patratu Valley", DestinationEnvironment.WATERFALL),
        StationNode("GHY", "Guwahati", "Assam", IndiaRegion.NORTHEAST, 0.80f, 0.35f, ConnectivityType.RAIL_PLUS_ROAD, "Gateway to Northeast India", "Kamakhya Temple, Kaziranga, Shillong & Cherrapunji road", DestinationEnvironment.WATERFALL),
        StationNode("SHL", "Shillong / Dawki", "Meghalaya", IndiaRegion.NORTHEAST, 0.79f, 0.40f, ConnectivityType.RAIL_PLUS_ROAD, "Nearest major rail: Guwahati (100 km scenic drive)", "Nohkalikai Falls, Living Root Bridges, Dawki River", DestinationEnvironment.WATERFALL),
        StationNode("TWG", "Tawang", "Arunachal Pradesh", IndiaRegion.NORTHEAST, 0.88f, 0.28f, ConnectivityType.RAIL_PLUS_ROAD, "Nearest rail: Naharlagun / Tezpur + mountain pass", "Tawang Monastery, Sela Pass snow peaks", DestinationEnvironment.MOUNTAIN),
        StationNode("AGTL", "Agartala / Imphal / Kohima", "Tripura", IndiaRegion.NORTHEAST, 0.84f, 0.45f, ConnectivityType.RAIL_PLUS_ROAD, "Broad-gauge Agartala; hills via highway", "Ujjayanta Palace, Loktak Lake, Dzukou Valley", DestinationEnvironment.MOUNTAIN)
    )

    val corridors = listOf(
        RailCorridor(
            id = "slice_has_sbc",
            name = "Hassan – Bengaluru Line (Vertical Slice)",
            stationCodes = listOf("HAS", "SBC"),
            distanceKm = 181,
            isHighlighted = true,
            isSimulatedData = false
        ),
        RailCorridor(
            id = "kashmir_kanyakumari",
            name = "Kashmir – Kanyakumari Spine",
            stationCodes = listOf("SVDK", "ASR", "CDG", "NDLS", "AGC", "SC", "SBC", "MDU", "CAPE"),
            distanceKm = 3787
        ),
        RailCorridor(
            id = "golden_west",
            name = "Western & Konkan Coastal Route",
            stationCodes = listOf("NDLS", "JP", "ADI", "CSMT", "PUNE", "MAO", "GOK", "ERS", "TVC", "CAPE"),
            distanceKm = 2850
        ),
        RailCorridor(
            id = "east_coastal",
            name = "East Coast & Heritage Corridor",
            stationCodes = listOf("HWH", "PURI", "VSKP", "MAS", "SBC", "MYS"),
            distanceKm = 1660
        ),
        RailCorridor(
            id = "northeast_link",
            name = "Grand Trunk to Northeast Corridor",
            stationCodes = listOf("NDLS", "PNBE", "HWH", "DJ", "GHY", "AGTL"),
            distanceKm = 2490
        ),
        RailCorridor(
            id = "nonrail_mountain",
            name = "Mountain & Road Connectors (Est.)",
            stationCodes = listOf("GHY", "SHL", "TWG"),
            distanceKm = 610,
            isSimulatedData = true
        ),
        RailCorridor(
            id = "ladakh_link",
            name = "Leh Highway Connector (Est.)",
            stationCodes = listOf("SVDK", "LEH"),
            distanceKm = 420,
            isSimulatedData = true
        )
    )

    val trains = listOf(
        TrainService(
            number = "16516",
            name = "Karwar – Yesvantpur Express",
            originCode = "HAS",
            destCode = "SBC",
            departureTime = "08:15",
            arrivalTime = "11:20",
            durationLabel = "3h 05m",
            distanceKm = 181,
            baseSleeperFare = 195,
            platform = 1,
            locomotive = "WAP-7 Electric (KJM Shed)",
            supportedClasses = listOf(CoachClass.GEN, CoachClass.SECOND_SITTING, CoachClass.SLEEPER, CoachClass.AC_3A, CoachClass.VISTADOME),
            routeNote = "Playable Vertical Slice • Scenic Western Ghats & Shravanabelagola",
            isVerticalSlice = true
        ),
        TrainService(
            number = "16575",
            name = "Gomteshwara Express",
            originCode = "HAS",
            destCode = "SBC",
            departureTime = "11:05",
            arrivalTime = "13:55",
            durationLabel = "2h 50m",
            distanceKm = 181,
            baseSleeperFare = 245,
            platform = 2,
            locomotive = "WDP-4D Diesel",
            supportedClasses = listOf(CoachClass.SECOND_SITTING, CoachClass.CC, CoachClass.VISTADOME),
            routeNote = "Famous Vistadome glass-roof tourist coach across Sakleshpur–Hassan",
            isVerticalSlice = true
        ),
        TrainService(
            number = "20607",
            name = "Vande Bharat Express",
            originCode = "SBC",
            destCode = "MAS",
            departureTime = "05:50",
            arrivalTime = "10:15",
            durationLabel = "4h 25m",
            distanceKm = 362,
            baseSleeperFare = 680,
            platform = 7,
            locomotive = "Trainset EMU (160 km/h capable)",
            supportedClasses = listOf(CoachClass.VANDE_BHARAT, CoachClass.EC, CoachClass.CC),
            routeNote = "Premium automatic doors, reclining seats & onboard hospitality"
        ),
        TrainService(
            number = "12951",
            name = "Mumbai Tejas Rajdhani",
            originCode = "CSMT",
            destCode = "NDLS",
            departureTime = "17:00",
            arrivalTime = "08:32",
            durationLabel = "15h 32m",
            distanceKm = 1386,
            baseSleeperFare = 1120,
            platform = 18,
            locomotive = "WAP-7 High Speed",
            supportedClasses = listOf(CoachClass.AC_3A, CoachClass.AC_2A, CoachClass.AC_1A),
            routeNote = "All-AC flagship express with curtains, bedding & full meal service"
        ),
        TrainService(
            number = "16317",
            name = "Himsagar Express",
            originCode = "CAPE",
            destCode = "SVDK",
            departureTime = "14:15",
            arrivalTime = "10:55",
            durationLabel = "70h 40m",
            distanceKm = 3787,
            baseSleeperFare = 1180,
            platform = 1,
            locomotive = "WAP-7 Multi-Zone",
            supportedClasses = listOf(CoachClass.GEN, CoachClass.SLEEPER, CoachClass.AC_3E, CoachClass.AC_3A, CoachClass.AC_2A),
            routeNote = "Epic South-to-North voyage linking Kanyakumari to Jammu & Kashmir"
        ),
        TrainService(
            number = "12079",
            name = "Jan Shatabdi Express",
            originCode = "SBC",
            destCode = "GOK",
            departureTime = "06:00",
            arrivalTime = "15:10",
            durationLabel = "9h 10m",
            distanceKm = 520,
            baseSleeperFare = 410,
            platform = 3,
            locomotive = "WAP-4 Electric",
            supportedClasses = listOf(CoachClass.SECOND_SITTING, CoachClass.CC, CoachClass.DOUBLE_DECKER),
            routeNote = "Scenic link from Karnataka plains to Konkan coastline"
        ),
        TrainService(
            number = "52541",
            name = "Darjeeling Himalayan Toy Train",
            originCode = "DJ",
            destCode = "HWH",
            departureTime = "09:15",
            arrivalTime = "16:20",
            durationLabel = "7h 05m",
            distanceKm = 88,
            baseSleeperFare = 560,
            platform = 1,
            locomotive = "B-Class Steam / NDM-6",
            supportedClasses = listOf(CoachClass.CC, CoachClass.VISTADOME),
            routeNote = "UNESCO World Heritage mountain zig-zag & Batasia Loop"
        )
    )

    // Complete 28 States + 8 Union Territories Coverage
    val allStatesAndUTs = listOf(
        // States (28)
        StateDestinationInfo("Andhra Pradesh", false, IndiaRegion.SOUTH, "Visakhapatnam, Araku Valley, Tirupati, Vijayawada", "VSKP", ConnectivityType.DIRECT_RAIL, "Vistadome rail climbs Araku Eastern Ghats", DestinationEnvironment.WATERFALL),
        StateDestinationInfo("Arunachal Pradesh", false, IndiaRegion.NORTHEAST, "Tawang, Sela Pass, Ziro Valley", "GHY", ConnectivityType.RAIL_PLUS_ROAD, "Broad-gauge to Naharlagun + mountain highway", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("Assam", false, IndiaRegion.NORTHEAST, "Guwahati, Kaziranga, Majuli Island", "GHY", ConnectivityType.RAIL_PLUS_FERRY, "Direct rail to Guwahati + Brahmaputra ferry", DestinationEnvironment.WATERFALL),
        StateDestinationInfo("Bihar", false, IndiaRegion.EAST, "Patna, Nalanda, Bodh Gaya", "PNBE", ConnectivityType.DIRECT_RAIL, "Direct East Central Railway express lines", DestinationEnvironment.PILGRIMAGE),
        StateDestinationInfo("Chhattisgarh", false, IndiaRegion.EAST, "Raipur, Chitrakote Falls, Bastar", "PNBE", ConnectivityType.RAIL_PLUS_ROAD, "Rail to Jagdalpur + forest highway", DestinationEnvironment.WATERFALL),
        StateDestinationInfo("Goa", false, IndiaRegion.WEST, "Panaji, Calangute, Baga, Dudhsagar", "MAO", ConnectivityType.DIRECT_RAIL, "Konkan Railway coastal route", DestinationEnvironment.BEACH),
        StateDestinationInfo("Gujarat", false, IndiaRegion.WEST, "Ahmedabad, Statue of Unity, Somnath, Dwarka", "ADI", ConnectivityType.DIRECT_RAIL, "Western Railway & Kevadia Janshatabdi", DestinationEnvironment.PILGRIMAGE),
        StateDestinationInfo("Haryana", false, IndiaRegion.NORTH, "Kurukshetra, Gurugram, Sultanpur", "NDLS", ConnectivityType.DIRECT_RAIL, "Dense NCR suburban & express rail", DestinationEnvironment.CITY_BENGALURU),
        StateDestinationInfo("Himachal Pradesh", false, IndiaRegion.NORTH, "Shimla, Manali, Dharamshala", "SML", ConnectivityType.HERITAGE_RAIL, "Kalka–Shimla Toy Train; road to Manali", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("Jharkhand", false, IndiaRegion.EAST, "Ranchi, Hundru Falls, Netarhat", "RNC", ConnectivityType.DIRECT_RAIL, "Hatia–Ranchi scenic plateau rail", DestinationEnvironment.WATERFALL),
        StateDestinationInfo("Karnataka", false, IndiaRegion.SOUTH, "Hassan, Bengaluru, Mysuru, Hampi, Coorg, Gokarna, Murudeshwar", "HAS", ConnectivityType.DIRECT_RAIL, "Playable vertical slice • Hassan → Bengaluru", DestinationEnvironment.CITY_BENGALURU),
        StateDestinationInfo("Kerala", false, IndiaRegion.SOUTH, "Munnar, Alleppey, Wayanad, Kochi, Thiruvananthapuram", "ERS", ConnectivityType.RAIL_PLUS_FERRY, "Direct rail + backwater boat & tea hill roads", DestinationEnvironment.BEACH),
        StateDestinationInfo("Madhya Pradesh", false, IndiaRegion.WEST, "Bhopal, Khajuraho, Ujjain, Pachmarhi", "AGC", ConnectivityType.DIRECT_RAIL, "Vande Bharat & Central spine", DestinationEnvironment.PILGRIMAGE),
        StateDestinationInfo("Maharashtra", false, IndiaRegion.WEST, "Mumbai, Pune, Lonavala, Mahabaleshwar, Ajanta & Ellora", "CSMT", ConnectivityType.DIRECT_RAIL, "Deccan & Konkan railway network", DestinationEnvironment.CITY_BENGALURU),
        StateDestinationInfo("Manipur", false, IndiaRegion.NORTHEAST, "Imphal, Loktak Lake, Kangla Fort", "AGTL", ConnectivityType.RAIL_PLUS_ROAD, "Highway from Dimapur/Jiribam railhead", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("Meghalaya", false, IndiaRegion.NORTHEAST, "Shillong, Cherrapunji, Dawki", "SHL", ConnectivityType.RAIL_PLUS_ROAD, "100 km scenic drive from Guwahati station", DestinationEnvironment.WATERFALL),
        StateDestinationInfo("Mizoram", false, IndiaRegion.NORTHEAST, "Aizawl, Reiek Peak, Vantawng Falls", "AGTL", ConnectivityType.RAIL_PLUS_ROAD, "Bairabi railhead + winding ridge road", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("Nagaland", false, IndiaRegion.NORTHEAST, "Kohima, Dzukou Valley, Hornbill Festival", "GHY", ConnectivityType.RAIL_PLUS_ROAD, "Dimapur station + 74 km hill drive", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("Odisha", false, IndiaRegion.EAST, "Puri, Konark, Bhubaneswar, Chilika", "PURI", ConnectivityType.DIRECT_RAIL, "East Coast Railway direct heritage route", DestinationEnvironment.PILGRIMAGE),
        StateDestinationInfo("Punjab", false, IndiaRegion.NORTH, "Amritsar, Golden Temple, Ludhiana", "ASR", ConnectivityType.DIRECT_RAIL, "High-frequency Shatabdi & Vande Bharat", DestinationEnvironment.PILGRIMAGE),
        StateDestinationInfo("Rajasthan", false, IndiaRegion.NORTH, "Jaipur, Jaisalmer, Udaipur, Jodhpur, Bikaner, Mount Abu", "JP", ConnectivityType.DIRECT_RAIL, "Royal desert & lake railway network", DestinationEnvironment.CITY_BENGALURU),
        StateDestinationInfo("Sikkim", false, IndiaRegion.EAST, "Gangtok, Tsomgo Lake, Nathu La", "DJ", ConnectivityType.RAIL_PLUS_ROPEWAY, "New Jalpaiguri rail + highway + Gangtok ropeway", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("Tamil Nadu", false, IndiaRegion.SOUTH, "Chennai, Ooty, Kodaikanal, Madurai, Rameswaram, Kanyakumari", "CAPE", ConnectivityType.HERITAGE_RAIL, "Nilgiri Mountain Rail & Pamban Sea Bridge", DestinationEnvironment.PILGRIMAGE),
        StateDestinationInfo("Telangana", false, IndiaRegion.SOUTH, "Hyderabad, Warangal, Nagarjuna Sagar", "SC", ConnectivityType.DIRECT_RAIL, "Secunderabad & Hyderabad metro rail hub", DestinationEnvironment.CITY_BENGALURU),
        StateDestinationInfo("Tripura", false, IndiaRegion.NORTHEAST, "Agartala, Unakoti, Neermahal", "AGTL", ConnectivityType.DIRECT_RAIL, "Broad-gauge rail terminates at Agartala", DestinationEnvironment.CITY_BENGALURU),
        StateDestinationInfo("Uttar Pradesh", false, IndiaRegion.NORTH, "Agra, Varanasi, Ayodhya, Lucknow", "AGC", ConnectivityType.DIRECT_RAIL, "Major junctions & Gatimaan Express", DestinationEnvironment.PILGRIMAGE),
        StateDestinationInfo("Uttarakhand", false, IndiaRegion.NORTH, "Rishikesh, Haridwar, Dehradun, Nainital, Kedarnath, Badrinath", "HW", ConnectivityType.RAIL_PLUS_ROPEWAY, "Rail to Rishikesh/Kathgodam + road & trek/heli", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("West Bengal", false, IndiaRegion.EAST, "Kolkata, Howrah, Darjeeling, Sundarbans", "HWH", ConnectivityType.HERITAGE_RAIL, "Howrah mega hub & UNESCO Darjeeling toy train", DestinationEnvironment.MOUNTAIN),
        // Union Territories (8)
        StateDestinationInfo("Andaman & Nicobar Islands", true, IndiaRegion.EAST, "Radhanagar Beach, Cellular Jail, Havelock", "MAS", ConnectivityType.RAIL_PLUS_FERRY, "No rail; ship/flight from Chennai or Kolkata", DestinationEnvironment.BEACH),
        StateDestinationInfo("Chandigarh", true, IndiaRegion.NORTH, "Rock Garden, Sukhna Lake, Capitol Complex", "CDG", ConnectivityType.DIRECT_RAIL, "Shatabdi & Vande Bharat hub", DestinationEnvironment.CITY_BENGALURU),
        StateDestinationInfo("Dadra & Nagar Haveli & Daman & Diu", true, IndiaRegion.WEST, "Daman Fort, Jampore Beach, Diu Coast", "ADI", ConnectivityType.RAIL_PLUS_ROAD, "Nearest rail: Vapi (12 km) / Veraval", DestinationEnvironment.BEACH),
        StateDestinationInfo("Delhi (NCT)", true, IndiaRegion.NORTH, "India Gate, Red Fort, Humayun's Tomb", "NDLS", ConnectivityType.DIRECT_RAIL, "National rail & metro hub", DestinationEnvironment.CITY_BENGALURU),
        StateDestinationInfo("Jammu & Kashmir", true, IndiaRegion.NORTH, "Srinagar, Gulmarg, Pahalgam, Jammu", "SVDK", ConnectivityType.RAIL_PLUS_ROAD, "USBRL line + Gulmarg Gondola ropeway", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("Ladakh", true, IndiaRegion.NORTH, "Leh, Pangong Tso, Nubra Valley", "LEH", ConnectivityType.RAIL_PLUS_ROAD, "High-altitude road access from Jammu/Manali", DestinationEnvironment.MOUNTAIN),
        StateDestinationInfo("Lakshadweep", true, IndiaRegion.SOUTH, "Agatti, Bangaram Lagoon, Kavaratti", "ERS", ConnectivityType.RAIL_PLUS_FERRY, "No rail; ferry/flight from Kochi", DestinationEnvironment.BEACH),
        StateDestinationInfo("Puducherry", true, IndiaRegion.SOUTH, "Promenade Beach, French Quarter, Auroville", "MAS", ConnectivityType.DIRECT_RAIL, "Direct branch line from Villupuram/Chennai", DestinationEnvironment.BEACH)
    )

    val initialAchievements = listOf(
        Achievement("ach_first_board", "All Aboard Bharat", "Board a train at Hassan Junction Platform 1.", 500, 0f, false),
        Achievement("ach_has_sbc", "Malnad to Metro", "Complete the Hassan → KSR Bengaluru vertical slice.", 1200, 0f, false),
        Achievement("ach_chai", "Chai Garam Connoisseur", "Order hot Masala Chai or Filter Coffee onboard or at a station.", 200, 0f, false),
        Achievement("ach_sleep", "Upper Berth Dreamer", "Sleep on a Sleeper or AC berth while the train is moving.", 300, 0f, false),
        Achievement("ach_photo", "Postcard Collector", "Capture 3 photographs at Indian tourist destinations.", 450, 0f, false),
        Achievement("ach_booking", "Master Trip Planner", "Book a simulated ticket and receive a confirmed PNR.", 350, 0f, false),
        Achievement("ach_vande", "Vande Bharat Pioneer", "Experience a Vande Bharat Express coach configuration.", 600, 0f, false),
        Achievement("ach_vistadome", "Glass Roof Explorer", "Switch to the Vistadome panoramic coach view.", 600, 0f, false),
        Achievement("ach_coastal", "Konkan & Coastal Soul", "Explore a beach destination environment (Gokarna / Goa).", 500, 0f, false),
        Achievement("ach_kashmir_kanya", "Kashmir to Kanyakumari", "Plan or traverse the 3,787 km North-to-South rail spine.", 2500, 0.15f, false),
        Achievement("ach_regions", "Unity in Diversity", "Visit destinations across all 5 Indian regions.", 2000, 0.2f, false)
    )

    val initialOfflinePacks = listOf(
        OfflinePack("pack_karnataka", "Karnataka Vertical Slice", "State Pack", 420, "Hassan Jn, Shravanabelagola, Bengaluru, Sakleshpur terrain & stations", isDownloaded = true, progress = 1f),
        OfflinePack("pack_sleeper_train", "Indian Coaches Pack (SL/3A/1A/VB/VD)", "Train Assets", 680, "High-detail coach interiors, berths, fans, lighting & audio", isDownloaded = true, progress = 1f),
        OfflinePack("pack_konkan", "Konkan Coast & Goa", "Region Pack", 940, "Madgaon, Gokarna, Dudhsagar Falls, coastal viaducts & beach shader", isDownloaded = false),
        OfflinePack("pack_kerala", "Kerala Backwaters & Munnar", "State Pack", 810, "Alleppey canals, Kochi harbour, Munnar tea estates", isDownloaded = false),
        OfflinePack("pack_himalayas", "Kashmir, Himachal & Uttarakhand", "Region Pack", 1850, "Srinagar, Kalka-Shimla Toy Train, Rishikesh valley, snow peaks", isDownloaded = false),
        OfflinePack("pack_rajasthan", "Royal Rajasthan Desert", "State Pack", 760, "Jaipur, Jodhpur, Udaipur lakes, Jaisalmer dunes", isDownloaded = false),
        OfflinePack("pack_northeast", "Northeast Seven Sisters", "Region Pack", 1420, "Guwahati, Shillong, Cherrapunji waterfalls, Tawang pass", isDownloaded = false),
        OfflinePack("pack_golden_east", "Bengal, Odisha & Darjeeling", "Region Pack", 1120, "Howrah, Puri temple, Konark, Darjeeling Himalayan loop", isDownloaded = false)
    )

    val developmentRoadmap = listOf(
        RoadmapItem("Phase 1", "Landscape UI, Player Profile, Needs & All-India Map (28 States + 8 UTs)", "Implemented"),
        RoadmapItem("Phase 2", "Hassan Junction Station & Simulated IRCTC-Style Ticket Booking + PNR", "Implemented"),
        RoadmapItem("Phase 3", "Explorable Coach (SL/3A/1A/VB/Vistadome), Berths, Pantry, NPCs", "Implemented"),
        RoadmapItem("Phase 4", "Live Hassan → Bengaluru Journey, Weather, Day/Night, Audio Engine", "Implemented"),
        RoadmapItem("Phase 5", "5 Destination Environments (City, Beach, Waterfall, Mountain, Temple)", "Implemented"),
        RoadmapItem("Phase 6", "Expanded Train Classes, 36 States/UTs Directory & Achievements", "Implemented"),
        RoadmapItem("Phase 7", "Simulated Offline Map Downloads & Local Persistence (SharedPrefs)", "Simulated"),
        RoadmapItem("Phase 7b", "Google Play Games Sign-In, Cloud Save & Billing", "Planned (UE5/Unity)"),
        RoadmapItem("Phase 8", "Full 3D PBR Open-World Streaming & GIS Track Splines", "Planned (UE5/Unity)")
    )
}
