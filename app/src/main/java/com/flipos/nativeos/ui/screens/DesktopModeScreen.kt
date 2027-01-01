package com.flipos.nativeos.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
import com.flipos.nativeos.ui.components.GameCardArtwork
import com.flipos.nativeos.ui.components.QamSlider
import com.flipos.nativeos.ui.components.QamToggle
import com.flipos.nativeos.ui.components.rememberLiveClock
import com.flipos.nativeos.ui.theme.SteamColors
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DesktopModeScreen(
    state: FlipOsUiState,
    onReturnToGamingMode: () -> Unit,
    onOpenWindow: (DesktopAppId) -> Unit,
    onCloseWindow: (DesktopAppId) -> Unit,
    onMinimizeWindow: (DesktopAppId) -> Unit,
    onToggleMaximizeWindow: (DesktopAppId) -> Unit,
    onFocusWindow: (DesktopAppId) -> Unit,
    onDragWindow: (DesktopAppId, Float, Float) -> Unit,
    onToggleKickoff: (Boolean?) -> Unit,
    onNavigateDir: (String) -> Unit,
    onRunTerminal: (String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onLaunchApp: (GameApp) -> Unit,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onOpenPanel: (String) -> Unit,
    onOpenRetroid: (String) -> Unit,
    onOpenStoragePermission: () -> Unit,
    onTestHaptic: () -> Unit
) {
    val clock = rememberLiveClock(state.settings.use24HourClock)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. SteamOS KDE Plasma OLED Geometric Wallpaper
        KdePlasmaWallpaper(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = state.kickoffMenuOpen) { onToggleKickoff(false) }
        )

        // 2. Desktop Shortcut Icons Grid (left side, just like SteamOS Desktop)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 14.dp, bottom = 56.dp)
                .verticalScroll(rememberScrollState()),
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
                label = "Discover\nApps",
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

        // 3. Multi-Window KDE Breeze Floating Window Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 44.dp)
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
                            battery = state.battery,
                            probe = state.hardwareProbe
                        )
                        DesktopAppId.APP_LAUNCHER -> DesktopAppLauncherContent(
                            games = state.games,
                            onLaunch = onLaunchApp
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
        if (state.kickoffMenuOpen) {
            KickoffStartMenu(
                state = state,
                onOpenWindow = onOpenWindow,
                onLaunchApp = onLaunchApp,
                onReturnToGamingMode = onReturnToGamingMode,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, bottom = 50.dp)
                    .zIndex(900f)
            )
        }

        // 5. KDE Plasma Bottom Taskbar Panel
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(44.dp)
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
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (state.kickoffMenuOpen) SteamColors.SteamBlue else SteamColors.DeckSurfaceAlt)
                        .clickable { onToggleKickoff(null) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.SportsEsports, contentDescription = "Menu", tint = Color.White, modifier = Modifier.size(17.dp))
                    Text("FlipOS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(onClick = { onOpenWindow(DesktopAppId.DOLPHIN) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Folder, contentDescription = "Dolphin", tint = Color(0xFF3DAEE9), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onOpenWindow(DesktopAppId.KONSOLE) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Terminal, contentDescription = "Konsole", tint = SteamColors.SteamGreen, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onOpenWindow(DesktopAppId.SYSTEM_MONITOR) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Memory, contentDescription = "Monitor", tint = Color(0xFFA855F7), modifier = Modifier.size(18.dp))
                }

                state.desktopWindows.forEach { win ->
                    val active = !win.minimized && state.desktopWindows.filterNot { it.minimized }.maxByOrNull { it.zIndex }?.appId == win.appId
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) SteamColors.SteamBlue.copy(alpha = 0.24f) else SteamColors.DeckSurface)
                            .border(
                                width = if (active) 1.dp else 0.dp,
                                color = if (active) SteamColors.SteamBlue.copy(alpha = 0.7f) else Color.Transparent,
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SteamColors.SteamBlueDeep)
                        .clickable(onClick = onReturnToGamingMode)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Gaming Mode", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                if (state.telemetry.socTempC > 0f) {
                    Text(
                        text = "${state.telemetry.socTempC.toInt()}°C",
                        color = SteamColors.SteamBlue,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Icon(
                    imageVector = if (state.network.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${state.battery.level}%",
                    color = if (state.battery.charging) SteamColors.SteamGreen else Color.White,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = clock,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun KdePlasmaWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(Color(0xFF060911))) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF07111F), Color(0xFF0C1E38), Color(0xFF050810)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        val p1 = Path().apply {
            moveTo(0f, h * 0.72f)
            lineTo(w * 0.48f, h * 0.20f)
            lineTo(w, h * 0.85f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = p1,
            brush = Brush.linearGradient(
                listOf(Color(0xFF0E63C7).copy(alpha = 0.30f), Color(0xFF1A9FFF).copy(alpha = 0.09f))
            )
        )
        val p2 = Path().apply {
            moveTo(w * 0.28f, h)
            lineTo(w * 0.76f, h * 0.14f)
            lineTo(w, h * 0.48f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = p2,
            brush = Brush.linearGradient(
                listOf(Color(0xFF3DAEE9).copy(alpha = 0.22f), Color(0xFF0B1020).copy(alpha = 0.45f))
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
            .background(if (highlight) SteamColors.SteamBlue.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.35f))
            .border(
                1.dp,
                if (highlight) SteamColors.SteamBlue.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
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
            .clip(RoundedCornerShape(10.dp))
            .background(SteamColors.KdeWindow)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) SteamColors.SteamBlue else SteamColors.BorderSubtle,
                shape = RoundedCornerShape(10.dp)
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
            ) {
                Text("Internal", fontSize = 10.sp)
            }
            OutlinedButton(
                onClick = { onNavigate("/storage/emulated/0/Download") },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text("Downloads", fontSize = 10.sp)
            }
            if (externalSdPath != null) {
                OutlinedButton(
                    onClick = { onNavigate(externalSdPath) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("microSD", fontSize = 10.sp)
                }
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
    battery: BatteryInfo,
    probe: HardwareProbe
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (telemetry.rustEngineActive) "RUST NATIVE KERNEL TELEMETRY (LIVE)" else "SYSTEM MONITOR",
            color = SteamColors.SteamBlue,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )

        MonitorBar("CPU Usage (${telemetry.cpuMhz} MHz)", telemetry.cpuPercent / 100f, "${telemetry.cpuPercent.toInt()}%", SteamColors.SteamBlue)
        MonitorBar("GPU Usage (${telemetry.gpuMhz} MHz)", telemetry.gpuPercent / 100f, "${telemetry.gpuPercent.toInt()}%", Color(0xFFA855F7))
        val ramRatio = if (telemetry.ramTotalMb > 0) telemetry.ramUsedMb.toFloat() / telemetry.ramTotalMb.toFloat() else 0f
        MonitorBar("Memory (RAM)", ramRatio, "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB", SteamColors.SteamGreen)
        MonitorBar("SoC Temperature", (telemetry.socTempC / 100f).coerceIn(0f, 1f), "${telemetry.socTempC} °C", if (telemetry.socTempC > 70f) SteamColors.DangerRed else SteamColors.WarningAmber)

        HorizontalDivider(color = SteamColors.BorderSubtle)
        Text("Clusters: ${telemetry.clusterMhz.joinToString(" · ") { "${it}MHz" }.ifBlank { "Reading..." }}", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Text("Battery: ${battery.level}% · ${battery.tempC}°C · ${battery.voltageMv} mV", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Text("Kernel: ${telemetry.kernelVersion}", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Text("Root: ${if (probe.hasRoot) "Active" else "Unrooted"} · Fan Nodes: ${probe.fanNodes.size} · LED Nodes: ${probe.ledNodes.size}", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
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
    onLaunch: (GameApp) -> Unit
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
            placeholder = { Text("Filter installed apps & emulators...", fontSize = 11.sp) },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, color = Color.White),
            modifier = Modifier.fillMaxWidth().padding(10.dp).height(44.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 118.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(shown, key = { it.packageName }) { app ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SteamColors.DeckSurface)
                        .clickable { onLaunch(app) }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameCardArtwork(app = app, modifier = Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)))
                    Text(app.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(app.platform, color = SteamColors.TextMuted, fontSize = 10.sp)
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
        QamToggle("Night Mode Warm Filter", s.nightMode) { c ->
            onUpdateSettings { it.copy(nightMode = c) }
        }
        QamToggle("Rust UI Sound FX", s.uiSoundsEnabled) { c ->
            onUpdateSettings { it.copy(uiSoundsEnabled = c) }
        }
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
    onReturnToGamingMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(345.dp)
            .height(380.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.KdeWindow)
            .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Text("FlipOS Desktop Launcher", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
                            "INSTALLED APPS",
                            color = SteamColors.TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, start = 8.dp)
                        )
                    }
                    items(state.games.take(12), key = { "kick_${it.packageName}" }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onLaunchApp(app) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(app.title, color = SteamColors.TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(app.platform, color = SteamColors.TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        Button(
            onClick = onReturnToGamingMode,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamGreen),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Return to Gaming Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
