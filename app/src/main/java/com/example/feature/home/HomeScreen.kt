package com.example.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.common.UiState
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.ThemeToggleButton
import com.example.core.designsystem.gradePlainDescription
import com.example.core.designsystem.nutriScoreColor
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.processingPlainLabel
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.tabular
import com.example.core.utilities.BarcodeValidator
import com.example.data.local.LocalAppSettings
import com.example.domain.model.FavoriteItem
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientFacts
import com.example.domain.model.ScanHistoryItem
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.nutrition.NutritionAnalysisEngine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

internal val FriendlyFoodTips = listOf(
    "Ingredients listed first make up the biggest part of the food.",
    "Total sugar includes both natural sugar (like in fruit or milk) and added sugar.",
    "Comparing foods per 100g makes it easy to spot which one is healthier.",
    "Fewer ingredients usually means a food is less processed."
)

internal enum class HomeHistoryFilter(val label: String) {
    ALL("All scans"),
    SAVED("Saved"),
    TOP_PICKS("Grade A/B"),
    WHOLE_FOOD("Whole foods")
}

internal data class HomeDayStat(
    val dayInitial: String,
    val dayShort: String,
    val avgScore: Int?,
    val scanCount: Int,
    val cleanCount: Int,
    val heightFrac: Float,
    val isToday: Boolean
)

internal data class HomeAnalytics(
    val totalScans: Int,
    val goodCount: Int,
    val avgScore: Int?,
    val prevAvgDeltaPct: Int?,
    val cleanNovaCount: Int,
    val knownNovaCount: Int,
    val cleanNovaPct: Int?,
    val allergenConflictCount: Int,
    val allergenSafePct: Int,
    val guardrailLabel: String,
    val streakDays: Int,
    val dayStats: List<HomeDayStat>,
    val defaultDayIndex: Int,
    val todayItems: List<ScanHistoryItem>,
    val logItems: List<ScanHistoryItem>,
    val logIsToday: Boolean,
    val logCalories: Int?,
    val logScore: Int?,
    val logProteinG: Double,
    val logFiberG: Double,
    val logSugarG: Double,
    val hasNutritionData: Boolean,
    val weekAvgProteinG: Double?,
    val weekAvgFiberG: Double?,
    val weekAvgSugarG: Double?,
    val consistencyPct: Int?,
    val topProteinProduct: FoodProduct?,
    val coachHeadline: String,
    val coachBody: String
)

internal const val TARGET_PROTEIN_G = 95.0
internal const val TARGET_FIBER_G = 30.0
internal const val TARGET_SUGAR_LIMIT_G = 25.0

internal fun gradeFallbackScore(grade: NutriScoreGrade): Int? = when (grade) {
    NutriScoreGrade.A -> 86
    NutriScoreGrade.B -> 74
    NutriScoreGrade.C -> 56
    NutriScoreGrade.D -> 38
    NutriScoreGrade.E -> 22
    NutriScoreGrade.UNKNOWN -> null
}

internal fun friendlyTimestamp(epochMs: Long): String {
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

internal fun shortClockTime(epochMs: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = epochMs }
    val sameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    return if (sameDay) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(epochMs))
    } else {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(epochMs))
    }
}

private fun startOfDayKey(epochMs: Long): Int {
    val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
    return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
}

private fun productFacts(product: FoodProduct): NutrientFacts =
    product.nutritionPerServing ?: product.nutritionPer100

private fun computeHomeAnalytics(
    recentItems: List<ScanHistoryItem>,
    cachedProducts: Map<String, FoodProduct>,
    preferences: UserDietaryPreferences
): HomeAnalytics {
    val nowMs = System.currentTimeMillis()
    val todayKey = startOfDayKey(nowMs)
    val weekAgoMs = nowMs - 7L * 24 * 60 * 60 * 1000
    val twoWeeksAgoMs = nowMs - 14L * 24 * 60 * 60 * 1000

    val allScored = recentItems.mapNotNull { item ->
        cachedProducts[item.barcode]?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
            ?: gradeFallbackScore(item.nutriScoreGrade)
    }
    val avgScore = if (allScored.isNotEmpty()) allScored.average().roundToInt() else null
    val goodCount = recentItems.count {
        it.nutriScoreGrade == NutriScoreGrade.A || it.nutriScoreGrade == NutriScoreGrade.B
    }

    val thisWeekItems = recentItems.filter { it.scannedAtEpochMs >= weekAgoMs }
    val prevWeekItems = recentItems.filter {
        it.scannedAtEpochMs in twoWeeksAgoMs until weekAgoMs
    }
    val thisWeekAvg = thisWeekItems.mapNotNull { item ->
        cachedProducts[item.barcode]?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
            ?: gradeFallbackScore(item.nutriScoreGrade)
    }.takeIf { it.isNotEmpty() }?.average()
    val prevWeekAvg = prevWeekItems.mapNotNull { item ->
        cachedProducts[item.barcode]?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
            ?: gradeFallbackScore(item.nutriScoreGrade)
    }.takeIf { it.isNotEmpty() }?.average()
    val deltaPct = if (thisWeekAvg != null && prevWeekAvg != null && prevWeekAvg > 0.0) {
        (((thisWeekAvg - prevWeekAvg) / prevWeekAvg) * 100.0).roundToInt()
    } else {
        null
    }

    // NOVA cleanliness from real cached products
    val novaProducts = recentItems.mapNotNull { cachedProducts[it.barcode]?.novaGroup }
    val cleanNovaCount = novaProducts.count { it == 1 || it == 2 }
    val cleanNovaPct = if (novaProducts.isNotEmpty()) {
        ((cleanNovaCount.toDouble() / novaProducts.size) * 100.0).roundToInt()
    } else {
        null
    }

    // Allergen shield using NutritionAnalysisEngine.findAllergenConflicts
    val userAllergens = preferences.allergens
    val allergenConflictCount = if (userAllergens.isNotEmpty()) {
        recentItems.count { item ->
            val p = cachedProducts[item.barcode] ?: return@count false
            NutritionAnalysisEngine.findAllergenConflicts(p, userAllergens).isNotEmpty()
        }
    } else {
        0
    }
    val allergenSafePct = if (recentItems.isNotEmpty() && userAllergens.isNotEmpty()) {
        (((recentItems.size - allergenConflictCount).coerceAtLeast(0).toDouble() / recentItems.size) * 100.0)
            .roundToInt()
    } else {
        100
    }
    val guardrailLabel = when {
        userAllergens.size == 1 -> "${userAllergens.first().replaceFirstChar { it.uppercase() }}-Free Guardrail"
        userAllergens.size > 1 -> "${userAllergens.size} Allergen Guardrails"
        preferences.dietaryPreferences.isNotEmpty() ->
            "${preferences.dietaryPreferences.first().replaceFirstChar { it.uppercase() }} Lens"
        else -> "Whole-Food Lens"
    }

    // Streak days (consecutive calendar days with at least 1 scan ending today or yesterday)
    val scannedDayKeys = recentItems.map { startOfDayKey(it.scannedAtEpochMs) }.toSet()
    val streakCal = Calendar.getInstance()
    var streak = 0
    if (startOfDayKey(streakCal.timeInMillis) !in scannedDayKeys) {
        streakCal.add(Calendar.DAY_OF_YEAR, -1)
    }
    while (startOfDayKey(streakCal.timeInMillis) in scannedDayKeys && streak < 365) {
        streak++
        streakCal.add(Calendar.DAY_OF_YEAR, -1)
    }

    // 7-day trend buckets Mon..Sun
    val dayInitials = listOf("M", "T", "W", "T", "F", "S", "S")
    val dayShorts = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val todayDow = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
    val scoreSums = IntArray(7)
    val scoreCounts = IntArray(7)
    val scanCounts = IntArray(7)
    val cleanCounts = IntArray(7)
    val cal = Calendar.getInstance()
    thisWeekItems.forEach { item ->
        cal.timeInMillis = item.scannedAtEpochMs
        val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        scanCounts[dow]++
        if (item.nutriScoreGrade == NutriScoreGrade.A || item.nutriScoreGrade == NutriScoreGrade.B) {
            cleanCounts[dow]++
        }
        val itemScore = cachedProducts[item.barcode]?.let {
            NutritionAnalysisEngine.computeFoodLensScore(it).score
        } ?: gradeFallbackScore(item.nutriScoreGrade)
        if (itemScore != null) {
            scoreSums[dow] += itemScore
            scoreCounts[dow]++
        }
    }
    val dayStats = (0..6).map { idx ->
        val dayAvg = if (scoreCounts[idx] > 0) scoreSums[idx] / scoreCounts[idx] else null
        val frac = when {
            dayAvg != null -> (dayAvg / 100f).coerceIn(0.22f, 1f)
            scanCounts[idx] > 0 -> 0.42f
            else -> 0.14f
        }
        HomeDayStat(
            dayInitial = dayInitials[idx],
            dayShort = dayShorts[idx],
            avgScore = dayAvg,
            scanCount = scanCounts[idx],
            cleanCount = cleanCounts[idx],
            heightFrac = frac,
            isToday = idx == todayDow
        )
    }
    val defaultDayIndex = when {
        dayStats[todayDow].scanCount > 0 -> todayDow
        dayStats.any { it.scanCount > 0 } -> dayStats.indexOfLast { it.scanCount > 0 }
        else -> todayDow
    }

    // Daily hub snapshot from real today scans (or honest fallback to latest 4 scans)
    val todayItems = recentItems.filter { startOfDayKey(it.scannedAtEpochMs) == todayKey }
    val logIsToday = todayItems.isNotEmpty()
    val logItems = if (logIsToday) todayItems else recentItems.take(4)

    var kcalSum = 0.0
    var hasKcal = false
    var proteinSum = 0.0
    var fiberSum = 0.0
    var sugarSum = 0.0
    var hasNutritionData = false
    val logScores = mutableListOf<Int>()

    logItems.forEach { item ->
        val product = cachedProducts[item.barcode]
        val score = product?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
            ?: gradeFallbackScore(item.nutriScoreGrade)
        if (score != null) logScores.add(score)
        if (product != null) {
            val facts = productFacts(product)
            facts.energyKcal?.let {
                kcalSum += it
                hasKcal = true
            }
            if (facts.proteinG != null || facts.fiberG != null || facts.totalSugarsG != null) {
                hasNutritionData = true
            }
            proteinSum += (facts.proteinG ?: 0.0)
            fiberSum += (facts.fiberG ?: 0.0)
            sugarSum += (facts.addedSugarsG ?: facts.totalSugarsG ?: 0.0)
        }
    }
    val logScore = if (logScores.isNotEmpty()) logScores.average().roundToInt() else avgScore

    // 7-day macro consistency averaged per active scan day
    val activeDayCount = thisWeekItems.map { startOfDayKey(it.scannedAtEpochMs) }.toSet().size.coerceAtLeast(1)
    val weekProteinList = thisWeekItems.mapNotNull { cachedProducts[it.barcode]?.let { p -> productFacts(p).proteinG } }
    val weekFiberList = thisWeekItems.mapNotNull { cachedProducts[it.barcode]?.let { p -> productFacts(p).fiberG } }
    val weekSugarList = thisWeekItems.mapNotNull {
        cachedProducts[it.barcode]?.let { p -> productFacts(p).addedSugarsG ?: productFacts(p).totalSugarsG }
    }
    val weekAvgProteinG = weekProteinList.takeIf { it.isNotEmpty() }?.sum()?.div(activeDayCount)
    val weekAvgFiberG = weekFiberList.takeIf { it.isNotEmpty() }?.sum()?.div(activeDayCount)
    val weekAvgSugarG = weekSugarList.takeIf { it.isNotEmpty() }?.sum()?.div(activeDayCount)

    val consistencyParts = buildList {
        weekAvgProteinG?.let { add((it / TARGET_PROTEIN_G).coerceIn(0.0, 1.0)) }
        weekAvgFiberG?.let { add((it / TARGET_FIBER_G).coerceIn(0.0, 1.0)) }
        weekAvgSugarG?.let { add(if (it <= TARGET_SUGAR_LIMIT_G) 1.0 else (TARGET_SUGAR_LIMIT_G / it).coerceIn(0.0, 1.0)) }
    }
    val consistencyPct = consistencyParts.takeIf { it.isNotEmpty() }?.let {
        (it.average() * 100.0).roundToInt()
    }

    val topProteinProduct = recentItems
        .mapNotNull { cachedProducts[it.barcode] }
        .filter { (productFacts(it).proteinG ?: 0.0) > 0.0 }
        .maxByOrNull { productFacts(it).proteinG ?: 0.0 }

    val (coachHeadline, coachBody) = when {
        recentItems.isEmpty() -> "Scan to unlock insights" to
            "Scan a few packaged foods and FoodLens will summarize your protein, fiber, sugar, and processing patterns automatically."
        allergenConflictCount > 0 -> "$allergenConflictCount allergen flag${if (allergenConflictCount == 1) "" else "s"} spotted" to
            "One or more scanned foods may contain ingredients from your allergen list. Tap any item to inspect its warning details."
        topProteinProduct != null && logProteinG < TARGET_PROTEIN_G -> "Close your protein gap" to
            "${topProteinProduct.name} is your highest-protein scan (${NutritionAnalysisEngine.formatNum(productFacts(topProteinProduct).proteinG)}g). ${if (cleanNovaPct != null) "$cleanNovaPct% of your rated scans are whole or lightly processed." else "Keep scanning to track weekly balance."}"
        avgScore != null && avgScore >= 75 -> "Strong weekly balance" to
            "Your scanned foods average $avgScore/100 with $goodCount Grade A/B pick${if (goodCount == 1) "" else "s"}. Compare two items side by side anytime to find an even cleaner swap."
        else -> "Spot easy swaps" to
            "Your scanned foods average ${avgScore ?: 0}/100. Open any lower-scoring product to check fiber, sugar, and less-processed alternatives."
    }

    return HomeAnalytics(
        totalScans = recentItems.size,
        goodCount = goodCount,
        avgScore = avgScore,
        prevAvgDeltaPct = deltaPct,
        cleanNovaCount = cleanNovaCount,
        knownNovaCount = novaProducts.size,
        cleanNovaPct = cleanNovaPct,
        allergenConflictCount = allergenConflictCount,
        allergenSafePct = allergenSafePct,
        guardrailLabel = guardrailLabel,
        streakDays = streak,
        dayStats = dayStats,
        defaultDayIndex = defaultDayIndex,
        todayItems = todayItems,
        logItems = logItems,
        logIsToday = logIsToday,
        logCalories = if (hasKcal) kcalSum.roundToInt() else null,
        logScore = logScore,
        logProteinG = proteinSum,
        logFiberG = fiberSum,
        logSugarG = sugarSum,
        hasNutritionData = hasNutritionData,
        weekAvgProteinG = weekAvgProteinG,
        weekAvgFiberG = weekAvgFiberG,
        weekAvgSugarG = weekAvgSugarG,
        consistencyPct = consistencyPct,
        topProteinProduct = topProteinProduct,
        coachHeadline = coachHeadline,
        coachBody = coachBody
    )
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
    modifier: Modifier = Modifier,
    preferences: UserDietaryPreferences = UserDietaryPreferences(),
    homeStyle: String = LocalAppSettings.HOME_STYLE_EDITORIAL,
    onHomeStyleChange: (String) -> Unit = {},
    onCompareProduct: (FoodProduct) -> Unit = { onCompareClick() }
) {
    var showManualDialog by remember { mutableStateOf(false) }
    var inspectItem by remember { mutableStateOf<ScanHistoryItem?>(null) }
    var activeFilter by remember { mutableStateOf(HomeHistoryFilter.ALL) }
    val tipIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % FriendlyFoodTips.size }
    val semantic = LocalFoodLensColors.current
    val reducedMotion = rememberReducedMotion()
    val favBarcodes = remember(favoriteItems) { favoriteItems.map { it.barcode }.toSet() }
    val isDailyHub = homeStyle == LocalAppSettings.HOME_STYLE_DAILY_HUB

    val analytics = remember(recentItems, cachedProducts, preferences) {
        computeHomeAnalytics(recentItems, cachedProducts, preferences)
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
            // Sticky Header tailored to active Stitch Home layout
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Column {
                    AnimatedContent(
                        targetState = isDailyHub,
                        transitionSpec = {
                            if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            else fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                        },
                        label = "homeHeaderSwitch"
                    ) { dailyHub ->
                        if (dailyHub) {
                            HomeDailyHubHeader(
                                displayName = displayName,
                                photoUrl = photoUrl,
                                streakDays = analytics.streakDays,
                                isDark = isDark,
                                onToggleTheme = onToggleTheme,
                                onProfileClick = onProfileClick
                            )
                        } else {
                            HomeEditorialHeader(
                                displayName = displayName,
                                photoUrl = photoUrl,
                                isDark = isDark,
                                onToggleTheme = onToggleTheme,
                                onProfileClick = onProfileClick
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Sleek 2-layout switcher between Stitch Screen 4 and Screen 4b
                item(key = "home_style_switcher") {
                    HomeStyleSwitcher(
                        isDailyHub = isDailyHub,
                        onSelectDailyHub = { wantHub ->
                            val target = if (wantHub) {
                                LocalAppSettings.HOME_STYLE_DAILY_HUB
                            } else {
                                LocalAppSettings.HOME_STYLE_EDITORIAL
                            }
                            onHomeStyleChange(target)
                        }
                    )
                }

                if (isDailyHub) {
                    homeDailyHubItems(
                        analytics = analytics,
                        cachedProducts = cachedProducts,
                        onScanClick = onScanClick,
                        onInspectItem = { inspectItem = it },
                        onProductClick = onProductClick,
                        onOpenDiscover = onOpenDiscover,
                        onCompareClick = onCompareClick,
                        onViewAllHistory = onViewAllHistory
                    )
                } else {
                    homeEditorialItems(
                        analytics = analytics,
                        searchQuery = searchQuery,
                        searchState = searchState,
                        recentItems = recentItems,
                        filteredRecents = filteredRecents,
                        activeFilter = activeFilter,
                        cachedProducts = cachedProducts,
                        tipText = FriendlyFoodTips[tipIndex],
                        onFilterChange = { activeFilter = it },
                        onSearchQueryChange = onSearchQueryChange,
                        onScanClick = onScanClick,
                        onProductClick = onProductClick,
                        onInspectItem = { inspectItem = it },
                        onOpenDiscover = onOpenDiscover,
                        onViewAllHistory = onViewAllHistory,
                        onViewAllFavorites = onViewAllFavorites,
                        onManualBarcodeClick = { showManualDialog = true }
                    )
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

    inspectItem?.let { item ->
        val cached = cachedProducts[item.barcode]
        val isFav = item.barcode in favBarcodes
        QuickInspectBottomSheet(
            item = item,
            cached = cached,
            isFavorite = isFav,
            preferences = preferences,
            onDismiss = { inspectItem = null },
            onFullNutrition = {
                inspectItem = null
                onProductClick(item.barcode)
            },
            onCompare = {
                inspectItem = null
                if (cached != null) {
                    onCompareProduct(cached)
                } else {
                    onCompareClick()
                }
            },
            onToggleFavorite = {
                val product = cached ?: FoodProduct(
                    barcode = item.barcode,
                    name = item.productName,
                    brand = item.brand,
                    imageUrl = item.imageUrl,
                    nutriScoreGrade = item.nutriScoreGrade
                )
                onToggleFavorite(product, isFav)
            }
        )
    }
}

@Composable
private fun HomeEditorialHeader(
    displayName: String?,
    photoUrl: String?,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onProfileClick: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val dateLabel = remember {
        SimpleDateFormat("EEE · MMM d", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault())
    }
    val greeting = if (!displayName.isNullOrBlank()) {
        "Welcome back, ${displayName.substringBefore(' ')}"
    } else {
        "Welcome to FoodLens"
    }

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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF8F7F4),
                border = BorderStroke(0.5.dp, semantic.subtleBorder)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.foodlens_logo),
                    contentDescription = "FoodLens logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .padding(1.dp)
                        .clip(RoundedCornerShape(9.dp))
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.6.sp,
                        fontSize = 11.sp
                    ),
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
            HomeProfileAvatar(
                displayName = displayName,
                photoUrl = photoUrl,
                accentRing = true,
                onClick = onProfileClick
            )
        }
    }
}

@Composable
private fun HomeDailyHubHeader(
    displayName: String?,
    photoUrl: String?,
    streakDays: Int,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onProfileClick: () -> Unit
) {
    val dateShort = remember { SimpleDateFormat("MMM d", Locale.getDefault()).format(Date()) }
    val greeting = remember(displayName) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val period = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        if (!displayName.isNullOrBlank()) "$period, ${displayName.substringBefore(' ')}" else period
    }
    val streakLabel = if (streakDays > 0) "$streakDays-DAY STREAK" else "DAILY HUB"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = streakLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.6.sp,
                        fontSize = 11.sp
                    ),
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outline)
                )
                Text(
                    text = dateShort,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
            HomeProfileAvatar(
                displayName = displayName,
                photoUrl = photoUrl,
                accentRing = false,
                onClick = onProfileClick
            )
        }
    }
}

@Composable
private fun HomeProfileAvatar(
    displayName: String?,
    photoUrl: String?,
    accentRing: Boolean,
    onClick: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val borderColor = if (accentRing) MaterialTheme.colorScheme.secondary else semantic.subtleBorder
    val borderWidth = if (accentRing) 1.5.dp else 0.5.dp
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .border(borderWidth, borderColor, CircleShape)
            .padding(if (accentRing) 2.dp else 0.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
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
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HomeStyleSwitcher(
    isDailyHub: Boolean,
    onSelectDailyHub: (Boolean) -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_style_switcher"),
        shape = CircleShape,
        color = semantic.surfaceLow,
        border = BorderStroke(0.5.dp, semantic.subtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(false to "Overview", true to "Daily Hub").forEach { (hub, label) ->
                val selected = isDailyHub == hub
                val interaction = remember { MutableInteractionSource() }
                val bg by animateColorAsState(
                    targetValue = if (selected) {
                        if (semantic.isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface
                    } else Color.Transparent,
                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                    label = "homeStyleBg_$label"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                    label = "homeStyleFg_$label"
                )
                Surface(
                    onClick = {
                        if (!selected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectDailyHub(hub)
                        }
                    },
                    interactionSource = interaction,
                    modifier = Modifier
                        .weight(1f)
                        .pressScale(interaction, pressedScale = 0.96f)
                        .testTag(if (hub) "home_tab_daily_hub" else "home_tab_overview"),
                    shape = CircleShape,
                    color = bg,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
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
}

@Composable
internal fun GradeScorePill(
    grade: NutriScoreGrade,
    score: Int?,
    modifier: Modifier = Modifier,
    showScore: Boolean = true
) {
    val bg = nutriScoreColor(grade)
    val label = buildString {
        append(if (grade == NutriScoreGrade.UNKNOWN) "—" else grade.name)
        if (showScore && score != null) append(" · $score")
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold
            ).tabular(),
            color = Color.White,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickInspectBottomSheet(
    item: ScanHistoryItem,
    cached: FoodProduct?,
    isFavorite: Boolean,
    preferences: UserDietaryPreferences,
    onDismiss: () -> Unit,
    onFullNutrition: () -> Unit,
    onCompare: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val score = remember(cached, item.nutriScoreGrade) {
        cached?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
            ?: gradeFallbackScore(item.nutriScoreGrade)
    }
    val allergenConflicts = remember(cached, preferences.allergens) {
        if (cached != null) NutritionAnalysisEngine.findAllergenConflicts(cached, preferences.allergens)
        else emptyList()
    }
    val metaLine = remember(cached, item) {
        val parts = mutableListOf<String>()
        cached?.let { p ->
            val facts = productFacts(p)
            facts.energyKcal?.let { parts.add("${it.roundToInt()} kcal") }
            facts.proteinG?.let { parts.add("${NutritionAnalysisEngine.formatNum(it)}g protein") }
            p.novaGroup?.let { parts.add("NOVA $it") }
        }
        if (parts.isEmpty()) {
            item.brand?.takeIf { it.isNotBlank() }?.let { parts.add(it) }
            parts.add(friendlyTimestamp(item.scannedAtEpochMs))
        }
        parts.joinToString(" · ")
    }
    val summaryNote = remember(cached, item.nutriScoreGrade) {
        if (cached != null) {
            val parts = mutableListOf<String>()
            cached.novaGroup?.let { parts.add(processingPlainLabel(it)) }
            val facts = productFacts(cached)
            facts.totalSugarsG?.let {
                parts.add("${NutritionAnalysisEngine.formatNum(it)}g sugars")
            }
            facts.fiberG?.let {
                parts.add("${NutritionAnalysisEngine.formatNum(it)}g fiber")
            }
            if (parts.isNotEmpty()) {
                "${gradePlainDescription(item.nutriScoreGrade)}. ${parts.joinToString(" · ")}."
            } else {
                "${gradePlainDescription(item.nutriScoreGrade)}. Open full nutrition to see ingredients and healthier swaps."
            }
        } else {
            "${gradePlainDescription(item.nutriScoreGrade)}. Open full nutrition to load complete macros and ingredients."
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GradeScorePill(grade = item.nutriScoreGrade, score = score)
                    Text(
                        text = item.productName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace
                        ).tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from saved" else "Save food",
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = semantic.surfaceLow,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close quick inspect",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (allergenConflicts.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(semantic.negativeContainer)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = semantic.negative,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Contains flagged allergen${if (allergenConflicts.size == 1) "" else "s"}: ${allergenConflicts.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = semantic.negative
                    )
                }
            }

            Text(
                text = summaryNote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onFullNutrition,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text("Full Nutrition", fontWeight = FontWeight.SemiBold)
                }
                Surface(
                    onClick = onCompare,
                    shape = CircleShape,
                    color = semantic.surfaceLow,
                    border = BorderStroke(0.5.dp, semantic.subtleBorder),
                    modifier = Modifier.height(46.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CompareArrows,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Compare",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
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
