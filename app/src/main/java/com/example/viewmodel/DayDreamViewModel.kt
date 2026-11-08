package com.example.viewmodel

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DayDreamViewModel : ViewModel() {

    private val _settingsState = MutableStateFlow(DayDreamSettingsState())
    val settingsState: StateFlow<DayDreamSettingsState> = _settingsState.asStateFlow()

    private val _currentScreen = MutableStateFlow(CurrentScreen.HOME)
    val currentScreen: StateFlow<CurrentScreen> = _currentScreen.asStateFlow()

    private val _showPowerMenu = MutableStateFlow(false)
    val showPowerMenu: StateFlow<Boolean> = _showPowerMenu.asStateFlow()

    private val _navigationHistory = mutableListOf<CurrentScreen>()

    fun navigateTo(screen: CurrentScreen) {
        if (_currentScreen.value != screen) {
            _navigationHistory.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (_navigationHistory.isNotEmpty()) {
            _currentScreen.value = _navigationHistory.removeAt(_navigationHistory.size - 1)
            return true
        } else if (_currentScreen.value != CurrentScreen.HOME) {
            _currentScreen.value = CurrentScreen.HOME
            return true
        }
        return false
    }

    fun openPowerMenu() {
        _showPowerMenu.value = true
    }

    fun closePowerMenu() {
        _showPowerMenu.value = false
    }

    fun triggerVibration(context: Context, durationMs: Long = 25) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(durationMs)
                }
            }
        } catch (_: Exception) {
            // Graceful fallback
        }
    }

    // Status Bar updates
    fun updateClockPosition(pos: ClockPosition) = _settingsState.update { it.copy(clockPosition = pos) }
    fun updateClockChipStyle(style: ClockChipStyle) = _settingsState.update { it.copy(clockChipStyle = style) }
    fun updateClockFontStyle(font: ClockFontStyle) = _settingsState.update { it.copy(clockFontStyle = font) }
    fun toggleClockSeconds() = _settingsState.update { it.copy(showClockSeconds = !it.showClockSeconds) }
    fun toggleClockAmPm() = _settingsState.update { it.copy(showClockAmPm = !it.showClockAmPm) }
    fun toggleClockDate() = _settingsState.update { it.copy(showClockDate = !it.showClockDate) }
    fun toggleUse4gInsteadOfLte() = _settingsState.update { it.copy(use4gInsteadOfLte = !it.use4gInsteadOfLte) }
    fun toggleShowPrivacyIndicators() = _settingsState.update { it.copy(showPrivacyIndicators = !it.showPrivacyIndicators) }
    fun updateBatteryStyle(style: BatteryStyle) = _settingsState.update { it.copy(batteryStyle = style) }
    fun updateBatteryPercent(mode: BatteryPercentMode) = _settingsState.update { it.copy(batteryPercent = mode) }
    fun toggleBatteryBar() = _settingsState.update { it.copy(showBatteryBar = !it.showBatteryBar) }
    fun toggleBatteryBarRainbow() = _settingsState.update { it.copy(batteryBarRainbow = !it.batteryBarRainbow) }
    fun toggleNetworkTraffic() = _settingsState.update { it.copy(showNetworkTraffic = !it.showNetworkTraffic) }
    fun updateStatusLogo(logo: StatusLogo) = _settingsState.update { it.copy(statusLogo = logo) }
    fun updateStatusLogoPosition(pos: String) = _settingsState.update { it.copy(statusLogoPosition = pos) }
    fun toggleDataActivityArrows() = _settingsState.update { it.copy(showDataActivityArrows = !it.showDataActivityArrows) }
    fun toggleVoLTE() = _settingsState.update { it.copy(showVoLTE = !it.showVoLTE) }
    fun toggleVoWiFi() = _settingsState.update { it.copy(showVoWiFi = !it.showVoWiFi) }
    fun toggleColoredStatusBarIcons() = _settingsState.update { it.copy(coloredStatusBarIcons = !it.coloredStatusBarIcons) }

    // Quick Settings
    fun updateQsTileShape(shape: QsTileShape) = _settingsState.update { it.copy(qsTileShape = shape) }
    fun updateQsColumns(cols: Int) = _settingsState.update { it.copy(qsColumns = cols) }
    fun updateBrightnessSliderStyle(style: BrightnessSliderStyle) = _settingsState.update { it.copy(brightnessSliderStyle = style) }
    fun updateBrightnessSliderPosition(pos: String) = _settingsState.update { it.copy(brightnessSliderPosition = pos) }
    fun toggleFlashlight() = _settingsState.update { it.copy(flashlightOn = !it.flashlightOn) }
    fun toggleNightLight() = _settingsState.update { it.copy(nightLightOn = !it.nightLightOn) }
    fun toggleAutoRotate() = _settingsState.update { it.copy(autoRotateOn = !it.autoRotateOn) }
    fun toggleBluetooth() = _settingsState.update { it.copy(bluetoothOn = !it.bluetoothOn) }
    fun toggleWifi() = _settingsState.update { it.copy(wifiOn = !it.wifiOn) }
    fun toggleDnd() = _settingsState.update { it.copy(dndOn = !it.dndOn) }

    // Monet & Themes
    fun updateMonetPalette(palette: MonetPalette) = _settingsState.update { it.copy(monetPalette = palette) }
    fun togglePitchBlack() = _settingsState.update { it.copy(pitchBlackTheme = !it.pitchBlackTheme) }
    fun updateSystemFont(font: SystemFont) = _settingsState.update { it.copy(systemFont = font) }
    fun updateIconShape(shape: IconShape) = _settingsState.update { it.copy(iconShape = shape) }
    fun toggleAdaptiveThemedIcons() = _settingsState.update { it.copy(adaptiveThemedIcons = !it.adaptiveThemedIcons) }
    fun updateMonetChromaBoost(boost: Float) = _settingsState.update { it.copy(monetChromaBoost = boost) }
    fun toggleDarkTheme() = _settingsState.update { it.copy(darkTheme = !it.darkTheme) }
    fun updateUiCornerRadius(radius: Int) = _settingsState.update { it.copy(uiCornerRadius = radius) }

    // Lockscreen
    fun updateLockClockStyle(style: LockClockStyle) = _settingsState.update { it.copy(lockClockStyle = style) }
    fun updateLeftLockShortcut(shortcut: LockscreenShortcut) = _settingsState.update { it.copy(leftLockShortcut = shortcut) }
    fun updateRightLockShortcut(shortcut: LockscreenShortcut) = _settingsState.update { it.copy(rightLockShortcut = shortcut) }
    fun toggleDepthWallpaperClock() = _settingsState.update { it.copy(depthWallpaperClock = !it.depthWallpaperClock) }
    fun updateUdfpsIcon(icon: UdfpsIcon) = _settingsState.update { it.copy(udfpsIcon = icon) }
    fun updateUdfpsAnimation(anim: UdfpsAnimation) = _settingsState.update { it.copy(udfpsAnimation = anim) }
    fun toggleLockScreenWeather() = _settingsState.update { it.copy(lockScreenWeather = !it.lockScreenWeather) }
    fun toggleDoubleTapToSleep() = _settingsState.update { it.copy(doubleTapToSleep = !it.doubleTapToSleep) }

    // Gestures & Hardware
    fun updateGesturePillLength(length: GesturePillLength) = _settingsState.update { it.copy(gesturePillLength = length) }
    fun toggleAdvancedPowerMenu() = _settingsState.update { it.copy(advancedPowerMenu = !it.advancedPowerMenu) }
    fun toggleVolumeSkipTracks() = _settingsState.update { it.copy(volumeSkipTracks = !it.volumeSkipTracks) }
    fun toggleTorchLongPressPower() = _settingsState.update { it.copy(torchLongPressPower = !it.torchLongPressPower) }
    fun toggleThreeFingerScreenshot() = _settingsState.update { it.copy(threeFingerScreenshot = !it.threeFingerScreenshot) }
    fun togglePocketMode() = _settingsState.update { it.copy(pocketMode = !it.pocketMode) }

    // Dream Island
    fun toggleDreamIsland() = _settingsState.update { it.copy(dreamIslandEnabled = !it.dreamIslandEnabled) }
    fun toggleIslandPlayback() = _settingsState.update { it.copy(islandIsPlaying = !it.islandIsPlaying) }
    fun toggleEdgeLighting() = _settingsState.update { it.copy(edgeLightingEnabled = !it.edgeLightingEnabled) }
    fun updateEdgeLightingColor(color: EdgeLightingColor) = _settingsState.update { it.copy(edgeLightingColor = color) }

    // DayDream Lab (Pixel 6)
    fun toggleSpoofGooglePhotos() = _settingsState.update { it.copy(spoofGooglePhotosUnlimited = !it.spoofGooglePhotosUnlimited) }
    fun toggleUnlockHighFps() = _settingsState.update { it.copy(unlockHighFpsGaming = !it.unlockHighFpsGaming) }
    fun updateTensorProfile(profile: TensorProfile) = _settingsState.update { it.copy(tensorProfile = profile) }
    fun toggleExtremeTouch() = _settingsState.update { it.copy(extremeTouchPolling = !it.extremeTouchPolling) }
    fun toggleTensorAiCalling() = _settingsState.update { it.copy(tensorAiCallingEnhancer = !it.tensorAiCallingEnhancer) }
    fun toggleFpsCounter() = _settingsState.update { it.copy(showFpsCounter = !it.showFpsCounter) }

    // Easter Egg
    fun onAndroid17Clicked() {
        val count = _settingsState.value.easterEggClicks + 1
        _settingsState.update { it.copy(easterEggClicks = count) }
        if (count >= 3) {
            _settingsState.update { it.copy(easterEggClicks = 0) }
            navigateTo(CurrentScreen.EASTER_EGG)
        }
    }

    fun restartSystem() {
        _showPowerMenu.value = false
        navigateTo(CurrentScreen.BOOT_ANIMATION)
    }

    fun resetToDefaults() {
        _settingsState.value = DayDreamSettingsState()
    }
}
