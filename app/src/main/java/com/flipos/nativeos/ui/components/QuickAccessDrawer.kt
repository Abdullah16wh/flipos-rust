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
import androidx.compose.material3.*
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
    onExpandShade: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onOpenRetroid: (String) -> Unit,
    onRequestPermissions: () -> Unit,
    onRefreshNetwork: () -> Unit,
    onRecheckProbe: () -> Unit,
    onPreviewBootSplash: () -> Unit,
    onTestHaptic: () -> Unit,
    onSleep: () -> Unit,
    onRestartUi: () -> Unit,
    onSwitchDesktop: () -> Unit
) {
    AnimatedVisibility(visible = state.quickAccessOpen, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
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
                    .width(430.dp)
                    .background(SteamColors.DeckDrawer)
                    .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.25f))
                    .clickable(enabled = false) {}
            ) {
                // Content Area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = state.quickAccessTab.label,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Use LB / RB to switch tabs",
                                color = SteamColors.TextMuted,
                                fontSize = 10.sp
                            )
                        }
                        IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SteamColors.TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }

                    HorizontalDivider(color = SteamColors.BorderSubtle)

                    when (state.quickAccessTab) {
                        QuickAccessTab.QUICK -> QamQuickTab(
                            state = state,
                            onUpdateSettings = onUpdateSettings,
                            onExpandShade = onExpandShade,
                            onOpenPanel = onOpenPanel,
                            onSleep = onSleep,
                            onSwitchDesktop = onSwitchDesktop
                        )
                        QuickAccessTab.PERFORMANCE -> QamPerformanceTab(
                            state = state,
                            onUpdateSettings = onUpdateSettings,
                            onOpenRetroid = onOpenRetroid
                        )
                        QuickAccessTab.NETWORK -> QamNetworkBluetoothTab(
                            state = state,
                            onOpenPanel = onOpenPanel,
                            onRequestPermissions = onRequestPermissions,
                            onRefresh = onRefreshNetwork
                        )
                        QuickAccessTab.BATTERY -> QamBatteryPowerTab(
                            state = state,
                            onUpdateSettings = onUpdateSettings,
                            onSleep = onSleep,
                            onRestartUi = onRestartUi,
                            onSwitchDesktop = onSwitchDesktop,
                            onOpenPanel = onOpenPanel
                        )
                        QuickAccessTab.CONTROLLER -> QamControllerTab(
                            state = state,
                            onUpdateSettings = onUpdateSettings,
                            onTestHaptic = onTestHaptic,
                            onOpenRetroid = onOpenRetroid
                        )
                        QuickAccessTab.SYSTEM -> QamSystemBootTab(
                            state = state,
                            onUpdateSettings = onUpdateSettings,
                            onRecheckProbe = onRecheckProbe,
                            onPreviewBootSplash = onPreviewBootSplash,
                            onOpenRetroid = onOpenRetroid
                        )
                    }
                }

                // Right Vertical SteamOS 6-Icon Rail
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(56.dp)
                        .background(Color(0xFF0A0E15))
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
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
                    QamRailIcon(Icons.Rounded.AutoAwesome, state.quickAccessTab == QuickAccessTab.SYSTEM) {
                        onTabChange(QuickAccessTab.SYSTEM)
                    }
                }
            }
        }
    }
}

@Composable
private fun QamRailIcon(icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (active) SteamColors.SteamBlue else Color.Transparent)
            .border(
                1.dp,
                if (active) Color.White.copy(alpha = 0.45f) else Color.Transparent,
                RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (active) Color.White else SteamColors.TextSecondary, modifier = Modifier.size(20.dp))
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
    QamSlider("OLED Brightness", "${s.brightnessPercent}%", s.brightnessPercent.toFloat(), 10f..100f) { v ->
        onUpdateSettings { it.copy(brightnessPercent = v.toInt()) }
    }
    QamSlider("System Volume", if (s.muted) "Muted" else "${s.volumePercent}%", s.volumePercent.toFloat(), 0f..100f) { v ->
        onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) }
    }
    QamToggle("Mute Audio", s.muted) { checked -> onUpdateSettings { it.copy(muted = checked) } }
    QamToggle("SteamOS UI Sound FX (Rust)", s.uiSoundsEnabled) { checked -> onUpdateSettings { it.copy(uiSoundsEnabled = checked) } }
    QamToggle("Night Mode Warm OLED Tint", s.nightMode) { checked -> onUpdateSettings { it.copy(nightMode = checked) } }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        QamActionTile(
            icon = Icons.Rounded.Wifi,
            label = if (state.network.ssid.isNotBlank()) state.network.ssid else "Wi-Fi",
            active = state.network.wifiConnected,
            modifier = Modifier.weight(1f),
            onClick = { onOpenPanel("wifi") }
        )
        QamActionTile(
            icon = Icons.Rounded.Bluetooth,
            label = if (state.network.bluetoothEnabled) "BT (${state.network.bluetoothDevices.size})" else "Bluetooth",
            active = state.network.bluetoothEnabled,
            modifier = Modifier.weight(1f),
            onClick = { onOpenPanel("bluetooth") }
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        QamActionTile(
            icon = Icons.Rounded.Bedtime,
            label = "Sleep OLED",
            active = false,
            modifier = Modifier.weight(1f),
            onClick = onSleep
        )
        QamActionTile(
            icon = Icons.Rounded.Computer,
            label = "Desktop Mode",
            active = false,
            modifier = Modifier.weight(1f),
            onClick = onSwitchDesktop
        )
    }

    OutlinedButton(onClick = onExpandShade, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Pull Down Retroid Quick Settings Shade", fontSize = 11.sp)
    }
}

@Composable
private fun QamPerformanceTab(
    state: FlipOsUiState,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onOpenRetroid: (String) -> Unit
) {
    val s = state.settings
    val t = state.telemetry

    // Live Rust Telemetry + Sparkline Graph Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.DeckSurface)
            .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = if (t.rustEngineActive) "RUST LIVE TELEMETRY" else "TELEMETRY",
                color = SteamColors.SteamBlue,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text("${t.socTempC.toInt()}°C", color = SteamColors.SteamGreen, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        TelemetrySparklineChart(
            values = state.cpuHistory,
            maxValue = 100f,
            lineColor = SteamColors.SteamBlue,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CPU ${t.cpuPercent.toInt()}% · ${t.cpuMhz}MHz", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text("GPU ${t.gpuPercent.toInt()}% · RAM ${t.ramUsedMb}MB", color = SteamColors.TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }
    }

    Text("Performance Overlay: ${s.overlayLevel.label}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        OverlayLevel.entries.forEach { lvl ->
            val selected = s.overlayLevel == lvl
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) SteamColors.SteamBlue else SteamColors.DeckSurface)
                    .clickable { onUpdateSettings { it.copy(overlayLevel = lvl) } }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("${lvl.level}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Text("Power Profile", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        PowerMode.entries.forEach { pm ->
            val selected = s.powerMode == pm
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) SteamColors.SteamBlue else SteamColors.DeckSurface)
                    .clickable { onUpdateSettings { it.copy(powerMode = pm) } }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (pm) {
                        PowerMode.BATTERY_SAVER -> "Saver"
                        PowerMode.STANDARD -> "Standard"
                        PowerMode.HIGH_PERFORMANCE -> "Perf"
                    },
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    Text("Fan Curve", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        FanMode.entries.forEach { fm ->
            val selected = !s.manualFanEnabled && s.fanMode == fm
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) SteamColors.SteamBlue else SteamColors.DeckSurface)
                    .clickable { onUpdateSettings { it.copy(fanMode = fm, manualFanEnabled = false) } }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(fm.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    QamToggle("Manual Fan Override", s.manualFanEnabled) { checked ->
        onUpdateSettings { it.copy(manualFanEnabled = checked) }
    }
    if (s.manualFanEnabled) {
        QamSlider("Fan PWM Target", "${s.manualFanPercent}%", s.manualFanPercent.toFloat(), 0f..100f) { v ->
            onUpdateSettings { it.copy(manualFanPercent = v.toInt()) }
        }
    }

    state.hardwareMessage?.let { msg ->
        Text(
            text = msg,
            color = SteamColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SteamColors.DeckSurface)
                .padding(10.dp)
        )
    }

    Button(
        onClick = { onOpenRetroid("performance") },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlueDeep),
        shape = RoundedCornerShape(10.dp)
    ) {
        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("Open Retroid Handheld Settings", fontSize = 12.sp)
    }
}

@Composable
private fun QamNetworkBluetoothTab(
    state: FlipOsUiState,
    onOpenPanel: (String) -> Unit,
    onRequestPermissions: () -> Unit,
    onRefresh: () -> Unit
) {
    val n = state.network

    // Wi-Fi Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.DeckSurface)
            .border(1.dp, if (n.wifiConnected) SteamColors.SteamBlue.copy(alpha = 0.45f) else SteamColors.BorderSubtle, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(if (n.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff, contentDescription = null, tint = SteamColors.SteamBlue)
                Text(
                    text = if (n.wifiConnected) n.ssid.ifBlank { "Wi-Fi Connected" } else "Wi-Fi Disconnected",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (n.online) "ONLINE" else "OFFLINE",
                color = if (n.online) SteamColors.SteamGreen else SteamColors.TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
        ProbeRow("Band / Speed", "${n.band.ifBlank { "—" }} · ${if (n.linkSpeedMbps > 0) "${n.linkSpeedMbps} Mbps" else "—"}")
        ProbeRow("IPv4 Address", n.ipAddress.ifBlank { "—" })
        ProbeRow("Signal Strength", "${n.signalBars} / 4 bars")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
            Button(
                onClick = { onOpenPanel("wifi") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text("Wi-Fi Networks", fontSize = 11.sp)
            }
            OutlinedButton(onClick = onRefresh, shape = RoundedCornerShape(9.dp)) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", modifier = Modifier.size(16.dp))
            }
        }
    }

    // Bluetooth Card + Paired Devices List
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.DeckSurface)
            .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Bluetooth, contentDescription = null, tint = SteamColors.SteamBlue)
                Text("Bluetooth", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = if (n.bluetoothEnabled) "ENABLED" else "OFF",
                color = if (n.bluetoothEnabled) SteamColors.SteamGreen else SteamColors.TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        if (!n.hasBluetoothPermission || !n.hasLocationPermission) {
            OutlinedButton(
                onClick = onRequestPermissions,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text("Grant Wi-Fi SSID & Bluetooth Device Permissions", fontSize = 11.sp)
            }
        }

        if (n.bluetoothDevices.isEmpty()) {
            Text(
                text = if (n.bluetoothEnabled) "No paired Bluetooth devices found" else "Turn on Bluetooth to see controllers & audio devices",
                color = SteamColors.TextSecondary,
                fontSize = 11.sp
            )
        } else {
            n.bluetoothDevices.take(8).forEach { dev ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0E131D))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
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
                        text = if (dev.connected) "Connected" else "Paired",
                        color = if (dev.connected) SteamColors.SteamGreen else SteamColors.TextMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Button(
            onClick = { onOpenPanel("bluetooth") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlueDeep),
            shape = RoundedCornerShape(9.dp)
        ) {
            Text("Pair / Manage Bluetooth Devices", fontSize = 11.sp)
        }
    }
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
            .clip(RoundedCornerShape(14.dp))
            .background(SteamColors.DeckSurface)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CircularBatteryGauge(level = b.level, charging = b.charging, size = 116.dp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TEMP", color = SteamColors.TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text("${b.tempC}°C", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("VOLTAGE", color = SteamColors.TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text("${b.voltageMv} mV", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("STATUS", color = SteamColors.TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text(b.statusLabel, color = if (b.charging) SteamColors.SteamGreen else SteamColors.SteamBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    QamToggle("Wake-Up Boot Animation from Sleep", state.settings.playWakeSplash) { c ->
        onUpdateSettings { it.copy(playWakeSplash = c) }
    }
    QamToggle("OLED Sleep Burn-In Pixel Shift", state.settings.sleepBurnInShift) { c ->
        onUpdateSettings { it.copy(sleepBurnInShift = c) }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = onSleep, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue), shape = RoundedCornerShape(10.dp)) {
            Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Sleep", fontSize = 12.sp)
        }
        Button(onClick = onSwitchDesktop, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = SteamColors.DeckSurfaceAlt), shape = RoundedCornerShape(10.dp)) {
            Icon(Icons.Rounded.Computer, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Desktop", fontSize = 12.sp)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onRestartUi, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
            Text("Restart UI", fontSize = 11.sp)
        }
        OutlinedButton(onClick = { onOpenPanel("battery") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
            Text("Battery Usage", fontSize = 11.sp)
        }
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
    Text("Button Layout", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    ControllerLayout.entries.forEach { layout ->
        val selected = s.controllerLayout == layout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) SteamColors.SteamBlue.copy(alpha = 0.22f) else SteamColors.DeckSurface)
                .border(1.dp, if (selected) SteamColors.SteamBlue else Color.Transparent, RoundedCornerShape(10.dp))
                .clickable { onUpdateSettings { it.copy(controllerLayout = layout) } }
                .padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(layout.label, color = Color.White, fontSize = 12.sp)
            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(16.dp))
        }
    }

    QamSlider("Stick Deadzone", "${s.deadzonePercent}%", s.deadzonePercent.toFloat(), 8f..35f) { v ->
        onUpdateSettings { it.copy(deadzonePercent = v.toInt()) }
    }
    QamSlider(
        "Desktop Joystick Cursor Speed",
        String.format(Locale.US, "%.1fx", s.desktopCursorSpeed),
        s.desktopCursorSpeed,
        0.4f..2.2f
    ) { v ->
        onUpdateSettings { it.copy(desktopCursorSpeed = v) }
    }
    QamToggle("Navigation Haptics", s.hapticsEnabled) { checked ->
        onUpdateSettings { it.copy(hapticsEnabled = checked) }
    }
    OutlinedButton(onClick = onTestHaptic, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Icon(Icons.Rounded.Vibration, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("Test Haptic Pulse", fontSize = 12.sp)
    }

    HorizontalDivider(color = SteamColors.BorderSubtle)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Joystick RGB Rings", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Effect: ${s.stickRgbEffect.label}", color = SteamColors.SteamBlue, fontSize = 11.sp)
        }
        StickRgbRingPreview(
            effect = s.stickRgbEffect.label,
            hexColor = s.stickLedHex,
            brightness = s.stickLedBrightness,
            off = s.stickLedOff,
            size = 48.dp
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
        StickRgbEffect.entries.forEach { eff ->
            val sel = s.stickRgbEffect == eff
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (sel) SteamColors.SteamBlue else SteamColors.DeckSurface)
                    .clickable { onUpdateSettings { it.copy(stickRgbEffect = eff, stickLedOff = eff == StickRgbEffect.OFF) } }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(eff.label.take(6), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    val swatches = listOf(
        "#1A9FFF" to Color(0xFF1A9FFF),
        "#59BF40" to Color(0xFF59BF40),
        "#A855F7" to Color(0xFFA855F7),
        "#EF4444" to Color(0xFFEF4444),
        "#F59E0B" to Color(0xFFF59E0B),
        "#FFFFFF" to Color.White
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        swatches.forEach { (hex, col) ->
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(col)
                    .border(
                        width = if (!s.stickLedOff && s.stickLedHex == hex) 2.5.dp else 1.dp,
                        color = if (!s.stickLedOff && s.stickLedHex == hex) Color.White else SteamColors.BorderSubtle,
                        shape = CircleShape
                    )
                    .clickable { onUpdateSettings { it.copy(stickLedOff = false, stickLedHex = hex) } }
            )
        }
    }
    QamSlider("Stick LED Brightness", "${s.stickLedBrightness}%", s.stickLedBrightness.toFloat(), 10f..100f) { v ->
        onUpdateSettings { it.copy(stickLedBrightness = v.toInt()) }
    }
    OutlinedButton(onClick = { onOpenRetroid("led") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Text("Open Retroid RGB Settings", fontSize = 12.sp)
    }
}

@Composable
private fun QamSystemBootTab(
    state: FlipOsUiState,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onRecheckProbe: () -> Unit,
    onPreviewBootSplash: () -> Unit,
    onOpenRetroid: (String) -> Unit
) {
    val p = state.hardwareProbe
    Text("Quick Boot-Up Screen Selector", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    BootSplashStyle.entries.forEach { st ->
        val sel = state.settings.bootSplashStyle == st
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (sel) Color(st.accentHex).copy(alpha = 0.22f) else SteamColors.DeckSurface)
                .border(1.dp, if (sel) Color(st.accentHex) else Color.Transparent, RoundedCornerShape(10.dp))
                .clickable { onUpdateSettings { it.copy(bootSplashStyle = st, customBootAccentHex = "") } }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(st.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(st.description, color = SteamColors.TextSecondary, fontSize = 10.sp)
            }
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(st.accentHex)))
        }
    }
    Button(
        onClick = onPreviewBootSplash,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue),
        shape = RoundedCornerShape(10.dp)
    ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Preview Boot-Up Animation", fontSize = 12.sp)
    }

    HorizontalDivider(color = SteamColors.BorderSubtle)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.DeckSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        ProbeRow("Rust JNI Core", if (state.telemetry.rustEngineActive) "Loaded (Native)" else "Fallback")
        ProbeRow("Kernel", state.telemetry.kernelVersion)
        ProbeRow("Root Access (su)", if (p.hasRoot) "Granted" else "Unrooted Stock")
        ProbeRow("Fan / LED / CPU", "${p.fanNodes.size} / ${p.ledNodes.size} / ${p.cpuNodes.size} nodes")
        ProbeRow("Retroid App", if (p.hasRetroidSettings) p.retroidPackage else "Not detected")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onRecheckProbe, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
            Text("Re-Probe", fontSize = 11.sp)
        }
        OutlinedButton(onClick = { onOpenRetroid("handheld") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
            Text("Retroid App", fontSize = 11.sp)
        }
    }
}

@Composable
private fun ProbeRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = SteamColors.TextSecondary, fontSize = 11.sp)
        Text(value, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun QamSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = SteamColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(valueLabel, color = SteamColors.SteamBlue, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = SteamColors.SteamBlue,
                inactiveTrackColor = SteamColors.DeckSurfaceAlt
            )
        )
    }
}

@Composable
fun QamToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SteamColors.DeckSurface)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = SteamColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SteamColors.SteamBlue
            )
        )
    }
}

@Composable
private fun QamActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) SteamColors.SteamBlue.copy(alpha = 0.22f) else SteamColors.DeckSurface)
            .border(1.dp, if (active) SteamColors.SteamBlue.copy(alpha = 0.6f) else SteamColors.BorderSubtle, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (active) SteamColors.SteamBlue else SteamColors.TextPrimary, modifier = Modifier.size(19.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
