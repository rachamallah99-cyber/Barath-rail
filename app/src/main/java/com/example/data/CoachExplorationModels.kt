package com.example.data

enum class CameraMode(val index: Int, val label: String, val shortLabel: String) {
    FIRST_PERSON(1, "First-Person View", "1P Eye"),
    THIRD_PERSON(2, "Third-Person View", "3P Body"),
    SHOULDER(3, "Shoulder View", "Shoulder"),
    FREE_LOOK(4, "Free Look", "Free Look"),
    WINDOW_VIEW(5, "Window View", "Window"),
    BERTH_VIEW(6, "Berth View", "Berth"),
    DOOR_VIEW(7, "Door View", "Door"),
    CINEMATIC(8, "Cinematic View", "Cinema"),
    STATION_VIEW(9, "Station View", "Station"),
    FREE_ROAM(10, "Free Roam Camera", "Roam")
}

enum class PlayerPosture(val label: String) {
    STANDING("Standing"),
    WALKING("Walking"),
    SLOW_WALK("Slow Walk"),
    RUNNING("Running"),
    CROUCHING("Bending"),
    SITTING("Seated"),
    SLEEPING("Sleeping"),
    DOOR_HOLDING("Door Hold")
}

enum class CoachObjectType(val label: String) {
    DOOR("Entrance Door"),
    WASHROOM("Toilet & Washbasin"),
    LOWER_BERTH("Lower Berth"),
    UPPER_BERTH("Middle / Upper Berth"),
    WINDOW_SEAT("Side Lower Window"),
    LUGGAGE_RACK("Luggage Rack"),
    FAN_LIGHT("Fan & Cabin Light"),
    WATER_PANTRY("Water & Pantry"),
    GANGWAY("Coach Gangway")
}

data class CoachInteractiveObject(
    val id: String,
    val type: CoachObjectType,
    val label: String,
    val xPos: Float, // 0..1 along coach length
    val berthHeightLevel: Int = 0 // 0=lower, 1=middle, 2=upper
)

data class CoachConsistUnit(
    val code: String,
    val coachClass: CoachClass,
    val label: String,
    val hasObservationDeck: Boolean = false,
    val isPantry: Boolean = false
)

enum class NpcActivity(val label: String) {
    READING("Reading newspaper"),
    PHONE("Using phone"),
    TEA("Drinking chai"),
    TALKING("Chatting"),
    SLEEPING("Sleeping on berth"),
    WINDOW("Watching scenery"),
    WALKING("Walking aisle"),
    EATING("Eating tiffin")
}

data class CoachNpc(
    val id: String,
    val name: String,
    val roleLabel: String, // e.g., Family, Student, Senior, Business
    val xPos: Float,
    val berthLevel: Int, // 0=floor/lower, 1=middle, 2=upper
    val shirtColorHex: Long,
    val activity: NpcActivity,
    val isWalking: Boolean = false,
    val walkDir: Float = 1f
)

data class GameplayTestStep(
    val number: Int,
    val label: String,
    val done: Boolean = false
)

data class CoachExplorationState(
    val activeCoachIndex: Int = 0, // index into defaultConsist
    val playerX: Float = 0.09f, // 0.05..0.95 inside coach
    val facingRight: Boolean = true,
    val posture: PlayerPosture = PlayerPosture.STANDING,
    val cameraMode: CameraMode = CameraMode.FIRST_PERSON,
    val lookYaw: Float = 0f, // -1..1 swipe look offset
    val lookPitch: Float = 0f, // -1..1 vertical tilt
    val cameraZoom: Float = 1.0f, // 0.75..1.9 pinch zoom
    val cameraSensitivity: Float = 1.0f,
    val invertCameraLook: Boolean = false,
    val movementSpeedMode: Int = 1, // 0=Slow, 1=Walk, 2=Run
    val isBending: Boolean = false,
    val doorOpen: Boolean = false,
    val windowShutterOpen: Boolean = true,
    val curtainClosed: Boolean = false,
    val fanOn: Boolean = true,
    val lightOn: Boolean = true,
    val luggageStored: Boolean = false,
    val sleepDurationSec: Int = 0,
    val activeBerthLevel: Int = 0, // 0=Lower, 1=Middle, 2=Upper
    val vibrationOffsetY: Float = 0f,
    val curveSwayX: Float = 0f,
    val npcs: List<CoachNpc> = emptyList(),
    val completedTestStepIds: Set<Int> = emptySet()
)

object CoachExplorationRepository {

    val defaultConsist = listOf(
        CoachConsistUnit("S1", CoachClass.SLEEPER, "Sleeper S1"),
        CoachConsistUnit("S2", CoachClass.SLEEPER, "Sleeper S2"),
        CoachConsistUnit("B2", CoachClass.AC_3A, "AC 3-Tier B2"),
        CoachConsistUnit("PC", CoachClass.SECOND_SITTING, "Pantry Car", isPantry = true),
        CoachConsistUnit("EV1", CoachClass.VISTADOME, "Vistadome EV1", hasObservationDeck = true)
    )

    val coachObjects = listOf(
        CoachInteractiveObject("obj_door", CoachObjectType.DOOR, "Entrance Door & Handrail", 0.07f),
        CoachInteractiveObject("obj_wc", CoachObjectType.WASHROOM, "Toilet & Washbasin", 0.15f),
        CoachInteractiveObject("obj_lb", CoachObjectType.LOWER_BERTH, "Lower Berth (Seat 31)", 0.29f, 0),
        CoachInteractiveObject("obj_ub", CoachObjectType.UPPER_BERTH, "Middle / Upper Berth", 0.41f, 2),
        CoachInteractiveObject("obj_ws", CoachObjectType.WINDOW_SEAT, "Side Lower Window", 0.53f, 0),
        CoachInteractiveObject("obj_lug", CoachObjectType.LUGGAGE_RACK, "Luggage Rack", 0.62f),
        CoachInteractiveObject("obj_fan", CoachObjectType.FAN_LIGHT, "Fan & Cabin Light", 0.71f),
        CoachInteractiveObject("obj_pantry", CoachObjectType.WATER_PANTRY, "Water & Pantry Table", 0.81f),
        CoachInteractiveObject("obj_gangway", CoachObjectType.GANGWAY, "Gangway to Next Coach", 0.93f)
    )

    val baseNpcs = listOf(
        CoachNpc("n1", "Ramesh Iyer", "Senior Citizen", 0.24f, 0, 0xFF8D99AE, NpcActivity.READING),
        CoachNpc("n2", "Priya & Kid", "Family", 0.35f, 0, 0xFFE76F51, NpcActivity.EATING),
        CoachNpc("n3", "Karan Verma", "Student", 0.42f, 2, 0xFF3A86FF, NpcActivity.SLEEPING),
        CoachNpc("n4", "Ananya Rao", "Solo Traveller", 0.56f, 0, 0xFF2A9D8F, NpcActivity.WINDOW),
        CoachNpc("n5", "Vikram Nair", "Business", 0.69f, 0, 0xFF457B9D, NpcActivity.PHONE),
        CoachNpc("n6", "Meera & Friends", "Group", 0.76f, 1, 0xFFF4A261, NpcActivity.TEA),
        CoachNpc("n7", "Suresh (TTE)", "Railway Staff", 0.48f, 0, 0xFF1D3557, NpcActivity.WALKING, isWalking = true, walkDir = 1f)
    )

    fun buildChecklist(completed: Set<Int>): List<GameplayTestStep> = listOf(
        1 to "Start on railway station platform",
        2 to "Walk towards selected train",
        3 to "Enter through coach entrance",
        4 to "Walk through the entire coach",
        5 to "See other passengers onboard",
        6 to "Approach a lower berth",
        7 to "Select SIT on berth",
        8 to "Sit naturally at eye level",
        9 to "Change the camera angle",
        10 to "Look outside the window",
        11 to "Stand up from berth",
        12 to "Walk towards coach door",
        13 to "Observe passing scenery safely",
        14 to "Return to seat",
        15 to "Select SLEEP on berth",
        16 to "Lie down on berth",
        17 to "Train arrives at destination",
        18 to "Wake up from sleep",
        19 to "Stand up after waking",
        20 to "Walk out of the train"
    ).map { (num, label) -> GameplayTestStep(num, label, num in completed) }
}
