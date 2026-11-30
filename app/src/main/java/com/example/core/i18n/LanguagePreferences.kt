package com.example.core.i18n

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.agroDataStore: DataStore<Preferences> by preferencesDataStore(name = "agro_chitties_prefs")

enum class DataSourceMode {
    DEMO_SAMPLE,
    LIVE_GATEWAY
}

class LanguagePreferences(context: Context) {
    private val dataStore = context.applicationContext.agroDataStore

    val languageSelectedFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE_SELECTED] ?: false
    }

    val selectedLanguageFlow: Flow<AppLanguage> = dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[KEY_LANGUAGE_CODE])
    }

    val dataSourceModeFlow: Flow<DataSourceMode> = dataStore.data.map { prefs ->
        val raw = prefs[KEY_DATA_SOURCE_MODE]
        DataSourceMode.entries.firstOrNull { it.name == raw } ?: DataSourceMode.DEMO_SAMPLE
    }

    suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE_CODE] = language.code
            prefs[KEY_LANGUAGE_SELECTED] = true
        }
    }

    suspend fun setDataSourceMode(mode: DataSourceMode) {
        dataStore.edit { prefs ->
            prefs[KEY_DATA_SOURCE_MODE] = mode.name
        }
    }

    private companion object {
        val KEY_LANGUAGE_SELECTED = booleanPreferencesKey("language_selected")
        val KEY_LANGUAGE_CODE = stringPreferencesKey("language_code")
        val KEY_DATA_SOURCE_MODE = stringPreferencesKey("data_source_mode")
    }
}
