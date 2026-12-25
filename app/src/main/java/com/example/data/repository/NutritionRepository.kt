package com.example.data.repository

import com.example.core.database.NutritionDao
import com.example.data.mapper.toDomain
import com.example.data.mapper.toEntity
import com.example.domain.model.ExerciseLogRecord
import com.example.domain.model.MealLogRecord
import com.example.domain.model.SavedMealMemory
import com.example.domain.model.WaterLogRecord
import com.example.domain.model.WeightLogRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NutritionRepository(
    private val dao: NutritionDao
) {
    fun observeMealsForDate(dateKey: String): Flow<List<MealLogRecord>> =
        dao.observeMealsForDate(dateKey).map { list -> list.map { it.toDomain() } }

    fun observeMealsInRange(startDateKey: String, endDateKey: String): Flow<List<MealLogRecord>> =
        dao.observeMealsInRange(startDateKey, endDateKey).map { list -> list.map { it.toDomain() } }

    fun observeRecentMeals(limit: Int = 60): Flow<List<MealLogRecord>> =
        dao.observeRecentMeals(limit).map { list -> list.map { it.toDomain() } }

    suspend fun saveMeal(record: MealLogRecord) = dao.upsertMeal(record.toEntity())
    suspend fun deleteMeal(id: String) = dao.deleteMeal(id)

    fun observeSavedMemories(): Flow<List<SavedMealMemory>> =
        dao.observeSavedMemories().map { list -> list.map { it.toDomain() } }

    suspend fun saveMemory(memory: SavedMealMemory) = dao.upsertMemory(memory.toEntity())
    suspend fun deleteMemory(id: String) = dao.deleteMemory(id)

    fun observeWaterForDate(dateKey: String): Flow<List<WaterLogRecord>> =
        dao.observeWaterForDate(dateKey).map { list -> list.map { it.toDomain() } }

    fun observeWaterInRange(startDateKey: String, endDateKey: String): Flow<List<WaterLogRecord>> =
        dao.observeWaterInRange(startDateKey, endDateKey).map { list -> list.map { it.toDomain() } }

    suspend fun logWater(record: WaterLogRecord) = dao.upsertWater(record.toEntity())
    suspend fun deleteWater(id: String) = dao.deleteWater(id)

    fun observeExerciseForDate(dateKey: String): Flow<List<ExerciseLogRecord>> =
        dao.observeExerciseForDate(dateKey).map { list -> list.map { it.toDomain() } }

    fun observeExerciseInRange(startDateKey: String, endDateKey: String): Flow<List<ExerciseLogRecord>> =
        dao.observeExerciseInRange(startDateKey, endDateKey).map { list -> list.map { it.toDomain() } }

    suspend fun logExercise(record: ExerciseLogRecord) = dao.upsertExercise(record.toEntity())
    suspend fun deleteExercise(id: String) = dao.deleteExercise(id)

    fun observeAllWeights(): Flow<List<WeightLogRecord>> =
        dao.observeAllWeights().map { list -> list.map { it.toDomain() } }

    suspend fun logWeight(record: WeightLogRecord) = dao.upsertWeight(record.toEntity())
    suspend fun deleteWeight(id: String) = dao.deleteWeight(id)

    suspend fun clearAllNutritionData() {
        dao.clearAllMeals()
        dao.clearAllMemories()
        dao.clearAllWater()
        dao.clearAllExercise()
        dao.clearAllWeights()
    }
}
