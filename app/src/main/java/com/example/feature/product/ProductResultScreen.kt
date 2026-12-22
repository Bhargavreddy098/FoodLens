package com.example.feature.product

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.common.UiState
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.FoodLensScoreRing
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.HeaderCircleButton
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MacroStackedBar
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.NovaStepGraphic
import com.example.core.designsystem.NutriScoreC
import com.example.core.designsystem.NutriScoreScaleRow
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.PulsingDotsIndicator
import com.example.core.designsystem.ThemeToggleButton
import com.example.core.designsystem.gradePlainDescription
import com.example.core.designsystem.nutriScoreColor
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.processingPlainLabel
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.rememberTogglePopScale
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.data.repository.ProductLookupResult
import com.example.domain.model.AiProductExplanation
import com.example.domain.model.FoodProduct
import com.example.domain.model.IngredientItem
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientLevel
import com.example.domain.model.NutritionBasis
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.nutrition.IngredientKnowledgeBase
import com.example.domain.nutrition.NutritionAnalysisEngine

/**
 * Stitch Screen 1: Product Nutrition Detail.
 * Warm-paper editorial cards, side-by-side Nutrition Grade & Processing step cards,
 * deep forest Quick Takeaway card, stacked energy bar, expandable accordions, and sticky bottom CTA.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductResultScreen(
    barcode: String,
    isLoading: Boolean,
    lookupResult: ProductLookupResult?,
    isFavorite: Boolean,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    preferences: UserDietaryPreferences,
    aiState: UiState<AiProductExplanation>,
    isSubmittingReport: Boolean,
    onLoad: (Boolean) -> Unit,
    onToggleFavorite: (FoodProduct) -> Unit,
    onExplainWithAi: (FoodProduct) -> Unit,
    onScanAnother: () -> Unit,
    onScanLabel: (String) -> Unit,
    onCompare: (FoodProduct) -> Unit,
    onViewAlternatives: (String) -> Unit,
    onSubmitReport: (String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    var selectedBasis by remember { mutableStateOf(NutritionBasis.PER_100G_OR_ML) }
    var selectedIngredient by remember { mutableStateOf<IngredientItem?>(null) }
    var showReportDialog by remember { mutableStateOf(false) }
    var ingredientsExpanded by remember { mutableStateOf(true) }
    var extrasExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(barcode) {
        onLoad(false)
    }

    val currentProduct = (lookupResult as? ProductLookupResult.Found)?.product
    val semantic = LocalFoodLensColors.current

    fun shareProduct(product: FoodProduct) {
        val score = NutritionAnalysisEngine.computeFoodLensScore(product).score
        val scoreText = score?.let { "Health Score: $it/100" }
            ?: "Grade: ${product.nutriScoreGrade.label}"
        val text = "${product.name} (${product.barcode}) — $scoreText. Checked with FoodLens."
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(share, "Share food info"))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Contextual Top Bar matching Stitch ProductNutritionDetail.html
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
                                contentDescription = stringResource(R.string.action_back),
                                onClick = onBack,
                                modifier = Modifier.testTag("product_back_button")
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Food Details",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = barcode,
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
                            if (currentProduct != null) {
                                val bookmarkPop = rememberTogglePopScale(isFavorite)
                                HeaderCircleButton(
                                    icon = if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (isFavorite) "Remove from saved" else "Save food",
                                    tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleFavorite(currentProduct)
                                    },
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = bookmarkPop
                                            scaleY = bookmarkPop
                                        }
                                        .testTag("product_favorite_button")
                                )
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                when {
                    isLoading || lookupResult == null -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            PulsingDotsIndicator(
                                color = MaterialTheme.colorScheme.secondary,
                                dotSize = 9.dp,
                                spacing = 7.dp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Checking food details…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    lookupResult is ProductLookupResult.NotFound -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 520.dp)
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "We couldn't find this food",
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Take a photo of the nutrition box on the back to save it on your phone.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(22.dp))
                            Button(
                                onClick = { onScanLabel(lookupResult.barcode) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("product_scan_label_button"),
                                shape = CircleShape
                            ) {
                                Text("Read food label")
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onLoad(true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = CircleShape
                            ) {
                                Text("Try again")
                            }
                        }
                    }

                    lookupResult is ProductLookupResult.NetworkError -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 520.dp)
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(semantic.amberContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = semantic.amber
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Text("No internet connection", style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Check your connection and try again, or scan the nutrition box directly.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(22.dp))
                            Button(
                                onClick = { onLoad(true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = CircleShape
                            ) {
                                Text("Try again")
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onScanLabel(lookupResult.barcode) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = CircleShape
                            ) {
                                Text("Read food label")
                            }
                        }
                    }

                    lookupResult is ProductLookupResult.Found -> {
                        val product = lookupResult.product
                        val assessment = remember(product, selectedBasis, preferences) {
                            NutritionAnalysisEngine.analyze(product, selectedBasis, preferences)
                        }
                        val scoreResult = remember(product) {
                            NutritionAnalysisEngine.computeFoodLensScore(product)
                        }
                        val ingredients = remember(product.ingredientsList, product.ingredientsText) {
                            IngredientKnowledgeBase.parseIngredients(product.ingredientsList, product.ingredientsText)
                        }
                        val (factsForView, _) = remember(product, selectedBasis) {
                            NutritionAnalysisEngine.resolveFactsForBasis(product, selectedBasis)
                        }
                        val servingAvailable = product.nutritionPerServing != null ||
                            (product.servingSizeValue != null && product.servingSizeValue > 0)
                        val packageAvailable = product.packageSizeValue != null && product.packageSizeValue > 0

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 700.dp),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 16.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            // 1. Editorial Product Hero + Circular Health Score Ring
                            item {
                                FoodLensCard(modifier = Modifier.staggeredEntrance(0)) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                ProductThumbnail(
                                                    imageUrl = product.imageUrl,
                                                    contentDescription = product.name,
                                                    size = 76.dp
                                                )
                                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    product.brand?.takeIf { it.isNotBlank() }?.let {
                                                        Text(
                                                            text = it.uppercase(),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.secondary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(
                                                        text = product.name,
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val meta = buildList {
                                                        product.quantityText?.takeIf { it.isNotBlank() }?.let { add(it) }
                                                        product.nutritionPer100.energyKcal?.let {
                                                            add("${NutritionAnalysisEngine.formatNum(it)} cal / ${product.baseUnitLabel}")
                                                        }
                                                    }.joinToString(" · ")
                                                    if (meta.isNotEmpty()) {
                                                        Text(
                                                            text = meta,
                                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            FoodLensScoreRing(
                                                score = scoreResult.score,
                                                label = if (scoreResult.score != null) "score" else "no data",
                                                size = 64.dp,
                                                strokeWidth = 5.dp,
                                                captionText = "score"
                                            )
                                        }

                                        val hasAnyNutrient = product.nutritionPer100.let { n ->
                                            listOf(
                                                n.energyKcal, n.totalFatG, n.saturatedFatG,
                                                n.carbohydratesG, n.totalSugarsG, n.addedSugarsG,
                                                n.fiberG, n.proteinG, n.sodiumMg, n.saltG
                                            ).any { it != null }
                                        }
                                        if (scoreResult.score == null) {
                                            HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.Top,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Info,
                                                        contentDescription = null,
                                                        tint = semantic.amber,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (!hasAnyNutrient) {
                                                            "Open Food Facts doesn't have nutrition data for this product yet. ${scoreResult.methodologyCaption}"
                                                        } else {
                                                            scoreResult.methodologyCaption
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { onScanLabel(product.barcode) },
                                                    shape = CircleShape,
                                                    border = BorderStroke(0.5.dp, semantic.subtleBorder),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(40.dp)
                                                        .testTag("product_incomplete_scan_label_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.QrCodeScanner,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Read food label to score",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }

                                        // Attribute tags divider
                                        val quickTags = buildList {
                                            if (NutritionAnalysisEngine.classifySugars(product.nutritionPer100.totalSugarsG, product.isBeverage) == NutrientLevel.LOW) {
                                                add("Low sugar" to true)
                                            }
                                            if ((product.nutritionPer100.fiberG ?: 0.0) >= 6.0) {
                                                add("High fiber" to false)
                                            }
                                            if ((product.nutritionPer100.proteinG ?: 0.0) >= 10.0) {
                                                add("Good protein" to false)
                                            }
                                            if (product.novaGroup == 1) {
                                                add("Whole food" to true)
                                            }
                                            if (assessment.allergenConflicts.isNotEmpty()) {
                                                add("Allergy alert" to false)
                                            }
                                        }
                                        if (quickTags.isNotEmpty()) {
                                            HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                quickTags.forEach { (tag, highlight) ->
                                                    val isAlert = tag == "Allergy alert"
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = when {
                                                            isAlert -> semantic.negativeContainer
                                                            highlight -> MaterialTheme.colorScheme.secondaryContainer
                                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                                        }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            if (highlight) {
                                                                Icon(
                                                                    Icons.Outlined.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                    modifier = Modifier.size(13.dp)
                                                                )
                                                            }
                                                            Text(
                                                                text = tag,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = when {
                                                                    isAlert -> semantic.negative
                                                                    highlight -> MaterialTheme.colorScheme.onSecondaryContainer
                                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Allergy Alert Banner (if user's allergies matched)
                            if (assessment.allergenConflicts.isNotEmpty()) {
                                item {
                                    FoodLensCard(
                                        containerColor = semantic.negativeContainer,
                                        borderColor = semantic.negative.copy(alpha = 0.35f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.WarningAmber,
                                                contentDescription = null,
                                                tint = semantic.negative,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "May contain: ${assessment.allergenConflicts.joinToString(", ")}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = semantic.negative
                                                )
                                                Text(
                                                    text = "Always double-check the back of the package to be safe.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. Side-by-Side Nutrition Grade & How Processed Cards
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .staggeredEntrance(1),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Food Grade A-E Card
                                    FoodLensCard(modifier = Modifier.weight(1f)) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Food Grade",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = if (product.nutriScoreGrade != NutriScoreGrade.UNKNOWN) {
                                                        "Grade ${product.nutriScoreGrade.name}"
                                                    } else "—",
                                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                                    fontWeight = FontWeight.Bold,
                                                    color = nutriScoreColor(product.nutriScoreGrade)
                                                )
                                            }
                                            NutriScoreScaleRow(grade = product.nutriScoreGrade)
                                            Text(
                                                text = gradePlainDescription(product.nutriScoreGrade),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    // How Processed Card (1-4 Step Bars)
                                    FoodLensCard(modifier = Modifier.weight(1f)) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Processing",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = product.novaGroup?.let { "Level $it" } ?: "—",
                                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                                    fontWeight = FontWeight.Bold,
                                                    color = if ((product.novaGroup ?: 0) >= 3) NutriScoreC else MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                            NovaStepGraphic(novaGroup = product.novaGroup)
                                            Text(
                                                text = processingPlainLabel(product.novaGroup),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Deep Forest Quick Takeaway (with optional AI Explain button)
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = semantic.heroInk,
                                    border = BorderStroke(0.5.dp, if (semantic.isDark) semantic.subtleBorder else semantic.heroInk),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .staggeredEntrance(2)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = MintAccent,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                                Text(
                                                    text = "QUICK TAKEAWAY",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (semantic.isDark) MintAccent else MintSoft
                                                )
                                            }
                                            Surface(
                                                onClick = { onExplainWithAi(product) },
                                                enabled = aiState !is UiState.Loading,
                                                shape = CircleShape,
                                                color = Color.White.copy(alpha = if (semantic.isDark) 0.1f else 0.14f),
                                                modifier = Modifier.testTag("product_explain_ai_button")
                                            ) {
                                                Text(
                                                    text = "Explain simply",
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = semantic.onHeroInk
                                                )
                                            }
                                        }

                                        Text(
                                            text = buildPlainTakeaway(product, assessment),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (semantic.isDark) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                Color.White.copy(alpha = 0.94f)
                                            }
                                        )

                                        AnimatedContent(
                                            targetState = aiState,
                                            transitionSpec = {
                                                if (reducedMotion) {
                                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                                } else {
                                                    (fadeIn(tween(260, easing = FoodLensMotion.StandardOutEasing)) +
                                                        expandVertically(animationSpec = FoodLensMotion.gentleSpring())) togetherWith
                                                        (fadeOut(tween(140)) + shrinkVertically())
                                                }
                                            },
                                            label = "aiTakeawayTransition"
                                        ) { currentAiState ->
                                            when (currentAiState) {
                                                is UiState.Loading -> Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    PulsingDotsIndicator(
                                                        color = MintAccent,
                                                        dotSize = 6.dp,
                                                        spacing = 4.dp
                                                    )
                                                    Text(
                                                        text = "Writing a simpler explanation…",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MintSoft
                                                    )
                                                }
                                                is UiState.Success -> {
                                                    if (currentAiState.data.summary.isNotBlank()) {
                                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                            HorizontalDivider(
                                                                thickness = 0.5.dp,
                                                                color = Color.White.copy(alpha = 0.16f)
                                                            )
                                                            Text(
                                                                text = currentAiState.data.summary,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MintSoft
                                                            )
                                                        }
                                                    }
                                                }
                                                is UiState.Error -> Text(
                                                    text = "Could not load a simpler summary right now.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFFCD34D)
                                                )
                                                UiState.Idle -> Unit
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. Nutrition Facts Card with Segmented Serving Toggle & Stacked Bar
                            item {
                                FoodLensCard(modifier = Modifier.staggeredEntrance(3)) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Nutrition Facts",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                val subtitle = when (selectedBasis) {
                                                    NutritionBasis.PER_100G_OR_ML -> "Per ${product.baseUnitLabel}"
                                                    NutritionBasis.PER_SERVING -> product.servingSizeText?.let { "Per serving ($it)" } ?: "Per serving"
                                                    NutritionBasis.ENTIRE_PACKAGE -> product.quantityText?.let { "Whole pack ($it)" } ?: "Whole pack"
                                                }
                                                Text(
                                                    text = subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            // Segmented toggle
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(0.5.dp, semantic.subtleBorder)
                                            ) {
                                                Row(modifier = Modifier.padding(3.dp)) {
                                                    ServingPill(
                                                        label = product.baseUnitLabel,
                                                        selected = selectedBasis == NutritionBasis.PER_100G_OR_ML,
                                                        onClick = { selectedBasis = NutritionBasis.PER_100G_OR_ML }
                                                    )
                                                    if (servingAvailable) {
                                                        ServingPill(
                                                            label = "Serving",
                                                            selected = selectedBasis == NutritionBasis.PER_SERVING,
                                                            onClick = { selectedBasis = NutritionBasis.PER_SERVING }
                                                        )
                                                    } else if (packageAvailable) {
                                                        ServingPill(
                                                            label = "Pack",
                                                            selected = selectedBasis == NutritionBasis.ENTIRE_PACKAGE,
                                                            onClick = { selectedBasis = NutritionBasis.ENTIRE_PACKAGE }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (factsForView != null) {
                                            MacroStackedBar(facts = factsForView)
                                        }

                                        Column {
                                            assessment.nutrientRows.forEachIndexed { idx, row ->
                                                val isPositiveHigh = row.key in setOf("fiber", "protein")
                                                val note = when {
                                                    row.level == NutrientLevel.LOW && !isPositiveHigh -> "Low"
                                                    row.level == NutrientLevel.HIGH && !isPositiveHigh -> "High"
                                                    row.level == NutrientLevel.MEDIUM -> "Moderate"
                                                    row.level == NutrientLevel.HIGH && isPositiveHigh -> "Great source"
                                                    row.key == "energy" -> "Energy"
                                                    else -> null
                                                }
                                                val noteColor = when {
                                                    row.level == NutrientLevel.LOW && !isPositiveHigh -> semantic.positive
                                                    row.level == NutrientLevel.HIGH && isPositiveHigh -> MaterialTheme.colorScheme.secondary
                                                    row.level == NutrientLevel.HIGH && !isPositiveHigh -> semantic.negative
                                                    row.level == NutrientLevel.MEDIUM -> semantic.amber
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                                val friendlyLabel = when (row.label) {
                                                    "Energy" -> "Calories"
                                                    "Total fat" -> "Total Fat"
                                                    "Saturated fat" -> "Saturated Fat"
                                                    "Dietary fiber" -> "Fiber"
                                                    "Total sugars" -> "Sugar"
                                                    "Added sugars" -> "Added Sugar"
                                                    "Carbohydrates" -> "Carbs"
                                                    else -> row.label
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = friendlyLabel,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        if (note != null) {
                                                            Text(
                                                                text = note,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = noteColor
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = row.value?.let {
                                                            "${NutritionAnalysisEngine.formatNum(it)}${if (row.unit == "kcal") " cal" else row.unit}"
                                                        } ?: "—",
                                                        style = MaterialTheme.typography.bodyLarge.tabular(),
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                if (idx < assessment.nutrientRows.lastIndex) {
                                                    GroupedDivider(startIndent = 0.dp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. Expandable Accordions: Ingredients & Allergies + Extra Ingredients
                            item {
                                GroupedListSection(modifier = Modifier.staggeredEntrance(4)) {
                                    // Ingredients & allergies
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { ingredientsExpanded = !ingredientsExpanded }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Outlined.LocalGroceryStore,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Ingredients & allergies",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                val allergenSub = if (product.allergens.isNotEmpty()) {
                                                    "Contains: ${product.allergens.joinToString(", ")}"
                                                } else "No allergies listed"
                                                Text(
                                                    text = allergenSub,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (product.allergens.isNotEmpty()) NutriScoreC else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        val ingChevronRotation by animateFloatAsState(
                                            targetValue = if (ingredientsExpanded) 180f else 0f,
                                            animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
                                            label = "ingChevronRot"
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.graphicsLayer { rotationZ = ingChevronRotation }
                                        )
                                    }
                                    AnimatedVisibility(visible = ingredientsExpanded) {
                                        Column(
                                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            if (ingredients.isEmpty()) {
                                                Text(
                                                    text = "No ingredients listed for this food yet.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            } else {
                                                Text(
                                                    text = "Tap any ingredient to see what it is in plain words.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    ingredients.forEach { item ->
                                                        val isAllergen = IngredientKnowledgeBase.matchesDeclaredAllergen(item.name, product.allergens)
                                                        Surface(
                                                            onClick = { selectedIngredient = item },
                                                            shape = CircleShape,
                                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                                            border = BorderStroke(
                                                                width = if (isAllergen) 1.dp else 0.5.dp,
                                                                color = if (isAllergen) NutriScoreC else semantic.subtleBorder
                                                            )
                                                        ) {
                                                            Text(
                                                                text = item.name,
                                                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    GroupedDivider(startIndent = 0.dp)

                                    // Extra ingredients (Additives)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { extrasExpanded = !extrasExpanded }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Outlined.Science,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Added extras",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (product.additives.isEmpty()) {
                                                        "No extra additives listed"
                                                    } else {
                                                        "${product.additives.size} extra ingredient${if (product.additives.size == 1) "" else "s"}"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        val extrasChevronRotation by animateFloatAsState(
                                            targetValue = if (extrasExpanded) 180f else 0f,
                                            animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
                                            label = "extrasChevronRot"
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.graphicsLayer { rotationZ = extrasChevronRotation }
                                        )
                                    }
                                    AnimatedVisibility(visible = extrasExpanded) {
                                        Column(
                                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (product.additives.isEmpty()) {
                                                Text(
                                                    text = "None listed on this package.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            } else {
                                                product.additives.forEach { additive ->
                                                    val cleanName = additive.removePrefix("en:").replace("-", " ")
                                                        .replaceFirstChar { it.uppercase() }
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(12.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = cleanName,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                fontWeight = FontWeight.Medium,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Surface(
                                                                shape = CircleShape,
                                                                color = MaterialTheme.colorScheme.secondaryContainer
                                                            ) {
                                                                Text(
                                                                    text = "Listed",
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 6. Healthier Swaps Card
                            item {
                                val swapsInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { onViewAlternatives(product.barcode) },
                                    interactionSource = swapsInteraction,
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.5.dp, semantic.subtleBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .staggeredEntrance(5)
                                        .pressScale(swapsInteraction, pressedScale = 0.98f)
                                        .testTag("product_alternatives_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Outlined.SwapHoriz,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = "See healthier swaps",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Similar foods with a higher score",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Icon(
                                            Icons.Outlined.SwapHoriz,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }

                            // Secondary Actions: Scan another / Report wrong info
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onScanAnother,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp),
                                        shape = CircleShape,
                                        border = BorderStroke(0.5.dp, semantic.subtleBorder)
                                    ) {
                                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Scan another", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { showReportDialog = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp),
                                        shape = CircleShape,
                                        border = BorderStroke(0.5.dp, semantic.subtleBorder)
                                    ) {
                                        Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Report mistake", maxLines = 1)
                                    }
                                }
                            }

                            // Source attribution
                            if (!product.sourceUrl.isNullOrBlank()) {
                                item {
                                    Surface(
                                        onClick = {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(product.sourceUrl)))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Info from Open Food Facts. Tap to view the original page.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = "Open source",
                                                modifier = Modifier.size(15.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Action Bar matching Stitch ProductNutritionDetail.html
            if (currentProduct != null) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val compareInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCompare(currentProduct)
                                },
                                interactionSource = compareInteraction,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .pressScale(compareInteraction, pressedScale = 0.96f)
                                    .testTag("product_compare_button")
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Outlined.CompareArrows,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Compare food",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            val shareInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    shareProduct(currentProduct)
                                },
                                interactionSource = shareInteraction,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, semantic.subtleBorder),
                                modifier = Modifier
                                    .size(50.dp)
                                    .pressScale(shareInteraction, pressedScale = 0.90f)
                                    .testTag("product_share_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Outlined.Share,
                                        contentDescription = stringResource(R.string.action_share),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Plain Ingredient Explanation Sheet
    selectedIngredient?.let { item ->
        val isAdditive = IngredientKnowledgeBase.isLikelyAdditive(item.name)
        val isAllergen = currentProduct != null &&
            IngredientKnowledgeBase.matchesDeclaredAllergen(item.name, currentProduct.allergens)
        ModalBottomSheet(onDismissRequest = { selectedIngredient = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        isAllergen -> semantic.negativeContainer
                        isAdditive -> semantic.amberContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = when {
                            isAllergen -> "Common allergy"
                            isAdditive -> "Added extra"
                            else -> "Ingredient"
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isAllergen -> semantic.negative
                            isAdditive -> semantic.amber
                            else -> MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
                Text(
                    text = item.explanation?.title ?: item.name,
                    style = MaterialTheme.typography.headlineSmall
                )
                if (item.explanation != null) {
                    Text("What it is", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Text(item.explanation.whatItIs, style = MaterialTheme.typography.bodyMedium)
                    Text("Why it's in here", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Text(item.explanation.whyUsed, style = MaterialTheme.typography.bodyMedium)
                    Text("Good to know", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Text(item.explanation.considerations, style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        text = "This ingredient is listed on the package. Tap \"Explain simply\" above for a plain-English summary.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    if (showReportDialog && currentProduct != null) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report a mistake") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(1000) },
                    label = { Text("What looks wrong?") },
                    placeholder = { Text("e.g., Sugar doesn't match the box") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitReport(currentProduct.barcode, reason)
                        showReportDialog = false
                    },
                    enabled = reason.isNotBlank() && !isSubmittingReport
                ) {
                    Text("Send")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun ServingPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = if (reducedMotion) tween(0) else tween(200),
        label = "servingPillBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (reducedMotion) tween(0) else tween(200),
        label = "servingPillFg"
    )
    Surface(
        onClick = {
            if (!selected) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        },
        interactionSource = interactionSource,
        modifier = Modifier.pressScale(interactionSource, pressedScale = 0.93f),
        shape = CircleShape,
        color = bgColor
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fgColor
        )
    }
}

private fun buildPlainTakeaway(
    product: FoodProduct,
    assessment: com.example.domain.model.NutritionAssessment
): String {
    val parts = mutableListOf<String>()
    if (assessment.strengths.isNotEmpty()) {
        parts.add(assessment.strengths.first())
    }
    if (assessment.concerns.isNotEmpty()) {
        parts.add("Watch out: ${assessment.concerns.first().lowercase()}.")
    }
    if (parts.isEmpty()) {
        val hasAnyNutrient = product.nutritionPer100.let { n ->
            listOf(
                n.energyKcal, n.totalFatG, n.saturatedFatG,
                n.carbohydratesG, n.totalSugarsG, n.addedSugarsG,
                n.fiberG, n.proteinG, n.sodiumMg, n.saltG
            ).any { it != null }
        }
        return when {
            product.nutriScoreGrade == NutriScoreGrade.UNKNOWN && !hasAnyNutrient ->
                "Nutrition facts aren't listed for ${product.name} yet. Scan the label on the back to calculate a score."
            product.nutriScoreGrade == NutriScoreGrade.UNKNOWN ->
                "No official grade is listed for ${product.name} yet. Check the nutrition facts below for the full picture."
            else ->
                "${product.name} is rated ${gradePlainDescription(product.nutriScoreGrade).lowercase()}. Check the nutrition list below for the full picture."
        }
    }
    return parts.joinToString(" ")
}
