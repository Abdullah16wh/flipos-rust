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
import kotlin.math.roundToInt

@Composable
fun DesktopModeScreen(
    state: FlipOsUiState,
    onReturnToGamingMode: () -> Unit,
    onSleep: () -> Unit,
    onOpenWindow: (DesktopAppId) -> Unit,
    onCloseWindow: (DesktopAppId) -> Unit,
    onMinimizeWindow: (DesktopAppId) -> Unit,
    onToggleMaximizeWindow: (DesktopAppId) -> Unit,
    onFocusWindow: (DesktopAppId) -> Unit,
    onDragWindow: (DesktopAppId, Float, Float) -> Unit,
    onToggleKickoff: (Boolean?) -> Unit,
    onToggleTrayPopup: (DesktopTrayPopup) -> Unit,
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

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Animated SteamOS KDE Plasma OLED Wallpaper
        KdePlasmaAnimatedWallpaper(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = state.kickoffMenuOpen || state.desktopTrayPopup != DesktopTrayPopup.NONE) {
                    onToggleKickoff(false)
                    onToggleTrayPopup(DesktopTrayPopup.NONE)
                }
        )

        // 2. Desktop Shortcut Columns: Core OS Tools + Real Installed Android Apps
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 14.dp, bottom = 56.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Column 1: Core Desktop Shortcuts
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DesktopShortcutIcon(
                    icon = Icons.Rounded.SportsEsports,
                    label = "Return to\nGaming Mode",
                    tint = SteamColors.SteamBlue,
                    highlight = true,
                    onClick = onReturnToGamingMode
                )
                DesktopShortcutIcon(
                    icon = Icons.Rounded.Folder,
                    label = "Dolphin\nFiles",
                    tint = Color(0xFF3DAEE9),
                    onClick = { onOpenWindow(DesktopAppId.DOLPHIN) }
                )
                DesktopShortcutIcon(
                    icon = Icons.Rounded.Terminal,
                    label = "Konsole\nTerminal",
                    tint = Color(0xFF59BF40),
                    onClick = { onOpenWindow(DesktopAppId.KONSOLE) }
                )
                DesktopShortcutIcon(
                    icon = Icons.Rounded.Memory,
                    label = "System\nMonitor",
                    tint = Color(0xFFA855F7),
                    onClick = { onOpenWindow(DesktopAppId.SYSTEM_MONITOR) }
                )
                DesktopShortcutIcon(
                    icon = Icons.Rounded.Apps,
                    label = "Discover\nAll Apps",
                    tint = Color(0xFFF5A623),
                    onClick = { onOpenWindow(DesktopAppId.APP_LAUNCHER) }
                )
                DesktopShortcutIcon(
                    icon = Icons.Rounded.Gamepad,
                    label = "Gamepad\nTester",
                    tint = Color(0xFF22D3EE),
                    onClick = { onOpenWindow(DesktopAppId.GAMEPAD_TESTER) }
                )
                DesktopShortcutIcon(
                    icon = Icons.Rounded.EditNote,
                    label = "Kate\nNotes",
                    tint = Color(0xFF60A5FA),
                    onClick = { onOpenWindow(DesktopAppId.KATE_NOTES) }
                )
                DesktopShortcutIcon(
                    icon = Icons.Rounded.Settings,
                    label = "System\nSettings",
                    tint = SteamColors.TextPrimary,
                    onClick = { onOpenWindow(DesktopAppId.SYSTEM_SETTINGS) }
                )
            }

            // Column 2 & 3: Real Installed Android Games, Emulators & Apps right on the Desktop!
            val desktopApps = state.desktopShortcutApps
            if (desktopApps.isNotEmpty()) {
                val colA = desktopApps.take(5)
                val colB = desktopApps.drop(5).take(5)
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colA.forEach { app ->
                        DesktopAndroidAppIcon(app = app, onClick = { onLaunchApp(app) })
                    }
                }
                if (colB.isNotEmpty()) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        colB.forEach { app ->
                            DesktopAndroidAppIcon(app = app, onClick = { onLaunchApp(app) })
                        }
                    }
                }
            }
        }

        // Subtle Top-Right Desktop Joystick Controls Hint Pill (when no maximized window)
        if (state.desktopWindows.none { it.maximized && !it.minimized }) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xB80A0E16))
                    .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Mouse, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(14.dp))
                Text(
                    text = "L-Stick: Cursor · Hold A: Click/Drag · R-Stick: Scroll · LB/RB: Windows",
                    color = SteamColors.TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // 3. Multi-Window KDE Breeze Floating Window Layer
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
                KdeFloatingWindow(
                    window = win,
                    isActive = isTop,
                    onFocus = { onFocusWindow(win.appId) },
                    onMinimize = { onMinimizeWindow(win.appId) },
                    onToggleMaximize = { onToggleMaximizeWindow(win.appId) },
                    onClose = { onCloseWindow(win.appId) },
                    onDrag = { dx, dy -> onDragWindow(win.appId, dx, dy) }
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

        // 4. KDE Plasma Kickoff Start Menu Popup
        AnimatedVisibility(
            visible = state.kickoffMenuOpen,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 8.dp, bottom = 52.dp)
                .zIndex(900f)
        ) {
            KickoffStartMenu(
                state = state,
                onOpenWindow = onOpenWindow,
                onLaunchApp = onLaunchApp,
                onSleep = onSleep,
                onReturnToGamingMode = onReturnToGamingMode
            )
        }

        // 5. KDE Plasma System Tray Popups (Wi-Fi, Bluetooth, Battery, Audio)
        AnimatedVisibility(
            visible = state.desktopTrayPopup != DesktopTrayPopup.NONE,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 52.dp)
                .zIndex(920f)
        ) {
            DesktopTrayFlyout(
                popup = state.desktopTrayPopup,
                state = state,
                onClose = { onToggleTrayPopup(DesktopTrayPopup.NONE) },
                onUpdateSettings = onUpdateSettings,
                onRequestPermissions = onRequestPermissions,
                onRefreshNetwork = onRefreshNetwork,
                onOpenPanel = onOpenPanel,
                onSleep = onSleep,
                onReturnToGamingMode = onReturnToGamingMode
            )
        }

        // 6. KDE Plasma Bottom Taskbar Panel
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(46.dp)
                .background(SteamColors.KdePanel)
                .border(0.5.dp, SteamColors.BorderSubtle)
                .padding(horizontal = 8.dp)
                .zIndex(950f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (state.kickoffMenuOpen) SteamColors.SteamBlue else SteamColors.DeckSurfaceAlt)
                        .clickable { onToggleKickoff(null) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DesktopPlasmaLogo(size = 17.dp)
                    Text("FlipOS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }

                IconButton(onClick = { onOpenWindow(DesktopAppId.DOLPHIN) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Folder, contentDescription = "Dolphin", tint = Color(0xFF3DAEE9), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onOpenWindow(DesktopAppId.KONSOLE) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Terminal, contentDescription = "Konsole", tint = SteamColors.SteamGreen, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onOpenWindow(DesktopAppId.APP_LAUNCHER) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Apps, contentDescription = "Discover", tint = Color(0xFFF5A623), modifier = Modifier.size(18.dp))
                }

                state.desktopWindows.forEach { win ->
                    val active = !win.minimized && state.desktopWindows.filterNot { it.minimized }.maxByOrNull { it.zIndex }?.appId == win.appId
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) SteamColors.SteamBlue.copy(alpha = 0.26f) else SteamColors.DeckSurface)
                            .border(
                                width = if (active) 1.dp else 0.dp,
                                color = if (active) SteamColors.SteamBlue.copy(alpha = 0.75f) else Color.Transparent,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable {
                                if (active) onMinimizeWindow(win.appId) else onFocusWindow(win.appId)
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = win.appId.title.substringBefore(" —"),
                            color = if (win.minimized) SteamColors.TextMuted else Color.White,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            // Right KDE System Tray (Clickable Audio, Wi-Fi, Bluetooth, Battery, Gaming Mode)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SteamColors.SteamBlueDeep)
                        .clickable(onClick = onReturnToGamingMode)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    FlipOsLogoMark(size = 15.dp, animated = false)
                    Text("Gaming", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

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
                    tint = if (state.network.bluetoothEnabled) SteamColors.SteamBlue else SteamColors.TextMuted
                ) { onToggleTrayPopup(DesktopTrayPopup.BLUETOOTH) }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (state.desktopTrayPopup == DesktopTrayPopup.BATTERY) SteamColors.SteamBlue.copy(alpha = 0.28f) else Color.Transparent)
                        .clickable { onToggleTrayPopup(DesktopTrayPopup.BATTERY) }
                        .padding(horizontal = 7.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (state.battery.charging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                        contentDescription = "Battery",
                        tint = if (state.battery.charging) SteamColors.SteamGreen else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${state.battery.level}%",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = clock,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // 7. Hardware Joystick Virtual Mouse Cursor Overlay (Always on top!)
        if (state.desktopCursor.visible) {
            DesktopJoystickCursor(
                cursor = state.desktopCursor,
                modifier = Modifier.fillMaxSize().zIndex(1000f)
            )
        }
    }
}

@Composable
private fun TrayIconButton(
    icon: ImageVector,
    active: Boolean,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) SteamColors.SteamBlue.copy(alpha = 0.30f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun DesktopJoystickCursor(
    cursor: DesktopCursorState,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val x = cursor.xPx
        val y = cursor.yPx
        if (cursor.pressing) {
            drawCircle(
                color = SteamColors.SteamBlue.copy(alpha = 0.32f),
                radius = 18.dp.toPx(),
                center = Offset(x, y)
            )
            drawCircle(
                color = SteamColors.SteamBlue,
                radius = 18.dp.toPx(),
                center = Offset(x, y),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }
        // Crisp KDE Breeze dark pointer arrow with luminous blue border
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
            color = if (cursor.pressing) SteamColors.SteamBlue else Color.White,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = SteamColors.SteamBlue,
            radius = 2.6.dp.toPx(),
            center = Offset(x, y)
        )
    }
}

@Composable
private fun DesktopTrayFlyout(
    popup: DesktopTrayPopup,
    state: FlipOsUiState,
    onClose: () -> Unit,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onRequestPermissions: () -> Unit,
    onRefreshNetwork: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onSleep: () -> Unit,
    onReturnToGamingMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(330.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SteamColors.KdeWindow)
            .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(enabled = false) {}
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when (popup) {
                    DesktopTrayPopup.WIFI -> "Networks & Internet"
                    DesktopTrayPopup.BLUETOOTH -> "Bluetooth Devices"
                    DesktopTrayPopup.BATTERY -> "Battery & Power"
                    DesktopTrayPopup.AUDIO -> "Audio & Volume"
                    DesktopTrayPopup.NONE -> ""
                },
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onClose, modifier = Modifier.size(26.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SteamColors.TextSecondary, modifier = Modifier.size(16.dp))
            }
        }
        HorizontalDivider(color = SteamColors.BorderSubtle)

        when (popup) {
            DesktopTrayPopup.WIFI -> {
                val n = state.network
                Text(
                    text = if (n.wifiConnected) "${n.ssid.ifBlank { "Wi-Fi Connected" }} (${n.band.ifBlank { "Wi-Fi" }})" else "Wi-Fi Disconnected",
                    color = SteamColors.SteamBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Status: ${if (n.online) "Online" else "Offline"} · Speed: ${n.linkSpeedMbps} Mbps", color = SteamColors.TextSecondary, fontSize = 11.sp)
                Text("IPv4: ${n.ipAddress.ifBlank { "—" }} · Signal: ${n.signalBars}/4", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                if (!n.hasLocationPermission) {
                    OutlinedButton(onClick = onRequestPermissions, modifier = Modifier.fillMaxWidth()) {
                        Text("Allow SSID Access", fontSize = 11.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onOpenPanel("wifi") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)) {
                        Text("Select Wi-Fi", fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = onRefreshNetwork) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                    }
                }
            }
            DesktopTrayPopup.BLUETOOTH -> {
                val n = state.network
                Text(
                    text = if (n.bluetoothEnabled) "Bluetooth Enabled (${n.bluetoothDevices.size} paired)" else "Bluetooth is Off",
                    color = if (n.bluetoothEnabled) SteamColors.SteamBlue else SteamColors.TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                if (!n.hasBluetoothPermission) {
                    OutlinedButton(onClick = onRequestPermissions, modifier = Modifier.fillMaxWidth()) {
                        Text("Grant Bluetooth Permission", fontSize = 11.sp)
                    }
                }
                n.bluetoothDevices.take(5).forEach { dev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SteamColors.DeckSurface)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(dev.name, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text(
                            text = if (dev.connected) "Connected" else dev.kind,
                            color = if (dev.connected) SteamColors.SteamGreen else SteamColors.TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
                Button(onClick = { onOpenPanel("bluetooth") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)) {
                    Text("Open Bluetooth Pairing", fontSize = 11.sp)
                }
            }
            DesktopTrayPopup.BATTERY -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CircularBatteryGauge(level = state.battery.level, charging = state.battery.charging, size = 78.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(state.battery.statusLabel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("${state.battery.tempC}°C · ${state.battery.voltageMv} mV", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("Mode: ${state.settings.powerMode.label}", color = SteamColors.SteamBlue, fontSize = 11.sp)
                    }
                }
                QamSlider("OLED Brightness", "${state.settings.brightnessPercent}%", state.settings.brightnessPercent.toFloat(), 10f..100f) { v ->
                    onUpdateSettings { it.copy(brightnessPercent = v.toInt()) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onSleep, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = SteamColors.DeckSurfaceAlt)) {
                        Text("Sleep", fontSize = 11.sp)
                    }
                    Button(onClick = onReturnToGamingMode, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamGreen)) {
                        Text("Gaming Mode", fontSize = 11.sp)
                    }
                }
            }
            DesktopTrayPopup.AUDIO -> {
                QamSlider("Master Volume", if (state.settings.muted) "Muted" else "${state.settings.volumePercent}%", state.settings.volumePercent.toFloat(), 0f..100f) { v ->
                    onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) }
                }
                QamToggle("Mute Output", state.settings.muted) { c -> onUpdateSettings { it.copy(muted = c) } }
                QamToggle("UI Sound FX", state.settings.uiSoundsEnabled) { c -> onUpdateSettings { it.copy(uiSoundsEnabled = c) } }
            }
            DesktopTrayPopup.NONE -> {}
        }
    }
}

@Composable
private fun DesktopAndroidAppIcon(app: GameApp, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(84.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.36f))
            .border(1.dp, app.accentColor.copy(alpha = 0.30f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp))
            )
        } else {
            Icon(Icons.Rounded.SportsEsports, contentDescription = app.title, tint = app.accentColor, modifier = Modifier.size(30.dp))
        }
        Text(
            text = app.title,
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun KdePlasmaAnimatedWallpaper(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "kdeWall")
    val drift by infinite.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(tween(8000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wallDrift"
    )
    Canvas(modifier = modifier.background(Color(0xFF050810))) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF06101E), Color(0xFF0D213D), Color(0xFF050810)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        val p1 = Path().apply {
            moveTo(0f, h * (0.72f + drift))
            lineTo(w * (0.48f - drift), h * 0.18f)
            lineTo(w, h * (0.84f - drift))
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = p1,
            brush = Brush.linearGradient(
                listOf(Color(0xFF0E63C7).copy(alpha = 0.34f), Color(0xFF1A9FFF).copy(alpha = 0.08f))
            )
        )
        val p2 = Path().apply {
            moveTo(w * (0.28f + drift), h)
            lineTo(w * (0.76f + drift * 0.7f), h * 0.12f)
            lineTo(w, h * 0.48f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = p2,
            brush = Brush.linearGradient(
                listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color(0xFF0B1020).copy(alpha = 0.48f))
            )
        )
    }
}

@Composable
private fun DesktopShortcutIcon(
    icon: ImageVector,
    label: String,
    tint: Color,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(84.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlight) SteamColors.SteamBlue.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.36f))
            .border(
                1.dp,
                if (highlight) SteamColors.SteamBlue.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(25.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun KdeFloatingWindow(
    window: DesktopWindowState,
    isActive: Boolean,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val baseModifier = if (window.maximized) {
        Modifier
            .fillMaxSize()
            .padding(6.dp)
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

    Column(
        modifier = baseModifier
            .clip(RoundedCornerShape(11.dp))
            .background(SteamColors.KdeWindow)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) SteamColors.SteamBlue else SteamColors.BorderSubtle,
                shape = RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onFocus)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .background(if (isActive) SteamColors.KdeTitleBar else Color(0xFF171C26))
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
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = window.appId.title,
                color = if (isActive) Color.White else SteamColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WindowCtrlBtn(Icons.Rounded.Remove, Color(0xFF64748B), onMinimize)
                WindowCtrlBtn(Icons.Rounded.CropSquare, Color(0xFF3DAEE9), onToggleMaximize)
                WindowCtrlBtn(Icons.Rounded.Close, SteamColors.DangerRed, onClose)
            }
        }
        HorizontalDivider(color = SteamColors.BorderSubtle)
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

@Composable
private fun WindowCtrlBtn(icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.24f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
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
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141923))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = { onNavigate(listing.parent) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Up", modifier = Modifier.size(14.dp))
            }
            OutlinedButton(
                onClick = { onNavigate("/storage/emulated/0") },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp)
            ) { Text("Internal", fontSize = 10.sp) }
            OutlinedButton(
                onClick = { onNavigate("/storage/emulated/0/Download") },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp)
            ) { Text("Downloads", fontSize = 10.sp) }
            if (externalSdPath != null) {
                OutlinedButton(
                    onClick = { onNavigate(externalSdPath) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) { Text("microSD", fontSize = 10.sp) }
            }
            Text(
                text = listing.path,
                color = SteamColors.SteamBlue,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            )
        }

        if (!listing.readable) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(listing.error.ifBlank { "Storage access required" }, color = SteamColors.WarningAmber, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onGrantPermission, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)) {
                    Text("Grant All Files Access", fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                items(listing.entries, key = { it.path }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .clickable(enabled = entry.isDir) { onNavigate(entry.path) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (entry.isDir) Icons.Rounded.Folder else Icons.Rounded.InsertDriveFile,
                                contentDescription = null,
                                tint = if (entry.isDir) Color(0xFF3DAEE9) else SteamColors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(entry.name, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (entry.romTag.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SteamColors.SteamBlue.copy(alpha = 0.25f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(entry.romTag, color = SteamColors.SteamBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = if (entry.isDir) "DIR" else formatFileSize(entry.sizeBytes),
                            color = SteamColors.TextMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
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
private fun KonsoleTerminalContent(
    history: List<TerminalEntry>,
    onRun: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D12))
            .padding(10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            listOf("flipfetch", "uname -a", "df -h /data", "free -m", "clear").forEach { cmd ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SteamColors.DeckSurfaceAlt)
                        .clickable { onRun(cmd) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(cmd, color = SteamColors.SteamGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(history) { item ->
                Column {
                    Text(
                        text = "flip2@flipos:~$ ${item.command}",
                        color = SteamColors.SteamBlue,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.output,
                        color = Color(0xFFD6E2F0),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Enter shell command (e.g. ls /storage/emulated/0)...", fontSize = 11.sp) },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White),
                modifier = Modifier.weight(1f).height(46.dp)
            )
            Button(
                onClick = {
                    if (input.isNotBlank()) {
                        onRun(input)
                        input = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)
            ) {
                Text("Run", fontSize = 11.sp)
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (telemetry.rustEngineActive) "RUST NATIVE KERNEL TELEMETRY (LIVE)" else "SYSTEM MONITOR",
            color = SteamColors.SteamBlue,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )

        TelemetrySparklineChart(
            values = cpuHistory,
            maxValue = 100f,
            lineColor = SteamColors.SteamBlue,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0E131D))
                .padding(6.dp)
        )

        MonitorBar("CPU Usage (${telemetry.cpuMhz} MHz)", telemetry.cpuPercent / 100f, "${telemetry.cpuPercent.toInt()}%", SteamColors.SteamBlue)
        MonitorBar("GPU Usage (${telemetry.gpuMhz} MHz)", telemetry.gpuPercent / 100f, "${telemetry.gpuPercent.toInt()}%", Color(0xFFA855F7))
        val ramRatio = if (telemetry.ramTotalMb > 0) telemetry.ramUsedMb.toFloat() / telemetry.ramTotalMb.toFloat() else 0f
        MonitorBar("Memory (RAM)", ramRatio, "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB", SteamColors.SteamGreen)
        MonitorBar("SoC Temperature", (telemetry.socTempC / 100f).coerceIn(0f, 1f), "${telemetry.socTempC} °C", if (telemetry.socTempC > 70f) SteamColors.DangerRed else SteamColors.WarningAmber)

        HorizontalDivider(color = SteamColors.BorderSubtle)
        Text("Clusters: ${telemetry.clusterMhz.joinToString(" · ") { "${it}MHz" }.ifBlank { "Reading..." }}", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Text("Battery: ${battery.level}% · ${battery.tempC}°C · ${battery.voltageMv} mV", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Text("Kernel: ${telemetry.kernelVersion} · Root: ${if (probe.hasRoot) "Active" else "Unrooted"}", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun MonitorBar(label: String, progress: Float, valueText: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = color, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = color,
            trackColor = SteamColors.DeckSurfaceAlt,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
        )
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
        if (q.isEmpty()) games else games.filter {
            it.title.lowercase(Locale.US).contains(q) || it.platform.lowercase(Locale.US).contains(q)
        }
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
            columns = GridCells.Adaptive(minSize = 124.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(shown, key = { it.packageName }) { app ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SteamColors.DeckSurface)
                        .clickable { onLaunch(app) }
                        .padding(10.dp)
                ) {
                    IconButton(
                        onClick = { onTogglePin(app.packageName) },
                        modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pin to desktop",
                            tint = if (app.pinnedToDesktop) SteamColors.SteamBlue else SteamColors.TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GameCardArtwork(app = app, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)))
                        Text(app.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(app.platform, color = SteamColors.TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GamepadDiagnosticContent(
    gamepad: GamepadDiagnosticState,
    onTestHaptic: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Controller: ${gamepad.controllerName}", color = SteamColors.SteamBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Last Input: ${gamepad.lastEventLabel}", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            OutlinedButton(onClick = onTestHaptic, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                Text("Test Rumble", fontSize = 11.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StickVisualizer("Left Stick", gamepad.leftStickX, gamepad.leftStickY)
            StickVisualizer("Right Stick", gamepad.rightStickX, gamepad.rightStickY)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                MonitorBar("L2 Trigger", gamepad.l2Trigger, "${(gamepad.l2Trigger * 100).toInt()}%", SteamColors.SteamBlue)
            }
            Box(modifier = Modifier.weight(1f)) {
                MonitorBar("R2 Trigger", gamepad.r2Trigger, "${(gamepad.r2Trigger * 100).toInt()}%", SteamColors.SteamGreen)
            }
        }
        Text(
            text = "Active Buttons: ${if (gamepad.pressedButtons.isEmpty()) "None" else gamepad.pressedButtons.joinToString(", ")}",
            color = SteamColors.TextSecondary,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun StickVisualizer(label: String, x: Float, y: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(SteamColors.DeckSurface)
                .border(1.dp, SteamColors.BorderSubtle, CircleShape)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension * 0.36f
            drawLine(Color.White.copy(alpha = 0.15f), Offset(cx, 0f), Offset(cx, size.height))
            drawLine(Color.White.copy(alpha = 0.15f), Offset(0f, cy), Offset(size.width, cy))
            drawCircle(
                color = SteamColors.SteamBlue,
                radius = 10.dp.toPx(),
                center = Offset(cx + x.coerceIn(-1f, 1f) * radius, cy + y.coerceIn(-1f, 1f) * radius)
            )
        }
        Text(
            text = String.format(Locale.US, "%s (%.2f, %.2f)", label, x, y),
            color = SteamColors.TextSecondary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun KateNotesContent(
    text: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = text,
        onValueChange = onChange,
        textStyle = LocalTextStyle.current.copy(
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            color = Color(0xFFE2E8F0)
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF0E121A),
            unfocusedContainerColor = Color(0xFF0E121A),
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QamSlider("OLED Brightness", "${s.brightnessPercent}%", s.brightnessPercent.toFloat(), 10f..100f) { v ->
            onUpdateSettings { it.copy(brightnessPercent = v.toInt()) }
        }
        QamSlider("System Volume", "${s.volumePercent}%", s.volumePercent.toFloat(), 0f..100f) { v ->
            onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) }
        }
        QamSlider(
            "Joystick Cursor Speed",
            String.format(Locale.US, "%.1fx", s.desktopCursorSpeed),
            s.desktopCursorSpeed,
            0.4f..2.2f
        ) { v -> onUpdateSettings { it.copy(desktopCursorSpeed = v) } }
        QamToggle("Night Mode Warm Filter", s.nightMode) { c -> onUpdateSettings { it.copy(nightMode = c) } }
        QamToggle("Rust UI Sound FX", s.uiSoundsEnabled) { c -> onUpdateSettings { it.copy(uiSoundsEnabled = c) } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onOpenPanel("wifi") }, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)) {
                Text("Wi-Fi", fontSize = 11.sp)
            }
            Button(onClick = { onOpenPanel("bluetooth") }, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.DeckSurfaceAlt)) {
                Text("Bluetooth", fontSize = 11.sp)
            }
            Button(onClick = { onOpenRetroid("handheld") }, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.DeckSurfaceAlt)) {
                Text("Retroid Settings", fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun KickoffStartMenu(
    state: FlipOsUiState,
    onOpenWindow: (DesktopAppId) -> Unit,
    onLaunchApp: (GameApp) -> Unit,
    onSleep: () -> Unit,
    onReturnToGamingMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(355.dp)
            .height(390.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.KdeWindow)
            .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FlipOsLogoMark(size = 24.dp, animated = true)
                Text("FlipOS Desktop Launcher", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = SteamColors.BorderSubtle)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(DesktopAppId.entries) { appId ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenWindow(appId) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Layers, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(16.dp))
                        Text(appId.title, color = Color.White, fontSize = 12.sp)
                    }
                }
                if (state.games.isNotEmpty()) {
                    item {
                        Text(
                            "INSTALLED ANDROID APPS & GAMES",
                            color = SteamColors.TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, start = 8.dp)
                        )
                    }
                    items(state.games.take(15), key = { "kick_${it.packageName}" }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onLaunchApp(app) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(app.title, color = SteamColors.TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(app.platform, color = SteamColors.TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            OutlinedButton(onClick = onSleep, shape = RoundedCornerShape(8.dp)) {
                Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Sleep", fontSize = 11.sp)
            }
            Button(
                onClick = onReturnToGamingMode,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamGreen),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Gaming Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
