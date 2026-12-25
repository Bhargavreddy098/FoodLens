package com.example.core.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Soft circular back button matching the Cal AI top navigation style with full 48dp touch target. */
@Composable
fun CalAiCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalFoodLensColors.current.softPill,
    iconTint: Color = MaterialTheme.colorScheme.onBackground,
    visualSize: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    testTag: String? = null
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun CalAiTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (onBack != null) {
            CalAiCircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
                testTag = "top_bar_back"
            )
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            Spacer(modifier = Modifier.weight(1f))
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        if (trailing != null) {
            trailing()
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}

/** Primary full-width pill CTA matching the Cal AI screenshots ("Continue", "Log", "Create Meal"). */
@Composable
fun CalAiPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = LocalFoodLensColors.current.track,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Outlined / filled pill selector chip matching Duration pills in screenshot #1. */
@Composable
fun CalAiSelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, semantic.strongBorder)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.tabular(),
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

/** Bordered flat white metric card (Calories / Protein / Carbs / Fats) matching screenshot #3. */
@Composable
fun CalAiCaloriesBannerCard(
    caloriesText: String,
    subtitle: String = "Calories",
    trailingBadge: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(semantic.surfaceLow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = semantic.calories,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = caloriesText,
                    style = MaterialTheme.typography.displaySmall.tabular().copy(fontSize = 32.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            if (trailingBadge != null) {
                Surface(
                    shape = CircleShape,
                    color = semantic.surfaceLow
                ) {
                    Text(
                        text = trailingBadge,
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CalAiMacroStatCard(
    label: String,
    valueText: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    subText: String? = null
) {
    val semantic = LocalFoodLensColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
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
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge.tabular(),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            if (subText != null) {
                Text(
                    text = subText,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CalAiMacroThreeColumnRow(
    proteinText: String,
    carbsText: String,
    fatsText: String,
    modifier: Modifier = Modifier,
    proteinSub: String? = null,
    carbsSub: String? = null,
    fatsSub: String? = null
) {
    val semantic = LocalFoodLensColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CalAiMacroStatCard(
            label = "Protein",
            valueText = proteinText,
            icon = Icons.Outlined.Egg,
            accentColor = semantic.protein,
            subText = proteinSub,
            modifier = Modifier.weight(1f)
        )
        CalAiMacroStatCard(
            label = "Carbs",
            valueText = carbsText,
            icon = Icons.Outlined.Grain,
            accentColor = semantic.carbs,
            subText = carbsSub,
            modifier = Modifier.weight(1f)
        )
        CalAiMacroStatCard(
            label = "Fats",
            valueText = fatsText,
            icon = Icons.Outlined.WaterDrop,
            accentColor = semantic.fats,
            subText = fatsSub,
            modifier = Modifier.weight(1f)
        )
    }
}

/** Bold monochrome progress ring with centered soft circle icon (matching screenshot #2). */
@Composable
fun CalAiProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 152.dp,
    strokeWidth: Dp = 14.dp,
    ringColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = LocalFoodLensColors.current.track,
    centerIcon: ImageVector = Icons.Rounded.LocalFireDepartment,
    contentDesc: String = "Progress ring"
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "calAiRing"
    )
    val innerBg = LocalFoodLensColors.current.surfaceLow

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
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
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animated > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Box(
            modifier = Modifier
                .size(size * 0.42f)
                .clip(CircleShape)
                .background(innerBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = centerIcon,
                contentDescription = null,
                tint = ringColor,
                modifier = Modifier.size(size * 0.2f)
            )
        }
    }
}

/** Stacked intensity selector with sleek vertical black slider track matching screenshot #1. */
data class IntensityLevelSpec(
    val title: String,
    val description: String,
    val metValue: Double
)

@Composable
fun CalAiVerticalIntensityCard(
    levels: List<IntensityLevelSpec>, // Ordered Low (index 0), Medium (1), High (2)
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val displayOrder = levels.indices.reversed().toList() // High on top, Low on bottom
    val activeFrac = if (levels.size > 1) selectedIndex.toFloat() / (levels.size - 1) else 0.5f
    val animFrac by animateFloatAsState(
        targetValue = activeFrac,
        animationSpec = tween(durationMillis = 220),
        label = "intensitySliderThumb"
    )
    val trackColor = semantic.strongBorder.copy(alpha = 0.35f)
    val activeColor = MaterialTheme.colorScheme.primary
    val thumbBg = MaterialTheme.colorScheme.surface

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = semantic.surfaceLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                displayOrder.forEach { idx ->
                    val spec = levels[idx]
                    val isSelected = idx == selectedIndex
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectIndex(idx)
                                }
                            }
                            .padding(vertical = 4.dp)
                            .testTag("intensity_option_$idx"),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = spec.title,
                            style = if (isSelected) {
                                MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                            } else {
                                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                            },
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Text(
                            text = spec.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            // Vertical tactile slider matching screenshot #1
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(210.dp)
                    .pointerInput(levels.size) {
                        detectVerticalDragGestures { change, _ ->
                            change.consume()
                            val normFromBottom = (1f - (change.position.y / size.height)).coerceIn(0f, 1f)
                            val newIdx = (normFromBottom * (levels.size - 1)).roundToInt().coerceIn(0, levels.size - 1)
                            if (newIdx != selectedIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectIndex(newIdx)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxHeight().width(32.dp)) {
                    val cx = size.width / 2f
                    val trackWidth = 10.dp.toPx()
                    val padY = 12.dp.toPx()
                    val topY = padY
                    val bottomY = size.height - padY
                    val usableH = (bottomY - topY).coerceAtLeast(1f)
                    val thumbY = bottomY - usableH * animFrac

                    drawLine(
                        color = trackColor,
                        start = Offset(cx, topY),
                        end = Offset(cx, bottomY),
                        strokeWidth = trackWidth,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = activeColor,
                        start = Offset(cx, thumbY),
                        end = Offset(cx, bottomY),
                        strokeWidth = trackWidth,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = thumbBg,
                        radius = 12.dp.toPx(),
                        center = Offset(cx, thumbY)
                    )
                    drawCircle(
                        color = activeColor.copy(alpha = 0.25f),
                        radius = 12.dp.toPx(),
                        center = Offset(cx, thumbY),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = activeColor,
                        radius = 6.dp.toPx(),
                        center = Offset(cx, thumbY)
                    )
                }
            }
        }
    }
}

/** Small subtle pagination dots matching screenshot #3 (Macros vs Micronutrients/Source). */
@Composable
fun CalAiPagerDots(
    pageCount: Int,
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { idx ->
            val active = idx == currentPage
            Box(
                modifier = Modifier
                    .size(if (active) 7.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) MaterialTheme.colorScheme.primary
                        else LocalFoodLensColors.current.strongBorder
                    )
                    .clickable { onSelectPage(idx) }
            )
        }
    }
}
