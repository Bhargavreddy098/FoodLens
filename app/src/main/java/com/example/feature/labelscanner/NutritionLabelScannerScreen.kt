package com.example.feature.labelscanner

import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.EyebrowLabel
import com.example.core.designsystem.FoodLensCard
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.PulsingDotsIndicator
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.core.utilities.NutritionLabelParser
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientFacts
import com.example.domain.model.ProductSource
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionLabelScannerScreen(
    barcode: String,
    onSaveProduct: (FoodProduct) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val semantic = LocalFoodLensColors.current
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    DisposableEffect(Unit) {
        onDispose { recognizer.close() }
    }

    var productName by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var servingSize by remember { mutableStateOf("") }
    var isBeverage by remember { mutableStateOf(false) }
    var energy by remember { mutableStateOf("") }
    var totalFat by remember { mutableStateOf("") }
    var satFat by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var sugars by remember { mutableStateOf("") }
    var addedSugars by remember { mutableStateOf("") }
    var fiber by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var sodiumMg by remember { mutableStateOf("") }
    var saltG by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }

    var uncertainFields by remember { mutableStateOf(setOf<String>()) }
    var isProcessing by remember { mutableStateOf(false) }
    var ocrStatus by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    fun applyParsed(rawText: String) {
        val parsed = NutritionLabelParser.parse(rawText)
        val flagged = mutableSetOf<String>()
        fun setIfFound(current: String, field: com.example.core.utilities.ParsedLabelField, key: String): String {
            val v = field.value ?: return current
            if (field.needsConfirmation) flagged.add(key)
            return v.toString().removeSuffix(".0")
        }
        if (parsed.servingSize != null && servingSize.isBlank()) servingSize = parsed.servingSize
        energy = setIfFound(energy, parsed.energyKcal, "energy")
        totalFat = setIfFound(totalFat, parsed.totalFat, "fat")
        satFat = setIfFound(satFat, parsed.saturatedFat, "satFat")
        carbs = setIfFound(carbs, parsed.carbohydrates, "carbs")
        sugars = setIfFound(sugars, parsed.totalSugars, "sugars")
        addedSugars = setIfFound(addedSugars, parsed.addedSugars, "addedSugars")
        fiber = setIfFound(fiber, parsed.fiber, "fiber")
        protein = setIfFound(protein, parsed.protein, "protein")
        sodiumMg = setIfFound(sodiumMg, parsed.sodiumMg, "sodium")
        saltG = setIfFound(saltG, parsed.saltG, "salt")
        if (!parsed.ingredientsText.isNullOrBlank()) ingredients = parsed.ingredientsText
        uncertainFields = flagged
        ocrStatus = "Text read on your phone. Please check every number before saving."
    }

    fun processImage(image: InputImage) {
        isProcessing = true
        ocrStatus = null
        recognizer.process(image)
            .addOnSuccessListener { result ->
                isProcessing = false
                if (result.text.isBlank()) {
                    ocrStatus = "Couldn't read the label. Try a brighter, closer photo."
                } else {
                    applyParsed(result.text)
                }
            }
            .addOnFailureListener { e ->
                isProcessing = false
                Log.w("LabelOCR", "OCR failed", e)
                ocrStatus = "Couldn't read text from that photo."
            }
    }

    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            processImage(InputImage.fromBitmap(bitmap, 0))
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                processImage(InputImage.fromFilePath(context, uri))
            } catch (e: Exception) {
                ocrStatus = "Could not open image."
            }
        }
    }

    fun handleSave() {
        if (productName.isBlank()) {
            formError = "Please enter the product name before saving."
            return
        }
        val product = FoodProduct(
            barcode = barcode,
            name = productName.trim(),
            brand = brand.trim().takeIf { it.isNotBlank() },
            servingSizeText = servingSize.trim().takeIf { it.isNotBlank() },
            isBeverage = isBeverage,
            ingredientsText = ingredients.trim().takeIf { it.isNotBlank() },
            allergensKnown = false,
            nutriScoreGrade = NutriScoreGrade.UNKNOWN,
            novaGroup = null,
            nutritionPer100 = NutrientFacts(
                energyKcal = energy.toDoubleOrNull()?.takeIf { it in 0.0..1500.0 },
                totalFatG = totalFat.toDoubleOrNull()?.takeIf { it in 0.0..100.0 },
                saturatedFatG = satFat.toDoubleOrNull()?.takeIf { it in 0.0..100.0 },
                carbohydratesG = carbs.toDoubleOrNull()?.takeIf { it in 0.0..100.0 },
                totalSugarsG = sugars.toDoubleOrNull()?.takeIf { it in 0.0..100.0 },
                addedSugarsG = addedSugars.toDoubleOrNull()?.takeIf { it in 0.0..100.0 },
                fiberG = fiber.toDoubleOrNull()?.takeIf { it in 0.0..100.0 },
                proteinG = protein.toDoubleOrNull()?.takeIf { it in 0.0..100.0 },
                sodiumMg = sodiumMg.toDoubleOrNull()?.takeIf { it in 0.0..40000.0 },
                saltG = saltG.toDoubleOrNull()?.takeIf { it in 0.0..100.0 }
            ),
            source = ProductSource.USER_OCR,
            sourceUrl = null
        )
        onSaveProduct(product)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = semantic.subtleBorder
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = stringResource(R.string.label_scanner_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 0.5.dp, color = semantic.divider)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (formError != null) {
                            Text(
                                text = formError.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        val saveInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = { handleSave() },
                            interactionSource = saveInteraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .pressScale(saveInteraction, pressedScale = 0.96f)
                                .testTag("label_save_confirm_button"),
                            shape = RoundedCornerShape(12.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = "Save to my phone",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FoodLensCard(
                    modifier = Modifier.staggeredEntrance(0),
                    containerColor = semantic.mintContainer,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.label_scanner_privacy),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { takePhotoLauncher.launch(null) },
                        enabled = !isProcessing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("label_capture_camera_button"),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Take photo", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = {
                            pickPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("label_capture_gallery_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.5.dp, semantic.subtleBorder)
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("From photos", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (isProcessing) {
                item {
                    FoodLensCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PulsingDotsIndicator(
                                color = MaterialTheme.colorScheme.secondary,
                                dotSize = 6.dp,
                                spacing = 5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Reading nutrition box…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (ocrStatus != null) {
                item {
                    FoodLensCard(
                        containerColor = semantic.warningContainer,
                        borderColor = semantic.warning.copy(alpha = 0.25f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = semantic.warning,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = ocrStatus.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Identity section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EyebrowLabel(text = "Product details")
                        Text(
                            text = barcode,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FoodLensCard {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = productName,
                                onValueChange = { productName = it; formError = null },
                                label = { Text("Product name *") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("label_product_name_input")
                            )
                            OutlinedTextField(
                                value = brand,
                                onValueChange = { brand = it },
                                label = { Text("Brand (optional)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Beverage (per 100ml)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(checked = isBeverage, onCheckedChange = { isBeverage = it })
                            }
                        }
                    }
                }
            }

            // Nutrition grid section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EyebrowLabel(
                        text = "Nutrition per ${if (isBeverage) "100ml" else "100g"} (blank if unknown)",
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    FoodLensCard {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                NutrientField("Calories", energy, { energy = it }, "energy" in uncertainFields, Modifier.weight(1f))
                                NutrientField("Total fat (g)", totalFat, { totalFat = it }, "fat" in uncertainFields, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                NutrientField("Sat. fat (g)", satFat, { satFat = it }, "satFat" in uncertainFields, Modifier.weight(1f))
                                NutrientField("Carbs (g)", carbs, { carbs = it }, "carbs" in uncertainFields, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                NutrientField("Total sugars (g)", sugars, { sugars = it }, "sugars" in uncertainFields, Modifier.weight(1f))
                                NutrientField("Added sugars (g)", addedSugars, { addedSugars = it }, "addedSugars" in uncertainFields, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                NutrientField("Fiber (g)", fiber, { fiber = it }, "fiber" in uncertainFields, Modifier.weight(1f))
                                NutrientField("Protein (g)", protein, { protein = it }, "protein" in uncertainFields, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                NutrientField("Sodium (mg)", sodiumMg, { sodiumMg = it }, "sodium" in uncertainFields, Modifier.weight(1f))
                                NutrientField("Salt (g)", saltG, { saltG = it }, "salt" in uncertainFields, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Serving & ingredients section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EyebrowLabel(
                        text = "Serving & ingredients",
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    FoodLensCard {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = servingSize,
                                onValueChange = { servingSize = it },
                                label = { Text("Serving size (e.g. 30g)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = ingredients,
                                onValueChange = { ingredients = it },
                                label = { Text("Ingredients list (optional)") },
                                minLines = 3,
                                maxLines = 6,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun NutrientField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    needsConfirm: Boolean,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            if (next.isEmpty() || next.matches(Regex("""\d{0,5}(?:\.\d{0,2})?"""))) {
                onValueChange(next)
            }
        },
        textStyle = MaterialTheme.typography.bodyMedium.tabular(),
        label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
        supportingText = if (needsConfirm) {
            { Text("Verify value", color = semantic.warning, style = MaterialTheme.typography.labelSmall) }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = if (needsConfirm) semantic.warning.copy(alpha = 0.55f) else semantic.subtleBorder
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}
