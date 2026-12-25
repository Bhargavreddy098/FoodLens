package com.example.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.CalAiCaloriesBannerCard
import com.example.core.designsystem.CalAiMacroThreeColumnRow
import com.example.core.designsystem.CalAiPrimaryPillButton
import com.example.core.designsystem.CalAiSelectablePill
import com.example.core.designsystem.CalAiTopBar
import com.example.core.designsystem.LocalFoodLensColors
import com.example.domain.model.ActivityLevel
import com.example.domain.model.NutritionGoalType
import com.example.domain.model.UserNutritionTargets
import com.example.domain.nutrition.NutritionCalculationEngine

/**
 * Transparent Nutrition Goals & Safe Target Calculator + Free vs Premium disclosure.
 * Uses Mifflin-St Jeor with minimum safety floors and lets users edit targets freely.
 */
@Composable
fun NutritionGoalsScreen(
    initialTargets: UserNutritionTargets,
    monthlyAiScansUsed: Int,
    onSaveTargets: (UserNutritionTargets) -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    var weightStr by remember { mutableStateOf(initialTargets.weightKg.toInt().toString()) }
    var targetWeightStr by remember { mutableStateOf(initialTargets.targetWeightKg.toInt().toString()) }
    var heightStr by remember { mutableStateOf(initialTargets.heightCm.toString()) }
    var ageStr by remember { mutableStateOf(initialTargets.ageYears.toString()) }
    var sex by remember { mutableStateOf(initialTargets.sexForCalculation) }
    var activity by remember { mutableStateOf(initialTargets.activityLevel) }
    var goalType by remember { mutableStateOf(initialTargets.goalType) }

    val preview = remember(weightStr, heightStr, ageStr, sex, activity, goalType) {
        NutritionCalculationEngine.calculateSafeTargets(
            weightKg = weightStr.toDoubleOrNull() ?: initialTargets.weightKg,
            heightCm = heightStr.toIntOrNull() ?: initialTargets.heightCm,
            ageYears = ageStr.toIntOrNull() ?: initialTargets.ageYears,
            sex = sex,
            activityLevel = activity,
            goalType = goalType
        ).copy(
            targetWeightKg = targetWeightStr.toDoubleOrNull() ?: initialTargets.targetWeightKg
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CalAiTopBar(title = "Nutrition goals", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CalAiCaloriesBannerCard(
                    caloriesText = "${preview.calorieTarget}",
                    subtitle = "Safe daily target (Mifflin–St Jeor)"
                )
            }
            item {
                CalAiMacroThreeColumnRow(
                    proteinText = "${preview.proteinTargetG}g",
                    carbsText = "${preview.carbsTargetG}g",
                    fatsText = "${preview.fatTargetG}g"
                )
            }
            item {
                Text(
                    text = "For safety, minimum targets are capped (1200–1500 kcal) and general wellness only. Not medical advice.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Text("Goal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NutritionGoalType.entries.forEach { g ->
                        CalAiSelectablePill(
                            label = g.label,
                            selected = goalType == g,
                            onClick = { goalType = g }
                        )
                    }
                }
            }

            item {
                Text("Activity level", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActivityLevel.entries.forEach { a ->
                        Surface(
                            onClick = { activity = a },
                            shape = RoundedCornerShape(14.dp),
                            color = if (activity == a) semantic.surfaceLow else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(if (activity == a) 1.5.dp else 1.dp, if (activity == a) MaterialTheme.colorScheme.primary else semantic.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                Text(a.label, style = MaterialTheme.typography.titleSmall)
                                Text(a.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightStr,
                        onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) weightStr = it },
                        label = { Text("Weight kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetWeightStr,
                        onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) targetWeightStr = it },
                        label = { Text("Goal kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = heightStr,
                        onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) heightStr = it },
                        label = { Text("Height cm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ageStr,
                        onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) ageStr = it },
                        label = { Text("Age (18+)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("unspecified" to "Prefer not to say", "female" to "Female", "male" to "Male").forEach { (id, label) ->
                        CalAiSelectablePill(
                            label = label,
                            selected = sex == id,
                            onClick = { sex = id }
                        )
                    }
                }
            }

            // Transparent subscription disclosure (no dark patterns, no fake countdowns)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = semantic.surfaceLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Your plan · Free Tier", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "• Unlimited manual logging, food search, water, weight & exercise tracking\n" +
                                "• Barcode scanning & nutrition label OCR\n" +
                                "• AI photo/text meal scans used this month: $monthlyAiScansUsed / 5\n" +
                                "• You always retain full access to your food history and export.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Optional Plus ($4.99/mo or $29.99/yr hypothesis) unlocks expanded AI scans, deeper trends & weekly insights — billing managed transparently when enabled.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                    text = "Save targets",
                    onClick = { onSaveTargets(preview) }
                )
            }
        }
    }
}
