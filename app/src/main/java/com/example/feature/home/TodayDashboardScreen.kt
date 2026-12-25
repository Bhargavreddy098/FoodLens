package com.example.feature.home

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.designsystem.CalAiCircleIconButton
import com.example.core.designsystem.CalAiProgressRing
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.ThemeToggleButton
import com.example.core.designsystem.tabular
import com.example.domain.model.ExerciseLogRecord
import com.example.domain.model.MealLogRecord
import com.example.domain.model.MealSlot
import com.example.domain.model.ScanHistoryItem
import com.example.domain.model.UserNutritionTargets
import com.example.domain.model.WaterLogRecord
import com.example.domain.model.WeightLogRecord
import com.example.domain.model.formatFriendlyDateKey
import com.example.domain.model.todayDateKey
import com.example.domain.nutrition.NutritionCalculationEngine
import kotlin.math.roundToInt

/**
 * Cal AI–inspired minimalist Today dashboard:
 * Clean monochrome canvas, crisp date stepper, Calories remaining ring card,
 * 3-column macro progress cards (Protein/Carbs/Fats), compact hydration + exercise + weight tiles,
 * and Breakfast / Lunch / Dinner / Snacks diary sections.
 */
@Composable
fun TodayDashboardScreen(
    selectedDateKey: String,
    targets: UserNutritionTargets,
    meals: List<MealLogRecord>,
    waterLogs: List<WaterLogRecord>,
    exerciseLogs: List<ExerciseLogRecord>,
    latestWeight: WeightLogRecord?,
    recentBarcodeScans: List<ScanHistoryItem>,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onShiftDate: (Int) -> Unit,
    onOpenCapture: () -> Unit,
    onOpenWater: () -> Unit,
    onQuickAddWater: () -> Unit,
    onOpenExercise: () -> Unit,
    onOpenWeight: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onDeleteMeal: (MealLogRecord) -> Unit,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val totals = remember(meals) { NutritionCalculationEngine.aggregateMeals(meals) }
    val burnedKcal = remember(exerciseLogs) { NutritionCalculationEngine.totalExerciseCalories(exerciseLogs) }
    val consumedKcal = totals.calories?.roundToInt() ?: 0
    val netRemaining = (targets.calorieTarget + burnedKcal - consumedKcal).coerceAtLeast(0)
    val calorieProgress = (consumedKcal.toFloat() / (targets.calorieTarget + burnedKcal).coerceAtLeast(1)).coerceIn(0f, 1f)
    val totalWaterMl = remember(waterLogs) { waterLogs.sumOf { it.amountMl } }
    val isToday = selectedDateKey == todayDateKey()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Minimalist top brand + date stepper
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FoodLens",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
                        CalAiCircleIconButton(
                            icon = Icons.Outlined.QrCodeScanner,
                            contentDescription = "Scan barcode",
                            onClick = onOpenBarcodeScanner,
                            testTag = "today_barcode_button"
                        )
                    }
                }
            }

            // Date selector pill row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalAiCircleIconButton(
                        icon = Icons.Outlined.ChevronLeft,
                        contentDescription = "Previous day",
                        onClick = { onShiftDate(-1) },
                        visualSize = 36.dp
                    )
                    Text(
                        text = formatFriendlyDateKey(selectedDateKey),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CalAiCircleIconButton(
                        icon = Icons.Outlined.ChevronRight,
                        contentDescription = "Next day",
                        onClick = { if (!isToday) onShiftDate(1) },
                        visualSize = 36.dp,
                        iconTint = if (isToday) semantic.strongBorder else MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Hero Calories Left Card (Cal AI minimalist monochrome precision)
            item {
                Surface(
                    onClick = onOpenGoals,
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.subtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("today_calories_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "$netRemaining",
                                style = MaterialTheme.typography.displayMedium.tabular(),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (consumedKcal > targets.calorieTarget + burnedKcal) {
                                    "Calories over target"
                                } else {
                                    "Calories left"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                MiniSummaryLabel("Eaten", "$consumedKcal")
                                MiniSummaryLabel("Burned", "$burnedKcal")
                                MiniSummaryLabel("Goal", "${targets.calorieTarget}")
                            }
                        }

                        CalAiProgressRing(
                            progress = calorieProgress,
                            size = 104.dp,
                            strokeWidth = 10.dp,
                            centerIcon = Icons.Rounded.LocalFireDepartment,
                            contentDesc = "$consumedKcal of ${targets.calorieTarget + burnedKcal} calories consumed"
                        )
                    }
                }
            }

            // 3-column Macro Progress Cards (Protein, Carbs, Fats)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TodayMacroCard(
                        label = "Protein",
                        consumedG = totals.proteinG?.roundToInt() ?: 0,
                        targetG = targets.proteinTargetG,
                        icon = Icons.Outlined.Egg,
                        color = semantic.protein,
                        modifier = Modifier.weight(1f)
                    )
                    TodayMacroCard(
                        label = "Carbs",
                        consumedG = totals.carbsG?.roundToInt() ?: 0,
                        targetG = targets.carbsTargetG,
                        icon = Icons.Outlined.Grain,
                        color = semantic.carbs,
                        modifier = Modifier.weight(1f)
                    )
                    TodayMacroCard(
                        label = "Fats",
                        consumedG = totals.fatG?.roundToInt() ?: 0,
                        targetG = targets.fatTargetG,
                        icon = Icons.Outlined.WaterDrop,
                        color = semantic.fats,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Compact Water, Exercise & Weight quick row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Water tile
                    Surface(
                        onClick = onOpenWater,
                        shape = RoundedCornerShape(16.dp),
                        color = semantic.surfaceLow,
                        modifier = Modifier.weight(1.25f).testTag("today_water_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.WaterDrop,
                                        contentDescription = null,
                                        tint = semantic.hydration,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text("Water", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "${totalWaterMl}ml",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = onQuickAddWater,
                                modifier = Modifier.testTag("today_quick_add_water")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, semantic.subtleBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Add 250ml water", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // Exercise tile
                    Surface(
                        onClick = onOpenExercise,
                        shape = RoundedCornerShape(16.dp),
                        color = semantic.surfaceLow,
                        modifier = Modifier.weight(1f).testTag("today_exercise_card")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.DirectionsRun,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("Exercise", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "$burnedKcal cal",
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Weight tile
                    Surface(
                        onClick = onOpenWeight,
                        shape = RoundedCornerShape(16.dp),
                        color = semantic.surfaceLow,
                        modifier = Modifier.weight(1f).testTag("today_weight_card")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.MonitorWeight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("Weight", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            val wText = latestWeight?.let {
                                String.format(java.util.Locale.US, "%.1f", it.weightKg)
                            } ?: "—"
                            Text(
                                text = "$wText kg",
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Meal Diary header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Meals",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${meals.size} logged",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (meals.isEmpty()) {
                item {
                    Surface(
                        onClick = onOpenCapture,
                        shape = RoundedCornerShape(20.dp),
                        color = semantic.surfaceLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Restaurant,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = "Tap + to log your first meal",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Take a photo, describe it, scan a barcode, or quick add.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                MealSlot.entries.forEach { slot ->
                    val slotMeals = meals.filter { it.slot == slot }
                    if (slotMeals.isNotEmpty()) {
                        item(key = "slot_${slot.id}") {
                            val slotKcal = slotMeals.sumOf { it.calories }.roundToInt()
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = slot.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$slotKcal cal",
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                slotMeals.forEach { meal ->
                                    LoggedMealCard(
                                        meal = meal,
                                        onDelete = { onDeleteMeal(meal) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent barcode scans shortcut strip (preserving FoodLens core scanning strength)
            if (recentBarcodeScans.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Recently scanned packages",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        recentBarcodeScans.take(3).forEach { scan ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onProductClick(scan.barcode) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, semantic.subtleBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = scan.productName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = scan.brand ?: scan.barcode,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = semantic.surfaceLow
                                    ) {
                                        Text(
                                            text = "Grade ${if (scan.nutriScoreGrade.name == "UNKNOWN") "—" else scan.nutriScoreGrade.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
}

@Composable
private fun MiniSummaryLabel(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.tabular(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TodayMacroCard(
    label: String,
    consumedG: Int,
    targetG: Int,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val remainingG = (targetG - consumedG).coerceAtLeast(0)
    val frac = (consumedG.toFloat() / targetG.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                text = "${remainingG}g",
                style = MaterialTheme.typography.titleLarge.tabular().copy(fontSize = 19.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = "left of ${targetG}g",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(semantic.track)
            ) {
                if (frac > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(frac)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoggedMealCard(
    meal: MealLogRecord,
    onDelete: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.subtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!meal.localImageUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(meal.localImageUri),
                    contentDescription = meal.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(semantic.surfaceLow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Restaurant,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = meal.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val macroLine = buildString {
                    append("${meal.calories.roundToInt()} cal")
                    meal.proteinG?.let { append(" · P ${it.roundToInt()}g") }
                    meal.carbsG?.let { append(" · C ${it.roundToInt()}g") }
                    meal.fatG?.let { append(" · F ${it.roundToInt()}g") }
                }
                Text(
                    text = macroLine,
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete meal",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
