package com.flipos.nativeos.state

import android.app.Activity
import android.app.Application
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flipos.nativeos.model.*
import com.flipos.nativeos.system.AndroidHardwareBridge
import com.flipos.nativeos.system.RustCoreBridge
import com.flipos.nativeos.system.SoundEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.ref.WeakReference

data class FlipOsUiState(
    val osMode: OsMode = OsMode.GAMING,
    val route: MainRoute = MainRoute.HOME,
    val previousRoute: MainRoute = MainRoute.HOME,
    val games: List<GameApp> = emptyList(),
    val scanningApps: Boolean = true,
    val focusedHomeIndex: Int = 0,
    val focusedLibraryIndex: Int = 0,
    val libraryGridCols: Int = 4,
    val libraryTab: LibraryTab = LibraryTab.ALL,
    val libraryPlatformFilter: String = "ALL",
    val librarySort: SortMode = SortMode.RECENT,
    val searchQuery: String = "",
    val searchOpen: Boolean = false,
    val selectedGamePkg: String? = null,
    val settingsCategory: SettingsCategory = SettingsCategory.GENERAL,
    val systemMenuOpen: Boolean = false,
    val systemMenuFocusIdx: Int = 0,
    val quickAccessOpen: Boolean = false,
    val quickAccessTab: QuickAccessTab = QuickAccessTab.QUICK,
    val powerMenuOpen: Boolean = false,
    val sleeping: Boolean = false,
    val bootSplashVisible: Boolean = true,
    val bootIsWakeMode: Boolean = false,
    val customBootImage: ImageBitmap? = null,
    val settings: FlipSettings = FlipSettings(),
    val telemetry: LiveTelemetry = LiveTelemetry(),
    val cpuHistory: List<Float> = listOf(12f, 18f, 15f, 22f, 19f, 24f),
    val tempHistory: List<Float> = listOf(38f, 39f, 39f, 40f, 39f, 40f),
    val hardwareProbe: HardwareProbe = HardwareProbe(),
    val battery: BatteryInfo = BatteryInfo(),
    val network: NetworkInfo = NetworkInfo(),
    val gamepad: GamepadDiagnosticState = GamepadDiagnosticState(),
    val hardwareMessage: String? = null,
    val toastMessage: String? = null,
    // Desktop Mode (KDE Plasma) state
    val desktopWindows: List<DesktopWindowState> = emptyList(),
    val kickoffMenuOpen: Boolean = false,
    val desktopTrayPopup: DesktopTrayPopup = DesktopTrayPopup.NONE,
    val desktopCursor: DesktopCursorState = DesktopCursorState(),
    val desktopListing: DirListing = DirListing(),
    val externalSdPath: String? = null,
    val desktopNotes: String = "",
    val terminalHistory: List<TerminalEntry> = listOf(
        TerminalEntry(
            command = "flipfetch",
            output = "Welcome to FlipOS Native Konsole (Rust + Linux sh). Tap a quick chip or type a command below."
        )
    )
) {
    val selectedGame: GameApp?
        get() = games.firstOrNull { it.packageName == selectedGamePkg } ?: games.firstOrNull()

    val desktopShortcutApps: List<GameApp>
        get() {
            val pinned = games.filter { it.pinnedToDesktop }
            return if (pinned.isNotEmpty()) pinned else games.take(8)
        }

    val availableEmulatorPlatforms: List<String>
        get() = games
            .filter { it.category == AppCategory.EMULATOR }
            .map { it.platform }
            .distinct()
            .sorted()

    val filteredLibraryGames: List<GameApp>
        get() {
            var list = when (libraryTab) {
                LibraryTab.ALL -> games
                LibraryTab.FAVORITES -> games.filter { it.favorite }
                LibraryTab.EMULATORS -> {
                    val emus = games.filter { it.category == AppCategory.EMULATOR }
                    if (libraryPlatformFilter == "ALL") emus else emus.filter { it.platform == libraryPlatformFilter }
                }
                LibraryTab.STREAMING -> games.filter { it.category == AppCategory.STREAMING }
                LibraryTab.APPS -> games.filter { it.category == AppCategory.APP }
            }
            val q = searchQuery.trim().lowercase()
            if (q.isNotEmpty()) {
                list = list.filter {
                    it.title.lowercase().contains(q) ||
                        it.platform.lowercase().contains(q) ||
                        it.packageName.lowercase().contains(q)
                }
            }
            return when (librarySort) {
                SortMode.RECENT -> list.sortedByDescending { it.lastPlayedEpochMs }
                SortMode.ALPHA -> list.sortedBy { it.title.lowercase() }
                SortMode.PLAYTIME -> list.sortedByDescending { it.playtimeMinutes }
                SortMode.SIZE -> list.sortedByDescending { it.sizeMb }
            }
        }
}

class FlipOsViewModel(application: Application) : AndroidViewModel(application) {

    val hardware = AndroidHardwareBridge(application)
    private val sound = SoundEngine()
    private var activityRef: WeakReference<Activity>? = null
    private var nextZIndex = 10

    private val initialSettings = hardware.loadSettings()
    private val _uiState = MutableStateFlow(
        FlipOsUiState(
            settings = initialSettings,
            bootSplashVisible = initialSettings.playBootSplash,
            customBootImage = hardware.loadCustomBootImage(),
            desktopNotes = hardware.loadDesktopNotes(),
            externalSdPath = hardware.detectExternalSdPath()
        )
    )
    val uiState: StateFlow<FlipOsUiState> = _uiState.asStateFlow()

    init {
        refreshInstalledApps(silent = true)
        probeHardware(force = false)
        loadDirectory("/storage/emulated/0")
        startTelemetryLoops()
        if (initialSettings.playBootSplash) {
            playSfx("boot")
            viewModelScope.launch {
                delay(initialSettings.bootDurationMs.toLong())
                _uiState.update { it.copy(bootSplashVisible = false) }
            }
        }
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    fun attachActivity(activity: Activity) {
        activityRef = WeakReference(activity)
        val s = _uiState.value.settings
        hardware.setWindowBrightness(activity, s.brightnessPercent)
        hardware.setOrientation(activity, s.forceLandscape)
    }

    fun requestPermissions() {
        hardware.requestNetworkAndBluetoothPermissions(activityRef?.get())
    }

    fun importCustomBootImage(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val bmp = hardware.saveCustomBootImage(uri)
            withContext(Dispatchers.Main) {
                if (bmp != null) {
                    _uiState.update { it.copy(customBootImage = bmp) }
                    showToast("Custom boot logo saved!")
                } else {
                    showToast("Could not load selected image")
                }
            }
        }
    }

    fun clearCustomBootImage() {
        hardware.clearCustomBootImage()
        _uiState.update { it.copy(customBootImage = null) }
        showToast("Cleared custom boot image")
    }

    private fun startTelemetryLoops() {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val tel = RustCoreBridge.readTelemetry()
                _uiState.update { st ->
                    val nextCpu = (st.cpuHistory + tel.cpuPercent.coerceIn(0f, 100f)).takeLast(28)
                    val nextTemp = (st.tempHistory + (if (tel.socTempC > 0f) tel.socTempC else 40f)).takeLast(28)
                    st.copy(telemetry = tel, cpuHistory = nextCpu, tempHistory = nextTemp)
                }
                delay(1400)
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val bat = hardware.readBatteryInfo()
                val net = hardware.readNetworkInfo()
                _uiState.update { it.copy(battery = bat, network = net) }
                delay(3500)
            }
        }
    }

    fun refreshNetworkNow() {
        viewModelScope.launch(Dispatchers.IO) {
            val net = hardware.readNetworkInfo()
            val bat = hardware.readBatteryInfo()
            _uiState.update { it.copy(network = net, battery = bat) }
        }
    }

    fun playSfx(kind: String) {
        val s = _uiState.value.settings
        sound.play(kind, s.uiSoundsEnabled, s.muted, s.audioTheme)
    }

    fun haptic(pattern: String = "nav") {
        val s = _uiState.value.settings
        hardware.triggerHaptic(pattern, s.hapticsEnabled, s.hapticStrength)
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
        viewModelScope.launch {
            delay(2800)
            _uiState.update { if (it.toastMessage == msg) it.copy(toastMessage = null) else it }
        }
    }

    fun dismissBootSplash() {
        _uiState.update { it.copy(bootSplashVisible = false, bootIsWakeMode = false) }
    }

    fun previewBootSplash(wakeMode: Boolean = false) {
        playSfx("boot")
        val dur = _uiState.value.settings.bootDurationMs.toLong()
        _uiState.update { it.copy(bootSplashVisible = true, bootIsWakeMode = wakeMode) }
        viewModelScope.launch {
            delay(dur)
            _uiState.update { it.copy(bootSplashVisible = false, bootIsWakeMode = false) }
        }
    }

    fun refreshInstalledApps(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(scanningApps = true) }
            val apps = withContext(Dispatchers.IO) { hardware.scanInstalledApps() }
            _uiState.update {
                it.copy(
                    games = apps,
                    scanningApps = false,
                    focusedHomeIndex = it.focusedHomeIndex.coerceIn(0, (apps.size - 1).coerceAtLeast(0))
                )
            }
            if (!silent) showToast("Detected ${apps.size} installed apps & games")
        }
    }

    fun probeHardware(force: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val retroidPkg = hardware.findRetroidSettingsPackage()
            val probe = RustCoreBridge.probeHardware(force, retroidPkg)
            _uiState.update { it.copy(hardwareProbe = probe) }
            if (force) {
                withContext(Dispatchers.Main) {
                    showToast(
                        if (probe.hasRoot) "Root active · ${probe.fanNodes.size} fan, ${probe.ledNodes.size} LED nodes"
                        else "Stock unrooted Android detected"
                    )
                }
            }
        }
    }

    fun updateSettings(transform: (FlipSettings) -> FlipSettings) {
        val prev = _uiState.value.settings
        val next = transform(prev)
        _uiState.update { it.copy(settings = next) }
        hardware.saveSettings(next)

        if (next.audioTheme != prev.audioTheme) {
            sound.play("confirm", next.uiSoundsEnabled, next.muted, next.audioTheme)
        }
        if (next.brightnessPercent != prev.brightnessPercent && !_uiState.value.sleeping) {
            hardware.setWindowBrightness(activityRef?.get(), next.brightnessPercent)
        }
        if (next.volumePercent != prev.volumePercent || next.muted != prev.muted) {
            hardware.setSystemVolume(next.volumePercent, next.muted)
        }
        if (next.forceLandscape != prev.forceLandscape) {
            hardware.setOrientation(activityRef?.get(), next.forceLandscape)
        }
        if (next.fanMode != prev.fanMode ||
            next.manualFanEnabled != prev.manualFanEnabled ||
            next.manualFanPercent != prev.manualFanPercent
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                val fb = RustCoreBridge.setFan(next.fanMode.label, next.manualFanEnabled, next.manualFanPercent)
                _uiState.update { it.copy(hardwareMessage = fb.message) }
            }
        }
        if (next.stickLedOff != prev.stickLedOff ||
            next.stickRgbEffect != prev.stickRgbEffect ||
            next.stickLedHex != prev.stickLedHex ||
            next.stickLedBrightness != prev.stickLedBrightness
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                val isOff = next.stickLedOff || next.stickRgbEffect == StickRgbEffect.OFF
                val c = try { AndroidColor.parseColor(next.stickLedHex) } catch (_: Exception) { AndroidColor.parseColor("#1A9FFF") }
                val fb = RustCoreBridge.setStickLed(
                    isOff,
                    AndroidColor.red(c),
                    AndroidColor.green(c),
                    AndroidColor.blue(c),
                    next.stickLedBrightness
                )
                _uiState.update { it.copy(hardwareMessage = fb.message) }
            }
        }
        if (next.powerMode != prev.powerMode ||
            next.cpuClockPresetMhz != prev.cpuClockPresetMhz ||
            next.gpuClockPresetMhz != prev.gpuClockPresetMhz
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                val fb = RustCoreBridge.setPower(
                    next.powerMode.label,
                    next.cpuClockPresetMhz * 1000L,
                    next.gpuClockPresetMhz * 1_000_000L
                )
                _uiState.update { it.copy(hardwareMessage = fb.message) }
            }
        }
    }

    fun launchApp(app: GameApp) {
        playSfx("launch")
        haptic("heavy")
        val now = System.currentTimeMillis()
        val updatedPlaytime = app.playtimeMinutes + 1
        hardware.saveAppMeta(app.packageName, updatedPlaytime, now, app.profile)
        _uiState.update { st ->
            st.copy(
                systemMenuOpen = false,
                quickAccessOpen = false,
                kickoffMenuOpen = false,
                desktopTrayPopup = DesktopTrayPopup.NONE,
                games = st.games.map {
                    if (it.packageName == app.packageName) {
                        it.copy(playtimeMinutes = updatedPlaytime, lastPlayedEpochMs = now)
                    } else it
                }
            )
        }
        if (!hardware.launchPackage(app.packageName)) {
            showToast("Unable to launch ${app.title}")
        }
    }

    fun toggleFavorite(pkg: String) {
        playSfx("toggle")
        haptic("confirm")
        val nextFavs = hardware.getFavoritePackages().toMutableSet()
        val nowFav = if (nextFavs.contains(pkg)) {
            nextFavs.remove(pkg); false
        } else {
            nextFavs.add(pkg); true
        }
        hardware.saveFavoritePackages(nextFavs)
        _uiState.update { st ->
            st.copy(games = st.games.map { if (it.packageName == pkg) it.copy(favorite = nowFav) else it })
        }
    }

    fun togglePinToDesktop(pkg: String) {
        playSfx("toggle")
        haptic("confirm")
        val nextPinned = hardware.getDesktopPinnedPackages().toMutableSet()
        val nowPinned = if (nextPinned.contains(pkg)) {
            nextPinned.remove(pkg); false
        } else {
            nextPinned.add(pkg); true
        }
        hardware.saveDesktopPinnedPackages(nextPinned)
        _uiState.update { st ->
            st.copy(games = st.games.map { if (it.packageName == pkg) it.copy(pinnedToDesktop = nowPinned) else it })
        }
        showToast(if (nowPinned) "Pinned app to Desktop" else "Unpinned from Desktop")
    }

    fun updateGameProfile(pkg: String, profile: PerGameProfile) {
        playSfx("toggle")
        haptic("tick")
        val target = _uiState.value.games.firstOrNull { it.packageName == pkg } ?: return
        hardware.saveAppMeta(pkg, target.playtimeMinutes, target.lastPlayedEpochMs, profile)
        _uiState.update { st ->
            st.copy(games = st.games.map { if (it.packageName == pkg) it.copy(profile = profile) else it })
        }
    }

    fun navigate(route: MainRoute, settingsCat: SettingsCategory? = null) {
        playSfx("confirm")
        haptic("confirm")
        _uiState.update {
            it.copy(
                previousRoute = it.route,
                route = route,
                settingsCategory = settingsCat ?: it.settingsCategory,
                systemMenuOpen = false,
                powerMenuOpen = false
            )
        }
    }

    fun openGameDetail(app: GameApp) {
        playSfx("confirm")
        haptic("confirm")
        _uiState.update {
            it.copy(
                previousRoute = if (it.route == MainRoute.GAME_DETAIL) it.previousRoute else it.route,
                selectedGamePkg = app.packageName,
                route = MainRoute.GAME_DETAIL,
                systemMenuOpen = false,
                quickAccessOpen = false
            )
        }
    }

    fun setFocusHome(index: Int) {
        if (index != _uiState.value.focusedHomeIndex) {
            playSfx("nav")
            haptic("tick")
        }
        _uiState.update {
            it.copy(focusedHomeIndex = index.coerceIn(0, (it.games.size - 1).coerceAtLeast(0)))
        }
    }

    fun setFocusLibrary(index: Int) {
        if (index != _uiState.value.focusedLibraryIndex) {
            playSfx("nav")
            haptic("tick")
        }
        _uiState.update {
            val max = (it.filteredLibraryGames.size - 1).coerceAtLeast(0)
            it.copy(focusedLibraryIndex = index.coerceIn(0, max))
        }
    }

    fun setLibraryGridCols(cols: Int) {
        val safe = cols.coerceIn(2, 8)
        if (_uiState.value.libraryGridCols != safe) {
            _uiState.update { it.copy(libraryGridCols = safe) }
        }
    }

    fun setLibraryTab(tab: LibraryTab) {
        playSfx("nav")
        haptic("tick")
        _uiState.update {
            it.copy(
                libraryTab = tab,
                libraryPlatformFilter = if (tab == LibraryTab.EMULATORS) it.libraryPlatformFilter else "ALL",
                focusedLibraryIndex = 0
            )
        }
    }

    fun setLibraryPlatformFilter(platform: String) {
        playSfx("nav")
        haptic("tick")
        _uiState.update { it.copy(libraryPlatformFilter = platform, focusedLibraryIndex = 0) }
    }

    fun cycleLibrarySort() {
        playSfx("toggle")
        haptic("tick")
        _uiState.update {
            val next = SortMode.entries[(it.librarySort.ordinal + 1) % SortMode.entries.size]
            it.copy(librarySort = next, focusedLibraryIndex = 0)
        }
    }

    fun setSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q, focusedLibraryIndex = 0) }
    }

    fun setSearchOpen(open: Boolean) {
        _uiState.update { it.copy(searchOpen = open) }
    }

    fun setSettingsCategory(cat: SettingsCategory) {
        playSfx("nav")
        haptic("tick")
        _uiState.update { it.copy(settingsCategory = cat) }
    }

    fun toggleSystemMenu(open: Boolean? = null) {
        playSfx("drawer")
        haptic("nav")
        _uiState.update {
            val next = open ?: !it.systemMenuOpen
            it.copy(
                systemMenuOpen = next,
                systemMenuFocusIdx = if (next) 0 else it.systemMenuFocusIdx,
                quickAccessOpen = false,
                powerMenuOpen = false
            )
        }
    }

    fun setSystemMenuFocus(idx: Int) {
        if (idx != _uiState.value.systemMenuFocusIdx) {
            playSfx("nav")
            haptic("tick")
        }
        _uiState.update { it.copy(systemMenuFocusIdx = idx.coerceIn(0, 9)) }
    }

    fun activateSystemMenuIndex(idx: Int) {
        when (idx) {
            0 -> navigate(MainRoute.HOME)
            1 -> { setLibraryTab(LibraryTab.ALL); navigate(MainRoute.LIBRARY) }
            2 -> { setLibraryTab(LibraryTab.FAVORITES); navigate(MainRoute.LIBRARY) }
            3 -> { setLibraryTab(LibraryTab.EMULATORS); navigate(MainRoute.LIBRARY) }
            4 -> navigate(MainRoute.SETTINGS, SettingsCategory.GENERAL)
            5 -> navigate(MainRoute.SETTINGS, SettingsCategory.BOOT_SLEEP)
            6 -> { toggleSystemMenu(false); refreshInstalledApps(false) }
            7 -> switchToDesktopMode()
            8 -> enterSleepMode()
            9 -> setPowerMenuOpen(true)
        }
    }

    fun toggleQuickAccess(open: Boolean? = null, tab: QuickAccessTab? = null) {
        playSfx("drawer")
        haptic("nav")
        _uiState.update {
            val next = open ?: !it.quickAccessOpen
            it.copy(
                quickAccessOpen = next,
                quickAccessTab = tab ?: it.quickAccessTab,
                systemMenuOpen = false,
                powerMenuOpen = false
            )
        }
        if (open != false) refreshNetworkNow()
    }

    fun setQuickAccessTab(tab: QuickAccessTab) {
        playSfx("nav")
        haptic("tick")
        _uiState.update { it.copy(quickAccessTab = tab) }
    }

    fun setPowerMenuOpen(open: Boolean) {
        playSfx("drawer")
        haptic("nav")
        _uiState.update {
            it.copy(powerMenuOpen = open, systemMenuOpen = false, quickAccessOpen = false)
        }
    }

    fun enterSleepMode() {
        playSfx("back")
        haptic("nav")
        hardware.setWindowBrightness(activityRef?.get(), 3)
        _uiState.update {
            it.copy(
                sleeping = true,
                powerMenuOpen = false,
                systemMenuOpen = false,
                quickAccessOpen = false,
                kickoffMenuOpen = false,
                desktopTrayPopup = DesktopTrayPopup.NONE
            )
        }
    }

    fun wakeFromSleep() {
        hardware.setWindowBrightness(activityRef?.get(), _uiState.value.settings.brightnessPercent)
        _uiState.update { it.copy(sleeping = false) }
        if (_uiState.value.settings.playWakeSplash) {
            previewBootSplash(wakeMode = true)
        } else {
            playSfx("confirm")
            haptic("confirm")
        }
    }

    fun restartUiWithSplash() {
        playSfx("boot")
        haptic("heavy")
        _uiState.update {
            it.copy(
                osMode = OsMode.GAMING,
                route = MainRoute.HOME,
                powerMenuOpen = false,
                systemMenuOpen = false,
                quickAccessOpen = false,
                bootSplashVisible = true,
                bootIsWakeMode = false
            )
        }
        refreshInstalledApps(silent = true)
        viewModelScope.launch {
            delay(_uiState.value.settings.bootDurationMs.toLong())
            _uiState.update { it.copy(bootSplashVisible = false) }
        }
    }

    // Switch between SteamOS Gaming Mode and SteamOS KDE Plasma Desktop Mode
    fun switchToDesktopMode() {
        playSfx("launch")
        haptic("heavy")
        _uiState.update {
            it.copy(
                osMode = OsMode.DESKTOP,
                systemMenuOpen = false,
                quickAccessOpen = false,
                powerMenuOpen = false,
                kickoffMenuOpen = false,
                desktopTrayPopup = DesktopTrayPopup.NONE,
                externalSdPath = hardware.detectExternalSdPath()
            )
        }
        loadDirectory(_uiState.value.desktopListing.path)
        refreshNetworkNow()
        showToast("Desktop Mode · Move Left Stick for cursor · Hold A to click/drag")
    }

    fun returnToGamingMode() {
        playSfx("boot")
        haptic("heavy")
        _uiState.update {
            it.copy(
                osMode = OsMode.GAMING,
                kickoffMenuOpen = false,
                desktopTrayPopup = DesktopTrayPopup.NONE,
                desktopCursor = it.desktopCursor.copy(visible = false, pressing = false),
                bootSplashVisible = true,
                bootIsWakeMode = true
            )
        }
        viewModelScope.launch {
            delay(950)
            _uiState.update { it.copy(bootSplashVisible = false, bootIsWakeMode = false) }
        }
    }

    // Desktop Cursor & Tray Popups
    fun updateDesktopCursor(xPx: Float, yPx: Float, visible: Boolean, pressing: Boolean) {
        _uiState.update {
            it.copy(desktopCursor = DesktopCursorState(xPx, yPx, visible, pressing))
        }
    }

    fun toggleDesktopTrayPopup(popup: DesktopTrayPopup) {
        playSfx("drawer")
        haptic("tick")
        _uiState.update { st ->
            val next = if (st.desktopTrayPopup == popup) DesktopTrayPopup.NONE else popup
            st.copy(desktopTrayPopup = next, kickoffMenuOpen = false)
        }
        refreshNetworkNow()
    }

    fun cycleDesktopWindow(forward: Boolean) {
        val wins = _uiState.value.desktopWindows.filterNot { it.minimized }
        if (wins.size < 2) return
        val sorted = wins.sortedBy { it.zIndex }
        val nextApp = if (forward) sorted.first().appId else sorted[sorted.lastIndex - 1].appId
        focusDesktopWindow(nextApp)
        playSfx("nav")
        haptic("tick")
    }

    // Desktop Mode Window Manager
    fun openDesktopApp(appId: DesktopAppId) {
        playSfx("confirm")
        haptic("confirm")
        val existing = _uiState.value.desktopWindows.firstOrNull { it.appId == appId }
        val z = ++nextZIndex
        if (existing != null) {
            _uiState.update { st ->
                st.copy(
                    kickoffMenuOpen = false,
                    desktopTrayPopup = DesktopTrayPopup.NONE,
                    desktopWindows = st.desktopWindows.map {
                        if (it.appId == appId) it.copy(minimized = false, zIndex = z) else it
                    }
                )
            }
            return
        }
        val cascade = (_uiState.value.desktopWindows.size % 5) * 24f
        val (w, h) = when (appId) {
            DesktopAppId.DOLPHIN -> 610f to 365f
            DesktopAppId.KONSOLE -> 570f to 355f
            DesktopAppId.SYSTEM_MONITOR -> 580f to 370f
            DesktopAppId.APP_LAUNCHER -> 615f to 380f
            DesktopAppId.GAMEPAD_TESTER -> 550f to 355f
            DesktopAppId.SYSTEM_SETTINGS -> 550f to 355f
            DesktopAppId.KATE_NOTES -> 540f to 350f
        }
        val win = DesktopWindowState(
            appId = appId,
            offsetX = 120f + cascade,
            offsetY = 18f + cascade,
            widthDp = w,
            heightDp = h,
            zIndex = z
        )
        _uiState.update {
            it.copy(
                kickoffMenuOpen = false,
                desktopTrayPopup = DesktopTrayPopup.NONE,
                desktopWindows = it.desktopWindows + win
            )
        }
        if (appId == DesktopAppId.DOLPHIN) loadDirectory(_uiState.value.desktopListing.path)
        if (appId == DesktopAppId.KONSOLE && _uiState.value.terminalHistory.size <= 1) {
            runTerminalCommand("flipfetch")
        }
    }

    fun closeDesktopWindow(appId: DesktopAppId) {
        playSfx("back")
        haptic("tick")
        _uiState.update { st ->
            st.copy(desktopWindows = st.desktopWindows.filterNot { it.appId == appId })
        }
    }

    fun minimizeDesktopWindow(appId: DesktopAppId) {
        playSfx("nav")
        haptic("tick")
        _uiState.update { st ->
            st.copy(desktopWindows = st.desktopWindows.map {
                if (it.appId == appId) it.copy(minimized = true) else it
            })
        }
    }

    fun toggleMaximizeDesktopWindow(appId: DesktopAppId) {
        playSfx("toggle")
        haptic("tick")
        val z = ++nextZIndex
        _uiState.update { st ->
            st.copy(desktopWindows = st.desktopWindows.map {
                if (it.appId == appId) it.copy(maximized = !it.maximized, minimized = false, zIndex = z) else it
            })
        }
    }

    fun focusDesktopWindow(appId: DesktopAppId) {
        val z = ++nextZIndex
        _uiState.update { st ->
            st.copy(
                kickoffMenuOpen = false,
                desktopTrayPopup = DesktopTrayPopup.NONE,
                desktopWindows = st.desktopWindows.map {
                    if (it.appId == appId) it.copy(minimized = false, zIndex = z) else it
                }
            )
        }
    }

    fun dragDesktopWindow(appId: DesktopAppId, dxDp: Float, dyDp: Float) {
        _uiState.update { st ->
            st.copy(desktopWindows = st.desktopWindows.map {
                if (it.appId == appId && !it.maximized) {
                    it.copy(
                        offsetX = (it.offsetX + dxDp).coerceIn(-120f, 880f),
                        offsetY = (it.offsetY + dyDp).coerceIn(0f, 440f)
                    )
                } else it
            })
        }
    }

    fun toggleKickoffMenu(open: Boolean? = null) {
        playSfx("drawer")
        haptic("tick")
        _uiState.update {
            it.copy(
                kickoffMenuOpen = open ?: !it.kickoffMenuOpen,
                desktopTrayPopup = DesktopTrayPopup.NONE
            )
        }
    }

    fun updateDesktopNotes(text: String) {
        _uiState.update { it.copy(desktopNotes = text) }
        hardware.saveDesktopNotes(text)
    }

    fun loadDirectory(path: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val listing = RustCoreBridge.listDirectory(path)
            _uiState.update { it.copy(desktopListing = listing) }
        }
    }

    fun runTerminalCommand(raw: String) {
        val cmd = raw.trim()
        if (cmd.isEmpty()) return
        if (cmd.equals("clear", ignoreCase = true)) {
            _uiState.update { it.copy(terminalHistory = emptyList()) }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val out = RustCoreBridge.execShell(cmd)
            _uiState.update {
                it.copy(terminalHistory = (it.terminalHistory + TerminalEntry(cmd, out)).takeLast(45))
            }
        }
    }

    fun updateGamepadState(transform: (GamepadDiagnosticState) -> GamepadDiagnosticState) {
        _uiState.update { it.copy(gamepad = transform(it.gamepad)) }
    }

    fun handleNavCommand(cmd: NavCommand) {
        val st = _uiState.value
        if (st.bootSplashVisible) {
            dismissBootSplash()
            return
        }
        if (st.sleeping) {
            wakeFromSleep()
            return
        }

        if (cmd == NavCommand.POWER_MENU) {
            setPowerMenuOpen(!st.powerMenuOpen)
            return
        }

        if (st.osMode == OsMode.DESKTOP) {
            when (cmd) {
                NavCommand.STEAM_MENU -> toggleKickoffMenu()
                NavCommand.QUICK_ACCESS -> toggleDesktopTrayPopup(DesktopTrayPopup.BATTERY)
                NavCommand.LB -> cycleDesktopWindow(false)
                NavCommand.RB -> cycleDesktopWindow(true)
                NavCommand.BACK -> {
                    when {
                        st.kickoffMenuOpen -> toggleKickoffMenu(false)
                        st.desktopTrayPopup != DesktopTrayPopup.NONE -> toggleDesktopTrayPopup(DesktopTrayPopup.NONE)
                    }
                }
                else -> {}
            }
            return
        }

        when (cmd) {
            NavCommand.STEAM_MENU -> {
                toggleSystemMenu()
                return
            }
            NavCommand.QUICK_ACCESS -> {
                toggleQuickAccess()
                return
            }
            NavCommand.BACK -> {
                when {
                    st.powerMenuOpen -> { playSfx("back"); setPowerMenuOpen(false) }
                    st.quickAccessOpen -> { playSfx("back"); toggleQuickAccess(false) }
                    st.systemMenuOpen -> { playSfx("back"); toggleSystemMenu(false) }
                    st.searchOpen -> { playSfx("back"); setSearchOpen(false) }
                    st.route == MainRoute.GAME_DETAIL -> { playSfx("back"); navigate(st.previousRoute) }
                    st.route != MainRoute.HOME -> { playSfx("back"); navigate(MainRoute.HOME) }
                }
                return
            }
            else -> {}
        }

        if (st.systemMenuOpen) {
            when (cmd) {
                NavCommand.DOWN -> setSystemMenuFocus((st.systemMenuFocusIdx + 1) % 10)
                NavCommand.UP -> setSystemMenuFocus((st.systemMenuFocusIdx - 1 + 10) % 10)
                NavCommand.CONFIRM -> activateSystemMenuIndex(st.systemMenuFocusIdx)
                else -> {}
            }
            return
        }

        if (st.quickAccessOpen) {
            val qTabs = QuickAccessTab.entries
            val cur = qTabs.indexOf(st.quickAccessTab)
            if (cmd == NavCommand.LB) setQuickAccessTab(qTabs[(cur - 1 + qTabs.size) % qTabs.size])
            if (cmd == NavCommand.RB) setQuickAccessTab(qTabs[(cur + 1) % qTabs.size])
            return
        }

        if (st.powerMenuOpen) return

        when (st.route) {
            MainRoute.HOME -> {
                val max = (st.games.size - 1).coerceAtLeast(0)
                when (cmd) {
                    NavCommand.RIGHT -> setFocusHome((st.focusedHomeIndex + 1).coerceAtMost(max))
                    NavCommand.LEFT -> setFocusHome((st.focusedHomeIndex - 1).coerceAtLeast(0))
                    NavCommand.CONFIRM -> st.games.getOrNull(st.focusedHomeIndex)?.let { openGameDetail(it) }
                    NavCommand.SECONDARY -> st.games.getOrNull(st.focusedHomeIndex)?.let { launchApp(it) }
                    NavCommand.RB -> navigate(MainRoute.LIBRARY)
                    NavCommand.SEARCH -> {
                        setSearchOpen(true)
                        navigate(MainRoute.LIBRARY)
                    }
                    else -> {}
                }
            }
            MainRoute.LIBRARY -> {
                val list = st.filteredLibraryGames
                val max = (list.size - 1).coerceAtLeast(0)
                val tabs = LibraryTab.entries
                val cols = st.libraryGridCols
                when (cmd) {
                    NavCommand.LB -> setLibraryTab(tabs[(tabs.indexOf(st.libraryTab) - 1 + tabs.size) % tabs.size])
                    NavCommand.RB -> setLibraryTab(tabs[(tabs.indexOf(st.libraryTab) + 1) % tabs.size])
                    NavCommand.RIGHT -> setFocusLibrary((st.focusedLibraryIndex + 1).coerceAtMost(max))
                    NavCommand.LEFT -> setFocusLibrary((st.focusedLibraryIndex - 1).coerceAtLeast(0))
                    NavCommand.DOWN -> setFocusLibrary((st.focusedLibraryIndex + cols).coerceAtMost(max))
                    NavCommand.UP -> setFocusLibrary((st.focusedLibraryIndex - cols).coerceAtLeast(0))
                    NavCommand.CONFIRM -> list.getOrNull(st.focusedLibraryIndex)?.let { openGameDetail(it) }
                    NavCommand.SECONDARY -> list.getOrNull(st.focusedLibraryIndex)?.let { launchApp(it) }
                    NavCommand.SEARCH -> setSearchOpen(!st.searchOpen)
                    else -> {}
                }
            }
            MainRoute.GAME_DETAIL -> {
                val game = st.selectedGame ?: return
                when (cmd) {
                    NavCommand.CONFIRM -> launchApp(game)
                    NavCommand.SECONDARY -> toggleFavorite(game.packageName)
                    else -> {}
                }
            }
            MainRoute.SETTINGS -> {
                val cats = SettingsCategory.entries
                val idx = cats.indexOf(st.settingsCategory)
                when (cmd) {
                    NavCommand.DOWN -> setSettingsCategory(cats[(idx + 1).coerceAtMost(cats.lastIndex)])
                    NavCommand.UP -> setSettingsCategory(cats[(idx - 1).coerceAtLeast(0)])
                    else -> {}
                }
            }
        }
    }
}
