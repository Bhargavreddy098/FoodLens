package com.example.core.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "meal_logs",
    indices = [Index("dateKey"), Index("loggedAtEpochMs")]
)
data class MealLogEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val slot: String,
    val name: String,
    val sourceType: String,
    val sourceRef: String?,
    val localImageUri: String?,
    val calories: Double,
    val proteinG: Double?,
    val carbsG: Double?,
    val fatG: Double?,
    val fiberG: Double?,
    val sugarG: Double?,
    val sodiumMg: Double?,
    val minCaloriesEstimate: Double?,
    val maxCaloriesEstimate: Double?,
    val uncertaintyNote: String?,
    val ingredientsJson: String,
    val isSynced: Boolean,
    val loggedAtEpochMs: Long
)

@Entity(
    tableName = "saved_meal_memories",
    indices = [Index("lastUsedEpochMs")]
)
data class SavedMealMemoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val cuisine: String?,
    val cookingMethod: String?,
    val servingSizeLabel: String,
    val ingredientsJson: String,
    val totalCalories: Double,
    val totalProteinG: Double?,
    val totalCarbsG: Double?,
    val totalFatG: Double?,
    val localImageUri: String?,
    val useCount: Int,
    val lastUsedEpochMs: Long
)

@Entity(
    tableName = "water_logs",
    indices = [Index("dateKey")]
)
data class WaterLogEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val amountMl: Int,
    val loggedAtEpochMs: Long
)

@Entity(
    tableName = "exercise_logs",
    indices = [Index("dateKey")]
)
data class ExerciseLogEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val activityName: String,
    val activityType: String,
    val intensityLevel: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val isManualOverride: Boolean,
    val loggedAtEpochMs: Long
)

@Entity(
    tableName = "weight_logs",
    indices = [Index("dateKey"), Index("loggedAtEpochMs")]
)
data class WeightLogEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val weightKg: Double,
    val note: String?,
    val loggedAtEpochMs: Long
)
