package com.example.feature.product

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.common.UiState
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MacroDonutChart
import com.example.core.designsystem.NovaBadge
import com.example.core.designsystem.ProductThumbnail
import com.example.data.repository.ProductLookupResult
import com.example.domain.model.AiProductExplanation
import com.example.domain.model.FoodProduct
import com.example.domain.model.IngredientItem
import com.example.domain.model.NutritionBasis
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.nutrition.IngredientKnowledgeBase
import com.example.domain.nutrition.NutritionAnalysisEngine

private enum class AnalysisTab(val label: String) {
    OVERVIEW("Overview"),
    NUTRITION("Nutrition"),
    INGREDIENTS("Ingredients")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductResultScreen(
    barcode: String,
    isLoading: Boolean,
    lookupResult: ProductLookupResult?,
    isFavorite: Boolean,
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
    var selectedBasis by remember { mutableStateOf(NutritionBasis.PER_100G_OR_ML) }
    var selectedTab by remember { mutableStateOf(AnalysisTab.OVERVIEW) }
    var selectedIngredient by remember { mutableStateOf<IngredientItem?>(null) }
    var showReportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(barcode) {
        onLoad(false)
    }

    val currentProduct = (lookupResult as? ProductLookupResult.Found)?.product
    val semantic = LocalFoodLensColors.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text("Food Analysis", maxLines = 1, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("product_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (currentProduct != null) {
                        IconButton(
                            onClick = { onToggleFavorite(currentProduct) },
                            modifier = Modifier.testTag("product_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove from favorites" else "Save to favorites",
                                tint = if (isFavorite) semantic.negative else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                val score = NutritionAnalysisEngine.computeFoodLensScore(currentProduct).score
                                val scoreText = score?.let { "FoodLens Index: $it/100" } ?: "Nutri-Score: ${currentProduct.nutriScoreGrade.label}"
                                val text = "${currentProduct.name} (${currentProduct.barcode}) — $scoreText. Scanned with FoodLens."
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(share, "Share product"))
                            },
                            modifier = Modifier.testTag("product_share_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.action_share))
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when {
                isLoading || lookupResult == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Analyzing $barcode…",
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
                                .background(semantic.mintContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = stringResource(R.string.product_not_found_title),
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.product_not_found_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Barcode ${lookupResult.barcode}",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { onScanLabel(lookupResult.barcode) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("product_scan_label_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.product_scan_label_cta))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onLoad(true) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_retry))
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
                        Text("Connection issue", style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = lookupResult.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { onLoad(true) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_retry))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onScanLabel(lookupResult.barcode) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.product_scan_label_cta))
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
                    val servingAvailable = product.nutritionPerServing != null || (product.servingSizeValue != null && product.servingSizeValue > 0)
                    val packageAvailable = product.packageSizeValue != null && product.packageSizeValue > 0

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 700.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // A. Product Identity Header (flat hairline surface)
                        item {
                            FoodLensCard {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProductThumbnail(
                                        imageUrl = product.imageUrl,
                                        contentDescription = product.name,
                                        size = 72.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (!product.brand.isNullOrBlank()) {
                                            Text(
                                                text = product.brand.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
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
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = if (lookupResult.fromCache) "Cached" else "Live",
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = listOfNotNull(product.quantityText, product.barcode).joinToString(" · "),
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

                        // B. Allergy Notice Banner (if triggered)
                        if (assessment.allergenConflicts.isNotEmpty()) {
                            item {
                                FoodLensCard(
                                    containerColor = semantic.negativeContainer,
                                    borderColor = semantic.negative.copy(alpha = 0.3f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = semantic.negative, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Allergy notice: ${assessment.allergenConflicts.joinToString(", ")}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = semantic.negative
                                            )
                                            Text(
                                                text = stringResource(R.string.product_allergen_warning),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // C. Precision 0-100 Score Hero
                        item {
                            HealthScoreHeroCard(product = product, scoreResult = scoreResult)
                        }

                        // D. Crisp flat segmented tab switcher
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(0.5.dp, semantic.subtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    AnalysisTab.entries.forEach { tab ->
                                        val isSelected = tab == selectedTab
                                        Surface(
                                            onClick = { selectedTab = tab },
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                                            border = if (isSelected) BorderStroke(0.5.dp, semantic.subtleBorder) else null,
                                            shadowElevation = 0.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("analysis_tab_${tab.name.lowercase()}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // E. Animated Tab Body
                        item {
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "analysisTabBody"
                            ) { tab ->
                                when (tab) {
                                    AnalysisTab.OVERVIEW -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AiSummaryCard(
                                            product = product,
                                            assessment = assessment,
                                            aiState = aiState,
                                            onExplainWithAi = onExplainWithAi
                                        )

                                        val per100 = product.nutritionPer100
                                        if (per100.carbohydratesG != null || per100.totalFatG != null || per100.proteinG != null) {
                                            FoodLensCard {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("Macro snapshot (${product.baseUnitLabel})", style = MaterialTheme.typography.titleMedium)
                                                        TextButton(onClick = { selectedTab = AnalysisTab.NUTRITION }) {
                                                            Text("Details")
                                                        }
                                                    }
                                                    MacroDonutChart(facts = per100)
                                                }
                                            }
                                        }

                                        FoodLensCard {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(stringResource(R.string.product_processing_title), style = MaterialTheme.typography.titleMedium)
                                                    NovaBadge(novaGroup = product.novaGroup)
                                                }
                                                Text(
                                                    text = assessment.novaExplanation ?: "NOVA processing classification is unavailable for this product.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    AnalysisTab.NUTRITION -> NutritionBreakdownSection(
                                        product = product,
                                        assessment = assessment,
                                        selectedBasis = selectedBasis,
                                        servingAvailable = servingAvailable,
                                        packageAvailable = packageAvailable,
                                        onSelectBasis = { selectedBasis = it }
                                    )

                                    AnalysisTab.INGREDIENTS -> IngredientIntelligenceSection(
                                        product = product,
                                        ingredients = ingredients,
                                        onSelectIngredient = { selectedIngredient = it }
                                    )
                                }
                            }
                        }

                        // F. Actions
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { onViewAlternatives(product.barcode) },
                                        modifier = Modifier.weight(1f).height(50.dp).testTag("product_alternatives_button"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.product_view_alternatives), maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { onCompare(product) },
                                        modifier = Modifier.weight(1f).height(50.dp).testTag("product_compare_button"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.action_compare), maxLines = 1)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = onScanAnother,
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Scan another", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { showReportDialog = true },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Report issue", maxLines = 1)
                                    }
                                }
                            }
                        }

                        // G. Attribution
                        if (!product.sourceUrl.isNullOrBlank()) {
                            item {
                                Surface(
                                    onClick = {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(product.sourceUrl)))
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    border = BorderStroke(1.dp, semantic.subtleBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = stringResource(R.string.product_attribution),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open source record",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(12.dp)) }
                    }
                }
            }
        }
    }

    // Enriched Ingredient Explanation Bottom Sheet
    selectedIngredient?.let { item ->
        val isAdditive = IngredientKnowledgeBase.isLikelyAdditive(item.name)
        val isAllergen = currentProduct != null &&
            IngredientKnowledgeBase.matchesDeclaredAllergen(item.name, currentProduct.allergens)
        ModalBottomSheet(onDismissRequest = { selectedIngredient = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        isAllergen -> semantic.negativeContainer
                        isAdditive -> semantic.amberContainer
                        else -> semantic.mintContainer
                    }
                ) {
                    Text(
                        text = when {
                            isAllergen -> "Declared allergen match"
                            isAdditive -> "Additive / functional ingredient"
                            else -> "Ingredient"
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isAllergen -> semantic.negative
                            isAdditive -> semantic.amber
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                }
                Text(
                    text = item.explanation?.title ?: item.name,
                    style = MaterialTheme.typography.headlineSmall
                )
                if (item.explanation != null) {
                    Text("What it is", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(item.explanation.whatItIs, style = MaterialTheme.typography.bodyMedium)
                    Text("Why it is used", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(item.explanation.whyUsed, style = MaterialTheme.typography.bodyMedium)
                    Text("Considerations", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(item.explanation.considerations, style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        text = "This ingredient is listed on the product label. FoodLens avoids unsupported claims about unfamiliar ingredients — tap \"Explain with AI\" on the Overview tab or verify details on the package.",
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
            title = { Text(stringResource(R.string.product_report_incorrect)) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(1000) },
                    label = { Text("What needs correction?") },
                    placeholder = { Text("e.g., Sugar per 100g differs from package") },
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
                    Text("Submit")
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
