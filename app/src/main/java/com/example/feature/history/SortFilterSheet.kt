package com.example.feature.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.IconAmber
import com.example.core.designsystem.IconBlue
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.IconPurple
import com.example.core.designsystem.IconSky
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MonoEyebrowStyle
import com.example.core.designsystem.TagAmberBg
import com.example.core.designsystem.TagBlueBg
import com.example.core.designsystem.TagCyanBg
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.TagPurpleBg
import com.example.core.designsystem.TonalIconBadge

enum class SortAttribute(val label: String, val icon: ImageVector) {
    SCORE("Health score", Icons.Outlined.Verified),
    GRADE("Food grade (A–E)", Icons.Outlined.Grade),
    PROCESSING("How processed", Icons.Outlined.Eco),
    PROTEIN("Protein", Icons.Outlined.FitnessCenter),
    SUGAR("Sugar", Icons.Outlined.WaterDrop),
    DATE("Date scanned", Icons.Outlined.CalendarToday),
    NAME("Name (A–Z)", Icons.Outlined.SortByAlpha)
}

data class SortFilterState(
    val sortBy: SortAttribute = SortAttribute.DATE,
    val highestFirst: Boolean = true,
    val topChoicesOnly: Boolean = false,
    val wholeFoodsOnly: Boolean = false,
    val hideAllergyWarnings: Boolean = false
)

/**
 * Stitch Screen 8: Sort & Filter Bottom Sheet.
 * All wording is plain, friendly, everyday language.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortFilterBottomSheet(
    current: SortFilterState,
    onApply: (SortFilterState) -> Unit,
    onDismiss: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    var draft by remember(current) { mutableStateOf(current) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(semantic.subtleBorder)
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Sheet Header: Reset | Sort & Filter | Apply
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { draft = SortFilterState() }) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Sort & Filter",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    onClick = {
                        onApply(draft)
                        onDismiss()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Text(
                        text = "Apply",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Order Segmented Control
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Order",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(0.5.dp, semantic.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OrderSegmentButton(
                                label = "Highest first",
                                icon = Icons.Outlined.ArrowDownward,
                                selected = draft.highestFirst,
                                onClick = { draft = draft.copy(highestFirst = true) },
                                modifier = Modifier.weight(1f)
                            )
                            OrderSegmentButton(
                                label = "Lowest first",
                                icon = Icons.Outlined.ArrowUpward,
                                selected = !draft.highestFirst,
                                onClick = { draft = draft.copy(highestFirst = false) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2. Sort By Attribute List
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Sort by",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    GroupedListSection {
                        SortAttribute.entries.forEachIndexed { idx, attr ->
                            val selected = draft.sortBy == attr
                            val (attrTint, attrBg) = when (attr) {
                                SortAttribute.SCORE -> IconEmerald to TagGreenBg
                                SortAttribute.GRADE -> IconBlue to TagBlueBg
                                SortAttribute.PROCESSING -> IconEmerald to TagGreenBg
                                SortAttribute.PROTEIN -> IconPurple to TagPurpleBg
                                SortAttribute.SUGAR -> IconSky to TagCyanBg
                                SortAttribute.DATE -> IconAmber to TagAmberBg
                                SortAttribute.NAME -> IconBlue to TagBlueBg
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { draft = draft.copy(sortBy = attr) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    TonalIconBadge(
                                        icon = attr.icon,
                                        tint = attrTint,
                                        lightContainer = attrBg,
                                        size = 34.dp,
                                        iconSize = 17.dp,
                                        cornerRadius = 10.dp
                                    )
                                    Text(
                                        text = attr.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                            if (idx < SortAttribute.entries.lastIndex) {
                                GroupedDivider(startIndent = 56.dp)
                            }
                        }
                    }
                }

                // 3. Simple Quality Filters
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Simple filters",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    GroupedListSection {
                        FilterToggleRow(
                            title = "Good choices only (A or B)",
                            subtitle = "Hide lower-scoring foods",
                            checked = draft.topChoicesOnly,
                            onCheckedChange = { draft = draft.copy(topChoicesOnly = it) }
                        )
                        GroupedDivider(startIndent = 14.dp)
                        FilterToggleRow(
                            title = "Whole foods only",
                            subtitle = "Little or no processing",
                            checked = draft.wholeFoodsOnly,
                            onCheckedChange = { draft = draft.copy(wholeFoodsOnly = it) }
                        )
                        GroupedDivider(startIndent = 14.dp)
                        FilterToggleRow(
                            title = "Hide allergy warnings",
                            subtitle = "Skip foods that match your allergies",
                            checked = draft.hideAllergyWarnings,
                            onCheckedChange = { draft = draft.copy(hideAllergyWarnings = it) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun OrderSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(9.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        border = if (selected) BorderStroke(0.5.dp, LocalFoodLensColors.current.subtleBorder) else null
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FilterToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
                checkedTrackColor = MaterialTheme.colorScheme.secondary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        )
    }
}
