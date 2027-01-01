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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.flipos.nativeos.ui.theme.SteamColors

@Composable
fun SystemMenuDrawer(
    open: Boolean,
    currentRoute: MainRoute,
    userName: String,
    rustActive: Boolean,
    onClose: () -> Unit,
    onNavigate: (MainRoute) -> Unit,
    onSwitchToDesktop: () -> Unit,
    onRefreshApps: () -> Unit,
    onPowerMenu: () -> Unit
) {
    AnimatedVisibility(visible = open, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(onClick = onClose)
        )
    }

    AnimatedVisibility(
        visible = open,
        enter = slideInHorizontally { -it },
        exit = slideOutHorizontally { -it }
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(292.dp)
                .background(SteamColors.DeckDrawer)
                .border(1.dp, SteamColors.BorderSubtle)
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("FlipOS", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = if (rustActive) "SteamOS 3 UI · Rust Core" else "SteamOS 3 UI · Native",
                            color = SteamColors.SteamBlue,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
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

                HorizontalDivider(color = SteamColors.BorderSubtle, modifier = Modifier.padding(vertical = 6.dp))

                DrawerNavItem(Icons.Rounded.Home, "Home", currentRoute == MainRoute.HOME) {
                    onNavigate(MainRoute.HOME)
                }
                DrawerNavItem(Icons.Rounded.SportsEsports, "Library", currentRoute == MainRoute.LIBRARY) {
                    onNavigate(MainRoute.LIBRARY)
                }
                DrawerNavItem(Icons.Rounded.Settings, "Settings", currentRoute == MainRoute.SETTINGS) {
                    onNavigate(MainRoute.SETTINGS)
                }
                DrawerNavItem(Icons.Rounded.Refresh, "Rescan Installed APKs", false) {
                    onClose()
                    onRefreshApps()
                }

                HorizontalDivider(color = SteamColors.BorderSubtle, modifier = Modifier.padding(vertical = 6.dp))

                DrawerNavItem(
                    icon = Icons.Rounded.Computer,
                    label = "Switch to Desktop",
                    active = false,
                    accent = SteamColors.SteamBlue,
                    onClick = onSwitchToDesktop
                )
                DrawerNavItem(
                    icon = Icons.Rounded.PowerSettingsNew,
                    label = "Power",
                    active = false,
                    accent = SteamColors.WarningAmber,
                    onClick = onPowerMenu
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SteamColors.DeckSurface)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(userName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Retroid Pocket Flip 2", color = SteamColors.TextMuted, fontSize = 11.sp)
                }
                Icon(Icons.Rounded.Gamepad, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) SteamColors.SteamBlue.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                1.dp,
                if (active) SteamColors.SteamBlue.copy(alpha = 0.65f) else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (active) SteamColors.SteamBlue else accent, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            color = if (active) Color.White else SteamColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
        )
    }
}
