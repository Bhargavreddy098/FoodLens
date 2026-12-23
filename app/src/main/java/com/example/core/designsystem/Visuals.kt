package com.example.core.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Refined monospace eyebrow style for telemetry, dates, and section labels. */
val MonoEyebrowStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.SemiBold,
    fontSize = 10.5.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.85.sp
)

/** Crisp monospace style for numeric scores, timestamps, and macro values. */
val MonoTelemetryStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 15.sp,
    fontFeatureSettings = "tnum"
)

/**
 * Crisp geometric FoodLens brand emblem: rounded viewfinder brackets framing a botanical leaf.
 */
@Composable
fun FoodLensBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val semantic = LocalFoodLensColors.current
    val bracketColor = if (semantic.isDark) MintPrimaryDark else ForestPrimary
    val leafColor = if (semantic.isDark) MintAccent else EmeraldSecondary
    val bgColor = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainer else Color(0xFFECFDF5)
    val borderColor = if (semantic.isDark) MintAccent.copy(alpha = 0.28f) else MintAccent.copy(alpha = 0.45f)

    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.29f),
        color = bgColor,
        border = BorderStroke(0.75.dp, borderColor)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.18f)
        ) {
            val w = this.size.width
            val h = this.size.height
            val sw = w * 0.115f
            val corner = w * 0.28f
            val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

            drawPath(Path().apply { moveTo(0f, corner); lineTo(0f, sw * 0.5f); quadraticTo(0f, 0f, sw * 0.5f, 0f); lineTo(corner, 0f) }, bracketColor, style = stroke)
            drawPath(Path().apply { moveTo(w - corner, 0f); lineTo(w - sw * 0.5f, 0f); quadraticTo(w, 0f, w, sw * 0.5f); lineTo(w, corner) }, bracketColor, style = stroke)
            drawPath(Path().apply { moveTo(0f, h - corner); lineTo(0f, h - sw * 0.5f); quadraticTo(0f, h, sw * 0.5f, h); lineTo(corner, h) }, bracketColor, style = stroke)
            drawPath(Path().apply { moveTo(w - corner, h); lineTo(w - sw * 0.5f, h); quadraticTo(w, h, w, h - sw * 0.5f); lineTo(w, h - corner) }, bracketColor, style = stroke)

            val leaf = Path().apply {
                moveTo(w * 0.27f, h * 0.72f)
                cubicTo(w * 0.24f, h * 0.36f, w * 0.50f, h * 0.22f, w * 0.74f, h * 0.26f)
                cubicTo(w * 0.76f, h * 0.56f, w * 0.58f, h * 0.76f, w * 0.27f, h * 0.72f)
                close()
            }
            drawPath(leaf, leafColor)
            drawLine(
                color = bgColor.copy(alpha = 0.78f),
                start = Offset(w * 0.30f, h * 0.69f),
                end = Offset(w * 0.61f, h * 0.39f),
                strokeWidth = sw * 0.55f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Dual-tone rounded squircle icon container with subtle tinted hairline border.
 */
@Composable
fun TonalIconBadge(
    icon: ImageVector,
    tint: Color,
    lightContainer: Color,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 10.dp,
    darkTintOverride: Color? = null
) {
    val semantic = LocalFoodLensColors.current
    val resolvedTint = if (semantic.isDark) (darkTintOverride ?: tint.copy(alpha = 0.95f)) else tint
    val resolvedBg = if (semantic.isDark) resolvedTint.copy(alpha = 0.16f) else lightContainer
    val borderColor = resolvedTint.copy(alpha = if (semantic.isDark) 0.28f else 0.16f)

    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = resolvedBg,
        border = BorderStroke(0.6.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = resolvedTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Gentle breathing icon badge for AI, Coach, and active highlight headers.
 */
@Composable
fun BreathingIconBadge(
    icon: ImageVector,
    tint: Color,
    lightContainer: Color,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp
) {
    val reducedMotion = rememberReducedMotion()
    val transition = rememberInfiniteTransition(label = "breathingBadge")
    val pulse by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgeScale"
    )
    TonalIconBadge(
        icon = icon,
        tint = tint,
        lightContainer = lightContainer,
        size = size,
        iconSize = size * 0.52f,
        cornerRadius = 11.dp,
        modifier = modifier.graphicsLayer {
            val s = if (reducedMotion) 1f else pulse
            scaleX = s
            scaleY = s
        }
    )
}

/**
 * Animated counting display numeral with tight editorial tracking and tabular digits.
 */
@Composable
fun AnimatedScoreNumeral(
    targetScore: Int?,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 34.sp
) {
    val reducedMotion = rememberReducedMotion()
    var started by remember(targetScore) { mutableStateOf(reducedMotion) }
    LaunchedEffect(targetScore, reducedMotion) { started = true }
    val count by animateIntAsState(
        targetValue = if (targetScore != null && started) targetScore.coerceIn(0, 100) else 0,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 720, easing = FoodLensMotion.StandardOutEasing),
        label = "headlineScoreCount"
    )
    Text(
        text = if (targetScore != null) "$count" else "—",
        style = MaterialTheme.typography.displaySmall.copy(
            fontSize = fontSize,
            lineHeight = fontSize * 1.06f,
            letterSpacing = (-1.1).sp,
            fontWeight = FontWeight.ExtraBold
        ).tabular(),
        color = color,
        modifier = modifier
    )
}

/**
 * Subtle ambient corner glow motif for forest/dark editorial hero cards.
 */
@Composable
fun DecorativeCornerGlow(
    color: Color = MintAccent,
    alpha: Float = 0.14f,
    centerXFraction: Float = 0.94f,
    centerYFraction: Float = 0.10f,
    radiusFraction: Float = 0.62f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = size.minDimension * radiusFraction,
            center = Offset(size.width * centerXFraction, size.height * centerYFraction)
        )
    }
}

/**
 * Bespoke interactive Canvas illustration for empty/starter scanner states.
 */
@Composable
fun InteractiveScannerIllustration(
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 164.dp
) {
    val semantic = LocalFoodLensColors.current
    val reducedMotion = rememberReducedMotion()
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    var pulseKey by remember { mutableIntStateOf(0) }
    var pulsing by remember(pulseKey) { mutableStateOf(false) }

    LaunchedEffect(pulseKey) {
        if (pulseKey > 0 && !reducedMotion) {
            pulsing = true
            delay(280L)
            pulsing = false
        }
    }

    val burstScale by animateFloatAsState(
        targetValue = if (pulsing) 1.07f else 1f,
        animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.bouncyPopSpring(),
        label = "illuBurst"
    )
    val infinite = rememberInfiniteTransition(label = "scannerBeam")
    val beamProgress by infinite.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beamY"
    )
    val floatOffset by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cardFloat"
    )

    val auraOuter = if (semantic.isDark) MintAccent.copy(alpha = 0.08f) else MintSoft.copy(alpha = 0.55f)
    val auraInner = if (semantic.isDark) MintAccent.copy(alpha = 0.13f) else MintSoft.copy(alpha = 0.90f)
    val cardColor = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White
    val cardBorder = if (semantic.isDark) MintAccent.copy(alpha = 0.25f) else Color(0xFFD5D1C7)
    val bracketColor = if (semantic.isDark) MintPrimaryDark else ForestPrimary
    val barColor = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHighest else Color(0xFFEAE7E1)
    val accentBarColor = if (semantic.isDark) MintAccent else EmeraldSecondary

    Box(
        modifier = modifier
            .size(sizeDp)
            .graphicsLayer { scaleX = burstScale; scaleY = burstScale }
            .pressScale(interaction, pressedScale = 0.94f)
            .clickable(interactionSource = interaction, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                pulseKey++
                onTap()
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rOuter = size.minDimension * 0.46f
            val rInner = size.minDimension * 0.35f

            drawCircle(color = auraOuter, radius = rOuter, center = Offset(cx, cy))
            drawCircle(color = auraInner, radius = rInner, center = Offset(cx, cy))

            val dotAlpha = if (semantic.isDark) 0.55f else 0.78f
            drawCircle(color = IconEmerald.copy(alpha = dotAlpha), radius = 3.8.dp.toPx(), center = Offset(cx - rOuter * 0.74f, cy - rOuter * 0.42f))
            drawCircle(color = IconAmber.copy(alpha = dotAlpha), radius = 3.dp.toPx(), center = Offset(cx + rOuter * 0.72f, cy - rOuter * 0.30f))
            drawCircle(color = IconPurple.copy(alpha = dotAlpha * 0.8f), radius = 2.6.dp.toPx(), center = Offset(cx + rOuter * 0.62f, cy + rOuter * 0.56f))
            drawCircle(color = MintAccent.copy(alpha = dotAlpha), radius = 3.dp.toPx(), center = Offset(cx - rOuter * 0.66f, cy + rOuter * 0.48f))

            val fy = if (reducedMotion) 0f else floatOffset.dp.toPx()
            val cw = size.width * 0.44f
            val ch = size.height * 0.50f
            val left = cx - cw / 2f
            val top = cy - ch / 2f + fy

            drawRoundRect(
                color = Color.Black.copy(alpha = if (semantic.isDark) 0.32f else 0.08f),
                topLeft = Offset(left + 2.dp.toPx(), top + 6.dp.toPx()),
                size = Size(cw, ch),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
            drawRoundRect(color = cardColor, topLeft = Offset(left, top), size = Size(cw, ch), cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()))
            drawRoundRect(color = cardBorder, topLeft = Offset(left, top), size = Size(cw, ch), cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()), style = Stroke(width = 1.dp.toPx()))

            drawRoundRect(color = accentBarColor.copy(alpha = 0.20f), topLeft = Offset(left + 8.dp.toPx(), top + 9.dp.toPx()), size = Size(cw - 16.dp.toPx(), 17.dp.toPx()), cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()))
            drawCircle(color = accentBarColor, radius = 3.8.dp.toPx(), center = Offset(left + 16.dp.toPx(), top + 17.5.dp.toPx()))
            drawRoundRect(color = accentBarColor.copy(alpha = 0.65f), topLeft = Offset(left + 24.dp.toPx(), top + 15.dp.toPx()), size = Size(cw * 0.38f, 4.8.dp.toPx()), cornerRadius = CornerRadius(2.4.dp.toPx(), 2.4.dp.toPx()))

            listOf(0.76f, 0.56f, 0.66f).forEachIndexed { i, frac ->
                val by = top + 34.dp.toPx() + i * 8.5.dp.toPx()
                drawRoundRect(color = barColor, topLeft = Offset(left + 9.dp.toPx(), by), size = Size((cw - 18.dp.toPx()) * frac, 4.2.dp.toPx()), cornerRadius = CornerRadius(2.1.dp.toPx(), 2.1.dp.toPx()))
            }

            val bcTop = top + ch - 18.dp.toPx()
            val barCount = 9
            val step = (cw - 18.dp.toPx()) / barCount
            for (i in 0 until barCount) {
                val bw = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx()
                drawRect(color = bracketColor.copy(alpha = 0.65f), topLeft = Offset(left + 9.dp.toPx() + i * step, bcTop), size = Size(bw, 9.5.dp.toPx()))
            }

            val pad = 10.dp.toPx()
            val bl = left - pad; val bt = top - pad; val br = left + cw + pad; val bb = top + ch + pad
            val arm = 13.dp.toPx()
            val bStroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(Path().apply { moveTo(bl, bt + arm); lineTo(bl, bt); lineTo(bl + arm, bt) }, bracketColor, style = bStroke)
            drawPath(Path().apply { moveTo(br - arm, bt); lineTo(br, bt); lineTo(br, bt + arm) }, bracketColor, style = bStroke)
            drawPath(Path().apply { moveTo(bl, bb - arm); lineTo(bl, bb); lineTo(bl + arm, bb) }, bracketColor, style = bStroke)
            drawPath(Path().apply { moveTo(br - arm, bb); lineTo(br, bb); lineTo(br, bb - arm) }, bracketColor, style = bStroke)

            val beamY = bt + (bb - bt) * (if (reducedMotion) 0.5f else beamProgress)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, MintAccent.copy(alpha = 0.28f), Color.Transparent),
                    startY = beamY - 9.dp.toPx(),
                    endY = beamY + 9.dp.toPx()
                ),
                topLeft = Offset(bl + 3.dp.toPx(), beamY - 9.dp.toPx()),
                size = Size((br - bl) - 6.dp.toPx(), 18.dp.toPx())
            )
            drawLine(color = MintAccent, start = Offset(bl + 3.dp.toPx(), beamY), end = Offset(br - 3.dp.toPx(), beamY), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

/**
 * Animated side-by-side comparison illustration for empty Comparison states.
 */
@Composable
fun EmptyCompareIllustration(modifier: Modifier = Modifier, sizeDp: Dp = 152.dp) {
    val semantic = LocalFoodLensColors.current
    val reducedMotion = rememberReducedMotion()
    val inf = rememberInfiniteTransition(label = "cmpFloat")
    val dy by inf.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cmpDy"
    )
    val aura = if (semantic.isDark) MintAccent.copy(alpha = 0.10f) else MintSoft.copy(alpha = 0.65f)
    val cardBg = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White
    val border = if (semantic.isDark) MintAccent.copy(alpha = 0.25f) else Color(0xFFD5D1C7)
    val barBg = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHighest else Color(0xFFEAE7E1)

    Canvas(modifier = modifier.size(sizeDp)) {
        val cx = size.width / 2f; val cy = size.height / 2f
        val floatPx = if (reducedMotion) 0f else dy.dp.toPx()
        drawCircle(aura, radius = size.minDimension * 0.44f, center = Offset(cx, cy))

        val cw = size.width * 0.32f; val ch = size.height * 0.46f
        val lX = cx - cw - 6.dp.toPx(); val lY = cy - ch / 2f + floatPx
        val rX = cx + 6.dp.toPx(); val rY = cy - ch / 2f - floatPx

        // Left card (Grade A winner hint)
        drawRoundRect(cardBg, Offset(lX, lY), Size(cw, ch), CornerRadius(11.dp.toPx()))
        drawRoundRect(EmeraldSecondary.copy(alpha = 0.65f), Offset(lX, lY), Size(cw, ch), CornerRadius(11.dp.toPx()), style = Stroke(1.4.dp.toPx()))
        drawRoundRect(NutriScoreA, Offset(lX + 7.dp.toPx(), lY + 8.dp.toPx()), Size(16.dp.toPx(), 10.dp.toPx()), CornerRadius(4.dp.toPx()))
        drawRoundRect(EmeraldSecondary.copy(alpha = 0.45f), Offset(lX + 7.dp.toPx(), lY + 26.dp.toPx()), Size(cw - 14.dp.toPx(), 5.dp.toPx()), CornerRadius(2.5.dp.toPx()))
        drawRoundRect(barBg, Offset(lX + 7.dp.toPx(), lY + 36.dp.toPx()), Size((cw - 14.dp.toPx()) * 0.72f, 5.dp.toPx()), CornerRadius(2.5.dp.toPx()))
        drawRoundRect(barBg, Offset(lX + 7.dp.toPx(), lY + 46.dp.toPx()), Size((cw - 14.dp.toPx()) * 0.85f, 5.dp.toPx()), CornerRadius(2.5.dp.toPx()))

        // Right card
        drawRoundRect(cardBg, Offset(rX, rY), Size(cw, ch), CornerRadius(11.dp.toPx()))
        drawRoundRect(border, Offset(rX, rY), Size(cw, ch), CornerRadius(11.dp.toPx()), style = Stroke(1.dp.toPx()))
        drawRoundRect(NutriScoreC, Offset(rX + 7.dp.toPx(), rY + 8.dp.toPx()), Size(16.dp.toPx(), 10.dp.toPx()), CornerRadius(4.dp.toPx()))
        drawRoundRect(IconAmber.copy(alpha = 0.42f), Offset(rX + 7.dp.toPx(), rY + 26.dp.toPx()), Size((cw - 14.dp.toPx()) * 0.70f, 5.dp.toPx()), CornerRadius(2.5.dp.toPx()))
        drawRoundRect(barBg, Offset(rX + 7.dp.toPx(), rY + 36.dp.toPx()), Size((cw - 14.dp.toPx()) * 0.88f, 5.dp.toPx()), CornerRadius(2.5.dp.toPx()))
        drawRoundRect(barBg, Offset(rX + 7.dp.toPx(), rY + 46.dp.toPx()), Size((cw - 14.dp.toPx()) * 0.56f, 5.dp.toPx()), CornerRadius(2.5.dp.toPx()))

        // Center balance badge
        drawCircle(if (semantic.isDark) MintAccent else ForestPrimary, radius = 12.dp.toPx(), center = Offset(cx, cy))
        val dotC = if (semantic.isDark) ForestDeep else Color.White
        drawLine(dotC, Offset(cx - 5.dp.toPx(), cy - 2.dp.toPx()), Offset(cx + 5.dp.toPx(), cy - 2.dp.toPx()), 1.8.dp.toPx(), StrokeCap.Round)
        drawLine(dotC, Offset(cx - 5.dp.toPx(), cy + 2.dp.toPx()), Offset(cx + 5.dp.toPx(), cy + 2.dp.toPx()), 1.8.dp.toPx(), StrokeCap.Round)
    }
}

/**
 * Animated warm-rose saved-foods illustration for empty Favorites state.
 */
@Composable
fun EmptyFavoritesIllustration(modifier: Modifier = Modifier, sizeDp: Dp = 148.dp) {
    val semantic = LocalFoodLensColors.current
    val reducedMotion = rememberReducedMotion()
    val inf = rememberInfiniteTransition(label = "favPulse")
    val scale by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heartScale"
    )
    val aura = if (semantic.isDark) IconRose.copy(alpha = 0.14f) else TagRoseBg.copy(alpha = 0.85f)
    val cardBg = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White
    val border = if (semantic.isDark) IconRose.copy(alpha = 0.28f) else IconRose.copy(alpha = 0.22f)

    Canvas(modifier = modifier.size(sizeDp)) {
        val cx = size.width / 2f; val cy = size.height / 2f
        drawCircle(aura.copy(alpha = aura.alpha * 0.6f), radius = size.minDimension * 0.45f, center = Offset(cx, cy))
        drawCircle(aura, radius = size.minDimension * 0.34f, center = Offset(cx, cy))

        val cw = size.width * 0.46f; val ch = size.height * 0.50f
        drawRoundRect(cardBg, Offset(cx - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(14.dp.toPx()))
        drawRoundRect(border, Offset(cx - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(14.dp.toPx()), style = Stroke(1.dp.toPx()))

        // Decorative mini heart
        val hs = (if (reducedMotion) 1f else scale) * 16.dp.toPx()
        val hy = cy - 4.dp.toPx()
        val heart = Path().apply {
            moveTo(cx, hy + hs * 0.72f)
            cubicTo(cx - hs * 1.15f, hy + hs * 0.05f, cx - hs * 0.95f, hy - hs * 0.85f, cx, hy - hs * 0.22f)
            cubicTo(cx + hs * 0.95f, hy - hs * 0.85f, cx + hs * 1.15f, hy + hs * 0.05f, cx, hy + hs * 0.72f)
            close()
        }
        drawPath(heart, IconRose)
        drawRoundRect(IconRose.copy(alpha = 0.22f), Offset(cx - cw * 0.28f, cy + ch * 0.24f), Size(cw * 0.56f, 5.dp.toPx()), CornerRadius(2.5.dp.toPx()))
        drawCircle(IconAmber.copy(alpha = 0.7f), radius = 3.2.dp.toPx(), center = Offset(cx + size.width * 0.30f, cy - size.height * 0.25f))
        drawCircle(MintAccent.copy(alpha = 0.7f), radius = 2.8.dp.toPx(), center = Offset(cx - size.width * 0.31f, cy + size.height * 0.20f))
    }
}

/**
 * Animated magnifying-lens illustration for empty search / no-match states.
 */
@Composable
fun EmptySearchIllustration(modifier: Modifier = Modifier, sizeDp: Dp = 132.dp) {
    val semantic = LocalFoodLensColors.current
    val reducedMotion = rememberReducedMotion()
    val inf = rememberInfiniteTransition(label = "lensSwing")
    val dx by inf.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lensDx"
    )
    val aura = if (semantic.isDark) IconSky.copy(alpha = 0.14f) else TagCyanBg.copy(alpha = 0.80f)
    val cardBg = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White
    val barBg = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHighest else Color(0xFFEAE7E1)
    val lensColor = if (semantic.isDark) MintAccent else ForestPrimary

    Canvas(modifier = modifier.size(sizeDp)) {
        val cx = size.width / 2f; val cy = size.height / 2f
        drawCircle(aura, radius = size.minDimension * 0.44f, center = Offset(cx, cy))
        val cw = size.width * 0.52f; val ch = size.height * 0.42f
        drawRoundRect(cardBg, Offset(cx - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(12.dp.toPx()))
        listOf(-0.22f, 0f, 0.22f).forEachIndexed { i, off ->
            val w = if (i == 1) 0.52f else 0.72f
            drawRoundRect(barBg, Offset(cx - cw * 0.36f, cy + ch * off - 3.dp.toPx()), Size(cw * w, 5.5.dp.toPx()), CornerRadius(2.75.dp.toPx()))
        }
        val lx = cx + 8.dp.toPx() + (if (reducedMotion) 0f else dx.dp.toPx())
        val ly = cy - 4.dp.toPx()
        val r = 16.dp.toPx()
        drawCircle(cardBg.copy(alpha = 0.82f), radius = r, center = Offset(lx, ly))
        drawCircle(lensColor, radius = r, center = Offset(lx, ly), style = Stroke(2.8.dp.toPx()))
        drawLine(lensColor, Offset(lx + r * 0.72f, ly + r * 0.72f), Offset(lx + r * 1.42f, ly + r * 1.42f), 3.4.dp.toPx(), StrokeCap.Round)
    }
}

/**
 * Animated healthier-swap illustration for AlternativesScreen empty state.
 */
@Composable
fun BetterSwapIllustration(modifier: Modifier = Modifier, sizeDp: Dp = 140.dp) {
    val semantic = LocalFoodLensColors.current
    val reducedMotion = rememberReducedMotion()
    val inf = rememberInfiniteTransition(label = "swapFloat")
    val shift by inf.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "swapShift"
    )
    val aura = if (semantic.isDark) MintAccent.copy(alpha = 0.12f) else TagGreenBg.copy(alpha = 0.85f)
    val cardBg = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White

    Canvas(modifier = modifier.size(sizeDp)) {
        val dx = if (reducedMotion) 0f else shift.dp.toPx()
        val cx = size.width / 2f; val cy = size.height / 2f
        drawCircle(aura, radius = size.minDimension * 0.44f, center = Offset(cx, cy))
        val cw = 40.dp.toPx(); val ch = 48.dp.toPx()
        drawRoundRect(cardBg, Offset(cx - cw - 8.dp.toPx() + dx, cy - ch / 2f + 6.dp.toPx()), Size(cw, ch), CornerRadius(10.dp.toPx()))
        drawRoundRect(NutriScoreC.copy(alpha = 0.75f), Offset(cx - cw - 2.dp.toPx() + dx, cy - ch / 2f + 13.dp.toPx()), Size(16.dp.toPx(), 10.dp.toPx()), CornerRadius(4.dp.toPx()))
        drawRoundRect(cardBg, Offset(cx + 8.dp.toPx() - dx, cy - ch / 2f - 6.dp.toPx()), Size(cw, ch), CornerRadius(10.dp.toPx()))
        drawRoundRect(EmeraldSecondary, Offset(cx + 8.dp.toPx() - dx, cy - ch / 2f - 6.dp.toPx()), Size(cw, ch), CornerRadius(10.dp.toPx()), style = Stroke(1.5.dp.toPx()))
        drawRoundRect(NutriScoreA, Offset(cx + 14.dp.toPx() - dx, cy - ch / 2f + 1.dp.toPx()), Size(16.dp.toPx(), 10.dp.toPx()), CornerRadius(4.dp.toPx()))
        drawCircle(if (semantic.isDark) MintAccent else ForestPrimary, radius = 11.dp.toPx(), center = Offset(cx, cy))
        val c = if (semantic.isDark) ForestDeep else Color.White
        drawLine(c, Offset(cx - 4.5.dp.toPx(), cy), Offset(cx + 4.dp.toPx(), cy), 2.dp.toPx(), StrokeCap.Round)
        drawLine(c, Offset(cx + 0.5.dp.toPx(), cy - 3.5.dp.toPx()), Offset(cx + 4.5.dp.toPx(), cy), 2.dp.toPx(), StrokeCap.Round)
        drawLine(c, Offset(cx + 0.5.dp.toPx(), cy + 3.5.dp.toPx()), Offset(cx + 4.5.dp.toPx(), cy), 2.dp.toPx(), StrokeCap.Round)
    }
}

/**
 * Animated privacy shield crest illustration for Preferences & About Privacy.
 */
@Composable
fun PrivacyShieldIllustration(modifier: Modifier = Modifier, sizeDp: Dp = 64.dp) {
    val semantic = LocalFoodLensColors.current
    val aura = if (semantic.isDark) MintAccent.copy(alpha = 0.16f) else MintSoft
    val shieldColor = if (semantic.isDark) MintAccent else ForestPrimary
    val checkColor = if (semantic.isDark) ForestDeep else Color.White

    Canvas(modifier = modifier.size(sizeDp)) {
        val cx = size.width / 2f; val cy = size.height / 2f
        drawCircle(aura, radius = size.minDimension * 0.48f, center = Offset(cx, cy))
        val sw = size.width * 0.52f; val sh = size.height * 0.58f
        val top = cy - sh * 0.52f
        val shield = Path().apply {
            moveTo(cx, top)
            lineTo(cx + sw * 0.5f, top + sh * 0.18f)
            cubicTo(cx + sw * 0.5f, top + sh * 0.62f, cx + sw * 0.28f, top + sh * 0.86f, cx, top + sh)
            cubicTo(cx - sw * 0.28f, top + sh * 0.86f, cx - sw * 0.5f, top + sh * 0.62f, cx - sw * 0.5f, top + sh * 0.18f)
            close()
        }
        drawPath(shield, shieldColor)
        val check = Path().apply {
            moveTo(cx - sw * 0.18f, top + sh * 0.48f)
            lineTo(cx - sw * 0.03f, top + sh * 0.62f)
            lineTo(cx + sw * 0.20f, top + sh * 0.36f)
        }
        drawPath(check, checkColor, style = Stroke(width = size.minDimension * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/**
 * Animated product-not-found illustration for ProductResultScreen.
 */
@Composable
fun NotFoundIllustration(modifier: Modifier = Modifier, sizeDp: Dp = 144.dp) {
    val semantic = LocalFoodLensColors.current
    val aura = if (semantic.isDark) IconAmber.copy(alpha = 0.12f) else TagAmberBg.copy(alpha = 0.80f)
    val cardBg = if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White
    val border = if (semantic.isDark) IconAmber.copy(alpha = 0.30f) else Color(0xFFE5D2B5)

    Canvas(modifier = modifier.size(sizeDp)) {
        val cx = size.width / 2f; val cy = size.height / 2f
        drawCircle(aura, radius = size.minDimension * 0.45f, center = Offset(cx, cy))
        val cw = size.width * 0.46f; val ch = size.height * 0.48f
        drawRoundRect(cardBg, Offset(cx - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(14.dp.toPx()))
        drawRoundRect(border, Offset(cx - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(14.dp.toPx()), style = Stroke(1.2.dp.toPx()))
        drawCircle(IconAmber.copy(alpha = 0.20f), radius = 16.dp.toPx(), center = Offset(cx, cy - 4.dp.toPx()))
        drawCircle(IconAmber, radius = 2.4.dp.toPx(), center = Offset(cx, cy + 5.dp.toPx()))
        val qPath = Path().apply {
            moveTo(cx - 4.5.dp.toPx(), cy - 9.dp.toPx())
            cubicTo(cx - 4.5.dp.toPx(), cy - 15.dp.toPx(), cx + 5.dp.toPx(), cy - 15.dp.toPx(), cx + 5.dp.toPx(), cy - 9.dp.toPx())
            cubicTo(cx + 5.dp.toPx(), cy - 5.dp.toPx(), cx, cy - 4.dp.toPx(), cx, cy - 0.5.dp.toPx())
        }
        drawPath(qPath, IconAmber, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
        drawRoundRect(border, Offset(cx - cw * 0.26f, cy + ch * 0.26f), Size(cw * 0.52f, 5.dp.toPx()), CornerRadius(2.5.dp.toPx()))
    }
}
