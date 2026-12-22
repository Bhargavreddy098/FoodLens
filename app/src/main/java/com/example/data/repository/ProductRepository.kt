package com.example.data.repository

import android.util.Log
import com.example.core.database.FoodLensDao
import com.example.data.mapper.EntityMapper
import com.example.data.mapper.ProductMapper
import com.example.data.remote.FirestoreUserRepository
import com.example.data.remote.OpenFoodFactsApi
import com.example.domain.model.AlternativeSuggestion
import com.example.domain.model.FavoriteItem
import com.example.domain.model.FoodProduct
import com.example.domain.model.ProductSource
import com.example.domain.model.ScanHistoryItem
import com.example.domain.nutrition.NutritionAnalysisEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val TAG = "ProductRepository"
private val CACHE_FRESH_MS = TimeUnit.DAYS.toMillis(7)

sealed interface ProductLookupResult {
    data class Found(val product: FoodProduct, val fromCache: Boolean) : ProductLookupResult
    data class NotFound(val barcode: String) : ProductLookupResult
    data class NetworkError(val barcode: String, val message: String) : ProductLookupResult
}

class ProductRepository(
    private val api: OpenFoodFactsApi,
    private val dao: FoodLensDao,
    private val firestoreRepo: FirestoreUserRepository
) {
    val localHistory: Flow<List<ScanHistoryItem>> =
        dao.observeHistory(100).map { list -> list.map(EntityMapper::toHistoryDomain) }

    val localFavorites: Flow<List<FavoriteItem>> =
        dao.observeFavorites().map { list -> list.map(EntityMapper::toFavoriteDomain) }

    val cachedProductsByBarcode: Flow<Map<String, FoodProduct>> =
        dao.observeAllProducts().map { list ->
            list.associate { it.barcode to EntityMapper.toDomain(it) }
        }

    fun observeIsFavorite(barcode: String): Flow<Boolean> = dao.observeIsFavorite(barcode)

    /**
     * Lookup sequence:
     * 1. Check local Room database cache.
     * 2. Return fresh cached data (or user OCR custom product) immediately.
     * 3. Fetch updated data from Open Food Facts with brief exponential backoff on transient failures.
     * 4. Normalize and save to Room + record in history (local + Firestore when signed in).
     */
    suspend fun lookupBarcode(
        barcode: String,
        forceRefresh: Boolean = false,
        recordInHistory: Boolean = true
    ): ProductLookupResult = withContext(Dispatchers.IO) {
        val clean = barcode.trim()
        val cachedEntity = dao.getProduct(clean)
        val cachedProduct = cachedEntity?.let(EntityMapper::toDomain)

        if (cachedProduct != null && !forceRefresh) {
            val isFresh = System.currentTimeMillis() - cachedProduct.cachedAtEpochMs < CACHE_FRESH_MS
            if (isFresh || cachedProduct.source == ProductSource.USER_OCR) {
                if (recordInHistory) saveHistory(cachedProduct)
                return@withContext ProductLookupResult.Found(cachedProduct, fromCache = true)
            }
        }

        try {
            val response = retryOnTransient { api.getProductByBarcode(clean) }
            val dto = response.product
            if (response.status == 1 && dto != null) {
                val mapped = ProductMapper.mapOffProduct(dto, fallbackBarcode = clean)
                if (mapped != null) {
                    dao.upsertProduct(EntityMapper.toEntity(mapped))
                    if (recordInHistory) saveHistory(mapped)
                    return@withContext ProductLookupResult.Found(mapped, fromCache = false)
                }
            }
            if (cachedProduct != null) {
                if (recordInHistory) saveHistory(cachedProduct)
                return@withContext ProductLookupResult.Found(cachedProduct, fromCache = true)
            }
            ProductLookupResult.NotFound(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Product lookup failed for $clean", e)
            if (cachedProduct != null) {
                if (recordInHistory) saveHistory(cachedProduct)
                ProductLookupResult.Found(cachedProduct, fromCache = true)
            } else {
                ProductLookupResult.NetworkError(
                    barcode = clean,
                    message = "Couldn't reach Open Food Facts. Check your connection and try again."
                )
            }
        }
    }

    suspend fun searchProducts(query: String): Result<List<FoodProduct>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext Result.success(emptyList())
        return@withContext try {
            val response = retryOnTransient { api.searchProducts(trimmed, pageSize = 16) }
            val mapped = response.products.mapNotNull { ProductMapper.mapOffProduct(it) }
            if (mapped.isNotEmpty()) {
                dao.upsertProducts(mapped.map(EntityMapper::toEntity))
            }
            Result.success(mapped)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Search failed for '$trimmed'", e)
            val fallback = dao.searchCachedProducts(trimmed).map(EntityMapper::toDomain)
            if (fallback.isNotEmpty()) {
                Result.success(fallback)
            } else {
                Result.failure(Exception("Unable to search Open Food Facts right now.", e))
            }
        }
    }

    suspend fun findAlternatives(product: FoodProduct): Result<List<AlternativeSuggestion>> =
        withContext(Dispatchers.IO) {
            val categoryTag = product.categoryTags.lastOrNull()
                ?: product.categoryTags.firstOrNull()
                ?: return@withContext Result.success(emptyList())
            val readableCategory = ProductMapper.cleanTag(categoryTag)

            return@withContext try {
                val response = retryOnTransient {
                    api.searchByCategory(
                        categoryTag = categoryTag,
                        sortBy = "nutriscore_score",
                        pageSize = 20
                    )
                }
                val candidates = response.products.mapNotNull { ProductMapper.mapOffProduct(it) }
                if (candidates.isNotEmpty()) {
                    dao.upsertProducts(candidates.map(EntityMapper::toEntity))
                }
                Result.success(NutritionAnalysisEngine.rankAlternatives(product, candidates, readableCategory))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Alternatives lookup failed for $categoryTag", e)
                Result.failure(Exception("Could not load comparable alternatives right now.", e))
            }
        }

    suspend fun saveCustomOcrProduct(product: FoodProduct) {
        withContext(Dispatchers.IO) {
            dao.upsertProduct(EntityMapper.toEntity(product))
            saveHistory(product)
            firestoreRepo.saveCustomProduct(product)
        }
    }

    suspend fun toggleFavorite(product: FoodProduct, makeFavorite: Boolean) {
        withContext(Dispatchers.IO) {
            if (makeFavorite) {
                dao.upsertFavorite(EntityMapper.toFavoriteEntity(product))
            } else {
                dao.deleteFavorite(product.barcode)
            }
            firestoreRepo.setFavorite(product, makeFavorite)
        }
    }

    suspend fun deleteHistoryItem(barcode: String) {
        withContext(Dispatchers.IO) {
            dao.deleteHistoryItem(barcode)
            firestoreRepo.deleteHistoryEntry(barcode)
        }
    }

    suspend fun clearAllHistory() {
        withContext(Dispatchers.IO) {
            dao.clearHistory()
            firestoreRepo.clearAllHistory()
        }
    }

    suspend fun saveHistory(product: FoodProduct) {
        dao.upsertHistory(EntityMapper.toHistoryEntity(product))
        firestoreRepo.recordScan(product)
    }

    suspend fun clearLocalCaches() {
        withContext(Dispatchers.IO) {
            dao.clearHistory()
            dao.clearFavorites()
            dao.clearProductCache()
        }
    }

    private suspend fun <T> retryOnTransient(attempts: Int = 2, block: suspend () -> T): T {
        var lastError: Exception? = null
        var delayMs = 350L
        repeat(attempts) { attempt ->
            try {
                return block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                lastError = e
                if (attempt < attempts - 1) {
                    delay(delayMs)
                    delayMs *= 2
                }
            }
        }
        throw lastError ?: IOException("Network request failed")
    }
}
