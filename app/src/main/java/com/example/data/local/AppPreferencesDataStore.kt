package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserDietaryPreferences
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
    val homeStyle: String = HOME_STYLE_EDITORIAL
) {
    companion object {
        const val HOME_STYLE_EDITORIAL = "editorial"
        const val HOME_STYLE_DAILY_HUB = "daily_hub"
    }
}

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
        val HOME_STYLE = stringPreferencesKey("home_style")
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
            homeStyle = prefs[Keys.HOME_STYLE]?.takeIf {
                it == LocalAppSettings.HOME_STYLE_EDITORIAL || it == LocalAppSettings.HOME_STYLE_DAILY_HUB
            } ?: LocalAppSettings.HOME_STYLE_EDITORIAL
        )
    }

    suspend fun setHomeStyle(style: String) {
        val safe = if (style == LocalAppSettings.HOME_STYLE_DAILY_HUB) {
            LocalAppSettings.HOME_STYLE_DAILY_HUB
        } else {
            LocalAppSettings.HOME_STYLE_EDITORIAL
        }
        context.foodLensDataStore.edit { it[Keys.HOME_STYLE] = safe }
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

    suspend fun clearAll() {
        context.foodLensDataStore.edit { it.clear() }
    }
}
