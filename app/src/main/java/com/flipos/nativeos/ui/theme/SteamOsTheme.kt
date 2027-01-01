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

/**
 * Authentic Valve SteamOS 3 / Steam Deck Big Picture & KDE Plasma 6 Breeze Dark tokens.
 */
object SteamColors {
    // True Valve Big Picture slate-navy surfaces
    val OledBlack = Color(0xFF000000)
    val DeckCanvas = Color(0xFF0E141B)
    val DeckCanvasDeep = Color(0xFF090D12)
    val DeckBg = Color(0xFF131922)
    val DeckPanel = Color(0xFF171D25)
    val DeckDrawer = Color(0xFF1B2028)
    val DeckRail = Color(0xFF11151B)
    val DeckSurface = Color(0xFF23262E)
    val DeckSurfaceHover = Color(0xFF2E333E)
    val DeckSurfaceAlt = Color(0xFF3D4450)
    val DeckCard = Color(0xFF1E232B)

    // Signature Valve accents
    val SteamBlue = Color(0xFF1A9FFF)
    val SteamBlueDeep = Color(0xFF1476C2)
    val SteamGreen = Color(0xFF59BF40)
    val SteamGreenBright = Color(0xFF67C94F)
    val SteamVerified = Color(0xFF59BF40)
    val SteamPlayable = Color(0xFFF5B82E)

    // Solid white focus row (unmistakable SteamOS 3 selection style)
    val FocusWhite = Color(0xFFFFFFFF)
    val FocusTextDark = Color(0xFF0E141B)

    // KDE Plasma 6 Breeze Dark palette
    val KdePanel = Color(0xEB1B1E20)
    val KdeWindow = Color(0xFF232629)
    val KdeWindowContent = Color(0xFF1B1E20)
    val KdeTitleBar = Color(0xFF2A2E32)
    val KdeTitleBarInactive = Color(0xFF202326)
    val KdeAccent = Color(0xFF3DAEE9)

    // Typography & Hairlines
    val TextPrimary = Color(0xFFF5F7FA)
    val TextSecondary = Color(0xFFB8BCBF)
    val TextMuted = Color(0xFF8B929A)
    val BorderSubtle = Color(0x1EFFFFFF)
    val BorderStrong = Color(0x38FFFFFF)
    val WarningAmber = Color(0xFFF5A623)
    val DangerRed = Color(0xFFE5484D)
    val PurpleAccent = Color(0xFFA855F7)
}

private val SteamDarkScheme = darkColorScheme(
    primary = SteamColors.SteamBlue,
    onPrimary = Color.White,
    secondary = SteamColors.SteamGreen,
    onSecondary = Color.White,
    background = SteamColors.DeckCanvas,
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
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp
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
