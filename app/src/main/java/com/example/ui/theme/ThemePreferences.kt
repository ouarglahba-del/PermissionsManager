package com.example.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "aman_theme_prefs")

enum class AppColorPalette(val arabicName: String, val previewColorHex: Long) {
    EMERALD("أخضر الحماية", 0xFF0D6E5C),
    OCEAN("أزرق الثقة", 0xFF155EEF),
    INDIGO("بنفسجي عصري", 0xFF5B21B6),
    SLATE("رمادي رسمي", 0xFF334155)
}

enum class AppThemeMode(val arabicName: String) {
    SYSTEM("تلقائي"),
    LIGHT("نهاري"),
    DARK("ليلي")
}

data class ThemePreferences(
    val palette: AppColorPalette = AppColorPalette.EMERALD,
    val mode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ARABIC,
    val hasSelectedInitialTheme: Boolean = false,
    val hasSeenQuickTour: Boolean = false,
    val isLoaded: Boolean = false
)

class ThemePreferencesRepository(private val context: Context) {

    private val paletteKey = stringPreferencesKey("color_palette")
    private val modeKey = stringPreferencesKey("theme_mode")
    private val languageKey = stringPreferencesKey("app_language")
    private val initialSelectionKey = booleanPreferencesKey("has_selected_initial_theme")
    private val quickTourKey = booleanPreferencesKey("has_seen_quick_tour")

    val preferencesFlow: Flow<ThemePreferences> = context.themeDataStore.data.map { prefs ->
        val palette = prefs[paletteKey]?.let { name ->
            AppColorPalette.entries.firstOrNull { it.name == name }
        } ?: AppColorPalette.EMERALD
        val mode = prefs[modeKey]?.let { name ->
            AppThemeMode.entries.firstOrNull { it.name == name }
        } ?: AppThemeMode.SYSTEM
        val language = prefs[languageKey]?.let { name ->
            AppLanguage.entries.firstOrNull { it.name == name || it.code == name }
        } ?: AppLanguage.ARABIC
        val hasSelected = prefs[initialSelectionKey] ?: false
        val hasSeenTour = prefs[quickTourKey] ?: false
        ThemePreferences(
            palette = palette,
            mode = mode,
            language = language,
            hasSelectedInitialTheme = hasSelected,
            hasSeenQuickTour = hasSeenTour,
            isLoaded = true
        )
    }

    suspend fun setPalette(palette: AppColorPalette) {
        context.themeDataStore.edit { prefs ->
            prefs[paletteKey] = palette.name
        }
    }

    suspend fun setMode(mode: AppThemeMode) {
        context.themeDataStore.edit { prefs ->
            prefs[modeKey] = mode.name
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.themeDataStore.edit { prefs ->
            prefs[languageKey] = language.name
        }
    }

    suspend fun markInitialThemeCompleted() {
        context.themeDataStore.edit { prefs ->
            prefs[initialSelectionKey] = true
        }
    }

    suspend fun markQuickTourCompleted() {
        context.themeDataStore.edit { prefs ->
            prefs[quickTourKey] = true
        }
    }
}
