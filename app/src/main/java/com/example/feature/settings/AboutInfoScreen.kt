package com.example.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.GroupedDivider
import com.example.core.designsystem.GroupedListSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutInfoScreen(
    topic: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val (eyebrow, title, sections) = when (topic) {
        "sources" -> Triple(
            "Attribution",
            "Data sources & attribution",
            listOf(
                "Open Food Facts" to "Packaged product metadata, ingredients, allergens, Nutri-Score grades, and NOVA groups are retrieved from Open Food Facts (https://world.openfoodfacts.org/), licensed under the Open Database License (ODbL). Each product result links directly to its original record.",
                "On-device label OCR" to "When a barcode is not yet listed, FoodLens lets you scan the nutrition label on-device using Google ML Kit Text Recognition. Confirmed entries are saved privately on your device (and in your private Firebase account if signed in) and are never published publicly without moderation.",
                "Gemini explanations" to "Optional plain-language explanations are generated through Firebase AI Logic using ONLY the verified product data shown on screen."
            )
        )
        "methodology" -> Triple(
            "Scoring & standards",
            "Nutrition methodology",
            listOf(
                "Nutri-Score (A–E)" to "FoodLens always displays the published Nutri-Score returned by Open Food Facts verbatim, separately from our summary estimate.",
                "FoodLens Index (0–100 estimate)" to "Alongside Nutri-Score, FoodLens computes a transparent 0–100 estimate to make quick comparisons easier. When available, it anchors on the published Nutri-Score band and applies small deterministic adjustments from reported NOVA processing, declared additives, and UK FSA nutrient thresholds. If a product lacks a Nutri-Score and has fewer than 3 reported nutrition values, the index is shown as unavailable.",
                "Nutrient level indicators" to "Low / Medium / High range bars per 100g (solid foods) and per 100ml (beverages) follow the UK Food Standards Agency (FSA) front-of-pack reference thresholds.",
                "Data honesty" to "Missing nutrition fields are never replaced with zero. Sodium (mg) and salt (g) are kept strictly distinct, and total sugars are kept separate from explicitly declared added sugars.",
                "Processing vs nutrition" to "NOVA food processing groups (1–4) describe industrial processing level and are always shown separately from Nutri-Score nutritional quality."
            )
        )
        else -> Triple(
            "Your data",
            "Privacy policy",
            listOf(
                "Local-first scanning" to "Barcode scanning and nutrition label OCR run on-device. Camera frames and label photos are not uploaded or stored by FoodLens without your consent.",
                "Account & cloud sync" to "Signing in with Google is optional and enables secure private sync of scan history, favorites, custom OCR products, and dietary preferences via Firebase Firestore. Security rules strictly isolate each user's records.",
                "Sensitive dietary preferences" to "Allergy and dietary selections are optional, stored privately, never logged in analytics, and editable or deletable at any time from Profile."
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
                EyebrowLabel(
                    text = eyebrow,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
            item {
                GroupedListSection {
                    sections.forEachIndexed { index, (heading, body) ->
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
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
                        if (index < sections.lastIndex) {
                            GroupedDivider(startIndent = 16.dp)
                        }
                    }
                }
            }
        }
    }
}
