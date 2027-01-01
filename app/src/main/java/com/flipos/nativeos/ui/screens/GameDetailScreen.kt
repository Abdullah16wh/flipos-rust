package com.flipos.nativeos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
fun GameDetailScreen(
    game: GameApp,
    state: FlipOsUiState,
    onTabChange: (GameDetailTab) -> Unit,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePinDesktop: () -> Unit,
    onUpdateProfile: (PerGameProfile) -> Unit,
    onOpenAndroidAppInfo: () -> Unit
) {
    val canvasBg = if (state.settings.oledPureBlack) SteamColors.OledBlack else SteamColors.DeckCanvas
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. Full-bleed SteamOS Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            game.accentColor.copy(alpha = 0.50f),
                            SteamColors.DeckPanel,
                            canvasBg
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0x990E141B))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("BACK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                GameCardArtwork(
                    app = game,
                    showVerifiedBadge = false,
                    modifier = Modifier
                        .size(106.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.5.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(4.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SteamVerifiedBadge(
                        label = if (game.category == AppCategory.APP) "Playable on Retroid Flip 2" else "Verified on Retroid Flip 2",
                        playableOnly = game.category == AppCategory.APP
                    )
                    Text(game.title, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text(game.packageName, color = SteamColors.TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        // 2. Signature Steam Deck Action & Metadata Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SteamColors.DeckPanel)
                .border(0.5.dp, SteamColors.BorderSubtle)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Big solid Steam Green PLAY button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(SteamColors.SteamGreen)
                        .clickable(onClick = onPlay)
                        .padding(horizontal = 32.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Text("PLAY", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                }

                DetailMetaCol("CLOUD STATUS", "Local Sync")
                DetailMetaCol("PLAY TIME", formatPlaytime(game.playtimeMinutes))
                DetailMetaCol("PLATFORM", game.platform)
                DetailMetaCol("SIZE ON DISK", "${game.sizeMb} MB")
            }

            // Right-side Steam Deck Utility Icon Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailIconButton(Icons.Rounded.Gamepad, "Controller", state.gameDetailTab == GameDetailTab.CONTROLLER) {
                    onTabChange(GameDetailTab.CONTROLLER)
                }
                DetailIconButton(Icons.Rounded.Bolt, "Perf", state.gameDetailTab == GameDetailTab.PERFORMANCE) {
                    onTabChange(GameDetailTab.PERFORMANCE)
                }
                DetailIconButton(Icons.Rounded.PushPin, "Desktop", game.pinnedToDesktop, onTogglePinDesktop)
                DetailIconButton(
                    icon = if (game.favorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    desc = "Favorite",
                    active = game.favorite,
                    onClick = onToggleFavorite
                )
                DetailIconButton(Icons.Rounded.Settings, "Android Info", false, onOpenAndroidAppInfo)
            }
        }

        // 3. LB/RB Sub-Tabs Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SteamColors.DeckBg)
                .border(0.5.dp, SteamColors.BorderSubtle)
                .padding(horizontal = 24.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameDetailTab.entries.forEach { tab ->
                val sel = state.gameDetailTab == tab
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .clickable { onTabChange(tab) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tab.label.uppercase(Locale.US),
                        color = if (sel) Color.White else SteamColors.TextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(modifier = Modifier.width(38.dp).height(2.5.dp).background(if (sel) SteamColors.SteamBlue else Color.Transparent))
                }
            }
        }

        // 4. Sub-Tab Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state.gameDetailTab) {
                GameDetailTab.ACTIVITY -> {
                    SteamSectionHeader("SESSION & LAUNCH OVERVIEW")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(3.dp))
                                .background(SteamColors.DeckSurface)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("COMPATIBILITY REPORT", color = SteamColors.SteamGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text("Native Android / Retroid Flip 2 Compatible", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Launches directly via Android PackageManager with zero WebView background RAM.", color = SteamColors.TextSecondary, fontSize = 12.sp)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(3.dp))
                                .background(SteamColors.DeckSurface)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("ACTIVE PROFILE", color = SteamColors.SteamBlue, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text(
                                if (game.profile.useCustom) "Per-Game: ${game.profile.powerMode.label} · ${game.profile.fpsCap} FPS"
                                else "Using Global System Profile (${state.settings.powerMode.label})",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Fan: ${if (game.profile.useCustom) game.profile.fanMode.label else state.settings.fanMode.label} · Filter: ${game.profile.scalingFilter.label}", color = SteamColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                }

                GameDetailTab.PERFORMANCE -> {
                    SteamToggleRow(
                        title = "Use Per-Game Performance Profile",
                        subtitle = "Overrides global Quick Access settings when launching ${game.title}",
                        checked = game.profile.useCustom
                    ) { c -> onUpdateProfile(game.profile.copy(useCustom = c)) }

                    SteamNotchedSelector(
                        label = "Target Framerate Limit",
                        valueText = if (game.profile.fpsCap == 0) "Off" else "${game.profile.fpsCap} FPS",
                        options = listOf(30, 40, 45, 60, 0),
                        selected = game.profile.fpsCap,
                        optionLabel = { if (it == 0) "OFF" else "$it" }
                    ) { fps -> onUpdateProfile(game.profile.copy(useCustom = true, fpsCap = fps)) }

                    SteamNotchedSelector(
                        label = "Power Profile",
                        valueText = game.profile.powerMode.label,
                        options = PowerMode.entries,
                        selected = game.profile.powerMode,
                        optionLabel = { it.label }
                    ) { pm -> onUpdateProfile(game.profile.copy(useCustom = true, powerMode = pm)) }

                    SteamNotchedSelector(
                        label = "Fan Curve",
                        valueText = game.profile.fanMode.label,
                        options = FanMode.entries,
                        selected = game.profile.fanMode,
                        optionLabel = { it.label }
                    ) { fm -> onUpdateProfile(game.profile.copy(useCustom = true, fanMode = fm)) }

                    SteamNotchedSelector(
                        label = "Scaling Filter",
                        valueText = game.profile.scalingFilter.label,
                        options = ScalingFilter.entries,
                        selected = game.profile.scalingFilter,
                        optionLabel = { it.label }
                    ) { sf -> onUpdateProfile(game.profile.copy(useCustom = true, scalingFilter = sf)) }

                    SteamToggleRow("Half-Rate Shading", "Reduces GPU shading cost in 2D/indie titles", game.profile.halfRateShading) { c ->
                        onUpdateProfile(game.profile.copy(useCustom = true, halfRateShading = c))
                    }
                }

                GameDetailTab.CONTROLLER -> {
                    SteamSectionHeader("STEAM INPUT · RETROID FLIP 2 TEMPLATE", state.settings.controllerLayout.label)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(3.dp)).background(SteamColors.DeckSurface).padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("LEFT SIDE INPUTS", color = SteamColors.SteamBlue, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text("Left Stick: Analog Move (Deadzone ${state.settings.deadzonePercent}%)", color = Color.White, fontSize = 12.sp)
                            Text("D-Pad: Directional Navigation", color = SteamColors.TextSecondary, fontSize = 12.sp)
                            Text("L1 / L2: Bumper / Analog Trigger", color = SteamColors.TextSecondary, fontSize = 12.sp)
                        }
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(3.dp)).background(SteamColors.DeckSurface).padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("RIGHT SIDE INPUTS", color = SteamColors.SteamGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text("Face Buttons: ${state.settings.controllerLayout.label}", color = Color.White, fontSize = 12.sp)
                            Text("Right Stick: Camera / Scroll", color = SteamColors.TextSecondary, fontSize = 12.sp)
                            Text("Haptics: ${if (state.settings.hapticsEnabled) "${state.settings.hapticStrength}%" else "Off"}", color = SteamColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                }

                GameDetailTab.PROPERTIES -> {
                    SteamSectionHeader("PACKAGE & DESKTOP INTEGRATION")
                    SteamToggleRow("Favorite in Library", "Pins to Home & Favorites Collection", game.favorite) { onToggleFavorite() }
                    SteamToggleRow("Pin Shortcut to Desktop Mode", "Shows app icon on KDE Plasma wallpaper", game.pinnedToDesktop) { onTogglePinDesktop() }
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(SteamColors.DeckSurface).padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("Package ID: ${game.packageName}", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("Version: ${game.versionName.ifBlank { "1.0" }} · APK Size: ${game.sizeMb} MB", color = SteamColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    SteamActionButton("Open Android System App Info", Icons.Rounded.OpenInNew, primary = true, onClick = onOpenAndroidAppInfo)
                }
            }
        }
    }
}

@Composable
private fun DetailMetaCol(label: String, value: String) {
    Column {
        Text(label, color = SteamColors.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DetailIconButton(
    icon: ImageVector,
    desc: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (active) SteamColors.FocusWhite else SteamColors.DeckSurfaceAlt)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (active) SteamColors.FocusTextDark else Color.White,
            modifier = Modifier.size(19.dp)
        )
    }
}
