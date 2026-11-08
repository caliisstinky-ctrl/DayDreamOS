package com.example

import com.example.model.*
import com.example.viewmodel.DayDreamViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class DayDreamViewModelTest {

    private lateinit var viewModel: DayDreamViewModel

    @Before
    fun setup() {
        viewModel = DayDreamViewModel()
    }

    @Test
    fun defaultSettings_hasPixelAndDayDreamDefaults() {
        val state = viewModel.settingsState.value
        assertEquals(ClockPosition.LEFT, state.clockPosition)
        assertEquals(BatteryStyle.PORTRAIT, state.batteryStyle)
        assertEquals(StatusLogo.DAYDREAM, state.statusLogo)
        assertTrue(state.showNetworkTraffic)
        assertTrue(state.spoofGooglePhotosUnlimited)
        assertTrue(state.unlockHighFpsGaming)
        assertEquals(TensorProfile.DAYDREAM_TURBO, state.tensorProfile)
        assertFalse(state.showClockDate)
        assertFalse(state.lockScreenWeather)
        assertFalse(state.showChargingInfo)
        assertFalse(state.dreamIslandEnabled)
    }

    @Test
    fun updateClockPosition_updatesStateProperly() {
        viewModel.updateClockPosition(ClockPosition.CENTER)
        assertEquals(ClockPosition.CENTER, viewModel.settingsState.value.clockPosition)

        viewModel.updateClockPosition(ClockPosition.RIGHT)
        assertEquals(ClockPosition.RIGHT, viewModel.settingsState.value.clockPosition)
    }

    @Test
    fun updateBatteryStyle_updatesStyle() {
        viewModel.updateBatteryStyle(BatteryStyle.CIRCLE)
        assertEquals(BatteryStyle.CIRCLE, viewModel.settingsState.value.batteryStyle)

        viewModel.updateBatteryStyle(BatteryStyle.IOS_CAPSULE)
        assertEquals(BatteryStyle.IOS_CAPSULE, viewModel.settingsState.value.batteryStyle)
    }

    @Test
    fun navigation_handlesBackStackCorrectly() {
        assertEquals(CurrentScreen.HOME, viewModel.currentScreen.value)

        viewModel.navigateTo(CurrentScreen.SETTINGS)
        assertEquals(CurrentScreen.SETTINGS, viewModel.currentScreen.value)

        viewModel.navigateTo(CurrentScreen.DAYDREAM_MODS)
        assertEquals(CurrentScreen.DAYDREAM_MODS, viewModel.currentScreen.value)

        assertTrue(viewModel.navigateBack())
        assertEquals(CurrentScreen.SETTINGS, viewModel.currentScreen.value)

        assertTrue(viewModel.navigateBack())
        assertEquals(CurrentScreen.HOME, viewModel.currentScreen.value)
    }

    @Test
    fun easterEgg_triggersAfterThreeClicks() {
        assertEquals(0, viewModel.settingsState.value.easterEggClicks)
        viewModel.onAndroid17Clicked()
        viewModel.onAndroid17Clicked()
        assertEquals(2, viewModel.settingsState.value.easterEggClicks)
        viewModel.onAndroid17Clicked()
        assertEquals(CurrentScreen.EASTER_EGG, viewModel.currentScreen.value)
    }
}
