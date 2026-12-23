package com.example.core.designsystem

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.domain.model.NutriScoreGrade
import kotlinx.coroutines.delay

fun nutriScoreColor(grade: NutriScoreGrade): Color = when (grade) {
    NutriScoreGrade.A -> NutriScoreA
    NutriScoreGrade.B -> NutriScoreB
    NutriScoreGrade.C -> NutriScoreC
    NutriScoreGrade.D -> NutriScoreD
    NutriScoreGrade.E -> NutriScoreE
    NutriScoreGrade.UNKNOWN -> NutriScoreUnknown
}

/** Human-friendly label for how processed a food is (replaces raw NOVA jargon). */
fun processingPlainLabel(novaGroup: Int?): String = when (novaGroup) {
    1 -> "Whole food"
    2 -> "Cooking staple"
    3 -> "Lightly processed"
    4 -> "Highly processed"
    else -> "Not listed"
}

/** Short friendly description for a nutrition grade A–E. */
fun gradePlainDescription(grade: NutriScoreGrade): String = when (grade) {
    NutriScoreGrade.A -> "Great choice"
    NutriScoreGrade.B -> "Good choice"
    NutriScoreGrade.C -> "Average choice"
    NutriScoreGrade.D -> "Eat less often"
    NutriScoreGrade.E -> "Try to limit"
    NutriScoreGrade.UNKNOWN -> "No grade yet"
}

/**
 * Signature "Double-Bezel" (Doppelrand) hardware container.
 * A subtle recessed outer tray frames an inner core with mathematically concentric radii
 * and a delicate top specular highlight for quiet tactile depth.
 */
@Composable
fun DoubleBezelCard(
    modifier: Modifier = Modifier,
    outerRadius: Dp = 26.dp,
    bezelPadding: Dp = 5.dp,
    trayColor: Color = LocalFoodLensColors.current.traySurface,
    trayBorderColor: Color = LocalFoodLensColors.current.subtleBorder,
    coreColor: Color = MaterialTheme.colorScheme.surface,
    coreBorderColor: Color = LocalFoodLensColors.current.hairline,
    highlightTop: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val innerRadius = (outerRadius - bezelPadding).coerceAtLeast(10.dp)
    val interaction = remember { MutableInteractionSource() }
    val cardModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .pressScale(interaction, pressedScale = LocalFoodLensInteraction.current.pressedScaleSubtle)
            .accessibleFocusRing(interaction, RoundedCornerShape(outerRadius))
    } else {
        modifier.fillMaxWidth()
    }

    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(outerRadius),
        color = trayColor,
        border = BorderStroke(0.75.dp, trayBorderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .padding(bezelPadding)
                .clip(RoundedCornerShape(innerRadius))
                .background(coreColor)
                .then(
                    if (highlightTop) {
                        Modifier.drawWithContent {
                            drawContent()
                            drawLine(
                                color = semantic.innerHighlight,
                                start = Offset(innerRadius.toPx() * 0.7f, 0.75f),
                                end = Offset(size.width - innerRadius.toPx() * 0.7f, 0.75f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    } else Modifier
                )
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
                )
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(innerRadius),
                color = Color.Transparent,
                border = BorderStroke(0.5.dp, coreBorderColor)
            ) {
                content()
            }
        }
    }
}

/**
 * Signature "Button-in-Button" pill CTA with a flush nested circular trailing icon
 * that translates diagonally and scales smoothly on press.
 */
@Composable
fun IslandPrimaryButton(
    label: String,
    trailingIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    iconCircleColor: Color = contentColor.copy(alpha = 0.14f),
    enabled: Boolean = true,
    height: Dp = 54.dp,
    loading: Boolean = false
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()
    val iconShiftX by animateDpAsState(
        targetValue = if (pressed && !reducedMotion) 2.dp else 0.dp,
        animationSpec = FoodLensMotion.snappySpring(),
        label = "islandBtnShiftX"
    )
    val iconShiftY by animateDpAsState(
        targetValue = if (pressed && !reducedMotion) (-1).dp else 0.dp,
        animationSpec = FoodLensMotion.snappySpring(),
        label = "islandBtnShiftY"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 1.07f else 1f,
        animationSpec = FoodLensMotion.snappySpring(),
        label = "islandBtnIconScale"
    )
    val haptic = LocalHapticFeedback.current

    Surface(
        onClick = {
            if (enabled && !loading) {
                FoodLensHaptics.tick(haptic)
                onClick()
            }
        },
        enabled = enabled && !loading,
        interactionSource = interaction,
        shape = CircleShape,
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.45f),
        shadowElevation = 0.dp,
        modifier = modifier
            .height(height)
            .pressScale(interaction, pressedScale = 0.975f)
            .accessibleFocusRing(interaction, CircleShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.width(4.dp))
            if (loading) {
                PulsingDotsIndicator(
                    color = contentColor,
                    dotSize = 6.dp,
                    spacing = 5.dp
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(height - 12.dp)
                    .graphicsLayer {
                        translationX = iconShiftX.toPx()
                        translationY = iconShiftY.toPx()
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                    .clip(CircleShape)
                    .background(iconCircleColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Spring-animated sliding capsule segmented control.
 * Replaces flat crossfading rectangles with physical sliding mass.
 */
@Composable
fun <T> FoodLensSegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    iconProvider: ((T) -> ImageVector)? = null,
    tagProvider: ((T) -> String)? = null,
    trackColor: Color = LocalFoodLensColors.current.traySurface,
    activeColor: Color = MaterialTheme.colorScheme.surface,
    activeTextColor: Color = MaterialTheme.colorScheme.onSurface,
    inactiveTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    height: Dp = 44.dp
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = trackColor,
        border = BorderStroke(0.5.dp, semantic.subtleBorder)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .padding(4.dp)
        ) {
            val slotWidth = maxWidth / options.size.coerceAtLeast(1)
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.islandNavSpring(),
                label = "segIndicatorOffset"
            )

            // Sliding physical capsule
            Surface(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight(),
                shape = CircleShape,
                color = activeColor,
                border = BorderStroke(0.5.dp, semantic.hairline),
                shadowElevation = if (semantic.isDark) 0.dp else 1.dp
            ) {}

            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                options.forEach { option ->
                    val isSelected = option == selected
                    val fg by animateColorAsState(
                        targetValue = if (isSelected) activeTextColor else inactiveTextColor,
                        animationSpec = if (reducedMotion) tween(0) else tween(180),
                        label = "segFg_${labelProvider(option)}"
                    )
                    val interaction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(if (tagProvider != null) Modifier.testTag(tagProvider(option)) else Modifier)
                            .accessibleFocusRing(interaction, CircleShape)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) {
                                if (!isSelected) {
                                    FoodLensHaptics.tick(haptic)
                                    onSelect(option)
                                }
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (iconProvider != null) {
                            Icon(
                                imageVector = iconProvider(option),
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.secondary else fg,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = labelProvider(option),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Unified contextual top header across all secondary FoodLens screens.
 */
@Composable
fun FoodLensTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleIsMono: Boolean = false,
    onBack: (() -> Unit)? = null,
    backTestTag: String? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    val semantic = LocalFoodLensColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (onBack != null) {
                        HeaderCircleButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            onClick = onBack,
                            modifier = if (backTestTag != null) Modifier.testTag(backTestTag) else Modifier
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = if (subtitleIsMono) BarcodeMonoStyle else MaterialTheme.typography.labelSmall,
                                color = semantic.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (trailing != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        trailing()
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
        }
    }
}

@Composable
fun FoodLensWordmark(
    modifier: Modifier = Modifier,
    label: String = "FoodLens"
) {
    val semantic = LocalFoodLensColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = RoundedCornerShape(LocalFoodLensRadii.current.xs),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(0.5.dp, semantic.subtleBorder)
        ) {
            Image(
                painter = painterResource(id = R.drawable.foodlens_logo),
                contentDescription = "FoodLens logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .padding(1.dp)
                    .clip(RoundedCornerShape(9.dp))
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun HeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            FoodLensHaptics.tick(haptic)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = modifier
            .size(44.dp)
            .pressScale(interactionSource, pressedScale = 0.90f)
            .accessibleFocusRing(interactionSource, CircleShape),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, LocalFoodLensColors.current.subtleBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ThemeToggleButton(
    isDark: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    val rotation by animateFloatAsState(
        targetValue = if (isDark) 180f else 0f,
        animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
        label = "themeIconRotate"
    )
    Surface(
        onClick = {
            FoodLensHaptics.tick(haptic)
            onToggle()
        },
        interactionSource = interactionSource,
        modifier = modifier
            .size(44.dp)
            .pressScale(interactionSource, pressedScale = 0.90f)
            .accessibleFocusRing(interactionSource, CircleShape),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, LocalFoodLensColors.current.subtleBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = isDark,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        (fadeIn(tween(200, easing = FoodLensMotion.SpatialEasing)) + scaleIn(initialScale = 0.72f)) togetherWith
                            (fadeOut(tween(140)) + scaleOut(targetScale = 0.72f))
                    }
                },
                label = "themeIconSwap"
            ) { dark ->
                Icon(
                    imageVector = if (dark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = if (dark) "Switch to light mode" else "Switch to dark mode",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = if (dark) rotation - 180f else rotation }
                )
            }
        }
    }
}

@Composable
fun NutriScoreBadge(
    grade: NutriScoreGrade,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val bgColor = nutriScoreColor(grade)
    val label = if (grade == NutriScoreGrade.UNKNOWN) "—" else grade.name
    val accessibilityText = if (grade == NutriScoreGrade.UNKNOWN) {
        "Nutrition grade unavailable"
    } else {
        "Grade ${grade.name}: ${gradePlainDescription(grade)}"
    }
    Surface(
        modifier = modifier.semantics { contentDescription = accessibilityText },
        shape = if (compact) CircleShape else RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Box(
            modifier = if (compact) {
                Modifier.size(25.dp)
            } else {
                Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (compact) label else "Grade $label",
                style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium).tabular(),
                fontWeight = FontWeight.Bold,
                color = LocalFoodLensColors.current.onNutriScore,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NutriScoreScaleRow(
    grade: NutriScoreGrade,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            NutriScoreGrade.A,
            NutriScoreGrade.B,
            NutriScoreGrade.C,
            NutriScoreGrade.D,
            NutriScoreGrade.E
        ).forEach { item ->
            val isSelected = item == grade
            val color = nutriScoreColor(item)
            val animatedWeight by animateFloatAsState(
                targetValue = if (isSelected) 1.42f else 1f,
                animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
                label = "gradeWeight_${item.name}"
            )
            val animatedHeight by animateDpAsState(
                targetValue = if (isSelected) 28.dp else 20.dp,
                animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
                label = "gradeHeight_${item.name}"
            )
            val animatedBg by animateColorAsState(
                targetValue = if (isSelected) color else MaterialTheme.colorScheme.surfaceContainer,
                animationSpec = if (reducedMotion) tween(0) else tween(260, easing = FoodLensMotion.SpatialEasing),
                label = "gradeBg_${item.name}"
            )
            Surface(
                modifier = Modifier
                    .weight(animatedWeight.coerceAtLeast(0.5f))
                    .height(animatedHeight.coerceAtLeast(16.dp)),
                shape = RoundedCornerShape(7.dp),
                color = animatedBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = item.name,
                        style = if (isSelected) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) LocalFoodLensColors.current.onNutriScore else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun NovaStepGraphic(
    novaGroup: Int?,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val activeColor = when (novaGroup) {
        1 -> NutriScoreA
        2 -> NutriScoreB
        3 -> NutriScoreC
        4 -> NutriScoreE
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(11.dp, 16.dp, 22.dp, 28.dp).forEachIndexed { idx, barHeight ->
            val isActive = novaGroup == idx + 1
            var grown by remember(novaGroup) { mutableStateOf(reducedMotion) }
            LaunchedEffect(novaGroup, reducedMotion) {
                if (reducedMotion) {
                    grown = true
                } else {
                    delay(idx * 55L)
                    grown = true
                }
            }
            val heightScale by animateFloatAsState(
                targetValue = if (grown) 1f else 0.25f,
                animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.bouncyPopSpring(),
                label = "novaStepScale_$idx"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height((barHeight.value * heightScale.coerceIn(0.2f, 1.1f)).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isActive) activeColor else MaterialTheme.colorScheme.surfaceContainer)
            )
        }
    }
}

@Composable
fun NovaBadge(
    novaGroup: Int?,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val (label, color, container) = when (novaGroup) {
        1 -> Triple("Whole food", semantic.tagGreenFg, semantic.tagGreenBg)
        2 -> Triple("Cooking staple", semantic.tagCyanFg, semantic.tagCyanBg)
        3 -> Triple("Lightly processed", semantic.tagAmberFg, semantic.tagAmberBg)
        4 -> Triple("Highly processed", semantic.tagRoseFg, semantic.tagRoseBg)
        else -> Triple("Not listed", MaterialTheme.colorScheme.onSurfaceVariant, semantic.neutralChipBg)
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = container
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
fun SoftTagPill(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = backgroundColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun ProductThumbnail(
    imageUrl: String?,
    contentDescription: String,
    size: Dp = 56.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    val border = BorderStroke(0.5.dp, LocalFoodLensColors.current.subtleBorder)
    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = border
    ) {
        if (imageUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .size(size)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Inventory2,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(size * 0.4f)
                )
            }
        } else {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(shape),
                loading = {
                    Box(
                        modifier = Modifier
                            .size(size)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                },
                error = {
                    Box(
                        modifier = Modifier
                            .size(size)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = contentDescription,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(size * 0.4f)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun FoodLensCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = 0.dp,
    borderColor: Color = LocalFoodLensColors.current.subtleBorder,
    shape: RoundedCornerShape = RoundedCornerShape(LocalFoodLensRadii.current.md + 4.dp),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(0.75.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = elevation
    ) {
        content()
    }
}

@Composable
fun GroupedListSection(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalFoodLensColors.current.subtleBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(LocalFoodLensRadii.current.md + 4.dp),
        color = containerColor,
        border = BorderStroke(0.75.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = elevation
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun GroupedDivider(
    startIndent: Dp = 16.dp,
    endIndent: Dp = 0.dp
) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent, end = endIndent),
        thickness = 0.75.dp,
        color = LocalFoodLensColors.current.divider
    )
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = LocalFoodLensColors.current.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun EyebrowLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalFoodLensColors.current.mutedText
) {
    Text(
        text = text,
        style = EyebrowTextStyle,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun NutrientBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val clamped = fraction.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 650, easing = FoodLensMotion.SpatialEasing),
        label = "nutrientBar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
