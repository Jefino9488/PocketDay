package app.pocketday.presentation.theme

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import top.yukonga.miuix.kmp.theme.ColorSchemeMode

private val Context.themeDataStore by preferencesDataStore(name = "theme_settings")

class ThemePreferences(private val context: Context) {
    
    companion object {
        private val THEME_MODE_KEY = intPreferencesKey("theme_mode")
    }
    
    val themeMode: Flow<ColorSchemeMode> = context.themeDataStore.data.map { preferences ->
        when (preferences[THEME_MODE_KEY] ?: 0) {
            0 -> ColorSchemeMode.System
            1 -> ColorSchemeMode.Light
            2 -> ColorSchemeMode.Dark
            else -> ColorSchemeMode.System
        }
    }
    
    suspend fun setThemeMode(mode: ColorSchemeMode) {
        context.themeDataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = when (mode) {
                ColorSchemeMode.System -> 0
                ColorSchemeMode.Light -> 1
                ColorSchemeMode.Dark -> 2
                else -> 0
            }
        }
    }
}
