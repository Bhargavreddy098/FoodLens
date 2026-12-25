package com.example.feature.capture

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.common.UiState
import com.example.core.designsystem.CalAiCaloriesBannerCard
import com.example.core.designsystem.CalAiCircleIconButton
import com.example.core.designsystem.CalAiMacroStatCard
import com.example.core.designsystem.CalAiMacroThreeColumnRow
import com.example.core.designsystem.CalAiPagerDots
import com.example.core.designsystem.CalAiPrimaryPillButton
import com.example.core.designsystem.CalAiSelectablePill
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.tabular
import com.example.domain.model.AdaptiveMealAnalysis
import com.example.domain.model.ClarificationQuestion
import com.example.domain.model.MealIngredientEstimate
import com.example.domain.model.MealSlot
import com.example.domain.model.SavedMealMemory
import com.example.domain.nutrition.NutritionCalculationEngine
import kotlin.math.roundToInt

/**
 * Cal AI–inspired AI Meal Analysis Result screen (matching attached screenshot #3):
 * Edge-to-edge hero food image, overlapping white rounded sheet, editable title card,
 * prominent bordered Calories card, 3-column Macro cards with pagination dots for
 * Fiber / Sugar / Sodium / Uncertainty, Personal Meal Memory suggestion, clarification sheet,
 * editable Meal Items list, and sticky full-width black pill CTA.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiMealAnalysisScreen(
    analysisState: UiState<AdaptiveMealAnalysis>,
    savedMemories: List<SavedMealMemory>,
    defaultSlot: MealSlot,
    onUpdateAnalysis: (AdaptiveMealAnalysis) -> Unit,
    onApplyMemory: (SavedMealMemory) -> Unit,
    onConfirmLog: (AdaptiveMealAnalysis, MealSlot, Boolean) -> Unit,
    onBack: () -> Unit,
    onRetryManual: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    var metricPage by remember { mutableIntStateOf(0) }
    var selectedSlot by remember { mutableStateOf(defaultSlot) }
    var saveToMemory by remember { mutableStateOf(false) }
    var showEditTitleDialog by remember { mutableStateOf(false) }
    var showClarificationsSheet by remember { mutableStateOf(false) }
    var dismissedMemoryId by remember { mutableStateOf<String?>(null) }

    when (analysisState) {
        UiState.Idle, UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.statusBars),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Analyzing your meal…",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Identifying ingredients, cooking method, and estimating portions with honest ranges.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is UiState.Error -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                CalAiCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Couldn't analyze this meal",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = analysisState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalAiPrimaryPillButton(
                        text = "Search or log manually",
                        onClick = onRetryManual
                    )
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Go back", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        is UiState.Success -> {
            val analysis = analysisState.data
            val totals = remember(analysis.ingredients) {
                NutritionCalculationEngine.aggregateIngredients(analysis.ingredients)
            }
            val range = remember(analysis.ingredients) {
                NutritionCalculationEngine.sumRangeCalories(analysis.ingredients)
            }
            val matchedMemory = remember(analysis.matchedMemoryId, savedMemories, dismissedMemoryId) {
                analysis.matchedMemoryId?.takeIf { it != dismissedMemoryId }?.let { mid ->
                    savedMemories.firstOrNull { it.id == mid }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 128.dp)
                ) {
                    // Edge-to-edge hero photo matching screenshot #3
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .background(semantic.surfaceLow)
                        ) {
                            if (!analysis.localImageUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = Uri.parse(analysis.localImageUri),
                                    contentDescription = analysis.mealName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Restaurant,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        if (!analysis.detectedCuisine.isNullOrBlank()) {
                                            Text(
                                                text = analysis.detectedCuisine,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // Translucent circular back & overflow buttons over hero
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CalAiCircleIconButton(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    onClick = onBack,
                                    containerColor = Color.Black.copy(alpha = 0.36f),
                                    iconTint = Color.White,
                                    testTag = "ai_result_back"
                                )
                                CalAiCircleIconButton(
                                    icon = Icons.Outlined.MoreHoriz,
                                    contentDescription = "Clarify details",
                                    onClick = { showClarificationsSheet = true },
                                    containerColor = Color.Black.copy(alpha = 0.36f),
                                    iconTint = Color.White
                                )
                            }
                        }
                    }

                    // Overlapping rounded white sheet container
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = (-24).dp),
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Editable meal title card matching screenshot #3
                                Surface(
                                    onClick = { showEditTitleDialog = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, semantic.subtleBorder),
                                    modifier = Modifier.fillMaxWidth().testTag("ai_meal_title_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = analysis.mealName,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val meta = listOfNotNull(
                                                analysis.detectedCuisine,
                                                analysis.cookingMethod
                                            ).joinToString(" · ")
                                            if (meta.isNotBlank()) {
                                                Text(
                                                    text = meta,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Edit meal name",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Personal Meal Memory suggestion (never silently overwrites)
                                if (matchedMemory != null) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = semantic.mintContainer,
                                        border = BorderStroke(1.dp, semantic.positive.copy(alpha = 0.25f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = semantic.positive,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Saved meal match: ${matchedMemory.name}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = semantic.positive
                                                )
                                            }
                                            Text(
                                                text = "Use your previously confirmed quantities (${matchedMemory.totalCalories.roundToInt()} cal) or keep this scan estimate?",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                CalAiSelectablePill(
                                                    label = "Use saved",
                                                    selected = true,
                                                    onClick = { onApplyMemory(matchedMemory) }
                                                )
                                                CalAiSelectablePill(
                                                    label = "Keep scan",
                                                    selected = false,
                                                    onClick = { dismissedMemoryId = matchedMemory.id }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Prominent Calories card
                                val rangeBadge = if (range.first != null && range.second != null) {
                                    "${range.first!!.roundToInt()}–${range.second!!.roundToInt()} range"
                                } else null

                                CalAiCaloriesBannerCard(
                                    caloriesText = "${totals.calories?.roundToInt() ?: 0}",
                                    subtitle = "Calories (est.)",
                                    trailingBadge = rangeBadge
                                )

                                // 3-column Macro cards OR Micronutrients page
                                if (metricPage == 0) {
                                    CalAiMacroThreeColumnRow(
                                        proteinText = totals.proteinG?.let { "${it.roundToInt()}g" } ?: "—",
                                        carbsText = totals.carbsG?.let { "${it.roundToInt()}g" } ?: "—",
                                        fatsText = totals.fatG?.let { "${it.roundToInt()}g" } ?: "—"
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CalAiMacroStatCard(
                                            label = "Fiber",
                                            valueText = totals.fiberG?.let { "${it.roundToInt()}g" } ?: "—",
                                            icon = Icons.Outlined.Grain,
                                            accentColor = semantic.positive,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CalAiMacroStatCard(
                                            label = "Sugar",
                                            valueText = totals.sugarG?.let { "${it.roundToInt()}g" } ?: "—",
                                            icon = Icons.Outlined.LocalCafe,
                                            accentColor = semantic.protein,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CalAiMacroStatCard(
                                            label = "Sodium",
                                            valueText = totals.sodiumMg?.let { "${it.roundToInt()}mg" } ?: "—",
                                            icon = Icons.Outlined.Science,
                                            accentColor = semantic.fats,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CalAiPagerDots(
                                        pageCount = 2,
                                        currentPage = metricPage,
                                        onSelectPage = { metricPage = it }
                                    )
                                }

                                // Uncertainty & Clarification disclosure
                                if (analysis.clarifications.isNotEmpty() || !analysis.portionUncertaintyNote.isNullOrBlank()) {
                                    Surface(
                                        onClick = { if (analysis.clarifications.isNotEmpty()) showClarificationsSheet = true },
                                        shape = RoundedCornerShape(14.dp),
                                        color = semantic.surfaceLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (analysis.clarifications.isNotEmpty()) {
                                                        "Refine estimate (${analysis.clarifications.size} quick question${if (analysis.clarifications.size > 1) "s" else ""})"
                                                    } else {
                                                        "Transparency note"
                                                    },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = analysis.portionUncertaintyNote
                                                        ?: "Answering improves oil/portion accuracy.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (analysis.clarifications.isNotEmpty()) {
                                                Text(
                                                    text = "Clarify",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }

                                // Meal slot selector pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MealSlot.entries.forEach { slot ->
                                        CalAiSelectablePill(
                                            label = slot.label,
                                            selected = selectedSlot == slot,
                                            onClick = { selectedSlot = slot },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                // Meal Items Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Meal Items",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Surface(
                                        onClick = { saveToMemory = !saveToMemory },
                                        shape = CircleShape,
                                        color = if (saveToMemory) semantic.mintContainer else semantic.surfaceLow
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (saveToMemory) Icons.Rounded.Check else Icons.Outlined.BookmarkAdd,
                                                contentDescription = null,
                                                tint = if (saveToMemory) semantic.positive else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (saveToMemory) "Saved to memory" else "Remember meal",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (saveToMemory) semantic.positive else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Individual Editable Meal Item cards matching screenshot #3
                    items(analysis.ingredients, key = { it.id }) { ing ->
                        val itemMacros = ing.calculatedMacros()
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 5.dp)
                                .offset(y = (-24).dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, semantic.subtleBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ing.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ing.quantityGrams.roundToInt()}g · ${itemMacros.calories?.roundToInt() ?: "—"} cal",
                                        style = MaterialTheme.typography.bodySmall.tabular(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val updated = analysis.ingredients.map {
                                            if (it.id == ing.id) {
                                                val newG = (it.quantityGrams - 25.0).coerceAtLeast(10.0)
                                                it.copy(quantityGrams = newG, minPlausibleGrams = newG * 0.9, maxPlausibleGrams = newG * 1.1)
                                            } else it
                                        }
                                        onUpdateAnalysis(analysis.copy(ingredients = updated))
                                    }
                                ) {
                                    Icon(Icons.Outlined.Remove, contentDescription = "Decrease portion", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        val updated = analysis.ingredients.map {
                                            if (it.id == ing.id) {
                                                val newG = it.quantityGrams + 25.0
                                                it.copy(quantityGrams = newG, minPlausibleGrams = newG * 0.9, maxPlausibleGrams = newG * 1.1)
                                            } else it
                                        }
                                        onUpdateAnalysis(analysis.copy(ingredients = updated))
                                    }
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Increase portion", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        val updated = analysis.ingredients.filterNot { it.id == ing.id }
                                        onUpdateAnalysis(analysis.copy(ingredients = updated))
                                    }
                                ) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "Remove item",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Transparency footer
                    item {
                        Text(
                            text = "Model: ${analysis.modelVersion} · Ref: ${analysis.nutritionDbVersion}. Estimates are uncalibrated until confirmed by you.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .offset(y = (-24).dp)
                        )
                    }
                }

                // Sticky bottom black pill CTA matching screenshot #3 ("Log Meal")
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                    border = BorderStroke(0.5.dp, semantic.subtleBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        CalAiPrimaryPillButton(
                            text = "Log Meal",
                            enabled = analysis.ingredients.isNotEmpty(),
                            onClick = { onConfirmLog(analysis, selectedSlot, saveToMemory) },
                            testTag = "ai_meal_confirm_log_button"
                        )
                    }
                }
            }

            if (showEditTitleDialog) {
                var draftName by remember(analysis.mealName) { mutableStateOf(analysis.mealName) }
                AlertDialog(
                    onDismissRequest = { showEditTitleDialog = false },
                    title = { Text("Edit meal name") },
                    text = {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (draftName.isNotBlank()) {
                                onUpdateAnalysis(analysis.copy(mealName = draftName.trim()))
                            }
                            showEditTitleDialog = false
                        }) { Text("Save") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditTitleDialog = false }) { Text("Cancel") }
                    }
                )
            }

            if (showClarificationsSheet) {
                ClarificationsBottomSheet(
                    questions = analysis.clarifications,
                    onSelectOption = { qId, option ->
                        val updatedClar = analysis.clarifications.map {
                            if (it.id == qId) it.copy(selectedOption = option) else it
                        }
                        // Deterministic gentle adjustment hint when oil/ghee or portion size is clarified
                        val scale = when {
                            option.contains("none", true) || option.contains("steamed", true) -> 0.92
                            option.contains("generous", true) || option.contains("restaurant", true) || option.contains("extra", true) -> 1.15
                            option.contains("small", true) -> 0.85
                            option.contains("large", true) -> 1.2
                            else -> 1.0
                        }
                        val updatedIng = if (scale != 1.0) {
                            analysis.ingredients.map {
                                val g = (it.quantityGrams * scale).coerceAtLeast(10.0)
                                it.copy(quantityGrams = g, minPlausibleGrams = g * 0.9, maxPlausibleGrams = g * 1.1)
                            }
                        } else analysis.ingredients
                        onUpdateAnalysis(analysis.copy(clarifications = updatedClar, ingredients = updatedIng))
                    },
                    onDismiss = { showClarificationsSheet = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClarificationsBottomSheet(
    questions: List<ClarificationQuestion>,
    onSelectOption: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Quick clarification",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (questions.isEmpty()) {
                Text(
                    text = "No extra questions needed for this meal. You can adjust any ingredient gram amount directly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                questions.forEach { q ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(q.question, style = MaterialTheme.typography.titleSmall)
                        if (q.impactDescription.isNotBlank()) {
                            Text(q.impactDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        q.options.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { opt ->
                                    CalAiSelectablePill(
                                        label = opt,
                                        selected = q.selectedOption == opt,
                                        onClick = { onSelectOption(q.id, opt) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            CalAiPrimaryPillButton(text = "Done", onClick = onDismiss)
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
