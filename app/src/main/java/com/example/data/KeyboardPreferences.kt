package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "keyboard_settings")

class KeyboardPreferences(private val context: Context) {
    companion object {
        val TRANSPARENCY = floatPreferencesKey("transparency")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val KEY_OPACITY = floatPreferencesKey("key_opacity")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SUGGESTIONS_ENABLED = booleanPreferencesKey("suggestions_enabled")
        val AUTOCORRECT_ENABLED = booleanPreferencesKey("autocorrect_enabled")
        val AUTO_CAPITALIZE = booleanPreferencesKey("auto_capitalize")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val CURRENT_THEME = intPreferencesKey("current_theme")
        val CURRENT_LANGUAGE = stringPreferencesKey("current_language")
        val KEYBOARD_HEIGHT = intPreferencesKey("keyboard_height")
        val FONT_SIZE = floatPreferencesKey("font_size")
    }

    val transparencyFlow: Flow<Float> = context.dataStore.data.map { prefs -> prefs[TRANSPARENCY] ?: 0.75f }
    val blurIntensityFlow: Flow<Float> = context.dataStore.data.map { prefs -> prefs[BLUR_INTENSITY] ?: 15f }
    val keyOpacityFlow: Flow<Float> = context.dataStore.data.map { prefs -> prefs[KEY_OPACITY] ?: 0.85f }
    val soundEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[SOUND_ENABLED] ?: true }
    val vibrationEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[VIBRATION_ENABLED] ?: true }
    val suggestionsEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[SUGGESTIONS_ENABLED] ?: true }
    val autocorrectEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[AUTOCORRECT_ENABLED] ?: true }
    val autoCapitalizeFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[AUTO_CAPITALIZE] ?: true }
    val doubleSpacePeriodFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[DOUBLE_SPACE_PERIOD] ?: true }
    val currentThemeFlow: Flow<Int> = context.dataStore.data.map { prefs -> prefs[CURRENT_THEME] ?: 0 }
    val currentLanguageFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[CURRENT_LANGUAGE] ?: "en" }
    val keyboardHeightFlow: Flow<Int> = context.dataStore.data.map { prefs -> prefs[KEYBOARD_HEIGHT] ?: 250 }
    val fontSizeFlow: Flow<Float> = context.dataStore.data.map { prefs -> prefs[FONT_SIZE] ?: 18f }

    suspend fun setTransparency(value: Float) { context.dataStore.edit { it[TRANSPARENCY] = value } }
    suspend fun setBlurIntensity(value: Float) { context.dataStore.edit { it[BLUR_INTENSITY] = value } }
    suspend fun setKeyOpacity(value: Float) { context.dataStore.edit { it[KEY_OPACITY] = value } }
    suspend fun setSoundEnabled(value: Boolean) { context.dataStore.edit { it[SOUND_ENABLED] = value } }
    suspend fun setVibrationEnabled(value: Boolean) { context.dataStore.edit { it[VIBRATION_ENABLED] = value } }
    suspend fun setSuggestionsEnabled(value: Boolean) { context.dataStore.edit { it[SUGGESTIONS_ENABLED] = value } }
    suspend fun setAutocorrectEnabled(value: Boolean) { context.dataStore.edit { it[AUTOCORRECT_ENABLED] = value } }
    suspend fun setAutoCapitalize(value: Boolean) { context.dataStore.edit { it[AUTO_CAPITALIZE] = value } }
    suspend fun setDoubleSpacePeriod(value: Boolean) { context.dataStore.edit { it[DOUBLE_SPACE_PERIOD] = value } }
    suspend fun setCurrentTheme(value: Int) { context.dataStore.edit { it[CURRENT_THEME] = value } }
    suspend fun setCurrentLanguage(value: String) { context.dataStore.edit { it[CURRENT_LANGUAGE] = value } }
    suspend fun setKeyboardHeight(value: Int) { context.dataStore.edit { it[KEYBOARD_HEIGHT] = value } }
    suspend fun setFontSize(value: Float) { context.dataStore.edit { it[FONT_SIZE] = value } }
}
