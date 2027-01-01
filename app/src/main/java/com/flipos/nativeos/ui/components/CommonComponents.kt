package com.flipos.nativeos.ui.components

import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
fun GameCardArtwork(
    app: GameApp,
    modifier: Modifier = Modifier,
    featured: Boolean = false
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    app.accentColor.copy(alpha = 0.44f),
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
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(22.dp))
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
    onOpenQuickAccess: (QuickAccessTab) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit
) {
    val clock = rememberLiveClock(state.settings.use24HourClock)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(Color.Black.copy(alpha = 0.80f))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NavPill(
                label = "Home",
                active = state.route == MainRoute.HOME,
                onClick = { onNavigate(MainRoute.HOME) }
            )
            NavPill(
                label = "Library",
                active = state.route == MainRoute.LIBRARY,
                onClick = { onNavigate(MainRoute.LIBRARY) }
            )
            NavPill(
                label = "Settings",
                active = state.route == MainRoute.SETTINGS,
                onClick = { onNavigate(MainRoute.SETTINGS) }
            )

            Spacer(Modifier.width(4.dp))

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
                    modifier = Modifier
                        .width(210.dp)
                        .height(42.dp),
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
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = SteamColors.TextSecondary, modifier = Modifier.size(15.dp))
                    Text("Search", color = SteamColors.TextSecondary, fontSize = 12.sp)
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenQuickAccess(QuickAccessTab.QUICK) }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (state.telemetry.socTempC > 0f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SteamColors.DeckSurface)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(13.dp))
                    Text(
                        text = "${state.telemetry.socTempC.toInt()}°C",
                        color = SteamColors.TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Icon(
                imageVector = if (state.network.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                contentDescription = "Wi-Fi",
                tint = if (state.network.wifiConnected) SteamColors.TextPrimary else SteamColors.TextMuted,
                modifier = Modifier.size(16.dp)
            )

            Icon(
                imageVector = Icons.Rounded.Bluetooth,
                contentDescription = "Bluetooth",
                tint = if (state.network.bluetoothEnabled) SteamColors.SteamBlue else SteamColors.TextMuted,
                modifier = Modifier.size(16.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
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

            Text(
                text = clock,
                color = SteamColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(SteamColors.SteamBlueDeep),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.settings.userName.take(1).uppercase(Locale.US),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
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
            .height(44.dp)
            .background(Color(0xF0080A0F))
            .border(0.5.dp, SteamColors.BorderSubtle)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SteamChipButton(
                badge = "STEAM",
                label = "Menu",
                highlighted = state.systemMenuOpen,
                onClick = onSteamMenu
            )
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
            .clip(RoundedCornerShape(8.dp))
            .background(if (highlighted) SteamColors.SteamBlue else SteamColors.DeckSurfaceAlt)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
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
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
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
            .background(Color(0xD806080D))
            .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.38f), RoundedCornerShape(10.dp))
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

@Composable
fun BootSplashOverlay(style: BootSplashStyle, onSkip: () -> Unit) {
    val accent = Color(style.accentHex)
    val infinite = rememberInfiniteTransition(label = "boot")
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(tween(850, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onSkip),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size((94 * pulse).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.48f), Color.Transparent)
                        )
                    )
                    .border(3.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "FlipOS",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = style.subtitle,
                color = accent,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.6.sp
            )
        }
    }
}

@Composable
fun SleepScreenOverlay(use24Hour: Boolean, onWake: () -> Unit) {
    val clock = rememberLiveClock(use24Hour)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onWake),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = SteamColors.SteamBlue.copy(alpha = 0.65f), modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(10.dp))
            Text(text = clock, color = Color.White.copy(alpha = 0.72f), fontSize = 42.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(8.dp))
            Text(text = "Tap or press any button to wake", color = SteamColors.TextMuted, fontSize = 12.sp)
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
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(350.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(SteamColors.DeckDrawer)
                .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = SteamColors.SteamBlue)
                Text("Power Options", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = SteamColors.BorderSubtle)
            PowerActionRow(Icons.Rounded.Bedtime, "Sleep (OLED Dim)", "Dim display to low power", onSleep)
            PowerActionRow(Icons.Rounded.Computer, "Switch to Desktop", "Launch KDE Plasma-style Desktop Mode", onDesktopMode)
            PowerActionRow(Icons.Rounded.RestartAlt, "Restart FlipOS UI", "Replay boot splash & refresh apps", onRestartUi)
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
