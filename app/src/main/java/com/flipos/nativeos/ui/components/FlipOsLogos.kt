package com.flipos.nativeos.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipos.nativeos.ui.theme.SteamColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom vector FlipOS x SteamOS-inspired animated emblem:
 * Dual glowing orbital ring + hinged Flip clamshell chevron + power core dot.
 */
@Composable
fun FlipOsLogoMark(
    size: Dp = 32.dp,
    accent: Color = SteamColors.SteamBlue,
    animated: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "flipLogo")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing)
        ),
        label = "logoOrbit"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoGlow"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.44f
        val strokeW = (r * 0.16f).coerceAtLeast(1.8f)

        // Subtle OLED radial backlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.32f * if (animated) glowAlpha else 0.7f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.15f
            ),
            radius = r * 1.15f,
            center = Offset(cx, cy)
        )

        // Dark circular deck plate
        drawCircle(
            color = Color(0xFF0A0F18),
            radius = r,
            center = Offset(cx, cy)
        )

        // Outer static subtle ring
        drawCircle(
            color = accent.copy(alpha = 0.32f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = strokeW)
        )

        // Animated Steam Deck style luminous crescent arc
        rotate(degrees = if (animated) sweepAngle else -35f, pivot = Offset(cx, cy)) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color.Transparent, accent.copy(alpha = 0.4f), Color.White, accent)
                ),
                startAngle = -55f,
                sweepAngle = 215f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        // Stylized "F" FlipOS hinged monogram inside
        val fPath = Path().apply {
            moveTo(cx - r * 0.36f, cy + r * 0.40f)
            lineTo(cx - r * 0.36f, cy - r * 0.40f)
            lineTo(cx + r * 0.38f, cy - r * 0.40f)
        }
        drawPath(
            path = fPath,
            color = Color.White,
            style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Round)
        )
        drawLine(
            color = accent,
            start = Offset(cx - r * 0.34f, cy),
            end = Offset(cx + r * 0.22f, cy),
            strokeWidth = strokeW * 1.1f,
            cap = StrokeCap.Round
        )

        // Iconic Deck/Flip bottom-right energy node
        drawCircle(
            color = accent,
            radius = r * 0.16f,
            center = Offset(cx + r * 0.26f, cy + r * 0.28f)
        )
        drawCircle(
            color = Color.White,
            radius = r * 0.065f,
            center = Offset(cx + r * 0.26f, cy + r * 0.28f)
        )
    }
}

/**
 * KDE Plasma + FlipOS Desktop geometric start emblem
 */
@Composable
fun DesktopPlasmaLogo(
    size: Dp = 22.dp,
    accent: Color = SteamColors.SteamBlue,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // 3 plasma dots + geometric chevron (authentic KDE Plasma vibe)
        drawCircle(color = accent, radius = w * 0.10f, center = Offset(w * 0.26f, h * 0.24f))
        drawCircle(color = Color(0xFF38BDF8), radius = w * 0.12f, center = Offset(w * 0.18f, h * 0.54f))
        drawCircle(color = Color.White.copy(alpha = 0.9f), radius = w * 0.14f, center = Offset(w * 0.32f, h * 0.80f))

        val chevron = Path().apply {
            moveTo(w * 0.52f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.50f)
            lineTo(w * 0.52f, h * 0.82f)
        }
        drawPath(
            path = chevron,
            color = Color.White,
            style = Stroke(width = w * 0.14f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Live Rust Telemetry Sparkline Chart (CPU % or Temperature history)
 */
@Composable
fun TelemetrySparklineChart(
    values: List<Float>,
    maxValue: Float,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Subtle horizontal grid lines
        for (i in 1..2) {
            val gy = h * (i / 3f)
            drawLine(
                color = Color.White.copy(alpha = 0.07f),
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1f
            )
        }

        if (values.size < 2) return@Canvas
        val stepX = w / (values.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path()

        values.forEachIndexed { index, raw ->
            val x = index * stepX
            val norm = (raw / maxValue.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val y = h - (norm * (h - 6f)) - 3f
            if (index == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(lineColor.copy(alpha = 0.34f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.4f, cap = StrokeCap.Round)
        )

        // Glowing tip dot
        val lastNorm = (values.last() / maxValue.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val lastY = h - (lastNorm * (h - 6f)) - 3f
        drawCircle(color = lineColor.copy(alpha = 0.35f), radius = 7f, center = Offset(w - 2f, lastY))
        drawCircle(color = Color.White, radius = 3.2f, center = Offset(w - 2f, lastY))
    }
}

/**
 * Animated OLED Circular Battery Ring Gauge
 */
@Composable
fun CircularBatteryGauge(
    level: Int,
    charging: Boolean,
    size: Dp = 110.dp,
    modifier: Modifier = Modifier
) {
    val ringColor = when {
        charging -> SteamColors.SteamGreen
        level <= 20 -> SteamColors.DangerRed
        level <= 40 -> SteamColors.WarningAmber
        else -> SteamColors.SteamBlue
    }
    val animLevel by animateFloatAsState(
        targetValue = (level.coerceIn(0, 100) / 100f),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "batLevel"
    )
    val infinite = rememberInfiniteTransition(label = "batCharge")
    val chargePulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "chargePulse"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = this.size.minDimension * 0.095f
            val pad = strokeW / 2f + 4f
            val arcSize = Size(this.size.width - pad * 2f, this.size.height - pad * 2f)

            drawArc(
                color = Color.White.copy(alpha = 0.10f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor.copy(alpha = if (charging) chargePulse else 1f),
                startAngle = -90f,
                sweepAngle = 360f * animLevel,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$level%",
                color = Color.White,
                fontSize = 22.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (charging) "CHARGING" else "BATTERY",
                color = ringColor,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Animated Joystick RGB Halo Preview
 */
@Composable
fun StickRgbRingPreview(
    effect: String,
    hexColor: String,
    brightness: Int,
    off: Boolean,
    size: Dp = 56.dp
) {
    val parsedColor = try {
        Color(android.graphics.Color.parseColor(hexColor))
    } catch (_: Exception) {
        SteamColors.SteamBlue
    }
    val infinite = rememberInfiniteTransition(label = "rgbPreview")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "rgbPhase"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "rgbBreathe"
    )

    Canvas(modifier = Modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = minOf(cx, cy) * 0.80f
        val br = (brightness.coerceIn(0, 100) / 100f)

        drawCircle(color = Color(0xFF0A0D14), radius = r, center = Offset(cx, cy))

        if (!off && !effect.equals("Off", ignoreCase = true)) {
            val alpha = when (effect) {
                "Breathing" -> breathe * br
                "Pulse" -> (if (phase < 0.25f) 1f else 0.35f) * br
                else -> br
            }
            if (effect == "Rainbow") {
                rotate(phase * 360f, Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                Color(0xFF1A9FFF).copy(alpha = alpha),
                                Color(0xFFA855F7).copy(alpha = alpha),
                                Color(0xFFEF4444).copy(alpha = alpha),
                                Color(0xFFF59E0B).copy(alpha = alpha),
                                Color(0xFF59BF40).copy(alpha = alpha),
                                Color(0xFF1A9FFF).copy(alpha = alpha)
                            )
                        ),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 5.dp.toPx())
                    )
                }
            } else {
                drawCircle(
                    color = parsedColor.copy(alpha = alpha),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 5.dp.toPx())
                )
            }
        } else {
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        // Hall-effect thumbstick cap inside
        drawCircle(color = Color(0xFF1B2230), radius = r * 0.62f, center = Offset(cx, cy))
        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = r * 0.62f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f)
        )
    }
}
