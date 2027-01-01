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
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.flipos.nativeos.ui.components.*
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
    onClearNotifications: () -> Unit,
    onRefreshStorage: () -> Unit,
    onOpenGame: (GameApp) -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenPanel: (String) -> Unit,
    onOpenRetroid: (String) -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onOpenStoragePermission: () -> Unit,
    onRecheckProbe: () -> Unit,
    onSwitchDesktop: () -> Unit
) {
    val canvasBg = if (state.settings.oledPureBlack) SteamColors.OledBlack else SteamColors.DeckCanvas
    val s = state.settings

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        // Left Valve Settings Sidebar (Solid WHITE active row highlight!)
        Column(
            modifier = Modifier
                .width(234.dp)
                .fillMaxHeight()
                .background(SteamColors.DeckPanel)
                .border(0.5.dp, SteamColors.BorderSubtle)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            Text(
                text = "SETTINGS",
                color = SteamColors.TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            SettingsCategory.entries.forEach { cat ->
                val active = state.settingsCategory == cat
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (active) SteamColors.FocusWhite else Color.Transparent)
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 20.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = cat.label,
                        color = if (active) SteamColors.FocusTextDark else SteamColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                    )
                }
            }
        }

        // Right Pane
        if (state.settingsCategory == SettingsCategory.STORAGE) {
            StorageManagerScreen(
                state = state,
                onRefresh = onRefreshStorage,
                onOpenGame = onOpenGame,
                onOpenAndroidStorage = { onOpenPanel("storage") }
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = state.settingsCategory.label.uppercase(Locale.US),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SteamColors.BorderSubtle))

                when (state.settingsCategory) {
                    SettingsCategory.GENERAL -> {
                        OutlinedTextField(
                            value = s.userName,
                            onValueChange = { v -> onUpdateSettings { it.copy(userName = v) } },
                            label = { Text("Profile Display Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SteamToggleRow("24-Hour Clock Format", checked = s.use24HourClock) { c ->
                            onUpdateSettings { it.copy(use24HourClock = c) }
                        }
                        SteamToggleRow("Pure Black OLED Canvas", "Switch from Valve Slate Navy (#0E141B) to 0% black", s.oledPureBlack) { c ->
                            onUpdateSettings { it.copy(oledPureBlack = c) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SteamActionButton("Switch to Desktop", Icons.Rounded.Computer, primary = true, onClick = onSwitchDesktop)
                            SteamActionButton("Sleep OLED", Icons.Rounded.Bedtime, onClick = onTestSleepMode)
                        }
                    }

                    SettingsCategory.SYSTEM -> {
                        SettingsSpecTable(
                            "OS Build" to "FlipOS Native v4.0 (SteamOS 3 + KDE Plasma 6)",
                            "Native Core" to if (state.telemetry.rustEngineActive) "Rust libflipos_core.so (JNI + DSP)" else "Fallback",
                            "Device" to "${Build.MANUFACTURER} ${Build.MODEL}",
                            "Android / Kernel" to "Android ${Build.VERSION.RELEASE} · ${state.telemetry.kernelVersion}",
                            "Root (Magisk/KSU)" to if (state.hardwareProbe.hasRoot) "Active (uid=0)" else "Unrooted Stock",
                            "Sysfs Nodes" to "Fan ${state.hardwareProbe.fanNodes.size} · LED ${state.hardwareProbe.ledNodes.size} · CPU ${state.hardwareProbe.cpuNodes.size}"
                        )
                        SteamSectionHeader("DEFAULT ANDROID HOME LAUNCHER")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SteamActionButton("Set FlipOS as Default Home", Icons.Rounded.Home, green = true, onClick = onOpenDefaultLauncher)
                            SteamActionButton("Grant All Files Access", Icons.Rounded.Folder, primary = true, onClick = onOpenStoragePermission)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SteamActionButton("Re-Probe Kernel & Root", Icons.Rounded.Refresh, onClick = onRecheckProbe)
                            SteamActionButton("Retroid Handheld Settings", Icons.Rounded.OpenInNew) { onOpenRetroid("handheld") }
                        }
                    }

                    SettingsCategory.INTERNET -> {
                        val n = state.network
                        SettingsSpecTable(
                            "Wi-Fi Network" to if (n.wifiConnected) n.ssid.ifBlank { "Connected" } else "Disconnected",
                            "Internet Status" to if (n.online) "Online (Validated)" else "Offline",
                            "Band / Link Speed" to "${n.band.ifBlank { "—" }} · ${if (n.linkSpeedMbps > 0) "${n.linkSpeedMbps} Mbps" else "—"}",
                            "IPv4 Address" to n.ipAddress.ifBlank { "—" },
                            "Signal Strength" to "${n.signalBars} / 4 bars"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SteamActionButton("Open Android Wi-Fi Panel", Icons.Rounded.Wifi, primary = true) { onOpenPanel("wifi") }
                            SteamActionButton("Grant SSID Permission", Icons.Rounded.Security, onClick = onRequestPermissions)
                        }
                    }

                    SettingsCategory.BLUETOOTH -> {
                        val n = state.network
                        SettingsSpecTable(
                            "Bluetooth Radio" to if (n.bluetoothEnabled) "Enabled" else "Off",
                            "Paired Devices" to "${n.bluetoothDevices.size} devices",
                            "Active Connections" to "${n.bluetoothDevices.count { it.connected }} connected"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SteamActionButton("Pair / Manage Bluetooth", Icons.Rounded.Bluetooth, primary = true) { onOpenPanel("bluetooth") }
                            SteamActionButton("Grant Bluetooth Permission", Icons.Rounded.Security, onClick = onRequestPermissions)
                        }
                    }

                    SettingsCategory.NOTIFICATIONS -> {
                        Text("${state.notifications.size} notifications in history (${state.unreadNotificationCount} unread)", color = SteamColors.TextSecondary, fontSize = 12.sp)
                        SteamActionButton("Clear All Notifications", Icons.Rounded.ClearAll, onClick = onClearNotifications)
                    }

                    SettingsCategory.DISPLAY -> {
                        SteamSliderRow("OLED Brightness", "${s.brightnessPercent}%", s.brightnessPercent.toFloat(), 10f..100f) { v ->
                            onUpdateSettings { it.copy(brightnessPercent = v.toInt()) }
                        }
                        SteamToggleRow("Night Mode", "Warm amber tint for late-night handheld play", s.nightMode) { c ->
                            onUpdateSettings { it.copy(nightMode = c) }
                        }
                        SteamToggleRow("Lock Landscape Orientation", checked = s.forceLandscape) { c ->
                            onUpdateSettings { it.copy(forceLandscape = c) }
                        }
                        SteamNotchedSelector(
                            label = "Default Desktop Wallpaper",
                            valueText = s.desktopWallpaper.label,
                            options = DesktopWallpaperStyle.entries,
                            selected = s.desktopWallpaper,
                            optionLabel = { it.label.substringBefore(" ") }
                        ) { wp -> onUpdateSettings { it.copy(desktopWallpaper = wp) } }
                        SteamToggleRow("Show Live Hardware Widgets on Desktop", checked = s.desktopShowWidgets) { c ->
                            onUpdateSettings { it.copy(desktopShowWidgets = c) }
                        }
                        SteamActionButton("Open Android Display Settings", Icons.Rounded.OpenInNew) { onOpenPanel("display") }
                    }

                    SettingsCategory.AUDIO -> {
                        SteamSliderRow("Master Volume", "${s.volumePercent}%", s.volumePercent.toFloat(), 0f..100f) { v ->
                            onUpdateSettings { it.copy(volumePercent = v.toInt(), muted = false) }
                        }
                        SteamToggleRow("Mute Audio", checked = s.muted) { c -> onUpdateSettings { it.copy(muted = c) } }
                        SteamToggleRow("Rust Procedural SteamOS UI SFX", checked = s.uiSoundsEnabled) { c -> onUpdateSettings { it.copy(uiSoundsEnabled = c) } }
                        SteamNotchedSelector(
                            label = "UI Sound Pack",
                            valueText = s.audioTheme.label,
                            options = AudioTheme.entries,
                            selected = s.audioTheme,
                            optionLabel = { it.label }
                        ) { th -> onUpdateSettings { it.copy(audioTheme = th) } }
                        SteamToggleRow("Steam Haptics (Navigation)", checked = s.hapticsEnabled) { c -> onUpdateSettings { it.copy(hapticsEnabled = c) } }
                        SteamSliderRow("Haptic Strength", "${s.hapticStrength}%", s.hapticStrength.toFloat(), 10f..100f) { v ->
                            onUpdateSettings { it.copy(hapticStrength = v.toInt()) }
                        }
                    }

                    SettingsCategory.CONTROLLER -> {
                        SteamNotchedSelector(
                            label = "Controller Layout",
                            valueText = s.controllerLayout.label,
                            options = ControllerLayout.entries,
                            selected = s.controllerLayout,
                            optionLabel = { if (it == ControllerLayout.XBOX) "Xbox (A/B)" else "Nintendo (B/A)" }
                        ) { lay -> onUpdateSettings { it.copy(controllerLayout = lay) } }
                        SteamSliderRow("Analog Stick Deadzone", "${s.deadzonePercent}%", s.deadzonePercent.toFloat(), 8f..35f) { v ->
                            onUpdateSettings { it.copy(deadzonePercent = v.toInt()) }
                        }
                        SteamSliderRow(
                            "Desktop Mode Left-Stick Cursor Speed",
                            String.format(Locale.US, "%.1fx", s.desktopCursorSpeed),
                            s.desktopCursorSpeed,
                            0.4f..2.2f
                        ) { v -> onUpdateSettings { it.copy(desktopCursorSpeed = v) } }
                    }

                    SettingsCategory.CUSTOMIZATION -> {
                        SteamToggleRow("Play Boot Movie on Startup", checked = s.playBootSplash) { c -> onUpdateSettings { it.copy(playBootSplash = c) } }
                        SteamToggleRow("Play Wake Movie from Sleep", checked = s.playWakeSplash) { c -> onUpdateSettings { it.copy(playWakeSplash = c) } }

                        BootSplashStyle.entries.forEach { st ->
                            val selected = s.bootSplashStyle == st
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (selected) SteamColors.FocusWhite else SteamColors.DeckSurface)
                                    .clickable { onUpdateSettings { it.copy(bootSplashStyle = st, customBootAccentHex = "") } }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    FlipOsLogoMark(size = 26.dp, accent = Color(st.accentHex), animated = selected)
                                    Column {
                                        Text(st.label, color = if (selected) SteamColors.FocusTextDark else Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(st.description, color = if (selected) SteamColors.FocusTextDark.copy(alpha = 0.7f) else SteamColors.TextMuted, fontSize = 11.sp)
                                    }
                                }
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = SteamColors.FocusTextDark)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = s.customBootTitle,
                                onValueChange = { v -> onUpdateSettings { it.copy(customBootTitle = v) } },
                                label = { Text("Boot Title") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = s.customBootSubtitle,
                                onValueChange = { v -> onUpdateSettings { it.copy(customBootSubtitle = v) } },
                                label = { Text("Custom Subtitle") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(SteamColors.DeckSurface).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (state.customBootImage != null) {
                                    Image(bitmap = state.customBootImage, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(6.dp)))
                                } else {
                                    FlipOsLogoMark(size = 44.dp, animated = false)
                                }
                                Column {
                                    Text("Custom Boot Image", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(if (state.customBootImage != null) "Custom PNG/JPG active" else "Using animated FlipOS vector logo", color = SteamColors.TextMuted, fontSize = 11.sp)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SteamActionButton("Pick Image", Icons.Rounded.Image, primary = true, onClick = onPickCustomBootImage)
                                if (state.customBootImage != null) SteamActionButton("Reset", onClick = onClearCustomBootImage)
                            }
                        }

                        SteamSliderRow("Boot Duration", String.format(Locale.US, "%.1fs", s.bootDurationMs / 1000f), s.bootDurationMs.toFloat(), 1000f..3500f) { v ->
                            onUpdateSettings { it.copy(bootDurationMs = v.toInt()) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SteamActionButton("Preview Boot Movie", Icons.Rounded.PlayArrow, green = true) { onPreviewBootSplash(false) }
                            SteamActionButton("Preview Wake Movie", Icons.Rounded.Bedtime) { onPreviewBootSplash(true) }
                            SteamActionButton("Test Sleep Mode", Icons.Rounded.Bedtime, onClick = onTestSleepMode)
                        }
                    }

                    SettingsCategory.SECURITY -> {
                        SteamSectionHeader("STEAMOS LOCK SCREEN PIN")
                        SteamToggleRow(
                            title = "Require 4-Digit PIN on Boot & Wake from Sleep",
                            subtitle = "Matches Steam Deck Lock Screen protection",
                            checked = s.lockPinEnabled
                        ) { c -> onUpdateSettings { it.copy(lockPinEnabled = c) } }

                        OutlinedTextField(
                            value = s.lockPinCode,
                            onValueChange = { raw ->
                                val clean = raw.filter { it.isDigit() }.take(4)
                                onUpdateSettings { it.copy(lockPinCode = clean) }
                            },
                            label = { Text("4-Digit Lock Screen PIN (default: 1234)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    SettingsCategory.STORAGE -> {}
                }
            }
        }
    }
}

@Composable
private fun SettingsSpecTable(vararg rows: Pair<String, String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        rows.forEach { (k, v) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(k, color = SteamColors.TextMuted, fontSize = 12.sp)
                Text(v, color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}
