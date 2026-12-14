package com.example.state

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RailAudioEngine
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

data class GameUiState(
    val currentScreen: GameScreen = GameScreen.MAIN_MENU,
    val previousScreen: GameScreen = GameScreen.MAIN_MENU,
    val playerName: String = "Aarav Deshmukh",
    val playerId: String = "BRO-KA-2026-4108",
    val needs: PlayerNeeds = PlayerNeeds(budgetRupees = 1500),
    // Economy: Two distinct virtual currencies (100 Coins = ₹100 Bharat Cash)
    val bharatCoins: Int = 250,
    val bharatCash: Int = 1500, // synced to needs.budgetRupees for HUD compatibility
    val totalCoinsEarned: Int = 250,
    val totalCoinsConverted: Int = 0,
    val xp: Int = 120,
    val transactions: List<WalletTransaction> = emptyList(),
    val missions: List<MissionItem> = EconomyRepository.initialMissions,
    val claimedRewardIds: Set<String> = emptySet(),
    val coachClassesRidden: Set<CoachClass> = setOf(CoachClass.SLEEPER),
    val currentJourneyRunId: String = "JRN-${System.currentTimeMillis()}",
    val tunnelRewardedForRun: Boolean = false,
    val journey: JourneyState = JourneyState(),
    val selectedStationCode: String = "HAS",
    val activeDestinationEnv: DestinationEnvironment = DestinationEnvironment.CITY_BENGALURU,
    val activeDestinationName: String = "Bengaluru Heritage District",
    val avatarX: Float = 0.24f,
    val avatarFacingRight: Boolean = true,
    val bookings: List<TicketBooking> = emptyList(),
    val achievements: List<Achievement> = IndiaRailRepository.initialAchievements,
    val offlinePacks: List<OfflinePack> = IndiaRailRepository.initialOfflinePacks,
    val photos: List<PhotoCapture> = emptyList(),
    val visitedEnvs: Set<DestinationEnvironment> = emptySet(),
    val journeysCompleted: Int = 0,
    val totalKmTravelled: Int = 0,
    val toastMessage: String? = null,
    val masterAudioEnabled: Boolean = true,
    val hornAudioEnabled: Boolean = true,
    val ambienceAudioEnabled: Boolean = true,
    val graphicsQuality: String = "High (60 FPS)",
    val defaultCamera: TrainViewMode = TrainViewMode.WINDOW,
    val hasActiveJourney: Boolean = false,
    val coachExploration: CoachExplorationState = CoachExplorationState(npcs = CoachExplorationRepository.baseNpcs),
    val cityExploration: CityExplorationState = CityExplorationState()
) {
    val playerLevel: Int get() = EconomyRepository.calculateLevelFromXp(xp)
    val levelTitle: String get() = EconomyRepository.levelTitle(playerLevel)
    val levelProgress: Float get() = EconomyRepository.xpProgressWithinLevel(xp)
    val xpToNextLevel: Int get() = EconomyRepository.xpForNextLevel(xp)
    val claimableMissionsCount: Int get() = missions.count { it.isComplete && !it.isClaimed }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("bharat_rail_odyssey_prefs", Context.MODE_PRIVATE)
    val audio = RailAudioEngine()

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null
    private var toastJob: Job? = null
    private var downloadJobs: MutableMap<String, Job> = mutableMapOf()
    private var txCounter = 1

    init {
        startSimulationLoop()
    }

    private fun loadInitialState(): GameUiState {
        val savedCoins = prefs.getInt("bharat_coins", 250)
        val savedCash = prefs.getInt("bharat_cash", 1500)
        val savedCoinsEarned = prefs.getInt("coins_earned_total", 250)
        val savedCoinsConverted = prefs.getInt("coins_converted_total", 0)
        val savedXp = prefs.getInt("player_xp", 120)
        val savedKm = prefs.getInt("total_km", 0)
        val savedJourneys = prefs.getInt("journeys_completed", 0)
        val savedUnlocked = prefs.getStringSet("unlocked_achievements", emptySet()) ?: emptySet()
        val savedDownloaded = prefs.getStringSet("downloaded_packs", setOf("pack_karnataka", "pack_sleeper_train"))
            ?: setOf("pack_karnataka", "pack_sleeper_train")
        val savedAudio = prefs.getBoolean("master_audio", true)
        audio.masterEnabled = savedAudio

        val defaultBooking = TicketBooking(
            pnr = "4518290341",
            trainNumber = "16516",
            trainName = "Karwar – Yesvantpur Express",
            originCode = "HAS",
            originName = "Hassan Junction",
            destCode = "SBC",
            destName = "KSR Bengaluru City",
            travelDate = "14 Dec 2026",
            passengers = 1,
            coachClass = CoachClass.SLEEPER,
            berthPref = BerthPreference.SIDE_LOWER,
            coachNumber = "S4",
            seatNumbers = "31 (SL)",
            farePaid = 100,
            platform = 1,
            departureTime = "08:15",
            arrivalTime = "11:20",
            isTatkal = false,
            status = TicketStatus.CONFIRMED
        )

        val starterTx = listOf(
            WalletTransaction(
                id = "TX-WELCOME-001",
                title = "Starter Explorer Grant (Virtual)",
                type = TransactionType.EARN_COINS,
                coinsDelta = 250,
                cashDelta = 1500,
                timestampLabel = "Account Created"
            )
        )

        return GameUiState(
            needs = PlayerNeeds(budgetRupees = savedCash),
            bharatCoins = savedCoins,
            bharatCash = savedCash,
            totalCoinsEarned = savedCoinsEarned,
            totalCoinsConverted = savedCoinsConverted,
            xp = savedXp,
            transactions = starterTx,
            totalKmTravelled = savedKm,
            journeysCompleted = savedJourneys,
            bookings = listOf(defaultBooking),
            achievements = IndiaRailRepository.initialAchievements.map { ach ->
                if (ach.id in savedUnlocked) ach.copy(isUnlocked = true, progress = 1f) else ach
            },
            offlinePacks = IndiaRailRepository.initialOfflinePacks.map { pack ->
                if (pack.id in savedDownloaded) pack.copy(isDownloaded = true, progress = 1f) else pack
            },
            masterAudioEnabled = savedAudio
        )
    }

    private fun persistStats() {
        val s = _uiState.value
        prefs.edit()
            .putInt("bharat_coins", s.bharatCoins)
            .putInt("bharat_cash", s.bharatCash)
            .putInt("coins_earned_total", s.totalCoinsEarned)
            .putInt("coins_converted_total", s.totalCoinsConverted)
            .putInt("player_xp", s.xp)
            .putInt("total_km", s.totalKmTravelled)
            .putInt("journeys_completed", s.journeysCompleted)
            .putStringSet("unlocked_achievements", s.achievements.filter { it.isUnlocked }.map { it.id }.toSet())
            .putStringSet("downloaded_packs", s.offlinePacks.filter { it.isDownloaded }.map { it.id }.toSet())
            .putBoolean("master_audio", s.masterAudioEnabled)
            .apply()
    }

    private fun nextTxId(): String = "TX-${System.currentTimeMillis() % 100000}-${txCounter++}"

    private fun grantCoinsAndXp(
        rewardKey: String,
        title: String,
        coins: Int,
        xpGain: Int,
        type: TransactionType = TransactionType.EARN_COINS,
        allowRepeat: Boolean = false
    ) {
        val state = _uiState.value
        if (!allowRepeat && rewardKey in state.claimedRewardIds) return
        val oldLevel = state.playerLevel
        val newXp = state.xp + xpGain
        val newLevel = EconomyRepository.calculateLevelFromXp(newXp)
        val levelBonus = if (newLevel > oldLevel) (newLevel - oldLevel) * 50 else 0

        _uiState.update { s ->
            val tx = WalletTransaction(
                id = nextTxId(),
                title = if (levelBonus > 0) "$title (+Lvl $newLevel Bonus)" else title,
                type = type,
                coinsDelta = coins + levelBonus,
                timestampLabel = "Just now",
                journeyRefId = rewardKey
            )
            s.copy(
                bharatCoins = s.bharatCoins + coins + levelBonus,
                totalCoinsEarned = s.totalCoinsEarned + coins + levelBonus,
                xp = newXp,
                claimedRewardIds = if (allowRepeat) s.claimedRewardIds else s.claimedRewardIds + rewardKey,
                transactions = (listOf(tx) + s.transactions).take(60)
            )
        }
        persistStats()
    }

    private fun updateMissionProgress(missionId: String, setOrAddValue: Int, isAbsolute: Boolean = false) {
        _uiState.update { s ->
            s.copy(
                missions = s.missions.map { m ->
                    if (m.id == missionId) {
                        val nextVal = if (isAbsolute) maxOf(m.current, setOrAddValue) else (m.current + setOrAddValue)
                        m.copy(current = nextVal.coerceAtMost(m.target))
                    } else m
                }
            )
        }
    }

    fun convertCoinsToCash(amountCoins: Int) {
        if (amountCoins <= 0) return
        val current = _uiState.value.bharatCoins
        if (current < amountCoins) {
            showToast("Need $amountCoins Bharat Coins to convert.")
            return
        }
        val cashGained = amountCoins * EconomyRepository.CONVERSION_RATE_COINS_PER_CASH
        _uiState.update { s ->
            val newCash = s.bharatCash + cashGained
            val tx = WalletTransaction(
                id = nextTxId(),
                title = "Converted $amountCoins Coins → ₹$cashGained Bharat Cash",
                type = TransactionType.CONVERT_TO_CASH,
                coinsDelta = -amountCoins,
                cashDelta = cashGained,
                timestampLabel = "Just now"
            )
            s.copy(
                bharatCoins = s.bharatCoins - amountCoins,
                bharatCash = newCash,
                totalCoinsConverted = s.totalCoinsConverted + amountCoins,
                needs = s.needs.copy(budgetRupees = newCash),
                transactions = (listOf(tx) + s.transactions).take(60)
            )
        }
        persistStats()
        showToast("Converted $amountCoins Coins → ₹$cashGained Bharat Cash!")
    }

    fun claimMissionReward(missionId: String) {
        val m = _uiState.value.missions.find { it.id == missionId } ?: return
        if (!m.isComplete || m.isClaimed) return
        _uiState.update { s ->
            s.copy(
                missions = s.missions.map {
                    if (it.id == missionId) it.copy(isClaimed = true) else it
                }
            )
        }
        grantCoinsAndXp(
            rewardKey = "mission_${m.id}",
            title = "Mission: ${m.title}",
            coins = m.coinReward,
            xpGain = m.xpReward,
            type = TransactionType.MISSION_REWARD
        )
        showToast("Claimed +${m.coinReward} Coins & +${m.xpReward} XP!")
    }

    fun navigateTo(screen: GameScreen) {
        _uiState.update { state ->
            state.copy(
                previousScreen = state.currentScreen,
                currentScreen = screen,
                avatarX = when (screen) {
                    GameScreen.STATION -> 0.22f
                    GameScreen.DESTINATION -> 0.30f
                    else -> state.avatarX
                }
            )
        }
        if (screen == GameScreen.STATION) {
            markTestStep(1)
            updateMissionProgress("d_station", 1, isAbsolute = true)
            grantCoinsAndXp("visit_station_has", "Visited Hassan Junction (HAS)", coins = 10, xpGain = 20)
        }
        if (screen == GameScreen.TRAIN_JOURNEY) {
            unlockAchievement("ach_first_board")
        }
        if (screen == GameScreen.DESTINATION && _uiState.value.activeDestinationEnv == DestinationEnvironment.BEACH) {
            unlockAchievement("ach_coastal")
        }
    }

    fun navigateBack() {
        val current = _uiState.value.currentScreen
        val target = when (current) {
            GameScreen.MAIN_MENU -> GameScreen.MAIN_MENU
            GameScreen.TRAIN_JOURNEY -> GameScreen.STATION
            GameScreen.DESTINATION -> if (_uiState.value.journey.arrivalComplete) GameScreen.TRAIN_JOURNEY else GameScreen.MAIN_MENU
            else -> GameScreen.MAIN_MENU
        }
        navigateTo(target)
    }

    fun startVerticalSlice() {
        val runId = "JRN-HAS-SBC-${System.currentTimeMillis()}"
        _uiState.update {
            it.copy(
                hasActiveJourney = true,
                selectedStationCode = "HAS",
                currentJourneyRunId = runId,
                tunnelRewardedForRun = false,
                activeDestinationEnv = DestinationEnvironment.CITY_BENGALURU,
                activeDestinationName = "Bengaluru Heritage District",
                coachExploration = CoachExplorationState(
                    npcs = CoachExplorationRepository.baseNpcs,
                    completedTestStepIds = setOf(1)
                ),
                journey = JourneyState(
                    activeTrainNumber = "16516",
                    activeTrainName = "Karwar – Yesvantpur Express",
                    originCode = "HAS",
                    destCode = "SBC",
                    coachClass = CoachClass.SLEEPER,
                    coachNumber = "S1",
                    selectedBerth = BerthPreference.SIDE_LOWER,
                    seatNumber = 31,
                    viewMode = it.defaultCamera
                ),
                currentScreen = GameScreen.STATION,
                avatarX = 0.22f
            )
        }
        updateMissionProgress("d_station", 1, isAbsolute = true)
        grantCoinsAndXp("visit_station_has", "Visited Hassan Junction (HAS)", coins = 10, xpGain = 20)
        audio.playStationBell()
        showToast("Welcome to Hassan Junction (HAS) • Platform 1 (+10 Coins)")
    }

    fun continueJourney() {
        if (_uiState.value.hasActiveJourney) {
            val dest = if (_uiState.value.journey.arrivalComplete) GameScreen.DESTINATION else GameScreen.TRAIN_JOURNEY
            navigateTo(dest)
        } else {
            startVerticalSlice()
        }
    }

    fun selectMapStation(code: String) {
        _uiState.update { it.copy(selectedStationCode = code) }
    }

    fun openDestinationPreview(env: DestinationEnvironment, name: String) {
        val isNewEnv = env !in _uiState.value.visitedEnvs
        _uiState.update {
            val newVisited = it.visitedEnvs + env
            it.copy(
                activeDestinationEnv = env,
                activeDestinationName = name,
                visitedEnvs = newVisited,
                currentScreen = GameScreen.DESTINATION,
                avatarX = 0.30f
            )
        }
        updateMissionProgress("d_dest", 1, isAbsolute = true)
        updateMissionProgress("w_states", _uiState.value.visitedEnvs.size, isAbsolute = true)
        if (isNewEnv) {
            val envCoins = when (env) {
                DestinationEnvironment.WATERFALL -> 15
                DestinationEnvironment.MOUNTAIN -> 15
                DestinationEnvironment.CITY_BENGALURU -> 15
                DestinationEnvironment.BEACH -> 10
                DestinationEnvironment.PILGRIMAGE -> 10
            }
            grantCoinsAndXp("visit_env_${env.name}", "Explored ${env.label}: $name", coins = envCoins, xpGain = 35)
        }
        if (env == DestinationEnvironment.BEACH) {
            unlockAchievement("ach_coastal")
        }
        showToast(if (isNewEnv) "Exploring $name (+Coins earned!)" else "Exploring $name")
    }

    fun moveAvatar(deltaX: Float) {
        if (abs(deltaX) < 0.001f) return
        _uiState.update { state ->
            val next = (state.avatarX + deltaX).coerceIn(0.08f, 0.92f)
            val steps = state.coachExploration.completedTestStepIds.toMutableSet()
            if (state.currentScreen == GameScreen.STATION && next >= 0.45f) steps.add(2)
            state.copy(
                avatarX = next,
                avatarFacingRight = deltaX > 0f,
                coachExploration = state.coachExploration.copy(completedTestStepIds = steps)
            )
        }
    }

    fun walkAvatarToward(targetX: Float) {
        _uiState.update {
            it.copy(
                avatarX = targetX.coerceIn(0.08f, 0.92f),
                avatarFacingRight = targetX >= it.avatarX
            )
        }
    }

    fun boardTrainFromStation(booking: TicketBooking? = null) {
        val runId = _uiState.value.currentJourneyRunId
        _uiState.update { state ->
            val coach = booking?.coachClass ?: state.journey.coachClass
            val trainNo = booking?.trainNumber ?: state.journey.activeTrainNumber
            val trainName = booking?.trainName ?: state.journey.activeTrainName
            val coachNo = booking?.coachNumber ?: when (coach) {
                CoachClass.VANDE_BHARAT -> "C4"
                CoachClass.VISTADOME -> "EV1"
                CoachClass.AC_1A -> "H1"
                CoachClass.AC_3A -> "B2"
                else -> "S4"
            }
            state.copy(
                hasActiveJourney = true,
                currentScreen = GameScreen.TRAIN_JOURNEY,
                coachClassesRidden = state.coachClassesRidden + coach,
                coachExploration = state.coachExploration.copy(
                    playerX = 0.09f,
                    posture = PlayerPosture.STANDING,
                    cameraMode = CameraMode.FIRST_PERSON,
                    doorOpen = false,
                    completedTestStepIds = state.coachExploration.completedTestStepIds + setOf(1, 2, 3, 5)
                ),
                journey = state.journey.copy(
                    activeTrainNumber = trainNo,
                    activeTrainName = trainName,
                    coachClass = coach,
                    coachNumber = coachNo,
                    selectedBerth = booking?.berthPref ?: state.journey.selectedBerth,
                    isMoving = true,
                    currentSpeedKmh = 28f,
                    arrivalComplete = false,
                    lastAnnouncement = "All aboard! Train $trainNo departing Platform 1. Next stop: Shravanabelagola (SBGA)."
                )
            )
        }
        grantCoinsAndXp("board_$runId", "Boarded Train Successfully", coins = 5, xpGain = 15)
        updateMissionProgress("w_classes", _uiState.value.coachClassesRidden.size, isAbsolute = true)
        audio.playTrainHorn()
        unlockAchievement("ach_first_board")
        showToast("Boarded Coach ${_uiState.value.journey.coachNumber} • +5 Coins!")
    }

    fun toggleTrainMovement() {
        val willMove = !_uiState.value.journey.isMoving
        _uiState.update {
            it.copy(
                journey = it.journey.copy(
                    isMoving = willMove,
                    lastAnnouncement = if (willMove) "Green signal received. Accelerating toward KSR Bengaluru." else "Train halted safely. Station hold / brake active."
                )
            )
        }
        if (willMove) audio.playTrainHorn()
    }

    fun setTargetSpeed(speedKmh: Int) {
        _uiState.update {
            it.copy(journey = it.journey.copy(targetSpeedKmh = speedKmh.coerceIn(30, 130)))
        }
    }

    fun switchCoachClass(coachClass: CoachClass) {
        val coachNum = when (coachClass) {
            CoachClass.SLEEPER -> "S4"
            CoachClass.AC_3A -> "B2"
            CoachClass.AC_2A -> "A1"
            CoachClass.AC_1A -> "H1"
            CoachClass.VANDE_BHARAT -> "C1"
            CoachClass.VISTADOME -> "EV1"
            CoachClass.DOUBLE_DECKER -> "D2"
            else -> "C3"
        }
        _uiState.update {
            val classes = it.coachClassesRidden + coachClass
            it.copy(
                coachClassesRidden = classes,
                journey = it.journey.copy(
                    coachClass = coachClass,
                    coachNumber = coachNum,
                    lastAnnouncement = "Moved to ${coachClass.title} ($coachNum)."
                )
            )
        }
        updateMissionProgress("w_classes", _uiState.value.coachClassesRidden.size, isAbsolute = true)
        if (coachClass == CoachClass.VANDE_BHARAT) unlockAchievement("ach_vande")
        if (coachClass == CoachClass.VISTADOME) unlockAchievement("ach_vistadome")
        showToast("Entered ${coachClass.title}")
    }

    fun setTrainViewMode(mode: TrainViewMode) {
        _uiState.update { it.copy(journey = it.journey.copy(viewMode = mode)) }
        if (mode == TrainViewMode.CORRIDOR) {
            grantCoinsAndXp("explore_coach_${_uiState.value.currentJourneyRunId}", "Explored Entire Train Coach", coins = 10, xpGain = 20)
        }
    }

    fun setWeather(weather: WeatherMode) {
        _uiState.update { it.copy(journey = it.journey.copy(weather = weather)) }
        showToast("Weather: ${weather.label}")
    }

    fun selectBerth(berth: BerthPreference) {
        _uiState.update {
            it.copy(journey = it.journey.copy(selectedBerth = berth, isSeated = true, isSleeping = false))
        }
        grantCoinsAndXp("seat_${_uiState.value.currentJourneyRunId}", "Found Correct Seat/Berth (${berth.code})", coins = 5, xpGain = 10)
        showToast("Selected ${berth.label}")
    }

    fun toggleSleep() {
        val sleeping = !_uiState.value.journey.isSleeping
        _uiState.update {
            it.copy(
                journey = it.journey.copy(isSleeping = sleeping, isSeated = !sleeping),
                needs = if (sleeping) {
                    it.needs.copy(
                        sleep = (it.needs.sleep + 0.28f).coerceAtMost(1f),
                        energy = (it.needs.energy + 0.20f).coerceAtMost(1f)
                    )
                } else it.needs
            )
        }
        if (sleeping && _uiState.value.journey.isMoving) {
            unlockAchievement("ach_sleep")
            if (_uiState.value.journey.weather == WeatherMode.NIGHT) {
                updateMissionProgress("w_night", 1, isAbsolute = true)
            }
            showToast("Resting comfortably on ${_uiState.value.journey.selectedBerth.label}...")
        } else {
            showToast(if (sleeping) "Resting on berth" else "Woke up refreshed!")
        }
    }

    fun orderFoodOrDrink(item: String, cost: Int, hungerBoost: Float, thirstBoost: Float, energyBoost: Float = 0.08f) {
        val cash = _uiState.value.bharatCash
        if (cash < cost) {
            showToast("Need ₹$cost Bharat Cash. Convert Coins in Wallet!")
            return
        }
        val newCash = cash - cost
        _uiState.update { s ->
            val tx = WalletTransaction(
                id = nextTxId(),
                title = "Ordered $item",
                type = TransactionType.SPEND_CASH,
                cashDelta = -cost,
                timestampLabel = "Just now"
            )
            s.copy(
                bharatCash = newCash,
                needs = s.needs.copy(
                    budgetRupees = newCash,
                    hunger = (s.needs.hunger + hungerBoost).coerceAtMost(1f),
                    thirst = (s.needs.thirst + thirstBoost).coerceAtMost(1f),
                    energy = (s.needs.energy + energyBoost).coerceAtMost(1f)
                ),
                xp = s.xp + 5,
                transactions = (listOf(tx) + s.transactions).take(60)
            )
        }
        if (item.contains("Chai", ignoreCase = true) || item.contains("Coffee", ignoreCase = true)) {
            unlockAchievement("ach_chai")
        }
        persistStats()
        showToast("Enjoyed $item (-₹$cost Bharat Cash)")
    }

    fun useWashroom() {
        _uiState.update {
            it.copy(needs = it.needs.copy(energy = (it.needs.energy + 0.06f).coerceAtMost(1f)))
        }
        showToast("Visited coach washroom & freshened up.")
    }

    fun talkToFellowPassenger() {
        val lines = listOf(
            "Co-passenger: \"This Shravanabelagola stretch is my favorite view in Karnataka!\"",
            "Co-passenger: \"Try the hot vada and masala chai when we pause at Kunigal.\"",
            "TTE: \"Ticket verified for Coach ${_uiState.value.journey.coachNumber}. Have a pleasant journey!\"",
            "Co-passenger: \"Next time you should take the Vistadome coach through Sakleshpur Ghats!\""
        )
        val line = lines.random()
        _uiState.update {
            it.copy(journey = it.journey.copy(lastAnnouncement = line))
        }
        updateMissionProgress("d_npc", 1, isAbsolute = true)
        grantCoinsAndXp("npc_${_uiState.value.currentJourneyRunId}", "Passenger Interaction", coins = 5, xpGain = 10)
        showToast(line.substringAfter(": ").replace("\"", ""))
    }

    fun triggerHorn() {
        audio.playTrainHorn()
        showToast("Horn sounded! (WAP-7 Dual-Tone)")
    }

    fun jumpToArrival() {
        markTestStep(17)
        completeCurrentJourney()
    }

    private fun completeCurrentJourney() {
        val s = _uiState.value
        val total = s.journey.totalDistanceKm
        val runId = s.currentJourneyRunId
        val coachBonus = when (s.journey.coachClass) {
            CoachClass.VISTADOME -> 250
            CoachClass.VANDE_BHARAT -> 200
            CoachClass.AC_1A, CoachClass.AC_2A, CoachClass.AC_3A, CoachClass.AC_3E -> 80
            else -> 50
        }
        _uiState.update {
            it.copy(
                journey = it.journey.copy(
                    distanceCoveredKm = total,
                    currentSpeedKmh = 0f,
                    isMoving = false,
                    currentStopIndex = IndiaRailRepository.hassanToBengaluruStops.lastIndex,
                    arrivalComplete = true,
                    lastAnnouncement = "Arrived at Platform 6, KSR Bengaluru City Junction (SBC). +$coachBonus Coins earned!"
                ),
                journeysCompleted = it.journeysCompleted + 1,
                totalKmTravelled = it.totalKmTravelled + total.toInt()
            )
        }
        grantCoinsAndXp(
            rewardKey = "complete_$runId",
            title = "Completed HAS → SBC (${s.journey.coachClass.code})",
            coins = coachBonus,
            xpGain = 140
        )
        updateMissionProgress("d_journey", 1, isAbsolute = true)
        updateMissionProgress("d_km20", total.toInt(), isAbsolute = true)
        updateMissionProgress("w_km500", _uiState.value.totalKmTravelled, isAbsolute = true)
        audio.playStationBell()
        unlockAchievement("ach_has_sbc")
        persistStats()
        showToast("Arrived at KSR Bengaluru! Earned +$coachBonus Coins!")
    }

    fun capturePhoto(title: String, location: String, env: DestinationEnvironment) {
        audio.playCameraShutter()
        val photo = PhotoCapture(
            id = "ph_${System.currentTimeMillis()}",
            title = title,
            location = location,
            weather = _uiState.value.journey.weather.label,
            timestampLabel = "Day ${_uiState.value.journeysCompleted + 1} • Snapshot",
            environment = env
        )
        _uiState.update {
            it.copy(photos = listOf(photo) + it.photos)
        }
        val count = _uiState.value.photos.size
        updateMissionProgress("d_photos", count, isAbsolute = true)
        updateMissionProgress("w_spots", count, isAbsolute = true)
        if (count <= 6) {
            grantCoinsAndXp("photo_$count", "Destination Photo: $title", coins = 5, xpGain = 10)
        }
        if (count >= 3) {
            unlockAchievement("ach_photo")
        }
        showToast("Saved postcard: $title (+5 Coins)")
    }

    fun bookTicket(
        originCode: String,
        destCode: String,
        train: TrainService,
        coachClass: CoachClass,
        berthPref: BerthPreference,
        passengers: Int,
        travelDate: String,
        isTatkal: Boolean
    ): TicketBooking? {
        // Use clear game economy pricing in Bharat Cash
        val farePerPax = EconomyRepository.gameCoachBasePrice(coachClass) + (if (isTatkal) 75 else 0)
        val totalFare = farePerPax * passengers
        if (_uiState.value.bharatCash < totalFare) {
            showToast("Need ₹$totalFare Bharat Cash. Convert Coins or earn more!")
            return null
        }
        val originName = IndiaRailRepository.stations.find { it.code == originCode }?.name ?: originCode
        val destName = IndiaRailRepository.stations.find { it.code == destCode }?.name ?: destCode
        val pnr = (1000000000L + Random.nextLong(8999999999L)).toString()
        val status = when {
            isTatkal -> TicketStatus.CONFIRMED
            passengers <= 2 -> TicketStatus.CONFIRMED
            passengers == 3 -> TicketStatus.RAC
            else -> TicketStatus.WAITLIST
        }
        val coachNo = when (coachClass) {
            CoachClass.SLEEPER -> "S${Random.nextInt(1, 8)}"
            CoachClass.AC_3A -> "B${Random.nextInt(1, 5)}"
            CoachClass.AC_3E -> "M${Random.nextInt(1, 3)}"
            CoachClass.AC_2A -> "A${Random.nextInt(1, 3)}"
            CoachClass.AC_1A -> "H1"
            CoachClass.VANDE_BHARAT -> "C${Random.nextInt(1, 8)}"
            CoachClass.VISTADOME -> "EV1"
            CoachClass.DOUBLE_DECKER -> "D${Random.nextInt(1, 4)}"
            else -> "C${Random.nextInt(1, 4)}"
        }
        val startSeat = Random.nextInt(10, 55)
        val seats = (0 until passengers).joinToString(", ") { "${startSeat + it} (${berthPref.code})" }

        val booking = TicketBooking(
            pnr = pnr,
            trainNumber = train.number,
            trainName = train.name,
            originCode = originCode,
            originName = originName,
            destCode = destCode,
            destName = destName,
            travelDate = travelDate,
            passengers = passengers,
            coachClass = coachClass,
            berthPref = berthPref,
            coachNumber = coachNo,
            seatNumbers = seats,
            farePaid = totalFare,
            platform = train.platform,
            departureTime = train.departureTime,
            arrivalTime = train.arrivalTime,
            isTatkal = isTatkal,
            status = status
        )

        val newCash = _uiState.value.bharatCash - totalFare
        _uiState.update { s ->
            val tx = WalletTransaction(
                id = nextTxId(),
                title = "Ticket $originCode→$destCode (${coachClass.code}) PNR $pnr",
                type = TransactionType.SPEND_CASH,
                cashDelta = -totalFare,
                timestampLabel = "Just now"
            )
            s.copy(
                bookings = listOf(booking) + s.bookings,
                bharatCash = newCash,
                needs = s.needs.copy(budgetRupees = newCash),
                transactions = (listOf(tx) + s.transactions).take(60)
            )
        }
        unlockAchievement("ach_booking")
        if (coachClass == CoachClass.VANDE_BHARAT) unlockAchievement("ach_vande")
        if (coachClass == CoachClass.VISTADOME) unlockAchievement("ach_vistadome")
        persistStats()
        showToast("Booked PNR $pnr • ${status.label} (-₹$totalFare Bharat Cash)")
        return booking
    }

    fun cancelBooking(pnr: String) {
        val target = _uiState.value.bookings.find { it.pnr == pnr } ?: return
        if (target.status == TicketStatus.CANCELLED) return
        val refund = (target.farePaid * 0.85f).toInt()
        val newCash = _uiState.value.bharatCash + refund
        _uiState.update { state ->
            val tx = WalletTransaction(
                id = nextTxId(),
                title = "Refund PNR $pnr (85%)",
                type = TransactionType.REFUND_CASH,
                cashDelta = refund,
                timestampLabel = "Just now"
            )
            state.copy(
                bookings = state.bookings.map {
                    if (it.pnr == pnr) it.copy(status = TicketStatus.CANCELLED) else it
                },
                bharatCash = newCash,
                needs = state.needs.copy(budgetRupees = newCash),
                transactions = (listOf(tx) + state.transactions).take(60)
            )
        }
        persistStats()
        showToast("Cancelled PNR $pnr • Refunded ₹$refund Bharat Cash")
    }

    fun toggleOfflinePack(packId: String) {
        val pack = _uiState.value.offlinePacks.find { it.id == packId } ?: return
        if (pack.isDownloaded) {
            _uiState.update { state ->
                state.copy(
                    offlinePacks = state.offlinePacks.map {
                        if (it.id == packId) it.copy(isDownloaded = false, isDownloading = false, progress = 0f) else it
                    }
                )
            }
            persistStats()
            showToast("Removed ${pack.title}")
            return
        }
        if (pack.isDownloading) return
        downloadJobs[packId]?.cancel()
        downloadJobs[packId] = viewModelScope.launch {
            var p = 0f
            while (p < 1f) {
                p = (p + 0.12f).coerceAtMost(1f)
                _uiState.update { state ->
                    state.copy(
                        offlinePacks = state.offlinePacks.map {
                            if (it.id == packId) it.copy(isDownloading = p < 1f, isDownloaded = p >= 1f, progress = p) else it
                        }
                    )
                }
                delay(180L)
            }
            persistStats()
            showToast("Downloaded ${pack.title} (simulated offline cache)")
        }
    }

    fun unlockAchievement(id: String) {
        val current = _uiState.value.achievements.find { it.id == id } ?: return
        if (current.isUnlocked) return
        _uiState.update { state ->
            state.copy(
                achievements = state.achievements.map {
                    if (it.id == id) it.copy(isUnlocked = true, progress = 1f) else it
                }
            )
        }
        grantCoinsAndXp(
            rewardKey = "ach_$id",
            title = "Achievement: ${current.title}",
            coins = current.rewardRupees / 10, // Convert milestone reward cleanly into Bharat Coins
            xpGain = 80
        )
        persistStats()
        showToast("Achievement Unlocked: ${current.title} (+${current.rewardRupees / 10} Coins)")
    }

    fun setMasterAudio(enabled: Boolean) {
        audio.masterEnabled = enabled
        _uiState.update { it.copy(masterAudioEnabled = enabled) }
        if (!enabled) audio.updateTrackAmbience(false, 0f)
        persistStats()
    }

    fun setHornAudio(enabled: Boolean) {
        audio.hornEnabled = enabled
        _uiState.update { it.copy(hornAudioEnabled = enabled) }
    }

    fun setAmbienceAudio(enabled: Boolean) {
        audio.ambienceEnabled = enabled
        _uiState.update { it.copy(ambienceAudioEnabled = enabled) }
        if (!enabled) audio.updateTrackAmbience(false, 0f)
    }

    fun setGraphicsQuality(tier: String) {
        _uiState.update { it.copy(graphicsQuality = tier) }
        showToast("Graphics preset: $tier")
    }

    fun setDefaultCamera(mode: TrainViewMode) {
        _uiState.update { it.copy(defaultCamera = mode) }
    }

    fun resetProgress() {
        prefs.edit().clear().apply()
        _uiState.value = loadInitialState()
        showToast("Simulation progress reset.")
    }

    // ---- Advanced Train Interior, Human Movement & Camera Controls ----

    fun markTestStep(step: Int) {
        _uiState.update {
            it.copy(
                coachExploration = it.coachExploration.copy(
                    completedTestStepIds = it.coachExploration.completedTestStepIds + step
                )
            )
        }
    }

    fun moveInsideCoach(deltaX: Float) {
        val exp = _uiState.value.coachExploration
        if (exp.posture == PlayerPosture.SITTING || exp.posture == PlayerPosture.SLEEPING) {
            return // Player must stand up first for realistic body transitions
        }
        val speedFactor = when (exp.movementSpeedMode) {
            0 -> 0.55f // Slow walk
            2 -> 1.65f // Run
            else -> 1.0f // Normal walk
        }
        val actualDelta = deltaX * speedFactor
        if (abs(actualDelta) < 0.0008f) {
            if (exp.posture == PlayerPosture.WALKING || exp.posture == PlayerPosture.RUNNING || exp.posture == PlayerPosture.SLOW_WALK) {
                _uiState.update {
                    it.copy(coachExploration = it.coachExploration.copy(posture = if (it.coachExploration.isBending) PlayerPosture.CROUCHING else PlayerPosture.STANDING))
                }
            }
            return
        }
        val nextX = (exp.playerX + actualDelta).coerceIn(0.05f, 0.95f)
        val steps = exp.completedTestStepIds.toMutableSet()
        if (nextX >= 0.72f) steps.add(4) // Walked through coach
        if (abs(nextX - 0.29f) < 0.09f || abs(nextX - 0.53f) < 0.09f) {
            steps.add(6) // Approached lower berth
            if (13 in steps) steps.add(14) // Returned to seat after door
        }
        if (nextX <= 0.13f && 11 in steps) steps.add(12) // Walked towards coach door
        val nextPosture = when {
            exp.isBending -> PlayerPosture.CROUCHING
            exp.movementSpeedMode == 2 -> PlayerPosture.RUNNING
            exp.movementSpeedMode == 0 -> PlayerPosture.SLOW_WALK
            else -> PlayerPosture.WALKING
        }
        _uiState.update {
            it.copy(
                coachExploration = it.coachExploration.copy(
                    playerX = nextX,
                    facingRight = actualDelta > 0f,
                    posture = nextPosture,
                    completedTestStepIds = steps
                )
            )
        }
    }

    fun setMovementSpeedMode(mode: Int) {
        _uiState.update { it.copy(coachExploration = it.coachExploration.copy(movementSpeedMode = mode.coerceIn(0, 2))) }
    }

    fun toggleBend() {
        _uiState.update {
            val bend = !it.coachExploration.isBending
            it.copy(
                coachExploration = it.coachExploration.copy(
                    isBending = bend,
                    posture = if (it.coachExploration.posture == PlayerPosture.SITTING || it.coachExploration.posture == PlayerPosture.SLEEPING) {
                        it.coachExploration.posture
                    } else if (bend) PlayerPosture.CROUCHING else PlayerPosture.STANDING
                )
            )
        }
    }

    fun setCameraMode(mode: CameraMode) {
        _uiState.update {
            val steps = it.coachExploration.completedTestStepIds.toMutableSet()
            steps.add(9)
            if (mode == CameraMode.WINDOW_VIEW) steps.add(10)
            if (mode == CameraMode.DOOR_VIEW) steps.add(13)
            it.copy(
                coachExploration = it.coachExploration.copy(
                    cameraMode = mode,
                    lookYaw = 0f,
                    lookPitch = 0f,
                    completedTestStepIds = steps
                )
            )
        }
        showToast("Camera: ${mode.label}")
    }

    fun rotateCamera(dx: Float, dy: Float) {
        _uiState.update {
            val exp = it.coachExploration
            val sign = if (exp.invertCameraLook) -1f else 1f
            val nextYaw = (exp.lookYaw + dx * 0.0028f * exp.cameraSensitivity).coerceIn(-1f, 1f)
            val nextPitch = (exp.lookPitch + dy * 0.0028f * exp.cameraSensitivity * sign).coerceIn(-1f, 1f)
            it.copy(coachExploration = exp.copy(lookYaw = nextYaw, lookPitch = nextPitch))
        }
    }

    fun zoomCamera(scaleFactor: Float) {
        _uiState.update {
            val next = (it.coachExploration.cameraZoom * scaleFactor).coerceIn(0.75f, 1.9f)
            it.copy(coachExploration = it.coachExploration.copy(cameraZoom = next))
        }
    }

    fun setCameraSensitivity(sens: Float) {
        _uiState.update { it.copy(coachExploration = it.coachExploration.copy(cameraSensitivity = sens.coerceIn(0.4f, 2.0f))) }
    }

    fun toggleInvertCamera() {
        _uiState.update { it.copy(coachExploration = it.coachExploration.copy(invertCameraLook = !it.coachExploration.invertCameraLook)) }
    }

    fun sitAtBerth(berthLevel: Int = 0) {
        _uiState.update {
            val steps = it.coachExploration.completedTestStepIds + setOf(6, 7, 8)
            it.copy(
                coachExploration = it.coachExploration.copy(
                    posture = PlayerPosture.SITTING,
                    activeBerthLevel = berthLevel,
                    cameraMode = CameraMode.WINDOW_VIEW,
                    isBending = false,
                    completedTestStepIds = steps
                ),
                journey = it.journey.copy(isSeated = true, isSleeping = false)
            )
        }
        showToast("Seated naturally • Swipe to look around or switch camera")
    }

    fun standUpInCoach() {
        _uiState.update {
            val steps = it.coachExploration.completedTestStepIds.toMutableSet()
            if (it.coachExploration.posture == PlayerPosture.SITTING) steps.add(11)
            if (it.coachExploration.posture == PlayerPosture.SLEEPING) {
                steps.add(18)
                steps.add(19)
            }
            if (18 in steps) {
                steps.add(19)
            }
            it.copy(
                coachExploration = it.coachExploration.copy(
                    posture = PlayerPosture.STANDING,
                    cameraMode = CameraMode.FIRST_PERSON,
                    completedTestStepIds = steps
                ),
                journey = it.journey.copy(isSeated = false, isSleeping = false)
            )
        }
        showToast("Standing up • Movement controls active")
    }

    fun sleepOnBerth(berthLevel: Int = 0) {
        _uiState.update {
            val steps = it.coachExploration.completedTestStepIds + setOf(15, 16)
            it.copy(
                coachExploration = it.coachExploration.copy(
                    posture = PlayerPosture.SLEEPING,
                    activeBerthLevel = berthLevel,
                    cameraMode = CameraMode.BERTH_VIEW,
                    sleepDurationSec = 0,
                    completedTestStepIds = steps
                ),
                journey = it.journey.copy(isSleeping = true, isSeated = false),
                needs = it.needs.copy(
                    sleep = (it.needs.sleep + 0.25f).coerceAtMost(1f),
                    energy = (it.needs.energy + 0.18f).coerceAtMost(1f)
                )
            )
        }
        if (_uiState.value.journey.isMoving) {
            unlockAchievement("ach_sleep")
            if (_uiState.value.journey.weather == WeatherMode.NIGHT) updateMissionProgress("w_night", 1, true)
        }
        showToast("Lying down on ${when (berthLevel) { 2 -> "Upper"; 1 -> "Middle"; else -> "Lower" }} Berth")
    }

    fun wakeUpInCoach() {
        _uiState.update {
            it.copy(
                coachExploration = it.coachExploration.copy(
                    posture = PlayerPosture.SITTING,
                    cameraMode = CameraMode.FIRST_PERSON,
                    completedTestStepIds = it.coachExploration.completedTestStepIds + 18
                ),
                journey = it.journey.copy(isSleeping = false, isSeated = true)
            )
        }
        showToast("Woke up refreshed!")
    }

    fun holdDoorSafeView() {
        _uiState.update {
            it.copy(
                coachExploration = it.coachExploration.copy(
                    playerX = 0.08f,
                    posture = PlayerPosture.DOOR_HOLDING,
                    cameraMode = CameraMode.DOOR_VIEW,
                    completedTestStepIds = it.coachExploration.completedTestStepIds + setOf(12, 13)
                )
            )
        }
        showToast("Holding doorway handrail • Safe view active (exit locked while moving)")
    }

    fun toggleCoachDoor() {
        val isMoving = _uiState.value.journey.isMoving
        if (isMoving && !_uiState.value.coachExploration.doorOpen) {
            showToast("Safety Lock: Cannot fully open door to exit while train is moving!")
            return
        }
        _uiState.update {
            it.copy(coachExploration = it.coachExploration.copy(doorOpen = !it.coachExploration.doorOpen))
        }
        showToast(if (_uiState.value.coachExploration.doorOpen) "Coach door opened" else "Coach door closed")
    }

    fun toggleWindowShutter() {
        _uiState.update { it.copy(coachExploration = it.coachExploration.copy(windowShutterOpen = !it.coachExploration.windowShutterOpen)) }
        showToast(if (_uiState.value.coachExploration.windowShutterOpen) "Window shutter opened" else "Window shutter lowered")
    }

    fun toggleCurtain() {
        _uiState.update { it.copy(coachExploration = it.coachExploration.copy(curtainClosed = !it.coachExploration.curtainClosed)) }
        showToast(if (_uiState.value.coachExploration.curtainClosed) "AC Curtain closed for privacy" else "AC Curtain opened")
    }

    fun toggleFan() {
        _uiState.update { it.copy(coachExploration = it.coachExploration.copy(fanOn = !it.coachExploration.fanOn)) }
        showToast(if (_uiState.value.coachExploration.fanOn) "Ceiling fan turned ON" else "Ceiling fan turned OFF")
    }

    fun toggleCabinLight() {
        _uiState.update { it.copy(coachExploration = it.coachExploration.copy(lightOn = !it.coachExploration.lightOn)) }
        showToast(if (_uiState.value.coachExploration.lightOn) "Cabin light turned ON" else "Cabin light dimmed OFF")
    }

    fun toggleLuggage() {
        _uiState.update { it.copy(coachExploration = it.coachExploration.copy(luggageStored = !it.coachExploration.luggageStored)) }
        showToast(if (_uiState.value.coachExploration.luggageStored) "Suitcase secured on luggage rack" else "Retrieved suitcase from rack")
    }

    fun moveToConnectedCoach(delta: Int) {
        val consist = CoachExplorationRepository.defaultConsist
        val curIdx = _uiState.value.coachExploration.activeCoachIndex
        val nextIdx = (curIdx + delta).coerceIn(0, consist.lastIndex)
        if (nextIdx == curIdx) {
            showToast(if (delta > 0) "Reached end observation lounge!" else "Front locomotive bulkhead ahead")
            return
        }
        val unit = consist[nextIdx]
        _uiState.update {
            val classes = it.coachClassesRidden + unit.coachClass
            it.copy(
                coachClassesRidden = classes,
                coachExploration = it.coachExploration.copy(
                    activeCoachIndex = nextIdx,
                    playerX = if (delta > 0) 0.10f else 0.88f,
                    posture = PlayerPosture.STANDING
                ),
                journey = it.journey.copy(
                    coachClass = unit.coachClass,
                    coachNumber = unit.code,
                    lastAnnouncement = "Crossed gangway into ${unit.label}."
                )
            )
        }
        updateMissionProgress("w_classes", _uiState.value.coachClassesRidden.size, isAbsolute = true)
        if (unit.coachClass == CoachClass.VISTADOME) unlockAchievement("ach_vistadome")
        showToast("Entered ${unit.label} via connecting gangway")
    }

    fun exitTrainToDestination() {
        val isMoving = _uiState.value.journey.isMoving
        if (isMoving) {
            showToast("Safety lock: Wait until train halts at station before exiting!")
            return
        }
        markTestStep(20)
        openDestinationPreview(DestinationEnvironment.CITY_BENGALURU, "Bengaluru Heritage District")
    }

    // ---- Connected Mysuru Open-World City Exploration (No Teleport!) ----

    fun openMysuruCityExplorer() {
        _uiState.update {
            it.copy(
                currentScreen = GameScreen.CITY_EXPLORER,
                cityExploration = it.cityExploration.copy(
                    completedMysuruSteps = it.cityExploration.completedMysuruSteps + 1
                )
            )
        }
        showToast("Welcome to Mysuru Railway Station Plaza • Select a landmark to navigate")
    }

    fun selectCityTarget(landmarkId: String) {
        _uiState.update {
            val steps = it.cityExploration.completedMysuruSteps.toMutableSet()
            if (landmarkId == "mys_palace") steps.add(2)
            it.copy(
                cityExploration = it.cityExploration.copy(
                    selectedTargetId = landmarkId,
                    completedMysuruSteps = steps
                )
            )
        }
    }

    fun moveInsideCity(deltaX: Float) {
        if (abs(deltaX) < 0.001f) return
        _uiState.update {
            val next = (it.cityExploration.playerWalkX + deltaX).coerceIn(0.08f, 0.92f)
            it.copy(
                cityExploration = it.cityExploration.copy(
                    playerWalkX = next,
                    facingRight = deltaX > 0f
                )
            )
        }
    }

    fun startCityTransit(targetId: String, mode: LocalTransportMode) {
        val city = _uiState.value.cityExploration
        if (city.currentLandmarkId == targetId) {
            showToast("Already at ${MysuruCityRepository.findLandmark(targetId).name}")
            return
        }
        val route = MysuruCityRepository.findRoute(city.currentLandmarkId, targetId)
        val fare = (route.distanceKm * mode.farePerKmCash).toInt()
        if (fare > 0 && _uiState.value.bharatCash < fare) {
            showToast("Need ₹$fare Bharat Cash for ${mode.label}. Try walking or convert Coins!")
            return
        }
        if (fare > 0) {
            val newCash = _uiState.value.bharatCash - fare
            _uiState.update { s ->
                val tx = WalletTransaction(
                    id = nextTxId(),
                    title = "${mode.label}: ${MysuruCityRepository.findLandmark(targetId).name}",
                    type = TransactionType.SPEND_CASH,
                    cashDelta = -fare,
                    timestampLabel = "Just now"
                )
                s.copy(
                    bharatCash = newCash,
                    needs = s.needs.copy(budgetRupees = newCash),
                    transactions = (listOf(tx) + s.transactions).take(60)
                )
            }
            persistStats()
        }
        _uiState.update {
            it.copy(
                cityExploration = it.cityExploration.copy(
                    selectedTargetId = targetId,
                    activeTransit = ActiveCityTransit(
                        fromId = city.currentLandmarkId,
                        toId = targetId,
                        mode = mode,
                        roadName = route.roadName,
                        totalDistanceKm = route.distanceKm,
                        distanceTraveledKm = 0f,
                        fareCash = fare
                    )
                )
            )
        }
        showToast("${if (mode == LocalTransportMode.WALK) "Walking" else "Riding ${mode.label}"} along ${route.roadName} (${route.distanceKm} km)")
    }

    fun advanceCityTransitStep(extraKm: Float) {
        val active = _uiState.value.cityExploration.activeTransit ?: return
        val nextDist = (active.distanceTraveledKm + extraKm).coerceAtMost(active.totalDistanceKm)
        if (nextDist >= active.totalDistanceKm) {
            completeCityTransit(active)
        } else {
            _uiState.update {
                it.copy(
                    cityExploration = it.cityExploration.copy(
                        activeTransit = active.copy(distanceTraveledKm = nextDist)
                    )
                )
            }
        }
    }

    private fun completeCityTransit(transit: ActiveCityTransit) {
        val dest = MysuruCityRepository.findLandmark(transit.toId)
        val isNew = transit.toId !in _uiState.value.cityExploration.visitedLandmarkIds
        _uiState.update { s ->
            val steps = s.cityExploration.completedMysuruSteps.toMutableSet()
            when (transit.toId) {
                "mys_palace" -> steps.addAll(listOf(2, 3))
                "mys_market" -> steps.add(5)
                "mys_church" -> steps.add(6)
                "mys_chamundi" -> steps.add(7)
                "mys_station" -> if (4 in steps || 5 in steps || 7 in steps) steps.add(8)
            }
            s.copy(
                cityExploration = s.cityExploration.copy(
                    currentLandmarkId = transit.toId,
                    activeTransit = null,
                    playerWalkX = 0.30f,
                    visitedLandmarkIds = s.cityExploration.visitedLandmarkIds + transit.toId,
                    completedRoutesCount = s.cityExploration.completedRoutesCount + 1,
                    completedMysuruSteps = steps
                ),
                totalKmTravelled = s.totalKmTravelled + transit.totalDistanceKm.toInt()
            )
        }
        if (isNew) {
            grantCoinsAndXp("city_visit_${transit.toId}", "Visited ${dest.name}", coins = 15, xpGain = 30)
        }
        audio.playStationBell()
        showToast("Arrived at ${dest.name}! Explore or collect your travel stamp.")
    }

    fun collectCurrentLandmarkStamp() {
        val curId = _uiState.value.cityExploration.currentLandmarkId
        val landmark = MysuruCityRepository.findLandmark(curId)
        if (landmark.stampName in _uiState.value.cityExploration.collectedStamps) {
            showToast("Stamp already in your passport: ${landmark.stampName}")
            return
        }
        _uiState.update { s ->
            val steps = s.cityExploration.completedMysuruSteps.toMutableSet()
            if (curId == "mys_palace") steps.add(4)
            s.copy(
                cityExploration = s.cityExploration.copy(
                    collectedStamps = s.cityExploration.collectedStamps + landmark.stampName,
                    completedMysuruSteps = steps
                )
            )
        }
        grantCoinsAndXp("stamp_$curId", "Collected ${landmark.stampName}", coins = 20, xpGain = 40)
        showToast("Travel Stamp Collected: ${landmark.stampName} (+20 Coins)")
    }

    fun talkToCityNpc() {
        val landmark = MysuruCityRepository.findLandmark(_uiState.value.cityExploration.currentLandmarkId)
        showToast("${landmark.localNpcRole}: ${landmark.localNpcDialogue}")
    }

    fun cancelCityTransit() {
        _uiState.update {
            it.copy(cityExploration = it.cityExploration.copy(activeTransit = null))
        }
        showToast("Stopped local transit.")
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(3200L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    private fun startSimulationLoop() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (true) {
                delay(250L)
                val state = _uiState.value
                val j = state.journey
                if (state.currentScreen == GameScreen.CITY_EXPLORER && state.cityExploration.activeTransit != null) {
                    val active = state.cityExploration.activeTransit
                    val stepKm = 0.22f * active.mode.speedFactor
                    advanceCityTransitStep(stepKm)
                }

                if (state.currentScreen == GameScreen.TRAIN_JOURNEY && j.isMoving && !j.arrivalComplete) {
                    val accel = if (j.currentSpeedKmh < j.targetSpeedKmh) 2.2f else -2.5f
                    val nextSpeed = (j.currentSpeedKmh + accel).coerceIn(0f, j.targetSpeedKmh.toFloat())
                    val deltaKm = (nextSpeed / 100f) * 0.48f
                    val nextDist = (j.distanceCoveredKm + deltaKm).coerceAtMost(j.totalDistanceKm)

                    val stops = IndiaRailRepository.hassanToBengaluruStops
                    var stopIdx = j.currentStopIndex
                    var announcement = j.lastAnnouncement
                    val upcoming = stops.indexOfLast { nextDist >= it.distanceKm }
                    if (upcoming > stopIdx) {
                        stopIdx = upcoming
                        val st = stops[stopIdx]
                        announcement = if (stopIdx < stops.lastIndex) {
                            "Approaching ${st.stationName} (${st.stationCode}) • Platform ${st.platform}. Next stop: ${stops[stopIdx + 1].stationName}."
                        } else {
                            "Arrived at KSR Bengaluru City Junction (SBC) • Platform 6."
                        }
                        audio.playStationBell()
                    }

                    val inTunnel = nextDist in 24f..28f || nextDist in 78f..82f
                    val onBridge = nextDist in 52f..57f || nextDist in 122f..127f
                    val arrived = nextDist >= j.totalDistanceKm

                    if (inTunnel && !state.tunnelRewardedForRun) {
                        _uiState.update { it.copy(tunnelRewardedForRun = true) }
                        grantCoinsAndXp("tunnel_${state.currentJourneyRunId}", "Passed Through Railway Tunnel", coins = 5, xpGain = 10)
                    }

                    if (arrived) {
                        markTestStep(17)
                        completeCurrentJourney()
                    } else {
                        _uiState.update {
                            val nextNeeds = it.needs.copy(
                                hunger = (it.needs.hunger - 0.0005f).coerceAtLeast(0.1f),
                                thirst = (it.needs.thirst - 0.0007f).coerceAtLeast(0.1f),
                                sleep = (it.needs.sleep - if (j.isSleeping) -0.002f else 0.0004f).coerceIn(0.1f, 1f)
                            )
                            // Moving train micro-vibration + curve sway physics
                            val t = System.currentTimeMillis() / 1000.0
                            val speedNorm = (nextSpeed / 110f).coerceIn(0f, 1f)
                            val vibY = (kotlin.math.sin(t * 26.0).toFloat() * 2.2f + kotlin.math.sin(t * 9.0).toFloat() * 1.1f) * speedNorm
                            val swayX = kotlin.math.sin(t * 1.4).toFloat() * 4.5f * speedNorm
                            // Animate walking NPCs along aisle
                            val updatedNpcs = it.coachExploration.npcs.map { npc ->
                                if (!npc.isWalking) npc else {
                                    var nx = npc.xPos + npc.walkDir * 0.0045f
                                    var nd = npc.walkDir
                                    if (nx > 0.85f) { nx = 0.85f; nd = -1f }
                                    if (nx < 0.19f) { nx = 0.19f; nd = 1f }
                                    npc.copy(xPos = nx, walkDir = nd)
                                }
                            }
                            it.copy(
                                needs = nextNeeds,
                                coachExploration = it.coachExploration.copy(
                                    vibrationOffsetY = vibY,
                                    curveSwayX = swayX,
                                    npcs = updatedNpcs,
                                    sleepDurationSec = if (it.coachExploration.posture == PlayerPosture.SLEEPING) it.coachExploration.sleepDurationSec + 1 else it.coachExploration.sleepDurationSec
                                ),
                                journey = it.journey.copy(
                                    currentSpeedKmh = nextSpeed,
                                    distanceCoveredKm = nextDist,
                                    isMoving = true,
                                    currentStopIndex = stopIdx,
                                    lastAnnouncement = announcement,
                                    inTunnel = inTunnel,
                                    onBridge = onBridge,
                                    arrivalComplete = false
                                )
                            )
                        }
                        updateMissionProgress("d_km20", nextDist.toInt(), isAbsolute = true)
                    }
                    audio.updateTrackAmbience(!arrived, nextSpeed)
                } else {
                    audio.updateTrackAmbience(false, 0f)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
        audio.release()
    }
}
