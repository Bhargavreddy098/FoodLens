package com.example.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.common.UiState
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.FoodLensScoreRing
import com.example.core.designsystem.ForestDeep
import com.example.core.designsystem.ForestPrimary
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.PulsingDotsIndicator
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.domain.model.FoodProduct
import com.example.domain.model.ScanHistoryItem
import com.example.domain.nutrition.NutritionAnalysisEngine
import kotlinx.coroutines.delay

private enum class HeroLensMode(val label: String) {
    READINESS("Readiness"),
    NOVA("Clean NOVA"),
    ALLERGENS("Allergens")
}

/**
 * Stitch Screen 4: 4. Home & Scan History (Home.html).
 * Culinary editorial photo hero + lens switcher, tappable 7-day trend bars,
 * asymmetric Quick Scan & Pantry cards, quick utilities, search + filters,
 * and tappable Recent Scans rows opening the Quick-Inspect bottom sheet.
 */
internal fun LazyListScope.homeEditorialItems(
    analytics: HomeAnalytics,
    searchQuery: String,
    searchState: UiState<List<FoodProduct>>,
    recentItems: List<ScanHistoryItem>,
    filteredRecents: List<ScanHistoryItem>,
    activeFilter: HomeHistoryFilter,
    cachedProducts: Map<String, FoodProduct>,
    tipText: String,
    onFilterChange: (HomeHistoryFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onScanClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onInspectItem: (ScanHistoryItem) -> Unit,
    onOpenDiscover: () -> Unit,
    onViewAllHistory: () -> Unit,
    onViewAllFavorites: () -> Unit,
    onManualBarcodeClick: () -> Unit
) {
    // 1. Culinary Hero Composition + Animated Readiness Ring + Lens Switcher
    item(key = "editorial_hero") {
        CulinaryHeroCard(
            analytics = analytics,
            onHeroClick = onScanClick,
            modifier = Modifier.staggeredEntrance(0)
        )
    }

    // 2. Interactive Weekly Scan Quality Trend
    item(key = "editorial_weekly_trend") {
        InteractiveWeeklyTrendCard(
            analytics = analytics,
            modifier = Modifier.staggeredEntrance(1)
        )
    }

    // 3. Asymmetric Quick Actions (Quick Scan + Pantry) + Utility chips
    item(key = "editorial_quick_actions") {
        Column(
            modifier = Modifier.staggeredEntrance(2),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val scanInteraction = remember { MutableInteractionSource() }
                val semantic = LocalFoodLensColors.current
                Surface(
                    onClick = onScanClick,
                    interactionSource = scanInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .pressScale(scanInteraction, pressedScale = 0.97f)
                        .testTag("home_scan_cta_button"),
                    shape = RoundedCornerShape(20.dp),
                    color = if (semantic.isDark) MaterialTheme.colorScheme.surface else ForestPrimary,
                    border = BorderStroke(
                        0.75.dp,
                        if (semantic.isDark) MintAccent.copy(alpha = 0.65f) else ForestPrimary
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MintAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.QrCodeScanner,
                                    contentDescription = null,
                                    tint = ForestDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "CameraX",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = if (semantic.isDark) MintAccent else MintSoft
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Quick Scan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Barcode or label",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (semantic.isDark) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MintSoft.copy(alpha = 0.9f)
                                }
                            )
                        }
                    }
                }

                val pantryInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onViewAllHistory,
                    interactionSource = pantryInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .pressScale(pantryInteraction, pressedScale = 0.97f),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, semantic.subtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Inventory2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "${analytics.totalScans} item${if (analytics.totalScans == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace
                                ).tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Pantry",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (analytics.totalScans > 0) {
                                    "${analytics.goodCount} Grade A/B"
                                } else {
                                    "Your scan archive"
                                },
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorialUtilityChip(
                    icon = Icons.Outlined.Explore,
                    label = "Explore",
                    onClick = onOpenDiscover,
                    modifier = Modifier.weight(1f)
                )
                EditorialUtilityChip(
                    icon = Icons.Outlined.BookmarkBorder,
                    label = "Saved",
                    onClick = onViewAllFavorites,
                    modifier = Modifier.weight(1f)
                )
                EditorialUtilityChip(
                    icon = Icons.Outlined.QrCode2,
                    label = "Type code",
                    onClick = onManualBarcodeClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_manual_barcode_button")
                )
            }
        }
    }

    // 4. Pill Search Field & Filter Chips
    item(key = "editorial_search_filters") {
        val semantic = LocalFoodLensColors.current
        val haptic = LocalHapticFeedback.current
        val reducedMotion = rememberReducedMotion()
        Column(
            modifier = Modifier.staggeredEntrance(3),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input"),
                placeholder = {
                    Text(
                        text = "Search foods, brands, or barcode…",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_close),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = semantic.subtleBorder
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeHistoryFilter.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    val chipInteraction = remember { MutableInteractionSource() }
                    val chipBg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                        label = "edChipBg_${filter.name}"
                    )
                    val chipFg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                        label = "edChipFg_${filter.name}"
                    )
                    Surface(
                        onClick = {
                            if (activeFilter != filter) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onFilterChange(filter)
                            }
                        },
                        interactionSource = chipInteraction,
                        modifier = Modifier.pressScale(chipInteraction, pressedScale = 0.94f),
                        shape = CircleShape,
                        color = chipBg,
                        border = if (selected) null else BorderStroke(0.5.dp, semantic.subtleBorder)
                    ) {
                        Text(
                            text = filter.label,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = chipFg
                        )
                    }
                }
            }
        }
    }

    // Online search results when typing >= 2 characters
    if (searchQuery.trim().length >= 2) {
        when (searchState) {
            is UiState.Loading -> item(key = "editorial_search_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PulsingDotsIndicator(
                        color = MaterialTheme.colorScheme.secondary,
                        dotSize = 7.dp,
                        spacing = 6.dp
                    )
                }
            }
            is UiState.Error -> item(key = "editorial_search_error") {
                FoodLensCard {
                    Text(
                        text = searchState.message,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is UiState.Success -> {
                if (searchState.data.isNotEmpty()) {
                    item(key = "editorial_search_results") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EyebrowLabel(
                                text = "Search results",
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            GroupedListSection {
                                searchState.data.forEachIndexed { idx, product ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onProductClick(product.barcode) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ProductThumbnail(product.imageUrl, product.name, size = 44.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = product.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = listOfNotNull(product.brand, product.quantityText)
                                                    .joinToString(" · "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        GradeScorePill(
                                            grade = product.nutriScoreGrade,
                                            score = NutritionAnalysisEngine.computeFoodLensScore(product).score
                                        )
                                    }
                                    if (idx < searchState.data.lastIndex) {
                                        GroupedDivider(startIndent = 68.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            UiState.Idle -> Unit
        }
    }

    // 5. Recent Scans Header + Tappable Stitch Rows (opening Quick-Inspect Sheet)
    item(key = "editorial_recents_header") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Scans",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (recentItems.isNotEmpty()) {
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.clickable(onClick = onViewAllHistory)
                )
            }
        }
    }

    if (recentItems.isEmpty()) {
        item(key = "editorial_recents_empty") {
            FoodLensCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_scan),
                        contentDescription = "Scan your first food",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(112.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Text(
                        text = "No scans yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Scan any food package to see its simple score, ingredients, and better swaps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Button(onClick = onScanClick, shape = CircleShape) {
                        Icon(
                            Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan a food")
                    }
                }
            }
        }
    } else if (filteredRecents.isEmpty()) {
        item(key = "editorial_recents_filtered_empty") {
            FoodLensCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Outlined.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "No matching scans",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Try another word or clear your filter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        onClick = {
                            onSearchQueryChange("")
                            onFilterChange(HomeHistoryFilter.ALL)
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Clear filters",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    } else {
        val preview = filteredRecents.take(6)
        item(key = "editorial_recents_list") {
            GroupedListSection(modifier = Modifier.staggeredEntrance(4)) {
                preview.forEachIndexed { idx, item ->
                    val cached = cachedProducts[item.barcode]
                    val score = cached?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
                        ?: gradeFallbackScore(item.nutriScoreGrade)
                    val monoMeta = buildString {
                        cached?.let { p ->
                            val facts = p.nutritionPerServing ?: p.nutritionPer100
                            facts.proteinG?.let { append("${NutritionAnalysisEngine.formatNum(it)}g protein") }
                            p.novaGroup?.let {
                                if (isNotEmpty()) append(" · ")
                                append("NOVA $it")
                            }
                        }
                        if (isEmpty()) {
                            item.brand?.takeIf { it.isNotBlank() }?.let { append(it) }
                            if (isNotEmpty()) append(" · ")
                            append(friendlyTimestamp(item.scannedAtEpochMs))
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
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.productName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = monoMeta,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                ).tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        GradeScorePill(grade = item.nutriScoreGrade, score = score)
                    }
                    if (idx < preview.lastIndex) {
                        GroupedDivider(startIndent = 68.dp)
                    }
                }
            }
        }
    }

    // Helpful plain tip card
    item(key = "editorial_tip") {
        val semantic = LocalFoodLensColors.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(semantic.amberContainer.copy(alpha = if (semantic.isDark) 0.55f else 0.7f))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Lightbulb,
                contentDescription = null,
                tint = semantic.amber,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(17.dp)
            )
            Text(
                text = tipText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CulinaryHeroCard(
    analytics: HomeAnalytics,
    onHeroClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    var activeLens by remember { mutableStateOf(HeroLensMode.READINESS) }
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()

    val (eyebrow, title, subtitle, ringScore) = remember(activeLens, analytics) {
        when (activeLens) {
            HeroLensMode.READINESS -> HeroReadout(
                eyebrow = "WEEKLY READINESS",
                title = if (analytics.avgScore != null) "${analytics.avgScore} Avg Score" else "Ready to scan",
                subtitle = if (analytics.totalScans > 0) {
                    "${analytics.goodCount} of ${analytics.totalScans} scans Grade A/B"
                } else {
                    "Tap to scan your first food package"
                },
                score = analytics.avgScore
            )
            HeroLensMode.NOVA -> HeroReadout(
                eyebrow = "MINIMAL PROCESSING",
                title = if (analytics.cleanNovaPct != null) {
                    "${analytics.cleanNovaPct}% Clean NOVA"
                } else {
                    "NOVA Pending"
                },
                subtitle = if (analytics.knownNovaCount > 0) {
                    "${analytics.cleanNovaCount} of ${analytics.knownNovaCount} whole or lightly processed"
                } else {
                    "Scan foods to track processing levels"
                },
                score = analytics.cleanNovaPct
            )
            HeroLensMode.ALLERGENS -> HeroReadout(
                eyebrow = "ALLERGEN SHIELD",
                title = if (analytics.totalScans > 0) {
                    "${analytics.allergenSafePct}% Safe"
                } else {
                    "Shield Active"
                },
                subtitle = if (analytics.allergenConflictCount == 0) {
                    "0 flagged ingredient conflicts found"
                } else {
                    "${analytics.allergenConflictCount} product${if (analytics.allergenConflictCount == 1) "" else "s"} flagged"
                },
                score = if (analytics.totalScans > 0) analytics.allergenSafePct else null
            )
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, semantic.subtleBorder),
        shadowElevation = 1.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(192.dp)
                    .clickable(onClick = onHeroClick)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_hero_culinary),
                    contentDescription = "Fresh avocado, microgreens, almonds, and blueberries",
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
                                    0.42f to Color(0x66070A08),
                                    1f to Color(0xF2070A08)
                                )
                            )
                        )
                )

                // Top-left editorial guardrail pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                        Text(
                            text = analytics.guardrailLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }

                // Bottom hero readout + glass score ring
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    AnimatedContent(
                        targetState = Triple(eyebrow, title, subtitle),
                        transitionSpec = {
                            if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            else fadeIn(tween(220)) togetherWith fadeOut(tween(140))
                        },
                        modifier = Modifier.weight(1f),
                        label = "heroLensText"
                    ) { (eb, tt, sub) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = eb,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 0.7.sp,
                                    fontSize = 10.sp
                                ),
                                color = MintSoft,
                                maxLines = 1
                            )
                            Text(
                                text = tt,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color(0xBF070A08))
                            .border(0.75.dp, Color.White.copy(alpha = 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        FoodLensScoreRing(
                            score = ringScore,
                            label = "—",
                            size = 56.dp,
                            strokeWidth = 4.dp,
                            showCaption = false,
                            ringColor = MintAccent,
                            trackColorOverride = Color.White.copy(alpha = 0.22f),
                            valueColorOverride = Color.White,
                            tapToReplay = false
                        )
                    }
                }
            }

            // Interactive Lens Switcher Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HeroLensMode.entries.forEach { mode ->
                    val selected = activeLens == mode
                    val interaction = remember { MutableInteractionSource() }
                    val bg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            semantic.surfaceLow
                        },
                        animationSpec = if (reducedMotion) tween(0) else tween(180),
                        label = "heroTabBg_${mode.name}"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = if (reducedMotion) tween(0) else tween(180),
                        label = "heroTabFg_${mode.name}"
                    )
                    Surface(
                        onClick = {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeLens = mode
                            }
                        },
                        interactionSource = interaction,
                        modifier = Modifier
                            .weight(1f)
                            .pressScale(interaction, pressedScale = 0.95f),
                        shape = CircleShape,
                        color = bg
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class HeroReadout(
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val score: Int?
)

@Composable
private fun InteractiveWeeklyTrendCard(
    analytics: HomeAnalytics,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    var selectedIdx by remember(analytics.defaultDayIndex) { mutableIntStateOf(analytics.defaultDayIndex) }
    val selectedDay = analytics.dayStats.getOrElse(selectedIdx) { analytics.dayStats.last() }
    val readout = if (selectedDay.scanCount > 0) {
        buildString {
            append(selectedDay.dayShort)
            selectedDay.avgScore?.let { append(" · $it avg") }
            append(" · ${selectedDay.scanCount} scan${if (selectedDay.scanCount == 1) "" else "s"}")
        }
    } else {
        "${selectedDay.dayShort} · No scans yet"
    }
    val badgeText = when {
        analytics.prevAvgDeltaPct != null && analytics.prevAvgDeltaPct > 0 -> "+${analytics.prevAvgDeltaPct}%"
        analytics.prevAvgDeltaPct != null && analytics.prevAvgDeltaPct < 0 -> "${analytics.prevAvgDeltaPct}%"
        analytics.totalScans > 0 -> "This week"
        else -> "7 days"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, semantic.subtleBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Weekly Trend",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = readout,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace
                        ).tabular(),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        ).tabular(),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                analytics.dayStats.forEachIndexed { idx, stat ->
                    val isSelected = idx == selectedIdx
                    var barGrown by remember(stat.heightFrac) { mutableStateOf(reducedMotion) }
                    LaunchedEffect(stat.heightFrac, reducedMotion) {
                        if (reducedMotion) {
                            barGrown = true
                        } else {
                            delay(90L + idx * 45L)
                            barGrown = true
                        }
                    }
                    val animFrac by animateFloatAsState(
                        targetValue = if (barGrown) stat.heightFrac else 0.10f,
                        animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.gentleSpring(),
                        label = "trendBar_$idx"
                    )
                    val barColor by animateColorAsState(
                        targetValue = when {
                            isSelected -> if (semantic.isDark) MintAccent else ForestPrimary
                            stat.scanCount > 0 -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.48f)
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                        label = "trendBarColor_$idx"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                if (selectedIdx != idx) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedIdx = idx
                                }
                            },
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((68 * animFrac.coerceIn(0.10f, 1f)).dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(barColor)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stat.dayInitial,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) {
                                if (semantic.isDark) MintAccent else ForestPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialUtilityChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = modifier.pressScale(interactionSource, pressedScale = 0.94f),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, LocalFoodLensColors.current.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
