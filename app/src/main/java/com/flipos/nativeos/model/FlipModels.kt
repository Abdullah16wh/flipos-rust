package com.flipos.nativeos.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

enum class OsMode {
    GAMING,
    DESKTOP
}

enum class MainRoute {
    HOME,
    LIBRARY,
    COLLECTIONS,
    MEDIA,
    STORAGE,
    GAME_DETAIL,
    SETTINGS
}

enum class LibraryTab(val label: String) {
    ALL("All Games"),
    FAVORITES("Favorites"),
    EMULATORS("Emulators"),
    STREAMING("Streaming"),
    APPS("Non-Game Apps")
}

enum class GameDetailTab(val label: String) {
    ACTIVITY("Activity & Info"),
    PERFORMANCE("Performance"),
    CONTROLLER("Controller Layout"),
    PROPERTIES("Properties")
}

enum class QuickAccessTab(val label: String) {
    NOTIFICATIONS("Notifications"),
    QUICK("Quick Settings"),
    PERFORMANCE("Performance"),
    NETWORK("Internet & Bluetooth"),
    BATTERY("Battery & Power"),
    CONTROLLER("Controller & RGB"),
    HELP("Shortcuts & Boot")
}

enum class SettingsCategory(val label: String) {
    GENERAL("General"),
    SYSTEM("System & Launcher"),
    INTERNET("Internet"),
    BLUETOOTH("Bluetooth"),
    NOTIFICATIONS("Notifications"),
    DISPLAY("Display"),
    AUDIO("Audio & Haptics"),
    CONTROLLER("Controller"),
    CUSTOMIZATION("Boot & Sleep"),
    SECURITY("Security & Lock PIN"),
    STORAGE("Storage")
}

enum class AppCategory {
    GAME,
    EMULATOR,
    STREAMING,
    APP
}

enum class SortMode(val label: String) {
    RECENT("Recent"),
    ALPHA("A–Z"),
    PLAYTIME("Playtime"),
    SIZE("Size on Disk")
}

enum class OverlayLevel(val level: Int, val label: String) {
    OFF(0, "Off"),
    FPS_ONLY(1, "1 · FPS"),
    HORIZONTAL_STRIP(2, "2 · Compact Bar"),
    DETAILED(3, "3 · Detailed"),
    FULL_DEV(4, "4 · Full MangoHUD")
}

enum class ScalingFilter(val label: String) {
    LINEAR("Linear"),
    INTEGER("Integer"),
    FSR("FSR 1.0"),
    NIS("NIS Sharp"),
    PIXEL("Pixel")
}

enum class PowerMode(val label: String) {
    BATTERY_SAVER("Battery Saver"),
    STANDARD("Standard"),
    HIGH_PERFORMANCE("High Performance")
}

enum class FanMode(val label: String) {
    OFF("Off"),
    QUIET("Quiet"),
    SMART("Smart"),
    SPORT("Sport")
}

enum class ControllerLayout(val label: String) {
    XBOX("Xbox (A Confirm / B Back)"),
    NINTENDO("Nintendo (B Confirm / A Back)")
}

enum class AudioTheme(val id: Int, val label: String) {
    STEAMOS_DECK(0, "SteamOS Deck"),
    OLED_MINIMAL(1, "OLED Minimal"),
    RETRO_CHIME(2, "Retro Chime")
}

enum class BootSplashStyle(
    val label: String,
    val accentHex: Long,
    val defaultSubtitle: String,
    val description: String
) {
    STEAMOS_PRISM("SteamOS Deck Prism", 0xFF1A9FFFL, "RETROID POCKET FLIP 2 · STEAMOS UI", "Concentric Deck shockwaves & prism ring"),
    FLIP_CLAMSHELL("FlipOS Clamshell", 0xFF38BDF8L, "FLIPOS NATIVE v4 · RUST ENGINE", "Dual hinged OLED arcs unfolding"),
    CRT_PHOSPHOR("CRT Arcade Phosphor", 0xFF34D399L, "ARCADE PHOSPHOR · 60HZ OLED", "Retro emerald scanlines & radar sweep"),
    CYBER_ORBIT("Cyberpunk Orbit", 0xFFC084FCL, "SNAPDRAGON NATIVE · HIGH PERF", "Dual neon magenta/cyan energy orbits"),
    EMBER_HALO("OLED Ember Halo", 0xFFF59E0BL, "CLAMSHELL WAKE · FLIPOS", "Warm solar ember corona bloom")
}

enum class DesktopWallpaperStyle(val label: String) {
    STEAMOS_PRISM("SteamOS 3 Prism"),
    BREEZE_DARK("KDE Breeze Dark"),
    OLED_NEBULA("OLED Nebula"),
    CYBER_GRID("Synthwave Grid"),
    PURE_OLED("Pure OLED Black")
}

enum class StickRgbEffect(val label: String) {
    STATIC("Static"),
    BREATHING("Breathing"),
    RAINBOW("Rainbow"),
    PULSE("Pulse"),
    OFF("Off")
}

enum class DesktopTrayPopup {
    NONE,
    WIFI,
    BLUETOOTH,
    BATTERY,
    AUDIO,
    NOTIFICATIONS
}

enum class NavCommand {
    UP, DOWN, LEFT, RIGHT,
    CONFIRM, BACK, SECONDARY, SEARCH,
    LB, RB,
    STEAM_MENU, QUICK_ACCESS, POWER_MENU, CHORD_GUIDE
}

enum class DesktopAppId(val title: String) {
    DOLPHIN("Dolphin — File Manager"),
    KONSOLE("Konsole — Terminal"),
    SYSTEM_MONITOR("System Monitor"),
    APP_LAUNCHER("Discover — Apps & Games"),
    GAMEPAD_TESTER("Gamepad Diagnostic"),
    SYSTEM_SETTINGS("System Settings"),
    KATE_NOTES("Kate — Text Editor")
}

data class PerGameProfile(
    val useCustom: Boolean = false,
    val powerMode: PowerMode = PowerMode.STANDARD,
    val fanMode: FanMode = FanMode.SMART,
    val fpsCap: Int = 60,
    val scalingFilter: ScalingFilter = ScalingFilter.LINEAR,
    val halfRateShading: Boolean = false
)

data class GameApp(
    val packageName: String,
    val title: String,
    val category: AppCategory,
    val platform: String,
    val versionName: String,
    val sizeMb: Int,
    val accentColor: Color,
    val isSystem: Boolean = false,
    val favorite: Boolean = false,
    val pinnedToDesktop: Boolean = false,
    val playtimeMinutes: Int = 0,
    val lastPlayedEpochMs: Long = 0L,
    val profile: PerGameProfile = PerGameProfile(),
    val icon: ImageBitmap? = null
)

data class SystemNotification(
    val id: Long,
    val title: String,
    val body: String,
    val category: String,
    val timeLabel: String,
    val unread: Boolean = true
)

data class StorageVolumeStats(
    val label: String,
    val path: String,
    val totalGb: Float,
    val usedGb: Float,
    val freeGb: Float,
    val available: Boolean = true
)

data class LiveTelemetry(
    val cpuPercent: Float = 0f,
    val cpuMhz: Int = 0,
    val clusterMhz: List<Int> = emptyList(),
    val gpuPercent: Float = 0f,
    val gpuMhz: Int = 0,
    val socTempC: Float = 0f,
    val ramTotalMb: Long = 0L,
    val ramUsedMb: Long = 0L,
    val ramAvailableMb: Long = 0L,
    val uptimeSecs: Long = 0L,
    val kernelVersion: String = "Linux",
    val rustEngineActive: Boolean = false
)

data class HardwareProbe(
    val hasRoot: Boolean = false,
    val fanNodes: List<String> = emptyList(),
    val ledNodes: List<String> = emptyList(),
    val cpuNodes: List<String> = emptyList(),
    val gpuNodes: List<String> = emptyList(),
    val fanWritable: Boolean = false,
    val ledWritable: Boolean = false,
    val powerWritable: Boolean = false,
    val hasRetroidSettings: Boolean = false,
    val retroidPackage: String = ""
)

data class ControlFeedback(
    val applied: Boolean = false,
    val writable: Boolean = false,
    val hasRoot: Boolean = false,
    val path: String = "",
    val message: String = ""
)

data class BatteryInfo(
    val level: Int = 100,
    val charging: Boolean = false,
    val tempC: Float = 0f,
    val voltageMv: Int = 0,
    val statusLabel: String = "On Battery"
)

data class BluetoothDeviceInfo(
    val name: String,
    val address: String,
    val kind: String,
    val connected: Boolean
)

data class NetworkInfo(
    val online: Boolean = false,
    val wifiEnabled: Boolean = false,
    val wifiConnected: Boolean = false,
    val ssid: String = "",
    val ipAddress: String = "",
    val signalBars: Int = 0,
    val linkSpeedMbps: Int = 0,
    val band: String = "",
    val hasLocationPermission: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val hasBluetoothPermission: Boolean = false,
    val bluetoothDevices: List<BluetoothDeviceInfo> = emptyList()
)

data class FlipSettings(
    val userName: String = "Flip 2 Player",
    val oledPureBlack: Boolean = false,
    val brightnessPercent: Int = 82,
    val volumePercent: Int = 70,
    val muted: Boolean = false,
    val uiSoundsEnabled: Boolean = true,
    val audioTheme: AudioTheme = AudioTheme.STEAMOS_DECK,
    val nightMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val hapticStrength: Int = 80,
    val overlayLevel: OverlayLevel = OverlayLevel.HORIZONTAL_STRIP,
    val frameLimitFps: Int = 60,
    val scalingFilter: ScalingFilter = ScalingFilter.LINEAR,
    val allowTearing: Boolean = false,
    val halfRateShading: Boolean = false,
    val advancedPerfView: Boolean = true,
    val powerMode: PowerMode = PowerMode.STANDARD,
    val fanMode: FanMode = FanMode.SMART,
    val manualFanEnabled: Boolean = false,
    val manualFanPercent: Int = 55,
    val cpuClockPresetMhz: Int = 2841,
    val gpuClockPresetMhz: Int = 0,
    val stickLedOff: Boolean = false,
    val stickRgbEffect: StickRgbEffect = StickRgbEffect.STATIC,
    val stickLedHex: String = "#1A9FFF",
    val stickLedBrightness: Int = 80,
    val controllerLayout: ControllerLayout = ControllerLayout.XBOX,
    val deadzonePercent: Int = 15,
    val desktopCursorSpeed: Float = 1.0f,
    val desktopWallpaper: DesktopWallpaperStyle = DesktopWallpaperStyle.STEAMOS_PRISM,
    val desktopShowWidgets: Boolean = true,
    val forceLandscape: Boolean = true,
    val playBootSplash: Boolean = true,
    val playWakeSplash: Boolean = true,
    val bootSplashStyle: BootSplashStyle = BootSplashStyle.STEAMOS_PRISM,
    val customBootTitle: String = "FlipOS",
    val customBootSubtitle: String = "",
    val customBootAccentHex: String = "",
    val bootDurationMs: Int = 1800,
    val sleepShowBattery: Boolean = true,
    val sleepShowNetwork: Boolean = true,
    val sleepBurnInShift: Boolean = true,
    val lockPinEnabled: Boolean = false,
    val lockPinCode: String = "1234",
    val use24HourClock: Boolean = false
)

data class GamepadDiagnosticState(
    val controllerName: String = "Waiting for controller input",
    val pressedButtons: Set<String> = emptySet(),
    val leftStickX: Float = 0f,
    val leftStickY: Float = 0f,
    val rightStickX: Float = 0f,
    val rightStickY: Float = 0f,
    val l2Trigger: Float = 0f,
    val r2Trigger: Float = 0f,
    val lastEventLabel: String = "Press any button or move sticks"
)

data class FileEntry(
    val name: String,
    val path: String,
    val isDir: Boolean,
    val sizeBytes: Long,
    val romTag: String
)

data class DirListing(
    val path: String = "/storage/emulated/0",
    val parent: String = "/storage/emulated",
    val readable: Boolean = true,
    val error: String = "",
    val entries: List<FileEntry> = emptyList()
)

data class DesktopWindowState(
    val appId: DesktopAppId,
    val offsetX: Float,
    val offsetY: Float,
    val widthDp: Float,
    val heightDp: Float,
    val minimized: Boolean = false,
    val maximized: Boolean = false,
    val zIndex: Int = 1
)

data class TerminalEntry(
    val command: String,
    val output: String
)

data class DesktopCursorState(
    val xPx: Float = 420f,
    val yPx: Float = 240f,
    val visible: Boolean = false,
    val pressing: Boolean = false
)

data class DesktopContextMenuState(
    val visible: Boolean = false,
    val xDp: Float = 160f,
    val yDp: Float = 120f
)
