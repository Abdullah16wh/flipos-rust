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
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.model.FanMode
import com.flipos.nativeos.model.GameApp
import com.flipos.nativeos.model.PerGameProfile
import com.flipos.nativeos.model.PowerMode
import com.flipos.nativeos.ui.components.GameCardArtwork
import com.flipos.nativeos.ui.components.QamToggle
import com.flipos.nativeos.ui.components.formatPlaytime
import com.flipos.nativeos.ui.theme.SteamColors

@Composable
fun GameDetailScreen(
    game: GameApp,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePinDesktop: () -> Unit,
    onUpdateProfile: (PerGameProfile) -> Unit,
    onOpenAndroidAppInfo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SteamColors.OledBlack)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            game.accentColor.copy(alpha = 0.48f),
                            SteamColors.DeckBg,
                            SteamColors.OledBlack
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                GameCardArtwork(
                    app = game,
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(game.title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = "${game.platform} · v${game.versionName.ifBlank { "1.0" }} · ${game.sizeMb} MB",
                        color = SteamColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = game.packageName,
                        color = SteamColors.TextMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = SteamColors.SteamGreen),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 30.dp, vertical = 14.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("PLAY", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }

            OutlinedButton(
                onClick = onToggleFavorite,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = if (game.favorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = null,
                    tint = if (game.favorite) SteamColors.WarningAmber else Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (game.favorite) "Favorited" else "Favorite", color = Color.White, fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = onTogglePinDesktop,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = null,
                    tint = if (game.pinnedToDesktop) SteamColors.SteamBlue else Color.White,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (game.pinnedToDesktop) "On Desktop" else "Pin to Desktop", color = Color.White, fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = onOpenAndroidAppInfo,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = SteamColors.SteamBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text("App Info", color = Color.White, fontSize = 12.sp)
            }

            Spacer(Modifier.weight(1f))

            Column(horizontalAlignment = Alignment.End) {
                Text("PLAY TIME", color = SteamColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(formatPlaytime(game.playtimeMinutes), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SteamColors.DeckSurface)
                .border(1.dp, SteamColors.BorderSubtle, RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Per-Game Performance Profile", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            QamToggle("Use Custom Profile for ${game.title}", game.profile.useCustom) { checked ->
                onUpdateProfile(game.profile.copy(useCustom = checked))
            }

            if (game.profile.useCustom) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PowerMode.entries.forEach { pm ->
                        val active = game.profile.powerMode == pm
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) SteamColors.SteamBlue else SteamColors.DeckSurfaceAlt)
                                .clickable { onUpdateProfile(game.profile.copy(powerMode = pm)) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(pm.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FanMode.entries.forEach { fm ->
                        val active = game.profile.fanMode == fm
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) SteamColors.SteamBlue else SteamColors.DeckSurfaceAlt)
                                .clickable { onUpdateProfile(game.profile.copy(fanMode = fm)) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Fan: ${fm.label}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
