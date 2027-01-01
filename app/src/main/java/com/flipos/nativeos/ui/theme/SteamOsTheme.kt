package com.flipos.nativeos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object SteamColors {
    val OledBlack = Color(0xFF000000)
    val DeckBg = Color(0xFF0A0D13)
    val DeckSurface = Color(0xFF141923)
    val DeckSurfaceAlt = Color(0xFF1D2432)
    val DeckCard = Color(0xFF171D29)
    val DeckDrawer = Color(0xFF11151E)
    val SteamBlue = Color(0xFF1A9FFF)
    val SteamBlueDeep = Color(0xFF0E63C7)
    val SteamGreen = Color(0xFF59BF40)
    val SteamGreenDark = Color(0xFF43992E)
    val KdePanel = Color(0xED151A23)
    val KdeWindow = Color(0xFF1B202B)
    val KdeTitleBar = Color(0xFF232A38)
    val TextPrimary = Color(0xFFF3F6FA)
    val TextSecondary = Color(0xFFA0AEC0)
    val TextMuted = Color(0xFF6B778D)
    val BorderSubtle = Color(0x1FFFFFFF)
    val WarningAmber = Color(0xFFF5A623)
    val DangerRed = Color(0xFFE5484D)
}

private val SteamDarkScheme = darkColorScheme(
    primary = SteamColors.SteamBlue,
    onPrimary = Color.White,
    secondary = SteamColors.SteamGreen,
    onSecondary = Color.White,
    background = SteamColors.OledBlack,
    onBackground = SteamColors.TextPrimary,
    surface = SteamColors.DeckSurface,
    onSurface = SteamColors.TextPrimary,
    surfaceVariant = SteamColors.DeckSurfaceAlt,
    onSurfaceVariant = SteamColors.TextSecondary,
    error = SteamColors.DangerRed
)

private val SteamTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun SteamOsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SteamDarkScheme,
        typography = SteamTypography,
        content = content
    )
}
