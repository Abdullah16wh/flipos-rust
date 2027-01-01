package com.flipos.nativeos.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.*
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.theme.SteamColors
import java.util.Locale

@Composable
fun QuickAccessDrawer(
    state: FlipOsUiState,
    onClose: () -> Unit,
    onTabChange: (QuickAccessTab) -> Unit,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onClearNotifications: () -> Unit,
    onExpandShade: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onOpenRetroid: (String) -> Unit,
    onRequestPermissions: () -> Unit,
    onRefreshNetwork: () -> Unit,
    onRecheckProbe: () -> Unit,
    onPreviewBootSplash: () -> Unit,
    onOpenChordGuide: () -> Unit,
    onTestHaptic: () -> Unit,
    onSleep: () -> Unit,
    onRestartUi: () -> Unit,
    onSwitchDesktop: () -> Unit
) {
    AnimatedVisibility(visible = state.quickAccessOpen, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xA605080C))
                .clickable(onClick = onClose)
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        AnimatedVisibility(
            visible = state.quickAccessOpen,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(436.dp)
                    .background(SteamColors.DeckDrawer)
                    .border(0.5.dp, SteamColors.BorderSubtle)
                    .clickable(enabled = false) {}
            ) {
                // Content Pane
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = state.quickAccessTab.label.uppercase(Locale.US),
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Text("LB / RB to switch QAM tabs", color = SteamColors.TextMuted, fontSize = 10.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .clickable(onClick = onClose)
                                .padding(4.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SteamColors.TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SteamColors.BorderSubtle))

                    when (state.quickAccessTab) {
                        QuickAccessTab.NOTIFICATIONS -> QamNotificationsTab(state, onClearNotifications)
                        QuickAccessTab.QUICK -> QamQuickTab(state, onUpdateSettings, onExpandShade, onOpenPanel, onSleep, onSwitchDesktop)
                        QuickAccessTab.PERFORMANCE -> QamPerformanceTab(state, onUpdateSettings, onOpenRetroid)
                        QuickAccessTab.NETWORK -> QamNetworkBluetoothTab(state, onOpenPanel, onRequestPermissions, onRefreshNetwork)
                        QuickAccessTab.BATTERY -> QamBatteryPowerTab(state, onUpdateSettings, onSleep, onRestartUi, onSwitchDesktop, onOpenPanel)
                        QuickAccessTab.CONTROLLER -> QamControllerTab(state, onUpdateSettings, onTestHaptic, onOpenRetroid)
                        QuickAccessTab.HELP -> QamHelpBootTab(state, onUpdateSettings, onRecheckProbe, onPreviewBootSplash, onOpenChordGuide, onOpenRetroid)
                    }
                }

                // Right Vertical SteamOS 7-Tab Icon Rail (Solid White Active Block!)
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(54.dp)
                        .background(SteamColors.DeckRail)
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QamRailIcon(Icons.Rounded.Notifications, state.quickAccessTab == QuickAccessTab.NOTIFICATIONS, state.unreadNotificationCount > 0) {
                        onTabChange(QuickAccessTab.NOTIFICATIONS)
                    }
                    QamRailIcon(Icons.Rounded.Tune, state.quickAccessTab == QuickAccessTab.QUICK) {
                        onTabChange(QuickAccessTab.QUICK)
                    }
                    QamRailIcon(Icons.Rounded.Bolt, state.quickAccessTab == QuickAccessTab.PERFORMANCE) {
                        onTabChange(QuickAccessTab.PERFORMANCE)
                    }
                    QamRailIcon(Icons.Rounded.Wifi, state.quickAccessTab == QuickAccessTab.NETWORK) {
                        onTabChange(QuickAccessTab.NETWORK)
                    }
                    QamRailIcon(Icons.Rounded.BatteryChargingFull, state.quickAccessTab == QuickAccessTab.BATTERY) {
                        onTabChange(QuickAccessTab.BATTERY)
                    }
                    QamRailIcon(Icons.Rounded.Gamepad, state.quickAccessTab == QuickAccessTab.CONTROLLER) {
                        onTabChange(QuickAccessTab.CONTROLLER)
                    }
                    QamRailIcon(Icons.Rounded.HelpOutline, state.quickAccessTab == QuickAccessTab.HELP) {
                        onTabChange(QuickAccessTab.HELP)
                    }
                }
            }
        }
    }
}

@Composable
private fun QamRailIcon(icon: ImageVector, active: Boolean, hasDot: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (active) SteamColors.FocusWhite else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) SteamColors.FocusTextDark else SteamColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        if (hasDot && !active) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(SteamColors.SteamGreen)
            )
        }
    }
}

@Composable
private fun QamNotificationsTab(state: FlipOsUiState, onClear: () -> Unit) {
    if (state.notifications.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(SteamColors.DeckSurface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.NotificationsNone, contentDescription = null, tint = SteamColors.TextMuted, modifier = Modifier.size(32.dp))
            Text("No notifications", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("System alerts, APK scans, and hardware status appear here.", color = SteamColors.TextMuted, fontSize = 11.sp)
        }
    } else {
        SteamActionButton("Clear All Notifications", icon = Icons.Rounded.ClearAll, modifier = Modifier.fillMaxWidth(), onClick = onClear)
        state.notifications.forEach { n ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(3.dp))
                    .background(SteamColors.DeckSurface)
                    .border(
                        width = if (n.unread) 1.dp else 0.dp,
                        color = if (n.unread) SteamColors.SteamBlue.copy(alpha = 0.6f) else Color.Transparent,
                        shape = RoundedCornerShape(3.dp)
                    )
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(n.category.uppercase(Locale.US), color = SteamColors.SteamBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Text(n.timeLabel, color = SteamColors.TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
                Text(n.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(n.body, color = SteamColors.TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun QamQuickTab(
    state: FlipOsUiState,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onExpandShade: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onSleep: () -> Unit,
    onSwitchDesktop: () -> Unit
) {
    val s = state.settings
    SteamSliderRow("Brightness", "${s.brightnessPercent}%", s.brightnessPercent.toFloat(), 10f..100f) { v ->
        onUpdateSettings { it.copy(brightnessPercent = v.toInt()) }
    }
    SteamSliderRow("Audio Volume", if (s.muted) "Muted" else "${s.volumePercent}%", s.volumePercent.toFloat(), 0f..100f) { v ->
        onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) }
    }
    SteamToggleRow("Mute Audio", checked = s.muted) { c -> onUpdateSettings { it.copy(muted = c) } }
    SteamToggleRow("SteamOS UI Sound FX", "Rust 44.1kHz procedural synth", s.uiSoundsEnabled) { c -> onUpdateSettings { it.copy(uiSoundsEnabled = c) } }
    SteamToggleRow("Night Mode", "Warm OLED amber filter", s.nightMode) { c -> onUpdateSettings { it.copy(nightMode = c) } }
    SteamToggleRow("Pure Black OLED Canvas", "Switch from Valve Slate to 0% black", s.oledPureBlack) { c -> onUpdateSettings { it.copy(oledPureBlack = c) } }

    SteamSectionHeader("QUICK ACTIONS")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SteamActionButton(
            label = if (state.network.ssid.isNotBlank()) state.network.ssid else "Wi-Fi",
            icon = Icons.Rounded.Wifi,
            primary = state.network.wifiConnected,
            modifier = Modifier.weight(1f),
            onClick = { onOpenPanel("wifi") }
        )
        SteamActionButton(
            label = "BT (${state.network.bluetoothDevices.size})",
            icon = Icons.Rounded.Bluetooth,
            primary = state.network.bluetoothEnabled,
            modifier = Modifier.weight(1f),
            onClick = { onOpenPanel("bluetooth") }
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SteamActionButton("Sleep", Icons.Rounded.Bedtime, modifier = Modifier.weight(1f), onClick = onSleep)
        SteamActionButton("Desktop", Icons.Rounded.Computer, primary = true, modifier = Modifier.weight(1f), onClick = onSwitchDesktop)
    }
    SteamActionButton("Expand Retroid Shade", Icons.Rounded.ExpandMore, modifier = Modifier.fillMaxWidth(), onClick = onExpandShade)
}

@Composable
private fun QamPerformanceTab(
    state: FlipOsUiState,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onOpenRetroid: (String) -> Unit
) {
    val s = state.settings
    val t = state.telemetry

    // Live Rust Dual Telemetry Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (t.rustEngineActive) "RUST KERNEL TELEMETRY" else "TELEMETRY", color = SteamColors.SteamBlue, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Text("${t.socTempC.toInt()}°C · ${t.cpuMhz}MHz", color = SteamColors.SteamGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        TelemetrySparklineChart(
            values = state.cpuHistory,
            maxValue = 100f,
            lineColor = SteamColors.SteamBlue,
            modifier = Modifier.fillMaxWidth().height(46.dp)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CPU ${t.cpuPercent.toInt()}%  GPU ${t.gpuPercent.toInt()}%", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text("RAM ${t.ramUsedMb}/${t.ramTotalMb}MB", color = SteamColors.TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }
    }

    SteamNotchedSelector(
        label = "Performance Overlay Level",
        valueText = s.overlayLevel.label,
        options = OverlayLevel.entries,
        selected = s.overlayLevel,
        optionLabel = { "${it.level}" },
        onSelect = { lvl -> onUpdateSettings { it.copy(overlayLevel = lvl) } }
    )

    SteamNotchedSelector(
        label = "Framerate Limit",
        valueText = if (s.frameLimitFps <= 0) "Off" else "${s.frameLimitFps} FPS",
        options = listOf(30, 40, 45, 60, 0),
        selected = s.frameLimitFps,
        optionLabel = { if (it == 0) "OFF" else "$it" },
        onSelect = { fps -> onUpdateSettings { it.copy(frameLimitFps = fps) } }
    )

    SteamToggleRow("Advanced Performance View", "Scaling, TDP, fan curve & shading", s.advancedPerfView) { c ->
        onUpdateSettings { it.copy(advancedPerfView = c) }
    }

    if (s.advancedPerfView) {
        SteamNotchedSelector(
            label = "Scaling Filter",
            valueText = s.scalingFilter.label,
            options = ScalingFilter.entries,
            selected = s.scalingFilter,
            optionLabel = { it.label.take(4) },
            onSelect = { sf -> onUpdateSettings { it.copy(scalingFilter = sf) } }
        )

        SteamToggleRow("Allow Tearing", "Lower input latency (disables VSync)", s.allowTearing) { c ->
            onUpdateSettings { it.copy(allowTearing = c) }
        }
        SteamToggleRow("Half Rate Shading", "Power saving 2x2 variable shading", s.halfRateShading) { c ->
            onUpdateSettings { it.copy(halfRateShading = c) }
        }

        SteamNotchedSelector(
            label = "Power Profile (Governor)",
            valueText = s.powerMode.label,
            options = PowerMode.entries,
            selected = s.powerMode,
            optionLabel = {
                when (it) {
                    PowerMode.BATTERY_SAVER -> "Saver"
                    PowerMode.STANDARD -> "Std"
                    PowerMode.HIGH_PERFORMANCE -> "Perf"
                }
            },
            onSelect = { pm -> onUpdateSettings { it.copy(powerMode = pm) } }
        )

        SteamNotchedSelector(
            label = "Fan Curve",
            valueText = if (s.manualFanEnabled) "Manual ${s.manualFanPercent}%" else s.fanMode.label,
            options = FanMode.entries,
            selected = s.fanMode,
            optionLabel = { it.label },
            onSelect = { fm -> onUpdateSettings { it.copy(fanMode = fm, manualFanEnabled = false) } }
        )

        SteamToggleRow("Manual Fan PWM Override", checked = s.manualFanEnabled) { c ->
            onUpdateSettings { it.copy(manualFanEnabled = c) }
        }
        if (s.manualFanEnabled) {
            SteamSliderRow("Fan PWM Target", "${s.manualFanPercent}%", s.manualFanPercent.toFloat(), 0f..100f) { v ->
                onUpdateSettings { it.copy(manualFanPercent = v.toInt()) }
            }
        }
    }

    state.hardwareMessage?.let { msg ->
        Text(
            text = msg,
            color = SteamColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(SteamColors.DeckSurface)
                .padding(10.dp)
        )
    }

    SteamActionButton(
        label = "Open Retroid Handheld Settings",
        icon = Icons.Rounded.OpenInNew,
        primary = true,
        modifier = Modifier.fillMaxWidth(),
        onClick = { onOpenRetroid("performance") }
    )
}

@Composable
private fun QamNetworkBluetoothTab(
    state: FlipOsUiState,
    onOpenPanel: (String) -> Unit,
    onRequestPermissions: () -> Unit,
    onRefresh: () -> Unit
) {
    val n = state.network
    SteamSectionHeader("WI-FI", if (n.online) "ONLINE" else "OFFLINE")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(if (n.wifiConnected) n.ssid.ifBlank { "Wi-Fi Connected" } else "Disconnected", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        ProbeRow("Band / Speed", "${n.band.ifBlank { "—" }} · ${if (n.linkSpeedMbps > 0) "${n.linkSpeedMbps} Mbps" else "—"}")
        ProbeRow("IPv4 Address", n.ipAddress.ifBlank { "—" })
        ProbeRow("Signal", "${n.signalBars} / 4 bars")
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SteamActionButton("Wi-Fi Networks", Icons.Rounded.Wifi, primary = true, modifier = Modifier.weight(1f)) { onOpenPanel("wifi") }
            SteamActionButton("Refresh", Icons.Rounded.Refresh, onClick = onRefresh)
        }
    }

    SteamSectionHeader("BLUETOOTH", if (n.bluetoothEnabled) "ENABLED" else "OFF")
    if (!n.hasBluetoothPermission || !n.hasLocationPermission) {
        SteamActionButton("Grant Wi-Fi SSID & Bluetooth Permissions", primary = true, modifier = Modifier.fillMaxWidth(), onClick = onRequestPermissions)
    }

    if (n.bluetoothDevices.isEmpty()) {
        Text(
            text = if (n.bluetoothEnabled) "No paired Bluetooth devices found." else "Enable Bluetooth to connect controllers or headsets.",
            color = SteamColors.TextMuted,
            fontSize = 11.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(SteamColors.DeckSurface)
                .padding(12.dp)
        )
    } else {
        n.bluetoothDevices.take(8).forEach { dev ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(3.dp))
                    .background(SteamColors.DeckSurface)
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = when (dev.kind) {
                            "Controller" -> Icons.Rounded.Gamepad
                            "Audio" -> Icons.Rounded.Headphones
                            else -> Icons.Rounded.Devices
                        },
                        contentDescription = null,
                        tint = if (dev.connected) SteamColors.SteamGreen else SteamColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(dev.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(dev.kind, color = SteamColors.TextMuted, fontSize = 10.sp)
                    }
                }
                Text(
                    text = if (dev.connected) "CONNECTED" else "PAIRED",
                    color = if (dev.connected) SteamColors.SteamGreen else SteamColors.TextMuted,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    SteamActionButton("Pair / Manage Bluetooth", Icons.Rounded.Bluetooth, primary = true, modifier = Modifier.fillMaxWidth()) { onOpenPanel("bluetooth") }
}

@Composable
private fun QamBatteryPowerTab(
    state: FlipOsUiState,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onSleep: () -> Unit,
    onRestartUi: () -> Unit,
    onSwitchDesktop: () -> Unit,
    onOpenPanel: (String) -> Unit
) {
    val b = state.battery
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurface)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CircularBatteryGauge(level = b.level, charging = b.charging, size = 112.dp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            MiniStat("TEMP", "${b.tempC}°C")
            MiniStat("VOLTAGE", "${b.voltageMv}mV")
            MiniStat("STATE", b.statusLabel)
        }
    }

    SteamToggleRow("Wake-Up Boot Movie", "Animate on resume from OLED sleep", state.settings.playWakeSplash) { c ->
        onUpdateSettings { it.copy(playWakeSplash = c) }
    }
    SteamToggleRow("OLED Sleep Pixel Shift", "Prevents static burn-in", state.settings.sleepBurnInShift) { c ->
        onUpdateSettings { it.copy(sleepBurnInShift = c) }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SteamActionButton("Sleep", Icons.Rounded.Bedtime, primary = true, modifier = Modifier.weight(1f), onClick = onSleep)
        SteamActionButton("Desktop", Icons.Rounded.Computer, modifier = Modifier.weight(1f), onClick = onSwitchDesktop)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SteamActionButton("Restart UI", Icons.Rounded.RestartAlt, modifier = Modifier.weight(1f), onClick = onRestartUi)
        SteamActionButton("Usage", Icons.Rounded.BatteryStd, modifier = Modifier.weight(1f)) { onOpenPanel("battery") }
    }
}

@Composable
private fun MiniStat(k: String, v: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(k, color = SteamColors.TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
        Text(v, color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun QamControllerTab(
    state: FlipOsUiState,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onTestHaptic: () -> Unit,
    onOpenRetroid: (String) -> Unit
) {
    val s = state.settings
    SteamNotchedSelector(
        label = "Face Button Layout",
        valueText = if (s.controllerLayout == ControllerLayout.XBOX) "Xbox" else "Nintendo",
        options = ControllerLayout.entries,
        selected = s.controllerLayout,
        optionLabel = { if (it == ControllerLayout.XBOX) "Xbox (A/B)" else "Nintendo (B/A)" },
        onSelect = { lay -> onUpdateSettings { it.copy(controllerLayout = lay) } }
    )

    SteamSliderRow("Stick Deadzone", "${s.deadzonePercent}%", s.deadzonePercent.toFloat(), 8f..35f) { v ->
        onUpdateSettings { it.copy(deadzonePercent = v.toInt()) }
    }
    SteamSliderRow("Desktop Cursor Speed", String.format(Locale.US, "%.1fx", s.desktopCursorSpeed), s.desktopCursorSpeed, 0.4f..2.2f) { v ->
        onUpdateSettings { it.copy(desktopCursorSpeed = v) }
    }
    SteamToggleRow("Navigation Haptics", checked = s.hapticsEnabled) { c -> onUpdateSettings { it.copy(hapticsEnabled = c) } }
    SteamActionButton("Test Haptic Pulse", Icons.Rounded.Vibration, modifier = Modifier.fillMaxWidth(), onClick = onTestHaptic)

    SteamSectionHeader("JOYSTICK RGB RINGS", s.stickRgbEffect.label)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurface)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val swatches = listOf(
            "#1A9FFF" to Color(0xFF1A9FFF),
            "#59BF40" to Color(0xFF59BF40),
            "#A855F7" to Color(0xFFA855F7),
            "#EF4444" to Color(0xFFEF4444),
            "#F59E0B" to Color(0xFFF59E0B),
            "#FFFFFF" to Color.White
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            swatches.forEach { (hex, col) ->
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(col)
                        .border(if (!s.stickLedOff && s.stickLedHex == hex) 2.5.dp else 1.dp, if (!s.stickLedOff && s.stickLedHex == hex) Color.White else SteamColors.BorderSubtle, CircleShape)
                        .clickable { onUpdateSettings { it.copy(stickLedOff = false, stickLedHex = hex) } }
                )
            }
        }
        StickRgbRingPreview(s.stickRgbEffect.label, s.stickLedHex, s.stickLedBrightness, s.stickLedOff, size = 44.dp)
    }

    SteamNotchedSelector(
        label = "LED Effect",
        valueText = s.stickRgbEffect.label,
        options = StickRgbEffect.entries,
        selected = s.stickRgbEffect,
        optionLabel = { it.label.take(6) },
        onSelect = { eff -> onUpdateSettings { it.copy(stickRgbEffect = eff, stickLedOff = eff == StickRgbEffect.OFF) } }
    )
    SteamSliderRow("LED Brightness", "${s.stickLedBrightness}%", s.stickLedBrightness.toFloat(), 10f..100f) { v ->
        onUpdateSettings { it.copy(stickLedBrightness = v.toInt()) }
    }
    SteamActionButton("Open Retroid RGB Settings", Icons.Rounded.OpenInNew, modifier = Modifier.fillMaxWidth()) { onOpenRetroid("led") }
}

@Composable
private fun QamHelpBootTab(
    state: FlipOsUiState,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onRecheckProbe: () -> Unit,
    onPreviewBootSplash: () -> Unit,
    onOpenChordGuide: () -> Unit,
    onOpenRetroid: (String) -> Unit
) {
    SteamActionButton("View Controller Chord Shortcuts", Icons.Rounded.KeyboardCommandKey, primary = true, modifier = Modifier.fillMaxWidth(), onClick = onOpenChordGuide)

    SteamSectionHeader("BOOT-UP MOVIE", state.settings.bootSplashStyle.label)
    BootSplashStyle.entries.forEach { st ->
        val sel = state.settings.bootSplashStyle == st
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(if (sel) SteamColors.FocusWhite else SteamColors.DeckSurface)
                .clickable { onUpdateSettings { it.copy(bootSplashStyle = st, customBootAccentHex = "") } }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(st.label, color = if (sel) SteamColors.FocusTextDark else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(st.description, color = if (sel) SteamColors.FocusTextDark.copy(alpha = 0.7f) else SteamColors.TextMuted, fontSize = 10.sp)
            }
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(st.accentHex)))
        }
    }
    SteamActionButton("Preview Boot-Up Movie", Icons.Rounded.PlayArrow, green = true, modifier = Modifier.fillMaxWidth(), onClick = onPreviewBootSplash)

    SteamSectionHeader("KERNEL & ROOT PROBE")
    val p = state.hardwareProbe
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurface)
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ProbeRow("Rust Core", if (state.telemetry.rustEngineActive) "Loaded (JNI)" else "Fallback")
        ProbeRow("Kernel", state.telemetry.kernelVersion)
        ProbeRow("Root (su)", if (p.hasRoot) "Granted" else "Unrooted")
        ProbeRow("Sysfs Nodes", "Fan ${p.fanNodes.size} · LED ${p.ledNodes.size} · CPU ${p.cpuNodes.size}")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SteamActionButton("Re-Probe", Icons.Rounded.Refresh, modifier = Modifier.weight(1f), onClick = onRecheckProbe)
        SteamActionButton("Retroid App", Icons.Rounded.Settings, modifier = Modifier.weight(1f)) { onOpenRetroid("handheld") }
    }
}

@Composable
private fun ProbeRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = SteamColors.TextMuted, fontSize = 11.sp)
        Text(value, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }
}
