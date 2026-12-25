package com.example.feature.tracking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.CalAiPrimaryPillButton
import com.example.core.designsystem.CalAiProgressRing
import com.example.core.designsystem.CalAiSelectablePill
import com.example.core.designsystem.CalAiTopBar
import com.example.core.designsystem.CalAiVerticalIntensityCard
import com.example.core.designsystem.IntensityLevelSpec
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.tabular
import com.example.domain.nutrition.NutritionCalculationEngine

private data class ActivityPreset(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val levels: List<IntensityLevelSpec> // Low, Medium, High
)

private val activityPresets = listOf(
    ActivityPreset(
        id = "run",
        label = "Run",
        icon = Icons.Outlined.DirectionsRun,
        levels = listOf(
            IntensityLevelSpec("Low", "Chill walk – 3 mph (20 min miles)", 3.5),
            IntensityLevelSpec("Medium", "Jogging – 6 mph (10 min miles)", 9.8),
            IntensityLevelSpec("High", "Sprinting – 10+ mph (6 min miles)", 14.5)
        )
    ),
    ActivityPreset(
        id = "walk",
        label = "Walk",
        icon = Icons.Outlined.DirectionsWalk,
        levels = listOf(
            IntensityLevelSpec("Low", "Stroll – 2 mph casual pace", 2.5),
            IntensityLevelSpec("Medium", "Brisk walk – 3.5 mph", 4.3),
            IntensityLevelSpec("High", "Incline / power walk", 6.0)
        )
    ),
    ActivityPreset(
        id = "cycle",
        label = "Cycle",
        icon = Icons.Outlined.DirectionsBike,
        levels = listOf(
            IntensityLevelSpec("Low", "Easy cruising – <10 mph", 4.0),
            IntensityLevelSpec("Medium", "Moderate – 12–14 mph", 8.0),
            IntensityLevelSpec("High", "Vigorous – 16+ mph", 12.0)
        )
    ),
    ActivityPreset(
        id = "strength",
        label = "Weights",
        icon = Icons.Outlined.FitnessCenter,
        levels = listOf(
            IntensityLevelSpec("Low", "Light mobility & machines", 3.0),
            IntensityLevelSpec("Medium", "Hypertrophy lifting", 5.0),
            IntensityLevelSpec("High", "Heavy compound / circuits", 6.8)
        )
    ),
    ActivityPreset(
        id = "yoga",
        label = "Yoga",
        icon = Icons.Outlined.SelfImprovement,
        levels = listOf(
            IntensityLevelSpec("Low", "Gentle stretching", 2.3),
            IntensityLevelSpec("Medium", "Hatha / Vinyasa flow", 3.3),
            IntensityLevelSpec("High", "Power yoga / Ashtanga", 4.5)
        )
    )
)

/**
 * 2-step Exercise Logger matching the exact Cal AI screenshots:
 * Step 0 (screenshot #1): "Set intensity" vertical black slider card + Duration pills + outlined numeric box + "Continue".
 * Step 1 (screenshot #2): "Burned Calories" thick monochrome ring + flame icon + "Your workout burned XXX Cals" + edit pencil + "Log".
 */
@Composable
fun ExerciseLoggerScreen(
    weightKg: Double,
    onLogExercise: (activityName: String, activityType: String, intensity: String, durationMin: Int, burnedKcal: Int, isManualOverride: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    var step by remember { mutableIntStateOf(0) }
    var presetIndex by remember { mutableIntStateOf(0) }
    var intensityIndex by remember { mutableIntStateOf(1) } // Medium default
    var durationText by remember { mutableStateOf("15") }
    var manualBurnOverride by remember { mutableStateOf<Int?>(null) }
    var showEditBurnDialog by remember { mutableStateOf(false) }

    val preset = activityPresets[presetIndex]
    val intensity = preset.levels[intensityIndex]
    val durationMin = durationText.toIntOrNull()?.coerceIn(1, 600) ?: 15
    val computedBurn = remember(intensity.metValue, weightKg, durationMin) {
        NutritionCalculationEngine.estimateExerciseBurnKcal(intensity.metValue, weightKg, durationMin)
    }
    val finalBurn = manualBurnOverride ?: computedBurn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        if (step == 0) {
            CalAiTopBar(
                title = preset.label,
                leadingIcon = preset.icon,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Activity type selector chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activityPresets.forEachIndexed { idx, p ->
                        CalAiSelectablePill(
                            label = p.label,
                            selected = idx == presetIndex,
                            onClick = {
                                presetIndex = idx
                                manualBurnOverride = null
                            }
                        )
                    }
                }

                // "Set intensity" section matching screenshot #1
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Set intensity",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    CalAiVerticalIntensityCard(
                        levels = preset.levels,
                        selectedIndex = intensityIndex,
                        onSelectIndex = {
                            intensityIndex = it
                            manualBurnOverride = null
                        }
                    )
                }

                // "Duration" section matching screenshot #1
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Duration",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(15, 30, 60, 90).forEach { mins ->
                            CalAiSelectablePill(
                                label = "$mins mins",
                                selected = durationText == mins.toString(),
                                onClick = {
                                    durationText = mins.toString()
                                    manualBurnOverride = null
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { value ->
                            if (value.all { it.isDigit() } && value.length <= 3) {
                                durationText = value
                                manualBurnOverride = null
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        textStyle = MaterialTheme.typography.titleMedium.tabular(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exercise_duration_input")
                    )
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
                        text = "Continue",
                        enabled = durationText.toIntOrNull()?.let { it > 0 } == true,
                        onClick = { step = 1 },
                        testTag = "exercise_continue_button"
                    )
                }
            }
        } else {
            // Step 1: Burned Calories summary matching screenshot #2
            CalAiTopBar(
                title = "Burned Calories",
                onBack = { step = 0 }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    CalAiProgressRing(
                        progress = (finalBurn / 500f).coerceIn(0.15f, 1f),
                        size = 160.dp,
                        strokeWidth = 14.dp,
                        centerIcon = Icons.Rounded.LocalFireDepartment,
                        contentDesc = "$finalBurn calories burned"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Your workout burned",
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp, fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.clickable { showEditBurnDialog = true }
                        ) {
                            Text(
                                text = "$finalBurn Cals",
                                style = MaterialTheme.typography.displayMedium.tabular().copy(fontSize = 36.sp),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit burned calories",
                                tint = semantic.strongBorder,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "${preset.label} · ${intensity.title} · $durationMin mins",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        onClick = {
                            onLogExercise(
                                preset.label,
                                preset.id,
                                intensity.title,
                                durationMin,
                                finalBurn,
                                manualBurnOverride != null
                            )
                        },
                        testTag = "exercise_log_button"
                    )
                }
            }
        }
    }

    if (showEditBurnDialog) {
        var draft by remember(finalBurn) { mutableStateOf(finalBurn.toString()) }
        AlertDialog(
            onDismissRequest = { showEditBurnDialog = false },
            title = { Text("Adjust burned calories") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 4) draft = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    manualBurnOverride = draft.toIntOrNull()?.coerceIn(1, 5000)
                    showEditBurnDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditBurnDialog = false }) { Text("Cancel") }
            }
        )
    }
}
