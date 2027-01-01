package com.flipos.nativeos.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.AppCategory
import com.flipos.nativeos.model.GameApp
import com.flipos.nativeos.model.LibraryTab
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.components.GameCardArtwork
import com.flipos.nativeos.ui.components.formatPlaytime
import com.flipos.nativeos.ui.theme.SteamColors

@Composable
fun HomeScreen(
    state: FlipOsUiState,
    onFocusIndex: (Int) -> Unit,
    onOpenGame: (GameApp) -> Unit,
    onLaunchGame: (GameApp) -> Unit,
    onOpenLibraryTab: (LibraryTab) -> Unit,
    onSwitchDesktop: () -> Unit,
    onSleep: () -> Unit,
    onRescan: () -> Unit
) {
    val games = state.games
    val safeIndex = state.focusedHomeIndex.coerceIn(0, (games.size - 1).coerceAtLeast(0))
    val focusedGame = games.getOrNull(safeIndex)
    val heroAccent by animateColorAsState(
        targetValue = focusedGame?.accentColor ?: SteamColors.SteamBlue,
        animationSpec = tween(380),
        label = "heroAccent"
    )
    val infinite = rememberInfiniteTransition(label = "homePulse")
    val focusGlow by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "focusGlow"
    )
    val carouselState = rememberLazyListState()

    LaunchedEffect(safeIndex, games.size) {
        if (games.isNotEmpty()) {
            carouselState.animateScrollToItem(safeIndex)
        }
    }

    val favorites = remember(games) { games.filter { it.favorite } }
    val emulators = remember(games) { games.filter { it.category == AppCategory.EMULATOR } }
    val streaming = remember(games) { games.filter { it.category == AppCategory.STREAMING } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SteamColors.OledBlack)
    ) {
        // Animated Ambient OLED Hero Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            heroAccent.copy(alpha = 0.42f),
                            heroAccent.copy(alpha = 0.14f),
                            Color.Black
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // 1. Hero Header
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(heroAccent.copy(alpha = 0.24f))
                                        .border(1.dp, heroAccent.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(focusedGame.platform, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "${formatPlaytime(focusedGame.playtimeMinutes)} · ${focusedGame.sizeMb} MB",
                                    color = SteamColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = focusedGame.title,
                                color = Color.White,
                                fontSize = 31.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onLaunchGame(focusedGame) },
                                colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamGreen),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("PLAY", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            }
                            OutlinedButton(
                                onClick = { onOpenGame(focusedGame) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                            ) {
                                Text("Details", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // 2. SteamOS Recent Games Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RECENT GAMES & APPS",
                            color = SteamColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QuickPillChip(Icons.Rounded.Computer, "Desktop Mode", onSwitchDesktop)
                            QuickPillChip(Icons.Rounded.Bedtime, "Sleep", onSleep)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenLibraryTab(LibraryTab.ALL) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text("All ${games.size}", color = SteamColors.SteamBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    if (games.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SteamColors.DeckSurface)
                                .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    if (state.scanningApps) "Scanning installed Android apps & emulators..." else "No apps detected yet",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Button(onClick = onRescan, colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamBlue)) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Scan Installed APKs")
                                }
                            }
                        }
                    } else {
                        LazyRow(
                            state = carouselState,
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            itemsIndexed(games.take(24), key = { _, g -> g.packageName }) { idx, game ->
                                val isFocused = idx == safeIndex
                                val isFirst = idx == 0
                                val scale by animateFloatAsState(
                                    targetValue = if (isFocused) 1.045f else 0.96f,
                                    animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
                                    label = "cardScale"
                                )
                                val cardWidth = if (isFirst) 320.dp else 146.dp

                                Box(
                                    modifier = Modifier
                                        .width(cardWidth)
                                        .height(196.dp)
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                        .clip(RoundedCornerShape(15.dp))
                                        .border(
                                            width = if (isFocused) 3.dp else 1.dp,
                                            color = if (isFocused) Color.White.copy(alpha = 0.72f + 0.28f * focusGlow) else SteamColors.BorderSubtle,
                                            shape = RoundedCornerShape(15.dp)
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
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.92f))
                                                )
                                            )
                                            .padding(10.dp)
                                    ) {
                                        Column {
                                            if (isFirst) {
                                                Text("CONTINUE PLAYING", color = SteamColors.SteamBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text(
                                                text = game.title,
                                                color = Color.White,
                                                fontSize = if (isFirst) 15.sp else 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (game.favorite) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Favorite",
                                            tint = SteamColors.WarningAmber,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                                .size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (favorites.isNotEmpty()) {
                item {
                    HomeCompactShelf(
                        title = "FAVORITES",
                        items = favorites,
                        onOpenGame = onOpenGame,
                        onLaunchGame = onLaunchGame
                    )
                }
            }

            if (emulators.isNotEmpty()) {
                item {
                    HomeCompactShelf(
                        title = "EMULATORS",
                        items = emulators,
                        onOpenGame = onOpenGame,
                        onLaunchGame = onLaunchGame
                    )
                }
            }

            if (streaming.isNotEmpty()) {
                item {
                    HomeCompactShelf(
                        title = "PC & CLOUD STREAMING",
                        items = streaming,
                        onOpenGame = onOpenGame,
                        onLaunchGame = onLaunchGame
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickPillChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SteamColors.DeckSurface)
            .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(13.dp))
        Text(label, color = SteamColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HomeCompactShelf(
    title: String,
    items: List<GameApp>,
    onOpenGame: (GameApp) -> Unit,
    onLaunchGame: (GameApp) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            color = SteamColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { "${title}_${it.packageName}" }) { app ->
                Row(
                    modifier = Modifier
                        .width(248.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SteamColors.DeckSurface)
                        .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(12.dp))
                        .clickable { onOpenGame(app) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCardArtwork(
                        app = app,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(app.platform, color = SteamColors.TextSecondary, fontSize = 11.sp)
                    }
                    IconButton(
                        onClick = { onLaunchGame(app) },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SteamColors.SteamGreen)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
