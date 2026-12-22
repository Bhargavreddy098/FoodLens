package com.example.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.ForestDeep
import com.example.core.designsystem.ForestPrimary
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintPrimaryDark
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.NutriScoreA
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.domain.model.FoodProduct
import com.example.domain.model.ScanHistoryItem
import com.example.domain.nutrition.NutritionAnalysisEngine
import kotlin.math.roundToInt

private enum class DailyNutrientRing(val label: String) {
    PROTEIN("Protein"),
    FIBER("Fiber"),
    SUGAR("Sugar")
}

private enum class DailyHubTab(val label: String) {
    LOG("Today's Log"),
    TRENDS("Trends"),
    COACH("Coach")
}

/**
 * Stitch Screen 4b: 4b. Home — Daily Nutrition Hub (HomeAlt.html).
 * Botanical still-life hero with 3 interactive nutrient rings + inline detail drawer,
 * segmented Today's Log | Trends | Coach tabs, and real derived telemetry.
 */
internal fun LazyListScope.homeDailyHubItems(
    analytics: HomeAnalytics,
    cachedProducts: Map<String, FoodProduct>,
    onScanClick: () -> Unit,
    onInspectItem: (ScanHistoryItem) -> Unit,
    onProductClick: (String) -> Unit,
    onOpenDiscover: () -> Unit,
    onCompareClick: () -> Unit,
    onViewAllHistory: () -> Unit
) {
    item(key = "daily_hub_hero") {
        BotanicalMacroHeroCard(
            analytics = analytics,
            onScanClick = onScanClick,
            onProductClick = onProductClick,
            modifier = Modifier.staggeredEntrance(0)
        )
    }

    item(key = "daily_hub_tabs_and_panels") {
        DailyHubTabSection(
            analytics = analytics,
            cachedProducts = cachedProducts,
            onScanClick = onScanClick,
            onInspectItem = onInspectItem,
            onOpenDiscover = onOpenDiscover,
            onCompareClick = onCompareClick,
            onViewAllHistory = onViewAllHistory,
            modifier = Modifier.staggeredEntrance(1)
        )
    }
}

@Composable
private fun BotanicalMacroHeroCard(
    analytics: HomeAnalytics,
    onScanClick: () -> Unit,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    var selectedRing by remember { mutableStateOf(DailyNutrientRing.PROTEIN) }

    val heroBg = if (semantic.isDark) MaterialTheme.colorScheme.surface else ForestPrimary
    val heroBorder = if (semantic.isDark) semantic.subtleBorder else ForestPrimary
    val onHero = if (semantic.isDark) MaterialTheme.colorScheme.onSurface else Color.White
    val onHeroMuted = if (semantic.isDark) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MintSoft.copy(alpha = 0.9f)
    }

    val proteinVal = analytics.logProteinG
    val fiberVal = analytics.logFiberG
    val sugarVal = analytics.logSugarG

    val deltaBadge = when {
        analytics.logScore != null && analytics.avgScore != null && analytics.logIsToday -> {
            val diff = analytics.logScore - analytics.avgScore
            if (diff > 0) "+$diff vs avg" else if (diff < 0) "$diff vs avg" else "On avg"
        }
        analytics.logIsToday -> "Today"
        analytics.logItems.isNotEmpty() -> "Recent scans"
        else -> "Start today"
    }

    val drawerInfo = remember(selectedRing, analytics) {
        when (selectedRing) {
            DailyNutrientRing.PROTEIN -> {
                val rem = (TARGET_PROTEIN_G - proteinVal).coerceAtLeast(0.0)
                val title = "Protein · ${NutritionAnalysisEngine.formatNum(proteinVal)}g / ${TARGET_PROTEIN_G.roundToInt()}g target"
                val sub = when {
                    !analytics.hasNutritionData -> "Scan a food label to track protein intake"
                    rem <= 0.5 -> "Daily protein target reached from logged scans"
                    analytics.topProteinProduct != null ->
                        "${NutritionAnalysisEngine.formatNum(rem)}g remaining · Top: ${analytics.topProteinProduct.name}"
                    else -> "${NutritionAnalysisEngine.formatNum(rem)}g remaining toward daily target"
                }
                val actionLabel = if (analytics.topProteinProduct != null) "View pick" else "Scan food"
                val action = {
                    if (analytics.topProteinProduct != null) onProductClick(analytics.topProteinProduct.barcode)
                    else onScanClick()
                }
                Triple(title, sub, actionLabel to action)
            }
            DailyNutrientRing.FIBER -> {
                val rem = (TARGET_FIBER_G - fiberVal).coerceAtLeast(0.0)
                val title = "Dietary Fiber · ${NutritionAnalysisEngine.formatNum(fiberVal)}g / ${TARGET_FIBER_G.roundToInt()}g target"
                val sub = if (!analytics.hasNutritionData) {
                    "Scan foods to monitor daily fiber totals"
                } else if (rem <= 0.5) {
                    "Daily fiber goal reached"
                } else {
                    "${NutritionAnalysisEngine.formatNum(rem)}g remaining toward 30g goal"
                }
                Triple(title, sub, "Scan food" to onScanClick)
            }
            DailyNutrientRing.SUGAR -> {
                val title = "Sugars · ${NutritionAnalysisEngine.formatNum(sugarVal)}g / ${TARGET_SUGAR_LIMIT_G.roundToInt()}g limit"
                val sub = when {
                    !analytics.hasNutritionData -> "Scan foods to compare added & total sugars"
                    sugarVal <= TARGET_SUGAR_LIMIT_G -> "Within the 25g daily added-sugar guideline"
                    else -> "Above 25g limit — tap Compare to find lower-sugar swaps"
                }
                Triple(title, sub, "Scan food" to onScanClick)
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = heroBg,
        border = BorderStroke(0.5.dp, heroBorder),
        shadowElevation = 1.dp
    ) {
        Column {
            // Editorial botanical photo banner fading smoothly into forest/dark surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_hub_botanical),
                    contentDescription = "Fresh green figs, rosemary, olive oil, and whole almonds",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color.Transparent,
                                    0.35f to heroBg.copy(alpha = 0.35f),
                                    1f to heroBg
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DAILY NUTRITION HUB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.8.sp,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (semantic.isDark) MintAccent else MintSoft
                    )
                    Surface(
                        onClick = onScanClick,
                        shape = CircleShape,
                        color = MintAccent,
                        shadowElevation = 1.dp,
                        modifier = Modifier.testTag("home_scan_cta_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = ForestDeep,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Log Food",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestDeep
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Score headline row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = analytics.logScore?.toString() ?: "—",
                            style = MaterialTheme.typography.headlineLarge.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = onHero
                        )
                        Surface(
                            shape = CircleShape,
                            color = MintSoft
                        ) {
                            Text(
                                text = deltaBadge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ).tabular(),
                                color = ForestDeep
                            )
                        }
                    }
                    Text(
                        text = "Tap a ring",
                        style = MaterialTheme.typography.labelSmall,
                        color = onHeroMuted
                    )
                }

                // 3 Interactive Nutrient Rings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NutrientRingTile(
                        label = "Protein",
                        valueText = if (analytics.hasNutritionData) {
                            "${NutritionAnalysisEngine.formatNum(proteinVal)}g"
                        } else "—",
                        fraction = (proteinVal / TARGET_PROTEIN_G).toFloat(),
                        ringColor = MintAccent,
                        selected = selectedRing == DailyNutrientRing.PROTEIN,
                        onHeroColor = onHero,
                        trackColor = if (semantic.isDark) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            Color.White.copy(alpha = 0.2f)
                        },
                        onClick = {
                            if (selectedRing != DailyNutrientRing.PROTEIN) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedRing = DailyNutrientRing.PROTEIN
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    NutrientRingTile(
                        label = "Fiber",
                        valueText = if (analytics.hasNutritionData) {
                            "${NutritionAnalysisEngine.formatNum(fiberVal)}g"
                        } else "—",
                        fraction = (fiberVal / TARGET_FIBER_G).toFloat(),
                        ringColor = MintPrimaryDark,
                        selected = selectedRing == DailyNutrientRing.FIBER,
                        onHeroColor = onHero,
                        trackColor = if (semantic.isDark) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            Color.White.copy(alpha = 0.2f)
                        },
                        onClick = {
                            if (selectedRing != DailyNutrientRing.FIBER) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedRing = DailyNutrientRing.FIBER
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    NutrientRingTile(
                        label = "Sugar",
                        valueText = if (analytics.hasNutritionData) {
                            "${NutritionAnalysisEngine.formatNum(sugarVal)}g"
                        } else "—",
                        fraction = (sugarVal / TARGET_SUGAR_LIMIT_G).toFloat(),
                        ringColor = if (sugarVal > TARGET_SUGAR_LIMIT_G) Color(0xFFFBBF24) else MintAccent,
                        selected = selectedRing == DailyNutrientRing.SUGAR,
                        onHeroColor = onHero,
                        trackColor = if (semantic.isDark) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            Color.White.copy(alpha = 0.2f)
                        },
                        onClick = {
                            if (selectedRing != DailyNutrientRing.SUGAR) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedRing = DailyNutrientRing.SUGAR
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Inline Interactive Nutrient Detail Drawer
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (semantic.isDark) {
                        MaterialTheme.colorScheme.surfaceContainer
                    } else {
                        Color.White.copy(alpha = 0.11f)
                    },
                    border = BorderStroke(
                        0.5.dp,
                        if (semantic.isDark) semantic.subtleBorder else Color.White.copy(alpha = 0.16f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedContent(
                            targetState = drawerInfo.first to drawerInfo.second,
                            transitionSpec = {
                                if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                else fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                            },
                            modifier = Modifier.weight(1f),
                            label = "nutrientDetailDrawer"
                        ) { (title, sub) ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = onHero,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onHeroMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = drawerInfo.third.second,
                            shape = CircleShape,
                            color = MintSoft
                        ) {
                            Text(
                                text = drawerInfo.third.first,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = ForestDeep,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NutrientRingTile(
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
    var started by remember(fraction) { mutableStateOf(reducedMotion) }
    LaunchedEffect(fraction, reducedMotion) { started = true }
    val animFrac by animateFloatAsState(
        targetValue = if (started) fraction.coerceIn(0f, 1f) else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 650, easing = FoodLensMotion.StandardOutEasing),
        label = "hubRing_$label"
    )
    val tileBg by animateColorAsState(
        targetValue = when {
            semantic.isDark && selected -> MaterialTheme.colorScheme.surfaceContainer
            semantic.isDark -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
            selected -> Color.White.copy(alpha = 0.14f)
            else -> Color.White.copy(alpha = 0.06f)
        },
        animationSpec = if (reducedMotion) tween(0) else tween(180),
        label = "hubRingBg_$label"
    )

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = tileBg,
        border = BorderStroke(
            width = if (selected) 1.dp else 0.5.dp,
            color = if (selected) MintAccent.copy(alpha = 0.8f) else Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(48.dp)) {
                    val strokePx = 4.dp.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    if (animFrac > 0.01f) {
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animFrac,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ).tabular(),
                    color = onHeroColor,
                    maxLines = 1
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = onHeroColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DailyHubTabSection(
    analytics: HomeAnalytics,
    cachedProducts: Map<String, FoodProduct>,
    onScanClick: () -> Unit,
    onInspectItem: (ScanHistoryItem) -> Unit,
    onOpenDiscover: () -> Unit,
    onCompareClick: () -> Unit,
    onViewAllHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    var activeTab by remember { mutableStateOf(DailyHubTab.LOG) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Segmented Pill Tabs (Today's Log | Trends | Coach)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            color = semantic.surfaceLow,
            border = BorderStroke(0.5.dp, semantic.subtleBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DailyHubTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val interaction = remember { MutableInteractionSource() }
                    val bg by animateColorAsState(
                        targetValue = if (selected) {
                            if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface
                        } else Color.Transparent,
                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                        label = "dailyTabBg_${tab.name}"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                        label = "dailyTabFg_${tab.name}"
                    )
                    Surface(
                        onClick = {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeTab = tab
                            }
                        },
                        interactionSource = interaction,
                        modifier = Modifier
                            .weight(1f)
                            .pressScale(interaction, pressedScale = 0.96f),
                        shape = CircleShape,
                        color = bg,
                        shadowElevation = if (selected) 1.dp else 0.dp
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                else fadeIn(tween(200)) togetherWith fadeOut(tween(140))
            },
            label = "dailyHubPanel"
        ) { tab ->
            when (tab) {
                DailyHubTab.LOG -> LoggedFoodsPanel(
                    analytics = analytics,
                    cachedProducts = cachedProducts,
                    onScanClick = onScanClick,
                    onInspectItem = onInspectItem,
                    onViewAllHistory = onViewAllHistory
                )
                DailyHubTab.TRENDS -> WeeklyTrendsPanel(analytics = analytics)
                DailyHubTab.COACH -> CoachPanel(
                    analytics = analytics,
                    onOpenDiscover = onOpenDiscover,
                    onCompareClick = onCompareClick
                )
            }
        }
    }
}

@Composable
private fun LoggedFoodsPanel(
    analytics: HomeAnalytics,
    cachedProducts: Map<String, FoodProduct>,
    onScanClick: () -> Unit,
    onInspectItem: (ScanHistoryItem) -> Unit,
    onViewAllHistory: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (analytics.logIsToday) "Logged Foods" else "Recent Scans",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (analytics.logItems.isNotEmpty()) {
                val meta = buildString {
                    append("${analytics.logItems.size} item${if (analytics.logItems.size == 1) "" else "s"}")
                    analytics.logCalories?.let { append(" · $it kcal") }
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace
                    ).tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable(onClick = onViewAllHistory)
                )
            }
        }

        if (analytics.logItems.isEmpty()) {
            FoodLensCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Nothing logged yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap Log Food to scan a barcode and see your daily protein, fiber, and sugar rings fill in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = onScanClick, shape = CircleShape) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log a food")
                    }
                }
            }
        } else {
            GroupedListSection {
                analytics.logItems.forEachIndexed { idx, item ->
                    val cached = cachedProducts[item.barcode]
                    val meta = buildString {
                        cached?.let { p ->
                            val facts = p.nutritionPerServing ?: p.nutritionPer100
                            facts.energyKcal?.let { append("${it.roundToInt()} kcal") }
                            when {
                                facts.proteinG != null && facts.proteinG >= 4.0 -> {
                                    if (isNotEmpty()) append(" · ")
                                    append("${NutritionAnalysisEngine.formatNum(facts.proteinG)}g protein")
                                }
                                facts.fiberG != null && facts.fiberG >= 3.0 -> {
                                    if (isNotEmpty()) append(" · ")
                                    append("${NutritionAnalysisEngine.formatNum(facts.fiberG)}g fiber")
                                }
                                p.novaGroup != null -> {
                                    if (isNotEmpty()) append(" · ")
                                    append("NOVA ${p.novaGroup}")
                                }
                            }
                        }
                        if (isEmpty()) {
                            append(item.brand?.takeIf { it.isNotBlank() } ?: "Tap to inspect")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onInspectItem(item) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProductThumbnail(
                            imageUrl = item.imageUrl,
                            contentDescription = item.productName,
                            size = 44.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.productName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GradeScorePill(
                                    grade = item.nutriScoreGrade,
                                    score = null,
                                    showScore = false
                                )
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp
                                    ).tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = shortClockTime(item.scannedAtEpochMs),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ).tabular(),
                            color = if (idx == 0 && analytics.logIsToday) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    if (idx < analytics.logItems.lastIndex) {
                        GroupedDivider(startIndent = 68.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyTrendsPanel(analytics: HomeAnalytics) {
    val semantic = LocalFoodLensColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, semantic.subtleBorder)
    ) {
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
                    text = "7-Day Macro Consistency",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (analytics.consistencyPct != null) {
                        "${analytics.consistencyPct}% on target"
                    } else {
                        "No data yet"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    ).tabular(),
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            MacroConsistencyBar(
                label = "Protein Avg",
                valueText = analytics.weekAvgProteinG?.let {
                    "${NutritionAnalysisEngine.formatNum(it)}g / ${TARGET_PROTEIN_G.roundToInt()}g"
                } ?: "— / ${TARGET_PROTEIN_G.roundToInt()}g",
                fraction = ((analytics.weekAvgProteinG ?: 0.0) / TARGET_PROTEIN_G).toFloat(),
                color = MaterialTheme.colorScheme.secondary
            )
            MacroConsistencyBar(
                label = "Fiber Avg",
                valueText = analytics.weekAvgFiberG?.let {
                    "${NutritionAnalysisEngine.formatNum(it)}g / ${TARGET_FIBER_G.roundToInt()}g"
                } ?: "— / ${TARGET_FIBER_G.roundToInt()}g",
                fraction = ((analytics.weekAvgFiberG ?: 0.0) / TARGET_FIBER_G).toFloat(),
                color = MaterialTheme.colorScheme.primary
            )
            MacroConsistencyBar(
                label = "Sugars",
                valueText = analytics.weekAvgSugarG?.let {
                    "${NutritionAnalysisEngine.formatNum(it)}g / ${TARGET_SUGAR_LIMIT_G.roundToInt()}g max"
                } ?: "— / ${TARGET_SUGAR_LIMIT_G.roundToInt()}g max",
                fraction = ((analytics.weekAvgSugarG ?: 0.0) / TARGET_SUGAR_LIMIT_G).toFloat(),
                color = if ((analytics.weekAvgSugarG ?: 0.0) > TARGET_SUGAR_LIMIT_G) {
                    semantic.warning
                } else {
                    NutriScoreA
                }
            )
        }
    }
}

@Composable
private fun MacroConsistencyBar(
    label: String,
    valueText: String,
    fraction: Float,
    color: Color
) {
    val reducedMotion = rememberReducedMotion()
    var started by remember(fraction) { mutableStateOf(reducedMotion) }
    LaunchedEffect(fraction, reducedMotion) { started = true }
    val animFrac by animateFloatAsState(
        targetValue = if (started) fraction.coerceIn(0f, 1f) else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 650, easing = FoodLensMotion.StandardOutEasing),
        label = "consistency_$label"
    )

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace).tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            if (animFrac > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animFrac)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Composable
private fun CoachPanel(
    analytics: HomeAnalytics,
    onOpenDiscover: () -> Unit,
    onCompareClick: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, semantic.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "FoodLens Nutrition Coach",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = analytics.coachHeadline,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = analytics.coachBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onOpenDiscover,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Explore",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Surface(
                    onClick = onCompareClick,
                    shape = CircleShape,
                    color = semantic.surfaceLow,
                    border = BorderStroke(0.5.dp, semantic.subtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CompareArrows,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Compare",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
