package com.example.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLensDao {

    // Products cache
    @Query("SELECT * FROM cached_products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProduct(barcode: String): CachedProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(entity: CachedProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(entities: List<CachedProductEntity>)

    @Query("SELECT * FROM cached_products WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' LIMIT 30")
    suspend fun searchCachedProducts(query: String): List<CachedProductEntity>

    @Query("SELECT * FROM cached_products")
    fun observeAllProducts(): Flow<List<CachedProductEntity>>

    // Local history
    @Query("SELECT * FROM local_history ORDER BY scannedAtEpochMs DESC LIMIT :limit")
    fun observeHistory(limit: Int = 100): Flow<List<LocalHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entry: LocalHistoryEntity)

    @Query("DELETE FROM local_history WHERE barcode = :barcode")
    suspend fun deleteHistoryItem(barcode: String)

    @Query("DELETE FROM local_history")
    suspend fun clearHistory()

    // Local favorites
    @Query("SELECT * FROM local_favorites ORDER BY addedAtEpochMs DESC")
    fun observeFavorites(): Flow<List<LocalFavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM local_favorites WHERE barcode = :barcode)")
    fun observeIsFavorite(barcode: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(entry: LocalFavoriteEntity)

    @Query("DELETE FROM local_favorites WHERE barcode = :barcode")
    suspend fun deleteFavorite(barcode: String)

    @Query("DELETE FROM local_favorites")
    suspend fun clearFavorites()

    // AI Explanation cache
    @Query("SELECT * FROM ai_explanation_cache WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getAiExplanation(cacheKey: String): AiExplanationCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiExplanation(entity: AiExplanationCacheEntity)

    @Query("DELETE FROM cached_products")
    suspend fun clearProductCache()
}
