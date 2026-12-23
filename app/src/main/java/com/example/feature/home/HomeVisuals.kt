package com.example.feature.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.EmeraldSecondary
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.ForestDeep
import com.example.core.designsystem.ForestPrimary
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintPrimaryDark
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.tabular
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Home-specific interactive data visualizations.
 * Shared brand mark, icon badges, score numerals, and illustrations live in
 * com.example.core.designsystem.Visuals.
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
                    if (reducedMotion) barGrown = true
                    else {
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
                    isSelected && semantic.isDark -> Brush.verticalGradient(listOf(MintPrimaryDark, MintAccent.copy(alpha = 0.8f)))
                    isSelected -> Brush.verticalGradient(listOf(ForestPrimary, EmeraldSecondary))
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
                    Box(modifier = Modifier.height(20.dp), contentAlignment = Alignment.Center) {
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
                        } else MaterialTheme.colorScheme.onSurfaceVariant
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
            Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(52.dp)) {
                    val strokePx = 4.5.dp.toPx()
                    val inset = strokePx / 2f + 1.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)
                    val radius = arcSize.width / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    drawArc(trackColor, 0f, 360f, false, topLeft, arcSize, style = Stroke(strokePx, cap = StrokeCap.Round))
                    if (animFrac > 0.01f) {
                        val sweep = 360f * animFrac
                        drawArc(ringColor.copy(alpha = 0.22f), -90f, sweep, false, topLeft, arcSize, style = Stroke(strokePx * 1.9f, cap = StrokeCap.Round))
                        drawArc(ringColor, -90f, sweep, false, topLeft, arcSize, style = Stroke(strokePx, cap = StrokeCap.Round))
                        val rad = Math.toRadians((-90f + sweep).toDouble())
                        val tx = center.x + radius * cos(rad).toFloat()
                        val ty = center.y + radius * sin(rad).toFloat()
                        drawCircle(ringColor.copy(alpha = 0.35f), strokePx * 0.9f, Offset(tx, ty))
                        drawCircle(Color.White, strokePx * 0.42f, Offset(tx, ty))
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
