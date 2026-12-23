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
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.core.designsystem.AnimatedScoreNumeral
import com.example.core.designsystem.BreathingIconBadge
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.InteractiveScannerIllustration
import com.example.core.designsystem.TonalIconBadge
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.ForestDeep
import com.example.core.designsystem.ForestPrimary
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.IconAmber
import com.example.core.designsystem.IconBlue
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.IconPurple
import com.example.core.designsystem.IconSky
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintPrimaryDark
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.NutriScoreA
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.TagAmberBg
import com.example.core.designsystem.TagBlueBg
import com.example.core.designsystem.TagCyanBg
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.TagPurpleBg
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.domain.model.FoodProduct
import com.example.domain.model.ScanHistoryItem
import com.example.domain.nutrition.NutritionAnalysisEngine
import kotlin.math.roundToInt

private enum class DailyNutrientRing(val label: String, val icon: ImageVector) {
    PROTEIN("Protein", Icons.Outlined.FitnessCenter),
    FIBER("Fiber", Icons.Outlined.Eco),
    SUGAR("Sugar", Icons.Outlined.WaterDrop)
}

private enum class DailyHubTab(val label: String, val icon: ImageVector) {
    LOG("Today's Log", Icons.Outlined.Inventory2),
    TRENDS("Trends", Icons.Outlined.Verified),
    COACH("Coach", Icons.Outlined.AutoAwesome)
}

/**
 * Stitch Screen 4b: 4b. Home — Daily Nutrition Hub, elevated with interactive aura rings,
 * counting display numerals, dual-tone icon badges, bespoke scanner illustration,
 * and refined typography hierarchy.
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
                val title = "Protein · ${NutritionAnalysisEngine.formatNum(proteinVal)}g / ${TARGET_PROTEIN_G.roundToInt()}g"
                val sub = when {
                    !analytics.hasNutritionData -> "Scan a food label to track protein intake"
                    rem <= 0.5 -> "Daily protein target reached from logged scans"
                    analytics.topProteinProduct != null ->
                        "${NutritionAnalysisEngine.formatNum(rem)}g left · Top: ${analytics.topProteinProduct.name}"
                    else -> "${NutritionAnalysisEngine.formatNum(rem)}g remaining toward daily target"
                }
                val actionLabel = if (analytics.topProteinProduct != null) "View pick" else "Scan"
                val action = {
                    if (analytics.topProteinProduct != null) onProductClick(analytics.topProteinProduct.barcode)
                    else onScanClick()
                }
                Triple(title, sub, actionLabel to action)
            }
            DailyNutrientRing.FIBER -> {
                val rem = (TARGET_FIBER_G - fiberVal).coerceAtLeast(0.0)
                val title = "Dietary Fiber · ${NutritionAnalysisEngine.formatNum(fiberVal)}g / ${TARGET_FIBER_G.roundToInt()}g"
                val sub = if (!analytics.hasNutritionData) {
                    "Scan foods to monitor daily fiber totals"
                } else if (rem <= 0.5) {
                    "Daily fiber goal reached"
                } else {
                    "${NutritionAnalysisEngine.formatNum(rem)}g remaining toward 30g goal"
                }
                Triple(title, sub, "Scan" to onScanClick)
            }
            DailyNutrientRing.SUGAR -> {
                val title = "Sugars · ${NutritionAnalysisEngine.formatNum(sugarVal)}g / ${TARGET_SUGAR_LIMIT_G.roundToInt()}g max"
                val sub = when {
                    !analytics.hasNutritionData -> "Scan foods to compare added & total sugars"
                    sugarVal <= TARGET_SUGAR_LIMIT_G -> "Within the 25g daily added-sugar guideline"
                    else -> "Above 25g limit — tap Compare for lower-sugar swaps"
                }
                Triple(title, sub, "Scan" to onScanClick)
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = heroBg,
        border = BorderStroke(0.5.dp, heroBorder),
        shadowElevation = 1.5.dp
    ) {
        Box {
            // Subtle ambient radial glow in the lower corner
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = MintAccent.copy(alpha = if (semantic.isDark) 0.06f else 0.10f),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.15f, size.height * 0.85f)
                )
            }
            Column {
                // Editorial botanical photo banner fading smoothly into forest/dark surface
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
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
                                        0.32f to heroBg.copy(alpha = 0.35f),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MintAccent)
                            )
                            Text(
                                text = "DAILY NUTRITION HUB",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 0.9.sp,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (semantic.isDark) MintAccent else MintSoft
                            )
                        }
                        Surface(
                            onClick = onScanClick,
                            shape = CircleShape,
                            color = MintAccent,
                            shadowElevation = 2.dp,
                            modifier = Modifier.testTag("home_scan_cta_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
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
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ForestDeep
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Animated counting headline score row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnimatedScoreNumeral(
                                targetScore = analytics.logScore,
                                color = onHero
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Surface(
                                    shape = CircleShape,
                                    color = MintSoft
                                ) {
                                    Text(
                                        text = deltaBadge,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.5.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        ).tabular(),
                                        color = ForestDeep
                                    )
                                }
                                Text(
                                    text = "Daily quality score",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = onHeroMuted
                                )
                            }
                        }
                        Text(
                            text = "Tap ring",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            ),
                            color = onHeroMuted
                        )
                    }

                    // 3 Interactive Aura Nutrient Rings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val trackColor = if (semantic.isDark) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            Color.White.copy(alpha = 0.2f)
                        }
                        InteractiveMacroAuraRing(
                            label = "Protein",
                            valueText = if (analytics.hasNutritionData) {
                                "${NutritionAnalysisEngine.formatNum(proteinVal)}g"
                            } else "—",
                            fraction = (proteinVal / TARGET_PROTEIN_G).toFloat(),
                            ringColor = MintAccent,
                            selected = selectedRing == DailyNutrientRing.PROTEIN,
                            onHeroColor = onHero,
                            trackColor = trackColor,
                            onClick = {
                                if (selectedRing != DailyNutrientRing.PROTEIN) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedRing = DailyNutrientRing.PROTEIN
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        InteractiveMacroAuraRing(
                            label = "Fiber",
                            valueText = if (analytics.hasNutritionData) {
                                "${NutritionAnalysisEngine.formatNum(fiberVal)}g"
                            } else "—",
                            fraction = (fiberVal / TARGET_FIBER_G).toFloat(),
                            ringColor = MintPrimaryDark,
                            selected = selectedRing == DailyNutrientRing.FIBER,
                            onHeroColor = onHero,
                            trackColor = trackColor,
                            onClick = {
                                if (selectedRing != DailyNutrientRing.FIBER) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedRing = DailyNutrientRing.FIBER
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        InteractiveMacroAuraRing(
                            label = "Sugar",
                            valueText = if (analytics.hasNutritionData) {
                                "${NutritionAnalysisEngine.formatNum(sugarVal)}g"
                            } else "—",
                            fraction = (sugarVal / TARGET_SUGAR_LIMIT_G).toFloat(),
                            ringColor = if (sugarVal > TARGET_SUGAR_LIMIT_G) Color(0xFFFBBF24) else Color(0xFF7DD3FC),
                            selected = selectedRing == DailyNutrientRing.SUGAR,
                            onHeroColor = onHero,
                            trackColor = trackColor,
                            onClick = {
                                if (selectedRing != DailyNutrientRing.SUGAR) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedRing = DailyNutrientRing.SUGAR
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Inline Interactive Nutrient Detail Drawer with matching ring icon
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = if (semantic.isDark) {
                            MaterialTheme.colorScheme.surfaceContainer
                        } else {
                            Color.White.copy(alpha = 0.12f)
                        },
                        border = BorderStroke(
                            0.5.dp,
                            if (semantic.isDark) semantic.subtleBorder else Color.White.copy(alpha = 0.18f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = RoundedCornerShape(9.dp),
                                color = if (semantic.isDark) MintAccent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.18f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = selectedRing.icon,
                                        contentDescription = null,
                                        tint = MintAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            AnimatedContent(
                                targetState = drawerInfo.first to drawerInfo.second,
                                transitionSpec = {
                                    if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    else fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                },
                                modifier = Modifier.weight(1f),
                                label = "nutrientDetailDrawer"
                            ) { (title, sub) ->
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ).tabular(),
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
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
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
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                        label = "dailyTabIcon_${tab.name}"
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
                        shadowElevation = if (selected) 1.5.dp else 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = fg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                style = MaterialTheme.typography.titleLarge.copy(
                    letterSpacing = (-0.4).sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (analytics.logItems.isNotEmpty()) {
                val meta = buildString {
                    append("${analytics.logItems.size} item${if (analytics.logItems.size == 1) "" else "s"}")
                    analytics.logCalories?.let { append(" · $it kcal") }
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onViewAllHistory)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp
                        ).tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (analytics.logItems.isEmpty()) {
            FoodLensCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InteractiveScannerIllustration(onTap = onScanClick)
                    Text(
                        text = "Nothing logged yet",
                        style = MaterialTheme.typography.titleLarge.copy(
                            letterSpacing = (-0.35).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Scan a barcode to fill your daily protein, fiber, and sugar rings with real label data.",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onScanClick,
                        shape = CircleShape,
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log a food", fontWeight = FontWeight.SemiBold)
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
                            size = 46.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.productName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.15).sp
                                ),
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
                                fontSize = 10.5.sp
                            ).tabular(),
                            color = if (idx == 0 && analytics.logIsToday) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    if (idx < analytics.logItems.lastIndex) {
                        GroupedDivider(startIndent = 70.dp)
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
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, semantic.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "7-Day Macro Balance",
                    style = MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = (-0.25).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (analytics.consistencyPct != null) {
                            "${analytics.consistencyPct}% on target"
                        } else {
                            "No data yet"
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.5.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ).tabular(),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            MacroConsistencyRow(
                icon = Icons.Outlined.FitnessCenter,
                iconTint = IconEmerald,
                lightBg = TagGreenBg,
                label = "Protein Avg",
                valueText = analytics.weekAvgProteinG?.let {
                    "${NutritionAnalysisEngine.formatNum(it)}g / ${TARGET_PROTEIN_G.roundToInt()}g"
                } ?: "— / ${TARGET_PROTEIN_G.roundToInt()}g",
                fraction = ((analytics.weekAvgProteinG ?: 0.0) / TARGET_PROTEIN_G).toFloat(),
                color = MaterialTheme.colorScheme.secondary
            )
            MacroConsistencyRow(
                icon = Icons.Outlined.Eco,
                iconTint = IconBlue,
                lightBg = TagBlueBg,
                label = "Fiber Avg",
                valueText = analytics.weekAvgFiberG?.let {
                    "${NutritionAnalysisEngine.formatNum(it)}g / ${TARGET_FIBER_G.roundToInt()}g"
                } ?: "— / ${TARGET_FIBER_G.roundToInt()}g",
                fraction = ((analytics.weekAvgFiberG ?: 0.0) / TARGET_FIBER_G).toFloat(),
                color = IconBlue
            )
            MacroConsistencyRow(
                icon = Icons.Outlined.WaterDrop,
                iconTint = IconAmber,
                lightBg = TagAmberBg,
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
private fun MacroConsistencyRow(
    icon: ImageVector,
    iconTint: Color,
    lightBg: Color,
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
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 680, easing = FoodLensMotion.StandardOutEasing),
        label = "consistency_$label"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TonalIconBadge(
            icon = icon,
            tint = iconTint,
            lightContainer = lightBg,
            size = 34.dp,
            iconSize = 17.dp,
            cornerRadius = 10.dp
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp
                    ).tabular(),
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
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, semantic.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                BreathingIconBadge(
                    icon = Icons.Outlined.AutoAwesome,
                    tint = IconPurple,
                    lightContainer = TagPurpleBg,
                    size = 40.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "SMART SUMMARY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.85.sp,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = IconPurple
                    )
                    Text(
                        text = "FoodLens Nutrition Coach",
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = (-0.25).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Text(
                text = analytics.coachHeadline,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = analytics.coachBody,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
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
                        TonalIconBadge(
                            icon = Icons.Outlined.Explore,
                            tint = IconSky,
                            lightContainer = TagCyanBg,
                            size = 22.dp,
                            iconSize = 13.dp,
                            cornerRadius = 7.dp
                        )
                        Text(
                            text = "Explore",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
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
                        TonalIconBadge(
                            icon = Icons.Outlined.CompareArrows,
                            tint = IconEmerald,
                            lightContainer = TagGreenBg,
                            size = 22.dp,
                            iconSize = 13.dp,
                            cornerRadius = 7.dp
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
