package com.example.feature.discover

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.designsystem.DecorativeCornerGlow
import com.example.core.designsystem.FoodLensBrandMark
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.HeaderCircleButton
import com.example.core.designsystem.IconBlue
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.IconPurple
import com.example.core.designsystem.IconSky
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.MonoEyebrowStyle
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.TagBlueBg
import com.example.core.designsystem.TagCyanBg
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.TagPurpleBg
import com.example.core.designsystem.ThemeToggleButton
import com.example.core.designsystem.TonalIconBadge
import com.example.core.designsystem.nutriScoreColor
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.ScanHistoryItem
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.nutrition.NutritionAnalysisEngine

/**
 * Stitch Screen 6: Home Hub / Discover & Collections (Colorful Icons).
 * Every number and card is derived from the user's real scanned products.
 */
@Composable
fun DiscoverScreen(
    displayName: String?,
    photoUrl: String?,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    recentItems: List<ScanHistoryItem>,
    cachedProducts: Map<String, FoodProduct>,
    preferences: UserDietaryPreferences,
    onScanClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onOpenDirectory: (String) -> Unit,
    onOpenCompare: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenAllergies: () -> Unit,
    onProfileClick: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val semantic = LocalFoodLensColors.current

    val topPicks = remember(recentItems, cachedProducts) {
        recentItems
            .mapNotNull { item ->
                val product = cachedProducts[item.barcode]
                val score = product?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
                    ?: when (item.nutriScoreGrade) {
                        NutriScoreGrade.A -> 86
                        NutriScoreGrade.B -> 74
                        NutriScoreGrade.C -> 56
                        else -> null
                    }
                if (score != null && score >= 60) Triple(item, product, score) else null
            }
            .sortedByDescending { it.third }
            .take(8)
    }

    val collectionCounts = remember(recentItems, cachedProducts, preferences) {
        val products = recentItems.mapNotNull { cachedProducts[it.barcode] }
        val highProtein = products.count { (it.nutritionPer100.proteinG ?: 0.0) >= 8.0 }
        val lowSugar = products.count { (it.nutritionPer100.totalSugarsG ?: Double.MAX_VALUE) <= 5.0 }
        val wholeFoods = products.count { it.novaGroup == 1 || it.novaGroup == 2 }
        val allergySafe = products.count {
            NutritionAnalysisEngine.findAllergenConflicts(it, preferences.allergens).isEmpty()
        }
        listOf(highProtein, lowSugar, wholeFoods, allergySafe)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky Header
        Surface(color = MaterialTheme.colorScheme.background) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeaderCircleButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            onClick = onBack
                        )
                        FoodLensBrandMark(size = 34.dp)
                        Text(
                            text = "Explore",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(0.5.dp, semantic.subtleBorder, CircleShape)
                                .clickable(onClick = onProfileClick),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = displayName ?: "Profile",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    Icons.Outlined.AccountCircle,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // 1. Deep Forest Kitchen Check Hero Card
            item {
                val haptic = LocalHapticFeedback.current
                val startInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = semantic.heroInk,
                    border = BorderStroke(0.5.dp, if (semantic.isDark) semantic.subtleBorder else semantic.heroInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(0)
                ) {
                    Box {
                        DecorativeCornerGlow(
                            color = MintAccent,
                            alpha = if (semantic.isDark) 0.10f else 0.16f,
                            modifier = Modifier.matchParentSize()
                        )
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "KITCHEN CHECK",
                                    style = MonoEyebrowStyle,
                                    color = if (semantic.isDark) MintAccent else MintSoft
                                )
                                Text(
                                    text = "Check what's in your pantry",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = semantic.onHeroInk
                                )
                                Text(
                                    text = "Scan a few everyday foods for a quick, plain-English health check.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (semantic.isDark) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MintSoft.copy(alpha = 0.9f)
                                    }
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onScanClick()
                                    },
                                    interactionSource = startInteraction,
                                    modifier = Modifier.pressScale(startInteraction, pressedScale = 0.94f),
                                    shape = CircleShape,
                                    color = MintAccent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.QrCodeScanner,
                                            contentDescription = null,
                                            tint = Color(0xFF022C22),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Start checking",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF022C22)
                                        )
                                    }
                                }
                            }
                            Image(
                                painter = painterResource(id = R.drawable.img_onboarding_scan),
                                contentDescription = "Scan food illustration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(0.75.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            )
                        }
                    }
                }
            }

            // 2. Top-Rated Picks Strip (from user's real scans)
            item {
                Column(
                    modifier = Modifier.staggeredEntrance(1),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your best picks",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.clickable { onOpenDirectory("all") }
                        )
                    }

                    if (topPicks.isEmpty()) {
                        Surface(
                            onClick = onScanClick,
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, semantic.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Your highest-scoring foods will show up here after you scan a few items.",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(topPicks, key = { it.first.barcode }) { (item, product, score) ->
                                val pickInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { onProductClick(item.barcode) },
                                    interactionSource = pickInteraction,
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.5.dp, semantic.subtleBorder),
                                    modifier = Modifier
                                        .width(142.dp)
                                        .pressScale(pickInteraction, pressedScale = 0.95f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box {
                                            ProductThumbnail(
                                                imageUrl = item.imageUrl,
                                                contentDescription = item.productName,
                                                size = 126.dp,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(92.dp)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = nutriScoreColor(item.nutriScoreGrade),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = "${if (item.nutriScoreGrade != NutriScoreGrade.UNKNOWN) "${item.nutriScoreGrade.name} · " else ""}$score",
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                text = item.productName,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val detailText = product?.nutritionPer100?.proteinG?.let {
                                                "${NutritionAnalysisEngine.formatNum(it)}g protein"
                                            } ?: item.brand.orEmpty()
                                            Text(
                                                text = detailText,
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Colorful Collections 2x2 Grid
            item {
                Column(
                    modifier = Modifier.staggeredEntrance(2),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Collections",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ColorfulCollectionCard(
                            title = "More protein",
                            count = collectionCounts[0],
                            icon = Icons.Outlined.FitnessCenter,
                            iconTint = IconBlue,
                            iconBg = if (semantic.isDark) Color(0xFF172B4D) else TagBlueBg,
                            onClick = { onOpenDirectory("high_protein") },
                            modifier = Modifier.weight(1f)
                        )
                        ColorfulCollectionCard(
                            title = "Less sugar",
                            count = collectionCounts[1],
                            icon = Icons.Outlined.WaterDrop,
                            iconTint = IconSky,
                            iconBg = if (semantic.isDark) Color(0xFF0E3240) else TagCyanBg,
                            onClick = { onOpenDirectory("low_sugar") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ColorfulCollectionCard(
                            title = "Whole foods",
                            count = collectionCounts[2],
                            icon = Icons.Outlined.Eco,
                            iconTint = IconEmerald,
                            iconBg = if (semantic.isDark) Color(0xFF0B3B24) else TagGreenBg,
                            onClick = { onOpenDirectory("whole_food") },
                            modifier = Modifier.weight(1f)
                        )
                        ColorfulCollectionCard(
                            title = "Safe for you",
                            count = collectionCounts[3],
                            icon = Icons.Outlined.VerifiedUser,
                            iconTint = IconPurple,
                            iconBg = if (semantic.isDark) Color(0xFF2B1C4F) else TagPurpleBg,
                            onClick = { onOpenDirectory("safe") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Handpicked Lists (Grouped Inset Card)
            item {
                Column(
                    modifier = Modifier.staggeredEntrance(3),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Quick lists",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    GroupedListSection {
                        QuickListRow(
                            title = "Saved foods",
                            subtitle = "Favorites you want to find quickly",
                            onClick = onOpenFavorites
                        )
                        GroupedDivider(startIndent = 16.dp)
                        QuickListRow(
                            title = "Compare two foods",
                            subtitle = "See which one is better side by side",
                            onClick = onOpenCompare
                        )
                        GroupedDivider(startIndent = 16.dp)
                        QuickListRow(
                            title = "Your allergy alerts",
                            subtitle = "Pick ingredients to warn you about",
                            onClick = onOpenAllergies
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorfulCollectionCard(
    title: String,
    count: Int,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val cardInteraction = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = cardInteraction,
        modifier = modifier.pressScale(cardInteraction, pressedScale = 0.95f),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, LocalFoodLensColors.current.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TonalIconBadge(
                icon = icon,
                tint = iconTint,
                lightContainer = iconBg,
                size = 42.dp,
                iconSize = 21.dp,
                cornerRadius = 12.dp
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$count food${if (count == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickListRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
