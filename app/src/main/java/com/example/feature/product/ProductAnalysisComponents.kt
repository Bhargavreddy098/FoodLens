package com.example.feature.product

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EggAlt
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.common.UiState
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensScoreRing
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MacroDonutChart
import com.example.core.designsystem.NovaBadge
import com.example.core.designsystem.NutriScoreBadge
import com.example.core.designsystem.NutriScoreScaleRow
import com.example.core.designsystem.NutrientBar
import com.example.core.designsystem.NutrientMetricTile
import com.example.core.designsystem.NutrientRangeBar
import com.example.core.designsystem.foodLensScoreColor
import com.example.core.designsystem.tabular
import com.example.domain.model.AiProductExplanation
import com.example.domain.model.FoodProduct
import com.example.domain.model.IngredientItem
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientLevel
import com.example.domain.model.NutritionAssessment
import com.example.domain.model.NutritionBasis
import com.example.domain.nutrition.IngredientKnowledgeBase
import com.example.domain.nutrition.NutritionAnalysisEngine

@Composable
internal fun HealthScoreHeroCard(
    product: FoodProduct,
    scoreResult: NutritionAnalysisEngine.FoodLensScoreResult
) {
    val semantic = LocalFoodLensColors.current
    val accent = foodLensScoreColor(scoreResult.score)

    FoodLensCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FoodLensScoreRing(
                    score = scoreResult.score,
                    label = if (scoreResult.score != null) scoreResult.tierLabel else "No data",
                    size = 100.dp,
                    strokeWidth = 8.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EyebrowLabel(text = "FoodLens Index")
                    Text(
                        text = scoreResult.tierLabel,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (product.nutriScoreGrade != NutriScoreGrade.UNKNOWN) {
                            NutriScoreBadge(grade = product.nutriScoreGrade, compact = true)
                        }
                        NovaBadge(novaGroup = product.novaGroup)
                    }
                    if (product.additives.isNotEmpty()) {
                        Text(
                            text = "${product.additives.size} additive${if (product.additives.size == 1) "" else "s"} reported",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = semantic.amber,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (product.nutriScoreGrade != NutriScoreGrade.UNKNOWN) {
                NutriScoreScaleRow(grade = product.nutriScoreGrade)
            }

            Text(
                text = scoreResult.methodologyCaption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun AiSummaryCard(
    product: FoodProduct,
    assessment: NutritionAssessment,
    aiState: UiState<AiProductExplanation>,
    onExplainWithAi: (FoodProduct) -> Unit
) {
    val semantic = LocalFoodLensColors.current
    FoodLensCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.product_summary_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                TextButton(
                    onClick = { onExplainWithAi(product) },
                    enabled = aiState !is UiState.Loading,
                    modifier = Modifier.testTag("product_explain_ai_button")
                ) {
                    Text(
                        text = stringResource(R.string.product_ai_explain),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Text(
                text = assessment.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (assessment.strengths.isNotEmpty() || assessment.concerns.isNotEmpty()) {
                GroupedDivider(startIndent = 0.dp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    assessment.strengths.forEach { s ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = semantic.positive,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp)
                            )
                            Text(s, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    assessment.concerns.forEach { c ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = semantic.amber,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp)
                            )
                            Text(c, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            if (assessment.servingConsideration != null) {
                Text(
                    text = assessment.servingConsideration,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (assessment.preferenceMatches.isNotEmpty() || assessment.preferenceConflicts.isNotEmpty()) {
                GroupedDivider(startIndent = 0.dp)
                EyebrowLabel(text = "Personal fit")
                assessment.preferenceMatches.forEach {
                    Text("• $it", style = MaterialTheme.typography.bodySmall, color = semantic.positive)
                }
                assessment.preferenceConflicts.forEach {
                    Text("• $it", style = MaterialTheme.typography.bodySmall, color = semantic.amber)
                }
            }

            when (aiState) {
                is UiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(semantic.mintContainer.copy(alpha = 0.45f))
                            .padding(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Analyzing ingredients & nutrition with AI…", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is UiState.Error -> {
                    Text(
                        text = aiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.amber
                    )
                }
                is UiState.Success -> {
                    val exp = aiState.data
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = semantic.mintContainer.copy(alpha = 0.42f),
                        border = BorderStroke(0.5.dp, semantic.mint.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EyebrowLabel(
                                text = if (exp.isFromCache) "AI Insight · cached" else "AI Insight",
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (exp.summary.isNotBlank()) {
                                Text(exp.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                            exp.ingredientExplanations.take(4).forEach { ie ->
                                Text(
                                    text = "${ie.ingredient}: ${ie.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (exp.limitations.isNotEmpty()) {
                                Text(
                                    text = "Notes: ${exp.limitations.joinToString("; ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                UiState.Idle -> Unit
            }
        }
    }
}

@Composable
internal fun NutritionBreakdownSection(
    product: FoodProduct,
    assessment: NutritionAssessment,
    selectedBasis: NutritionBasis,
    servingAvailable: Boolean,
    packageAvailable: Boolean,
    onSelectBasis: (NutritionBasis) -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val (factsForChart, _) = NutritionAnalysisEngine.resolveFactsForBasis(product, selectedBasis)
    val rowByKey = assessment.nutrientRows.associateBy { it.key }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Basis pills
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedBasis == NutritionBasis.PER_100G_OR_ML,
                onClick = { onSelectBasis(NutritionBasis.PER_100G_OR_ML) },
                label = { Text(if (product.isBeverage) stringResource(R.string.product_basis_100ml) else stringResource(R.string.product_basis_100g)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.mintContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedBasis == NutritionBasis.PER_100G_OR_ML,
                    borderColor = semantic.subtleBorder,
                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            )
            FilterChip(
                selected = selectedBasis == NutritionBasis.PER_SERVING,
                onClick = { onSelectBasis(NutritionBasis.PER_SERVING) },
                enabled = servingAvailable,
                label = { Text(stringResource(R.string.product_basis_serving)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.mintContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = servingAvailable,
                    selected = selectedBasis == NutritionBasis.PER_SERVING,
                    borderColor = semantic.subtleBorder,
                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            )
            FilterChip(
                selected = selectedBasis == NutritionBasis.ENTIRE_PACKAGE,
                onClick = { onSelectBasis(NutritionBasis.ENTIRE_PACKAGE) },
                enabled = packageAvailable,
                label = { Text(stringResource(R.string.product_basis_package)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.mintContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = packageAvailable,
                    selected = selectedBasis == NutritionBasis.ENTIRE_PACKAGE,
                    borderColor = semantic.subtleBorder,
                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            )
        }

        // Precision Macro Donut Chart Card
        if (factsForChart != null && (factsForChart.carbohydratesG != null || factsForChart.totalFatG != null || factsForChart.proteinG != null)) {
            FoodLensCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EyebrowLabel(text = "Energy & macro balance")
                    MacroDonutChart(facts = factsForChart)
                }
            }
        }

        // Clinical 3-Zone Reference Range Bars (Low / Medium / High per 100g or 100ml UK FSA thresholds)
        if (selectedBasis == NutritionBasis.PER_100G_OR_ML) {
            val isDrink = product.isBeverage
            val sugarsRow = rowByKey["sugars"]
            val satFatRow = rowByKey["saturated_fat"]
            val fatRow = rowByKey["fat"]
            val saltRow = rowByKey["salt"]
            val hasAnyRange = listOf(sugarsRow, satFatRow, fatRow, saltRow).any { it?.value != null }
            if (hasAnyRange) {
                FoodLensCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EyebrowLabel(text = "Reference ranges")
                            Text(
                                text = "Low · Med · High",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (sugarsRow?.value != null) {
                            NutrientRangeBar(
                                label = sugarsRow.label,
                                valueText = "${NutritionAnalysisEngine.formatNum(sugarsRow.value)} ${sugarsRow.unit}",
                                value = sugarsRow.value,
                                lowMax = if (isDrink) 2.5 else 5.0,
                                moderateMax = if (isDrink) 11.25 else 22.5,
                                maxScale = if (isDrink) 15.0 else 30.0,
                                level = sugarsRow.level,
                                referenceNote = product.baseUnitLabel
                            )
                        }
                        if (fatRow?.value != null) {
                            NutrientRangeBar(
                                label = fatRow.label,
                                valueText = "${NutritionAnalysisEngine.formatNum(fatRow.value)} ${fatRow.unit}",
                                value = fatRow.value,
                                lowMax = if (isDrink) 1.5 else 3.0,
                                moderateMax = if (isDrink) 8.75 else 17.5,
                                maxScale = if (isDrink) 14.0 else 28.0,
                                level = fatRow.level,
                                referenceNote = product.baseUnitLabel
                            )
                        }
                        if (satFatRow?.value != null) {
                            NutrientRangeBar(
                                label = satFatRow.label,
                                valueText = "${NutritionAnalysisEngine.formatNum(satFatRow.value)} ${satFatRow.unit}",
                                value = satFatRow.value,
                                lowMax = if (isDrink) 0.75 else 1.5,
                                moderateMax = if (isDrink) 2.5 else 5.0,
                                maxScale = if (isDrink) 4.0 else 8.0,
                                level = satFatRow.level,
                                referenceNote = product.baseUnitLabel
                            )
                        }
                        if (saltRow?.value != null) {
                            NutrientRangeBar(
                                label = saltRow.label,
                                valueText = "${NutritionAnalysisEngine.formatNum(saltRow.value)} ${saltRow.unit}",
                                value = saltRow.value,
                                lowMax = 0.3,
                                moderateMax = 1.5,
                                maxScale = 2.5,
                                level = saltRow.level,
                                referenceNote = product.baseUnitLabel
                            )
                        }
                    }
                }
            }
        }

        // Compact 2-Column Metric Grid
        val gridRows = listOf(
            Triple("energy", Icons.Outlined.LocalFireDepartment, semantic.amber) to
                Triple("sugars", Icons.Outlined.WaterDrop, levelColor(rowByKey["sugars"]?.level, positiveHigh = false)),
            Triple("fat", Icons.Outlined.Opacity, levelColor(rowByKey["fat"]?.level, positiveHigh = false)) to
                Triple("salt", Icons.Outlined.Bolt, levelColor(rowByKey["salt"]?.level, positiveHigh = false)),
            Triple("protein", Icons.Outlined.EggAlt, levelColor(rowByKey["protein"]?.level, positiveHigh = true)) to
                Triple("fiber", Icons.Outlined.Grain, levelColor(rowByKey["fiber"]?.level, positiveHigh = true))
        )

        gridRows.forEach { (leftSpec, rightSpec) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val leftRow = rowByKey[leftSpec.first]
                val rightRow = rowByKey[rightSpec.first]
                NutrientMetricTile(
                    label = leftRow?.label ?: leftSpec.first,
                    valueText = leftRow?.value?.let { "${NutritionAnalysisEngine.formatNum(it)} ${leftRow.unit}" } ?: "—",
                    icon = leftSpec.second,
                    accentColor = leftSpec.third,
                    progressFraction = leftRow?.progressFraction,
                    level = leftRow?.level,
                    modifier = Modifier.weight(1f)
                )
                NutrientMetricTile(
                    label = rightRow?.label ?: rightSpec.first,
                    valueText = rightRow?.value?.let { "${NutritionAnalysisEngine.formatNum(it)} ${rightRow.unit}" } ?: "—",
                    icon = rightSpec.second,
                    accentColor = rightSpec.third,
                    progressFraction = rightRow?.progressFraction,
                    level = rightRow?.level,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Full nutrient table with hairline dividers and tabular numerals
        FoodLensCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EyebrowLabel(text = "Full nutrient table")

                assessment.nutrientRows.forEachIndexed { idx, row ->
                    val isPositiveHigh = row.key in setOf("fiber", "protein")
                    val barColor = if (row.level != null) {
                        levelColor(row.level, isPositiveHigh)
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.label + if (row.calculatedFromSource) " *" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (row.level != null) {
                                    Text(
                                        text = row.level.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = barColor,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                }
                                Text(
                                    text = if (row.value != null) "${NutritionAnalysisEngine.formatNum(row.value)} ${row.unit}" else "—",
                                    style = MaterialTheme.typography.titleSmall.tabular(),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (row.progressFraction != null) {
                            NutrientBar(fraction = row.progressFraction, color = barColor)
                        }
                        if (row.referenceNote != null) {
                            Text(
                                text = row.referenceNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (idx < assessment.nutrientRows.lastIndex) {
                        GroupedDivider(startIndent = 0.dp)
                    }
                }

                Text(
                    text = assessment.methodologyNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (assessment.dataCompletenessNote != null) {
                    Text(
                        text = assessment.dataCompletenessNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IngredientIntelligenceSection(
    product: FoodProduct,
    ingredients: List<IngredientItem>,
    onSelectIngredient: (IngredientItem) -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val additiveCount = ingredients.count { IngredientKnowledgeBase.isLikelyAdditive(it.name) }
    val allergenMatches = ingredients.count {
        IngredientKnowledgeBase.matchesDeclaredAllergen(it.name, product.allergens)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    EyebrowLabel(text = stringResource(R.string.product_ingredients_title))
                    if (ingredients.isNotEmpty()) {
                        Text(
                            text = "${ingredients.size} items",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (ingredients.isEmpty()) {
                    Text(
                        text = "Ingredient list not provided by the data source.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CountPill(
                            label = "${maxOf(additiveCount, product.additives.size)} additive${if (maxOf(additiveCount, product.additives.size) == 1) "" else "s"}",
                            color = semantic.amber,
                            container = semantic.amberContainer
                        )
                        if (allergenMatches > 0 || product.allergens.isNotEmpty()) {
                            CountPill(
                                label = "${product.allergens.size} allergen${if (product.allergens.size == 1) "" else "s"}",
                                color = semantic.negative,
                                container = semantic.negativeContainer
                            )
                        }
                    }

                    Text(
                        text = "Tap any pill for neutral context. Amber flags likely additives; coral flags declared allergens.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        ingredients.forEach { item ->
                            val isAdditive = IngredientKnowledgeBase.isLikelyAdditive(item.name)
                            val isAllergen = IngredientKnowledgeBase.matchesDeclaredAllergen(item.name, product.allergens)
                            val (bg, border, fg) = when {
                                isAllergen -> Triple(semantic.negativeContainer, semantic.negative.copy(alpha = 0.4f), semantic.negative)
                                isAdditive -> Triple(semantic.amberContainer, semantic.amber.copy(alpha = 0.4f), semantic.amber)
                                else -> Triple(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), semantic.subtleBorder, MaterialTheme.colorScheme.onSurface)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = BorderStroke(0.5.dp, border),
                                modifier = Modifier.clickable { onSelectIngredient(item) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (isAdditive || isAllergen) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(fg)
                                        )
                                    }
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = fg
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (product.additives.isNotEmpty()) {
            FoodLensCard(
                containerColor = semantic.amberContainer.copy(alpha = 0.4f),
                borderColor = semantic.amber.copy(alpha = 0.25f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Science, contentDescription = null, tint = semantic.amber, modifier = Modifier.size(16.dp))
                        EyebrowLabel(text = "Reported additives", color = semantic.amber)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        product.additives.forEach { additive ->
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, semantic.amber.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = additive.uppercase(),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = semantic.amber
                                )
                            }
                        }
                    }
                }
            }
        }

        FoodLensCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EyebrowLabel(text = stringResource(R.string.product_allergens_title))
                Text(
                    text = "Declared: " + if (product.allergens.isNotEmpty()) product.allergens.joinToString(", ") else if (product.allergensKnown) "None declared in source data" else "Information unavailable",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Traces: " + if (product.traces.isNotEmpty()) product.traces.joinToString(", ") else "Not reported",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.product_allergen_warning),
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.amber
                )
            }
        }
    }
}

@Composable
private fun CountPill(
    label: String,
    color: Color,
    container: Color
) {
    Surface(
        shape = CircleShape,
        color = container
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.tabular(),
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
internal fun levelColor(level: NutrientLevel?, positiveHigh: Boolean): Color {
    val semantic = LocalFoodLensColors.current
    return when (level) {
        NutrientLevel.LOW -> if (positiveHigh) semantic.amber else semantic.positive
        NutrientLevel.MEDIUM -> semantic.amber
        NutrientLevel.HIGH -> if (positiveHigh) semantic.positive else semantic.negative
        null -> MaterialTheme.colorScheme.primary
    }
}
