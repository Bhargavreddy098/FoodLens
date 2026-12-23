package com.example.feature.comparison

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.BreathingIconBadge
import com.example.core.designsystem.DecorativeCornerGlow
import com.example.core.designsystem.EmptyCompareIllustration
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.HeaderCircleButton
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.MonoEyebrowStyle
import com.example.core.designsystem.MonoTelemetryStyle
import com.example.core.designsystem.NutriScoreBadge
import com.example.core.designsystem.NutriScoreC
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.ThemeToggleButton
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.processingPlainLabel
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.domain.model.ComparisonMetric
import com.example.domain.model.FoodProduct
import com.example.domain.model.ProductComparisonResult
import com.example.domain.model.ScanHistoryItem
import com.example.domain.nutrition.NutritionAnalysisEngine

private enum class CompareFilterTab(val label: String) {
    ALL("All"),
    NUTRITION("Good stuff"),
    LIMITS("Sugar & fat")
}

/**
 * Stitch Screen 3: Product Comparison.
 * Dual mirror horizontal bar charts, Better Pick border highlight, and plain English verdict.
 */
@Composable
fun ComparisonScreen(
    left: FoodProduct?,
    right: FoodProduct?,
    result: ProductComparisonResult?,
    recentItems: List<ScanHistoryItem>,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onPickBarcode: (String, Boolean) -> Unit,
    onScanClick: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    var activeTab by remember { mutableStateOf(CompareFilterTab.ALL) }
    var replaceLeftNext by remember { mutableStateOf(false) }

    val leftScore = remember(left) { left?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score } }
    val rightScore = remember(right) { right?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score } }
    val leftIsWinner = leftScore != null && rightScore != null && leftScore > rightScore
    val rightIsWinner = leftScore != null && rightScore != null && rightScore > leftScore

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Header
            Surface(color = MaterialTheme.colorScheme.background) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            HeaderCircleButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                onClick = onBack
                            )
                            Column {
                                Text(
                                    text = "Side by Side",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = result?.basisLabel ?: "Compare two foods",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (left != null || right != null) {
                                HeaderCircleButton(
                                    icon = Icons.Outlined.Refresh,
                                    contentDescription = "Start over",
                                    onClick = onClear
                                )
                            }
                            ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Side-by-Side Product Cards
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(0),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompareProductCard(
                            slotTitle = "Food 1",
                            product = left,
                            score = leftScore,
                            isWinner = leftIsWinner,
                            onClick = { replaceLeftNext = true },
                            modifier = Modifier.weight(1f)
                        )
                        CompareProductCard(
                            slotTitle = "Food 2",
                            product = right,
                            score = rightScore,
                            isWinner = rightIsWinner,
                            onClick = { replaceLeftNext = false },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Filter Tabs + Dual Horizontal Mirror Bar Charts
                if (result != null && left != null && right != null) {
                    item {
                        Row(
                            modifier = Modifier.staggeredEntrance(1),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompareFilterTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                val tabInteraction = remember { MutableInteractionSource() }
                                val tabBg by animateColorAsState(
                                    targetValue = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                                    label = "cmpTabBg_${tab.name}"
                                )
                                val tabFg by animateColorAsState(
                                    targetValue = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                                    label = "cmpTabFg_${tab.name}"
                                )
                                Surface(
                                    onClick = {
                                        if (activeTab != tab) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            activeTab = tab
                                        }
                                    },
                                    interactionSource = tabInteraction,
                                    modifier = Modifier.pressScale(tabInteraction, pressedScale = 0.94f),
                                    shape = CircleShape,
                                    color = tabBg,
                                    border = if (selected) null else BorderStroke(0.5.dp, semantic.subtleBorder)
                                ) {
                                    Text(
                                        text = tab.label,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = tabFg
                                    )
                                }
                            }
                        }
                    }

                    val displayedMetrics = result.metrics.filter { m ->
                        when (activeTab) {
                            CompareFilterTab.ALL -> true
                            CompareFilterTab.NUTRITION -> m.label.contains("Protein", true) ||
                                m.label.contains("fiber", true) || m.label.contains("Energy", true)
                            CompareFilterTab.LIMITS -> m.label.contains("sugar", true) ||
                                m.label.contains("fat", true) || m.label.contains("Sodium", true)
                        }
                    }

                    item {
                        FoodLensCard(modifier = Modifier.staggeredEntrance(2)) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = left.name.take(14),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (leftIsWinner) FontWeight.Bold else FontWeight.Medium,
                                        color = if (leftIsWinner) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = result.basisLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = right.name.take(14),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (rightIsWinner) FontWeight.Bold else FontWeight.Medium,
                                        color = if (rightIsWinner) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                                    )
                                }
                                HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)

                                displayedMetrics.forEach { metric ->
                                    MirrorBarRow(
                                        metric = metric,
                                        comparable = result.comparable
                                    )
                                }
                            }
                        }
                    }

                    // 3. Deep Forest Verdict Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = semantic.heroInk,
                            border = BorderStroke(0.5.dp, if (semantic.isDark) semantic.subtleBorder else semantic.heroInk),
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredEntrance(3)
                        ) {
                            Box {
                                DecorativeCornerGlow(
                                    color = MintAccent,
                                    alpha = if (semantic.isDark) 0.10f else 0.14f,
                                    modifier = Modifier.matchParentSize()
                                )
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    BreathingIconBadge(
                                        icon = Icons.Outlined.AutoAwesome,
                                        tint = MintAccent,
                                        lightContainer = Color.White.copy(alpha = 0.15f),
                                        size = 38.dp
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "QUICK TAKEAWAY",
                                            style = MonoEyebrowStyle,
                                            color = if (semantic.isDark) MintAccent else MintSoft
                                        )
                                    val winnerName = when {
                                        leftIsWinner -> left.name
                                        rightIsWinner -> right.name
                                        else -> null
                                    }
                                    if (winnerName != null) {
                                        Text(
                                            text = "$winnerName scores higher overall.",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = semantic.onHeroInk
                                        )
                                    }
                                    result.tradeoffs.forEach { line ->
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (semantic.isDark) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                Color.White.copy(alpha = 0.9f)
                                            }
                                        )
                                    }
                                }
                            }
                            }
                        }
                    }
                }

                // 4. Picker list from recent scans
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                left == null -> "Pick food 1"
                                right == null -> "Pick food 2"
                                replaceLeftNext -> "Swap food 1"
                                else -> "Swap food 2"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            onClick = onScanClick,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.QrCodeScanner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Scan",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                if (recentItems.isEmpty()) {
                    item {
                        FoodLensCard(modifier = Modifier.staggeredEntrance(2)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EmptyCompareIllustration()
                                Text(
                                    text = "Ready to compare",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Scan two foods to see which one has less sugar, more protein, and fewer extras.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    item {
                        GroupedListSection {
                            recentItems.forEachIndexed { idx, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val asLeft = when {
                                                left == null -> true
                                                right == null -> false
                                                else -> replaceLeftNext
                                            }
                                            onPickBarcode(item.barcode, asLeft)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProductThumbnail(item.imageUrl, item.productName, size = 46.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.productName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.brand ?: item.barcode,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    NutriScoreBadge(item.nutriScoreGrade, compact = true)
                                }
                                if (idx < recentItems.lastIndex) {
                                    GroupedDivider(startIndent = 70.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareProductCard(
    slotTitle: String,
    product: FoodProduct?,
    score: Int?,
    isWinner: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slotInteraction = remember { MutableInteractionSource() }
    val semantic = LocalFoodLensColors.current
    Surface(
        onClick = onClick,
        interactionSource = slotInteraction,
        modifier = modifier.pressScale(slotInteraction, pressedScale = 0.96f),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isWinner) 2.dp else 0.5.dp,
            color = if (isWinner) MaterialTheme.colorScheme.secondary else semantic.subtleBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (product == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.SwapHoriz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = slotTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Pick a food",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    ProductThumbnail(product.imageUrl, product.name, size = 48.dp)
                    if (isWinner) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "Better pick",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    } else {
                        NutriScoreBadge(product.nutriScoreGrade, compact = true)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    product.brand?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isWinner) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = score?.toString() ?: "—",
                        style = MaterialTheme.typography.titleLarge.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = if (isWinner) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = processingPlainLabel(product.novaGroup),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MirrorBarRow(
    metric: ComparisonMetric,
    comparable: Boolean
) {
    val l = metric.leftValue
    val r = metric.rightValue
    val maxVal = maxOf(l ?: 0.0, r ?: 0.0).coerceAtLeast(1.0)
    val leftFrac = ((l ?: 0.0) / maxVal).toFloat().coerceIn(0f, 1f)
    val rightFrac = ((r ?: 0.0) / maxVal).toFloat().coerceIn(0f, 1f)

    val leftWins = comparable && metric.lowerIsBetter != null && l != null && r != null &&
        ((metric.lowerIsBetter && l < r) || (!metric.lowerIsBetter && l > r))
    val rightWins = comparable && metric.lowerIsBetter != null && l != null && r != null &&
        ((metric.lowerIsBetter && r < l) || (!metric.lowerIsBetter && r > l))

    val displayLabel = when (metric.label) {
        "Energy" -> "Calories"
        "Dietary fiber" -> "Fiber"
        else -> metric.label
    }

    val neutralBarColor = MaterialTheme.colorScheme.outline
    val leftColor = when {
        leftWins -> MaterialTheme.colorScheme.secondary
        rightWins && metric.lowerIsBetter == true -> NutriScoreC
        else -> neutralBarColor
    }
    val rightColor = when {
        rightWins -> MaterialTheme.colorScheme.secondary
        leftWins && metric.lowerIsBetter == true -> NutriScoreC
        else -> neutralBarColor
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = l?.let { "${NutritionAnalysisEngine.formatNum(it)}${metric.unit}" } ?: "—",
                style = MaterialTheme.typography.labelMedium.tabular(),
                fontWeight = if (leftWins) FontWeight.Bold else FontWeight.Medium,
                color = if (leftWins) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = displayLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = r?.let { "${NutritionAnalysisEngine.formatNum(it)}${metric.unit}" } ?: "—",
                style = MaterialTheme.typography.labelMedium.tabular(),
                fontWeight = if (rightWins) FontWeight.Bold else FontWeight.Medium,
                color = if (rightWins) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val reducedMotion = rememberReducedMotion()
        var barsGrown by remember(leftFrac, rightFrac) { mutableStateOf(reducedMotion) }
        LaunchedEffect(leftFrac, rightFrac, reducedMotion) { barsGrown = true }
        val animLeft by animateFloatAsState(
            targetValue = if (barsGrown) leftFrac else 0f,
            animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.gentleSpring(),
            label = "cmpLeft_${metric.label}"
        )
        val animRight by animateFloatAsState(
            targetValue = if (barsGrown) rightFrac else 0f,
            animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.gentleSpring(),
            label = "cmpRight_${metric.label}"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(topStart = 99.dp, bottomStart = 99.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (leftFrac > 0f && animLeft > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animLeft.coerceIn(0.05f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(topStart = 99.dp, bottomStart = 99.dp))
                            .background(leftColor)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(topEnd = 99.dp, bottomEnd = 99.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.CenterStart
            ) {
                if (rightFrac > 0f && animRight > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animRight.coerceIn(0.05f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(topEnd = 99.dp, bottomEnd = 99.dp))
                            .background(rightColor)
                    )
                }
            }
        }
    }
}
