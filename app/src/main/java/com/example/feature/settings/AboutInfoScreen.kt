package com.example.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.FoodLensBrandMark
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection
import com.example.core.designsystem.IconAmber
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.IconSky
import com.example.core.designsystem.PrivacyShieldIllustration
import com.example.core.designsystem.TagAmberBg
import com.example.core.designsystem.TagCyanBg
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.TonalIconBadge
import com.example.core.designsystem.staggeredEntrance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutInfoScreen(
    topic: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val (eyebrow, title, sections) = when (topic) {
        "sources" -> Triple(
            "Where it comes from",
            "Where food info comes from",
            listOf(
                "Community food library" to "Product names, ingredients, allergy info, and nutrition facts come from Open Food Facts — a free, community-run food library. Every food page links back to the original entry.",
                "Reading food labels" to "If a food isn't listed yet, you can take a photo of its nutrition box. It is read right on your phone and saved privately for you.",
                "Simple explanations" to "When you tap \"Explain simply\", FoodLens turns the real nutrition facts on screen into easy everyday language."
            )
        )
        "methodology" -> Triple(
            "How we score foods",
            "How scores work",
            listOf(
                "Food Grade (A–E)" to "A simple letter grade from A (great choice) to E (try to limit) so you can compare similar foods quickly.",
                "Health Score (0–100)" to "A quick number out of 100 based on the food grade, how processed it is, added extras, sugar, salt, fiber, and protein. If a food doesn't have enough info, we show no score instead of guessing.",
                "Low, Medium & High tags" to "Based on standard nutrition guidelines per 100g for foods and per 100ml for drinks.",
                "Honest numbers" to "Missing nutrition facts are always left blank — we never fill them in as zero.",
                "How processed" to "Shows how much a food has been changed from its natural state: Whole food, Cooking staple, Lightly processed, or Highly processed."
            )
        )
        else -> Triple(
            "Your privacy",
            "Privacy & permissions",
            listOf(
                "Scans stay on your phone" to "Barcode scanning and label reading happen right on your phone. Your camera photos are not uploaded or stored.",
                "Optional backup" to "Signing in with Google is optional. It lets you back up your scan history, saved foods, and allergy alerts safely.",
                "Your allergy choices" to "Allergies and diet goals are private, optional, and you can edit or delete them anytime."
            )
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                FoodLensCard(modifier = Modifier.staggeredEntrance(0)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (topic == "sources" || topic == "methodology") {
                            FoodLensBrandMark(size = 52.dp)
                        } else {
                            PrivacyShieldIllustration(sizeDp = 56.dp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            EyebrowLabel(text = eyebrow)
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            item {
                val (rowIcon, rowTint, rowBg) = when (topic) {
                    "sources" -> Triple(Icons.Outlined.Description, IconSky, TagCyanBg)
                    "methodology" -> Triple(Icons.Outlined.Science, IconAmber, TagAmberBg)
                    else -> Triple(Icons.Outlined.Shield, IconEmerald, TagGreenBg)
                }
                GroupedListSection(modifier = Modifier.staggeredEntrance(1)) {
                    sections.forEachIndexed { index, (heading, body) ->
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            TonalIconBadge(
                                icon = rowIcon,
                                tint = rowTint,
                                lightContainer = rowBg,
                                size = 34.dp,
                                iconSize = 18.dp,
                                cornerRadius = 10.dp
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = heading,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (index < sections.lastIndex) {
                            GroupedDivider(startIndent = 62.dp)
                        }
                    }
                }
            }
        }
    }
}
