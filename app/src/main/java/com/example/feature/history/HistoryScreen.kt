package com.example.feature.history

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.EmptySearchIllustration
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensHaptics
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.HeaderCircleButton
import com.example.core.designsystem.InteractiveScannerIllustration
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MonoTelemetryStyle
import com.example.core.designsystem.NovaBadge
import com.example.core.designsystem.NutriScoreBadge
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.SoftTagPill
import com.example.core.designsystem.TagCyanBg
import com.example.core.designsystem.TagCyanFg
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.TagGreenFg
import com.example.core.designsystem.ThemeToggleButton
import com.example.core.designsystem.nutriScoreColor
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.ScanHistoryItem
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.nutrition.NutritionAnalysisEngine
import java.util.Locale

private enum class DirectoryChip(val key: String, val label: String) {
    ALL("all", "All"),
    GRADE_AB("grade_ab", "Grade A/B"),
    WHOLE_FOOD("whole_food", "Whole food"),
    HIGH_PROTEIN("high_protein", "More protein"),
    LOW_SUGAR("low_sugar", "Less sugar"),
    SAFE("safe", "Safe for you")
}

/**
 * Stitch Screen 7: Scanned Foods Directory.
 * Features live search, category pills, sort & filter sheet, score bars, and plain English labels.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    items: List<ScanHistoryItem>,
    cachedProducts: Map<String, FoodProduct>,
    preferences: UserDietaryPreferences,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    initialFilterKey: String? = null,
    onProductClick: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var activeChip by remember(initialFilterKey) {
        mutableStateOf(
            DirectoryChip.entries.firstOrNull { it.key == initialFilterKey } ?: DirectoryChip.ALL
        )
    }
    var sortFilter by remember { mutableStateOf(SortFilterState()) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()

    val enriched = remember(items, cachedProducts, preferences) {
        items.map { item ->
            val p = cachedProducts[item.barcode]
            val score = p?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
                ?: when (item.nutriScoreGrade) {
                    NutriScoreGrade.A -> 86
                    NutriScoreGrade.B -> 74
                    NutriScoreGrade.C -> 56
                    NutriScoreGrade.D -> 38
                    NutriScoreGrade.E -> 22
                    NutriScoreGrade.UNKNOWN -> null
                }
            val hasAllergenWarning = p != null &&
                NutritionAnalysisEngine.findAllergenConflicts(p, preferences.allergens).isNotEmpty()
            DirectoryRowModel(item, p, score, hasAllergenWarning)
        }
    }

    val filtered = remember(enriched, query, activeChip, sortFilter) {
        val q = query.trim().lowercase(Locale.getDefault())
        val list = enriched.filter { row ->
            val matchesQuery = q.isBlank() ||
                row.item.productName.lowercase(Locale.getDefault()).contains(q) ||
                row.item.brand.orEmpty().lowercase(Locale.getDefault()).contains(q) ||
                row.item.barcode.contains(q)
            val matchesChip = when (activeChip) {
                DirectoryChip.ALL -> true
                DirectoryChip.GRADE_AB -> row.item.nutriScoreGrade == NutriScoreGrade.A || row.item.nutriScoreGrade == NutriScoreGrade.B
                DirectoryChip.WHOLE_FOOD -> row.product?.novaGroup == 1
                DirectoryChip.HIGH_PROTEIN -> (row.product?.nutritionPer100?.proteinG ?: 0.0) >= 8.0
                DirectoryChip.LOW_SUGAR -> (row.product?.nutritionPer100?.totalSugarsG ?: Double.MAX_VALUE) <= 5.0
                DirectoryChip.SAFE -> !row.hasAllergenWarning
            }
            val matchesSheetTop = !sortFilter.topChoicesOnly ||
                row.item.nutriScoreGrade == NutriScoreGrade.A || row.item.nutriScoreGrade == NutriScoreGrade.B
            val matchesSheetWhole = !sortFilter.wholeFoodsOnly || row.product?.novaGroup == 1
            val matchesSheetSafe = !sortFilter.hideAllergyWarnings || !row.hasAllergenWarning
            matchesQuery && matchesChip && matchesSheetTop && matchesSheetWhole && matchesSheetSafe
        }

        val comparator: Comparator<DirectoryRowModel> = when (sortFilter.sortBy) {
            SortAttribute.SCORE -> compareBy { it.score ?: -1 }
            SortAttribute.GRADE -> compareBy { -it.item.nutriScoreGrade.sortOrder }
            SortAttribute.PROCESSING -> compareBy { -(it.product?.novaGroup ?: 99) }
            SortAttribute.PROTEIN -> compareBy { it.product?.nutritionPer100?.proteinG ?: -1.0 }
            SortAttribute.SUGAR -> compareBy { -(it.product?.nutritionPer100?.totalSugarsG ?: 999.0) }
            SortAttribute.DATE -> compareBy { it.item.scannedAtEpochMs }
            SortAttribute.NAME -> compareBy { it.item.productName.lowercase(Locale.getDefault()) }
        }
        if (sortFilter.highestFirst) list.sortedWith(comparator.reversed()) else list.sortedWith(comparator)
    }

    val avgScore = remember(filtered) {
        val scores = filtered.mapNotNull { it.score }
        if (scores.isNotEmpty()) scores.average().toInt() else null
    }
    val wholeFoodCount = remember(filtered) {
        filtered.count { it.product?.novaGroup == 1 }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky Header: Title, Sort & Filter Pill, Theme Toggle, Search & Filter Chips
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scanned Foods",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (items.isNotEmpty()) {
                            HeaderCircleButton(
                                icon = Icons.Outlined.DeleteSweep,
                                contentDescription = "Clear all scans",
                                onClick = { showClearConfirm = true }
                            )
                        }
                        val sortInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showSortSheet = true
                            },
                            interactionSource = sortInteraction,
                            modifier = Modifier.pressScale(sortInteraction, pressedScale = 0.93f),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, semantic.subtleBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.SwapVert,
                                    contentDescription = "Sort and filter",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Sort",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
                    }
                }

                // Pill Search Input
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            "Search foods or brands…",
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
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = semantic.subtleBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DirectoryChip.entries.forEach { chip ->
                        val selected = activeChip == chip
                        val chipInteraction = remember { MutableInteractionSource() }
                        val chipBg by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            animationSpec = if (reducedMotion) tween(0) else tween(200),
                            label = "histChipBg_${chip.name}"
                        )
                        val chipFg by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = if (reducedMotion) tween(0) else tween(200),
                            label = "histChipFg_${chip.name}"
                        )
                        Surface(
                            onClick = {
                                if (activeChip != chip) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    activeChip = chip
                                }
                            },
                            interactionSource = chipInteraction,
                            modifier = Modifier.pressScale(chipInteraction, pressedScale = 0.94f),
                            shape = CircleShape,
                            color = chipBg,
                            border = if (selected) null else BorderStroke(0.5.dp, semantic.subtleBorder)
                        ) {
                            Text(
                                text = chip.label,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = chipFg
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Status Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filtered.size} food${if (filtered.size == 1) "" else "s"}",
                        style = MonoTelemetryStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (filtered.isNotEmpty()) {
                        val summaryParts = buildList {
                            avgScore?.let { add("Avg score $it") }
                            if (wholeFoodCount > 0) add("$wholeFoodCount whole")
                        }
                        if (summaryParts.isNotEmpty()) {
                            Text(
                                text = summaryParts.joinToString(" · "),
                                style = MonoTelemetryStyle,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    FoodLensCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (items.isEmpty()) {
                                InteractiveScannerIllustration(onTap = {})
                            } else {
                                EmptySearchIllustration()
                            }
                            Text(
                                text = if (items.isEmpty()) "No foods scanned yet" else "No matching foods",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (items.isEmpty()) {
                                    "Scan a food package to build your personal list."
                                } else {
                                    "Try a different word or clear your filters."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (items.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    onClick = {
                                        query = ""
                                        activeChip = DirectoryChip.ALL
                                        sortFilter = SortFilterState()
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "Clear filters",
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    GroupedListSection(modifier = Modifier.staggeredEntrance(1)) {
                        filtered.forEachIndexed { idx, row ->
                            val item = row.item
                            val product = row.product
                            val gradeColor = nutriScoreColor(item.nutriScoreGrade)
                            val protein = product?.nutritionPer100?.proteinG
                            val sugars = product?.nutritionPer100?.totalSugarsG
                            val fiber = product?.nutritionPer100?.fiberG

                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {
                                        FoodLensHaptics.tick(haptic)
                                        onDeleteItem(item.barcode)
                                        true
                                    } else {
                                        false
                                    }
                                }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(semantic.negativeContainer)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = "Delete scan",
                                            tint = semantic.negative,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { onProductClick(item.barcode) }
                                    .padding(start = 12.dp, end = 4.dp, top = 11.dp, bottom = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductThumbnail(item.imageUrl, item.productName, size = 48.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = item.productName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val subLine = buildList {
                                        item.brand?.takeIf { it.isNotBlank() }?.let { add(it) }
                                        protein?.let { add("${NutritionAnalysisEngine.formatNum(it)}g protein") }
                                        if (protein == null && sugars != null) add("${NutritionAnalysisEngine.formatNum(sugars)}g sugar")
                                    }.joinToString(" · ").ifEmpty { item.barcode }
                                    Text(
                                        text = subLine,
                                        style = MaterialTheme.typography.bodySmall.tabular(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (product?.novaGroup != null) {
                                            NovaBadge(novaGroup = product.novaGroup)
                                        }
                                        if (sugars != null && sugars <= 5.0) {
                                            SoftTagPill(
                                                text = "Low sugar",
                                                backgroundColor = if (semantic.isDark) Color(0xFF0B3B24) else TagGreenBg,
                                                contentColor = if (semantic.isDark) Color(0xFF6EE7B7) else TagGreenFg
                                            )
                                        } else if (fiber != null && fiber >= 6.0) {
                                            SoftTagPill(
                                                text = "High fiber",
                                                backgroundColor = if (semantic.isDark) Color(0xFF0E3240) else TagCyanBg,
                                                contentColor = if (semantic.isDark) Color(0xFF67E8F9) else TagCyanFg
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        row.score?.let { sc ->
                                            Text(
                                                text = "$sc",
                                                style = MaterialTheme.typography.titleSmall.tabular(),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        NutriScoreBadge(item.nutriScoreGrade, compact = true)
                                    }
                                    row.score?.let { sc ->
                                        var barShown by remember(sc) { mutableStateOf(reducedMotion) }
                                        LaunchedEffect(sc, reducedMotion) { barShown = true }
                                        val animatedFill by animateFloatAsState(
                                            targetValue = if (barShown) (sc / 100f).coerceIn(0.05f, 1f) else 0.05f,
                                            animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.gentleSpring(),
                                            label = "histScoreBar_${item.barcode}"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(52.dp)
                                                .height(5.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(animatedFill.coerceIn(0.05f, 1f))
                                                    .height(5.dp)
                                                    .clip(CircleShape)
                                                    .background(gradeColor)
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteItem(item.barcode) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            }
                            if (idx < filtered.lastIndex) {
                                GroupedDivider(startIndent = 72.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        SortFilterBottomSheet(
            current = sortFilter,
            onApply = { sortFilter = it },
            onDismiss = { showSortSheet = false }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear all scanned foods?") },
            text = { Text("This removes your saved list from this phone and your account.") },
            confirmButton = {
                Button(onClick = {
                    showClearConfirm = false
                    onClearAll()
                }) {
                    Text(stringResource(R.string.action_clear_all))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

private data class DirectoryRowModel(
    val item: ScanHistoryItem,
    val product: FoodProduct?,
    val score: Int?,
    val hasAllergenWarning: Boolean
)
