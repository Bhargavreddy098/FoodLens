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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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

@Composable
fun FoodLensWordmark(
    modifier: Modifier = Modifier,
    label: String = "FoodLens"
) {
    val semantic = LocalFoodLensColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = RoundedCornerShape(9.dp),
            color = Color(0xFFF8F7F4),
            border = BorderStroke(0.5.dp, semantic.subtleBorder)
        ) {
            Image(
                painter = painterResource(id = R.drawable.foodlens_logo),
                contentDescription = "FoodLens logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .padding(1.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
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
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .size(36.dp)
            .pressScale(interactionSource, pressedScale = 0.90f),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, LocalFoodLensColors.current.subtleBorder)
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
    val reducedMotion = rememberReducedMotion()
    val rotation by animateFloatAsState(
        targetValue = if (isDark) 180f else 0f,
        animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
        label = "themeIconRotate"
    )
    Surface(
        onClick = onToggle,
        interactionSource = interactionSource,
        modifier = modifier
            .size(36.dp)
            .pressScale(interactionSource, pressedScale = 0.90f),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, LocalFoodLensColors.current.subtleBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = isDark,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.72f)) togetherWith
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
                Modifier.size(24.dp)
            } else {
                Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (compact) label else "Grade $label",
                style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge).tabular(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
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
                targetValue = if (isSelected) 1.38f else 1f,
                animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
                label = "gradeWeight_${item.name}"
            )
            val animatedHeight by animateDpAsState(
                targetValue = if (isSelected) 28.dp else 20.dp,
                animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
                label = "gradeHeight_${item.name}"
            )
            val animatedBg by animateColorAsState(
                targetValue = if (isSelected) color else MaterialTheme.colorScheme.surfaceContainerHigh,
                animationSpec = if (reducedMotion) tween(0) else tween(260),
                label = "gradeBg_${item.name}"
            )
            Surface(
                modifier = Modifier
                    .weight(animatedWeight.coerceAtLeast(0.5f))
                    .height(animatedHeight.coerceAtLeast(16.dp)),
                shape = RoundedCornerShape(6.dp),
                color = animatedBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = item.name,
                        style = if (isSelected) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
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
        listOf(12.dp, 16.dp, 22.dp, 28.dp).forEachIndexed { idx, barHeight ->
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
                    .background(if (isActive) activeColor else MaterialTheme.colorScheme.surfaceContainerHigh)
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
        1 -> Triple("Whole food", TagGreenFg, if (semantic.isDark) Color(0xFF0B3B24) else TagGreenBg)
        2 -> Triple("Cooking staple", TagCyanFg, if (semantic.isDark) Color(0xFF0E3240) else TagCyanBg)
        3 -> Triple("Lightly processed", TagAmberFg, if (semantic.isDark) Color(0xFF3B2809) else TagAmberBg)
        4 -> Triple("Highly processed", TagRoseFg, if (semantic.isDark) Color(0xFF3D131D) else TagRoseBg)
        else -> Triple("Not listed", MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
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
            fontWeight = FontWeight.SemiBold,
            color = if (semantic.isDark && novaGroup != null) color.copy(alpha = 0.9f).let {
                when (novaGroup) {
                    1 -> Color(0xFF6EE7B7)
                    2 -> Color(0xFF67E8F9)
                    3 -> Color(0xFFFCD34D)
                    4 -> Color(0xFFFDA4AF)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            } else color,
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
            fontWeight = FontWeight.SemiBold,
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
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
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
                    modifier = Modifier.size(size * 0.42f)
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
                            modifier = Modifier.size(size * 0.42f)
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
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(0.5.dp, borderColor),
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
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(0.5.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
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
        thickness = 0.5.dp,
        color = LocalFoodLensColors.current.divider
    )
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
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
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Text(
        text = text.uppercase(),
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
        animationSpec = tween(durationMillis = 600),
        label = "nutrientBar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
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
