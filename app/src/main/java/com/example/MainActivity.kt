package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DestinationEnvironment
import com.example.data.GameScreen
import com.example.state.GameViewModel
import com.example.ui.components.GameToastBanner
import com.example.ui.screens.*
import com.example.ui.theme.BharatRailOdysseyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Immersive full-bleed landscape experience
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())

        setContent {
            BharatRailOdysseyTheme {
                BharatRailOdysseyApp()
            }
        }
    }
}

@Composable
fun BharatRailOdysseyApp(vm: GameViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.currentScreen != GameScreen.MAIN_MENU) {
        vm.navigateBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState.currentScreen) {
            GameScreen.MAIN_MENU -> MainMenuScreen(
                uiState = uiState,
                onStartVerticalSlice = vm::startVerticalSlice,
                onContinueJourney = vm::continueJourney,
                onNavigate = vm::navigateTo,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.INDIA_MAP -> IndiaMapScreen(
                uiState = uiState,
                onSelectStation = vm::selectMapStation,
                onStartVerticalSlice = vm::startVerticalSlice,
                onExploreDestination = vm::openDestinationPreview,
                onBookFromMap = { vm.navigateTo(GameScreen.BOOKING) },
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.BOOKING -> BookingScreen(
                uiState = uiState,
                onBookTicket = vm::bookTicket,
                onCancelBooking = vm::cancelBooking,
                onBoardBooking = vm::boardTrainFromStation,
                onOpenWallet = { vm.navigateTo(GameScreen.REWARDS_WALLET) },
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.STATION -> StationScreen(
                uiState = uiState,
                onMoveAvatar = vm::moveAvatar,
                onWalkTo = vm::walkAvatarToward,
                onBoardTrain = { vm.boardTrainFromStation(null) },
                onOrderChai = { vm.orderFoodOrDrink("Masala Chai", 15, 0.05f, 0.22f) },
                onOpenBooking = { vm.navigateTo(GameScreen.BOOKING) },
                onOpenWallet = { vm.navigateTo(GameScreen.REWARDS_WALLET) },
                onHorn = vm::triggerHorn,
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.TRAIN_JOURNEY -> TrainJourneyScreen(
                uiState = uiState,
                onToggleMove = vm::toggleTrainMovement,
                onSetSpeed = vm::setTargetSpeed,
                onSwitchCoach = vm::switchCoachClass,
                onSetViewMode = vm::setTrainViewMode,
                onSetWeather = vm::setWeather,
                onSelectBerth = vm::selectBerth,
                onToggleSleep = vm::toggleSleep,
                onOrderFood = { name, cost, hunger, thirst -> vm.orderFoodOrDrink(name, cost, hunger, thirst) },
                onUseWashroom = vm::useWashroom,
                onTalkPassenger = vm::talkToFellowPassenger,
                onHorn = vm::triggerHorn,
                onJumpToArrival = vm::jumpToArrival,
                onExploreBengaluru = { vm.openDestinationPreview(DestinationEnvironment.CITY_BENGALURU, "Bengaluru Heritage District") },
                onTakeWindowPhoto = {
                    vm.capturePhoto(
                        "Window View • ${uiState.journey.distanceCoveredKm.toInt()} km",
                        "Hassan – Bengaluru Route",
                        DestinationEnvironment.MOUNTAIN
                    )
                },
                onMoveInsideCoach = vm::moveInsideCoach,
                onSetMovementSpeedMode = vm::setMovementSpeedMode,
                onToggleBend = vm::toggleBend,
                onSetCameraMode = vm::setCameraMode,
                onRotateCamera = vm::rotateCamera,
                onZoomCamera = vm::zoomCamera,
                onSitAtBerth = vm::sitAtBerth,
                onStandUp = vm::standUpInCoach,
                onSleepOnBerth = vm::sleepOnBerth,
                onWakeUp = vm::wakeUpInCoach,
                onHoldDoorSafeView = vm::holdDoorSafeView,
                onToggleDoor = vm::toggleCoachDoor,
                onToggleShutter = vm::toggleWindowShutter,
                onToggleCurtain = vm::toggleCurtain,
                onToggleFan = vm::toggleFan,
                onToggleLight = vm::toggleCabinLight,
                onToggleLuggage = vm::toggleLuggage,
                onSwitchConnectedCoach = vm::moveToConnectedCoach,
                onExitTrain = vm::exitTrainToDestination,
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.DESTINATION -> DestinationScreen(
                uiState = uiState,
                onSelectEnvironment = vm::openDestinationPreview,
                onMoveAvatar = vm::moveAvatar,
                onCapturePhoto = vm::capturePhoto,
                onOrderSnack = { name, cost, hunger, thirst -> vm.orderFoodOrDrink(name, cost, hunger, thirst) },
                onOpenWallet = { vm.navigateTo(GameScreen.REWARDS_WALLET) },
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.CITY_EXPLORER -> CityExplorerScreen(
                uiState = uiState,
                onSelectTarget = vm::selectCityTarget,
                onMoveCity = vm::moveInsideCity,
                onStartTransit = vm::startCityTransit,
                onCancelTransit = vm::cancelCityTransit,
                onCollectStamp = vm::collectCurrentLandmarkStamp,
                onTalkNpc = vm::talkToCityNpc,
                onBuySnack = { name, cost -> vm.orderFoodOrDrink(name, cost, 0.2f, 0.25f) },
                onCapturePhoto = vm::capturePhoto,
                onBoardNextTrain = { vm.navigateTo(GameScreen.BOOKING) },
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.TOURISM_GUIDE -> NationalAtlasScreen(
                uiState = uiState,
                onOpenMysuruLandmark = { landmarkId ->
                    vm.selectCityTarget(landmarkId)
                    vm.openMysuruCityExplorer()
                },
                onExploreDestination = vm::openDestinationPreview,
                onOpenBooking = { vm.navigateTo(GameScreen.BOOKING) },
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.OFFLINE_MAPS -> OfflineMapsScreen(
                uiState = uiState,
                onTogglePack = vm::toggleOfflinePack,
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.REWARDS_WALLET -> RewardsWalletScreen(
                uiState = uiState,
                onConvertCoins = vm::convertCoinsToCash,
                onClaimMission = vm::claimMissionReward,
                onOpenBooking = { vm.navigateTo(GameScreen.BOOKING) },
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.PROFILE_ACHIEVEMENTS -> ProfileAchievementsScreen(
                uiState = uiState,
                onOpenWallet = { vm.navigateTo(GameScreen.REWARDS_WALLET) },
                onBack = vm::navigateBack,
                onToggleAudio = { vm.setMasterAudio(!uiState.masterAudioEnabled) }
            )

            GameScreen.SETTINGS -> SettingsScreen(
                uiState = uiState,
                onSetMasterAudio = vm::setMasterAudio,
                onSetHornAudio = vm::setHornAudio,
                onSetAmbienceAudio = vm::setAmbienceAudio,
                onSetGraphics = vm::setGraphicsQuality,
                onResetProgress = vm::resetProgress,
                onBack = vm::navigateBack
            )
        }

        // Global animated game toast / reward notification banner
        GameToastBanner(
            message = uiState.toastMessage,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp)
        )
    }
}
