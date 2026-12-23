package com.example.feature.alternatives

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.core.common.UiState
import com.example.core.designsystem.BetterSwapIllustration
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MonoEyebrowStyle
import com.example.core.designsystem.NutriScoreBadge
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.PulsingDotsIndicator
import com.example.core.designsystem.QualityScorePill
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.TonalIconBadge
import com.example.core.designsystem.staggeredEntrance
import com.example.domain.model.AlternativeSuggestion
import com.example.domain.nutrition.NutritionAnalysisEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlternativesScreen(
    barcode: String,
    state: UiState<List<AlternativeSuggestion>>,
    onLoad: () -> Unit,
    onProductClick: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val semantic = LocalFoodLensColors.current

    LaunchedEffect(barcode) {
        onLoad()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text(stringResource(R.string.alternatives_title), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                is UiState.Loading, UiState.Idle -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PulsingDotsIndicator(
                            color = MaterialTheme.colorScheme.secondary,
                            dotSize = 9.dp,
                            spacing = 7.dp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Looking for better swaps…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is UiState.Error -> {
                    Text(
                        text = state.message,
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(28.dp)
                        ) {
                            BetterSwapIllustration()
                            Text(
                                text = stringResource(R.string.alternatives_empty),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(semantic.mintContainer.copy(alpha = 0.55f))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TonalIconBadge(
                                            icon = Icons.Outlined.SwapHoriz,
                                            tint = IconEmerald,
                                            lightContainer = TagGreenBg,
                                            size = 28.dp,
                                            iconSize = 16.dp,
                                            cornerRadius = 8.dp
                                        )
                                        Text(
                                            text = state.data.first().categoryMatched.uppercase(),
                                            style = MonoEyebrowStyle,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Similar shelf",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            item {
                                GroupedListSection(modifier = Modifier.staggeredEntrance(1)) {
                                    state.data.forEachIndexed { idx, suggestion ->
                                        val score = remember(suggestion.product) {
                                            NutritionAnalysisEngine.computeFoodLensScore(suggestion.product).score
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onProductClick(suggestion.product.barcode) }
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                ProductThumbnail(
                                                    imageUrl = suggestion.product.imageUrl,
                                                    contentDescription = suggestion.product.name,
                                                    size = 54.dp
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = suggestion.product.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    suggestion.product.brand?.let {
                                                        Text(
                                                            text = it,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(
                                                    horizontalAlignment = Alignment.End,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    QualityScorePill(score = score)
                                                    NutriScoreBadge(suggestion.product.nutriScoreGrade, compact = true)
                                                }
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                suggestion.reasons.forEach { reason ->
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Outlined.CheckCircle,
                                                            contentDescription = null,
                                                            tint = semantic.positive,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = reason,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (idx < state.data.lastIndex) {
                                            GroupedDivider(startIndent = 14.dp)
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
}
