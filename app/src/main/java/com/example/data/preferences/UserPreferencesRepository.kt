package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.math.AngleMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calcProDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calcpro_user_prefs"
)

enum class AppThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    MARATHI("mr")
}

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val angleMode: AngleMode = AngleMode.DEG
)

interface PreferencesRepository {
    val preferencesFlow: Flow<UserPreferences>
    suspend fun setThemeMode(mode: AppThemeMode)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setAngleMode(mode: AngleMode)
}

class UserPreferencesRepository(private val context: Context) : PreferencesRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("app_language")
        val ANGLE_MODE = stringPreferencesKey("angle_mode")
    }

    override val preferencesFlow: Flow<UserPreferences> = context.calcProDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { raw ->
            AppThemeMode.entries.find { it.name == raw }
        } ?: AppThemeMode.SYSTEM

        val lang = prefs[Keys.LANGUAGE]?.let { raw ->
            AppLanguage.entries.find { it.code == raw || it.name == raw }
        } ?: AppLanguage.ENGLISH

        val angle = prefs[Keys.ANGLE_MODE]?.let { raw ->
            AngleMode.entries.find { it.name == raw }
        } ?: AngleMode.DEG

        UserPreferences(
            themeMode = theme,
            language = lang,
            angleMode = angle
        )
    }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        context.calcProDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        context.calcProDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    override suspend fun setAngleMode(mode: AngleMode) {
        context.calcProDataStore.edit { it[Keys.ANGLE_MODE] = mode.name }
    }
}
