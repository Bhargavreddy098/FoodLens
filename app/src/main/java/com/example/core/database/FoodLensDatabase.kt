package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedProductEntity::class,
        LocalHistoryEntity::class,
        LocalFavoriteEntity::class,
        AiExplanationCacheEntity::class,
        MealLogEntity::class,
        SavedMealMemoryEntity::class,
        WaterLogEntity::class,
        ExerciseLogEntity::class,
        WeightLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FoodLensDatabase : RoomDatabase() {
    abstract fun dao(): FoodLensDao
    abstract fun nutritionDao(): NutritionDao

    companion object {
        @Volatile
        private var INSTANCE: FoodLensDatabase? = null

        fun getInstance(context: Context): FoodLensDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FoodLensDatabase::class.java,
                    "foodlens_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
