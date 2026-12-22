package com.example.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_products")
data class CachedProductEntity(
    @PrimaryKey val barcode: String,
    val name: String,
    val brand: String?,
    val imageUrl: String?,
    val quantityText: String?,
    val packageSizeValue: Double?,
    val packageSizeUnit: String?,
    val servingSizeText: String?,
    val servingSizeValue: Double?,
    val servingSizeUnit: String?,
    val isBeverage: Boolean,
    val categoriesJoined: String,
    val categoryTagsJoined: String,
    val ingredientsText: String?,
    val ingredientsJoined: String,
    val allergensJoined: String,
    val tracesJoined: String,
    val allergensKnown: Boolean,
    val additivesJoined: String,
    val labelsJoined: String,
    val countriesJoined: String,
    val nutriScoreGrade: String,
    val novaGroup: Int?,
    val energyKcal100: Double?,
    val totalFatG100: Double?,
    val saturatedFatG100: Double?,
    val carbohydratesG100: Double?,
    val totalSugarsG100: Double?,
    val addedSugarsG100: Double?,
    val fiberG100: Double?,
    val proteinG100: Double?,
    val sodiumMg100: Double?,
    val saltG100: Double?,
    val energyKcalServing: Double?,
    val totalFatGServing: Double?,
    val saturatedFatGServing: Double?,
    val carbohydratesGServing: Double?,
    val totalSugarsGServing: Double?,
    val addedSugarsGServing: Double?,
    val fiberGServing: Double?,
    val proteinGServing: Double?,
    val sodiumMgServing: Double?,
    val saltGServing: Double?,
    val hasServingData: Boolean,
    val sourceId: String,
    val sourceUrl: String?,
    val lastUpdatedEpochMs: Long?,
    val cachedAtEpochMs: Long
)

@Entity(tableName = "local_history")
data class LocalHistoryEntity(
    @PrimaryKey val barcode: String,
    val productName: String,
    val brand: String?,
    val imageUrl: String?,
    val nutriScoreGrade: String,
    val categoriesJoined: String,
    val dataSource: String,
    val scannedAtEpochMs: Long
)

@Entity(tableName = "local_favorites")
data class LocalFavoriteEntity(
    @PrimaryKey val barcode: String,
    val productName: String,
    val brand: String?,
    val imageUrl: String?,
    val nutriScoreGrade: String,
    val addedAtEpochMs: Long
)

@Entity(tableName = "ai_explanation_cache")
data class AiExplanationCacheEntity(
    @PrimaryKey val cacheKey: String,
    val barcode: String,
    val summary: String,
    val strengthsJoined: String,
    val considerationsJoined: String,
    val ingredientExplanationsJson: String,
    val limitationsJoined: String,
    val createdAtEpochMs: Long
)
