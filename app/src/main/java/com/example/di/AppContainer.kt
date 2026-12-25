package com.example.di

import android.content.Context
import com.example.BuildConfig
import com.example.R
import com.example.core.database.FoodLensDatabase
import com.example.data.local.AppPreferencesDataStore
import com.example.data.remote.AdaptiveMealAiService
import com.example.data.remote.FirestoreUserRepository
import com.example.data.remote.GeminiExplanationService
import com.example.data.remote.OpenFoodFactsApi
import com.example.data.repository.NutritionRepository
import com.example.data.repository.ProductRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Lightweight constructor-injection container keeping ViewModels testable and
 * cleanly aligned with multi-account scoping in Compose.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: FoodLensDatabase by lazy {
        FoodLensDatabase.getInstance(appContext)
    }

    val preferencesDataStore: AppPreferencesDataStore by lazy {
        AppPreferencesDataStore(appContext)
    }

    val openFoodFactsApi: OpenFoodFactsApi by lazy {
        OpenFoodFactsApi.create(isDebug = BuildConfig.DEBUG)
    }

    val firestore: FirebaseFirestore? by lazy {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            null
        } else {
            runCatching {
                FirebaseFirestore.getInstance(
                    appContext.getString(R.string.firestore_database_id)
                )
            }.getOrNull()
        }
    }

    val firestoreUserRepository: FirestoreUserRepository by lazy {
        FirestoreUserRepository(firestore)
    }

    val productRepository: ProductRepository by lazy {
        ProductRepository(
            api = openFoodFactsApi,
            dao = database.dao(),
            firestoreRepo = firestoreUserRepository
        )
    }

    val nutritionRepository: NutritionRepository by lazy {
        NutritionRepository(database.nutritionDao())
    }

    val geminiExplanationService: GeminiExplanationService by lazy {
        GeminiExplanationService(dao = database.dao())
    }

    val adaptiveMealAiService: AdaptiveMealAiService by lazy {
        AdaptiveMealAiService()
    }
}
