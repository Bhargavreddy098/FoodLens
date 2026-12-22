package com.example.core.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientFacts
import com.example.domain.model.NutrientLevel
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun foodLensScoreColor(score: Int?): Color {
    val semantic = LocalFoodLensColors.current
    return when {
        score == null -> MaterialTheme.colorScheme.onSurfaceVariant
        score >= 75 -> semantic.positive
        score >= 55 -> NutriScoreB
        score >= 40 -> semantic.amber
        else -> semantic.negative
    }
}

@Composable
fun FoodLensScoreRing(
    score: Int?,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    strokeWidth: Dp = 5.5.dp,
    showCaption: Boolean = true,
    ringColor: Color? = null,
    trackColorOverride: Color? = null,
    valueColorOverride: Color? = null,
    captionColorOverride: Color? = null,
    captionText: String = "score",
    tapToReplay: Boolean = true
) {
    val reducedMotion = rememberReducedMotion()
    var replayKey by remember { mutableIntStateOf(0) }
    var started by remember(score, replayKey) { mutableStateOf(reducedMotion) }
    LaunchedEffect(score, replayKey, reducedMotion) {
        if (reducedMotion) {
            started = true
        } else if (replayKey > 0) {
            started = false
            delay(32L)
            started = true
        } else {
            started = true
        }
    }

    val targetFraction = if (score != null && started) (score.coerceIn(0, 100) / 100f) else 0f
    val animSpecFloat = if (reducedMotion) {
        tween<Float>(0)
    } else {
        tween(durationMillis = 760, easing = FoodLensMotion.StandardOutEasing)
    }
    val animSpecInt = if (reducedMotion) {
        tween<Int>(0)
    } else {
        tween(durationMillis = 760, easing = FoodLensMotion.StandardOutEasing)
    }

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = animSpecFloat,
        label = "scoreRingSweep"
    )
    val animatedNumber by animateIntAsState(
        targetValue = if (score != null && started) score.coerceIn(0, 100) else 0,
        animationSpec = animSpecInt,
        label = "scoreRingNumber"
    )
    val popScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.90f,
        animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.gentleSpring(),
        label = "scoreRingPop"
    )

    val accent = ringColor ?: foodLensScoreColor(score)
    val trackColor = trackColorOverride ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val valueColor = valueColorOverride ?: if (score != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    val captionColor = captionColorOverride ?: MaterialTheme.colorScheme.onSurfaceVariant
    val desc = if (score != null) "Health score $score out of 100, $label" else "Health score unavailable"
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = popScale
                scaleY = popScale
            }
            .then(
                if (tapToReplay && score != null && !reducedMotion) {
                    Modifier
                        .pressScale(interactionSource, pressedScale = 0.93f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { replayKey++ }
                } else Modifier
            )
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)
            val radius = arcSize.width / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (score != null && animatedFraction > 0f) {
                val sweep = 360f * animatedFraction
                // Soft outer glow halo inspired by Alma snippets/056
                drawArc(
                    color = accent.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 1.9f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                // Luminous leading-tip indicator knob riding the sweep edge
                val angleRad = Math.toRadians((-90f + sweep).toDouble())
                val tipX = center.x + radius * cos(angleRad).toFloat()
                val tipY = center.y + radius * sin(angleRad).toFloat()
                drawCircle(
                    color = accent.copy(alpha = 0.28f),
                    radius = strokePx * 0.92f,
                    center = Offset(tipX, tipY)
                )
                drawCircle(
                    color = Color.White,
                    radius = strokePx * 0.44f,
                    center = Offset(tipX, tipY)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (score != null) "$animatedNumber" else "—",
                style = (if (size >= 90.dp) {
                    MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, lineHeight = 28.sp)
                } else {
                    MaterialTheme.typography.titleMedium
                }).tabular(),
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            if (showCaption) {
                Text(
                    text = if (score != null) captionText else label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = captionColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun QualityScorePill(
    score: Int?,
    modifier: Modifier = Modifier
) {
    val accent = foodLensScoreColor(score)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = if (score != null) "$score" else "—",
                style = MaterialTheme.typography.labelMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

/** Stacked horizontal energy bar (Fat / Carbs / Protein) matching Stitch Product Detail. */
@Composable
fun MacroStackedBar(
    facts: NutrientFacts,
    modifier: Modifier = Modifier
) {
    val fatCal = (facts.totalFatG ?: 0.0).coerceAtLeast(0.0) * 9.0
    val carbsCal = (facts.carbohydratesG ?: 0.0).coerceAtLeast(0.0) * 4.0
    val proteinCal = (facts.proteinG ?: 0.0).coerceAtLeast(0.0) * 4.0
    val total = fatCal + carbsCal + proteinCal
    if (total <= 0.1) return

    val reducedMotion = rememberReducedMotion()
    var revealed by remember(total) { mutableStateOf(reducedMotion) }
    LaunchedEffect(total, reducedMotion) { revealed = true }
    val fillScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 680, easing = FoodLensMotion.StandardOutEasing),
        label = "macroStackedReveal"
    )

    val fatPct = ((fatCal / total) * 100.0).roundToInt()
    val carbsPct = ((carbsCal / total) * 100.0).roundToInt()
    val proteinPct = (100 - fatPct - carbsPct).coerceAtLeast(0)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(fillScale.coerceIn(0f, 1f))
                    .height(10.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (fatCal > 0.1) {
                    Box(
                        modifier = Modifier
                            .weight(fatCal.toFloat())
                            .height(10.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                if (carbsCal > 0.1) {
                    Box(
                        modifier = Modifier
                            .weight(carbsCal.toFloat())
                            .height(10.dp)
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                }
                if (proteinCal > 0.1) {
                    Box(
                        modifier = Modifier
                            .weight(proteinCal.toFloat())
                            .height(10.dp)
                            .background(NutriScoreB)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StackedLegendDot("Fat $fatPct%", MaterialTheme.colorScheme.primary)
            StackedLegendDot("Carbs $carbsPct%", MaterialTheme.colorScheme.secondary)
            StackedLegendDot("Protein $proteinPct%", NutriScoreB)
        }
    }
}

@Composable
private fun StackedLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun MacroDonutChart(
    facts: NutrientFacts,
    modifier: Modifier = Modifier
) {
    val carbsKcal = (facts.carbohydratesG ?: 0.0).coerceAtLeast(0.0) * 4.0
    val fatKcal = (facts.totalFatG ?: 0.0).coerceAtLeast(0.0) * 9.0
    val proteinKcal = (facts.proteinG ?: 0.0).coerceAtLeast(0.0) * 4.0
    val totalMacroKcal = carbsKcal + fatKcal + proteinKcal
    if (totalMacroKcal <= 0.1) return

    val carbsFrac = (carbsKcal / totalMacroKcal).toFloat()
    val fatFrac = (fatKcal / totalMacroKcal).toFloat()
    val proteinFrac = (proteinKcal / totalMacroKcal).toFloat()

    var animated by remember(totalMacroKcal) { mutableStateOf(false) }
    LaunchedEffect(totalMacroKcal) { animated = true }
    val sweepScale by animateFloatAsState(
        targetValue = if (animated) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "macroDonutSweep"
    )

    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val centerKcal = facts.energyKcal?.roundToInt() ?: totalMacroKcal.roundToInt()
    val fatColor = MaterialTheme.colorScheme.primary
    val carbsColor = MaterialTheme.colorScheme.secondary
    val proteinColor = NutriScoreB

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(96.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(96.dp)) {
                val strokePx = 9.dp.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx)
                )

                var start = -90f
                val gap = 4.5f
                val segments = listOf(
                    fatFrac to fatColor,
                    carbsFrac to carbsColor,
                    proteinFrac to proteinColor
                ).filter { it.first > 0.01f }

                segments.forEach { (frac, color) ->
                    val rawSweep = frac * 360f * sweepScale
                    val drawSweep = (rawSweep - gap).coerceAtLeast(1.5f)
                    drawArc(
                        color = color,
                        startAngle = start + gap / 2f,
                        sweepAngle = drawSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    start += rawSweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$centerKcal",
                    style = MaterialTheme.typography.titleLarge.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "cal",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroLegendRow("Fat", facts.totalFatG, (fatFrac * 100f).roundToInt(), fatColor)
            MacroLegendRow("Carbs", facts.carbohydratesG, (carbsFrac * 100f).roundToInt(), carbsColor)
            MacroLegendRow("Protein", facts.proteinG, (proteinFrac * 100f).roundToInt(), proteinColor)
        }
    }
}

@Composable
private fun MacroLegendRow(
    label: String,
    grams: Double?,
    percent: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = grams?.let { "${if (it % 1.0 == 0.0) it.toInt() else String.format(java.util.Locale.US, "%.1f", it)}g" } ?: "—",
                style = MaterialTheme.typography.titleSmall.tabular(),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun NutrientRangeBar(
    label: String,
    valueText: String,
    value: Double?,
    lowMax: Double,
    moderateMax: Double,
    maxScale: Double,
    level: NutrientLevel?,
    modifier: Modifier = Modifier,
    referenceNote: String? = null
) {
    val semantic = LocalFoodLensColors.current
    val markerColor = when (level) {
        NutrientLevel.LOW -> semantic.positive
        NutrientLevel.MEDIUM -> semantic.amber
        NutrientLevel.HIGH -> semantic.negative
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val targetFrac = if (value != null && maxScale > 0.0) {
        (value / maxScale).toFloat().coerceIn(0f, 1f)
    } else 0f
    var started by remember(value) { mutableStateOf(false) }
    LaunchedEffect(value) { started = true }
    val animFrac by animateFloatAsState(
        targetValue = if (started) targetFrac else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "rangeBarMarker"
    )

    val lowZone = (lowMax / maxScale).toFloat().coerceIn(0.08f, 0.7f)
    val modZone = ((moderateMax - lowMax) / maxScale).toFloat().coerceIn(0.08f, 0.7f)
    val highZone = (1f - lowZone - modZone).coerceAtLeast(0.08f)
    val surfaceBg = MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (referenceNote != null) {
                    Text(
                        text = referenceNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (level != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = markerColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = level.label,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = markerColor
                        )
                    }
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            val trackHeight = 6.dp.toPx()
            val y = (size.height - trackHeight) / 2f
            val gap = 3.dp.toPx()
            val totalW = size.width - gap * 2f

            val w1 = totalW * lowZone
            val w2 = totalW * modZone
            val w3 = totalW * highZone

            drawRoundRect(
                color = semantic.positive.copy(alpha = 0.25f),
                topLeft = Offset(0f, y),
                size = Size(w1, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )
            drawRoundRect(
                color = semantic.amber.copy(alpha = 0.28f),
                topLeft = Offset(w1 + gap, y),
                size = Size(w2, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )
            drawRoundRect(
                color = semantic.negative.copy(alpha = 0.25f),
                topLeft = Offset(w1 + gap + w2 + gap, y),
                size = Size(w3, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )

            if (value != null) {
                val r = 5.5.dp.toPx()
                val cx = (animFrac * size.width).coerceIn(r, size.width - r)
                val cy = size.height / 2f
                drawCircle(color = surfaceBg, radius = r + 1.8.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = markerColor, radius = r, center = Offset(cx, cy))
            }
        }
    }
}

@Composable
fun NutrientMetricTile(
    label: String,
    valueText: String,
    icon: ImageVector,
    accentColor: Color,
    progressFraction: Float?,
    level: NutrientLevel?,
    modifier: Modifier = Modifier
) {
    val animatedFill by animateFloatAsState(
        targetValue = (progressFraction ?: 0f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "metricTileFill"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, LocalFoodLensColors.current.subtleBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (level != null) {
                    Text(
                        text = level.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )
                }
            }

            if (progressFraction != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    if (animatedFill > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedFill)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScanQualityDistributionBar(
    grades: List<NutriScoreGrade>,
    modifier: Modifier = Modifier
) {
    val known = grades.filter { it != NutriScoreGrade.UNKNOWN }
    if (known.isEmpty()) return
    val counts = listOf(
        NutriScoreGrade.A,
        NutriScoreGrade.B,
        NutriScoreGrade.C,
        NutriScoreGrade.D,
        NutriScoreGrade.E
    ).map { g -> g to known.count { it == g } }.filter { it.second > 0 }

    val total = known.size.toFloat()

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            counts.forEach { (grade, count) ->
                Box(
                    modifier = Modifier
                        .weight(count / total)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(nutriScoreColor(grade))
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            counts.forEach { (grade, count) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(nutriScoreColor(grade))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${grade.name} $count",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
