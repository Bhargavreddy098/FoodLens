package com.example.data.mapper

import com.example.data.remote.OffProductDto
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientFacts
import com.example.domain.model.ProductSource
import java.util.Locale

import kotlin.math.round

object ProductMapper {

    private val exactBeverageSlugs = setOf(
        "beverages", "beverage", "non-alcoholic-beverages", "alcoholic-beverages",
        "carbonated-drinks", "soft-drinks", "sodas", "soda", "waters", "water",
        "mineral-waters", "spring-waters", "flavored-waters", "juices-and-nectars",
        "fruit-juices", "vegetable-juices", "juices", "juice", "nectars",
        "plant-based-beverages", "plant-based-milk-alternatives", "milks", "milk",
        "dairy-drinks", "fermented-milk-drinks", "milkshakes", "energy-drinks",
        "sports-drinks", "isotonic-drinks", "iced-teas", "teas", "coffees",
        "smoothies", "smoothie", "hot-beverages", "cold-beverages", "kombucha",
        "beers", "wines", "spirits", "ciders"
    )

    private val beverageTokens = setOf(
        "beverage", "beverages", "drink", "drinks", "juice", "juices",
        "soda", "sodas", "smoothie", "smoothies", "milkshake", "milkshakes",
        "kombucha", "water", "waters", "milk", "milks", "tea", "teas",
        "coffee", "coffees"
    )

    private val nonBeverageFoodTokens = setOf(
        "oil", "oils", "butter", "ghee", "chocolate", "chocolates", "cake", "cakes",
        "biscuit", "biscuits", "cookie", "cookies", "candy", "candies",
        "confection", "confectionery", "cheese", "yogurt", "yoghurt",
        "steak", "steaks", "meat", "meats", "melon", "sauce", "sauces", "dressing",
        "soup", "soups", "bread", "cereal", "cereals", "chip", "chips",
        "snack", "snacks", "paste", "spread", "spreads", "jam", "jams"
    )

    private val nonBeverageCompoundMarkers = listOf(
        "foods-and-beverages", "ice-cream", "iced-coffee-cake", "tea-biscuit", "coffee-cake"
    )

    private val nonBeverageContainerExclusionTokens = setOf(
        "oil", "oils", "fat", "fats", "sauce", "sauces", "dressing", "ghee", "butter"
    )

    fun mapOffProduct(dto: OffProductDto, fallbackBarcode: String? = null): FoodProduct? {
        val barcode = (dto.code?.takeIf { it.isNotBlank() } ?: fallbackBarcode)?.trim() ?: return null
        val name = dto.productNameEn?.takeIf { it.isNotBlank() }
            ?: dto.productName?.takeIf { it.isNotBlank() }
            ?: return null

        val nutriments = dto.nutriments.orEmpty()
        val categoriesTags = dto.categoriesTags.orEmpty()
        val categoriesClean = categoriesTags.map(::cleanTag).ifEmpty {
            dto.categories?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }.orEmpty()
        }

        val isBeverage = detectBeverage(categoriesTags, dto.productQuantityUnit, dto.servingSize)

        val (pkgValue, pkgUnit) = parseQuantity(dto.productQuantity, dto.productQuantityUnit, dto.quantity)
        val (srvValue, srvUnit) = parseQuantity(dto.servingQuantity, dto.servingQuantityUnit, dto.servingSize)

        val servingTo100Factor: Double? = if (
            srvValue != null && srvValue > 0.0 && (srvUnit == "g" || srvUnit == "ml")
        ) {
            100.0 / srvValue
        } else {
            null
        }

        fun readPer100WithServingFallback(
            per100Key: String,
            servingKey: String,
            transform: (Double) -> Double = { it },
            decimals: Int = 2
        ): Double? {
            readDouble(nutriments, per100Key)?.let { return transform(it) }
            val factor = servingTo100Factor ?: return null
            return readDouble(nutriments, servingKey)?.let { roundTo(transform(it) * factor, decimals) }
        }

        val energyKcal100 = readDouble(nutriments, "energy-kcal_100g")
            ?: readDouble(nutriments, "energy-kcal")
            ?: readDouble(nutriments, "energy-kj_100g")?.let { roundTo(it / 4.184, 1) }
            ?: servingTo100Factor?.let { factor ->
                readDouble(nutriments, "energy-kcal_serving")?.let { roundTo(it * factor, 1) }
                    ?: readDouble(nutriments, "energy-kj_serving")?.let { roundTo((it / 4.184) * factor, 1) }
            }
        val fat100 = readPer100WithServingFallback("fat_100g", "fat_serving")
        val satFat100 = readPer100WithServingFallback("saturated-fat_100g", "saturated-fat_serving")
        val carbs100 = readPer100WithServingFallback("carbohydrates_100g", "carbohydrates_serving")
        val sugars100 = readPer100WithServingFallback("sugars_100g", "sugars_serving")
        val addedSugars100 = readPer100WithServingFallback("added-sugars_100g", "added-sugars_serving")
        val fiber100 = readPer100WithServingFallback("fiber_100g", "fiber_serving")
        val protein100 = readPer100WithServingFallback("proteins_100g", "proteins_serving")
        // Keep sodium (mg) and salt (g) strictly separate; Open Food Facts stores sodium_100g in grams.
        val sodiumMg100 = readPer100WithServingFallback(
            per100Key = "sodium_100g",
            servingKey = "sodium_serving",
            transform = { it * 1000.0 },
            decimals = 1
        )
        val saltG100 = readPer100WithServingFallback(
            per100Key = "salt_100g",
            servingKey = "salt_serving",
            decimals = 3
        )

        val hasServing = listOf(
            "energy-kcal_serving", "fat_serving", "sugars_serving", "proteins_serving", "salt_serving"
        ).any { nutriments[it] != null }

        val perServing = if (hasServing) {
            NutrientFacts(
                energyKcal = readDouble(nutriments, "energy-kcal_serving"),
                totalFatG = readDouble(nutriments, "fat_serving"),
                saturatedFatG = readDouble(nutriments, "saturated-fat_serving"),
                carbohydratesG = readDouble(nutriments, "carbohydrates_serving"),
                totalSugarsG = readDouble(nutriments, "sugars_serving"),
                addedSugarsG = readDouble(nutriments, "added-sugars_serving"),
                fiberG = readDouble(nutriments, "fiber_serving"),
                proteinG = readDouble(nutriments, "proteins_serving"),
                sodiumMg = readDouble(nutriments, "sodium_serving")?.let { it * 1000.0 },
                saltG = readDouble(nutriments, "salt_serving")
            )
        } else null

        val allergensList = dto.allergensTags.orEmpty().map(::cleanTag).distinct()
        val tracesList = dto.tracesTags.orEmpty().map(::cleanTag).distinct()
        val ingredientsText = dto.ingredientsTextEn?.takeIf { it.isNotBlank() }
            ?: dto.ingredientsText?.takeIf { it.isNotBlank() }
        val allergensKnown = dto.allergensTags != null || !dto.allergensFromIngredients.isNullOrBlank() || !ingredientsText.isNullOrBlank()

        val nova = parseNova(dto.novaGroup)

        return FoodProduct(
            barcode = barcode,
            name = name.trim(),
            brand = dto.brands?.split(",")?.firstOrNull()?.trim()?.takeIf { it.isNotBlank() },
            imageUrl = dto.imageFrontUrl?.takeIf { it.isNotBlank() } ?: dto.imageUrl?.takeIf { it.isNotBlank() },
            quantityText = dto.quantity?.takeIf { it.isNotBlank() },
            packageSizeValue = pkgValue,
            packageSizeUnit = pkgUnit,
            servingSizeText = dto.servingSize?.takeIf { it.isNotBlank() },
            servingSizeValue = srvValue,
            servingSizeUnit = srvUnit,
            isBeverage = isBeverage,
            categories = categoriesClean.take(10),
            categoryTags = categoriesTags.take(10),
            ingredientsText = ingredientsText,
            ingredientsList = dto.ingredientsTags.orEmpty().map(::cleanTag).take(50),
            allergens = allergensList,
            traces = tracesList,
            allergensKnown = allergensKnown,
            additives = dto.additivesTags.orEmpty().map(::cleanTag).take(30),
            labels = dto.labelsTags.orEmpty().map(::cleanTag).take(20),
            countries = dto.countriesTags.orEmpty().map(::cleanTag).take(10),
            nutriScoreGrade = NutriScoreGrade.fromRaw(dto.nutriscoreGrade),
            novaGroup = nova,
            nutritionPer100 = NutrientFacts(
                energyKcal = energyKcal100,
                totalFatG = fat100,
                saturatedFatG = satFat100,
                carbohydratesG = carbs100,
                totalSugarsG = sugars100,
                addedSugarsG = addedSugars100,
                fiberG = fiber100,
                proteinG = protein100,
                sodiumMg = sodiumMg100,
                saltG = saltG100
            ),
            nutritionPerServing = perServing,
            source = ProductSource.OPEN_FOOD_FACTS,
            sourceUrl = "https://world.openfoodfacts.org/product/$barcode",
            lastUpdatedEpochMs = dto.lastModifiedT?.let { it * 1000L },
            cachedAtEpochMs = System.currentTimeMillis()
        )
    }

    private fun readDouble(map: Map<String, Any?>, key: String): Double? {
        val raw = map[key] ?: return null
        return when (raw) {
            is Number -> raw.toDouble().takeIf { it.isFinite() && it >= 0.0 }
            is String -> raw.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
            else -> null
        }
    }

    private fun parseNova(raw: Any?): Int? {
        val num = when (raw) {
            is Number -> raw.toInt()
            is String -> raw.toIntOrNull()
            else -> null
        }
        return num?.takeIf { it in 1..4 }
    }

    private fun parseQuantity(qtyRaw: Any?, unitRaw: String?, fallbackText: String?): Pair<Double?, String?> {
        val numeric = when (qtyRaw) {
            is Number -> qtyRaw.toDouble()
            is String -> qtyRaw.toDoubleOrNull()
            else -> null
        }
        if (numeric != null && numeric > 0) {
            val unit = unitRaw?.trim()?.lowercase(Locale.ROOT)
            return when (unit) {
                "kg" -> numeric * 1000.0 to "g"
                "l" -> numeric * 1000.0 to "ml"
                "g", "ml" -> numeric to unit
                else -> numeric to unit
            }
        }
        if (!fallbackText.isNullOrBlank()) {
            val match = Regex("""(\d+(?:[.,]\d+)?)\s*(kg|g|ml|l)\b""", RegexOption.IGNORE_CASE).find(fallbackText)
            if (match != null) {
                val v = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null to null
                val u = match.groupValues[2].lowercase(Locale.ROOT)
                return when (u) {
                    "kg" -> v * 1000.0 to "g"
                    "l" -> v * 1000.0 to "ml"
                    else -> v to u
                }
            }
        }
        return null to null
    }

    private fun detectBeverage(categoriesTags: List<String>, unit: String?, servingSize: String?): Boolean {
        val slugs = categoriesTags.map { tag ->
            tag.substringAfter(":", tag).trim().lowercase(Locale.ROOT)
        }.filter { it.isNotBlank() }

        val hasExplicitBeverageTag = slugs.any { slug ->
            val tokens = slug.split('-')
            val excluded = nonBeverageCompoundMarkers.any { marker -> slug.contains(marker) } ||
                tokens.any { token -> token in nonBeverageFoodTokens }
            if (excluded) {
                false
            } else {
                slug in exactBeverageSlugs || tokens.any { token -> token in beverageTokens }
            }
        }
        if (hasExplicitBeverageTag) return true

        val hasNonBeverageFoodTag = slugs.any { slug ->
            !slug.contains("foods-and-beverages") &&
                slug.split('-').any { token -> token in nonBeverageContainerExclusionTokens }
        }
        if (hasNonBeverageFoodTag) return false

        if (unit?.equals("ml", ignoreCase = true) == true || unit?.equals("l", ignoreCase = true) == true) return true
        return servingSize?.lowercase(Locale.ROOT)?.contains(Regex("""\b\d+(?:[.,]\d+)?\s*ml\b""")) == true
    }

    private fun roundTo(value: Double, decimals: Int): Double {
        var factor = 1.0
        repeat(decimals) { factor *= 10.0 }
        return round(value * factor) / factor
    }

    fun cleanTag(raw: String): String {
        val withoutPrefix = raw.substringAfter(":", raw)
        return withoutPrefix
            .replace('-', ' ')
            .trim()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    }
}
