package com.flipos.nativeos.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.flipos.nativeos.model.*
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.components.*
import com.flipos.nativeos.ui.theme.SteamColors
import java.util.Locale

@Composable
fun DesktopModeScreen(
    state: FlipOsUiState,
    onReturnToGamingMode: () -> Unit,
    onSleep: () -> Unit,
    onRestartUi: () -> Unit,
    onOpenWindow: (DesktopAppId) -> Unit,
    onCloseWindow: (DesktopAppId) -> Unit,
    onMinimizeWindow: (DesktopAppId) -> Unit,
    onToggleMaximizeWindow: (DesktopAppId) -> Unit,
    onFocusWindow: (DesktopAppId) -> Unit,
    onDragWindow: (DesktopAppId, Float, Float) -> Unit,
    onResizeWindow: (DesktopAppId, Float, Float) -> Unit,
    onToggleKickoff: (Boolean?) -> Unit,
    onToggleTrayPopup: (DesktopTrayPopup) -> Unit,
    onShowContextMenu: (Float, Float) -> Unit,
    onHideContextMenu: () -> Unit,
    onClearNotifications: () -> Unit,
    onNavigateDir: (String) -> Unit,
    onRunTerminal: (String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onLaunchApp: (GameApp) -> Unit,
    onTogglePinApp: (String) -> Unit,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onRequestPermissions: () -> Unit,
    onRefreshNetwork: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onOpenRetroid: (String) -> Unit,
    onOpenStoragePermission: () -> Unit,
    onTestHaptic: () -> Unit
) {
    val clock = rememberLiveClock(state.settings.use24HourClock)
    val date = rememberLiveDate()
    val density = LocalDensity.current

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Selectable Animated KDE Plasma 6 Wallpaper + Long-Press Context Menu
        KdePlasmaWallpaper(
            style = state.settings.desktopWallpaper,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            onToggleKickoff(false)
                            onToggleTrayPopup(DesktopTrayPopup.NONE)
                            onHideContextMenu()
                        },
                        onLongPress = { offset ->
                            val xDp = with(density) { offset.x.toDp().value }
                            val yDp = with(density) { offset.y.toDp().value }
                            onShowContextMenu(xDp, yDp)
                        }
                    )
                }
        )

        // 2. Desktop Shortcut Columns: Core SteamOS/KDE Tools + Real Installed Android Apps
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 14.dp, bottom = 58.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DesktopShortcutTile(
                    icon = Icons.Rounded.SportsEsports,
                    label = "Return to\nGaming Mode",
                    tint = SteamColors.SteamBlue,
                    highlight = true,
                    onClick = onReturnToGamingMode
                )
                DesktopShortcutTile(Icons.Rounded.Folder, "Dolphin\nFiles", SteamColors.KdeAccent) { onOpenWindow(DesktopAppId.DOLPHIN) }
                DesktopShortcutTile(Icons.Rounded.Terminal, "Konsole\nTerminal", SteamColors.SteamGreen) { onOpenWindow(DesktopAppId.KONSOLE) }
                DesktopShortcutTile(Icons.Rounded.Memory, "System\nMonitor", SteamColors.PurpleAccent) { onOpenWindow(DesktopAppId.SYSTEM_MONITOR) }
                DesktopShortcutTile(Icons.Rounded.Apps, "Discover\nApps", SteamColors.WarningAmber) { onOpenWindow(DesktopAppId.APP_LAUNCHER) }
                DesktopShortcutTile(Icons.Rounded.Gamepad, "Gamepad\nTester", Color(0xFF22D3EE)) { onOpenWindow(DesktopAppId.GAMEPAD_TESTER) }
                DesktopShortcutTile(Icons.Rounded.EditNote, "Kate\nEditor", Color(0xFF60A5FA)) { onOpenWindow(DesktopAppId.KATE_NOTES) }
                DesktopShortcutTile(Icons.Rounded.Settings, "System\nSettings", Color.White) { onOpenWindow(DesktopAppId.SYSTEM_SETTINGS) }
            }

            val desktopApps = state.desktopShortcutApps
            if (desktopApps.isNotEmpty()) {
                val colA = desktopApps.take(5)
                val colB = desktopApps.drop(5).take(5)
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    colA.forEach { app -> DesktopAndroidAppTile(app) { onLaunchApp(app) } }
                }
                if (colB.isNotEmpty()) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        colB.forEach { app -> DesktopAndroidAppTile(app) { onLaunchApp(app) } }
                    }
                }
            }
        }

        // 3. KDE Plasma Live Desktop Widgets (Right side of desktop when no maximized window)
        if (state.settings.desktopShowWidgets && state.desktopWindows.none { it.maximized && !it.minimized }) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 14.dp, end = 14.dp)
                    .width(248.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Plasma Clock & Hardware Applet
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xB8181B20))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(6.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(clock, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Light)
                            Text(date, color = SteamColors.KdeAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                        CircularBatteryGauge(level = state.battery.level, charging = state.battery.charging, size = 54.dp)
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SteamColors.BorderSubtle))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("CPU ${state.telemetry.cpuPercent.toInt()}%", color = SteamColors.SteamBlue, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text("SOC ${state.telemetry.socTempC.toInt()}°C", color = SteamColors.WarningAmber, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text("RAM ${state.telemetry.ramUsedMb}M", color = SteamColors.SteamGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    TelemetrySparklineChart(
                        values = state.cpuHistory.takeLast(20),
                        maxValue = 100f,
                        lineColor = SteamColors.KdeAccent,
                        modifier = Modifier.fillMaxWidth().height(34.dp)
                    )
                }

                // Joystick Controls Legend Applet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xA6181B20))
                        .border(1.dp, SteamColors.KdeAccent.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(Icons.Rounded.Mouse, contentDescription = null, tint = SteamColors.KdeAccent, modifier = Modifier.size(15.dp))
                    Text(
                        text = "L-Stick: Cursor · Hold A: Drag/Click\nR-Stick: Scroll · X: Menu · LB/RB: Win",
                        color = SteamColors.TextSecondary,
                        fontSize = 9.sp,
                        lineHeight = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // 4. Multi-Window KDE Plasma 6 Breeze Dark Layer (Draggable + Resizable!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 46.dp)
        ) {
            val visibleWindows = state.desktopWindows
                .filterNot { it.minimized }
                .sortedBy { it.zIndex }

            visibleWindows.forEach { win ->
                val isTop = visibleWindows.lastOrNull()?.appId == win.appId
                KdeBreezeWindow(
                    window = win,
                    isActive = isTop,
                    onFocus = { onFocusWindow(win.appId) },
                    onMinimize = { onMinimizeWindow(win.appId) },
                    onToggleMaximize = { onToggleMaximizeWindow(win.appId) },
                    onClose = { onCloseWindow(win.appId) },
                    onDrag = { dx, dy -> onDragWindow(win.appId, dx, dy) },
                    onResize = { dw, dh -> onResizeWindow(win.appId, dw, dh) }
                ) {
                    when (win.appId) {
                        DesktopAppId.DOLPHIN -> DolphinFileManagerContent(
                            listing = state.desktopListing,
                            externalSdPath = state.externalSdPath,
                            onNavigate = onNavigateDir,
                            onGrantPermission = onOpenStoragePermission
                        )
                        DesktopAppId.KONSOLE -> KonsoleTerminalContent(
                            history = state.terminalHistory,
                            onRun = onRunTerminal
                        )
                        DesktopAppId.SYSTEM_MONITOR -> SystemMonitorContent(
                            telemetry = state.telemetry,
                            cpuHistory = state.cpuHistory,
                            battery = state.battery,
                            probe = state.hardwareProbe
                        )
                        DesktopAppId.APP_LAUNCHER -> DesktopAppLauncherContent(
                            games = state.games,
                            onLaunch = onLaunchApp,
                            onTogglePin = onTogglePinApp
                        )
                        DesktopAppId.GAMEPAD_TESTER -> GamepadDiagnosticContent(
                            gamepad = state.gamepad,
                            onTestHaptic = onTestHaptic
                        )
                        DesktopAppId.SYSTEM_SETTINGS -> DesktopSettingsContent(
                            state = state,
                            onUpdateSettings = onUpdateSettings,
                            onOpenPanel = onOpenPanel,
                            onOpenRetroid = onOpenRetroid
                        )
                        DesktopAppId.KATE_NOTES -> KateNotesContent(
                            text = state.desktopNotes,
                            onChange = onUpdateNotes
                        )
                    }
                }
            }
        }

        // 5. Desktop Right-Click / X-Button Context Menu
        if (state.desktopContextMenu.visible) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            with(density) { state.desktopContextMenu.xDp.dp.roundToPx() },
                            with(density) { state.desktopContextMenu.yDp.dp.roundToPx() }
                        )
                    }
                    .width(215.dp)
                    .zIndex(930f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(SteamColors.KdeWindow)
                    .border(1.dp, SteamColors.KdeAccent.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
                    .padding(6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ContextMenuItem(Icons.Rounded.Terminal, "Open Konsole Here") { onOpenWindow(DesktopAppId.KONSOLE) }
                    ContextMenuItem(Icons.Rounded.Folder, "Open Dolphin Files") { onOpenWindow(DesktopAppId.DOLPHIN) }
                    ContextMenuItem(Icons.Rounded.Wallpaper, "Cycle Wallpaper") {
                        val all = DesktopWallpaperStyle.entries
                        val next = all[(all.indexOf(state.settings.desktopWallpaper) + 1) % all.size]
                        onUpdateSettings { it.copy(desktopWallpaper = next) }
                        onHideContextMenu()
                    }
                    ContextMenuItem(Icons.Rounded.Widgets, if (state.settings.desktopShowWidgets) "Hide Desktop Widgets" else "Show Desktop Widgets") {
                        onUpdateSettings { it.copy(desktopShowWidgets = !it.desktopShowWidgets) }
                        onHideContextMenu()
                    }
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).height(1.dp).background(SteamColors.BorderSubtle))
                    ContextMenuItem(Icons.Rounded.Bedtime, "Sleep Mode", onSleep)
                    ContextMenuItem(Icons.Rounded.SportsEsports, "Return to Gaming Mode", onReturnToGamingMode)
                }
            }
        }

        // 6. Authentic Two-Pane KDE Plasma 6 Kickoff Start Menu
        AnimatedVisibility(
            visible = state.kickoffMenuOpen,
            enter = fadeIn() + slideInVertically { it / 8 },
            exit = fadeOut() + slideOutVertically { it / 8 },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 50.dp)
                .zIndex(900f)
        ) {
            TwoPaneKickoffMenu(
                state = state,
                onOpenWindow = onOpenWindow,
                onLaunchApp = onLaunchApp,
                onSleep = onSleep,
                onRestartUi = onRestartUi,
                onReturnToGamingMode = onReturnToGamingMode
            )
        }

        // 7. KDE Plasma System Tray Flyouts (Wi-Fi, Bluetooth, Battery, Audio, Notifications)
        AnimatedVisibility(
            visible = state.desktopTrayPopup != DesktopTrayPopup.NONE,
            enter = fadeIn() + slideInVertically { it / 8 },
            exit = fadeOut() + slideOutVertically { it / 8 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 50.dp)
                .zIndex(920f)
        ) {
            DesktopTrayFlyout(
                popup = state.desktopTrayPopup,
                state = state,
                onClose = { onToggleTrayPopup(DesktopTrayPopup.NONE) },
                onClearNotifications = onClearNotifications,
                onUpdateSettings = onUpdateSettings,
                onRequestPermissions = onRequestPermissions,
                onRefreshNetwork = onRefreshNetwork,
                onOpenPanel = onOpenPanel,
                onSleep = onSleep,
                onReturnToGamingMode = onReturnToGamingMode
            )
        }

        // 8. KDE Plasma 6 Breeze Dark Bottom Taskbar Panel
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(46.dp)
                .background(SteamColors.KdePanel)
                .border(0.5.dp, Color.White.copy(alpha = 0.12f))
                .padding(horizontal = 8.dp)
                .zIndex(950f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                // KDE Kickoff Start Button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (state.kickoffMenuOpen) SteamColors.KdeAccent else SteamColors.KdeTitleBar)
                        .clickable { onToggleKickoff(null) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DesktopPlasmaLogo(size = 17.dp, accent = if (state.kickoffMenuOpen) Color.White else SteamColors.KdeAccent)
                    Text("Applications", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Pinned KDE Taskbar Quick Launch Icons
                TaskbarPinIcon(Icons.Rounded.Folder, SteamColors.KdeAccent) { onOpenWindow(DesktopAppId.DOLPHIN) }
                TaskbarPinIcon(Icons.Rounded.Terminal, SteamColors.SteamGreen) { onOpenWindow(DesktopAppId.KONSOLE) }
                TaskbarPinIcon(Icons.Rounded.Apps, SteamColors.WarningAmber) { onOpenWindow(DesktopAppId.APP_LAUNCHER) }

                Box(modifier = Modifier.width(1.dp).height(24.dp).background(SteamColors.BorderSubtle))

                // Open Window Task Manager Tabs (with KDE top accent indicator bar)
                state.desktopWindows.forEach { win ->
                    val active = !win.minimized && state.desktopWindows.filterNot { it.minimized }.maxByOrNull { it.zIndex }?.appId == win.appId
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (active) SteamColors.KdeAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f))
                            .clickable {
                                if (active) onMinimizeWindow(win.appId) else onFocusWindow(win.appId)
                            }
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(if (active) SteamColors.KdeAccent else Color.Transparent))
                        Text(
                            text = win.appId.title.substringBefore(" —"),
                            color = if (win.minimized) SteamColors.TextMuted else Color.White,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Right KDE System Tray
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(SteamColors.SteamBlueDeep)
                        .clickable(onClick = onReturnToGamingMode)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    FlipOsLogoMark(size = 15.dp, animated = false)
                    Text("Gaming Mode", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                TrayIconButton(
                    icon = Icons.Rounded.Notifications,
                    active = state.desktopTrayPopup == DesktopTrayPopup.NOTIFICATIONS,
                    tint = if (state.unreadNotificationCount > 0) SteamColors.KdeAccent else Color.White
                ) { onToggleTrayPopup(DesktopTrayPopup.NOTIFICATIONS) }

                TrayIconButton(
                    icon = if (state.settings.muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    active = state.desktopTrayPopup == DesktopTrayPopup.AUDIO,
                    tint = Color.White
                ) { onToggleTrayPopup(DesktopTrayPopup.AUDIO) }

                TrayIconButton(
                    icon = if (state.network.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    active = state.desktopTrayPopup == DesktopTrayPopup.WIFI,
                    tint = if (state.network.wifiConnected) Color.White else SteamColors.TextMuted
                ) { onToggleTrayPopup(DesktopTrayPopup.WIFI) }

                TrayIconButton(
                    icon = if (state.network.bluetoothDevices.any { it.connected }) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
                    active = state.desktopTrayPopup == DesktopTrayPopup.BLUETOOTH,
                    tint = if (state.network.bluetoothEnabled) SteamColors.KdeAccent else SteamColors.TextMuted
                ) { onToggleTrayPopup(DesktopTrayPopup.BLUETOOTH) }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (state.desktopTrayPopup == DesktopTrayPopup.BATTERY) SteamColors.KdeAccent.copy(alpha = 0.28f) else Color.Transparent)
                        .clickable { onToggleTrayPopup(DesktopTrayPopup.BATTERY) }
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (state.battery.charging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                        contentDescription = "Battery",
                        tint = if (state.battery.charging) SteamColors.SteamGreen else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("${state.battery.level}%", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(horizontal = 5.dp)
                ) {
                    Text(clock, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 9. Hardware Joystick Virtual Mouse Cursor Overlay
        if (state.desktopCursor.visible) {
            DesktopJoystickCursor(
                cursor = state.desktopCursor,
                modifier = Modifier.fillMaxSize().zIndex(1000f)
            )
        }
    }
}

@Composable
private fun ContextMenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Icon(icon, contentDescription = null, tint = SteamColors.KdeAccent, modifier = Modifier.size(15.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun TaskbarPinIcon(icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun TrayIconButton(icon: ImageVector, active: Boolean, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) SteamColors.KdeAccent.copy(alpha = 0.28f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun DesktopJoystickCursor(cursor: DesktopCursorState, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val x = cursor.xPx
        val y = cursor.yPx
        if (cursor.pressing) {
            drawCircle(color = SteamColors.KdeAccent.copy(alpha = 0.30f), radius = 17.dp.toPx(), center = Offset(x, y))
            drawCircle(color = SteamColors.KdeAccent, radius = 17.dp.toPx(), center = Offset(x, y), style = Stroke(width = 1.6.dp.toPx()))
        }
        val s = 18.dp.toPx()
        val pointer = Path().apply {
            moveTo(x, y)
            lineTo(x, y + s)
            lineTo(x + s * 0.34f, y + s * 0.72f)
            lineTo(x + s * 0.74f, y + s * 0.72f)
            close()
        }
        drawPath(path = pointer, color = Color(0xFF0A0F18))
        drawPath(
            path = pointer,
            color = if (cursor.pressing) SteamColors.KdeAccent else Color.White,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun KdePlasmaWallpaper(style: DesktopWallpaperStyle, modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "kdeWall")
    val drift by infinite.animateFloat(
        initialValue = -0.05f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(tween(8500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wallDrift"
    )

    Canvas(modifier = modifier.background(Color.Black)) {
        val w = size.width
        val h = size.height
        when (style) {
            DesktopWallpaperStyle.PURE_OLED -> {
                drawRect(Color.Black)
            }
            DesktopWallpaperStyle.STEAMOS_PRISM -> {
                drawRect(
                    Brush.linearGradient(
                        listOf(Color(0xFF07111F), Color(0xFF0D2542), Color(0xFF060B12)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                val p1 = Path().apply {
                    moveTo(0f, h * (0.72f + drift))
                    lineTo(w * (0.48f - drift), h * 0.16f)
                    lineTo(w, h * (0.82f - drift))
                    lineTo(w, h); lineTo(0f, h); close()
                }
                drawPath(p1, Brush.linearGradient(listOf(Color(0xFF1A9FFF).copy(alpha = 0.28f), Color(0xFF0E63C7).copy(alpha = 0.08f))))
                val p2 = Path().apply {
                    moveTo(w * (0.30f + drift), h)
                    lineTo(w * 0.78f, h * 0.14f)
                    lineTo(w, h * 0.46f); lineTo(w, h); close()
                }
                drawPath(p2, Brush.linearGradient(listOf(Color(0xFF3DAEE9).copy(alpha = 0.22f), Color(0xFF0A101B).copy(alpha = 0.45f))))
            }
            DesktopWallpaperStyle.BREEZE_DARK -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF171A1F), Color(0xFF1E293B), Color(0xFF111418))))
                val tri = Path().apply {
                    moveTo(0f, 0f); lineTo(w * (0.62f + drift), 0f); lineTo(w * 0.25f, h); lineTo(0f, h); close()
                }
                drawPath(tri, Color(0xFF3DAEE9).copy(alpha = 0.14f))
                val tri2 = Path().apply {
                    moveTo(w, h); lineTo(w * (0.42f - drift), h); lineTo(w * 0.80f, 0f); lineTo(w, 0f); close()
                }
                drawPath(tri2, Color(0xFF1D99F3).copy(alpha = 0.16f))
            }
            DesktopWallpaperStyle.OLED_NEBULA -> {
                drawRect(Color(0xFF04050A))
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFFA855F7).copy(alpha = 0.30f), Color.Transparent)),
                    radius = w * 0.48f,
                    center = Offset(w * (0.32f + drift), h * 0.42f)
                )
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFF1A9FFF).copy(alpha = 0.26f), Color.Transparent)),
                    radius = w * 0.46f,
                    center = Offset(w * (0.72f - drift), h * 0.60f)
                )
            }
            DesktopWallpaperStyle.CYBER_GRID -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF090514), Color(0xFF120C29), Color(0xFF05070D))))
                val horizon = h * 0.54f
                for (i in 0..8) {
                    val y = horizon + (h - horizon) * (i / 8f) * (i / 8f)
                    drawLine(Color(0xFF22D3EE).copy(alpha = 0.18f), Offset(0f, y), Offset(w, y), 1.2f)
                }
                for (i in -6..6) {
                    drawLine(Color(0xFFC084FC).copy(alpha = 0.16f), Offset(w * 0.5f + i * 28f, horizon), Offset(w * 0.5f + i * 190f, h), 1.2f)
                }
            }
        }
    }
}

@Composable
private fun DesktopShortcutTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (highlight) SteamColors.SteamBlue.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.34f))
            .border(1.dp, if (highlight) SteamColors.SteamBlue.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        Text(label, color = Color.White, fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center, maxLines = 2)
    }
}

@Composable
private fun DesktopAndroidAppTile(app: GameApp, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color.Black.copy(alpha = 0.34f))
            .border(1.dp, app.accentColor.copy(alpha = 0.28f), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(7.dp))
            )
        } else {
            Icon(Icons.Rounded.SportsEsports, contentDescription = app.title, tint = app.accentColor, modifier = Modifier.size(28.dp))
        }
        Text(app.title, color = Color.White, fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Authentic KDE Plasma 6 Breeze Dark Window — Draggable Titlebar + Bottom-Right Resize Grip!
 */
@Composable
private fun KdeBreezeWindow(
    window: DesktopWindowState,
    isActive: Boolean,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val baseModifier = if (window.maximized) {
        Modifier
            .fillMaxSize()
            .padding(4.dp)
            .zIndex(window.zIndex.toFloat())
    } else {
        Modifier
            .offset {
                IntOffset(
                    with(density) { window.offsetX.dp.roundToPx() },
                    with(density) { window.offsetY.dp.roundToPx() }
                )
            }
            .width(window.widthDp.dp)
            .height(window.heightDp.dp)
            .zIndex(window.zIndex.toFloat())
    }

    Box(
        modifier = baseModifier
            .clip(RoundedCornerShape(6.dp))
            .background(SteamColors.KdeWindowContent)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) SteamColors.KdeAccent else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onFocus)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // KDE Breeze Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(if (isActive) SteamColors.KdeTitleBar else SteamColors.KdeTitleBarInactive)
                    .pointerInput(window.appId) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val dxDp = with(density) { dragAmount.x.toDp().value }
                                val dyDp = with(density) { dragAmount.y.toDp().value }
                                onDrag(dxDp, dyDp)
                            }
                        )
                    }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = window.appId.title,
                    color = if (isActive) Color.White else SteamColors.TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    BreezeTitleBtn(Icons.Rounded.KeyboardArrowDown, Color.White.copy(alpha = 0.14f), onMinimize)
                    BreezeTitleBtn(Icons.Rounded.KeyboardArrowUp, Color.White.copy(alpha = 0.14f), onToggleMaximize)
                    BreezeTitleBtn(Icons.Rounded.Close, SteamColors.DangerRed.copy(alpha = 0.35f), onClose)
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(if (isActive) SteamColors.KdeAccent.copy(alpha = 0.5f) else SteamColors.BorderSubtle))
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
        }

        // Bottom-Right Resize Grip (Touch + Joystick Hold-A compatible!)
        if (!window.maximized) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .pointerInput(window.appId) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val dwDp = with(density) { dragAmount.x.toDp().value }
                                val dhDp = with(density) { dragAmount.y.toDp().value }
                                onResize(dwDp, dhDp)
                            }
                        )
                    },
                contentAlignment = Alignment.BottomEnd
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                    drawLine(SteamColors.TextMuted, Offset(size.width * 0.25f, size.height), Offset(size.width, size.height * 0.25f), 1.5f)
                    drawLine(SteamColors.TextMuted, Offset(size.width * 0.60f, size.height), Offset(size.width, size.height * 0.60f), 1.5f)
                }
            }
        }
    }
}

@Composable
private fun BreezeTitleBtn(icon: ImageVector, bg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(21.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
    }
}

/**
 * Authentic Two-Pane KDE Plasma 6 Kickoff Launcher
 */
@Composable
private fun TwoPaneKickoffMenu(
    state: FlipOsUiState,
    onOpenWindow: (DesktopAppId) -> Unit,
    onLaunchApp: (GameApp) -> Unit,
    onSleep: () -> Unit,
    onRestartUi: () -> Unit,
    onReturnToGamingMode: () -> Unit
) {
    var selectedCat by remember { mutableStateOf("System") }
    var search by remember { mutableStateOf("") }
    val categories = listOf("System", "All Apps", "Games", "Emulators", "Favorites")

    Column(
        modifier = Modifier
            .width(480.dp)
            .height(385.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(SteamColors.KdeWindow)
            .border(1.dp, SteamColors.KdeAccent.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
    ) {
        // Top User & Search Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SteamColors.KdeTitleBar)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlipOsLogoMark(size = 24.dp, animated = true)
            Text(state.settings.userName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search applications...", fontSize = 11.sp) },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, color = Color.White),
                modifier = Modifier.weight(1f).height(40.dp)
            )
        }

        // Two-Pane Body
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left Category Rail
            Column(
                modifier = Modifier
                    .width(136.dp)
                    .fillMaxHeight()
                    .background(SteamColors.KdeWindowContent)
                    .border(0.5.dp, SteamColors.BorderSubtle)
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                categories.forEach { cat ->
                    val active = selectedCat == cat
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (active) SteamColors.KdeAccent else Color.Transparent)
                            .clickable { selectedCat = cat }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(cat, color = Color.White, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }

            // Right App List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val q = search.trim().lowercase(Locale.US)
                if (selectedCat == "System" || q.isNotEmpty()) {
                    val tools = DesktopAppId.entries.filter { q.isEmpty() || it.title.lowercase(Locale.US).contains(q) }
                    items(tools) { appId ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(SteamColors.KdeWindowContent)
                                .clickable { onOpenWindow(appId) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Layers, contentDescription = null, tint = SteamColors.KdeAccent, modifier = Modifier.size(16.dp))
                            Text(appId.title, color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                val filteredApps = when (selectedCat) {
                    "Games" -> state.games.filter { it.category == AppCategory.GAME }
                    "Emulators" -> state.games.filter { it.category == AppCategory.EMULATOR }
                    "Favorites" -> state.games.filter { it.favorite }
                    "All Apps" -> state.games
                    else -> if (q.isNotEmpty()) state.games else emptyList()
                }.filter { q.isEmpty() || it.title.lowercase(Locale.US).contains(q) }

                items(filteredApps.take(30), key = { "kick_${it.packageName}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(SteamColors.KdeWindowContent)
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            if (app.icon != null) {
                                Image(bitmap = app.icon, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(22.dp).clip(RoundedCornerShape(4.dp)))
                            }
                            Text(app.title, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(app.platform, color = SteamColors.TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }

        // Bottom KDE Session Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SteamColors.KdeTitleBar)
                .border(0.5.dp, SteamColors.BorderSubtle)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SteamActionButton("Sleep", Icons.Rounded.Bedtime, onClick = onSleep)
                SteamActionButton("Restart", Icons.Rounded.RestartAlt, onClick = onRestartUi)
            }
            SteamActionButton("Return to Gaming Mode", Icons.Rounded.SportsEsports, green = true, onClick = onReturnToGamingMode)
        }
    }
}

@Composable
private fun DesktopTrayFlyout(
    popup: DesktopTrayPopup,
    state: FlipOsUiState,
    onClose: () -> Unit,
    onClearNotifications: () -> Unit,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onRequestPermissions: () -> Unit,
    onRefreshNetwork: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onSleep: () -> Unit,
    onReturnToGamingMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(340.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(SteamColors.KdeWindow)
            .border(1.dp, SteamColors.KdeAccent.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .clickable(enabled = false) {}
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when (popup) {
                    DesktopTrayPopup.WIFI -> "Networks & Internet"
                    DesktopTrayPopup.BLUETOOTH -> "Bluetooth"
                    DesktopTrayPopup.BATTERY -> "Battery & Brightness"
                    DesktopTrayPopup.AUDIO -> "Audio Volume"
                    DesktopTrayPopup.NOTIFICATIONS -> "Notifications"
                    DesktopTrayPopup.NONE -> ""
                },
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Box(modifier = Modifier.clickable(onClick = onClose).padding(3.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SteamColors.TextMuted, modifier = Modifier.size(16.dp))
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SteamColors.BorderSubtle))

        when (popup) {
            DesktopTrayPopup.WIFI -> {
                val n = state.network
                Text(if (n.wifiConnected) "${n.ssid.ifBlank { "Wi-Fi Connected" }} (${n.band.ifBlank { "Wi-Fi" }})" else "Wi-Fi Disconnected", color = SteamColors.KdeAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Status: ${if (n.online) "Online" else "Offline"} · Speed: ${n.linkSpeedMbps} Mbps", color = SteamColors.TextSecondary, fontSize = 11.sp)
                Text("IPv4: ${n.ipAddress.ifBlank { "—" }} · Signal: ${n.signalBars}/4", color = SteamColors.TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                if (!n.hasLocationPermission) {
                    SteamActionButton("Allow SSID Permission", modifier = Modifier.fillMaxWidth(), onClick = onRequestPermissions)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SteamActionButton("Configure Wi-Fi", Icons.Rounded.Wifi, primary = true, modifier = Modifier.weight(1f)) { onOpenPanel("wifi") }
                    SteamActionButton("Refresh", Icons.Rounded.Refresh, onClick = onRefreshNetwork)
                }
            }
            DesktopTrayPopup.BLUETOOTH -> {
                val n = state.network
                Text(if (n.bluetoothEnabled) "Bluetooth Enabled (${n.bluetoothDevices.size} paired)" else "Bluetooth Off", color = if (n.bluetoothEnabled) SteamColors.KdeAccent else SteamColors.TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                if (!n.hasBluetoothPermission) {
                    SteamActionButton("Grant Bluetooth Permission", modifier = Modifier.fillMaxWidth(), onClick = onRequestPermissions)
                }
                n.bluetoothDevices.take(5).forEach { dev ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(SteamColors.KdeWindowContent).padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(dev.name, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text(if (dev.connected) "Connected" else dev.kind, color = if (dev.connected) SteamColors.SteamGreen else SteamColors.TextMuted, fontSize = 10.sp)
                    }
                }
                SteamActionButton("Pair / Manage Bluetooth", Icons.Rounded.Bluetooth, primary = true, modifier = Modifier.fillMaxWidth()) { onOpenPanel("bluetooth") }
            }
            DesktopTrayPopup.BATTERY -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CircularBatteryGauge(level = state.battery.level, charging = state.battery.charging, size = 76.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(state.battery.statusLabel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("${state.battery.tempC}°C · ${state.battery.voltageMv} mV", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("Profile: ${state.settings.powerMode.label}", color = SteamColors.KdeAccent, fontSize = 11.sp)
                    }
                }
                SteamSliderRow("OLED Brightness", "${state.settings.brightnessPercent}%", state.settings.brightnessPercent.toFloat(), 10f..100f) { v ->
                    onUpdateSettings { it.copy(brightnessPercent = v.toInt()) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SteamActionButton("Sleep", Icons.Rounded.Bedtime, modifier = Modifier.weight(1f), onClick = onSleep)
                    SteamActionButton("Gaming Mode", Icons.Rounded.SportsEsports, green = true, modifier = Modifier.weight(1f), onClick = onReturnToGamingMode)
                }
            }
            DesktopTrayPopup.AUDIO -> {
                SteamSliderRow("Master Volume", if (state.settings.muted) "Muted" else "${state.settings.volumePercent}%", state.settings.volumePercent.toFloat(), 0f..100f) { v ->
                    onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) }
                }
                SteamToggleRow("Mute Audio", checked = state.settings.muted) { c -> onUpdateSettings { it.copy(muted = c) } }
                SteamToggleRow("SteamOS UI Sound FX", checked = state.settings.uiSoundsEnabled) { c -> onUpdateSettings { it.copy(uiSoundsEnabled = c) } }
            }
            DesktopTrayPopup.NOTIFICATIONS -> {
                if (state.notifications.isEmpty()) {
                    Text("No recent notifications.", color = SteamColors.TextMuted, fontSize = 11.sp)
                } else {
                    state.notifications.take(5).forEach { n ->
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(SteamColors.KdeWindowContent).padding(8.dp)
                        ) {
                            Text(n.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(n.body, color = SteamColors.TextSecondary, fontSize = 10.sp)
                        }
                    }
                    SteamActionButton("Clear All", Icons.Rounded.ClearAll, modifier = Modifier.fillMaxWidth(), onClick = onClearNotifications)
                }
            }
            DesktopTrayPopup.NONE -> {}
        }
    }
}

@Composable
private fun DolphinFileManagerContent(
    listing: DirListing,
    externalSdPath: String?,
    onNavigate: (String) -> Unit,
    onGrantPermission: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(SteamColors.KdeWindow).padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            SteamActionButton("Up", Icons.Rounded.ArrowUpward) { onNavigate(listing.parent) }
            SteamActionButton("Internal") { onNavigate("/storage/emulated/0") }
            SteamActionButton("Downloads") { onNavigate("/storage/emulated/0/Download") }
            if (externalSdPath != null) {
                SteamActionButton("microSD") { onNavigate(externalSdPath) }
            }
            Text(listing.path, color = SteamColors.KdeAccent, fontSize = 11.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 6.dp))
        }

        if (!listing.readable) {
            Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(listing.error.ifBlank { "Storage access required" }, color = SteamColors.WarningAmber, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                SteamActionButton("Grant All Files Access", Icons.Rounded.Folder, primary = true, onClick = onGrantPermission)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                items(listing.entries, key = { it.path }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .clickable(enabled = entry.isDir) { onNavigate(entry.path) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            Icon(if (entry.isDir) Icons.Rounded.Folder else Icons.Rounded.InsertDriveFile, contentDescription = null, tint = if (entry.isDir) SteamColors.KdeAccent else SteamColors.TextSecondary, modifier = Modifier.size(16.dp))
                            Text(entry.name, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (entry.romTag.isNotEmpty()) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(2.dp)).background(SteamColors.SteamBlue.copy(alpha = 0.25f)).padding(horizontal = 5.dp, vertical = 1.dp)) {
                                    Text(entry.romTag, color = SteamColors.SteamBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(if (entry.isDir) "DIR" else formatFileSize(entry.sizeBytes), color = SteamColors.TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String = when {
    bytes >= 1024L * 1024 * 1024 -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> "${bytes / 1024} KB"
    else -> "$bytes B"
}

@Composable
private fun KonsoleTerminalContent(history: List<TerminalEntry>, onRun: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0D12)).padding(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            listOf("flipfetch", "uname -a", "df -h /data", "free -m", "clear").forEach { cmd ->
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(3.dp)).background(SteamColors.DeckSurface).clickable { onRun(cmd) }.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(cmd, color = SteamColors.SteamGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(history) { item ->
                Column {
                    Text("flip2@flipos:~$ ${item.command}", color = SteamColors.KdeAccent, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text(item.output, color = Color(0xFFD6E2F0), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Enter shell command...", fontSize = 11.sp) },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White),
                modifier = Modifier.weight(1f).height(46.dp)
            )
            SteamActionButton("Run", primary = true) {
                if (input.isNotBlank()) { onRun(input); input = "" }
            }
        }
    }
}

@Composable
private fun SystemMonitorContent(
    telemetry: LiveTelemetry,
    cpuHistory: List<Float>,
    battery: BatteryInfo,
    probe: HardwareProbe
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (telemetry.rustEngineActive) "RUST NATIVE KERNEL TELEMETRY (LIVE)" else "SYSTEM MONITOR", color = SteamColors.KdeAccent, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        TelemetrySparklineChart(
            values = cpuHistory,
            maxValue = 100f,
            lineColor = SteamColors.KdeAccent,
            modifier = Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF101318)).padding(6.dp)
        )
        MonitorBar("CPU Usage (${telemetry.cpuMhz} MHz)", telemetry.cpuPercent / 100f, "${telemetry.cpuPercent.toInt()}%", SteamColors.SteamBlue)
        MonitorBar("GPU Usage (${telemetry.gpuMhz} MHz)", telemetry.gpuPercent / 100f, "${telemetry.gpuPercent.toInt()}%", SteamColors.PurpleAccent)
        val ramRatio = if (telemetry.ramTotalMb > 0) telemetry.ramUsedMb.toFloat() / telemetry.ramTotalMb.toFloat() else 0f
        MonitorBar("Memory (RAM)", ramRatio, "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB", SteamColors.SteamGreen)
        MonitorBar("SoC Temperature", (telemetry.socTempC / 100f).coerceIn(0f, 1f), "${telemetry.socTempC} °C", if (telemetry.socTempC > 70f) SteamColors.DangerRed else SteamColors.WarningAmber)
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SteamColors.BorderSubtle))
        Text("Clusters: ${telemetry.clusterMhz.joinToString(" · ") { "${it}MHz" }.ifBlank { "Reading..." }}", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Text("Battery: ${battery.level}% · ${battery.tempC}°C · ${battery.voltageMv} mV · Root: ${if (probe.hasRoot) "Active" else "Stock"}", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun MonitorBar(label: String, progress: Float, valueText: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = color, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        Box(modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(2.dp)).background(SteamColors.DeckSurfaceAlt)) {
            Box(modifier = Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().background(color))
        }
    }
}

@Composable
private fun DesktopAppLauncherContent(
    games: List<GameApp>,
    onLaunch: (GameApp) -> Unit,
    onTogglePin: (String) -> Unit
) {
    var filter by remember { mutableStateOf("") }
    val shown = remember(games, filter) {
        val q = filter.trim().lowercase(Locale.US)
        if (q.isEmpty()) games else games.filter { it.title.lowercase(Locale.US).contains(q) || it.platform.lowercase(Locale.US).contains(q) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it },
            placeholder = { Text("Search installed Android apps & emulators...", fontSize = 11.sp) },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, color = Color.White),
            modifier = Modifier.fillMaxWidth().padding(10.dp).height(44.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 120.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(shown, key = { it.packageName }) { app ->
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(SteamColors.KdeWindow).clickable { onLaunch(app) }.padding(10.dp)
                ) {
                    IconButton(onClick = { onTogglePin(app.packageName) }, modifier = Modifier.align(Alignment.TopEnd).size(24.dp)) {
                        Icon(Icons.Rounded.PushPin, contentDescription = "Pin", tint = if (app.pinnedToDesktop) SteamColors.KdeAccent else SteamColors.TextMuted, modifier = Modifier.size(14.dp))
                    }
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        GameCardArtwork(app = app, showVerifiedBadge = false, modifier = Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)))
                        Text(app.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(app.platform, color = SteamColors.TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GamepadDiagnosticContent(gamepad: GamepadDiagnosticState, onTestHaptic: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Controller: ${gamepad.controllerName}", color = SteamColors.KdeAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Last Input: ${gamepad.lastEventLabel}", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            SteamActionButton("Test Rumble", Icons.Rounded.Vibration, primary = true, onClick = onTestHaptic)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StickVisualizer("Left Stick", gamepad.leftStickX, gamepad.leftStickY)
            StickVisualizer("Right Stick", gamepad.rightStickX, gamepad.rightStickY)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f)) { MonitorBar("L2 Trigger", gamepad.l2Trigger, "${(gamepad.l2Trigger * 100).toInt()}%", SteamColors.SteamBlue) }
            Box(Modifier.weight(1f)) { MonitorBar("R2 Trigger", gamepad.r2Trigger, "${(gamepad.r2Trigger * 100).toInt()}%", SteamColors.SteamGreen) }
        }
        Text("Active Buttons: ${if (gamepad.pressedButtons.isEmpty()) "None" else gamepad.pressedButtons.joinToString(", ")}", color = SteamColors.TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun StickVisualizer(label: String, x: Float, y: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(modifier = Modifier.size(90.dp).clip(CircleShape).background(SteamColors.DeckSurface).border(1.dp, SteamColors.BorderSubtle, CircleShape)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension * 0.36f
            drawLine(Color.White.copy(alpha = 0.15f), Offset(cx, 0f), Offset(cx, size.height))
            drawLine(Color.White.copy(alpha = 0.15f), Offset(0f, cy), Offset(size.width, cy))
            drawCircle(SteamColors.KdeAccent, 10.dp.toPx(), Offset(cx + x.coerceIn(-1f, 1f) * radius, cy + y.coerceIn(-1f, 1f) * radius))
        }
        Text(String.format(Locale.US, "%s (%.2f, %.2f)", label, x, y), color = SteamColors.TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun KateNotesContent(text: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = onChange,
        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = Color(0xFFE2E8F0)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF101318),
            unfocusedContainerColor = Color(0xFF101318),
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxSize().padding(6.dp)
    )
}

@Composable
private fun DesktopSettingsContent(
    state: FlipOsUiState,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onOpenPanel: (String) -> Unit,
    onOpenRetroid: (String) -> Unit
) {
    val s = state.settings
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SteamNotchedSelector(
            label = "Plasma Wallpaper",
            valueText = s.desktopWallpaper.label,
            options = DesktopWallpaperStyle.entries,
            selected = s.desktopWallpaper,
            optionLabel = { it.label.substringBefore(" ") }
        ) { wp -> onUpdateSettings { it.copy(desktopWallpaper = wp) } }
        SteamToggleRow("Show Desktop Hardware Widgets", checked = s.desktopShowWidgets) { c -> onUpdateSettings { it.copy(desktopShowWidgets = c) } }
        SteamSliderRow("OLED Brightness", "${s.brightnessPercent}%", s.brightnessPercent.toFloat(), 10f..100f) { v -> onUpdateSettings { it.copy(brightnessPercent = v.toInt()) } }
        SteamSliderRow("System Volume", "${s.volumePercent}%", s.volumePercent.toFloat(), 0f..100f) { v -> onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) } }
        SteamSliderRow("Joystick Cursor Speed", String.format(Locale.US, "%.1fx", s.desktopCursorSpeed), s.desktopCursorSpeed, 0.4f..2.2f) { v -> onUpdateSettings { it.copy(desktopCursorSpeed = v) } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SteamActionButton("Wi-Fi", Icons.Rounded.Wifi, primary = true) { onOpenPanel("wifi") }
            SteamActionButton("Bluetooth", Icons.Rounded.Bluetooth) { onOpenPanel("bluetooth") }
            SteamActionButton("Retroid", Icons.Rounded.Settings) { onOpenRetroid("handheld") }
        }
    }
}
