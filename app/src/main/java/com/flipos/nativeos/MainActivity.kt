package com.flipos.nativeos

import android.os.Bundle
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.flipos.nativeos.model.*
import com.flipos.nativeos.state.FlipOsViewModel
import com.flipos.nativeos.ui.components.*
import com.flipos.nativeos.ui.screens.*
import com.flipos.nativeos.ui.theme.SteamColors
import com.flipos.nativeos.ui.theme.SteamOsTheme
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    private val vm: FlipOsViewModel by viewModels()
    private var lastAxisNavMs = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullscreen()
        vm.attachActivity(this)

        setContent {
            SteamOsTheme {
                FlipOsRoot(vm = vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        vm.attachActivity(this)
    }

    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        val deviceName = event.device?.name ?: "Gamepad"
        val keyLabel = KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_")

        if (event.action == KeyEvent.ACTION_DOWN) {
            vm.updateGamepadState {
                it.copy(
                    controllerName = deviceName,
                    pressedButtons = it.pressedButtons + keyLabel,
                    lastEventLabel = "DOWN: $keyLabel"
                )
            }
            val cmd = mapKeyCodeToNav(code)
            if (cmd != null) {
                vm.handleNavCommand(cmd)
                return true
            }
        } else if (event.action == KeyEvent.ACTION_UP) {
            vm.updateGamepadState {
                it.copy(
                    pressedButtons = it.pressedButtons - keyLabel,
                    lastEventLabel = "UP: $keyLabel"
                )
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if ((event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK &&
            event.action == MotionEvent.ACTION_MOVE
        ) {
            val lx = event.getAxisValue(MotionEvent.AXIS_X)
            val ly = event.getAxisValue(MotionEvent.AXIS_Y)
            val rx = event.getAxisValue(MotionEvent.AXIS_Z)
            val ry = event.getAxisValue(MotionEvent.AXIS_RZ)
            val l2 = event.getAxisValue(MotionEvent.AXIS_LTRIGGER)
                .coerceAtLeast(event.getAxisValue(MotionEvent.AXIS_BRAKE))
            val r2 = event.getAxisValue(MotionEvent.AXIS_RTRIGGER)
                .coerceAtLeast(event.getAxisValue(MotionEvent.AXIS_GAS))
            val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)

            val dz = (vm.uiState.value.settings.deadzonePercent / 100f).coerceIn(0.08f, 0.4f)
            val clx = if (abs(lx) < dz) 0f else lx
            val cly = if (abs(ly) < dz) 0f else ly
            val crx = if (abs(rx) < dz) 0f else rx
            val cry = if (abs(ry) < dz) 0f else ry

            vm.updateGamepadState {
                it.copy(
                    controllerName = event.device?.name ?: it.controllerName,
                    leftStickX = clx,
                    leftStickY = cly,
                    rightStickX = crx,
                    rightStickY = cry,
                    l2Trigger = l2,
                    r2Trigger = r2
                )
            }

            val now = SystemClock.uptimeMillis()
            if (now - lastAxisNavMs >= 180L) {
                val navX = if (abs(hatX) > 0.5f) hatX else clx
                val navY = if (abs(hatY) > 0.5f) hatY else cly
                val cmd = when {
                    navX > 0.55f -> NavCommand.RIGHT
                    navX < -0.55f -> NavCommand.LEFT
                    navY > 0.55f -> NavCommand.DOWN
                    navY < -0.55f -> NavCommand.UP
                    else -> null
                }
                if (cmd != null) {
                    lastAxisNavMs = now
                    vm.handleNavCommand(cmd)
                }
            }
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    private fun mapKeyCodeToNav(code: Int): NavCommand? {
        val nintendo = vm.uiState.value.settings.controllerLayout == ControllerLayout.NINTENDO
        return when (code) {
            KeyEvent.KEYCODE_DPAD_UP -> NavCommand.UP
            KeyEvent.KEYCODE_DPAD_DOWN -> NavCommand.DOWN
            KeyEvent.KEYCODE_DPAD_LEFT -> NavCommand.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> NavCommand.RIGHT
            KeyEvent.KEYCODE_BUTTON_A -> if (nintendo) NavCommand.BACK else NavCommand.CONFIRM
            KeyEvent.KEYCODE_BUTTON_B -> if (nintendo) NavCommand.CONFIRM else NavCommand.BACK
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_CENTER -> NavCommand.CONFIRM
            KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE -> NavCommand.BACK
            KeyEvent.KEYCODE_BUTTON_X -> NavCommand.SECONDARY
            KeyEvent.KEYCODE_BUTTON_Y -> NavCommand.SEARCH
            KeyEvent.KEYCODE_BUTTON_L1 -> NavCommand.LB
            KeyEvent.KEYCODE_BUTTON_R1 -> NavCommand.RB
            KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_MENU -> NavCommand.STEAM_MENU
            KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_BUTTON_MODE -> NavCommand.QUICK_ACCESS
            else -> null
        }
    }
}

@Composable
fun FlipOsRoot(vm: FlipOsViewModel) {
    val state by vm.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SteamColors.OledBlack)
    ) {
        if (state.osMode == OsMode.DESKTOP) {
            DesktopModeScreen(
                state = state,
                onReturnToGamingMode = vm::returnToGamingMode,
                onOpenWindow = vm::openDesktopApp,
                onCloseWindow = vm::closeDesktopWindow,
                onMinimizeWindow = vm::minimizeDesktopWindow,
                onToggleMaximizeWindow = vm::toggleMaximizeDesktopWindow,
                onFocusWindow = vm::focusDesktopWindow,
                onDragWindow = vm::dragDesktopWindow,
                onToggleKickoff = vm::toggleKickoffMenu,
                onNavigateDir = vm::loadDirectory,
                onRunTerminal = vm::runTerminalCommand,
                onUpdateNotes = vm::updateDesktopNotes,
                onLaunchApp = vm::launchApp,
                onUpdateSettings = vm::updateSettings,
                onOpenPanel = vm.hardware::openSystemPanel,
                onOpenRetroid = { vm.hardware.openRetroidHandheldSettings(it) },
                onOpenStoragePermission = vm.hardware::openAllFilesAccessSettings,
                onTestHaptic = { vm.haptic("heavy") }
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                TopStatusBar(
                    state = state,
                    onNavigate = vm::navigate,
                    onOpenQuickAccess = { vm.toggleQuickAccess(true, it) },
                    onToggleSearch = { vm.setSearchOpen(!state.searchOpen) },
                    onSearchChange = vm::setSearchQuery
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (state.route) {
                        MainRoute.HOME -> HomeScreen(
                            state = state,
                            onFocusIndex = vm::setFocusHome,
                            onOpenGame = vm::openGameDetail,
                            onLaunchGame = vm::launchApp,
                            onOpenLibraryTab = { tab ->
                                vm.setLibraryTab(tab)
                                vm.navigate(MainRoute.LIBRARY)
                            },
                            onSwitchDesktop = vm::switchToDesktopMode,
                            onRescan = { vm.refreshInstalledApps(false) }
                        )
                        MainRoute.LIBRARY -> LibraryScreen(
                            state = state,
                            onTabChange = vm::setLibraryTab,
                            onPlatformFilterChange = vm::setLibraryPlatformFilter,
                            onGridColsMeasured = vm::setLibraryGridCols,
                            onCycleSort = vm::cycleLibrarySort,
                            onRescan = { vm.refreshInstalledApps(false) },
                            onFocusIndex = vm::setFocusLibrary,
                            onOpenGame = vm::openGameDetail,
                            onLaunchGame = vm::launchApp
                        )
                        MainRoute.GAME_DETAIL -> {
                            val game = state.selectedGame
                            if (game != null) {
                                GameDetailScreen(
                                    game = game,
                                    onBack = { vm.navigate(state.previousRoute) },
                                    onPlay = { vm.launchApp(game) },
                                    onToggleFavorite = { vm.toggleFavorite(game.packageName) },
                                    onUpdateProfile = { vm.updateGameProfile(game.packageName, it) },
                                    onOpenAndroidAppInfo = { vm.hardware.openAppInfo(game.packageName) }
                                )
                            }
                        }
                        MainRoute.SETTINGS -> SettingsScreen(
                            state = state,
                            onSelectCategory = vm::setSettingsCategory,
                            onUpdateSettings = vm::updateSettings,
                            onPreviewBootSplash = vm::previewBootSplash,
                            onOpenPanel = vm.hardware::openSystemPanel,
                            onOpenRetroid = { vm.hardware.openRetroidHandheldSettings(it) },
                            onOpenDefaultLauncher = vm.hardware::openDefaultHomeChooser,
                            onOpenStoragePermission = vm.hardware::openAllFilesAccessSettings,
                            onRecheckProbe = { vm.probeHardware(true) },
                            onSwitchDesktop = vm::switchToDesktopMode
                        )
                    }

                    PerformanceOverlayHud(
                        level = state.settings.overlayLevel,
                        telemetry = state.telemetry,
                        battery = state.battery,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 14.dp, top = 8.dp)
                    )
                }

                BottomActionBar(
                    state = state,
                    onSteamMenu = { vm.toggleSystemMenu() },
                    onQuickAccess = { vm.toggleQuickAccess() },
                    onPowerMenu = { vm.setPowerMenuOpen(true) },
                    onPrimary = { vm.handleNavCommand(NavCommand.CONFIRM) },
                    onBack = { vm.handleNavCommand(NavCommand.BACK) },
                    onSecondary = { vm.handleNavCommand(NavCommand.SECONDARY) }
                )
            }

            SystemMenuDrawer(
                open = state.systemMenuOpen,
                currentRoute = state.route,
                userName = state.settings.userName,
                rustActive = state.telemetry.rustEngineActive,
                onClose = { vm.toggleSystemMenu(false) },
                onNavigate = vm::navigate,
                onSwitchToDesktop = vm::switchToDesktopMode,
                onRefreshApps = { vm.refreshInstalledApps(false) },
                onPowerMenu = { vm.setPowerMenuOpen(true) }
            )

            QuickAccessDrawer(
                state = state,
                onClose = { vm.toggleQuickAccess(false) },
                onTabChange = vm::setQuickAccessTab,
                onUpdateSettings = vm::updateSettings,
                onExpandShade = {
                    vm.toggleQuickAccess(false)
                    if (!vm.hardware.expandQuickSettings()) {
                        vm.showToast("Swipe down from the top edge for Retroid Quick Settings")
                    }
                },
                onOpenPanel = vm.hardware::openSystemPanel,
                onOpenRetroid = { vm.hardware.openRetroidHandheldSettings(it) },
                onRecheckProbe = { vm.probeHardware(true) },
                onTestHaptic = { vm.haptic("heavy") },
                onSwitchDesktop = vm::switchToDesktopMode
            )
        }

        if (state.settings.nightMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x16FF9800))
            )
        }

        if (state.powerMenuOpen) {
            PowerMenuDialog(
                onDismiss = { vm.setPowerMenuOpen(false) },
                onSleep = vm::enterSleepMode,
                onDesktopMode = vm::switchToDesktopMode,
                onRestartUi = vm::restartUiWithSplash,
                onAndroidSettings = {
                    vm.setPowerMenuOpen(false)
                    vm.hardware.openSystemPanel("settings")
                }
            )
        }

        state.toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 58.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xF2121722))
                    .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(msg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        if (state.sleeping) {
            SleepScreenOverlay(
                use24Hour = state.settings.use24HourClock,
                onWake = vm::wakeFromSleep
            )
        }

        if (state.bootSplashVisible) {
            BootSplashOverlay(
                style = state.settings.bootSplashStyle,
                onSkip = vm::dismissBootSplash
            )
        }
    }
}
