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
    GAME_DETAIL,
    SETTINGS
}

enum class LibraryTab(val label: String) {
    ALL("All Games & Apps"),
    FAVORITES("Favorites"),
    EMULATORS("Emulators"),
    STREAMING("Streaming"),
    APPS("Android Apps")
}

enum class QuickAccessTab(val label: String) {
    QUICK("Quick Settings"),
    PERFORMANCE("Performance"),
    CONTROLLER("Controller & RGB"),
    HARDWARE("System Probe")
}

enum class SettingsCategory(val label: String) {
    GENERAL("General"),
    DISPLAY("Display & Boot"),
    AUDIO("Audio & Haptics"),
    CONTROLLER("Controller"),
    NETWORK("Internet & Bluetooth"),
    HARDWARE("Hardware & Root"),
    SYSTEM("System & Launcher")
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
    SIZE("Size")
}

enum class OverlayLevel(val level: Int, val label: String) {
    OFF(0, "Off"),
    MINIMAL(1, "Minimal"),
    COMPACT(2, "Compact"),
    FULL(3, "Full MangoHUD")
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

enum class BootSplashStyle(val label: String, val accentHex: Long, val subtitle: String) {
    STEAMOS_BLUE("SteamOS Deck Blue", 0xFF1A9FFFL, "RETROID POCKET FLIP 2 · GAMING MODE"),
    OLED_EMERALD("CRT Arcade Phosphor", 0xFF34D399L, "RUST NATIVE ENGINE · 60HZ OLED"),
    EMBER_HALO("OLED Ember Halo", 0xFFF59E0BL, "CLAMSHELL WAKE · FLIPOS NATIVE")
}

enum class NavCommand {
    UP, DOWN, LEFT, RIGHT,
    CONFIRM, BACK, SECONDARY, SEARCH,
    LB, RB,
    STEAM_MENU, QUICK_ACCESS, POWER_MENU
}

enum class DesktopAppId(val title: String) {
    DOLPHIN("Dolphin — File Manager"),
    KONSOLE("Konsole — Terminal"),
    SYSTEM_MONITOR("System Monitor (Rust Core)"),
    APP_LAUNCHER("Discover — Apps & Games"),
    GAMEPAD_TESTER("Gamepad Diagnostic"),
    SYSTEM_SETTINGS("System Settings"),
    KATE_NOTES("Kate — Notes & Configs")
}

data class PerGameProfile(
    val useCustom: Boolean = false,
    val powerMode: PowerMode = PowerMode.STANDARD,
    val fanMode: FanMode = FanMode.SMART,
    val fpsCap: Int = 60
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
    val playtimeMinutes: Int = 0,
    val lastPlayedEpochMs: Long = 0L,
    val profile: PerGameProfile = PerGameProfile(),
    val icon: ImageBitmap? = null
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
    val voltageMv: Int = 0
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
    val bluetoothEnabled: Boolean = false,
    val bluetoothDeviceCount: Int = 0
)

data class FlipSettings(
    val userName: String = "Flip 2 Player",
    val brightnessPercent: Int = 82,
    val volumePercent: Int = 70,
    val muted: Boolean = false,
    val uiSoundsEnabled: Boolean = true,
    val audioTheme: AudioTheme = AudioTheme.STEAMOS_DECK,
    val nightMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val hapticStrength: Int = 80,
    val overlayLevel: OverlayLevel = OverlayLevel.COMPACT,
    val powerMode: PowerMode = PowerMode.STANDARD,
    val fanMode: FanMode = FanMode.SMART,
    val manualFanEnabled: Boolean = false,
    val manualFanPercent: Int = 55,
    val cpuClockPresetMhz: Int = 2841,
    val gpuClockPresetMhz: Int = 0,
    val stickLedOff: Boolean = false,
    val stickLedHex: String = "#1A9FFF",
    val stickLedBrightness: Int = 80,
    val controllerLayout: ControllerLayout = ControllerLayout.XBOX,
    val deadzonePercent: Int = 16,
    val forceLandscape: Boolean = true,
    val playBootSplash: Boolean = true,
    val bootSplashStyle: BootSplashStyle = BootSplashStyle.STEAMOS_BLUE,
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
