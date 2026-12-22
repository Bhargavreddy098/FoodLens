package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.common.UiState
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.FoodLensWordmark
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.HeroReticleGraphic
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.NutriScoreBadge
import com.example.core.designsystem.ProductThumbnail
import com.example.core.designsystem.ScanQualityDistributionBar
import com.example.core.designsystem.SectionHeader
import com.example.core.designsystem.tabular
import com.example.core.utilities.BarcodeValidator
import com.example.domain.model.FavoriteItem
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.ScanHistoryItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val NutritionTips = listOf(
    "1g of salt equals roughly 400mg of sodium. Compare labels on the same 100g or 100ml basis.",
    "Ingredient lists are ordered by weight — the first three ingredients usually make up most of the product.",
    "Total sugars include both naturally occurring sugars (like lactose in milk) and added sugars.",
    "Nutri-Score helps compare similar products in the same aisle, such as two breakfast cereals."
)

@Composable
fun HomeScreen(
    displayName: String?,
    photoUrl: String?,
    searchQuery: String,
    searchState: UiState<List<FoodProduct>>,
    recentItems: List<ScanHistoryItem>,
    favoriteItems: List<FavoriteItem>,
    onSearchQueryChange: (String) -> Unit,
    onScanClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onCompareClick: () -> Unit,
    onViewAllHistory: () -> Unit,
    onViewAllFavorites: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showManualDialog by remember { mutableStateOf(false) }
    val tipIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % NutritionTips.size }
    val greetingRes = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 4..11 -> R.string.greeting_morning
            in 12..16 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
    }
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val semantic = LocalFoodLensColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Compact top brand + avatar + concise greeting
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FoodLensWordmark()
                        IconButton(
                            onClick = onProfileClick,
                            modifier = Modifier.testTag("home_profile_button")
                        ) {
                            if (!photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = stringResource(R.string.profile_title),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(0.5.dp, semantic.subtleBorder, CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(0.5.dp, semantic.subtleBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountCircle,
                                        contentDescription = stringResource(R.string.profile_title),
                                        modifier = Modifier.size(22.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(greetingRes) + if (!displayName.isNullOrBlank()) ", ${displayName.substringBefore(' ')}" else "",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Sleek, flat high-contrast Scan Barcode command bar (no glow gradients)
            item {
                Surface(
                    onClick = onScanClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_scan_cta_button"),
                    shape = RoundedCornerShape(18.dp),
                    color = semantic.heroInk,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HeroReticleGraphic(
                            accentColor = semantic.mint,
                            modifier = Modifier.size(54.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_scan_cta),
                                style = MaterialTheme.typography.titleLarge,
                                color = semantic.onHeroInk,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Score, nutrients, additives & swaps",
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onHeroInk.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(semantic.mint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF062014),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Crisp pill search field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.home_search_hint),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.action_close),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = semantic.subtleBorder
                    )
                )
            }

            // Live search results in one clean grouped container
            if (searchQuery.trim().length >= 2) {
                when (searchState) {
                    is UiState.Loading -> item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                        }
                    }
                    is UiState.Error -> item {
                        FoodLensCard {
                            Text(
                                text = searchState.message,
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (searchState.data.isEmpty()) {
                            item {
                                FoodLensCard {
                                    Text(
                                        text = "No matching products found on Open Food Facts.",
                                        modifier = Modifier.padding(14.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            item {
                                GroupedListSection {
                                    searchState.data.forEachIndexed { idx, product ->
                                        SearchResultRow(
                                            product = product,
                                            onClick = { onProductClick(product.barcode) }
                                        )
                                        if (idx < searchState.data.lastIndex) {
                                            GroupedDivider(startIndent = 72.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    UiState.Idle -> Unit
                }
            }

            // Compact dual quick actions (flat hairline surfaces)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = stringResource(R.string.home_manual_barcode),
                        subtitle = "EAN / UPC",
                        icon = Icons.Outlined.QrCode2,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBg = semantic.mintContainer,
                        onClick = { showManualDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_manual_barcode_button")
                    )
                    QuickActionTile(
                        title = stringResource(R.string.home_compare_shortcut),
                        subtitle = "Side by side",
                        icon = Icons.Outlined.CompareArrows,
                        iconTint = semantic.amber,
                        iconBg = semantic.amberContainer,
                        onClick = onCompareClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_compare_shortcut_button")
                    )
                }
            }

            // Real scan quality snapshot (shown strictly when real scans exist)
            if (recentItems.isNotEmpty()) {
                val gradedCount = recentItems.count { it.nutriScoreGrade != NutriScoreGrade.UNKNOWN }
                item {
                    FoodLensCard {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EyebrowLabel(text = "Scan distribution")
                                Text(
                                    text = "${recentItems.size} total",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (gradedCount > 0) {
                                ScanQualityDistributionBar(
                                    grades = recentItems.map { it.nutriScoreGrade }
                                )
                            } else {
                                Text(
                                    text = "Nutri-Score distribution appears as products with published scores are scanned.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Recent scans grouped cleanly in a single inset container
            item {
                SectionHeader(
                    title = stringResource(R.string.home_recent_title),
                    actionLabel = if (recentItems.isNotEmpty()) stringResource(R.string.action_view_all) else null,
                    onActionClick = onViewAllHistory
                )
            }

            if (recentItems.isEmpty()) {
                item {
                    FoodLensCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_scan),
                                contentDescription = stringResource(R.string.home_empty_title),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(112.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.home_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.home_empty_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = onScanClick,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.home_scan_cta))
                            }
                        }
                    }
                }
            } else {
                val preview = recentItems.take(5)
                item {
                    GroupedListSection {
                        preview.forEachIndexed { idx, item ->
                            RecentScanRow(
                                item = item,
                                formattedDate = dateFormat.format(Date(item.scannedAtEpochMs)),
                                onClick = { onProductClick(item.barcode) }
                            )
                            if (idx < preview.lastIndex) {
                                GroupedDivider(startIndent = 72.dp)
                            }
                        }
                    }
                }
            }

            // Favorites horizontal strip
            if (favoriteItems.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.home_favorites_title),
                        actionLabel = stringResource(R.string.action_view_all),
                        onActionClick = onViewAllFavorites
                    )
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(favoriteItems.take(8), key = { "fav_${it.barcode}" }) { fav ->
                            Surface(
                                onClick = { onProductClick(fav.barcode) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, semantic.subtleBorder),
                                shadowElevation = 0.dp,
                                modifier = Modifier.width(148.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        ProductThumbnail(
                                            imageUrl = fav.imageUrl,
                                            contentDescription = fav.productName,
                                            size = 46.dp
                                        )
                                        NutriScoreBadge(grade = fav.nutriScoreGrade, compact = true)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = fav.productName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!fav.brand.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = fav.brand,
                                            style = MaterialTheme.typography.labelSmall,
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

            // Quiet inline nutrition note
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(semantic.amberContainer.copy(alpha = 0.55f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = semantic.amber,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = NutritionTips[tipIndex],
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }

    if (showManualDialog) {
        ManualBarcodeDialog(
            onDismiss = { showManualDialog = false },
            onSubmit = { barcode ->
                showManualDialog = false
                onProductClick(barcode)
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, LocalFoodLensColors.current.subtleBorder),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentScanRow(
    item: ScanHistoryItem,
    formattedDate: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProductThumbnail(imageUrl = item.imageUrl, contentDescription = item.productName, size = 48.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.productName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = listOfNotNull(item.brand?.takeIf { it.isNotBlank() }, formattedDate).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        NutriScoreBadge(grade = item.nutriScoreGrade, compact = true)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SearchResultRow(
    product: FoodProduct,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProductThumbnail(imageUrl = product.imageUrl, contentDescription = product.name, size = 48.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOfNotNull(product.brand, product.quantityText).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        NutriScoreBadge(grade = product.nutriScoreGrade, compact = true)
    }
}

@Composable
fun ManualBarcodeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val validateAndSubmit = {
        val result = BarcodeValidator.validate(input)
        if (result.isValid) {
            onSubmit(result.normalizedBarcode)
        } else {
            error = result.errorMessage ?: "Invalid barcode."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.scanner_manual_entry)) },
        text = {
            Column {
                Text(
                    text = "Leading zeros are preserved. Supports EAN-8, UPC-E, UPC-A, and EAN-13.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter { ch -> ch.isDigit() }.take(14)
                        error = null
                    },
                    label = { Text(stringResource(R.string.scanner_barcode_label)) },
                    placeholder = { Text("e.g. 0049000028911") },
                    isError = error != null,
                    supportingText = error?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { validateAndSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_barcode_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = validateAndSubmit,
                modifier = Modifier.testTag("manual_barcode_submit_button")
            ) {
                Text(stringResource(R.string.scanner_lookup_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
