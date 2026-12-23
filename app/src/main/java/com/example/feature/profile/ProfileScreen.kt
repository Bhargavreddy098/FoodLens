package com.example.feature.profile

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.IconAmber
import com.example.core.designsystem.IconBlue
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.IconPurple
import com.example.core.designsystem.IconSky
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MonoEyebrowStyle
import com.example.core.designsystem.PulsingDotsIndicator
import com.example.core.designsystem.TagAmberBg
import com.example.core.designsystem.TagBlueBg
import com.example.core.designsystem.TagCyanBg
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.TagPurpleBg
import com.example.core.designsystem.ThemeToggleButton
import com.example.core.designsystem.TonalIconBadge
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.data.local.LocalAppSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.ScanHistoryItem
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.nutrition.NutritionAnalysisEngine
import com.example.feature.authentication.onGoogleSignInClicked
import com.example.feature.authentication.performGoogleSignOut

private val QuickAlertChips = listOf(
    "tree nuts" to "Tree Nuts",
    "peanuts" to "Peanuts",
    "milk" to "Dairy",
    "wheat" to "Gluten",
    "soy" to "Soy",
    "eggs" to "Eggs"
)

/**
 * Stitch Screen 5: Profile & Settings.
 * Clean warm-paper cards, 3-column stats, interactive allergy chips, and everyday wording.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    isSignedIn: Boolean,
    displayName: String?,
    email: String?,
    photoUrl: String?,
    settings: LocalAppSettings,
    recentItems: List<ScanHistoryItem>,
    cachedProducts: Map<String, FoodProduct>,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onSignedIn: () -> Unit,
    onSignedOut: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onUpdatePreferences: (UserDietaryPreferences) -> Unit,
    onOpenDietaryPrefs: () -> Unit,
    onOpenAbout: (String) -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val avgScore = remember(recentItems, cachedProducts) {
        val scores = recentItems.mapNotNull { item ->
            cachedProducts[item.barcode]?.let { NutritionAnalysisEngine.computeFoodLensScore(it).score }
                ?: when (item.nutriScoreGrade) {
                    NutriScoreGrade.A -> 86
                    NutriScoreGrade.B -> 74
                    NutriScoreGrade.C -> 56
                    NutriScoreGrade.D -> 38
                    NutriScoreGrade.E -> 22
                    NutriScoreGrade.UNKNOWN -> null
                }
        }
        if (scores.isNotEmpty()) scores.average().toInt() else null
    }
    val activeAlertCount = settings.dietaryPreferences.allergens.size +
        settings.dietaryPreferences.dietaryPreferences.size

    Column(
        modifier = modifier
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profile & Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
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
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Identity & Backup Card with 3-Column Real Stats
            item {
                FoodLensCard(modifier = Modifier.staggeredEntrance(0)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (!photoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = photoUrl,
                                        contentDescription = displayName ?: "Profile",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .border(0.5.dp, semantic.subtleBorder, CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccountCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(30.dp),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isSignedIn) displayName ?: "Member" else "Guest",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isSignedIn) email ?: "Signed in" else "Saved on this phone",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isSignedIn) "Backed up safely" else "Only on this phone",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSignedIn) MaterialTheme.colorScheme.secondary else semantic.amber
                                    )
                                }
                            }

                            if (!isSignedIn) {
                                Surface(
                                    onClick = {
                                        if (!isSigningIn) {
                                            isSigningIn = true
                                            authError = null
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isSigningIn = false
                                                    onSignedIn()
                                                },
                                                onAuthError = { msg ->
                                                    isSigningIn = false
                                                    authError = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = { isSigningIn = false }
                                            )
                                        }
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.testTag("profile_google_signin_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSigningIn) {
                                            PulsingDotsIndicator(
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                dotSize = 5.dp,
                                                spacing = 4.dp
                                            )
                                        } else {
                                            Text(
                                                text = "Sign in",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (authError != null) {
                            Text(
                                text = authError.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = semantic.subtleBorder)

                        // 3-Column Stats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStatItem(
                                value = "${recentItems.size}",
                                label = "Scans",
                                valueColor = MaterialTheme.colorScheme.onSurface
                            )
                            ProfileStatItem(
                                value = avgScore?.toString() ?: "—",
                                label = "Avg score",
                                valueColor = MaterialTheme.colorScheme.secondary
                            )
                            ProfileStatItem(
                                value = "$activeAlertCount",
                                label = "Food alerts",
                                valueColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // 2. Allergy & Diet Alerts (Interactive Chips)
            item {
                Column(
                    modifier = Modifier.staggeredEntrance(1),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Allergies & food alerts",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Edit all",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.clickable(onClick = onOpenDietaryPrefs)
                        )
                    }
                    FoodLensCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Foods with these ingredients will show a clear warning right after you scan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QuickAlertChips.forEach { (key, label) ->
                                    val selected = key in settings.dietaryPreferences.allergens
                                    val chipInteraction = remember { MutableInteractionSource() }
                                    val chipBg by animateColorAsState(
                                        targetValue = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                                        label = "allergyBg_$key"
                                    )
                                    val chipFg by animateColorAsState(
                                        targetValue = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                                        label = "allergyFg_$key"
                                    )
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val nextAllergens = if (selected) {
                                                settings.dietaryPreferences.allergens - key
                                            } else {
                                                settings.dietaryPreferences.allergens + key
                                            }
                                            onUpdatePreferences(
                                                settings.dietaryPreferences.copy(allergens = nextAllergens)
                                            )
                                        },
                                        interactionSource = chipInteraction,
                                        modifier = Modifier.pressScale(chipInteraction, pressedScale = 0.94f),
                                        shape = CircleShape,
                                        color = chipBg,
                                        border = if (selected) null else BorderStroke(0.5.dp, semantic.subtleBorder)
                                    ) {
                                        Text(
                                            text = label,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = chipFg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. App Settings (Appearance & Language)
            item {
                Column(
                    modifier = Modifier.staggeredEntrance(2),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "App preferences",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    GroupedListSection {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TintedIconBadge(
                                    icon = Icons.Outlined.DarkMode,
                                    tint = IconPurple,
                                    background = if (semantic.isDark) IconPurple.copy(alpha = 0.16f) else TagPurpleBg
                                )
                                Column {
                                    Text(
                                        text = "Look & feel",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Choose light, dark, or match your phone",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            SegmentedOptionBar(
                                options = listOf(
                                    ThemeMode.LIGHT to "Light",
                                    ThemeMode.DARK to "Dark",
                                    ThemeMode.SYSTEM to "Auto"
                                ),
                                selected = settings.themeMode,
                                onSelect = onThemeChange
                            )
                        }
                        GroupedDivider(startIndent = 14.dp)
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TintedIconBadge(
                                    icon = Icons.Outlined.Language,
                                    tint = IconBlue,
                                    background = if (semantic.isDark) IconBlue.copy(alpha = 0.16f) else TagBlueBg
                                )
                                Column {
                                    Text(
                                        text = "Language",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Pick the language you read best",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            SegmentedOptionBar(
                                options = AppLanguage.entries.map { it to it.label.substringBefore(" (") },
                                selected = settings.language,
                                onSelect = onLanguageChange
                            )
                        }
                        GroupedDivider(startIndent = 14.dp)
                        SettingsRow(
                            icon = Icons.Outlined.AutoAwesome,
                            iconTint = IconEmerald,
                            iconBg = if (semantic.isDark) IconEmerald.copy(alpha = 0.16f) else TagGreenBg,
                            title = "More diet goals",
                            subtitle = "Vegetarian, vegan, less sugar, or more protein",
                            onClick = onOpenDietaryPrefs
                        )
                    }
                }
            }

            // 4. Help & Account Actions
            item {
                Column(
                    modifier = Modifier.staggeredEntrance(3),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "About & privacy",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    GroupedListSection {
                        SettingsRow(
                            icon = Icons.Outlined.Description,
                            iconTint = IconSky,
                            iconBg = if (semantic.isDark) IconSky.copy(alpha = 0.16f) else TagCyanBg,
                            title = "Where food info comes from",
                            onClick = { onOpenAbout("sources") }
                        )
                        GroupedDivider(startIndent = 58.dp)
                        SettingsRow(
                            icon = Icons.Outlined.Science,
                            iconTint = IconAmber,
                            iconBg = if (semantic.isDark) IconAmber.copy(alpha = 0.16f) else TagAmberBg,
                            title = "How scores work",
                            onClick = { onOpenAbout("methodology") }
                        )
                        GroupedDivider(startIndent = 58.dp)
                        SettingsRow(
                            icon = Icons.Outlined.Shield,
                            iconTint = IconEmerald,
                            iconBg = if (semantic.isDark) IconEmerald.copy(alpha = 0.16f) else TagGreenBg,
                            title = "Privacy & permissions",
                            onClick = { onOpenAbout("privacy") }
                        )
                        if (isSignedIn) {
                            GroupedDivider(startIndent = 58.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        performGoogleSignOut(credentialManager, scope) { onSignedOut() }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.Logout,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = "Sign out",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        GroupedDivider(startIndent = 58.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDeleteConfirm = true }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.DeleteForever,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = "Delete all my data",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete all your data?") },
            text = {
                Text("This clears your saved foods, history, favorites, and settings from this phone and your account.")
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    }
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun ProfileStatItem(
    value: String,
    label: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.tabular(),
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun <T> SegmentedOptionBar(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.5.dp, semantic.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                val segInteraction = remember { MutableInteractionSource() }
                val segBg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                    label = "segBg_$label"
                )
                val segFg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                    label = "segFg_$label"
                )
                Surface(
                    onClick = {
                        if (!isSelected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(value)
                        }
                    },
                    interactionSource = segInteraction,
                    shape = RoundedCornerShape(9.dp),
                    color = segBg,
                    border = if (isSelected) BorderStroke(0.5.dp, semantic.subtleBorder) else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .pressScale(segInteraction, pressedScale = 0.95f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = segFg,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TintedIconBadge(
    icon: ImageVector,
    tint: Color,
    background: Color
) {
    TonalIconBadge(
        icon = icon,
        tint = tint,
        lightContainer = background,
        size = 34.dp,
        iconSize = 18.dp,
        cornerRadius = 10.dp
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TintedIconBadge(icon, iconTint, iconBg)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
    }
}
