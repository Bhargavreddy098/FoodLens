package com.example.data.mapper

import com.example.data.remote.OffProductDto
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientFacts
import com.example.domain.model.ProductSource
import java.util.Locale

object ProductMapper {

    private val beverageKeywords = listOf(
        "beverages", "beverage", "drinks", "drink", "juices", "juice",
        "sodas", "soda", "soft-drinks", "water", "waters", "milk", "milks",
        "plant-based-beverages", "tea", "coffee", "smoothies", "energy-drinks"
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

        val energyKcal100 = readDouble(nutriments, "energy-kcal_100g")
            ?: readDouble(nutriments, "energy-kcal")
            ?: readDouble(nutriments, "energy-kj_100g")?.let { it / 4.184 }
        val fat100 = readDouble(nutriments, "fat_100g")
        val satFat100 = readDouble(nutriments, "saturated-fat_100g")
        val carbs100 = readDouble(nutriments, "carbohydrates_100g")
        val sugars100 = readDouble(nutriments, "sugars_100g")
        val addedSugars100 = readDouble(nutriments, "added-sugars_100g")
        val fiber100 = readDouble(nutriments, "fiber_100g")
        val protein100 = readDouble(nutriments, "proteins_100g")
        // Keep sodium (mg) and salt (g) strictly separate; Open Food Facts stores sodium_100g in grams.
        val sodiumMg100 = readDouble(nutriments, "sodium_100g")?.let { it * 1000.0 }
        val saltG100 = readDouble(nutriments, "salt_100g")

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
        val (pkgValue, pkgUnit) = parseQuantity(dto.productQuantity, dto.productQuantityUnit, dto.quantity)
        val (srvValue, srvUnit) = parseQuantity(dto.servingQuantity, dto.servingQuantityUnit, dto.servingSize)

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
        val tagHit = categoriesTags.any { tag ->
            val lower = tag.lowercase(Locale.ROOT)
            beverageKeywords.any { kw -> lower.contains(kw) }
        }
        if (tagHit) return true
        if (unit?.equals("ml", ignoreCase = true) == true || unit?.equals("l", ignoreCase = true) == true) return true
        return servingSize?.lowercase(Locale.ROOT)?.contains(" ml") == true
    }

    fun cleanTag(raw: String): String {
        val withoutPrefix = raw.substringAfter(":", raw)
        return withoutPrefix
            .replace('-', ' ')
            .trim()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    }
}
