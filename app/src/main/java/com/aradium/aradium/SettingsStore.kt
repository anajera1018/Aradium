// File Package name
package com.aradium.aradium

// Import basic tools
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Settings file on the phone (named "settings")
val Context.dataStore by preferencesDataStore(name = "settings")

// All app settings, with defaults
data class Settings(
    // User name (empty if not set)
    val userName: String = "",
    // Dark mode (on by default)
    val darkMode: Boolean = true,
    // Song sort order (newest first by default)
    val sortOrder: String = "date",
    // App language (English by default)
    val language: String = "en"
)

// Saves and loads app settings
class SettingsStore(private val context: Context) {

    // Names each setting is saved under
    private val nameKey = stringPreferencesKey("user_name")
    private val darkKey = booleanPreferencesKey("dark_mode")
    private val sortKey = stringPreferencesKey("sort_order")
    private val languageKey = stringPreferencesKey("language")

    // Current settings (updates live, default if never saved)
    val settings: Flow<Settings> = context.dataStore.data.map { prefs ->
        Settings(
            userName = prefs[nameKey] ?: "",
            darkMode = prefs[darkKey] ?: true,
            sortOrder = prefs[sortKey] ?: "date",
            language = prefs[languageKey] ?: "en"
        )
    }

    // Saves user name
    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[nameKey] = name }
    }

    // Saves dark mode on or off
    suspend fun setDarkMode(dark: Boolean) {
        context.dataStore.edit { it[darkKey] = dark }
    }

    // Saves song sort order
    suspend fun setSortOrder(order: String) {
        context.dataStore.edit { it[sortKey] = order }
    }

    // Saves app language (e.g. "en")
    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[languageKey] = code }
    }
}