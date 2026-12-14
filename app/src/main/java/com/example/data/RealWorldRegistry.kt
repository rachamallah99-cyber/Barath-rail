package com.example.data

enum class VerificationStatus(val label: String) {
    VERIFIED_DATA("1. Verified Real-World Data"),
    REFERENCES_COLLECTED("2. References Collected"),
    MODEL_IN_DEV("3. 3D Model In Development"),
    MODEL_COMPLETED("4. 3D Model Completed"),
    GAMEPLAY_TESTED("5. Gameplay Tested"),
    PENDING_VERIFICATION("6. Pending Verification")
}

enum class CoachFamily(val label: String) {
    ICF("ICF Conventional"),
    LHB("LHB Stainless-Steel"),
    VANDE_BHARAT("Vande Bharat EMU"),
    HERITAGE("Heritage Narrow-Gauge")
}

data class RealCoachSpec(
    val id: String,
    val family: CoachFamily,
    val code: String,
    val name: String,
    val lengthMm: Int,
    val widthMm: Int,
    val maxSpeedKmh: Int,
    val bogieType: String,
    val berthOrSeatCount: String,
    val liveryNote: String,
    val sourceRef: String,
    val lastVerifiedDate: String,
    val status: VerificationStatus
)

data class AssetAttributionRecord(
    val assetId: String,
    val subject: String,
    val sourceName: String,
    val licenceType: String,
    val commercialAllowed: Boolean,
    val dateAccessed: String,
    val status: VerificationStatus
)

object RealWorldRegistry {

    val coachSpecs = listOf(
        RealCoachSpec("LHB-LWSCN", CoachFamily.LHB, "SL", "LHB Sleeper Class (LWSCN)", 23540, 3240, 130, "FIAT Bogie (Air/Coil)", "80 Berths (10 Bays)", "FIAT-era red/grey or SWR blue/silver", "RDSO / MCF Technical Specs", "2026-12-14", VerificationStatus.GAMEPLAY_TESTED),
        RealCoachSpec("LHB-LWACCN", CoachFamily.LHB, "3A", "LHB AC 3-Tier (LWACCN)", 23540, 3240, 130, "FIAT Bogie (Secondary Air)", "72 Berths (9 Bays)", "Red & Silver LHB / Humsafar variants", "ICF / RCF / RDSO", "2026-12-14", VerificationStatus.VERIFIED_DATA),
        RealCoachSpec("LHB-LWACCW", CoachFamily.LHB, "2A", "LHB AC 2-Tier (LWACCW)", 23540, 3240, 130, "FIAT Bogie", "52 Berths + Curtains", "Red & Silver LHB", "RCF Technical Sheet", "2026-12-14", VerificationStatus.VERIFIED_DATA),
        RealCoachSpec("LHB-LWFAC", CoachFamily.LHB, "1A", "LHB First AC (LWFAC)", 23540, 3240, 130, "FIAT Bogie", "24 Berths (Cabins/Coupes)", "Red & Silver LHB", "RCF Technical Sheet", "2026-12-14", VerificationStatus.VERIFIED_DATA),
        RealCoachSpec("ICF-GS", CoachFamily.ICF, "GN", "ICF General Second (GS)", 21337, 3245, 110, "ICF All-Coil Schlieren", "90 Bench Seats", "Utkrisht Beige-Maroon / Legacy Blue", "ICF Legacy Specification", "2026-12-14", VerificationStatus.VERIFIED_DATA),
        RealCoachSpec("LHB-LWCBAC", CoachFamily.LHB, "3E", "LHB AC 3 Economy (LWCBAC)", 23540, 3240, 130, "FIAT Bogie", "83 Berths (Individual AC vents)", "Red & Silver LHB", "RCF Kapurthala Spec", "2026-12-14", VerificationStatus.VERIFIED_DATA),
        RealCoachSpec("VB-EMU", CoachFamily.VANDE_BHARAT, "VB", "Vande Bharat Chair / Exec", 23540, 3240, 160, "Air-Suspension EMU", "78 CC / 52 EC Rotating", "White-Blue / Saffron-Grey Aero", "ICF Chennai EMU Data", "2026-12-14", VerificationStatus.REFERENCES_COLLECTED),
        RealCoachSpec("LHB-VISTADOME", CoachFamily.LHB, "EV", "LHB Vistadome Tourist Coach", 23540, 3240, 130, "FIAT Bogie", "44 Rotating Seats + Glass Roof", "Blue-Silver Panoramic", "ICF / SWR Vistadome Spec", "2026-12-14", VerificationStatus.REFERENCES_COLLECTED),
        RealCoachSpec("DHR-NG", CoachFamily.HERITAGE, "NG", "Darjeeling Himalayan Heritage", 7315, 1980, 25, "Narrow-Gauge (610mm)", "18-24 First/Second Seats", "Heritage Blue-Cream", "UNESCO DHR / NFR", "2026-12-14", VerificationStatus.PENDING_VERIFICATION)
    )

    val attributions = listOf(
        AssetAttributionRecord("ART-001", "Hero Viaduct Art (Original Generated)", "Original Build-Time Generated Asset", "Project Original", true, "2026-12-14", VerificationStatus.GAMEPLAY_TESTED),
        AssetAttributionRecord("ART-002", "Hassan Jn Platform Art (Original Generated)", "Original Build-Time Generated Asset", "Project Original", true, "2026-12-14", VerificationStatus.GAMEPLAY_TESTED),
        AssetAttributionRecord("ART-003", "Sleeper Coach Bay Art (Original Generated)", "Original Build-Time Generated Asset", "Project Original", true, "2026-12-14", VerificationStatus.GAMEPLAY_TESTED),
        AssetAttributionRecord("GEO-001", "Station Codes & Route Distances (HAS–SBC)", "Indian Railways / SWR Public Timetables", "Factual Reference", true, "2026-12-14", VerificationStatus.VERIFIED_DATA),
        AssetAttributionRecord("GEO-002", "Mysuru Landmark Coordinates & Roads", "OpenStreetMap / State Tourism References", "ODbL / Attribution Required", true, "2026-12-14", VerificationStatus.GAMEPLAY_TESTED),
        AssetAttributionRecord("GEO-003", "All-India UNESCO & ASI Monument List", "UNESCO WHC / ASI / Incredible India", "Public Factual Reference", true, "2026-12-14", VerificationStatus.VERIFIED_DATA)
    )
}
