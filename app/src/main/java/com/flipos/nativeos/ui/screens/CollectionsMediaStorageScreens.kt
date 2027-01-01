package com.flipos.nativeos.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun CollectionsScreen(
    state: FlipOsUiState,
    onOpenLibraryTab: (LibraryTab) -> Unit,
    onOpenEmulatorPlatform: (String) -> Unit
) {
    val canvasBg = if (state.settings.oledPureBlack) SteamColors.OledBlack else SteamColors.DeckCanvas
    val games = state.games
    val collections = remember(games) {
        buildList {
            add(Triple("Favorites", games.filter { it.favorite }, SteamColors.WarningAmber))
            add(Triple("All Installed", games, SteamColors.SteamBlue))
            add(Triple("Emulators", games.filter { it.category == AppCategory.EMULATOR }, SteamColors.PurpleAccent))
            add(Triple("Android Games", games.filter { it.category == AppCategory.GAME }, SteamColors.SteamGreen))
            add(Triple("PC & Cloud Streaming", games.filter { it.category == AppCategory.STREAMING }, Color(0xFF38BDF8)))
            add(Triple("Desktop Shortcuts", games.filter { it.pinnedToDesktop }, SteamColors.KdeAccent))
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(canvasBg).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SteamSectionHeader("DYNAMIC COLLECTIONS", "${collections.size} COLLECTIONS")
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 185.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(collections) { (name, list, color) ->
                CollectionCollageCard(title = name, apps = list, accent = color) {
                    when (name) {
                        "Favorites" -> onOpenLibraryTab(LibraryTab.FAVORITES)
                        "Emulators" -> onOpenLibraryTab(LibraryTab.EMULATORS)
                        "PC & Cloud Streaming" -> onOpenLibraryTab(LibraryTab.STREAMING)
                        else -> onOpenLibraryTab(LibraryTab.ALL)
                    }
                }
            }
            items(state.availableEmulatorPlatforms) { plat ->
                val platApps = games.filter { it.platform == plat }
                CollectionCollageCard(title = "$plat Systems", apps = platApps, accent = SteamColors.SteamBlue) {
                    onOpenEmulatorPlatform(plat)
                }
            }
        }
    }
}

@Composable
fun MediaBootScreen(
    state: FlipOsUiState,
    onSelectBootStyle: (BootSplashStyle) -> Unit,
    onPreviewBoot: () -> Unit,
    onPickCustomImage: () -> Unit,
    onClearCustomImage: () -> Unit
) {
    val canvasBg = if (state.settings.oledPureBlack) SteamColors.OledBlack else SteamColors.DeckCanvas
    Column(
        modifier = Modifier.fillMaxSize().background(canvasBg).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("MEDIA & STARTUP MOVIES", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("Select a SteamOS boot animation or load your own PNG/JPG boot emblem", color = SteamColors.TextMuted, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SteamActionButton("Pick Custom Logo", Icons.Rounded.Image, primary = true, onClick = onPickCustomImage)
                if (state.customBootImage != null) {
                    SteamActionButton("Reset Logo", Icons.Rounded.RestartAlt, onClick = onClearCustomImage)
                }
                SteamActionButton("Preview", Icons.Rounded.PlayArrow, green = true, onClick = onPreviewBoot)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 230.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(BootSplashStyle.entries) { style ->
                val selected = state.settings.bootSplashStyle == style
                val accent = Color(style.accentHex)
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(SteamColors.DeckSurface)
                        .border(if (selected) 2.5.dp else 1.dp, if (selected) SteamColors.FocusWhite else SteamColors.BorderSubtle, RoundedCornerShape(4.dp))
                        .clickable { onSelectBootStyle(style) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.customBootImage != null && selected) {
                            Image(
                                bitmap = state.customBootImage,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).border(2.dp, accent, RoundedCornerShape(12.dp))
                            )
                        } else {
                            FlipOsLogoMark(size = 62.dp, accent = accent, animated = selected)
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(SteamColors.FocusWhite)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("ACTIVE", color = SteamColors.FocusTextDark, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(style.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(style.description, color = SteamColors.TextMuted, fontSize = 11.sp, maxLines = 2)
                    }
                }
            }
        }
    }
}

/**
 * Authentic Valve Steam Deck Color-Coded Storage Manager
 */
@Composable
fun StorageManagerScreen(
    state: FlipOsUiState,
    onRefresh: () -> Unit,
    onOpenGame: (GameApp) -> Unit,
    onOpenAndroidStorage: () -> Unit
) {
    val canvasBg = if (state.settings.oledPureBlack) SteamColors.OledBlack else SteamColors.DeckCanvas
    val vol = state.storageVolumes.firstOrNull()
    val gamesMb = state.games.filter { it.category == AppCategory.GAME }.sumOf { it.sizeMb }
    val emuMb = state.games.filter { it.category == AppCategory.EMULATOR }.sumOf { it.sizeMb }
    val appsMb = state.games.filter { it.category == AppCategory.APP || it.category == AppCategory.STREAMING }.sumOf { it.sizeMb }
    val totalGb = (vol?.totalGb ?: 128f).coerceAtLeast(1f)
    val gamesGb = gamesMb / 1024f
    val emuGb = emuMb / 1024f
    val appsGb = appsMb / 1024f
    val otherUsedGb = ((vol?.usedGb ?: 24f) - (gamesGb + emuGb + appsGb)).coerceAtLeast(0f)
    val freeGb = (vol?.freeGb ?: (totalGb - otherUsedGb)).coerceAtLeast(0f)

    val sortedBySize = remember(state.games) { state.games.sortedByDescending { it.sizeMb } }

    Column(
        modifier = Modifier.fillMaxSize().background(canvasBg).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("STORAGE MANAGER", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    text = if (vol != null) String.format(Locale.US, "%s · %.1f GB free of %.1f GB", vol.label, vol.freeGb, vol.totalGb) else "Reading device storage...",
                    color = SteamColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SteamActionButton("Refresh", Icons.Rounded.Refresh, onClick = onRefresh)
                SteamActionButton("Android Storage", Icons.Rounded.OpenInNew, primary = true, onClick = onOpenAndroidStorage)
            }
        }

        // Stacked Valve Color-Coded Storage Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(SteamColors.DeckPanel)
                .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(4.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(SteamColors.DeckSurfaceAlt)
            ) {
                val gW = (gamesGb / totalGb).coerceAtLeast(0.02f)
                val eW = (emuGb / totalGb).coerceAtLeast(0.02f)
                val aW = (appsGb / totalGb).coerceAtLeast(0.02f)
                val oW = (otherUsedGb / totalGb).coerceAtLeast(0.05f)
                val fW = (freeGb / totalGb).coerceAtLeast(0.05f)

                Box(Modifier.weight(gW).fillMaxHeight().background(SteamColors.SteamBlue))
                Box(Modifier.weight(eW).fillMaxHeight().background(SteamColors.PurpleAccent))
                Box(Modifier.weight(aW).fillMaxHeight().background(SteamColors.KdeAccent))
                Box(Modifier.weight(oW).fillMaxHeight().background(SteamColors.WarningAmber))
                Box(Modifier.weight(fW).fillMaxHeight().background(SteamColors.DeckSurface))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StorageLegendDot("Games", String.format(Locale.US, "%.2f GB", gamesGb), SteamColors.SteamBlue)
                StorageLegendDot("Emulators", String.format(Locale.US, "%.2f GB", emuGb), SteamColors.PurpleAccent)
                StorageLegendDot("Apps", String.format(Locale.US, "%.2f GB", appsGb), SteamColors.KdeAccent)
                StorageLegendDot("OS / ROMs / Other", String.format(Locale.US, "%.1f GB", otherUsedGb), SteamColors.WarningAmber)
                StorageLegendDot("Free", String.format(Locale.US, "%.1f GB", freeGb), SteamColors.TextMuted)
            }

            // Secondary microSD card volume if mounted
            state.storageVolumes.drop(1).forEach { sd ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(3.dp))
                        .background(SteamColors.DeckSurface)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SdCard, contentDescription = null, tint = SteamColors.SteamGreen, modifier = Modifier.size(18.dp))
                        Text("${sd.label} (${sd.path})", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        String.format(Locale.US, "%.1f GB free / %.1f GB", sd.freeGb, sd.totalGb),
                        color = SteamColors.SteamGreen,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Installed Titles by Disk Size
        SteamSectionHeader("INSTALLED TITLES BY SIZE", "${sortedBySize.size} APPS")
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(sortedBySize, key = { it.packageName }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(3.dp))
                        .background(SteamColors.DeckSurface)
                        .clickable { onOpenGame(app) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        GameCardArtwork(app = app, showVerifiedBadge = false, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(3.dp)))
                        Column {
                            Text(app.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${app.platform} · ${app.packageName}", color = SteamColors.TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Text("${app.sizeMb} MB", color = SteamColors.SteamBlue, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StorageLegendDot(label: String, sizeStr: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Column {
            Text(label, color = SteamColors.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(sizeStr, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
    }
}
