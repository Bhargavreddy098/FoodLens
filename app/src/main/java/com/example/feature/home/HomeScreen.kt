package com.example.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.common.UiState
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.FoodLensScoreRing
import com.example.core.designsystem.FoodLensWordmark
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.NutriScoreBadge
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.PulsingDotsIndicator
import com.example.core.designsystem.ThemeToggleButton
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.processingPlainLabel
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.rememberTogglePopScale
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import kotlinx.coroutines.delay
import com.example.core.utilities.BarcodeValidator
import com.example.domain.model.FavoriteItem
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.ScanHistoryItem
import com.example.domain.nutrition.NutritionAnalysisEngine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val FriendlyFoodTips = listOf(
    "Ingredients listed first make up the biggest part of the food.",
    "Total sugar includes both natural sugar (like in fruit or milk) and added sugar.",
    "Comparing foods per 100g makes it easy to spot which one is healthier.",
    "Fewer ingredients usually means a food is less processed."
)

private enum class HomeHistoryFilter(val label: String) {
    ALL("All scans"),
    SAVED("Saved"),
    TOP_PICKS("Grade A/B"),
    WHOLE_FOOD("Whole foods")
}

@Composable
fun HomeScreen(
    displayName: String?,
    photoUrl: String?,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    searchQuery: String,
    searchState: UiState<List<FoodProduct>>,
    recentItems: List<ScanHistoryItem>,
    favoriteItems: List<FavoriteItem>,
    cachedProducts: Map<String, FoodProduct>,
    onSearchQueryChange: (String) -> Unit,
    onScanClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (FoodProduct, Boolean) -> Unit,
    onCompareClick: () -> Unit,
    onOpenDiscover: () -> Unit,
    onViewAllHistory: () -> Unit,
    onViewAllFavorites: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showManualDialog by remember { mutableStateOf(false) }
    var activeFilter by remember { mutableStateOf(HomeHistoryFilter.ALL) }
    val tipIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % FriendlyFoodTips.size }
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    val favBarcodes = remember(favoriteItems) { favoriteItems.map { it.barcode }.toSet() }

    val weekStats = remember(recentItems, cachedProducts) {
        val now = System.currentTimeMillis()
        val weekAgo = now - 7L * 24 * 60 * 60 * 1000
        val recentWeek = recentItems.filter { it.scannedAtEpochMs >= weekAgo }
        val scored = recentItems.mapNotNull { item ->
            cachedProducts[item.barcode]?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
                ?: gradeFallbackScore(item.nutriScoreGrade)
        }
        val avgScore = if (scored.isNotEmpty()) scored.average().toInt() else null
        val goodCount = recentItems.count { it.nutriScoreGrade == NutriScoreGrade.A || it.nutriScoreGrade == NutriScoreGrade.B }

        val cal = Calendar.getInstance()
        val dayBuckets = FloatArray(7) { 0f }
        val dayCounts = IntArray(7) { 0 }
        recentWeek.forEach { item ->
            cal.timeInMillis = item.scannedAtEpochMs
            val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Mon=0..Sun=6
            val itemScore = cachedProducts[item.barcode]?.let {
                NutritionAnalysisEngine.computeFoodLensScore(it).score
            } ?: gradeFallbackScore(item.nutriScoreGrade) ?: 55
            dayBuckets[dow] += itemScore
            dayCounts[dow]++
        }
        val dayBars = (0..6).map { i ->
            if (dayCounts[i] > 0) (dayBuckets[i] / dayCounts[i] / 100f).coerceIn(0.18f, 1f) else 0.14f
        }
        WeeklySummary(
            totalScans = recentItems.size,
            weekScans = recentWeek.size,
            avgScore = avgScore,
            goodCount = goodCount,
            dayBars = dayBars
        )
    }

    val filteredRecents = remember(recentItems, favBarcodes, cachedProducts, activeFilter, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        recentItems.filter { item ->
            val product = cachedProducts[item.barcode]
            val matchesQuery = q.isBlank() ||
                item.productName.lowercase(Locale.getDefault()).contains(q) ||
                item.brand.orEmpty().lowercase(Locale.getDefault()).contains(q) ||
                item.barcode.contains(q)
            val matchesFilter = when (activeFilter) {
                HomeHistoryFilter.ALL -> true
                HomeHistoryFilter.SAVED -> item.barcode in favBarcodes
                HomeHistoryFilter.TOP_PICKS -> item.nutriScoreGrade == NutriScoreGrade.A || item.nutriScoreGrade == NutriScoreGrade.B
                HomeHistoryFilter.WHOLE_FOOD -> product?.novaGroup == 1
            }
            matchesQuery && matchesFilter
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Top Header matching Stitch Home.html
            Surface(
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
                        FoodLensWordmark()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(0.5.dp, semantic.subtleBorder, CircleShape)
                                    .clickable(onClick = onProfileClick)
                                    .testTag("home_profile_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!photoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = photoUrl,
                                        contentDescription = displayName ?: "Profile",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountCircle,
                                        contentDescription = stringResource(R.string.profile_title),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Deep Forest Weekly Food Summary Card (Stitch Hero)
                item {
                    val heroInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onScanClick,
                        interactionSource = heroInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(0)
                            .pressScale(heroInteraction, pressedScale = 0.98f)
                            .testTag("home_scan_cta_button"),
                        shape = RoundedCornerShape(20.dp),
                        color = semantic.heroInk,
                        border = BorderStroke(0.5.dp, if (semantic.isDark) semantic.subtleBorder else semantic.heroInk)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (!displayName.isNullOrBlank()) {
                                            "${displayName.substringBefore(' ')}'s week"
                                        } else {
                                            "YOUR WEEK"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (semantic.isDark) MintAccent else MintSoft
                                    )
                                    Text(
                                        text = if (weekStats.avgScore != null) {
                                            "${weekStats.avgScore} avg score"
                                        } else {
                                            "Ready to scan"
                                        },
                                        style = MaterialTheme.typography.headlineLarge.tabular(),
                                        color = semantic.onHeroInk
                                    )
                                    Text(
                                        text = if (weekStats.totalScans > 0) {
                                            "${weekStats.totalScans} scan${if (weekStats.totalScans == 1) "" else "s"} · ${weekStats.goodCount} good picks"
                                        } else {
                                            "Tap here to scan a food package"
                                        },
                                        style = MaterialTheme.typography.bodySmall.tabular(),
                                        color = if (semantic.isDark) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MintSoft.copy(alpha = 0.9f)
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                FoodLensScoreRing(
                                    score = weekStats.avgScore,
                                    label = "avg",
                                    size = 64.dp,
                                    strokeWidth = 5.dp,
                                    captionText = "avg",
                                    ringColor = MintAccent,
                                    trackColorOverride = if (semantic.isDark) {
                                        Color(0xFF222C27)
                                    } else {
                                        Color.White.copy(alpha = 0.18f)
                                    },
                                    valueColorOverride = semantic.onHeroInk,
                                    captionColorOverride = if (semantic.isDark) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MintSoft.copy(alpha = 0.85f)
                                    }
                                )
                            }

                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = if (semantic.isDark) semantic.subtleBorder else Color.White.copy(alpha = 0.15f)
                            )

                            // 7-day bar chart sparkline
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    weekStats.dayBars.forEachIndexed { idx, frac ->
                                        val isToday = idx == ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7)
                                        // Staggered baseline-rising bar animation inspired by GO Club snippets/082
                                        var barGrown by remember(frac) { mutableStateOf(reducedMotion) }
                                        LaunchedEffect(frac, reducedMotion) {
                                            if (reducedMotion) {
                                                barGrown = true
                                            } else {
                                                delay(120L + idx * 45L)
                                                barGrown = true
                                            }
                                        }
                                        val animatedBarFrac by animateFloatAsState(
                                            targetValue = if (barGrown) frac else 0.08f,
                                            animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.gentleSpring(),
                                            label = "weekBar_$idx"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height((36 * animatedBarFrac.coerceIn(0.08f, 1.08f)).dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when {
                                                        isToday -> Color(0xFF6EE7B7)
                                                        frac > 0.16f -> MintAccent.copy(alpha = 0.78f)
                                                        else -> if (semantic.isDark) Color(0xFF222C27) else Color.White.copy(alpha = 0.16f)
                                                    }
                                                )
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                                        Text(
                                            text = d,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (semantic.isDark) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MintSoft.copy(alpha = 0.78f)
                                            },
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick shortcuts row: Discover, Saved, Type barcode
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(1),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickShortcutChip(
                            icon = Icons.Outlined.Explore,
                            label = "Explore",
                            onClick = onOpenDiscover,
                            modifier = Modifier.weight(1f)
                        )
                        QuickShortcutChip(
                            icon = Icons.Outlined.BookmarkBorder,
                            label = "Saved",
                            onClick = onViewAllFavorites,
                            modifier = Modifier.weight(1f)
                        )
                        QuickShortcutChip(
                            icon = Icons.Outlined.QrCode2,
                            label = "Type code",
                            onClick = { showManualDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_manual_barcode_button")
                        )
                    }
                }

                // 2. Pill Search Field & Filter Chips
                item {
                    Column(
                        modifier = Modifier.staggeredEntrance(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                    label = "chipBg_${filter.name}"
                                )
                                val chipFg by animateColorAsState(
                                    targetValue = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                                    label = "chipFg_${filter.name}"
                                )
                                Surface(
                                    onClick = {
                                        if (activeFilter != filter) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            activeFilter = filter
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
                        is UiState.Loading -> item {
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
                        is UiState.Error -> item {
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
                                item {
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
                                                    ProductThumbnail(product.imageUrl, product.name, size = 48.dp)
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = product.name,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = listOfNotNull(product.brand, product.quantityText).joinToString(" · "),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    NutriScoreBadge(grade = product.nutriScoreGrade, compact = true)
                                                }
                                                if (idx < searchState.data.lastIndex) {
                                                    GroupedDivider(startIndent = 72.dp)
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

                // 3. Recent Scans Grouped List
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent scans",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${filteredRecents.size} item${if (filteredRecents.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (recentItems.isNotEmpty()) {
                                Text(
                                    text = "See all",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.clickable(onClick = onViewAllHistory)
                                )
                            }
                        }
                    }
                }

                if (recentItems.isEmpty()) {
                    item {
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
                                Button(
                                    onClick = onScanClick,
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Scan a food")
                                }
                            }
                        }
                    }
                } else if (filteredRecents.isEmpty()) {
                    item {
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
                                        activeFilter = HomeHistoryFilter.ALL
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
                    item {
                        GroupedListSection(modifier = Modifier.staggeredEntrance(3)) {
                            preview.forEachIndexed { idx, item ->
                                val isFav = item.barcode in favBarcodes
                                val cached = cachedProducts[item.barcode]
                                val score = cached?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
                                    ?: gradeFallbackScore(item.nutriScoreGrade)
                                val summaryLine = buildString {
                                    if (score != null) append("Score $score")
                                    if (item.nutriScoreGrade != NutriScoreGrade.UNKNOWN) {
                                        if (isNotEmpty()) append(" · ")
                                        append("Grade ${item.nutriScoreGrade.name}")
                                    }
                                    cached?.novaGroup?.let {
                                        if (isNotEmpty()) append(" · ")
                                        append(processingPlainLabel(it))
                                    }
                                    if (isEmpty()) append("Tap to see full details")
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onProductClick(item.barcode) }
                                        .padding(start = 12.dp, end = 6.dp, top = 11.dp, bottom = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProductThumbnail(
                                        imageUrl = item.imageUrl,
                                        contentDescription = item.productName,
                                        size = 48.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = listOfNotNull(
                                                item.brand?.takeIf { it.isNotBlank() },
                                                friendlyTimestamp(item.scannedAtEpochMs)
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.productName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = summaryLine,
                                            style = MaterialTheme.typography.bodySmall.tabular(),
                                            color = if (item.nutriScoreGrade == NutriScoreGrade.A) {
                                                MaterialTheme.colorScheme.secondary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val heartPopScale = rememberTogglePopScale(isFav)
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val product = cached ?: FoodProduct(
                                                barcode = item.barcode,
                                                name = item.productName,
                                                brand = item.brand,
                                                imageUrl = item.imageUrl,
                                                nutriScoreGrade = item.nutriScoreGrade
                                            )
                                            onToggleFavorite(product, isFav)
                                        }
                                    ) {
                                        AnimatedContent(
                                            targetState = isFav,
                                            transitionSpec = {
                                                if (reducedMotion) {
                                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                                } else {
                                                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.7f)) togetherWith
                                                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.7f))
                                                }
                                            },
                                            label = "favIconMorph_${item.barcode}"
                                        ) { fav ->
                                            Icon(
                                                imageVector = if (fav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                                contentDescription = if (fav) "Remove from saved" else "Save food",
                                                tint = if (fav) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .graphicsLayer {
                                                        scaleX = heartPopScale
                                                        scaleY = heartPopScale
                                                    }
                                            )
                                        }
                                    }
                                }
                                if (idx < preview.lastIndex) {
                                    GroupedDivider(startIndent = 72.dp)
                                }
                            }
                        }
                    }
                }

                // Helpful plain tip card
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(4)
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
                            text = FriendlyFoodTips[tipIndex],
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        ManualBarcodeDialog(
            onDismiss = { showManualDialog = false },
            onSubmit = { barcode ->
                showManualDialog = false
                onProductClick(barcode)
            }
        )
    }
}

private data class WeeklySummary(
    val totalScans: Int,
    val weekScans: Int,
    val avgScore: Int?,
    val goodCount: Int,
    val dayBars: List<Float>
)

private fun gradeFallbackScore(grade: NutriScoreGrade): Int? = when (grade) {
    NutriScoreGrade.A -> 86
    NutriScoreGrade.B -> 74
    NutriScoreGrade.C -> 56
    NutriScoreGrade.D -> 38
    NutriScoreGrade.E -> 22
    NutriScoreGrade.UNKNOWN -> null
}

private fun friendlyTimestamp(epochMs: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = epochMs }
    val sameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    val yesterday = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR) == 1
    return when {
        sameDay -> "Today, ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(epochMs))}"
        yesterday -> "Yesterday"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(epochMs))
    }
}

@Composable
private fun QuickShortcutChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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

@Composable
fun ManualBarcodeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val validateAndSubmit = {
        val result = BarcodeValidator.validate(input)
        if (result.isValid) {
            onSubmit(result.normalizedBarcode)
        } else {
            error = "Please enter the numbers printed under the barcode (8 to 14 digits)."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Type barcode number") },
        text = {
            Column {
                Text(
                    text = "Enter the numbers printed underneath the barcode on the package.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter { ch -> ch.isDigit() }.take(14)
                        error = null
                    },
                    label = { Text("Barcode numbers") },
                    placeholder = { Text("e.g. 0049000028911") },
                    isError = error != null,
                    supportingText = error?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { validateAndSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_barcode_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = validateAndSubmit,
                modifier = Modifier.testTag("manual_barcode_submit_button")
            ) {
                Text("Find food")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
