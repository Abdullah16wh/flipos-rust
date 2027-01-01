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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.MainRoute
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.theme.SteamColors

@Composable
fun SystemMenuDrawer(
    state: FlipOsUiState,
    onClose: () -> Unit,
    onFocusIndex: (Int) -> Unit,
    onActivateIndex: (Int) -> Unit
) {
    AnimatedVisibility(visible = state.systemMenuOpen, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(onClick = onClose)
        )
    }

    AnimatedVisibility(
        visible = state.systemMenuOpen,
        enter = slideInHorizontally { -it },
        exit = slideOutHorizontally { -it }
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(316.dp)
                .background(SteamColors.DeckDrawer)
                .border(1.dp, SteamColors.SteamBlue.copy(alpha = 0.25f))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Branded Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FlipOsLogoMark(size = 34.dp, animated = true)
                        Column {
                            Text("FlipOS v3", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = if (state.telemetry.rustEngineActive) "SteamOS 3 · Rust Engine" else "SteamOS 3 · Native",
                                color = SteamColors.SteamBlue,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = SteamColors.TextSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClose)
                            .padding(6.dp)
                    )
                }

                HorizontalDivider(color = SteamColors.BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))

                DrawerSectionLabel("GAMING")
                DrawerNavItem(Icons.Rounded.Home, "Home", state.route == MainRoute.HOME, state.systemMenuFocusIdx == 0) {
                    onFocusIndex(0); onActivateIndex(0)
                }
                DrawerNavItem(Icons.Rounded.SportsEsports, "Library (${state.games.size})", state.route == MainRoute.LIBRARY, state.systemMenuFocusIdx == 1) {
                    onFocusIndex(1); onActivateIndex(1)
                }
                DrawerNavItem(Icons.Rounded.Star, "Favorites", false, state.systemMenuFocusIdx == 2, SteamColors.WarningAmber) {
                    onFocusIndex(2); onActivateIndex(2)
                }
                DrawerNavItem(Icons.Rounded.Gamepad, "Emulators", false, state.systemMenuFocusIdx == 3, Color(0xFF38BDF8)) {
                    onFocusIndex(3); onActivateIndex(3)
                }

                DrawerSectionLabel("SYSTEM & CUSTOMIZATION")
                DrawerNavItem(Icons.Rounded.Settings, "Settings", state.route == MainRoute.SETTINGS, state.systemMenuFocusIdx == 4) {
                    onFocusIndex(4); onActivateIndex(4)
                }
                DrawerNavItem(Icons.Rounded.AutoAwesome, "Boot Screens & Sleep", false, state.systemMenuFocusIdx == 5, Color(0xFFC084FC)) {
                    onFocusIndex(5); onActivateIndex(5)
                }
                DrawerNavItem(Icons.Rounded.Refresh, "Rescan Installed APKs", false, state.systemMenuFocusIdx == 6) {
                    onFocusIndex(6); onActivateIndex(6)
                }

                DrawerSectionLabel("DESKTOP & POWER")
                DrawerNavItem(Icons.Rounded.Computer, "Switch to Desktop", false, state.systemMenuFocusIdx == 7, SteamColors.SteamBlue) {
                    onFocusIndex(7); onActivateIndex(7)
                }
                DrawerNavItem(Icons.Rounded.Bedtime, "Sleep Mode (OLED)", false, state.systemMenuFocusIdx == 8, Color(0xFF60A5FA)) {
                    onFocusIndex(8); onActivateIndex(8)
                }
                DrawerNavItem(Icons.Rounded.PowerSettingsNew, "Power Options", false, state.systemMenuFocusIdx == 9, SteamColors.WarningAmber) {
                    onFocusIndex(9); onActivateIndex(9)
                }
            }

            // Live Mini Status Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SteamColors.DeckSurface)
                    .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(state.settings.userName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${state.battery.level}% · ${state.telemetry.socTempC.toInt()}°C",
                        color = SteamColors.SteamBlue,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (state.network.wifiConnected) state.network.ssid.ifBlank { "Wi-Fi Online" } else "Offline",
                        color = SteamColors.TextSecondary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "CPU ${state.telemetry.cpuPercent.toInt()}% · RAM ${state.telemetry.ramUsedMb}MB",
                        color = SteamColors.TextMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        color = SteamColors.TextMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    label: String,
    activeRoute: Boolean,
    focused: Boolean,
    accent: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    focused -> SteamColors.SteamBlue.copy(alpha = 0.28f)
                    activeRoute -> SteamColors.DeckSurface
                    else -> Color.Transparent
                }
            )
            .border(
                width = if (focused) 1.5.dp else 1.dp,
                color = when {
                    focused -> Color.White.copy(alpha = 0.9f)
                    activeRoute -> SteamColors.SteamBlue.copy(alpha = 0.5f)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (focused || activeRoute) SteamColors.SteamBlue else accent,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            color = if (focused || activeRoute) Color.White else SteamColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = if (focused || activeRoute) FontWeight.Bold else FontWeight.Medium
        )
    }
}
