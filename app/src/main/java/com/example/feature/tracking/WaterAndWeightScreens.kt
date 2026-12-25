package com.example.feature.tracking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.CalAiPrimaryPillButton
import com.example.core.designsystem.CalAiProgressRing
import com.example.core.designsystem.CalAiSelectablePill
import com.example.core.designsystem.CalAiTopBar
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.tabular
import com.example.domain.model.WaterLogRecord
import com.example.domain.model.WeightLogRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WaterTrackerScreen(
    waterLogs: List<WaterLogRecord>,
    targetMl: Int,
    onAddWater: (Int) -> Unit,
    onDeleteWater: (String) -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val totalMl = remember(waterLogs) { waterLogs.sumOf { it.amountMl } }
    val progress = (totalMl.toFloat() / targetMl.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CalAiTopBar(title = "Hydration", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CalAiProgressRing(
                        progress = progress,
                        size = 152.dp,
                        strokeWidth = 13.dp,
                        ringColor = semantic.hydration,
                        centerIcon = Icons.Outlined.WaterDrop,
                        contentDesc = "$totalMl of $targetMl milliliters water logged"
                    )
                    Text(
                        text = "$totalMl / $targetMl ml",
                        style = MaterialTheme.typography.displaySmall.tabular(),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(150, 250, 500).forEach { ml ->
                            CalAiSelectablePill(
                                label = "+${ml}ml",
                                selected = ml == 250,
                                onClick = { onAddWater(ml) }
                            )
                        }
                    }
                }
            }

            if (waterLogs.isNotEmpty()) {
                item {
                    Text(
                        text = "Today's log",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                items(waterLogs, key = { it.id }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantic.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("${entry.amountMl} ml", style = MaterialTheme.typography.titleSmall.tabular())
                                Text(
                                    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(entry.loggedAtEpochMs)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteWater(entry.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete water entry", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeightLoggerScreen(
    weights: List<WeightLogRecord>,
    targetWeightKg: Double,
    onLogWeight: (Double, String?) -> Unit,
    onDeleteWeight: (String) -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val latest = weights.firstOrNull()?.weightKg
    var draftWeight by remember(latest) {
        mutableStateOf(latest?.let { String.format(Locale.US, "%.1f", it) } ?: "70.0")
    }
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CalAiTopBar(title = "Log Weight", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = semantic.surfaceLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Latest weight", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = latest?.let { "${String.format(Locale.US, "%.1f", it)} kg" } ?: "Not logged yet",
                                style = MaterialTheme.typography.headlineLarge.tabular(),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Goal: ${String.format(Locale.US, "%.1f", targetWeightKg)} kg",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.Outlined.MonitorWeight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = draftWeight,
                    onValueChange = { if (it.length <= 6) draftWeight = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Optional note (e.g. morning check-in)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (weights.isNotEmpty()) {
                item {
                    Text("History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                items(weights.take(20), key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantic.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${String.format(Locale.US, "%.1f", item.weightKg)} kg",
                                    style = MaterialTheme.typography.titleSmall.tabular()
                                )
                                Text(
                                    listOfNotNull(item.dateKey, item.note?.takeIf { it.isNotBlank() }).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteWeight(item.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete weight entry", modifier = Modifier.size(18.dp))
                            }
                        }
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
                    text = "Save Weight",
                    enabled = draftWeight.toDoubleOrNull()?.let { it in 25.0..300.0 } == true,
                    onClick = {
                        draftWeight.toDoubleOrNull()?.let { kg ->
                            onLogWeight(kg, note.takeIf { it.isNotBlank() })
                            note = ""
                        }
                    }
                )
            }
        }
    }
}
