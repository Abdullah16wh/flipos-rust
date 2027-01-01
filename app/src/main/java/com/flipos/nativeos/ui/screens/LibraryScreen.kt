package com.flipos.nativeos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.GameApp
import com.flipos.nativeos.model.LibraryTab
import com.flipos.nativeos.state.FlipOsUiState
import com.flipos.nativeos.ui.components.GameCardArtwork
import com.flipos.nativeos.ui.components.SteamActionButton
import com.flipos.nativeos.ui.theme.SteamColors
import java.util.Locale

@Composable
fun LibraryScreen(
    state: FlipOsUiState,
    onTabChange: (LibraryTab) -> Unit,
    onPlatformFilterChange: (String) -> Unit,
    onGridColsMeasured: (Int) -> Unit,
    onCycleSort: () -> Unit,
    onRescan: () -> Unit,
    onFocusIndex: (Int) -> Unit,
    onOpenGame: (GameApp) -> Unit,
    onLaunchGame: (GameApp) -> Unit
) {
    val canvasBg = if (state.settings.oledPureBlack) SteamColors.OledBlack else SteamColors.DeckCanvas
    val list = state.filteredLibraryGames
    val gridState = rememberLazyGridState()
    val safeFocus = state.focusedLibraryIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))

    LaunchedEffect(safeFocus, list.size) {
        if (list.isNotEmpty()) {
            gridState.animateScrollToItem(safeFocus)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        // Authentic SteamOS 3 Flat Underlined LB/RB Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SteamColors.DeckPanel)
                .border(0.5.dp, SteamColors.BorderSubtle)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                BumperKey("LB")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(LibraryTab.entries) { tab ->
                        val active = state.libraryTab == tab
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .clickable { onTabChange(tab) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = tab.label.uppercase(Locale.US),
                                color = if (active) Color.White else SteamColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(2.5.dp)
                                    .background(if (active) SteamColors.SteamBlue else Color.Transparent)
                            )
                        }
                    }
                }
                BumperKey("RB")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SteamActionButton(state.librarySort.label, Icons.Rounded.Sort, onClick = onCycleSort)
                SteamActionButton("Rescan", Icons.Rounded.Refresh, primary = true, onClick = onRescan)
            }
        }

        if (state.libraryTab == LibraryTab.EMULATORS && state.availableEmulatorPlatforms.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SteamColors.DeckBg)
                    .padding(horizontal = 18.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    PlatformFilterPill("ALL", state.libraryPlatformFilter == "ALL") { onPlatformFilterChange("ALL") }
                }
                items(state.availableEmulatorPlatforms) { plat ->
                    PlatformFilterPill(plat, state.libraryPlatformFilter == plat) { onPlatformFilterChange(plat) }
                }
            }
        }

        if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (state.scanningApps) "Scanning installed APKs..." else "No titles match this filter.",
                    color = SteamColors.TextMuted,
                    fontSize = 14.sp
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val cols = ((maxWidth.value - 36f) / 158f).toInt().coerceIn(2, 7)
                LaunchedEffect(cols) { onGridColsMeasured(cols) }

                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(cols),
                    contentPadding = PaddingValues(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(list, key = { _, g -> g.packageName }) { idx, game ->
                        val focused = idx == safeFocus
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp)
                                    .border(
                                        width = if (focused) 2.5.dp else 0.dp,
                                        color = if (focused) SteamColors.FocusWhite else Color.Transparent,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(if (focused) 3.dp else 0.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .border(
                                        width = if (focused) 0.dp else 1.dp,
                                        color = SteamColors.BorderSubtle,
                                        shape = RoundedCornerShape(3.dp)
                                    )
                                    .clickable {
                                        onFocusIndex(idx)
                                        onOpenGame(game)
                                    }
                            ) {
                                GameCardArtwork(app = game, modifier = Modifier.fillMaxSize())
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(7.dp)
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(SteamColors.SteamGreen)
                                        .clickable { onLaunchGame(game) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                if (game.favorite) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SteamColors.WarningAmber,
                                        modifier = Modifier.align(Alignment.BottomStart).padding(7.dp).size(15.dp)
                                    )
                                }
                            }
                            Text(
                                text = game.title,
                                color = if (focused) Color.White else SteamColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${game.platform} · ${game.sizeMb} MB",
                                color = SteamColors.TextMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformFilterPill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(if (active) SteamColors.FocusWhite else SteamColors.DeckSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = if (active) SteamColors.FocusTextDark else SteamColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BumperKey(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(SteamColors.DeckSurfaceAlt)
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(text, color = Color.White, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
    }
}
