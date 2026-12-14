package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.GameScreen
import com.example.data.LocalTransportMode
import com.example.state.GameViewModel
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MysuruCityTourTest {

    @Test
    fun mysuruConnectedRoundTrip_noTeleport_completesAllSteps() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = GameViewModel(app)

        // 1. Arrive & open Mysuru Railway Station Plaza
        vm.openMysuruCityExplorer()
        assertEquals(GameScreen.CITY_EXPLORER, vm.uiState.value.currentScreen)
        assertEquals("mys_station", vm.uiState.value.cityExploration.currentLandmarkId)

        // 2 & 3. Select Mysore Palace & walk (must advance gradually — NOT instant teleport!)
        vm.selectCityTarget("mys_palace")
        vm.startCityTransit("mys_palace", LocalTransportMode.WALK)
        assertNotNull(vm.uiState.value.cityExploration.activeTransit)
        assertEquals("mys_station", vm.uiState.value.cityExploration.currentLandmarkId)

        vm.advanceCityTransitStep(0.5f)
        assertEquals("mys_station", vm.uiState.value.cityExploration.currentLandmarkId)
        assertTrue(vm.uiState.value.cityExploration.activeTransit!!.progress in 0.1f..0.9f)

        // Complete walk to Palace
        vm.advanceCityTransitStep(3.0f)
        assertNull(vm.uiState.value.cityExploration.activeTransit)
        assertEquals("mys_palace", vm.uiState.value.cityExploration.currentLandmarkId)

        // 4. Collect Mysore Palace travel stamp
        vm.collectCurrentLandmarkStamp()
        assertTrue("Royal Palace Stamp" in vm.uiState.value.cityExploration.collectedStamps)

        // 5. Walk to Devaraja Market
        vm.startCityTransit("mys_market", LocalTransportMode.WALK)
        vm.advanceCityTransitStep(2.0f)
        assertEquals("mys_market", vm.uiState.value.cityExploration.currentLandmarkId)

        // 6. Auto-Rickshaw to St. Philomena's Church
        val cashBefore = vm.uiState.value.bharatCash
        vm.startCityTransit("mys_church", LocalTransportMode.AUTO)
        assertTrue(vm.uiState.value.bharatCash < cashBefore)
        vm.advanceCityTransitStep(5.0f)
        assertEquals("mys_church", vm.uiState.value.cityExploration.currentLandmarkId)

        // 7. Taxi / Bus uphill to Chamundi Hills
        vm.startCityTransit("mys_chamundi", LocalTransportMode.CITY_BUS)
        vm.advanceCityTransitStep(15.0f)
        assertEquals("mys_chamundi", vm.uiState.value.cityExploration.currentLandmarkId)

        // 8. Return to Mysuru Railway Station
        vm.startCityTransit("mys_station", LocalTransportMode.TAXI)
        vm.advanceCityTransitStep(16.0f)
        assertEquals("mys_station", vm.uiState.value.cityExploration.currentLandmarkId)

        // Verify full 8/8 Mysuru round-trip checklist completed
        assertEquals((1..8).toSet(), vm.uiState.value.cityExploration.completedMysuruSteps)
    }
}
