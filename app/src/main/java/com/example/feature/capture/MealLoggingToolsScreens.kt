package com.example.feature.capture

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.CalAiPrimaryPillButton
import com.example.core.designsystem.CalAiSelectablePill
import com.example.core.designsystem.CalAiTopBar
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.tabular
import com.example.domain.model.MealSlot
import com.example.domain.model.RegionalFoodReference
import com.example.domain.model.SavedMealMemory
import com.example.domain.model.ServingUnit
import com.example.domain.nutrition.NutritionCalculationEngine
import com.example.domain.nutrition.RegionalFoodLibrary
import kotlin.math.roundToInt

@Composable
fun DescribeMealScreen(
    onAnalyzeDescription: (String) -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    var text by remember { mutableStateOf("") }
    val examples = listOf(
        "2 idlis, 1 bowl sambar, 1 tbsp coconut chutney",
        "Overnight oats: 50g oats, 200ml milk, 30g whey, 4 almonds, 2 dates",
        "2 chapatis, 1 bowl dal tadka, 100g paneer bhurji",
        "Grilled chicken taco plate with guacamole"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CalAiTopBar(title = "Describe meal", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Tell us what you ate",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Use household units like bowls, cups, tablespoons, pieces, or grams. You will review and confirm before logging.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("e.g., 1 bowl chicken biryani with raita…") },
                shape = RoundedCornerShape(16.dp),
                minLines = 4,
                maxLines = 7,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("describe_meal_input")
            )

            Text(
                text = "Quick examples",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            examples.forEach { sample ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { text = sample },
                    shape = RoundedCornerShape(12.dp),
                    color = semantic.surfaceLow
                ) {
                    Text(
                        text = sample,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(0.5.dp, semantic.subtleBorder)
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                CalAiPrimaryPillButton(
                    text = "Analyze with AI",
                    icon = Icons.Outlined.AutoAwesome,
                    enabled = text.trim().length >= 3,
                    onClick = { onAnalyzeDescription(text.trim()) },
                    testTag = "describe_meal_analyze_button"
                )
            }
        }
    }
}

@Composable
fun RegionalFoodSearchScreen(
    defaultSlot: MealSlot,
    onLogFoodRef: (RegionalFoodReference, Double, ServingUnit, MealSlot) -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    var query by remember { mutableStateOf("") }
    var selectedCuisine by remember { mutableStateOf("All") }
    var selectedFood by remember { mutableStateOf<RegionalFoodReference?>(null) }

    val results = remember(query, selectedCuisine) {
        RegionalFoodLibrary.search(query, selectedCuisine)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CalAiTopBar(title = "Food database", onBack = onBack)

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search idli, dal, dosa, chicken, oats…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(19.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RegionalFoodLibrary.cuisines.forEach { cuisine ->
                    CalAiSelectablePill(
                        label = cuisine,
                        selected = selectedCuisine == cuisine,
                        onClick = { selectedCuisine = cuisine }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(results, key = { it.id }) { ref ->
                val defaultKcal = (ref.caloriesPer100g * (ref.defaultUnitGrams / 100.0)).roundToInt()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedFood = ref },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.subtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ref.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${ref.cuisine} · ${ref.cookingState} · 1 ${ref.defaultUnit.shortLabel} (${ref.defaultUnitGrams.roundToInt()}g)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "$defaultKcal cal",
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    selectedFood?.let { ref ->
        var amountStr by remember(ref.id) { mutableStateOf("1") }
        var unit by remember(ref.id) { mutableStateOf(ref.defaultUnit) }
        var slot by remember { mutableStateOf(defaultSlot) }
        val amount = amountStr.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
        val grams = NutritionCalculationEngine.convertToGrams(
            amount = amount,
            unit = unit,
            foodHint = "${ref.name} ${ref.cookingState}",
            customUnitGrams = if (unit == ref.defaultUnit) ref.defaultUnitGrams else null
        )
        val estKcal = (ref.caloriesPer100g * (grams / 100.0)).roundToInt()

        AlertDialog(
            onDismissRequest = { selectedFood = null },
            title = { Text(ref.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "${grams.roundToInt()}g ≈ $estKcal cal · P ${(ref.proteinPer100g * grams / 100).roundToInt()}g · C ${(ref.carbsPer100g * grams / 100).roundToInt()}g · F ${(ref.fatPer100g * grams / 100).roundToInt()}g",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(ref.defaultUnit, ServingUnit.GRAM, ServingUnit.BOWL, ServingUnit.TBSP, ServingUnit.PIECE).distinct().forEach { u ->
                            CalAiSelectablePill(label = u.label, selected = unit == u, onClick = { unit = u })
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MealSlot.entries.forEach { s ->
                            CalAiSelectablePill(label = s.label, selected = slot == s, onClick = { slot = s })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onLogFoodRef(ref, amount, unit, slot)
                    selectedFood = null
                }) { Text("Log Food") }
            },
            dismissButton = {
                TextButton(onClick = { selectedFood = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun QuickAddCaloriesScreen(
    defaultSlot: MealSlot,
    onQuickAdd: (name: String, calories: Double, protein: Double?, carbs: Double?, fat: Double?, slot: MealSlot) -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var slot by remember { mutableStateOf(defaultSlot) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CalAiTopBar(title = "Quick add", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = calories,
                onValueChange = { if (it.all(Char::isDigit) && it.length <= 5) calories = it },
                label = { Text("Calories (required)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Label (optional, e.g. Afternoon snack)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text("Protein g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text("Carbs g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text("Fats g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MealSlot.entries.forEach { s ->
                    CalAiSelectablePill(
                        label = s.label,
                        selected = slot == s,
                        onClick = { slot = s },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(0.5.dp, semantic.subtleBorder)
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                CalAiPrimaryPillButton(
                    text = "Log",
                    enabled = calories.toDoubleOrNull()?.let { it > 0 } == true,
                    onClick = {
                        onQuickAdd(
                            name.trim().ifBlank { "Quick add" },
                            calories.toDouble(),
                            protein.toDoubleOrNull(),
                            carbs.toDoubleOrNull(),
                            fat.toDoubleOrNull(),
                            slot
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SavedMealsMemoryScreen(
    memories: List<SavedMealMemory>,
    onLogMemory: (SavedMealMemory) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CalAiTopBar(title = "Saved meal memory", onBack = onBack)

        if (memories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                    Text("No saved meals yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "When you confirm an AI meal scan, toggle \"Remember meal\" to reuse your exact quantities in one tap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(memories, key = { it.id }) { memory ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantic.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(memory.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${memory.totalCalories.roundToInt()} cal · ${memory.ingredients.size} items · used ${memory.useCount}×",
                                        style = MaterialTheme.typography.bodySmall.tabular(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteMemory(memory.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete saved meal", modifier = Modifier.size(19.dp))
                                }
                            }
                            Text(
                                memory.ingredients.joinToString(", ") { "${it.name} (${it.quantityGrams.roundToInt()}g)" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            CalAiSelectablePill(
                                label = "Log again",
                                selected = true,
                                onClick = { onLogMemory(memory) }
                            )
                        }
                    }
                }
            }
        }
    }
}
