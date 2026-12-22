package com.example.feature.comparison

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensScoreRing
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.NovaBadge
import com.example.core.designsystem.NutriScoreBadge
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.tabular
import com.example.domain.model.FoodProduct
import com.example.domain.model.ProductComparisonResult
import com.example.domain.model.ScanHistoryItem
import com.example.domain.nutrition.NutritionAnalysisEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(
    left: FoodProduct?,
    right: FoodProduct?,
    result: ProductComparisonResult?,
    recentItems: List<ScanHistoryItem>,
    onPickBarcode: (String, Boolean) -> Unit,
    onScanClick: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val semantic = LocalFoodLensColors.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text(stringResource(R.string.compare_title), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (left != null || right != null) {
                        TextButton(onClick = onClear) {
                            Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Unified side-by-side header with center vertical hairline
            item {
                FoodLensCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CompareSlotColumn(
                            title = "Product 1",
                            product = left,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(148.dp),
                            thickness = 0.5.dp,
                            color = semantic.divider
                        )
                        CompareSlotColumn(
                            title = "Product 2",
                            product = right,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (result != null) {
                item {
                    FoodLensCard(
                        containerColor = semantic.mintContainer.copy(alpha = 0.42f),
                        borderColor = semantic.mint.copy(alpha = 0.25f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            EyebrowLabel(
                                text = "Key trade-offs · ${result.basisLabel}",
                                color = MaterialTheme.colorScheme.primary
                            )
                            result.tradeoffs.forEach { line ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 7.dp)
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Spacer(modifier = Modifier.width(9.dp))
                                    Text(line, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                item {
                    FoodLensCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EyebrowLabel(text = "Nutrients (${result.basisLabel})")
                            result.metrics.forEachIndexed { idx, m ->
                                val leftWins = m.lowerIsBetter != null && m.leftValue != null && m.rightValue != null &&
                                    ((m.lowerIsBetter && m.leftValue < m.rightValue) || (!m.lowerIsBetter && m.leftValue > m.rightValue))
                                val rightWins = m.lowerIsBetter != null && m.leftValue != null && m.rightValue != null &&
                                    ((m.lowerIsBetter && m.rightValue < m.leftValue) || (!m.lowerIsBetter && m.rightValue > m.leftValue))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        if (leftWins && result.comparable) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(semantic.positive)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = if (m.leftValue != null) "${NutritionAnalysisEngine.formatNum(m.leftValue)} ${m.unit}" else "—",
                                            style = MaterialTheme.typography.titleSmall.tabular(),
                                            color = if (leftWins && result.comparable) semantic.positive else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (leftWins && result.comparable) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = m.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1.05f),
                                        textAlign = TextAlign.Center
                                    )
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Text(
                                            text = if (m.rightValue != null) "${NutritionAnalysisEngine.formatNum(m.rightValue)} ${m.unit}" else "—",
                                            style = MaterialTheme.typography.titleSmall.tabular(),
                                            color = if (rightWins && result.comparable) semantic.positive else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (rightWins && result.comparable) FontWeight.Bold else FontWeight.Medium
                                        )
                                        if (rightWins && result.comparable) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(semantic.positive)
                                            )
                                        }
                                    }
                                }
                                if (idx < result.metrics.lastIndex) {
                                    GroupedDivider(startIndent = 0.dp)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (left == null) "Select Product 1"
                        else if (right == null) "Select Product 2"
                        else "Swap from recent scans",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedButton(
                        onClick = onScanClick,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan")
                    }
                }
            }

            if (recentItems.isEmpty()) {
                item {
                    FoodLensCard {
                        Text(
                            text = "Scan at least two products to compare their quality score, nutrients, and trade-offs side by side.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                item {
                    GroupedListSection {
                        recentItems.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val asLeft = left == null
                                        onPickBarcode(item.barcode, asLeft)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductThumbnail(item.imageUrl, item.productName, size = 46.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.productName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.brand ?: item.barcode, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                NutriScoreBadge(item.nutriScoreGrade, compact = true)
                            }
                            if (idx < recentItems.lastIndex) {
                                GroupedDivider(startIndent = 70.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareSlotColumn(
    title: String,
    product: FoodProduct?,
    modifier: Modifier = Modifier
) {
    val scoreResult = remember(product) {
        product?.let { NutritionAnalysisEngine.computeFoodLensScore(it) }
    }
    Column(
        modifier = modifier.padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EyebrowLabel(text = title)
        if (product == null) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text("—", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = "Not selected",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            FoodLensScoreRing(
                score = scoreResult?.score,
                label = scoreResult?.tierLabel ?: "No data",
                size = 68.dp,
                strokeWidth = 6.dp,
                showCaption = false
            )
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                NutriScoreBadge(product.nutriScoreGrade, compact = true)
                NovaBadge(product.novaGroup)
            }
        }
    }
}
