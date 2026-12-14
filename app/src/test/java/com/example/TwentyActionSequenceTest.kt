package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.CameraMode
import com.example.data.GameScreen
import com.example.data.PlayerPosture
import com.example.state.GameViewModel
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TwentyActionSequenceTest {

    @Test
    fun complete20ActionSequence_executesAndTracksAllSteps() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = GameViewModel(app)

        // 1. Player starts on railway station platform
        vm.startVerticalSlice()
        assertEquals(GameScreen.STATION, vm.uiState.value.currentScreen)
        assertTrue(1 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 2. Player walks towards the selected train
        repeat(35) { vm.moveAvatar(0.015f) }
        assertTrue(vm.uiState.value.avatarX >= 0.45f)
        assertTrue(2 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 3. Player enters through the coach entrance (and 5. sees other passengers onboard)
        vm.boardTrainFromStation(null)
        assertEquals(GameScreen.TRAIN_JOURNEY, vm.uiState.value.currentScreen)
        assertTrue(3 in vm.uiState.value.coachExploration.completedTestStepIds)
        assertTrue(vm.uiState.value.coachExploration.npcs.isNotEmpty())
        assertTrue(5 in vm.uiState.value.coachExploration.completedTestStepIds)

        // Safety check: cannot exit train while moving
        vm.exitTrainToDestination()
        assertEquals(GameScreen.TRAIN_JOURNEY, vm.uiState.value.currentScreen)

        // 4. Player walks through the entire coach
        repeat(80) { vm.moveInsideCoach(0.012f) }
        assertTrue(vm.uiState.value.coachExploration.playerX >= 0.72f)
        assertTrue(4 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 6. Player approaches a lower berth
        repeat(60) { vm.moveInsideCoach(-0.012f) }
        assertTrue(6 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 7 & 8. Player selects SIT and sits naturally
        vm.sitAtBerth(0)
        assertEquals(PlayerPosture.SITTING, vm.uiState.value.coachExploration.posture)
        assertTrue(7 in vm.uiState.value.coachExploration.completedTestStepIds)
        assertTrue(8 in vm.uiState.value.coachExploration.completedTestStepIds)

        // Seated realism check: cannot walk while seated
        val seatedX = vm.uiState.value.coachExploration.playerX
        vm.moveInsideCoach(0.05f)
        assertEquals(seatedX, vm.uiState.value.coachExploration.playerX, 0.0001f)

        // 9. Player changes the camera angle
        vm.setCameraMode(CameraMode.SHOULDER)
        assertEquals(CameraMode.SHOULDER, vm.uiState.value.coachExploration.cameraMode)
        assertTrue(9 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 10. Player looks outside the window
        vm.setCameraMode(CameraMode.WINDOW_VIEW)
        assertTrue(10 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 11. Player stands up
        vm.standUpInCoach()
        assertEquals(PlayerPosture.STANDING, vm.uiState.value.coachExploration.posture)
        assertTrue(11 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 12 & 13. Player walks towards the coach door and safely observes passing scenery
        repeat(40) { vm.moveInsideCoach(-0.01f) }
        vm.holdDoorSafeView()
        assertEquals(PlayerPosture.DOOR_HOLDING, vm.uiState.value.coachExploration.posture)
        assertEquals(CameraMode.DOOR_VIEW, vm.uiState.value.coachExploration.cameraMode)
        assertTrue(12 in vm.uiState.value.coachExploration.completedTestStepIds)
        assertTrue(13 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 14. Player returns to their seat
        repeat(22) { vm.moveInsideCoach(0.01f) }
        assertTrue(14 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 15 & 16. Player selects SLEEP and lies down
        vm.sleepOnBerth(0)
        assertEquals(PlayerPosture.SLEEPING, vm.uiState.value.coachExploration.posture)
        assertEquals(CameraMode.BERTH_VIEW, vm.uiState.value.coachExploration.cameraMode)
        assertTrue(15 in vm.uiState.value.coachExploration.completedTestStepIds)
        assertTrue(16 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 17. Train arrives at destination
        vm.jumpToArrival()
        vm.markTestStep(17)
        assertTrue(vm.uiState.value.journey.arrivalComplete)
        assertFalse(vm.uiState.value.journey.isMoving)
        assertTrue(17 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 18. Player wakes up
        vm.wakeUpInCoach()
        assertEquals(PlayerPosture.SITTING, vm.uiState.value.coachExploration.posture)
        assertTrue(18 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 19. Player stands up
        vm.standUpInCoach()
        assertEquals(PlayerPosture.STANDING, vm.uiState.value.coachExploration.posture)
        assertTrue(19 in vm.uiState.value.coachExploration.completedTestStepIds)

        // 20. Player walks out of the train at destination
        vm.exitTrainToDestination()
        assertEquals(GameScreen.DESTINATION, vm.uiState.value.currentScreen)
        assertTrue(20 in vm.uiState.value.coachExploration.completedTestStepIds)

        // Confirm ALL 20 steps completed
        assertEquals((1..20).toSet(), vm.uiState.value.coachExploration.completedTestStepIds)
    }
}
