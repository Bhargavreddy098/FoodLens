package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ActivityLevel
import com.example.domain.model.AppLanguage
import com.example.domain.model.NutritionGoalType
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.model.UserNutritionTargets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.foodLensDataStore: DataStore<Preferences> by preferencesDataStore(name = "foodlens_prefs")

data class LocalAppSettings(
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val country: String = "IN",
    val dietaryPreferences: UserDietaryPreferences = UserDietaryPreferences(),
    val privacyAcceptedForPreferences: Boolean = false,
    val nutritionTargets: UserNutritionTargets = UserNutritionTargets(),
    val isPremiumActive: Boolean = false,
    val monthlyAiScansUsed: Int = 0
)

class AppPreferencesDataStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language_code")
        val COUNTRY = stringPreferencesKey("country_code")
        val DIETARY_PREFS = stringSetPreferencesKey("dietary_prefs")
        val ALLERGENS = stringSetPreferencesKey("allergens")
        val NUTRITION_GOALS = stringSetPreferencesKey("nutrition_goals")
        val PRIVACY_ACCEPTED = booleanPreferencesKey("privacy_accepted_prefs")

        val CALORIE_TARGET = intPreferencesKey("calorie_target")
        val PROTEIN_TARGET = intPreferencesKey("protein_target_g")
        val CARBS_TARGET = intPreferencesKey("carbs_target_g")
        val FAT_TARGET = intPreferencesKey("fat_target_g")
        val FIBER_TARGET = intPreferencesKey("fiber_target_g")
        val WATER_TARGET = intPreferencesKey("water_target_ml")
        val WEIGHT_KG = doublePreferencesKey("weight_kg")
        val TARGET_WEIGHT_KG = doublePreferencesKey("target_weight_kg")
        val HEIGHT_CM = intPreferencesKey("height_cm")
        val AGE_YEARS = intPreferencesKey("age_years")
        val SEX_CALC = stringPreferencesKey("sex_calc")
        val ACTIVITY_LEVEL = stringPreferencesKey("activity_level")
        val GOAL_TYPE = stringPreferencesKey("goal_type")
        val USE_METRIC = booleanPreferencesKey("use_metric")
        val IS_MANUAL_TARGET = booleanPreferencesKey("is_manual_target")
        val MONTHLY_AI_SCANS = intPreferencesKey("monthly_ai_scans")
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
    }

    val settingsFlow: Flow<LocalAppSettings> = context.foodLensDataStore.data.map { prefs ->
        LocalAppSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE]),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            country = prefs[Keys.COUNTRY] ?: "IN",
            dietaryPreferences = UserDietaryPreferences(
                dietaryPreferences = prefs[Keys.DIETARY_PREFS] ?: emptySet(),
                allergens = prefs[Keys.ALLERGENS] ?: emptySet(),
                nutritionGoals = prefs[Keys.NUTRITION_GOALS] ?: emptySet()
            ),
            privacyAcceptedForPreferences = prefs[Keys.PRIVACY_ACCEPTED] ?: false,
            nutritionTargets = UserNutritionTargets(
                calorieTarget = prefs[Keys.CALORIE_TARGET] ?: 2000,
                proteinTargetG = prefs[Keys.PROTEIN_TARGET] ?: 120,
                carbsTargetG = prefs[Keys.CARBS_TARGET] ?: 220,
                fatTargetG = prefs[Keys.FAT_TARGET] ?: 65,
                fiberTargetG = prefs[Keys.FIBER_TARGET] ?: 30,
                waterTargetMl = prefs[Keys.WATER_TARGET] ?: 2500,
                weightKg = prefs[Keys.WEIGHT_KG] ?: 70.0,
                targetWeightKg = prefs[Keys.TARGET_WEIGHT_KG] ?: 68.0,
                heightCm = prefs[Keys.HEIGHT_CM] ?: 172,
                ageYears = prefs[Keys.AGE_YEARS] ?: 28,
                sexForCalculation = prefs[Keys.SEX_CALC] ?: "unspecified",
                activityLevel = ActivityLevel.fromId(prefs[Keys.ACTIVITY_LEVEL]),
                goalType = NutritionGoalType.fromId(prefs[Keys.GOAL_TYPE]),
                useMetric = prefs[Keys.USE_METRIC] ?: true,
                isManualOverride = prefs[Keys.IS_MANUAL_TARGET] ?: false
            ),
            isPremiumActive = prefs[Keys.IS_PREMIUM] ?: false,
            monthlyAiScansUsed = prefs[Keys.MONTHLY_AI_SCANS] ?: 0
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.foodLensDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.foodLensDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.foodLensDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setCountry(country: String) {
        context.foodLensDataStore.edit { it[Keys.COUNTRY] = country.trim().take(64) }
    }

    suspend fun updateDietaryPreferences(
        dietary: Set<String>,
        allergens: Set<String>,
        goals: Set<String>
    ) {
        context.foodLensDataStore.edit {
            it[Keys.DIETARY_PREFS] = dietary
            it[Keys.ALLERGENS] = allergens
            it[Keys.NUTRITION_GOALS] = goals
            it[Keys.PRIVACY_ACCEPTED] = true
        }
    }

    suspend fun saveNutritionTargets(targets: UserNutritionTargets) {
        context.foodLensDataStore.edit {
            it[Keys.CALORIE_TARGET] = targets.calorieTarget
            it[Keys.PROTEIN_TARGET] = targets.proteinTargetG
            it[Keys.CARBS_TARGET] = targets.carbsTargetG
            it[Keys.FAT_TARGET] = targets.fatTargetG
            it[Keys.FIBER_TARGET] = targets.fiberTargetG
            it[Keys.WATER_TARGET] = targets.waterTargetMl
            it[Keys.WEIGHT_KG] = targets.weightKg
            it[Keys.TARGET_WEIGHT_KG] = targets.targetWeightKg
            it[Keys.HEIGHT_CM] = targets.heightCm
            it[Keys.AGE_YEARS] = targets.ageYears
            it[Keys.SEX_CALC] = targets.sexForCalculation
            it[Keys.ACTIVITY_LEVEL] = targets.activityLevel.id
            it[Keys.GOAL_TYPE] = targets.goalType.id
            it[Keys.USE_METRIC] = targets.useMetric
            it[Keys.IS_MANUAL_TARGET] = targets.isManualOverride
        }
    }

    suspend fun incrementMonthlyAiScans() {
        context.foodLensDataStore.edit {
            it[Keys.MONTHLY_AI_SCANS] = (it[Keys.MONTHLY_AI_SCANS] ?: 0) + 1
        }
    }

    suspend fun clearAll() {
        context.foodLensDataStore.edit { it.clear() }
    }
}
