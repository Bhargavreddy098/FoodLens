package com.example.feature.home

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.EmeraldSecondary
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.ForestDeep
import com.example.core.designsystem.ForestPrimary
import com.example.core.designsystem.IconAmber
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.IconPurple
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintPrimaryDark
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.tabular
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Crisp geometric FoodLens brand emblem: rounded viewfinder brackets framing a botanical leaf.
 * Vector-drawn in Canvas so it renders razor-sharp across every density and theme.
 */
@Composable
internal fun FoodLensBrandMark(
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
            // Top-left bracket
            val tl = Path().apply {
                moveTo(0f, corner)
                lineTo(0f, sw * 0.5f)
                quadraticTo(0f, 0f, sw * 0.5f, 0f)
                lineTo(corner, 0f)
            }
            // Top-right bracket
            val tr = Path().apply {
                moveTo(w - corner, 0f)
                lineTo(w - sw * 0.5f, 0f)
                quadraticTo(w, 0f, w, sw * 0.5f)
                lineTo(w, corner)
            }
            // Bottom-left bracket
            val bl = Path().apply {
                moveTo(0f, h - corner)
                lineTo(0f, h - sw * 0.5f)
                quadraticTo(0f, h, sw * 0.5f, h)
                lineTo(corner, h)
            }
            // Bottom-right bracket
            val br = Path().apply {
                moveTo(w - corner, h)
                lineTo(w - sw * 0.5f, h)
                quadraticTo(w, h, w, h - sw * 0.5f)
                lineTo(w, h - corner)
            }
            drawPath(tl, bracketColor, style = stroke)
            drawPath(tr, bracketColor, style = stroke)
            drawPath(bl, bracketColor, style = stroke)
            drawPath(br, bracketColor, style = stroke)

            // Center botanical leaf
            val leaf = Path().apply {
                moveTo(w * 0.27f, h * 0.72f)
                cubicTo(w * 0.24f, h * 0.36f, w * 0.50f, h * 0.22f, w * 0.74f, h * 0.26f)
                cubicTo(w * 0.76f, h * 0.56f, w * 0.58f, h * 0.76f, w * 0.27f, h * 0.72f)
                close()
            }
            drawPath(leaf, leafColor)
            // Subtle midrib vein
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
 * Adapts cleanly for both light warm-paper and deep dark surfaces.
 */
@Composable
internal fun TonalIconBadge(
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
 * Bespoke interactive Canvas illustration for empty/starter states.
 * Shows a clean food package card framed by animated viewfinder brackets,
 * concentric botanical aura rings, and a calm vertical scan beam.
 * Tapping triggers a spring pulse and invokes [onTap].
 */
@Composable
internal fun InteractiveScannerIllustration(
    onTap: () -> Unit,
    modifier: Modifier = Modifier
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
            .size(168.dp)
            .graphicsLayer {
                scaleX = burstScale
                scaleY = burstScale
            }
            .pressScale(interaction, pressedScale = 0.94f)
            .clickable(
                interactionSource = interaction,
                indication = null
            ) {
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

            // Soft concentric botanical aura rings
            drawCircle(color = auraOuter, radius = rOuter, center = Offset(cx, cy))
            drawCircle(color = auraInner, radius = rInner, center = Offset(cx, cy))

            // Subtle floating decorative nutrition dots
            val dotAlpha = if (semantic.isDark) 0.55f else 0.75f
            drawCircle(color = IconEmerald.copy(alpha = dotAlpha), radius = 4.dp.toPx(), center = Offset(cx - rOuter * 0.74f, cy - rOuter * 0.42f))
            drawCircle(color = IconAmber.copy(alpha = dotAlpha), radius = 3.dp.toPx(), center = Offset(cx + rOuter * 0.72f, cy - rOuter * 0.30f))
            drawCircle(color = IconPurple.copy(alpha = dotAlpha * 0.8f), radius = 2.6.dp.toPx(), center = Offset(cx + rOuter * 0.62f, cy + rOuter * 0.56f))
            drawCircle(color = MintAccent.copy(alpha = dotAlpha), radius = 3.2.dp.toPx(), center = Offset(cx - rOuter * 0.66f, cy + rOuter * 0.48f))

            // Mini food package card in center with gentle vertical float
            val fy = if (reducedMotion) 0f else floatOffset.dp.toPx()
            val cw = size.width * 0.44f
            val ch = size.height * 0.50f
            val left = cx - cw / 2f
            val top = cy - ch / 2f + fy

            // Soft drop shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = if (semantic.isDark) 0.32f else 0.08f),
                topLeft = Offset(left + 2.dp.toPx(), top + 6.dp.toPx()),
                size = Size(cw, ch),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
            // Card body
            drawRoundRect(
                color = cardColor,
                topLeft = Offset(left, top),
                size = Size(cw, ch),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
            drawRoundRect(
                color = cardBorder,
                topLeft = Offset(left, top),
                size = Size(cw, ch),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )

            // Package green header badge + leaf dot
            drawRoundRect(
                color = accentBarColor.copy(alpha = 0.20f),
                topLeft = Offset(left + 8.dp.toPx(), top + 9.dp.toPx()),
                size = Size(cw - 16.dp.toPx(), 18.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawCircle(
                color = accentBarColor,
                radius = 4.dp.toPx(),
                center = Offset(left + 16.dp.toPx(), top + 18.dp.toPx())
            )
            drawRoundRect(
                color = accentBarColor.copy(alpha = 0.65f),
                topLeft = Offset(left + 25.dp.toPx(), top + 15.5.dp.toPx()),
                size = Size(cw * 0.38f, 5.dp.toPx()),
                cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
            )

            // Simulated nutrition bars
            listOf(0.76f, 0.56f, 0.66f).forEachIndexed { i, frac ->
                val by = top + 36.dp.toPx() + i * 9.dp.toPx()
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left + 9.dp.toPx(), by),
                    size = Size((cw - 18.dp.toPx()) * frac, 4.5.dp.toPx()),
                    cornerRadius = CornerRadius(2.25.dp.toPx(), 2.25.dp.toPx())
                )
            }

            // Crisp miniature barcode at bottom of card
            val bcTop = top + ch - 19.dp.toPx()
            val barCount = 9
            val bcWidth = cw - 18.dp.toPx()
            val step = bcWidth / barCount
            for (i in 0 until barCount) {
                val bw = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx()
                drawRect(
                    color = bracketColor.copy(alpha = 0.65f),
                    topLeft = Offset(left + 9.dp.toPx() + i * step, bcTop),
                    size = Size(bw, 10.dp.toPx())
                )
            }

            // Corner viewfinder brackets surrounding the package
            val pad = 11.dp.toPx()
            val bl = left - pad
            val bt = top - pad
            val br = left + cw + pad
            val bb = top + ch + pad
            val arm = 14.dp.toPx()
            val bStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(Path().apply { moveTo(bl, bt + arm); lineTo(bl, bt); lineTo(bl + arm, bt) }, bracketColor, style = bStroke)
            drawPath(Path().apply { moveTo(br - arm, bt); lineTo(br, bt); lineTo(br, bt + arm) }, bracketColor, style = bStroke)
            drawPath(Path().apply { moveTo(bl, bb - arm); lineTo(bl, bb); lineTo(bl + arm, bb) }, bracketColor, style = bStroke)
            drawPath(Path().apply { moveTo(br - arm, bb); lineTo(br, bb); lineTo(br, bb - arm) }, bracketColor, style = bStroke)

            // Animated horizontal scan beam
            val beamFrac = if (reducedMotion) 0.5f else beamProgress
            val beamY = bt + (bb - bt) * beamFrac
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, MintAccent.copy(alpha = 0.28f), Color.Transparent),
                    startY = beamY - 10.dp.toPx(),
                    endY = beamY + 10.dp.toPx()
                ),
                topLeft = Offset(bl + 3.dp.toPx(), beamY - 10.dp.toPx()),
                size = Size((br - bl) - 6.dp.toPx(), 20.dp.toPx())
            )
            drawLine(
                color = MintAccent,
                start = Offset(bl + 3.dp.toPx(), beamY),
                end = Offset(br - 3.dp.toPx(), beamY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Interactive weekly quality bar chart with:
 * - Floating score tooltip pill above the selected day bar
 * - Dashed horizontal average baseline line
 * - Staggered spring-rising gradient bars
 * - Active dot beneath the selected day initial
 */
@Composable
internal fun InteractiveTrendBarChart(
    dayStats: List<HomeDayStat>,
    avgScore: Int?,
    selectedIdx: Int,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    val avgFraction = avgScore?.let { (it / 100f).coerceIn(0.18f, 0.94f) }
    val dashColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
    ) {
        // Dashed horizontal weekly average guide line behind bars
        if (avgFraction != null) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .align(Alignment.TopStart)
                    .padding(top = 24.dp)
            ) {
                val y = size.height * (1f - avgFraction)
                drawLine(
                    color = dashColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            dayStats.forEachIndexed { idx, stat ->
                val isSelected = idx == selectedIdx
                var barGrown by remember(stat.heightFrac) { mutableStateOf(reducedMotion) }
                LaunchedEffect(stat.heightFrac, reducedMotion) {
                    if (reducedMotion) {
                        barGrown = true
                    } else {
                        delay(80L + idx * 45L)
                        barGrown = true
                    }
                }
                val animFrac by animateFloatAsState(
                    targetValue = if (barGrown) stat.heightFrac else 0.08f,
                    animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.gentleSpring(),
                    label = "trendBar_$idx"
                )
                val barBrush = when {
                    isSelected && semantic.isDark -> Brush.verticalGradient(
                        listOf(MintPrimaryDark, MintAccent.copy(alpha = 0.8f))
                    )
                    isSelected -> Brush.verticalGradient(
                        listOf(ForestPrimary, EmeraldSecondary)
                    )
                    stat.scanCount > 0 -> Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.56f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f)
                        )
                    )
                    else -> Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                        )
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            if (selectedIdx != idx) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectDay(idx)
                            }
                        },
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Floating mini tooltip pill above the selected bar
                    Box(
                        modifier = Modifier.height(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (semantic.isDark) MintAccent else ForestPrimary
                            ) {
                                Text(
                                    text = stat.avgScore?.toString() ?: "—",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ).tabular(),
                                    color = if (semantic.isDark) ForestDeep else Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((74 * animFrac.coerceIn(0.08f, 1f)).dp)
                            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(barBrush)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stat.dayInitial,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) {
                            if (semantic.isDark) MintAccent else ForestPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) {
                                    if (semantic.isDark) MintAccent else ForestPrimary
                                } else Color.Transparent
                            )
                    )
                }
            }
        }
    }
}

/**
 * Interactive Daily Hub nutrient ring with outer aura halo, leading luminous dot knob,
 * smooth animated sweep, and tactile spring selection border.
 */
@Composable
internal fun InteractiveMacroAuraRing(
    label: String,
    valueText: String,
    fraction: Float,
    ringColor: Color,
    selected: Boolean,
    onHeroColor: Color,
    trackColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val reducedMotion = rememberReducedMotion()
    val interaction = remember { MutableInteractionSource() }
    var started by remember(fraction) { mutableStateOf(reducedMotion) }
    LaunchedEffect(fraction, reducedMotion) { started = true }
    val animFrac by animateFloatAsState(
        targetValue = if (started) fraction.coerceIn(0f, 1f) else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 700, easing = FoodLensMotion.StandardOutEasing),
        label = "auraRing_$label"
    )
    val tileBg by animateColorAsState(
        targetValue = when {
            semantic.isDark && selected -> MaterialTheme.colorScheme.surfaceContainerHigh
            semantic.isDark -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f)
            selected -> Color.White.copy(alpha = 0.16f)
            else -> Color.White.copy(alpha = 0.06f)
        },
        animationSpec = if (reducedMotion) tween(0) else tween(180),
        label = "auraBg_$label"
    )

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier.pressScale(interaction, pressedScale = 0.95f),
        shape = RoundedCornerShape(16.dp),
        color = tileBg,
        border = BorderStroke(
            width = if (selected) 1.dp else 0.5.dp,
            color = if (selected) ringColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 11.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier.size(52.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(52.dp)) {
                    val strokePx = 4.5.dp.toPx()
                    val inset = strokePx / 2f + 1.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)
                    val radius = arcSize.width / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    if (animFrac > 0.01f) {
                        val sweep = 360f * animFrac
                        // Soft outer aura halo
                        drawArc(
                            color = ringColor.copy(alpha = 0.22f),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx * 1.9f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        // Luminous leading dot
                        val angleRad = Math.toRadians((-90f + sweep).toDouble())
                        val tx = center.x + radius * cos(angleRad).toFloat()
                        val ty = center.y + radius * sin(angleRad).toFloat()
                        drawCircle(color = ringColor.copy(alpha = 0.35f), radius = strokePx * 0.9f, center = Offset(tx, ty))
                        drawCircle(color = Color.White, radius = strokePx * 0.42f, center = Offset(tx, ty))
                    }
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ).tabular(),
                    color = onHeroColor,
                    maxLines = 1
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    letterSpacing = 0.1.sp
                ),
                color = onHeroColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Animated counting headline numeral with tight editorial tracking and tabular digits.
 */
@Composable
internal fun AnimatedScoreNumeral(
    targetScore: Int?,
    color: Color,
    modifier: Modifier = Modifier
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
            fontSize = 34.sp,
            lineHeight = 36.sp,
            letterSpacing = (-1.1).sp,
            fontWeight = FontWeight.ExtraBold
        ).tabular(),
        color = color,
        modifier = modifier
    )
}

/**
 * Gentle pulsing icon wrapper used for Coach & status badges.
 */
@Composable
internal fun BreathingIconBadge(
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
