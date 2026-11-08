package com.example.model

import androidx.compose.ui.graphics.Color

enum class ClockPosition(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right"),
    HIDDEN("Hidden")
}

enum class ClockChipStyle(val label: String) {
    NONE("None"),
    SOLID_PILL("Solid Pill"),
    ACCENT_BORDER("Accent Border")
}

enum class ClockFontStyle(val label: String) {
    STOCK("Stock Google Sans"),
    OUTFIT("Outfit Sans"),
    DIGITAL("Digital 7"),
    SPACE_MONO("Pixel Mono")
}

enum class BrightnessSliderStyle(val label: String) {
    STREAMLINED("Android 17 Streamlined"),
    CYBERPUNK("Cyberpunk Glow"),
    MINIMAL_THIN("Minimal Thin")
}

enum class LockscreenShortcut(val label: String) {
    NONE("None"),
    FLASHLIGHT("Flashlight"),
    CAMERA("Camera"),
    DAYDREAM_MODS("DayDream Space"),
    WALLET("Google Wallet"),
    MUTE("Mute / Sound")
}

enum class BatteryStyle(val label: String) {
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
    CIRCLE("Circle"),
    DOTTED_CIRCLE("Dotted Circle"),
    IOS_CAPSULE("iOS Capsule"),
    BIG_TEXT("Text Only"),
    HIDDEN("Hidden")
}

enum class BatteryPercentMode(val label: String) {
    HIDDEN("Hidden"),
    NEXT_TO_ICON("Next to Icon"),
    INSIDE_ICON("Inside Icon")
}

enum class StatusLogo(val label: String) {
    NONE("None"),
    DAYDREAM("DayDream Star"),
    APPLE("Apple"),
    PACMAN("Pac-Man"),
    ANDROID_BOT("Android Bot"),
    GHOST("Ghost"),
    LIGHTNING("Lightning Bolt")
}

enum class QsTileShape(val label: String) {
    MODERN_PILL("Android 17 Pill"),
    GLASSMORPHIC("Glassmorphic"),
    SQUIRCLE("Squircle"),
    CYBER_HEX("Cyber Hexagon"),
    MINIMAL_OUTLINE("Minimal Outline")
}

enum class MonetPalette(val label: String, val primary: Color, val secondary: Color, val accent: Color) {
    DREAM_LAVENDER("Dream Lavender", Color(0xFF9C88FF), Color(0xFFC4B5FD), Color(0xFF7C3AED)),
    DEEP_NEBULA("Deep Nebula", Color(0xFF6366F1), Color(0xFF818CF8), Color(0xFF4F46E5)),
    SUNSET_CORAL("Sunset Coral", Color(0xFFFF6B6B), Color(0xFFFFA07A), Color(0xFFE11D48)),
    PISTACHIO_DREAM("Pistachio Dream", Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFF059669)),
    CYBER_NEON("Cyber Neon", Color(0xFF06B6D4), Color(0xFF22D3EE), Color(0xFF0891B2)),
    PIXEL_TEAL("Pixel Stock Teal", Color(0xFF2DD4BF), Color(0xFF5EEAD4), Color(0xFF0F766E)),
    OBSIDIAN_AMOLED("Obsidian AMOLED", Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFF64748B))
}

enum class SystemFont(val label: String) {
    OUTFIT("Outfit Sans"),
    SPACE_GROTESK("Space Grotesk"),
    ROBOTO("Roboto Stock"),
    MONOSPACE("Pixel Mono")
}

enum class IconShape(val label: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Squircle"),
    ROUNDED_SQUARE("Rounded Square"),
    TEARDROP("Teardrop"),
    HEXAGON("Hexagon")
}

enum class LockClockStyle(val label: String) {
    HYPER_DEPTH("Android 17 Hyper-Depth"),
    MINIMAL_VERTICAL("Minimal Vertical"),
    BIG_ANALOG("Swiss Analog"),
    CYBER_GLOW("Cyber Neon"),
    SERENE_TYPE("Serene Typography")
}

enum class UdfpsIcon(val label: String) {
    DAYDREAM_SPARKLE("DayDream Sparkle"),
    CYBER_TARGET("Cyber Target"),
    NEON_FINGERPRINT("Neon Fingerprint"),
    PIXEL_OPTICAL("Pixel Optical"),
    ARC_REACTOR("Arc Reactor")
}

enum class UdfpsAnimation(val label: String) {
    RIPPLE_AURORA("Ripple Aurora"),
    COSMIC_PULSE("Cosmic Pulse"),
    SUPERNOVA("Supernova Burst"),
    LASER_FLARE("Laser Flare"),
    HYPERSPACE("Hyperspace Dream")
}

enum class GesturePillLength(val label: String) {
    HIDDEN("Hidden"),
    NORMAL("Normal"),
    LONG("Long"),
    FULL_WIDTH("Edge-to-Edge")
}

enum class TensorProfile(val label: String, val description: String) {
    BATTERY_SAVER("Battery Saver", "Limits Tensor big Cortex-X1 cores to extend battery up to 36 hours"),
    BALANCED("Balanced", "Default Pixel 6 scheduling with adaptive battery"),
    DAYDREAM_TURBO("DayDream Turbo", "Unlocks Tensor G1 TPU & GPU frequency scaling for maximum smoothness"),
    EXTREME_GAMING("Extreme Gaming", "Locks GPU at 848MHz with 360Hz touch sampling rate")
}

enum class EdgeLightingColor(val label: String, val color: Color) {
    DREAM_PURPLE("Dream Purple", Color(0xFFA855F7)),
    CYAN_PULSE("Cyan Pulse", Color(0xFF06B6D4)),
    AMBER_GOLD("Amber Gold", Color(0xFFF59E0B)),
    EMERALD("Emerald Green", Color(0xFF10B981)),
    ROSE("Rose Sunset", Color(0xFFF43F5E))
}

data class DayDreamSettingsState(
    // Status Bar
    val clockPosition: ClockPosition = ClockPosition.LEFT,
    val showClockSeconds: Boolean = false,
    val showClockAmPm: Boolean = true,
    val showClockDate: Boolean = false,
    val clockChipStyle: ClockChipStyle = ClockChipStyle.NONE,
    val clockFontStyle: ClockFontStyle = ClockFontStyle.OUTFIT,
    val batteryStyle: BatteryStyle = BatteryStyle.PORTRAIT,
    val batteryPercent: BatteryPercentMode = BatteryPercentMode.NEXT_TO_ICON,
    val showBatteryBar: Boolean = false,
    val batteryBarRainbow: Boolean = true,
    val showNetworkTraffic: Boolean = true,
    val networkDownloadSpeed: String = "2.8 MB/s",
    val networkUploadSpeed: String = "840 KB/s",
    val statusLogo: StatusLogo = StatusLogo.DAYDREAM,
    val statusLogoPosition: String = "Left", // "Left" or "Right"
    val showDataActivityArrows: Boolean = true,
    val showVoLTE: Boolean = true,
    val showVoWiFi: Boolean = false,
    val use4gInsteadOfLte: Boolean = false,
    val showPrivacyIndicators: Boolean = true,
    val coloredStatusBarIcons: Boolean = true,
    val batteryLevel: Int = 88,
    val isCharging: Boolean = true,

    // Quick Settings
    val qsColumns: Int = 2,
    val qsRows: Int = 3,
    val qsTileShape: QsTileShape = QsTileShape.MODERN_PILL,
    val qsBlurIntensity: Float = 0.85f,
    val qsTransparency: Float = 0.90f,
    val qsAcrylicOpacity: Float = 0.88f,
    val brightnessSliderPosition: String = "Top", // "Top" or "Bottom"
    val brightnessSliderStyle: BrightnessSliderStyle = BrightnessSliderStyle.STREAMLINED,
    val showDataUsageInQS: Boolean = true,
    val flashlightOn: Boolean = false,
    val nightLightOn: Boolean = false,
    val autoRotateOn: Boolean = true,
    val bluetoothOn: Boolean = true,
    val wifiOn: Boolean = true,
    val mobileDataOn: Boolean = true,
    val dndOn: Boolean = false,

    // Monet & Themes
    val monetPalette: MonetPalette = MonetPalette.DREAM_LAVENDER,
    val pitchBlackTheme: Boolean = false,
    val systemFont: SystemFont = SystemFont.OUTFIT,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val adaptiveThemedIcons: Boolean = true,
    val monetChromaBoost: Float = 1.3f,
    val darkTheme: Boolean = true,
    val uiCornerRadius: Int = 18,

    // Lock Screen
    val lockClockStyle: LockClockStyle = LockClockStyle.HYPER_DEPTH,
    val lockScreenWeather: Boolean = false,
    val depthWallpaperClock: Boolean = true,
    val udfpsIcon: UdfpsIcon = UdfpsIcon.DAYDREAM_SPARKLE,
    val udfpsAnimation: UdfpsAnimation = UdfpsAnimation.RIPPLE_AURORA,
    val doubleTapToSleep: Boolean = true,
    val showChargingInfo: Boolean = false,
    val leftLockShortcut: LockscreenShortcut = LockscreenShortcut.FLASHLIGHT,
    val rightLockShortcut: LockscreenShortcut = LockscreenShortcut.CAMERA,

    // Gestures & Hardware
    val gesturePillLength: GesturePillLength = GesturePillLength.NORMAL,
    val gestureHapticStrength: String = "Medium",
    val advancedPowerMenu: Boolean = true,
    val volumeSkipTracks: Boolean = true,
    val torchLongPressPower: Boolean = true,
    val threeFingerScreenshot: Boolean = true,
    val pocketMode: Boolean = true,

    // Dream Island & Notifications
    val dreamIslandEnabled: Boolean = false,
    val islandSongTitle: String = "Starfall Meditation",
    val islandArtist: String = "DayDream Soundscape",
    val islandIsPlaying: Boolean = true,
    val edgeLightingEnabled: Boolean = true,
    val edgeLightingColor: EdgeLightingColor = EdgeLightingColor.DREAM_PURPLE,

    // DayDream Lab (Pixel 6 Exclusive)
    val spoofGooglePhotosUnlimited: Boolean = true,
    val unlockHighFpsGaming: Boolean = true,
    val tensorProfile: TensorProfile = TensorProfile.DAYDREAM_TURBO,
    val extremeTouchPolling: Boolean = true,
    val tensorAiCallingEnhancer: Boolean = true,
    val showFpsCounter: Boolean = false,
    val fpsValue: Int = 90,
    val cpuLoad: String = "24%",

    // Easter Egg
    val easterEggClicks: Int = 0
)

enum class CurrentScreen {
    BOOT_ANIMATION,
    HOME,
    SETTINGS,
    DAYDREAM_MODS,
    LOCKSCREEN,
    QUICK_SETTINGS,
    EASTER_EGG
}
