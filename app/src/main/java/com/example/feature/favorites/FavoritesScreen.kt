package com.example.feature.favorites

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.EmptyFavoritesIllustration
import com.example.core.designsystem.FoodLensHaptics
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.NutriScoreBadge
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.domain.model.FavoriteItem
import com.example.domain.model.FoodProduct

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    items: List<FavoriteItem>,
    onProductClick: (String) -> Unit,
    onRemoveFavorite: (FoodProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.favorites_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (items.isNotEmpty()) {
                Text(
                    text = "${items.size} saved food${if (items.size == 1) "" else "s"} · swipe left to remove",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = semantic.mutedText
                )
            }
        }

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .padding(28.dp)
                        .staggeredEntrance(0)
                ) {
                    EmptyFavoritesIllustration()
                    Text(
                        text = "No saved foods yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.favorites_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp)
            ) {
                item {
                    GroupedListSection(modifier = Modifier.staggeredEntrance(0)) {
                        items.forEachIndexed { idx, item ->
                            val product = FoodProduct(
                                barcode = item.barcode,
                                name = item.productName,
                                brand = item.brand,
                                imageUrl = item.imageUrl,
                                nutriScoreGrade = item.nutriScoreGrade
                            )
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {
                                        FoodLensHaptics.tick(haptic)
                                        onRemoveFavorite(product)
                                        true
                                    } else false
                                }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(semantic.negativeContainer)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = "Remove favorite",
                                            tint = semantic.negative,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { onProductClick(item.barcode) }
                                        .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProductThumbnail(item.imageUrl, item.productName, size = 48.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.productName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.brand ?: item.barcode,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = semantic.mutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    NutriScoreBadge(item.nutriScoreGrade, compact = true)
                                    IconButton(
                                        onClick = {
                                            FoodLensHaptics.tick(haptic)
                                            onRemoveFavorite(product)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = "Remove favorite",
                                            tint = semantic.negative,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                            if (idx < items.lastIndex) {
                                GroupedDivider(startIndent = 72.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}
