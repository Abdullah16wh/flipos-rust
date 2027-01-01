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

/**
 * Authentic Valve SteamOS 3 Left Navigation Drawer:
 * Flat #171D25 surface with unmistakable solid WHITE (#FFFFFF) active/focused row + dark text.
 */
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
                .background(Color(0xA605080C))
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
                .width(292.dp)
                .background(SteamColors.DeckPanel)
                .border(0.5.dp, SteamColors.BorderSubtle)
                .clickable(enabled = false) {}
                .padding(vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Brand Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FlipOsLogoMark(size = 30.dp, animated = true)
                        Column {
                            Text("FLIPOS", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                            Text(
                                text = if (state.telemetry.rustEngineActive) "STEAMOS 3 · RUST CORE" else "STEAMOS 3 · NATIVE",
                                color = SteamColors.SteamBlue,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = SteamColors.TextMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .clickable(onClick = onClose)
                            .padding(4.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SteamColors.BorderSubtle))
                Spacer(Modifier.height(8.dp))

                val items = listOf(
                    Triple(Icons.Rounded.Home, "Home", state.route == MainRoute.HOME),
                    Triple(Icons.Rounded.SportsEsports, "Library", state.route == MainRoute.LIBRARY),
                    Triple(Icons.Rounded.GridView, "Collections", state.route == MainRoute.COLLECTIONS),
                    Triple(Icons.Rounded.PermMedia, "Media & Boot Studio", state.route == MainRoute.MEDIA),
                    Triple(Icons.Rounded.Storage, "Storage Manager", state.route == MainRoute.STORAGE),
                    Triple(Icons.Rounded.KeyboardCommandKey, "Controller Shortcuts", state.chordGuideOpen),
                    Triple(Icons.Rounded.Settings, "Settings", state.route == MainRoute.SETTINGS),
                    Triple(Icons.Rounded.Computer, "Switch to Desktop", false),
                    Triple(Icons.Rounded.PowerSettingsNew, "Power", state.powerMenuOpen)
                )

                items.forEachIndexed { idx, (icon, label, activeRoute) ->
                    if (idx == 6) {
                        Spacer(Modifier.height(8.dp))
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(1.dp).background(SteamColors.BorderSubtle))
                        Spacer(Modifier.height(8.dp))
                    }
                    SteamMenuRow(
                        icon = icon,
                        label = label,
                        focused = state.systemMenuFocusIdx == idx,
                        activeRoute = activeRoute,
                        onClick = {
                            onFocusIndex(idx)
                            onActivateIndex(idx)
                        }
                    )
                }
            }

            // Bottom Hardware Footnote
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(SteamColors.DeckSurface)
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(state.settings.userName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${state.battery.level}% · ${state.telemetry.socTempC.toInt()}°C",
                        color = SteamColors.SteamBlue,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Retroid Pocket Flip 2 · ${state.games.size} installed titles",
                    color = SteamColors.TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun SteamMenuRow(
    icon: ImageVector,
    label: String,
    focused: Boolean,
    activeRoute: Boolean,
    onClick: () -> Unit
) {
    // Authentic SteamOS 3: solid crisp WHITE highlight bar when focused!
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                when {
                    focused -> SteamColors.FocusWhite
                    activeRoute -> SteamColors.DeckSurface
                    else -> Color.Transparent
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = when {
                focused -> SteamColors.FocusTextDark
                activeRoute -> SteamColors.SteamBlue
                else -> SteamColors.TextSecondary
            },
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            color = if (focused) SteamColors.FocusTextDark else Color.White,
            fontSize = 14.sp,
            fontWeight = if (focused || activeRoute) FontWeight.Bold else FontWeight.Medium
        )
    }
}
