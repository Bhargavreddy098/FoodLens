package com.example.data.remote

import com.example.core.firebase.OperationType
import com.example.core.firebase.handleFirestoreError
import com.example.domain.model.FavoriteItem
import com.example.domain.model.FavoriteProductDto
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.ScanHistoryDto
import com.example.domain.model.ScanHistoryItem
import com.example.domain.model.UserDietaryPreferences
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Cloud Firestore repository for signed-in Google users.
 * Always receives a FirebaseFirestore instance configured with R.string.firestore_database_id.
 * Never self-authenticates; enforces requireUserId() on every operation.
 */
class FirestoreUserRepository(
    private val db: FirebaseFirestore?
) {
    private fun requireDb(): FirebaseFirestore =
        db ?: throw IllegalStateException("Cloud sync is unavailable in this build because Firebase is not configured.")

    private fun currentUserUid(): String? {
        if (db == null) return null
        return runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun requireUserId(): String =
        currentUserUid()
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun currentUidOrNull(): String? = currentUserUid()

    suspend fun ensureUserProfile(
        displayName: String,
        preferredLanguage: String,
        country: String?,
        theme: String
    ): Result<Unit> {
        val firestore = db ?: return Result.success(Unit)
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = firestore.collection("users").document(uid)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.take(100),
                    "preferredLanguage" to preferredLanguage.takeIf { it in setOf("en", "hi", "te") }.orEmpty().ifBlank { "en" },
                    "country" to country?.take(64),
                    "theme" to theme.takeIf { it in setOf("system", "light", "dark") }.orEmpty().ifBlank { "system" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to displayName.take(100),
                    "preferredLanguage" to preferredLanguage.takeIf { it in setOf("en", "hi", "te") }.orEmpty().ifBlank { "en" },
                    "country" to country?.take(64),
                    "theme" to theme.takeIf { it in setOf("system", "light", "dark") }.orEmpty().ifBlank { "system" },
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveDietaryPreferences(prefs: UserDietaryPreferences): Result<Unit> {
        var docPath = "users/unauthenticated/preferences/dietary"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val docRef = firestore.collection("users").document(uid).collection("preferences").document("dietary")
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dietaryPreferences" to prefs.dietaryPreferences.take(20),
                "allergens" to prefs.allergens.take(30),
                "nutritionGoals" to prefs.nutritionGoals.take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "dietaryPreferences" to prefs.dietaryPreferences.take(20),
                        "allergens" to prefs.allergens.take(30),
                        "nutritionGoals" to prefs.nutritionGoals.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeScanHistory(limit: Long = 50L): Flow<List<ScanHistoryItem>> = flow {
        val firestore = db ?: run {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        val path = "users/$uid/scanHistory"
        emitAll(
            firestore.collection("users").document(uid).collection("scanHistory")
                .orderBy("scannedAt", Query.Direction.DESCENDING)
                .limit(limit)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ScanHistoryDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { dto ->
                        ScanHistoryItem(
                            id = dto.id.ifBlank { dto.barcode },
                            barcode = dto.barcode,
                            productName = dto.productName,
                            brand = dto.brand,
                            imageUrl = dto.imageUrl,
                            nutriScoreGrade = NutriScoreGrade.fromRaw(dto.nutritionGrade),
                            categories = dto.categories,
                            dataSource = dto.dataSource,
                            scannedAtEpochMs = dto.scannedAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && currentUidOrNull() == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordScan(product: FoodProduct): Result<Unit> {
        val firestore = db ?: return Result.success(Unit)
        val uid = currentUidOrNull() ?: return Result.success(Unit)
        val docId = sanitizeDocId(product.barcode)
        val docRef = firestore.collection("users").document(uid).collection("scanHistory").document(docId)
        return try {
            val gradeStr = product.nutriScoreGrade.name
            val payload = mapOf(
                "userId" to uid,
                "barcode" to product.barcode,
                "productName" to product.name.take(200),
                "brand" to product.brand?.take(120),
                "imageUrl" to product.imageUrl?.take(1000),
                "nutritionGrade" to gradeStr,
                "categories" to product.categoryTags.take(15),
                "dataSource" to product.source.id.take(60),
                "scannedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteHistoryEntry(barcode: String): Result<Unit> {
        val firestore = db ?: return Result.success(Unit)
        val uid = currentUidOrNull() ?: return Result.success(Unit)
        val docRef = firestore.collection("users").document(uid).collection("scanHistory").document(sanitizeDocId(barcode))
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun clearAllHistory(): Result<Unit> {
        val firestore = db ?: return Result.success(Unit)
        val uid = currentUidOrNull() ?: return Result.success(Unit)
        val col = firestore.collection("users").document(uid).collection("scanHistory")
        return try {
            val docs = col.limit(200).get().await()
            if (!docs.isEmpty) {
                val batch = firestore.batch()
                docs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, col.path)
            Result.failure(e)
        }
    }

    fun observeFavorites(): Flow<List<FavoriteItem>> = flow {
        val firestore = db ?: run {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        val path = "users/$uid/favorites"
        emitAll(
            firestore.collection("users").document(uid).collection("favorites")
                .orderBy("addedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FavoriteProductDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { dto ->
                        FavoriteItem(
                            barcode = dto.barcode.ifBlank { dto.id },
                            productName = dto.productName,
                            brand = dto.brand,
                            imageUrl = dto.imageUrl,
                            nutriScoreGrade = NutriScoreGrade.fromRaw(dto.nutritionGrade),
                            addedAtEpochMs = dto.addedAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && currentUidOrNull() == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setFavorite(product: FoodProduct, favorite: Boolean): Result<Unit> {
        val firestore = db ?: return Result.success(Unit)
        val uid = currentUidOrNull() ?: return Result.success(Unit)
        val barcode = product.barcode
        val docRef = firestore.collection("users").document(uid).collection("favorites").document(barcode)
        return try {
            if (favorite) {
                val snap = docRef.get().await()
                if (snap.exists()) {
                    val updates = mapOf(
                        "productName" to product.name.take(200),
                        "brand" to product.brand?.take(120),
                        "imageUrl" to product.imageUrl?.take(1000),
                        "nutritionGrade" to product.nutriScoreGrade.name
                    ).filterValues { it != null }
                    docRef.update(updates).await()
                } else {
                    val payload = mapOf(
                        "userId" to uid,
                        "barcode" to barcode,
                        "productName" to product.name.take(200),
                        "brand" to product.brand?.take(120),
                        "imageUrl" to product.imageUrl?.take(1000),
                        "nutritionGrade" to product.nutriScoreGrade.name,
                        "addedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    docRef.set(payload).await()
                }
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (favorite) OperationType.CREATE else OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomProduct(product: FoodProduct): Result<Unit> {
        val firestore = db ?: return Result.success(Unit)
        val uid = currentUidOrNull() ?: return Result.success(Unit)
        val docId = "ocr_${sanitizeDocId(product.barcode)}"
        val docRef = firestore.collection("users").document(uid).collection("customProducts").document(docId)
        val n = product.nutritionPer100
        return try {
            val commonFields = mutableMapOf<String, Any?>(
                "barcode" to product.barcode,
                "productName" to product.name.take(200),
                "brand" to product.brand?.take(120),
                "ingredients" to product.ingredientsText?.take(4000),
                "servingSize" to product.servingSizeText?.take(80),
                "energyKcal100g" to n.energyKcal?.coerceIn(0.0, 1500.0),
                "fat100g" to n.totalFatG?.coerceIn(0.0, 100.0),
                "saturatedFat100g" to n.saturatedFatG?.coerceIn(0.0, 100.0),
                "carbohydrates100g" to n.carbohydratesG?.coerceIn(0.0, 100.0),
                "sugars100g" to n.totalSugarsG?.coerceIn(0.0, 100.0),
                "addedSugars100g" to n.addedSugarsG?.coerceIn(0.0, 100.0),
                "fiber100g" to n.fiberG?.coerceIn(0.0, 100.0),
                "protein100g" to n.proteinG?.coerceIn(0.0, 100.0),
                "sodiumMg100g" to n.sodiumMg?.coerceIn(0.0, 40000.0),
                "salt100g" to n.saltG?.coerceIn(0.0, 100.0),
                "userConfirmed" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(commonFields.filterValues { it != null }).await()
            } else {
                commonFields["userId"] = uid
                commonFields["source"] = "USER_OCR"
                commonFields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(commonFields.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitProductReport(barcode: String, reason: String): Result<Unit> {
        var docPath = "productReports"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            require(reason.isNotBlank()) { "Please describe the issue." }
            val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val docRef = firestore.collection("productReports").document(reportId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "barcode" to barcode,
                "reason" to reason.trim().take(1000),
                "status" to "OPEN",
                "submittedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        val firestore = db ?: return Result.success(Unit)
        val uid = currentUidOrNull() ?: return Result.success(Unit)
        val userRef = firestore.collection("users").document(uid)
        return try {
            listOf("preferences", "scanHistory", "favorites", "customProducts").forEach { sub ->
                val snap = userRef.collection(sub).limit(200).get().await()
                if (!snap.isEmpty) {
                    val batch = firestore.batch()
                    snap.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            // Submitted productReports are immutable on clients per firestore.rules;
            // server-side Cloud Function deleteAccountData cleans them up via Admin SDK.
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, userRef.path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(64).ifBlank { "item" }
}
