package com.example.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDao {

    // Meals
    @Query("SELECT * FROM meal_logs WHERE dateKey = :dateKey ORDER BY loggedAtEpochMs ASC")
    fun observeMealsForDate(dateKey: String): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE dateKey >= :startDateKey AND dateKey <= :endDateKey ORDER BY loggedAtEpochMs DESC")
    fun observeMealsInRange(startDateKey: String, endDateKey: String): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs ORDER BY loggedAtEpochMs DESC LIMIT :limit")
    fun observeRecentMeals(limit: Int = 60): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeal(entity: MealLogEntity)

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteMeal(id: String)

    // Saved meal memory / recipes
    @Query("SELECT * FROM saved_meal_memories ORDER BY lastUsedEpochMs DESC")
    fun observeSavedMemories(): Flow<List<SavedMealMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemory(entity: SavedMealMemoryEntity)

    @Query("DELETE FROM saved_meal_memories WHERE id = :id")
    suspend fun deleteMemory(id: String)

    // Water
    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey ORDER BY loggedAtEpochMs DESC")
    fun observeWaterForDate(dateKey: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs WHERE dateKey >= :startDateKey AND dateKey <= :endDateKey ORDER BY dateKey ASC")
    fun observeWaterInRange(startDateKey: String, endDateKey: String): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWater(entity: WaterLogEntity)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWater(id: String)

    // Exercise
    @Query("SELECT * FROM exercise_logs WHERE dateKey = :dateKey ORDER BY loggedAtEpochMs DESC")
    fun observeExerciseForDate(dateKey: String): Flow<List<ExerciseLogEntity>>

    @Query("SELECT * FROM exercise_logs WHERE dateKey >= :startDateKey AND dateKey <= :endDateKey ORDER BY loggedAtEpochMs DESC")
    fun observeExerciseInRange(startDateKey: String, endDateKey: String): Flow<List<ExerciseLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExercise(entity: ExerciseLogEntity)

    @Query("DELETE FROM exercise_logs WHERE id = :id")
    suspend fun deleteExercise(id: String)

    // Weight
    @Query("SELECT * FROM weight_logs ORDER BY loggedAtEpochMs DESC")
    fun observeAllWeights(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeight(entity: WeightLogEntity)

    @Query("DELETE FROM weight_logs WHERE id = :id")
    suspend fun deleteWeight(id: String)

    @Query("DELETE FROM meal_logs")
    suspend fun clearAllMeals()

    @Query("DELETE FROM saved_meal_memories")
    suspend fun clearAllMemories()

    @Query("DELETE FROM water_logs")
    suspend fun clearAllWater()

    @Query("DELETE FROM exercise_logs")
    suspend fun clearAllExercise()

    @Query("DELETE FROM weight_logs")
    suspend fun clearAllWeights()
}
