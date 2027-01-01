package com.flipos.nativeos.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.*
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.theme.SteamColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatPlaytime(minutes: Int): String {
    if (minutes <= 0) return "Never played"
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m} mins"
}

@Composable
fun rememberLiveClock(use24Hour: Boolean): String {
    var time by remember { mutableStateOf("") }
    LaunchedEffect(use24Hour) {
        val fmt = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm a", Locale.getDefault())
        while (true) {
            time = fmt.format(Date())
            delay(10_000)
        }
    }
    return time
}

@Composable
fun rememberLiveDate(): String {
    var date by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        while (true) {
            date = fmt.format(Date())
            delay(60_000)
        }
    }
    return date
}

/**
 * Authentic SteamOS Capsule Artwork (sharp 3dp console corners + rich gradient + Deck Verified badge)
 */
@Composable
fun GameCardArtwork(
    app: GameApp,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    showVerifiedBadge: Boolean = true
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    app.accentColor.copy(alpha = 0.52f),
                    SteamColors.DeckPanel,
                    SteamColors.DeckCanvasDeep
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle geometric sheen lines (console capsule depth)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(app.accentColor.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.25f, size.height * 0.2f),
                    radius = size.maxDimension * 0.7f
                ),
                radius = size.maxDimension * 0.7f,
                center = Offset(size.width * 0.25f, size.height * 0.2f)
            )
        }

        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.title,
                contentScale = if (featured) ContentScale.Fit else ContentScale.Crop,
                modifier = if (featured) {
                    Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
                } else {
                    Modifier.fillMaxSize()
                }
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.SportsEsports,
                contentDescription = null,
                tint = app.accentColor,
                modifier = Modifier.size(if (featured) 62.dp else 44.dp)
            )
        }

        // Top-left crisp platform tag
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xCC0E141B))
                .border(0.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(2.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = app.platform.uppercase(Locale.US),
                color = SteamColors.TextPrimary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }

        if (showVerifiedBadge) {
            SteamVerifiedBadge(
                playableOnly = app.category == AppCategory.APP,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            )
        }
    }
}

/**
 * Authentic SteamOS 3 Top Header Bar:
 * Clean dark search pill on left + minimal right tray (Bell badge, Wi-Fi, BT, Battery, Clock, Square Steam Avatar)
 */
@Composable
fun TopStatusBar(
    state: FlipOsUiState,
    onNavigate: (MainRoute) -> Unit,
    onOpenSteamMenu: () -> Unit,
    onOpenQuickAccess: (QuickAccessTab) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit
) {
    val clock = rememberLiveClock(state.settings.use24HourClock)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xCC0B1016), Color(0x660B1016))
                )
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: SteamOS Logo + Translucent Search Bar + Route Breadcrumb
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .clickable(onClick = onOpenSteamMenu)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                FlipOsLogoMark(size = 24.dp, animated = true)
                Text(
                    text = when (state.route) {
                        MainRoute.HOME -> "HOME"
                        MainRoute.LIBRARY -> "LIBRARY"
                        MainRoute.COLLECTIONS -> "COLLECTIONS"
                        MainRoute.MEDIA -> "MEDIA"
                        MainRoute.STORAGE -> "STORAGE"
                        MainRoute.GAME_DETAIL -> "GAME"
                        MainRoute.SETTINGS -> "SETTINGS"
                    },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
            }

            if (state.searchOpen) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search games, emulators, apps...", fontSize = 12.sp, color = SteamColors.TextMuted) },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = Color.White),
                    trailingIcon = {
                        IconButton(onClick = {
                            onSearchChange("")
                            onToggleSearch()
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SteamColors.TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    },
                    modifier = Modifier.width(240.dp).height(40.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SteamColors.FocusWhite,
                        unfocusedBorderColor = SteamColors.BorderSubtle,
                        focusedContainerColor = Color(0xD823262E),
                        unfocusedContainerColor = Color(0xB823262E)
                    )
                )
            } else {
                Row(
                    modifier = Modifier
                        .width(210.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0x9E23262E))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(3.dp))
                        .clickable {
                            onToggleSearch()
                            if (state.route != MainRoute.LIBRARY) onNavigate(MainRoute.LIBRARY)
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = SteamColors.TextMuted, modifier = Modifier.size(15.dp))
                    Text("Search", color = SteamColors.TextMuted, fontSize = 12.sp)
                }
            }
        }

        // Right: Authentic SteamOS Status Cluster (Bell + Wi-Fi + BT + Battery + Clock + Square Green-Framed Avatar)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Notifications Bell with Unread Dot
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .clickable { onOpenQuickAccess(QuickAccessTab.NOTIFICATIONS) }
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Notifications",
                    tint = if (state.unreadNotificationCount > 0) SteamColors.SteamBlue else SteamColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                if (state.unreadNotificationCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(SteamColors.SteamGreen)
                    )
                }
            }

            // Network & BT
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .clickable { onOpenQuickAccess(QuickAccessTab.NETWORK) }
                    .padding(horizontal = 4.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = if (state.network.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = "Wi-Fi",
                    tint = if (state.network.wifiConnected) SteamColors.TextPrimary else SteamColors.TextMuted,
                    modifier = Modifier.size(17.dp)
                )
                if (state.network.bluetoothEnabled) {
                    Icon(
                        imageVector = if (state.network.bluetoothDevices.any { it.connected }) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
                        contentDescription = "Bluetooth",
                        tint = SteamColors.SteamBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Battery
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .clickable { onOpenQuickAccess(QuickAccessTab.BATTERY) }
                    .padding(horizontal = 4.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = if (state.battery.charging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    contentDescription = "Battery",
                    tint = when {
                        state.battery.charging -> SteamColors.SteamGreen
                        state.battery.level <= 20 -> SteamColors.DangerRed
                        else -> SteamColors.TextPrimary
                    },
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "${state.battery.level}%",
                    color = SteamColors.TextPrimary,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium
                )
            }

            // Clock
            Text(
                text = clock,
                color = SteamColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .clickable { onOpenQuickAccess(QuickAccessTab.QUICK) }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )

            // Square Steam Avatar with authentic green Online border
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SteamColors.DeckSurfaceAlt)
                    .border(2.dp, SteamColors.SteamBlue, RoundedCornerShape(2.dp))
                    .clickable { onOpenQuickAccess(QuickAccessTab.HELP) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.settings.userName.take(1).uppercase(Locale.US),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Authentic SteamOS 3 Bottom Footer Bar
 */
@Composable
fun BottomActionBar(
    state: FlipOsUiState,
    onSteamMenu: () -> Unit,
    onQuickAccess: () -> Unit,
    onPowerMenu: () -> Unit,
    onPrimary: () -> Unit,
    onBack: () -> Unit,
    onSecondary: () -> Unit
) {
    val isNintendo = state.settings.controllerLayout == ControllerLayout.NINTENDO
    val confirmKey = if (isNintendo) "B" else "A"
    val backKey = if (isNintendo) "A" else "B"
    val secondaryLabel = when (state.route) {
        MainRoute.HOME, MainRoute.LIBRARY -> "Play"
        MainRoute.GAME_DETAIL -> "Favorite"
        else -> null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .background(Color(0xF50B0E13))
            .border(0.5.dp, SteamColors.BorderSubtle)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FooterButtonBadge(
                badge = "STEAM",
                label = "Menu",
                active = state.systemMenuOpen,
                onClick = onSteamMenu
            )
            FooterButtonBadge(
                badge = "PWR",
                label = "Power",
                active = state.powerMenuOpen,
                onClick = onPowerMenu
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (secondaryLabel != null) {
                FaceGlyphHint(key = "X", label = secondaryLabel, onClick = onSecondary)
            }
            FaceGlyphHint(
                key = confirmKey,
                label = if (state.route == MainRoute.GAME_DETAIL) "Play" else "Select",
                onClick = onPrimary
            )
            FaceGlyphHint(key = backKey, label = "Back", onClick = onBack)
            FooterButtonBadge(
                badge = "•••",
                label = "Quick Access",
                active = state.quickAccessOpen,
                onClick = onQuickAccess
            )
        }
    }
}

@Composable
private fun FooterButtonBadge(
    badge: String,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(if (active) SteamColors.FocusWhite else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(3.dp))
                .background(if (active) SteamColors.FocusTextDark else SteamColors.DeckSurfaceAlt)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = badge,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )
        }
        Text(
            text = label,
            color = if (active) SteamColors.FocusTextDark else SteamColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FaceGlyphHint(key: String, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(19.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.90f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = key, color = SteamColors.FocusTextDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text(text = label, color = SteamColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Authentic Steam Deck MangoHUD Performance Overlay (Levels 1, 2, 3, and 4!)
 */
@Composable
fun PerformanceOverlayHud(
    state: FlipOsUiState,
    modifier: Modifier = Modifier
) {
    val level = state.settings.overlayLevel
    if (level == OverlayLevel.OFF) return
    val t = state.telemetry
    val b = state.battery
    val fps = if (state.settings.frameLimitFps <= 0) 60 else state.settings.frameLimitFps

    when (level) {
        OverlayLevel.FPS_ONLY -> {
            // Level 1: Minimal Valve green FPS number
            Box(
                modifier = modifier
                    .background(Color(0xA8000000))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$fps",
                    color = SteamColors.SteamGreen,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        OverlayLevel.HORIZONTAL_STRIP -> {
            // Level 2: Signature Steam Deck horizontal top telemetry bar + frametime sparkline
            Row(
                modifier = modifier
                    .background(Color(0xCC06080B))
                    .border(0.5.dp, Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HudKV("BATT", "${b.level}%", if (b.charging) SteamColors.SteamGreen else Color.White)
                HudKV("GPU", "${t.gpuPercent.toInt()}%", Color(0xFFA855F7))
                HudKV("CPU", "${t.cpuPercent.toInt()}%", SteamColors.SteamBlue)
                if (t.socTempC > 0f) {
                    HudKV("TEMP", "${t.socTempC.toInt()}°C", if (t.socTempC >= 70f) SteamColors.DangerRed else SteamColors.WarningAmber)
                }
                if (t.ramTotalMb > 0) {
                    HudKV("RAM", String.format(Locale.US, "%.1fG", t.ramUsedMb / 1024f), SteamColors.TextPrimary)
                }
                HudKV("FPS", "$fps", SteamColors.SteamGreen)
                TelemetrySparklineChart(
                    values = state.frametimeHistory.takeLast(14),
                    maxValue = 35f,
                    lineColor = SteamColors.SteamGreen,
                    modifier = Modifier.width(54.dp).height(16.dp)
                )
            }
        }
        OverlayLevel.DETAILED, OverlayLevel.FULL_DEV -> {
            // Level 3 & 4: Classic vertical MangoHUD box
            Column(
                modifier = modifier
                    .width(if (level == OverlayLevel.FULL_DEV) 215.dp else 178.dp)
                    .background(Color(0xD805070A))
                    .border(0.5.dp, Color.White.copy(alpha = 0.16f))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("FLIPOS MANGOHUD", color = SteamColors.SteamBlue, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text("$fps FPS", color = SteamColors.SteamGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
                }
                MangoRow("GPU", "${t.gpuPercent.toInt()}%  ${t.gpuMhz}MHz", Color(0xFFA855F7))
                MangoRow("CPU", "${t.cpuPercent.toInt()}%  ${t.cpuMhz}MHz", SteamColors.SteamBlue)
                MangoRow("SOC", "${t.socTempC}°C", if (t.socTempC >= 70f) SteamColors.DangerRed else SteamColors.WarningAmber)
                MangoRow("RAM", "${t.ramUsedMb}/${t.ramTotalMb}MB", Color.White)
                MangoRow("BAT", "${b.level}% (${b.tempC}°C)", if (b.charging) SteamColors.SteamGreen else SteamColors.WarningAmber)
                if (level == OverlayLevel.FULL_DEV) {
                    MangoRow("CLUST", t.clusterMhz.joinToString("/") { "$it" }.ifBlank { "—" }, SteamColors.TextSecondary)
                    MangoRow("VOLT", "${b.voltageMv}mV", SteamColors.TextSecondary)
                    MangoRow("CORE", if (t.rustEngineActive) "RUST JNI" else "JVM", SteamColors.SteamBlue)
                }
                TelemetrySparklineChart(
                    values = state.frametimeHistory.takeLast(20),
                    maxValue = 35f,
                    lineColor = SteamColors.SteamGreen,
                    modifier = Modifier.fillMaxWidth().height(22.dp)
                )
            }
        }
    }
}

@Composable
private fun HudKV(k: String, v: String, vCol: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(k, color = SteamColors.TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text(v, color = vCol, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MangoRow(k: String, v: String, vCol: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(k, color = SteamColors.TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text(v, color = vCol, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Steam Deck Button Chord Shortcuts Cheat Sheet Overlay
 */
@Composable
fun ChordGuideOverlay(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD6080B10))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(560.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SteamColors.DeckPanel)
                .border(1.dp, SteamColors.BorderStrong, RoundedCornerShape(4.dp))
                .clickable(enabled = false) {}
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlipOsLogoMark(size = 26.dp, animated = true)
                    Column {
                        Text("STEAM & HANDHELD SHORTCUTS", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
                        Text("Retroid Pocket Flip 2 · Gaming Mode & Desktop Mode", color = SteamColors.TextMuted, fontSize = 11.sp)
                    }
                }
                SteamActionButton("Close", onClick = onDismiss)
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SteamColors.BorderSubtle))

            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("GAMING MODE", color = SteamColors.SteamBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    ChordRow("START / MENU", "Open Left STEAM Menu")
                    ChordRow("SELECT / VIEW", "Open Right Quick Access (•••)")
                    ChordRow("LB / RB", "Switch Library / QAM / Detail Tabs")
                    ChordRow("A / B", "Select / Back (Swappable)")
                    ChordRow("X", "Quick Launch / Favorite")
                    ChordRow("Y", "Open Global Search")
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DESKTOP MODE (KDE PLASMA)", color = SteamColors.KdeAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    ChordRow("LEFT STICK / D-PAD", "Move Virtual Mouse Cursor")
                    ChordRow("HOLD A / R2 / L3", "Click, Drag Windows & Resize")
                    ChordRow("RIGHT STICK", "Scroll Active Window / List")
                    ChordRow("X BUTTON", "Open Desktop Context Menu")
                    ChordRow("LB / RB", "Cycle Open Windows")
                    ChordRow("START / SELECT", "Kickoff Menu / System Tray")
                }
            }
        }
    }
}

@Composable
private fun ChordRow(keys: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurface)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(keys, color = SteamColors.FocusWhite, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text(desc, color = SteamColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Authentic SteamOS 3 4-Digit PIN Lock Screen (Touch + Keypad)
 */
@Composable
fun LockScreenOverlay(
    userName: String,
    hasError: Boolean,
    onSubmitPin: (String) -> Boolean,
    onClearError: () -> Unit
) {
    var digits by remember { mutableStateOf("") }

    fun appendDigit(d: String) {
        if (hasError) onClearError()
        if (digits.length < 4) {
            val next = digits + d
            digits = next
            if (next.length == 4) {
                if (!onSubmitPin(next)) {
                    digits = ""
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SteamColors.DeckCanvasDeep),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(320.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SteamColors.DeckPanel)
                .border(1.dp, if (hasError) SteamColors.DangerRed else SteamColors.BorderStrong, RoundedCornerShape(4.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FlipOsLogoMark(size = 42.dp, animated = true)
            Text("ENTER PIN · $userName", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (i < digits.length) SteamColors.SteamBlue else SteamColors.DeckSurfaceAlt)
                            .border(1.dp, if (hasError) SteamColors.DangerRed else Color.White.copy(alpha = 0.25f), CircleShape)
                    )
                }
            }
            if (hasError) {
                Text("Incorrect PIN — try again", color = SteamColors.DangerRed, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("C", "0", "⌫"))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .size(width = 76.dp, height = 44.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(SteamColors.DeckSurface)
                                    .clickable {
                                        when (key) {
                                            "C" -> digits = ""
                                            "⌫" -> if (digits.isNotEmpty()) digits = digits.dropLast(1)
                                            else -> appendDigit(key)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(key, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 5 Distinct Animated Custom Boot-Up Screens + User Custom Image / Title / Accent Support
 */
@Composable
fun BootSplashOverlay(
    settings: FlipSettings,
    customImage: ImageBitmap?,
    wakeMode: Boolean,
    onSkip: () -> Unit
) {
    val style = settings.bootSplashStyle
    val accent = remember(settings.customBootAccentHex, style) {
        if (settings.customBootAccentHex.startsWith("#")) {
            try { Color(android.graphics.Color.parseColor(settings.customBootAccentHex)) }
            catch (_: Exception) { Color(style.accentHex) }
        } else {
            Color(style.accentHex)
        }
    }
    val title = settings.customBootTitle.ifBlank { "FlipOS" }
    val subtitle = if (wakeMode) {
        "WAKING RETROID FLIP 2 · RESUMING SESSION"
    } else {
        settings.customBootSubtitle.ifBlank { style.defaultSubtitle }
    }

    val infinite = rememberInfiniteTransition(label = "bootAnim")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "bootProgress"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bootPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onSkip),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (style) {
                BootSplashStyle.STEAMOS_PRISM -> {
                    for (i in 0..2) {
                        val p = (progress + i * 0.33f) % 1f
                        val radius = (minOf(w, h) * 0.14f) + p * (minOf(w, h) * 0.48f)
                        drawCircle(
                            color = accent.copy(alpha = (1f - p) * 0.42f),
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }
                BootSplashStyle.FLIP_CLAMSHELL -> {
                    val spread = 35f + pulse * 95f
                    drawArc(
                        color = accent.copy(alpha = 0.5f),
                        startAngle = 180f - spread / 2f,
                        sweepAngle = spread,
                        useCenter = false,
                        topLeft = Offset(cx - 170.dp.toPx(), cy - 170.dp.toPx()),
                        size = Size(340.dp.toPx(), 340.dp.toPx()),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.38f),
                        startAngle = -spread / 2f,
                        sweepAngle = spread,
                        useCenter = false,
                        topLeft = Offset(cx - 170.dp.toPx(), cy - 170.dp.toPx()),
                        size = Size(340.dp.toPx(), 340.dp.toPx()),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                BootSplashStyle.CRT_PHOSPHOR -> {
                    var y = 0f
                    while (y < h) {
                        drawLine(color = accent.copy(alpha = 0.06f), start = Offset(0f, y), end = Offset(w, y), strokeWidth = 2f)
                        y += 10f
                    }
                    val scanY = progress * h
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.Transparent, accent.copy(alpha = 0.22f), Color.Transparent),
                            startY = scanY - 40f,
                            endY = scanY + 40f
                        ),
                        topLeft = Offset(0f, scanY - 40f),
                        size = Size(w, 80f)
                    )
                }
                BootSplashStyle.CYBER_ORBIT -> {
                    val r1 = 135.dp.toPx()
                    val r2 = 168.dp.toPx()
                    rotate(progress * 360f, Offset(cx, cy)) {
                        drawArc(
                            color = accent.copy(alpha = 0.72f),
                            startAngle = 0f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(cx - r1, cy - r1),
                            size = Size(r1 * 2, r1 * 2),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    rotate(-progress * 360f, Offset(cx, cy)) {
                        drawArc(
                            color = Color(0xFF22D3EE).copy(alpha = 0.65f),
                            startAngle = 140f,
                            sweepAngle = 130f,
                            useCenter = false,
                            topLeft = Offset(cx - r2, cy - r2),
                            size = Size(r2 * 2, r2 * 2),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                BootSplashStyle.EMBER_HALO -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.35f * pulse), accent.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = 240.dp.toPx() * pulse
                        ),
                        radius = 240.dp.toPx() * pulse,
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (customImage != null) {
                Image(
                    bitmap = customImage,
                    contentDescription = "Custom Boot Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size((102 * pulse).dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.5.dp, accent, RoundedCornerShape(16.dp))
                )
            } else {
                FlipOsLogoMark(size = (102 * pulse).dp, accent = accent, animated = true)
            }

            Spacer(Modifier.height(22.dp))
            Text(text = title, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.2.sp)
            Spacer(Modifier.height(6.dp))
            Text(text = subtitle, color = accent, fontSize = 11.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.6.sp)
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.35f + 0.65f * ((pulse - 0.88f) / 0.24f).coerceIn(0f, 1f))
                        .background(accent)
                )
            }
        }
    }
}

/**
 * Rich Animated OLED Sleep Mode (Burn-in Shift + Clock/Date + Battery + Network)
 */
@Composable
fun SleepScreenOverlay(
    state: FlipOsUiState,
    onWake: () -> Unit
) {
    val clock = rememberLiveClock(state.settings.use24HourClock)
    val date = rememberLiveDate()
    val infinite = rememberInfiniteTransition(label = "sleepShift")
    val driftX by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "driftX"
    )
    val driftY by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(11000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "driftY"
    )

    val shiftX = if (state.settings.sleepBurnInShift) driftX.dp else 0.dp
    val shiftY = if (state.settings.sleepBurnInShift) driftY.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onWake),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(x = shiftX, y = shiftY)
        ) {
            FlipOsLogoMark(size = 44.dp, accent = SteamColors.SteamBlue.copy(alpha = 0.75f), animated = true)
            Spacer(Modifier.height(14.dp))
            Text(text = clock, color = Color.White.copy(alpha = 0.86f), fontSize = 56.sp, fontWeight = FontWeight.Light)
            Text(text = date, color = SteamColors.SteamBlue.copy(alpha = 0.82f), fontSize = 14.sp, fontWeight = FontWeight.Medium)

            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (state.settings.sleepShowBattery) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0E131B))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = if (state.battery.charging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = if (state.battery.charging) SteamColors.SteamGreen else SteamColors.SteamBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text("${state.battery.level}% · ${state.battery.statusLabel}", color = SteamColors.TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                }
                if (state.settings.sleepShowNetwork) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0E131B))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = if (state.network.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = if (state.network.wifiConnected) SteamColors.SteamBlue else SteamColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(if (state.network.wifiConnected) state.network.ssid.ifBlank { "Wi-Fi Connected" } else "Offline", color = SteamColors.TextSecondary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            Text("OLED SLEEP MODE · PRESS ANY BUTTON OR TAP TO WAKE", color = SteamColors.TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.4.sp)
        }
    }
}

@Composable
fun PowerMenuDialog(
    onDismiss: () -> Unit,
    onSleep: () -> Unit,
    onDesktopMode: () -> Unit,
    onRestartUi: () -> Unit,
    onAndroidSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC06090E))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(360.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SteamColors.DeckPanel)
                .border(1.dp, SteamColors.BorderStrong, RoundedCornerShape(4.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FlipOsLogoMark(size = 24.dp, animated = true)
                Text("POWER", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SteamColors.BorderSubtle))
            PowerRow(Icons.Rounded.Bedtime, "Sleep", "Enter OLED sleep standby", onSleep)
            PowerRow(Icons.Rounded.Computer, "Switch to Desktop", "KDE Plasma 6 Breeze Dark Desktop", onDesktopMode)
            PowerRow(Icons.Rounded.RestartAlt, "Restart FlipOS", "Replay custom boot splash & rescan", onRestartUi)
            PowerRow(Icons.Rounded.Settings, "Android System Settings", "Open underlying Android settings", onAndroidSettings)
            Spacer(Modifier.height(4.dp))
            SteamActionButton("Cancel", modifier = Modifier.fillMaxWidth(), onClick = onDismiss)
        }
    }
}

@Composable
private fun PowerRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(20.dp))
        Column {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = SteamColors.TextMuted, fontSize = 11.sp)
        }
    }
}
