package com.example.feature.settings

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensHaptics
import com.example.core.designsystem.FoodLensTopBar
import com.example.core.designsystem.IslandPrimaryButton
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.PrivacyShieldIllustration
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.staggeredEntrance
import com.example.domain.model.UserDietaryPreferences

private val DietOptions = listOf(
    "vegetarian" to "Vegetarian",
    "vegan" to "Vegan",
    "gluten_avoidance" to "Avoid gluten",
    "dairy_avoidance" to "Avoid dairy"
)

private val GoalOptions = listOf(
    "reduce_sugar" to "Less sugar",
    "reduce_sodium" to "Less salt",
    "higher_protein" to "More protein",
    "higher_fiber" to "More fiber"
)

private val AllergenOptions = listOf(
    "peanuts" to "Peanuts",
    "tree nuts" to "Tree nuts",
    "milk" to "Milk",
    "eggs" to "Eggs",
    "soy" to "Soy",
    "wheat" to "Wheat / Gluten",
    "sesame" to "Sesame",
    "fish" to "Fish"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietaryPreferencesScreen(
    initialPrefs: UserDietaryPreferences,
    onSave: (UserDietaryPreferences) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    var dietary by remember { mutableStateOf(initialPrefs.dietaryPreferences) }
    var goals by remember { mutableStateOf(initialPrefs.nutritionGoals) }
    var allergens by remember { mutableStateOf(initialPrefs.allergens) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                FoodLensTopBar(
                    title = stringResource(R.string.settings_dietary),
                    onBack = onBack
                )
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.divider)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        IslandPrimaryButton(
                            label = stringResource(R.string.action_save),
                            trailingIcon = Icons.Rounded.Check,
                            onClick = {
                                FoodLensHaptics.confirm(haptic)
                                onSave(
                                    UserDietaryPreferences(
                                        dietaryPreferences = dietary,
                                        allergens = allergens,
                                        nutritionGoals = goals
                                    )
                                )
                                onBack()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dietary_save_button")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                FoodLensCard(
                    modifier = Modifier.staggeredEntrance(0),
                    containerColor = semantic.mintContainer,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrivacyShieldIllustration(sizeDp = 42.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Optional and easy to change anytime. Your choices stay private and never change a food's grade. Always check the package label for allergies.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                PreferenceChipGroup(
                    label = "Dietary preferences",
                    options = DietOptions,
                    selected = dietary,
                    onToggle = { key -> dietary = if (key in dietary) dietary - key else dietary + key },
                    headerIcon = Icons.Outlined.Eco
                )
            }

            item {
                PreferenceChipGroup(
                    label = "Nutrition goals",
                    options = GoalOptions,
                    selected = goals,
                    onToggle = { key -> goals = if (key in goals) goals - key else goals + key },
                    headerIcon = Icons.Outlined.FitnessCenter
                )
            }

            item {
                PreferenceChipGroup(
                    label = stringResource(R.string.settings_allergies),
                    options = AllergenOptions,
                    selected = allergens,
                    onToggle = { key -> allergens = if (key in allergens) allergens - key else allergens + key },
                    isAlertTone = true,
                    headerIcon = Icons.Outlined.WarningAmber
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreferenceChipGroup(
    label: String,
    options: List<Pair<String, String>>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    isAlertTone: Boolean = false,
    headerIcon: ImageVector
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier.staggeredEntrance(1),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 4.dp)
        ) {
            Icon(
                imageVector = headerIcon,
                contentDescription = null,
                tint = if (isAlertTone) semantic.negative else semantic.mutedText,
                modifier = Modifier.size(17.dp)
            )
            EyebrowLabel(text = label)
        }
        FoodLensCard {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                options.forEach { (key, title) ->
                    val isSelected = key in selected
                    val selectedContainer = if (isAlertTone) semantic.negativeContainer else MaterialTheme.colorScheme.primaryContainer
                    val selectedContent = if (isAlertTone) semantic.negative else MaterialTheme.colorScheme.onPrimaryContainer
                    val selectedBorder = if (isAlertTone) semantic.negative.copy(alpha = 0.35f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                    val chipInteraction = remember { MutableInteractionSource() }
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            FoodLensHaptics.tick(haptic)
                            onToggle(key)
                        },
                        interactionSource = chipInteraction,
                        modifier = Modifier.pressScale(chipInteraction, pressedScale = 0.94f),
                        label = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = semantic.surfaceLow,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = selectedContainer,
                            selectedLabelColor = selectedContent
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = semantic.hairline,
                            selectedBorderColor = selectedBorder,
                            borderWidth = 0.5.dp,
                            selectedBorderWidth = 1.dp
                        )
                    )
                }
            }
        }
    }
}
