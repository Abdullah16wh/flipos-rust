package com.flipos.nativeos.ui.screens

import android.os.Build
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.*
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.components.FlipOsLogoMark
import com.flipos.nativeos.ui.components.QamSlider
import com.flipos.nativeos.ui.components.QamToggle
import com.flipos.nativeos.ui.theme.SteamColors
import java.util.Locale

@Composable
fun SettingsScreen(
    state: FlipOsUiState,
    onSelectCategory: (SettingsCategory) -> Unit,
    onUpdateSettings: ((FlipSettings) -> FlipSettings) -> Unit,
    onPreviewBootSplash: (Boolean) -> Unit,
    onPickCustomBootImage: () -> Unit,
    onClearCustomBootImage: () -> Unit,
    onTestSleepMode: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onOpenRetroid: (String) -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onOpenStoragePermission: () -> Unit,
    onRecheckProbe: () -> Unit,
    onSwitchDesktop: () -> Unit
) {
    val s = state.settings
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(SteamColors.OledBlack)
    ) {
        Column(
            modifier = Modifier
                .width(242.dp)
                .fillMaxHeight()
                .background(SteamColors.DeckBg)
                .border(0.5.dp, SteamColors.BorderSubtle)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "SETTINGS",
                color = SteamColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
            SettingsCategory.entries.forEach { cat ->
                val active = state.settingsCategory == cat
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SteamColors.SteamBlue.copy(alpha = 0.22f) else Color.Transparent)
                        .border(1.dp, if (active) SteamColors.SteamBlue else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = cat.label,
                        color = if (active) Color.White else SteamColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(state.settingsCategory.label, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            HorizontalDivider(color = SteamColors.BorderSubtle)

            when (state.settingsCategory) {
                SettingsCategory.GENERAL -> {
                    OutlinedTextField(
                        value = s.userName,
                        onValueChange = { v -> onUpdateSettings { it.copy(userName = v) } },
                        label = { Text("Profile Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    QamToggle("24-Hour Clock Format", s.use24HourClock) { c ->
                        onUpdateSettings { it.copy(use24HourClock = c) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onSwitchDesktop,
                            colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Computer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Switch to Desktop Mode")
                        }
                        OutlinedButton(onClick = onTestSleepMode, shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Enter Sleep Mode")
                        }
                    }
                }

                SettingsCategory.BOOT_SLEEP -> {
                    Text("Custom Boot-Up Animation Studio", color = SteamColors.SteamBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    QamToggle("Play Boot-Up Animation on Startup", s.playBootSplash) { c ->
                        onUpdateSettings { it.copy(playBootSplash = c) }
                    }
                    QamToggle("Play Wake-Up Animation from Sleep", s.playWakeSplash) { c ->
                        onUpdateSettings { it.copy(playWakeSplash = c) }
                    }

                    // 5 Animated Boot Screen Cards
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BootSplashStyle.entries.forEach { st ->
                            val selected = s.bootSplashStyle == st
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) Color(st.accentHex).copy(alpha = 0.22f) else SteamColors.DeckSurface)
                                    .border(1.dp, if (selected) Color(st.accentHex) else SteamColors.BorderSubtle, RoundedCornerShape(12.dp))
                                    .clickable { onUpdateSettings { it.copy(bootSplashStyle = st, customBootAccentHex = "") } }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    FlipOsLogoMark(size = 28.dp, accent = Color(st.accentHex), animated = selected)
                                    Column {
                                        Text(st.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(st.description, color = SteamColors.TextSecondary, fontSize = 11.sp)
                                    }
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(st.accentHex))
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = s.customBootTitle,
                            onValueChange = { v -> onUpdateSettings { it.copy(customBootTitle = v) } },
                            label = { Text("Boot Screen Title") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = s.customBootSubtitle,
                            onValueChange = { v -> onUpdateSettings { it.copy(customBootSubtitle = v) } },
                            label = { Text("Custom Subtitle (optional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Custom Boot Accent Swatches
                    Text("Custom Accent Override", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    val bootSwatches = listOf(
                        "" to Color(s.bootSplashStyle.accentHex),
                        "#1A9FFF" to Color(0xFF1A9FFF),
                        "#34D399" to Color(0xFF34D399),
                        "#C084FC" to Color(0xFFC084FC),
                        "#F59E0B" to Color(0xFFF59E0B),
                        "#EF4444" to Color(0xFFEF4444),
                        "#F472B6" to Color(0xFFF472B6)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        bootSwatches.forEachIndexed { idx, (hex, col) ->
                            val active = s.customBootAccentHex == hex
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(if (active) 2.5.dp else 1.dp, if (active) Color.White else SteamColors.BorderSubtle, CircleShape)
                                    .clickable { onUpdateSettings { it.copy(customBootAccentHex = hex) } },
                                contentAlignment = Alignment.Center
                            ) {
                                if (idx == 0) Text("A", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Custom Boot Logo Image Upload
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SteamColors.DeckSurface)
                            .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (state.customBootImage != null) {
                                Image(
                                    bitmap = state.customBootImage,
                                    contentDescription = "Custom Boot Image",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                FlipOsLogoMark(size = 46.dp, animated = false)
                            }
                            Column {
                                Text("Custom Boot Logo Image", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (state.customBootImage != null) "Custom PNG/JPG active" else "Using animated FlipOS vector logo",
                                    color = SteamColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onPickCustomBootImage, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)) {
                                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pick Image", fontSize = 11.sp)
                            }
                            if (state.customBootImage != null) {
                                OutlinedButton(onClick = onClearCustomBootImage) {
                                    Text("Reset", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    QamSlider(
                        "Boot Animation Duration",
                        String.format(Locale.US, "%.1fs", s.bootDurationMs / 1000f),
                        s.bootDurationMs.toFloat(),
                        1000f..3500f
                    ) { v -> onUpdateSettings { it.copy(bootDurationMs = v.toInt()) } }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onPreviewBootSplash(false) }, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamGreen)) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Preview Boot-Up")
                        }
                        OutlinedButton(onClick = { onPreviewBootSplash(true) }) {
                            Text("Preview Wake-Up")
                        }
                    }

                    HorizontalDivider(color = SteamColors.BorderSubtle)
                    Text("OLED Sleep Mode Settings", color = SteamColors.SteamBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    QamToggle("Show Battery & Charging Pill on Sleep Screen", s.sleepShowBattery) { c ->
                        onUpdateSettings { it.copy(sleepShowBattery = c) }
                    }
                    QamToggle("Show Wi-Fi Network Pill on Sleep Screen", s.sleepShowNetwork) { c ->
                        onUpdateSettings { it.copy(sleepShowNetwork = c) }
                    }
                    QamToggle("Gentle Burn-In Protection Pixel Shift", s.sleepBurnInShift) { c ->
                        onUpdateSettings { it.copy(sleepBurnInShift = c) }
                    }
                    Button(onClick = onTestSleepMode, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlueDeep)) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Test OLED Sleep Mode Now")
                    }
                }

                SettingsCategory.DISPLAY -> {
                    QamSlider("OLED Brightness", "${s.brightnessPercent}%", s.brightnessPercent.toFloat(), 10f..100f) { v ->
                        onUpdateSettings { it.copy(brightnessPercent = v.toInt()) }
                    }
                    QamToggle("Night Mode (Warm OLED Filter)", s.nightMode) { c ->
                        onUpdateSettings { it.copy(nightMode = c) }
                    }
                    QamToggle("Lock Landscape Orientation", s.forceLandscape) { c ->
                        onUpdateSettings { it.copy(forceLandscape = c) }
                    }
                    OutlinedButton(onClick = { onOpenPanel("display") }, shape = RoundedCornerShape(10.dp)) {
                        Text("Open Android Display Settings")
                    }
                }

                SettingsCategory.AUDIO -> {
                    QamSlider("System Volume", "${s.volumePercent}%", s.volumePercent.toFloat(), 0f..100f) { v ->
                        onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) }
                    }
                    QamToggle("Mute Audio", s.muted) { c -> onUpdateSettings { it.copy(muted = c) } }
                    QamToggle("Rust Procedural UI Sound FX", s.uiSoundsEnabled) { c -> onUpdateSettings { it.copy(uiSoundsEnabled = c) } }
                    Text("UI Sound Theme", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AudioTheme.entries.forEach { theme ->
                            val selected = s.audioTheme == theme
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) SteamColors.SteamBlue else SteamColors.DeckSurface)
                                    .clickable { onUpdateSettings { it.copy(audioTheme = theme) } }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(theme.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    QamToggle("Haptic Navigation Feedback", s.hapticsEnabled) { c -> onUpdateSettings { it.copy(hapticsEnabled = c) } }
                    QamSlider("Haptic Strength", "${s.hapticStrength}%", s.hapticStrength.toFloat(), 10f..100f) { v ->
                        onUpdateSettings { it.copy(hapticStrength = v.toInt()) }
                    }
                }

                SettingsCategory.CONTROLLER -> {
                    ControllerLayout.entries.forEach { layout ->
                        val active = s.controllerLayout == layout
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) SteamColors.SteamBlue.copy(alpha = 0.22f) else SteamColors.DeckSurface)
                                .clickable { onUpdateSettings { it.copy(controllerLayout = layout) } }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(layout.label, color = Color.White, fontSize = 13.sp)
                            if (active) Icon(Icons.Rounded.Check, contentDescription = null, tint = SteamColors.SteamBlue)
                        }
                    }
                    QamSlider("Analog Stick Deadzone", "${s.deadzonePercent}%", s.deadzonePercent.toFloat(), 8f..35f) { v ->
                        onUpdateSettings { it.copy(deadzonePercent = v.toInt()) }
                    }
                    QamSlider(
                        "Desktop Mode Joystick Cursor Speed",
                        String.format(Locale.US, "%.1fx", s.desktopCursorSpeed),
                        s.desktopCursorSpeed,
                        0.4f..2.2f
                    ) { v ->
                        onUpdateSettings { it.copy(desktopCursorSpeed = v) }
                    }
                }

                SettingsCategory.NETWORK -> {
                    SettingsInfoCard(
                        "Wi-Fi Status" to if (state.network.wifiConnected) "${state.network.ssid.ifBlank { "Connected" }} (${state.network.band})" else "Disconnected",
                        "IPv4 Address" to state.network.ipAddress.ifBlank { "—" },
                        "Link Speed" to if (state.network.linkSpeedMbps > 0) "${state.network.linkSpeedMbps} Mbps" else "—",
                        "Bluetooth" to if (state.network.bluetoothEnabled) "On (${state.network.bluetoothDevices.size} paired)" else "Off"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onOpenPanel("wifi") }, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)) {
                            Text("Android Wi-Fi Panel")
                        }
                        OutlinedButton(onClick = { onOpenPanel("bluetooth") }) {
                            Text("Bluetooth Settings")
                        }
                        OutlinedButton(onClick = onRequestPermissions) {
                            Text("Grant Permissions")
                        }
                    }
                }

                SettingsCategory.HARDWARE -> {
                    SettingsInfoCard(
                        "Native Core" to if (state.telemetry.rustEngineActive) "Rust libflipos_core.so (JNI + DSP)" else "Fallback",
                        "Device" to "${Build.MANUFACTURER} ${Build.MODEL}",
                        "Android / Kernel" to "Android ${Build.VERSION.RELEASE} · ${state.telemetry.kernelVersion}",
                        "Root (Magisk/KSU)" to if (state.hardwareProbe.hasRoot) "Active (uid=0)" else "Unrooted Stock",
                        "Detected Nodes" to "Fan: ${state.hardwareProbe.fanNodes.size} · LED: ${state.hardwareProbe.ledNodes.size} · CPU: ${state.hardwareProbe.cpuNodes.size}"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onRecheckProbe, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)) {
                            Text("Re-Scan Hardware")
                        }
                        OutlinedButton(onClick = { onOpenRetroid("handheld") }) {
                            Text("Retroid Handheld Settings")
                        }
                    }
                }

                SettingsCategory.SYSTEM -> {
                    Text(
                        text = "FlipOS Native declares Android Home Launcher support. Set it as your default Home app to boot straight into SteamOS Gaming Mode on your Retroid Pocket Flip 2.",
                        color = SteamColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    Button(
                        onClick = onOpenDefaultLauncher,
                        colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Set FlipOS as Default Home Launcher")
                    }
                    OutlinedButton(
                        onClick = onOpenStoragePermission,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Grant All Files Access (for Desktop Dolphin & ROMs)")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsInfoCard(vararg rows: Pair<String, String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.DeckSurface)
            .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { (k, v) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(k, color = SteamColors.TextSecondary, fontSize = 12.sp)
                Text(v, color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}
