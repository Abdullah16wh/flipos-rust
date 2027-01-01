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
    if (minutes <= 0) return "New"
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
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

@Composable
fun GameCardArtwork(
    app: GameApp,
    modifier: Modifier = Modifier,
    featured: Boolean = false
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    app.accentColor.copy(alpha = 0.48f),
                    SteamColors.DeckSurface,
                    SteamColors.OledBlack
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.title,
                contentScale = if (featured) ContentScale.Fit else ContentScale.Crop,
                modifier = if (featured) {
                    Modifier
                        .size(106.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(22.dp))
                } else {
                    Modifier.fillMaxSize()
                }
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.SportsEsports,
                contentDescription = null,
                tint = app.accentColor,
                modifier = Modifier.size(if (featured) 64.dp else 44.dp)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.74f))
                .border(0.5.dp, app.accentColor.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                .padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            Text(
                text = app.platform,
                color = SteamColors.TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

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
            .height(54.dp)
            .background(Color.Black.copy(alpha = 0.84f))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Animated FlipOS Brand Emblem + Navigation Pills + Search
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SteamColors.DeckSurface)
                    .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenSteamMenu)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                FlipOsLogoMark(size = 24.dp, animated = true)
                Text(
                    text = "FlipOS",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            }

            NavPill(label = "Home", active = state.route == MainRoute.HOME) { onNavigate(MainRoute.HOME) }
            NavPill(label = "Library", active = state.route == MainRoute.LIBRARY) { onNavigate(MainRoute.LIBRARY) }
            NavPill(label = "Settings", active = state.route == MainRoute.SETTINGS) { onNavigate(MainRoute.SETTINGS) }

            if (state.searchOpen) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search games & apps...", fontSize = 12.sp) },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = Color.White),
                    trailingIcon = {
                        IconButton(onClick = {
                            onSearchChange("")
                            onToggleSearch()
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close search", tint = SteamColors.TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    },
                    modifier = Modifier.width(200.dp).height(42.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SteamColors.SteamBlue,
                        unfocusedBorderColor = SteamColors.BorderSubtle,
                        focusedContainerColor = SteamColors.DeckSurface,
                        unfocusedContainerColor = SteamColors.DeckSurface
                    )
                )
            } else {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(SteamColors.DeckSurface)
                        .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(18.dp))
                        .clickable {
                            onToggleSearch()
                            if (state.route != MainRoute.LIBRARY) onNavigate(MainRoute.LIBRARY)
                        }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = SteamColors.TextSecondary, modifier = Modifier.size(15.dp))
                    Text("Search", color = SteamColors.TextSecondary, fontSize = 12.sp)
                }
            }
        }

        // Right: Clickable Status Chips (opens specific QAM tab!)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.telemetry.socTempC > 0f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(SteamColors.DeckSurface)
                        .clickable { onOpenQuickAccess(QuickAccessTab.PERFORMANCE) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(13.dp))
                    Text(
                        text = "${state.telemetry.socTempC.toInt()}°C",
                        color = SteamColors.TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SteamColors.DeckSurface)
                    .clickable { onOpenQuickAccess(QuickAccessTab.NETWORK) }
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = if (state.network.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = "Wi-Fi",
                    tint = if (state.network.wifiConnected) SteamColors.TextPrimary else SteamColors.TextMuted,
                    modifier = Modifier.size(15.dp)
                )
                Icon(
                    imageVector = if (state.network.bluetoothDevices.any { it.connected }) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
                    contentDescription = "Bluetooth",
                    tint = if (state.network.bluetoothEnabled) SteamColors.SteamBlue else SteamColors.TextMuted,
                    modifier = Modifier.size(15.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SteamColors.DeckSurface)
                    .clickable { onOpenQuickAccess(QuickAccessTab.BATTERY) }
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = if (state.battery.charging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    contentDescription = "Battery",
                    tint = when {
                        state.battery.charging -> SteamColors.SteamGreen
                        state.battery.level <= 20 -> SteamColors.DangerRed
                        else -> SteamColors.TextPrimary
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${state.battery.level}%",
                    color = SteamColors.TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = clock,
                color = SteamColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenQuickAccess(QuickAccessTab.QUICK) }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(SteamColors.SteamBlue, SteamColors.SteamBlueDeep)))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .clickable { onOpenQuickAccess(QuickAccessTab.SYSTEM) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.settings.userName.take(1).uppercase(Locale.US),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun NavPill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) SteamColors.SteamBlue.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (active) SteamColors.SteamBlue.copy(alpha = 0.65f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (active) Color.White else SteamColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
        )
    }
}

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
        MainRoute.SETTINGS -> null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .background(Color(0xF2080A0F))
            .border(0.5.dp, SteamColors.BorderSubtle)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (state.systemMenuOpen) SteamColors.SteamBlue else SteamColors.DeckSurfaceAlt)
                    .clickable(onClick = onSteamMenu)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlipOsLogoMark(size = 16.dp, animated = false)
                Text("STEAM", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
                Text("Menu", color = if (state.systemMenuOpen) Color.White else SteamColors.TextSecondary, fontSize = 11.sp)
            }
            SteamChipButton(
                badge = "PWR",
                label = "Power",
                highlighted = state.powerMenuOpen,
                onClick = onPowerMenu
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (secondaryLabel != null) {
                ButtonHint(key = "X", label = secondaryLabel, onClick = onSecondary)
            }
            ButtonHint(
                key = confirmKey,
                label = if (state.route == MainRoute.GAME_DETAIL) "Play" else "Select",
                onClick = onPrimary
            )
            ButtonHint(key = backKey, label = "Back", onClick = onBack)
            SteamChipButton(
                badge = "•••",
                label = "Quick Access",
                highlighted = state.quickAccessOpen,
                onClick = onQuickAccess
            )
        }
    }
}

@Composable
private fun SteamChipButton(
    badge: String,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (highlighted) SteamColors.SteamBlue else SteamColors.DeckSurfaceAlt)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = badge,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = label,
            color = if (highlighted) Color.White else SteamColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ButtonHint(key: String, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(21.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.38f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = key, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Text(text = label, color = SteamColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PerformanceOverlayHud(
    level: OverlayLevel,
    telemetry: LiveTelemetry,
    battery: BatteryInfo,
    modifier: Modifier = Modifier
) {
    if (level == OverlayLevel.OFF) return

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xDA06080D))
            .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.40f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HudMetric("CPU", "${telemetry.cpuPercent.toInt()}%", SteamColors.SteamBlue)
        if (level.level >= OverlayLevel.COMPACT.level) {
            if (telemetry.cpuMhz > 0) {
                HudMetric("CLK", "${telemetry.cpuMhz}MHz", Color.White)
            }
            if (telemetry.socTempC > 0f) {
                val tempColor = if (telemetry.socTempC >= 70f) SteamColors.DangerRed else SteamColors.SteamGreen
                HudMetric("SOC", "${telemetry.socTempC.toInt()}°C", tempColor)
            }
        }
        if (level == OverlayLevel.FULL) {
            HudMetric("GPU", "${telemetry.gpuPercent.toInt()}%", Color(0xFFA855F7))
            if (telemetry.ramTotalMb > 0) {
                HudMetric("RAM", "${telemetry.ramUsedMb}/${telemetry.ramTotalMb}MB", SteamColors.TextPrimary)
            }
            HudMetric("BAT", "${battery.level}%", if (battery.charging) SteamColors.SteamGreen else SteamColors.WarningAmber)
            Text(
                text = if (telemetry.rustEngineActive) "RUST" else "JVM",
                color = SteamColors.SteamBlue,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HudMetric(label: String, value: String, valueColor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, color = SteamColors.TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text(text = value, color = valueColor, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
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
        // Style-specific full-screen OLED Canvas backdrop animation
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (style) {
                BootSplashStyle.STEAMOS_PRISM -> {
                    // Expanding Deck shockwaves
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
                    // Dual opposing OLED clamshell unfold arcs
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
                    // Retro CRT horizontal scanlines + sweeping radar bar
                    var y = 0f
                    while (y < h) {
                        drawLine(
                            color = accent.copy(alpha = 0.06f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 2f
                        )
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
                    // Dual counter-rotating neon arcs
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
                    // Warm OLED solar ember glow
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
                        .clip(RoundedCornerShape(24.dp))
                        .border(2.5.dp, accent, RoundedCornerShape(24.dp))
                )
            } else {
                FlipOsLogoMark(
                    size = (102 * pulse).dp,
                    accent = accent,
                    animated = true
                )
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.2.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = accent,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.6.sp
            )
            Spacer(Modifier.height(18.dp))
            // Sleek animated progress bar
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.35f + 0.65f * ((pulse - 0.88f) / 0.24f).coerceIn(0f, 1f))
                        .background(accent)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("Tap or press any button to continue", color = SteamColors.TextMuted, fontSize = 10.sp)
        }
    }
}

/**
 * Rich Animated OLED Sleep Mode (Burn-in Shift + Charging Ring + Clock/Date + Status)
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
            Text(
                text = clock,
                color = Color.White.copy(alpha = 0.84f),
                fontSize = 54.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 1.sp
            )
            Text(
                text = date,
                color = SteamColors.SteamBlue.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(22.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.settings.sleepShowBattery) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A0E16))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = if (state.battery.charging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = if (state.battery.charging) SteamColors.SteamGreen else SteamColors.SteamBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${state.battery.level}% · ${state.battery.statusLabel}",
                            color = SteamColors.TextSecondary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                if (state.settings.sleepShowNetwork) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A0E16))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = if (state.network.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = if (state.network.wifiConnected) SteamColors.SteamBlue else SteamColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (state.network.wifiConnected) state.network.ssid.ifBlank { "Wi-Fi Connected" } else "Offline",
                            color = SteamColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            Text(
                text = "OLED SLEEP MODE · PRESS ANY BUTTON OR TAP TO WAKE",
                color = SteamColors.TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.4.sp
            )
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
            .background(Color.Black.copy(alpha = 0.80f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(360.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(SteamColors.DeckDrawer)
                .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlipOsLogoMark(size = 26.dp, animated = true)
                Text("Power Options", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = SteamColors.BorderSubtle)
            PowerActionRow(Icons.Rounded.Bedtime, "Sleep Mode (OLED)", "Burn-in protected clock & dim screen", onSleep)
            PowerActionRow(Icons.Rounded.Computer, "Switch to Desktop", "KDE Plasma Desktop with Joystick Cursor", onDesktopMode)
            PowerActionRow(Icons.Rounded.RestartAlt, "Restart FlipOS UI", "Replay custom boot screen & refresh apps", onRestartUi)
            PowerActionRow(Icons.Rounded.Settings, "Android System Settings", "Open native Android OS settings", onAndroidSettings)
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cancel", color = SteamColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun PowerActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SteamColors.DeckSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(22.dp))
        Column {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = SteamColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
