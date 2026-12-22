package com.example.data.mapper

import com.example.core.database.CachedProductEntity
import com.example.core.database.LocalFavoriteEntity
import com.example.core.database.LocalHistoryEntity
import com.example.domain.model.FavoriteItem
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientFacts
import com.example.domain.model.ProductSource
import com.example.domain.model.ScanHistoryItem

private const val SEP = "\u001F"

object EntityMapper {

    fun toEntity(p: FoodProduct): CachedProductEntity = CachedProductEntity(
        barcode = p.barcode,
        name = p.name,
        brand = p.brand,
        imageUrl = p.imageUrl,
        quantityText = p.quantityText,
        packageSizeValue = p.packageSizeValue,
        packageSizeUnit = p.packageSizeUnit,
        servingSizeText = p.servingSizeText,
        servingSizeValue = p.servingSizeValue,
        servingSizeUnit = p.servingSizeUnit,
        isBeverage = p.isBeverage,
        categoriesJoined = p.categories.joinToString(SEP),
        categoryTagsJoined = p.categoryTags.joinToString(SEP),
        ingredientsText = p.ingredientsText,
        ingredientsJoined = p.ingredientsList.joinToString(SEP),
        allergensJoined = p.allergens.joinToString(SEP),
        tracesJoined = p.traces.joinToString(SEP),
        allergensKnown = p.allergensKnown,
        additivesJoined = p.additives.joinToString(SEP),
        labelsJoined = p.labels.joinToString(SEP),
        countriesJoined = p.countries.joinToString(SEP),
        nutriScoreGrade = p.nutriScoreGrade.name,
        novaGroup = p.novaGroup,
        energyKcal100 = p.nutritionPer100.energyKcal,
        totalFatG100 = p.nutritionPer100.totalFatG,
        saturatedFatG100 = p.nutritionPer100.saturatedFatG,
        carbohydratesG100 = p.nutritionPer100.carbohydratesG,
        totalSugarsG100 = p.nutritionPer100.totalSugarsG,
        addedSugarsG100 = p.nutritionPer100.addedSugarsG,
        fiberG100 = p.nutritionPer100.fiberG,
        proteinG100 = p.nutritionPer100.proteinG,
        sodiumMg100 = p.nutritionPer100.sodiumMg,
        saltG100 = p.nutritionPer100.saltG,
        energyKcalServing = p.nutritionPerServing?.energyKcal,
        totalFatGServing = p.nutritionPerServing?.totalFatG,
        saturatedFatGServing = p.nutritionPerServing?.saturatedFatG,
        carbohydratesGServing = p.nutritionPerServing?.carbohydratesG,
        totalSugarsGServing = p.nutritionPerServing?.totalSugarsG,
        addedSugarsGServing = p.nutritionPerServing?.addedSugarsG,
        fiberGServing = p.nutritionPerServing?.fiberG,
        proteinGServing = p.nutritionPerServing?.proteinG,
        sodiumMgServing = p.nutritionPerServing?.sodiumMg,
        saltGServing = p.nutritionPerServing?.saltG,
        hasServingData = p.nutritionPerServing != null,
        sourceId = p.source.id,
        sourceUrl = p.sourceUrl,
        lastUpdatedEpochMs = p.lastUpdatedEpochMs,
        cachedAtEpochMs = p.cachedAtEpochMs
    )

    fun toDomain(e: CachedProductEntity): FoodProduct = FoodProduct(
        barcode = e.barcode,
        name = e.name,
        brand = e.brand,
        imageUrl = e.imageUrl,
        quantityText = e.quantityText,
        packageSizeValue = e.packageSizeValue,
        packageSizeUnit = e.packageSizeUnit,
        servingSizeText = e.servingSizeText,
        servingSizeValue = e.servingSizeValue,
        servingSizeUnit = e.servingSizeUnit,
        isBeverage = e.isBeverage,
        categories = e.categoriesJoined.splitNonEmpty(),
        categoryTags = e.categoryTagsJoined.splitNonEmpty(),
        ingredientsText = e.ingredientsText,
        ingredientsList = e.ingredientsJoined.splitNonEmpty(),
        allergens = e.allergensJoined.splitNonEmpty(),
        traces = e.tracesJoined.splitNonEmpty(),
        allergensKnown = e.allergensKnown,
        additives = e.additivesJoined.splitNonEmpty(),
        labels = e.labelsJoined.splitNonEmpty(),
        countries = e.countriesJoined.splitNonEmpty(),
        nutriScoreGrade = NutriScoreGrade.fromRaw(e.nutriScoreGrade),
        novaGroup = e.novaGroup,
        nutritionPer100 = NutrientFacts(
            energyKcal = e.energyKcal100,
            totalFatG = e.totalFatG100,
            saturatedFatG = e.saturatedFatG100,
            carbohydratesG = e.carbohydratesG100,
            totalSugarsG = e.totalSugarsG100,
            addedSugarsG = e.addedSugarsG100,
            fiberG = e.fiberG100,
            proteinG = e.proteinG100,
            sodiumMg = e.sodiumMg100,
            saltG = e.saltG100
        ),
        nutritionPerServing = if (e.hasServingData) {
            NutrientFacts(
                energyKcal = e.energyKcalServing,
                totalFatG = e.totalFatGServing,
                saturatedFatG = e.saturatedFatGServing,
                carbohydratesG = e.carbohydratesGServing,
                totalSugarsG = e.totalSugarsGServing,
                addedSugarsG = e.addedSugarsGServing,
                fiberG = e.fiberGServing,
                proteinG = e.proteinGServing,
                sodiumMg = e.sodiumMgServing,
                saltG = e.saltGServing
            )
        } else null,
        source = ProductSource.fromId(e.sourceId),
        sourceUrl = e.sourceUrl,
        lastUpdatedEpochMs = e.lastUpdatedEpochMs,
        cachedAtEpochMs = e.cachedAtEpochMs
    )

    fun toHistoryEntity(p: FoodProduct, timestampMs: Long = System.currentTimeMillis()): LocalHistoryEntity =
        LocalHistoryEntity(
            barcode = p.barcode,
            productName = p.name,
            brand = p.brand,
            imageUrl = p.imageUrl,
            nutriScoreGrade = p.nutriScoreGrade.name,
            categoriesJoined = p.categories.take(6).joinToString(SEP),
            dataSource = p.source.id,
            scannedAtEpochMs = timestampMs
        )

    fun toHistoryDomain(e: LocalHistoryEntity): ScanHistoryItem = ScanHistoryItem(
        id = e.barcode,
        barcode = e.barcode,
        productName = e.productName,
        brand = e.brand,
        imageUrl = e.imageUrl,
        nutriScoreGrade = NutriScoreGrade.fromRaw(e.nutriScoreGrade),
        categories = e.categoriesJoined.splitNonEmpty(),
        dataSource = e.dataSource,
        scannedAtEpochMs = e.scannedAtEpochMs
    )

    fun toFavoriteEntity(p: FoodProduct, timestampMs: Long = System.currentTimeMillis()): LocalFavoriteEntity =
        LocalFavoriteEntity(
            barcode = p.barcode,
            productName = p.name,
            brand = p.brand,
            imageUrl = p.imageUrl,
            nutriScoreGrade = p.nutriScoreGrade.name,
            addedAtEpochMs = timestampMs
        )

    fun toFavoriteDomain(e: LocalFavoriteEntity): FavoriteItem = FavoriteItem(
        barcode = e.barcode,
        productName = e.productName,
        brand = e.brand,
        imageUrl = e.imageUrl,
        nutriScoreGrade = NutriScoreGrade.fromRaw(e.nutriScoreGrade),
        addedAtEpochMs = e.addedAtEpochMs
    )

    private fun String.splitNonEmpty(): List<String> =
        if (isBlank()) emptyList() else split(SEP).filter { it.isNotBlank() }
}
