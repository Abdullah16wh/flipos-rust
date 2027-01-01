package com.flipos.nativeos

import android.os.Bundle
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.lifecycle.lifecycleScope
import com.flipos.nativeos.model.*
import com.flipos.nativeos.state.FlipOsViewModel
import com.flipos.nativeos.ui.components.*
import com.flipos.nativeos.ui.screens.*
import com.flipos.nativeos.ui.theme.SteamColors
import com.flipos.nativeos.ui.theme.SteamOsTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    private val vm: FlipOsViewModel by viewModels()
    private var lastAxisNavMs = 0L

    @Volatile private var joyLX = 0f
    @Volatile private var joyLY = 0f
    @Volatile private var joyRY = 0f
    private var cursorX = 520f
    private var cursorY = 280f
    private var cursorVisible = false
    private var cursorDownActive = false
    private var cursorDownTime = 0L

    private val bootLogoPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            vm.importCustomBootImage(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullscreen()
        vm.attachActivity(this)
        startDesktopJoystickCursorLoop()

        setContent {
            SteamOsTheme {
                FlipOsRoot(
                    vm = vm,
                    onPickCustomBootImage = { bootLogoPicker.launch("image/*") }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        vm.attachActivity(this)
        vm.refreshNetworkNow()
    }

    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun startDesktopJoystickCursorLoop() {
        lifecycleScope.launch {
            var scrollTick = 0
            while (isActive) {
                delay(16L)
                val st = vm.uiState.value
                if (st.osMode != OsMode.DESKTOP || st.sleeping || st.bootSplashVisible || st.lockScreenVisible) {
                    if (cursorDownActive) releaseSyntheticTouch()
                    continue
                }
                val view = window.decorView
                val maxW = view.width.coerceAtLeast(1).toFloat()
                val maxH = view.height.coerceAtLeast(1).toFloat()
                val speed = 13.5f * resources.displayMetrics.density * st.settings.desktopCursorSpeed

                val lx = joyLX
                val ly = joyLY
                val ry = joyRY

                if (abs(lx) > 0.01f || abs(ly) > 0.01f) {
                    if (!cursorVisible) {
                        cursorX = maxW * 0.5f
                        cursorY = maxH * 0.5f
                        cursorVisible = true
                    }
                    cursorX = (cursorX + lx * speed).coerceIn(4f, maxW - 4f)
                    cursorY = (cursorY + ly * speed).coerceIn(4f, maxH - 4f)
                    vm.updateDesktopCursor(cursorX, cursorY, visible = true, pressing = cursorDownActive)

                    if (cursorDownActive) {
                        dispatchSyntheticTouch(MotionEvent.ACTION_MOVE, cursorX, cursorY)
                    }
                }

                if (abs(ry) > 0.25f) {
                    scrollTick++
                    if (scrollTick % 2 == 0) {
                        dispatchSyntheticScroll(cursorX, cursorY, -ry * 1.45f)
                    }
                }
            }
        }
    }

    private fun pressSyntheticTouch() {
        val view = window.decorView
        if (!cursorVisible) {
            cursorX = view.width.coerceAtLeast(1) * 0.5f
            cursorY = view.height.coerceAtLeast(1) * 0.5f
            cursorVisible = true
        }
        cursorDownTime = SystemClock.uptimeMillis()
        cursorDownActive = true
        vm.updateDesktopCursor(cursorX, cursorY, visible = true, pressing = true)
        dispatchSyntheticTouch(MotionEvent.ACTION_DOWN, cursorX, cursorY)
    }

    private fun releaseSyntheticTouch() {
        if (!cursorDownActive) return
        cursorDownActive = false
        vm.updateDesktopCursor(cursorX, cursorY, visible = cursorVisible, pressing = false)
        dispatchSyntheticTouch(MotionEvent.ACTION_UP, cursorX, cursorY)
    }

    private fun dispatchSyntheticTouch(action: Int, x: Float, y: Float) {
        val now = SystemClock.uptimeMillis()
        val ev = MotionEvent.obtain(
            if (action == MotionEvent.ACTION_DOWN) now else cursorDownTime,
            now, action, x, y, 0
        )
        ev.source = InputDevice.SOURCE_TOUCHSCREEN
        try {
            window.decorView.dispatchTouchEvent(ev)
        } finally {
            ev.recycle()
        }
    }

    private fun dispatchSyntheticScroll(x: Float, y: Float, vScroll: Float) {
        val now = SystemClock.uptimeMillis()
        val props = arrayOf(MotionEvent.PointerProperties().apply {
            id = 0
            toolType = MotionEvent.TOOL_TYPE_MOUSE
        })
        val coords = arrayOf(MotionEvent.PointerCoords().apply {
            this.x = x
            this.y = y
            setAxisValue(MotionEvent.AXIS_VSCROLL, vScroll)
        })
        val ev = MotionEvent.obtain(
            now, now, MotionEvent.ACTION_SCROLL,
            1, props, coords, 0, 0, 1f, 1f, 0, 0,
            InputDevice.SOURCE_MOUSE, 0
        )
        try {
            window.decorView.dispatchGenericMotionEvent(ev)
        } finally {
            ev.recycle()
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        val deviceName = event.device?.name ?: "Gamepad"
        val keyLabel = KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_")
        val st = vm.uiState.value

        if (event.action == KeyEvent.ACTION_DOWN) {
            vm.updateGamepadState {
                it.copy(
                    controllerName = deviceName,
                    pressedButtons = it.pressedButtons + keyLabel,
                    lastEventLabel = "DOWN: $keyLabel"
                )
            }

            if (st.osMode == OsMode.DESKTOP && !st.sleeping && !st.bootSplashVisible && !st.lockScreenVisible) {
                val nintendo = st.settings.controllerLayout == ControllerLayout.NINTENDO
                val isClickBtn = (if (nintendo) code == KeyEvent.KEYCODE_BUTTON_B else code == KeyEvent.KEYCODE_BUTTON_A) ||
                    code == KeyEvent.KEYCODE_BUTTON_R2 ||
                    code == KeyEvent.KEYCODE_BUTTON_THUMBL ||
                    code == KeyEvent.KEYCODE_DPAD_CENTER
                if (isClickBtn) {
                    if (event.repeatCount == 0) pressSyntheticTouch()
                    return true
                }
                if (code == KeyEvent.KEYCODE_BUTTON_X && event.repeatCount == 0) {
                    val dens = resources.displayMetrics.density.coerceAtLeast(1f)
                    vm.showDesktopContextMenu(cursorX / dens, cursorY / dens)
                    return true
                }
                val step = 28f * resources.displayMetrics.density
                val maxW = window.decorView.width.coerceAtLeast(1).toFloat()
                val maxH = window.decorView.height.coerceAtLeast(1).toFloat()
                when (code) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        cursorVisible = true
                        cursorX = (cursorX - step).coerceIn(4f, maxW - 4f)
                        vm.updateDesktopCursor(cursorX, cursorY, true, cursorDownActive)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        cursorVisible = true
                        cursorX = (cursorX + step).coerceIn(4f, maxW - 4f)
                        vm.updateDesktopCursor(cursorX, cursorY, true, cursorDownActive)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        cursorVisible = true
                        cursorY = (cursorY - step).coerceIn(4f, maxH - 4f)
                        vm.updateDesktopCursor(cursorX, cursorY, true, cursorDownActive)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        cursorVisible = true
                        cursorY = (cursorY + step).coerceIn(4f, maxH - 4f)
                        vm.updateDesktopCursor(cursorX, cursorY, true, cursorDownActive)
                        return true
                    }
                }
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
            if (st.osMode == OsMode.DESKTOP) {
                val nintendo = st.settings.controllerLayout == ControllerLayout.NINTENDO
                val isClickBtn = (if (nintendo) code == KeyEvent.KEYCODE_BUTTON_B else code == KeyEvent.KEYCODE_BUTTON_A) ||
                    code == KeyEvent.KEYCODE_BUTTON_R2 ||
                    code == KeyEvent.KEYCODE_BUTTON_THUMBL ||
                    code == KeyEvent.KEYCODE_DPAD_CENTER
                if (isClickBtn) {
                    releaseSyntheticTouch()
                    return true
                }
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

            joyLX = clx
            joyLY = cly
            joyRY = cry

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

            if (vm.uiState.value.osMode == OsMode.GAMING) {
                val now = SystemClock.uptimeMillis()
                if (now - lastAxisNavMs >= 175L) {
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
fun FlipOsRoot(
    vm: FlipOsViewModel,
    onPickCustomBootImage: () -> Unit
) {
    val state by vm.uiState.collectAsState()
    val canvasBg = if (state.settings.oledPureBlack) SteamColors.OledBlack else SteamColors.DeckCanvas

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        if (state.osMode == OsMode.DESKTOP) {
            DesktopModeScreen(
                state = state,
                onReturnToGamingMode = vm::returnToGamingMode,
                onSleep = vm::enterSleepMode,
                onRestartUi = vm::restartUiWithSplash,
                onOpenWindow = vm::openDesktopApp,
                onCloseWindow = vm::closeDesktopWindow,
                onMinimizeWindow = vm::minimizeDesktopWindow,
                onToggleMaximizeWindow = vm::toggleMaximizeDesktopWindow,
                onFocusWindow = vm::focusDesktopWindow,
                onDragWindow = vm::dragDesktopWindow,
                onResizeWindow = vm::resizeDesktopWindow,
                onToggleKickoff = vm::toggleKickoffMenu,
                onToggleTrayPopup = vm::toggleDesktopTrayPopup,
                onShowContextMenu = vm::showDesktopContextMenu,
                onHideContextMenu = vm::hideDesktopContextMenu,
                onClearNotifications = vm::clearNotifications,
                onNavigateDir = vm::loadDirectory,
                onRunTerminal = vm::runTerminalCommand,
                onUpdateNotes = vm::updateDesktopNotes,
                onLaunchApp = vm::launchApp,
                onTogglePinApp = vm::togglePinToDesktop,
                onUpdateSettings = vm::updateSettings,
                onRequestPermissions = vm::requestPermissions,
                onRefreshNetwork = vm::refreshNetworkNow,
                onOpenPanel = vm.hardware::openSystemPanel,
                onOpenRetroid = { vm.hardware.openRetroidHandheldSettings(it) },
                onOpenStoragePermission = vm.hardware::openAllFilesAccessSettings,
                onTestHaptic = { vm.haptic("heavy") }
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                TopStatusBar(
                    state = state,
                    onNavigate = { vm.navigate(it) },
                    onOpenSteamMenu = { vm.toggleSystemMenu() },
                    onOpenQuickAccess = { vm.toggleQuickAccess(true, it) },
                    onToggleSearch = { vm.setSearchOpen(!state.searchOpen) },
                    onSearchChange = vm::setSearchQuery
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AnimatedContent(
                        targetState = state.route,
                        transitionSpec = {
                            (fadeIn(tween(190)) + scaleIn(initialScale = 0.985f, animationSpec = tween(190))) togetherWith
                                fadeOut(tween(140))
                        },
                        label = "routeAnim"
                    ) { currentRoute ->
                        when (currentRoute) {
                            MainRoute.HOME -> HomeScreen(
                                state = state,
                                onFocusIndex = vm::setFocusHome,
                                onOpenGame = vm::openGameDetail,
                                onLaunchGame = vm::launchApp,
                                onOpenLibraryTab = { tab ->
                                    vm.setLibraryTab(tab)
                                    vm.navigate(MainRoute.LIBRARY)
                                },
                                onNavigate = { r, cat -> vm.navigate(r, cat) },
                                onSwitchDesktop = vm::switchToDesktopMode,
                                onOpenChordGuide = { vm.setChordGuideOpen(true) },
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
                            MainRoute.COLLECTIONS -> CollectionsScreen(
                                state = state,
                                onOpenLibraryTab = { tab ->
                                    vm.setLibraryTab(tab)
                                    vm.navigate(MainRoute.LIBRARY)
                                },
                                onOpenEmulatorPlatform = { plat ->
                                    vm.setLibraryTab(LibraryTab.EMULATORS)
                                    vm.setLibraryPlatformFilter(plat)
                                    vm.navigate(MainRoute.LIBRARY)
                                }
                            )
                            MainRoute.MEDIA -> MediaBootScreen(
                                state = state,
                                onSelectBootStyle = { st -> vm.updateSettings { it.copy(bootSplashStyle = st, customBootAccentHex = "") } },
                                onPreviewBoot = { vm.previewBootSplash(false) },
                                onPickCustomImage = onPickCustomBootImage,
                                onClearCustomImage = vm::clearCustomBootImage
                            )
                            MainRoute.STORAGE -> StorageManagerScreen(
                                state = state,
                                onRefresh = vm::refreshStorage,
                                onOpenGame = vm::openGameDetail,
                                onOpenAndroidStorage = { vm.hardware.openSystemPanel("storage") }
                            )
                            MainRoute.GAME_DETAIL -> {
                                val game = state.selectedGame
                                if (game != null) {
                                    GameDetailScreen(
                                        game = game,
                                        state = state,
                                        onTabChange = vm::setGameDetailTab,
                                        onBack = { vm.navigate(state.previousRoute) },
                                        onPlay = { vm.launchApp(game) },
                                        onToggleFavorite = { vm.toggleFavorite(game.packageName) },
                                        onTogglePinDesktop = { vm.togglePinToDesktop(game.packageName) },
                                        onUpdateProfile = { vm.updateGameProfile(game.packageName, it) },
                                        onOpenAndroidAppInfo = { vm.hardware.openAppInfo(game.packageName) }
                                    )
                                }
                            }
                            MainRoute.SETTINGS -> SettingsScreen(
                                state = state,
                                onSelectCategory = vm::setSettingsCategory,
                                onUpdateSettings = vm::updateSettings,
                                onPreviewBootSplash = { wake -> vm.previewBootSplash(wake) },
                                onPickCustomBootImage = onPickCustomBootImage,
                                onClearCustomBootImage = vm::clearCustomBootImage,
                                onTestSleepMode = vm::enterSleepMode,
                                onClearNotifications = vm::clearNotifications,
                                onRefreshStorage = vm::refreshStorage,
                                onOpenGame = vm::openGameDetail,
                                onRequestPermissions = vm::requestPermissions,
                                onOpenPanel = vm.hardware::openSystemPanel,
                                onOpenRetroid = { vm.hardware.openRetroidHandheldSettings(it) },
                                onOpenDefaultLauncher = vm.hardware::openDefaultHomeChooser,
                                onOpenStoragePermission = vm.hardware::openAllFilesAccessSettings,
                                onRecheckProbe = { vm.probeHardware(true) },
                                onSwitchDesktop = vm::switchToDesktopMode
                            )
                        }
                    }

                    PerformanceOverlayHud(
                        state = state,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 10.dp, top = 6.dp)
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
                state = state,
                onClose = { vm.toggleSystemMenu(false) },
                onFocusIndex = vm::setSystemMenuFocus,
                onActivateIndex = vm::activateSystemMenuIndex
            )

            QuickAccessDrawer(
                state = state,
                onClose = { vm.toggleQuickAccess(false) },
                onTabChange = vm::setQuickAccessTab,
                onUpdateSettings = vm::updateSettings,
                onClearNotifications = vm::clearNotifications,
                onExpandShade = {
                    vm.toggleQuickAccess(false)
                    if (!vm.hardware.expandQuickSettings()) {
                        vm.showToast("Swipe down from the top edge for Retroid Quick Settings")
                    }
                },
                onOpenPanel = vm.hardware::openSystemPanel,
                onOpenRetroid = { vm.hardware.openRetroidHandheldSettings(it) },
                onRequestPermissions = vm::requestPermissions,
                onRefreshNetwork = vm::refreshNetworkNow,
                onRecheckProbe = { vm.probeHardware(true) },
                onPreviewBootSplash = {
                    vm.toggleQuickAccess(false)
                    vm.previewBootSplash(false)
                },
                onOpenChordGuide = { vm.setChordGuideOpen(true) },
                onTestHaptic = { vm.haptic("heavy") },
                onSleep = vm::enterSleepMode,
                onRestartUi = vm::restartUiWithSplash,
                onSwitchDesktop = vm::switchToDesktopMode
            )
        }

        if (state.settings.nightMode) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0x16FF9800)))
        }

        if (state.chordGuideOpen) {
            ChordGuideOverlay(onDismiss = { vm.setChordGuideOpen(false) })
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
                    .padding(bottom = 54.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xF5171D25))
                    .border(1.dp, SteamColors.SteamBlue, RoundedCornerShape(3.dp))
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(msg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        if (state.sleeping) {
            SleepScreenOverlay(state = state, onWake = vm::wakeFromSleep)
        }

        if (state.lockScreenVisible && !state.sleeping && !state.bootSplashVisible) {
            LockScreenOverlay(
                userName = state.settings.userName,
                hasError = state.lockPinError,
                onSubmitPin = vm::submitLockPin,
                onClearError = vm::clearLockPinError
            )
        }

        if (state.bootSplashVisible) {
            BootSplashOverlay(
                settings = state.settings,
                customImage = state.customBootImage,
                wakeMode = state.bootIsWakeMode,
                onSkip = vm::dismissBootSplash
            )
        }
    }
}
