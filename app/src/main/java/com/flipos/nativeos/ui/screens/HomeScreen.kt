package com.flipos.nativeos.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.*
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.components.*
import com.flipos.nativeos.ui.theme.SteamColors
import java.util.Locale

@Composable
fun HomeScreen(
    state: FlipOsUiState,
    onFocusIndex: (Int) -> Unit,
    onOpenGame: (GameApp) -> Unit,
    onLaunchGame: (GameApp) -> Unit,
    onOpenLibraryTab: (LibraryTab) -> Unit,
    onNavigate: (MainRoute, SettingsCategory?) -> Unit,
    onSwitchDesktop: () -> Unit,
    onOpenChordGuide: () -> Unit,
    onRescan: () -> Unit
) {
    val canvasBg = if (state.settings.oledPureBlack) SteamColors.OledBlack else SteamColors.DeckCanvas
    val games = state.games
    val safeIndex = state.focusedHomeIndex.coerceIn(0, (games.size - 1).coerceAtLeast(0))
    val focusedGame = games.getOrNull(safeIndex)
    val heroAccent by animateColorAsState(
        targetValue = focusedGame?.accentColor ?: SteamColors.SteamBlue,
        animationSpec = tween(400),
        label = "heroAccent"
    )
    val infinite = rememberInfiniteTransition(label = "deckFocusRing")
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ringAlpha"
    )
    val carouselState = rememberLazyListState()

    LaunchedEffect(safeIndex, games.size) {
        if (games.isNotEmpty()) {
            carouselState.animateScrollToItem(safeIndex)
        }
    }

    val favorites = remember(games) { games.filter { it.favorite } }
    val emulators = remember(games) { games.filter { it.category == AppCategory.EMULATOR } }
    val androidGames = remember(games) { games.filter { it.category == AppCategory.GAME } }
    val streaming = remember(games) { games.filter { it.category == AppCategory.STREAMING } }
    val primaryVol = state.storageVolumes.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        // Authentic SteamOS 3 Full-Bleed Ambient Hero Wash
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            heroAccent.copy(alpha = 0.40f),
                            heroAccent.copy(alpha = 0.14f),
                            canvasBg
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Focused Game Banner Strip (Title + Verified Badge + Green PLAY + Details)
            item {
                if (focusedGame != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SteamVerifiedBadge(
                                    label = if (focusedGame.category == AppCategory.APP) "Playable" else "Verified on Flip 2",
                                    playableOnly = focusedGame.category == AppCategory.APP
                                )
                                Text(
                                    text = "${focusedGame.platform.uppercase(Locale.US)}  ·  ${formatPlaytime(focusedGame.playtimeMinutes)}  ·  ${focusedGame.sizeMb} MB",
                                    color = SteamColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = focusedGame.title,
                                color = Color.White,
                                fontSize = 29.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SteamActionButton(
                                label = "PLAY",
                                icon = Icons.Rounded.PlayArrow,
                                green = true,
                                onClick = { onLaunchGame(focusedGame) }
                            )
                            SteamActionButton(
                                label = "Game Info",
                                icon = Icons.Rounded.Info,
                                onClick = { onOpenGame(focusedGame) }
                            )
                        }
                    }
                }
            }

            // 2. RECENT GAMES — Exact Steam Deck Wide First Capsule + Vertical 2:3 Capsules
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RECENT GAMES",
                            color = SteamColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .clickable { onOpenLibraryTab(LibraryTab.ALL) }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text("VIEW ALL ${games.size} IN LIBRARY", color = SteamColors.SteamBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(16.dp))
                        }
                    }

                    if (games.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .height(190.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SteamColors.DeckSurface)
                                .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    if (state.scanningApps) "Indexing installed games, emulators & APKs..." else "No apps indexed yet",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                                SteamActionButton("Scan Installed APKs", Icons.Rounded.Refresh, primary = true, onClick = onRescan)
                            }
                        }
                    } else {
                        LazyRow(
                            state = carouselState,
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            itemsIndexed(games.take(24), key = { _, g -> g.packageName }) { idx, game ->
                                val isFocused = idx == safeIndex
                                val isFirst = idx == 0
                                val scale by animateFloatAsState(
                                    targetValue = if (isFocused) 1.035f else 0.985f,
                                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
                                    label = "capScale"
                                )
                                val cardWidth = if (isFirst) 334.dp else 136.dp

                                Column(
                                    modifier = Modifier
                                        .width(cardWidth)
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        },
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Iconic Steam Deck White Outer Focus Frame (3dp gap + crisp 2.5dp white border)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(194.dp)
                                            .border(
                                                width = if (isFocused) 2.5.dp else 0.dp,
                                                color = if (isFocused) Color.White.copy(alpha = ringAlpha) else Color.Transparent,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(if (isFocused) 3.dp else 0.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .border(
                                                width = if (isFocused) 0.dp else 1.dp,
                                                color = SteamColors.BorderSubtle,
                                                shape = RoundedCornerShape(3.dp)
                                            )
                                            .clickable {
                                                if (isFocused) onOpenGame(game) else onFocusIndex(idx)
                                            }
                                    ) {
                                        GameCardArtwork(
                                            app = game,
                                            featured = isFirst,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (isFirst) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(Color.Transparent, Color(0xEC0B0F14))
                                                        )
                                                    )
                                                    .padding(12.dp)
                                            ) {
                                                Column {
                                                    Text("LAST PLAYED", color = SteamColors.SteamBlue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                                                    Text(game.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                        if (game.favorite) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = "Favorite",
                                                tint = SteamColors.WarningAmber,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(7.dp)
                                                    .size(16.dp)
                                            )
                                        }
                                    }

                                    // Steam Deck shows the crisp title directly beneath the focused capsule
                                    if (!isFirst) {
                                        Text(
                                            text = game.title,
                                            color = if (isFocused) Color.White else SteamColors.TextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. WHAT'S NEW & HANDHELD STATUS (Authentic Steam Deck Home Event Feed Cards)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "WHAT'S NEW & SYSTEM STATUS",
                        color = SteamColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            WhatsNewCard(
                                tag = "KDE PLASMA 6",
                                title = "Switch to Desktop Mode",
                                body = "Full multi-window desktop with Dolphin, Konsole, installed Android apps & Left-Stick cursor.",
                                accent = SteamColors.KdeAccent,
                                icon = Icons.Rounded.Computer,
                                onClick = onSwitchDesktop
                            )
                        }
                        item {
                            WhatsNewCard(
                                tag = "STORAGE HEALTH",
                                title = if (primaryVol != null) String.format(Locale.US, "%.1f GB Free on Internal", primaryVol.freeGb) else "Storage Manager",
                                body = "${games.size} titles indexed across ${state.storageVolumes.size} volume(s). Inspect color-coded breakdown.",
                                accent = SteamColors.SteamBlue,
                                icon = Icons.Rounded.Storage,
                                onClick = { onNavigate(MainRoute.STORAGE, null) }
                            )
                        }
                        item {
                            WhatsNewCard(
                                tag = "BOOT STUDIO",
                                title = "Custom Boot Movies & OLED Sleep",
                                body = "Active movie: ${state.settings.bootSplashStyle.label}. Pick a custom PNG logo or set a 4-digit PIN.",
                                accent = SteamColors.PurpleAccent,
                                icon = Icons.Rounded.AutoAwesome,
                                onClick = { onNavigate(MainRoute.SETTINGS, SettingsCategory.CUSTOMIZATION) }
                            )
                        }
                        item {
                            WhatsNewCard(
                                tag = "RUST KERNEL ENGINE",
                                title = "SoC ${state.telemetry.socTempC.toInt()}°C · CPU ${state.telemetry.cpuPercent.toInt()}%",
                                body = "RAM ${state.telemetry.ramUsedMb}/${state.telemetry.ramTotalMb} MB · ${if (state.hardwareProbe.hasRoot) "Root Active" else "Unrooted Stock"}.",
                                accent = SteamColors.SteamGreen,
                                icon = Icons.Rounded.Memory,
                                onClick = { onNavigate(MainRoute.SETTINGS, SettingsCategory.SYSTEM) }
                            )
                        }
                        item {
                            WhatsNewCard(
                                tag = "CONTROLLER GUIDE",
                                title = "Gamepad Chords & Shortcuts",
                                body = "View Gaming Mode & Desktop Mode joystick mouse shortcuts for Retroid Pocket Flip 2.",
                                accent = SteamColors.WarningAmber,
                                icon = Icons.Rounded.KeyboardCommandKey,
                                onClick = onOpenChordGuide
                            )
                        }
                    }
                }
            }

            // 4. COLLECTIONS SHELF (2x2 Steam Deck Collage Tiles)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "COLLECTIONS",
                            color = SteamColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "OPEN ALL",
                            color = SteamColors.SteamBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .clickable { onNavigate(MainRoute.COLLECTIONS, null) }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            CollectionCollageCard("Favorites", favorites, SteamColors.WarningAmber) {
                                onOpenLibraryTab(LibraryTab.FAVORITES)
                            }
                        }
                        item {
                            CollectionCollageCard("Emulators", emulators, SteamColors.PurpleAccent) {
                                onOpenLibraryTab(LibraryTab.EMULATORS)
                            }
                        }
                        item {
                            CollectionCollageCard("Android Games", androidGames, SteamColors.SteamGreen) {
                                onOpenLibraryTab(LibraryTab.ALL)
                            }
                        }
                        item {
                            CollectionCollageCard("PC & Cloud Stream", streaming, SteamColors.SteamBlue) {
                                onOpenLibraryTab(LibraryTab.STREAMING)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsNewCard(
    tag: String,
    title: String,
    body: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(276.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SteamColors.DeckSurface)
            .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(accent)
        )
        Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                Text(tag, color = accent, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            }
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(body, color = SteamColors.TextSecondary, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun CollectionCollageCard(
    title: String,
    apps: List<GameApp>,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(178.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SteamColors.DeckSurface)
            .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
    ) {
        // 2x2 Mini Capsule Collage
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .background(SteamColors.DeckCanvasDeep)
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (r in 0..1) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0..1) {
                        val app = apps.getOrNull(r * 2 + c)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(2.dp))
                                .background(app?.accentColor?.copy(alpha = 0.25f) ?: SteamColors.DeckPanel),
                            contentAlignment = Alignment.Center
                        ) {
                            if (app?.icon != null) {
                                Image(bitmap = app.icon, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = accent.copy(alpha = 0.35f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text("${apps.size}", color = accent, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        }
    }
}
