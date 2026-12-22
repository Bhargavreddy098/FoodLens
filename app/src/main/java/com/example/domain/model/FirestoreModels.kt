package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val preferredLanguage: String = "en",
    val country: String? = null,
    val theme: String = "system",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DietaryPreferencesDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dietaryPreferences: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val nutritionGoals: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScanHistoryDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val barcode: String = "",
    val productName: String = "",
    val brand: String? = null,
    val imageUrl: String? = null,
    val nutritionGrade: String = "UNKNOWN",
    val categories: List<String> = emptyList(),
    val dataSource: String = "open_food_facts",
    @ServerTimestamp val scannedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteProductDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val barcode: String = "",
    val productName: String = "",
    val brand: String? = null,
    val imageUrl: String? = null,
    val nutritionGrade: String = "UNKNOWN",
    @ServerTimestamp val addedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomProductDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val barcode: String = "",
    val productName: String = "",
    val brand: String? = null,
    val ingredients: String? = null,
    val servingSize: String? = null,
    val energyKcal100g: Double? = null,
    val fat100g: Double? = null,
    val saturatedFat100g: Double? = null,
    val carbohydrates100g: Double? = null,
    val sugars100g: Double? = null,
    val addedSugars100g: Double? = null,
    val fiber100g: Double? = null,
    val protein100g: Double? = null,
    val sodiumMg100g: Double? = null,
    val salt100g: Double? = null,
    val source: String = "USER_OCR",
    val userConfirmed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProductReportDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val barcode: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val submittedAt: Timestamp? = null
)
