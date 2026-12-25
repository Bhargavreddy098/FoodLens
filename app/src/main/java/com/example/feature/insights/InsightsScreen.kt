package com.example.feature.insights

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.UiState
import com.example.core.designsystem.CalAiMacroThreeColumnRow
import com.example.core.designsystem.CalAiPrimaryPillButton
import com.example.core.designsystem.CalAiSelectablePill
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.tabular
import com.example.domain.model.AiNutritionInsightReport
import com.example.domain.model.MealLogRecord
import com.example.domain.model.UserNutritionTargets
import com.example.domain.model.WeightLogRecord
import com.example.domain.model.shiftDateKey
import com.example.domain.model.todayDateKey
import kotlin.math.roundToInt

/**
 * Cal AI–inspired Insights & Progress screen:
 * 7D / 30D / 90D range pills, monochrome calorie bar chart keeping MISSING DAYS empty (never zero),
 * average macros on logged days, weight progress trend chart, and grounded AI Insights separating
 * objective Observations from optional Suggestions.
 */
@Composable
fun InsightsScreen(
    allRecentMeals: List<MealLogRecord>,
    weights: List<WeightLogRecord>,
    targets: UserNutritionTargets,
    aiInsightState: UiState<AiNutritionInsightReport>,
    onGenerateAiInsights: (meals: List<MealLogRecord>, rangeLabel: String, daysInRange: Int) -> Unit,
    onOpenWeightLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    var rangeDays by remember { mutableIntStateOf(7) }
    val today = remember { todayDateKey() }

    val dateKeys = remember(today, rangeDays) {
        (rangeDays - 1 downTo 0).map { shiftDateKey(today, -it) }
    }
    val startDate = dateKeys.first()

    val mealsInRange = remember(allRecentMeals, startDate) {
        allRecentMeals.filter { it.dateKey >= startDate }
    }

    // Missing days stay NULL (never coerced to 0)
    val dailyCalories: List<Double?> = remember(mealsInRange, dateKeys) {
        val grouped = mealsInRange.groupBy { it.dateKey }
        dateKeys.map { dk ->
            val list = grouped[dk]
            if (list.isNullOrEmpty()) null else list.sumOf { it.calories }
        }
    }

    val loggedDaysCount = dailyCalories.count { it != null }
    val avgCalories = remember(dailyCalories) {
        val present = dailyCalories.filterNotNull()
        if (present.isEmpty()) null else present.average()
    }
    val avgProtein = remember(mealsInRange) {
        val byDay = mealsInRange.groupBy { it.dateKey }.values.mapNotNull { list ->
            val vals = list.mapNotNull { it.proteinG }
            if (vals.isEmpty()) null else vals.sum()
        }
        if (byDay.isEmpty()) null else byDay.average()
    }
    val avgCarbs = remember(mealsInRange) {
        val byDay = mealsInRange.groupBy { it.dateKey }.values.mapNotNull { list ->
            val vals = list.mapNotNull { it.carbsG }
            if (vals.isEmpty()) null else vals.sum()
        }
        if (byDay.isEmpty()) null else byDay.average()
    }
    val avgFats = remember(mealsInRange) {
        val byDay = mealsInRange.groupBy { it.dateKey }.values.mapNotNull { list ->
            val vals = list.mapNotNull { it.fatG }
            if (vals.isEmpty()) null else vals.sum()
        }
        if (byDay.isEmpty()) null else byDay.average()
    }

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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Insights",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Range pills
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7 to "7D", 30 to "30D", 90 to "90D").forEach { (days, label) ->
                        CalAiSelectablePill(
                            label = label,
                            selected = rangeDays == days,
                            onClick = { rangeDays = days }
                        )
                    }
                }
            }

            // Calorie trend card (missing days rendered as subtle baseline tick, NOT 0 bar)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "Average intake (logged days)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = avgCalories?.let { "${it.roundToInt()} cal" } ?: "—",
                                    style = MaterialTheme.typography.displaySmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(shape = CircleShape, color = semantic.surfaceLow) {
                                Text(
                                    text = "$loggedDaysCount/$rangeDays days logged",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        val barColor = MaterialTheme.colorScheme.primary
                        val targetLineColor = semantic.strongBorder
                        val emptyTickColor = semantic.track
                        val maxVal = maxOf(
                            targets.calorieTarget * 1.25,
                            (dailyCalories.filterNotNull().maxOrNull() ?: 0.0) * 1.1
                        ).coerceAtLeast(1000.0)

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(128.dp)
                        ) {
                            val targetY = size.height * (1f - (targets.calorieTarget / maxVal).toFloat()).coerceIn(0.05f, 0.95f)
                            drawLine(
                                color = targetLineColor,
                                start = Offset(0f, targetY),
                                end = Offset(size.width, targetY),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )

                            val count = dailyCalories.size
                            val slotW = size.width / count
                            val barW = (slotW * 0.58f).coerceIn(3.dp.toPx(), 24.dp.toPx())
                            dailyCalories.forEachIndexed { idx, kcal ->
                                val cx = idx * slotW + slotW / 2f
                                if (kcal == null) {
                                    // Subtle baseline dot for missing day — never a fake zero bar
                                    drawCircle(
                                        color = emptyTickColor,
                                        radius = 2.dp.toPx(),
                                        center = Offset(cx, size.height - 3.dp.toPx())
                                    )
                                } else {
                                    val barH = ((kcal / maxVal).toFloat() * size.height).coerceIn(6.dp.toPx(), size.height)
                                    drawRoundRect(
                                        color = barColor,
                                        topLeft = Offset(cx - barW / 2f, size.height - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Dashed line marks your ${targets.calorieTarget} cal target. Dots represent unlogged days.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Average macros on logged days
            item {
                CalAiMacroThreeColumnRow(
                    proteinText = avgProtein?.let { "${it.roundToInt()}g" } ?: "—",
                    carbsText = avgCarbs?.let { "${it.roundToInt()}g" } ?: "—",
                    fatsText = avgFats?.let { "${it.roundToInt()}g" } ?: "—",
                    proteinSub = "goal ${targets.proteinTargetG}g",
                    carbsSub = "goal ${targets.carbsTargetG}g",
                    fatsSub = "goal ${targets.fatTargetG}g"
                )
            }

            // Weight progress card
            item {
                val sortedWeights = weights.sortedBy { it.loggedAtEpochMs }
                Surface(
                    onClick = onOpenWeightLog,
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icon(Icons.Outlined.MonitorWeight, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Weight trend", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = "Log",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (sortedWeights.size < 2) {
                            Text(
                                text = if (sortedWeights.isEmpty()) {
                                    "Log your weight to see trends over time."
                                } else {
                                    "Latest: ${String.format(java.util.Locale.US, "%.1f", sortedWeights.last().weightKg)} kg. Add one more check-in to plot your trend line."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val lineColor = MaterialTheme.colorScheme.primary
                            val minW = sortedWeights.minOf { it.weightKg } - 1.0
                            val maxW = sortedWeights.maxOf { it.weightKg } + 1.0
                            val span = (maxW - minW).coerceAtLeast(1.0)
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(84.dp)
                            ) {
                                val path = Path()
                                sortedWeights.forEachIndexed { idx, w ->
                                    val x = (idx.toFloat() / (sortedWeights.size - 1)) * size.width
                                    val y = size.height * (1f - ((w.weightKg - minW) / span).toFloat())
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(x, y))
                                }
                                drawPath(
                                    path = path,
                                    color = lineColor,
                                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                        }
                    }
                }
            }

            // Personalized AI Insights card (explicitly separating Observations from Suggestions)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = semantic.surfaceLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = semantic.positive,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "AI nutrition summary",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        when (aiInsightState) {
                            UiState.Idle -> {
                                Text(
                                    text = "Generate calm, data-grounded observations and optional ideas based strictly on your logged meals.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                CalAiPrimaryPillButton(
                                    text = "Generate insights",
                                    enabled = mealsInRange.isNotEmpty(),
                                    onClick = { onGenerateAiInsights(mealsInRange, "${rangeDays}D", rangeDays) },
                                    testTag = "insights_generate_ai_button"
                                )
                            }
                            UiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("Reviewing your logged days…", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is UiState.Error -> {
                                Text(
                                    text = aiInsightState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                CalAiSelectablePill(
                                    label = "Try again",
                                    selected = true,
                                    onClick = { onGenerateAiInsights(mealsInRange, "${rangeDays}D", rangeDays) }
                                )
                            }
                            is UiState.Success -> {
                                val report = aiInsightState.data
                                Text(
                                    text = report.headline,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (report.observations.isNotEmpty()) {
                                    Text("Observations", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    report.observations.forEach { obs ->
                                        Text("• $obs", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                if (report.suggestions.isNotEmpty()) {
                                    Text("Optional suggestions", style = MaterialTheme.typography.labelLarge, color = semantic.positive)
                                    report.suggestions.forEach { sug ->
                                        Text("• $sug", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Text(
                                    text = report.dataCoverageNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
