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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.*
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.theme.SteamColors

@Composable
fun QuickAccessDrawer(
    state: FlipOsUiState,
    onClose: () -> Unit,
    onTabChange: (QuickAccessTab) -> Unit,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onExpandShade: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onOpenRetroid: (String) -> Unit,
    onRecheckProbe: () -> Unit,
    onTestHaptic: () -> Unit,
    onSwitchDesktop: () -> Unit
) {
    AnimatedVisibility(visible = state.quickAccessOpen, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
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
                    .width(406.dp)
                    .background(SteamColors.DeckDrawer)
                    .border(1.dp, SteamColors.BorderSubtle)
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.quickAccessTab.label,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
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
                            onSwitchDesktop = onSwitchDesktop
                        )
                        QuickAccessTab.PERFORMANCE -> QamPerformanceTab(
                            state = state,
                            onUpdateSettings = onUpdateSettings,
                            onOpenRetroid = onOpenRetroid
                        )
                        QuickAccessTab.CONTROLLER -> QamControllerTab(
                            state = state,
                            onUpdateSettings = onUpdateSettings,
                            onTestHaptic = onTestHaptic,
                            onOpenRetroid = onOpenRetroid
                        )
                        QuickAccessTab.HARDWARE -> QamHardwareTab(
                            state = state,
                            onRecheckProbe = onRecheckProbe,
                            onOpenRetroid = onOpenRetroid
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(54.dp)
                        .background(Color(0xFF0C1017))
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QamRailIcon(Icons.Rounded.Tune, state.quickAccessTab == QuickAccessTab.QUICK) {
                        onTabChange(QuickAccessTab.QUICK)
                    }
                    QamRailIcon(Icons.Rounded.Bolt, state.quickAccessTab == QuickAccessTab.PERFORMANCE) {
                        onTabChange(QuickAccessTab.PERFORMANCE)
                    }
                    QamRailIcon(Icons.Rounded.Gamepad, state.quickAccessTab == QuickAccessTab.CONTROLLER) {
                        onTabChange(QuickAccessTab.CONTROLLER)
                    }
                    QamRailIcon(Icons.Rounded.Memory, state.quickAccessTab == QuickAccessTab.HARDWARE) {
                        onTabChange(QuickAccessTab.HARDWARE)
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
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) SteamColors.SteamBlue else Color.Transparent)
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
    onSwitchDesktop: () -> Unit
) {
    val s = state.settings
    QamSlider("OLED Brightness", "${s.brightnessPercent}%", s.brightnessPercent.toFloat(), 10f..100f) { v ->
        onUpdateSettings { it.copy(brightnessPercent = v.toInt()) }
    }
    QamSlider("System Volume", if (s.muted) "Muted" else "${s.volumePercent}%", s.volumePercent.toFloat(), 0f..100f) { v ->
        onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) }
    }
    QamToggle("Mute Audio", s.muted) { checked ->
        onUpdateSettings { it.copy(muted = checked) }
    }
    QamToggle("SteamOS UI Sound FX (Rust DSP)", s.uiSoundsEnabled) { checked ->
        onUpdateSettings { it.copy(uiSoundsEnabled = checked) }
    }
    QamToggle("Night Mode Warm Tint", s.nightMode) { checked ->
        onUpdateSettings { it.copy(nightMode = checked) }
    }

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
            label = if (state.network.bluetoothEnabled) "BT (${state.network.bluetoothDeviceCount})" else "Bluetooth",
            active = state.network.bluetoothEnabled,
            modifier = Modifier.weight(1f),
            onClick = { onOpenPanel("bluetooth") }
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        QamActionTile(
            icon = Icons.Rounded.ExpandMore,
            label = "Retroid Shade",
            active = false,
            modifier = Modifier.weight(1f),
            onClick = onExpandShade
        )
        QamActionTile(
            icon = Icons.Rounded.Computer,
            label = "Desktop Mode",
            active = false,
            modifier = Modifier.weight(1f),
            onClick = onSwitchDesktop
        )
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.DeckSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = if (t.rustEngineActive) "RUST KERNEL TELEMETRY" else "SYSTEM TELEMETRY",
            color = SteamColors.SteamBlue,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CPU ${t.cpuPercent.toInt()}% · ${t.cpuMhz} MHz", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            Text("${t.socTempC.toInt()}°C", color = SteamColors.SteamGreen, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("GPU ${t.gpuPercent.toInt()}% · ${t.gpuMhz} MHz", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text("RAM ${t.ramUsedMb}/${t.ramTotalMb} MB", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
    }

    Text("Performance Overlay Level: ${s.overlayLevel.label}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                    .padding(vertical = 8.dp, horizontal = 4.dp),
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
                .padding(12.dp),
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
    QamToggle("Navigation Haptics", s.hapticsEnabled) { checked ->
        onUpdateSettings { it.copy(hapticsEnabled = checked) }
    }
    OutlinedButton(onClick = onTestHaptic, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Icon(Icons.Rounded.Vibration, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("Test Haptic Pulse", fontSize = 12.sp)
    }

    HorizontalDivider(color = SteamColors.BorderSubtle)
    Text("Joystick RGB LEDs", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                    .size(30.dp)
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
    QamToggle("Turn Stick LEDs Off", s.stickLedOff) { checked ->
        onUpdateSettings { it.copy(stickLedOff = checked) }
    }
    OutlinedButton(onClick = { onOpenRetroid("led") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Text("Open Retroid RGB Settings", fontSize = 12.sp)
    }
}

@Composable
private fun QamHardwareTab(
    state: FlipOsUiState,
    onRecheckProbe: () -> Unit,
    onOpenRetroid: (String) -> Unit
) {
    val p = state.hardwareProbe
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.DeckSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ProbeRow("Rust JNI Core", if (state.telemetry.rustEngineActive) "Loaded (Native)" else "Fallback")
        ProbeRow("Kernel", state.telemetry.kernelVersion)
        ProbeRow("Root Access (su)", if (p.hasRoot) "Granted" else "Unrooted Stock")
        ProbeRow("Fan Sysfs Nodes", "${p.fanNodes.size} found (${if (p.fanWritable) "writable" else "locked"})")
        ProbeRow("LED Sysfs Nodes", "${p.ledNodes.size} found (${if (p.ledWritable) "writable" else "locked"})")
        ProbeRow("CPU / GPU Nodes", "${p.cpuNodes.size} CPU · ${p.gpuNodes.size} GPU")
        ProbeRow("Retroid App", if (p.hasRetroidSettings) p.retroidPackage else "Not detected")
    }
    Button(
        onClick = onRecheckProbe,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue),
        shape = RoundedCornerShape(10.dp)
    ) {
        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("Re-Probe Kernel & Root", fontSize = 12.sp)
    }
    OutlinedButton(onClick = { onOpenRetroid("handheld") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Text("Launch Retroid Handheld Settings", fontSize = 12.sp)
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
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (active) SteamColors.SteamBlue else SteamColors.TextPrimary, modifier = Modifier.size(20.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
