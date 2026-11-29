package com.monic.app.core.datasource.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.monic.app.core.datasource.local.datastore.model.SettingsPreferences
import com.monic.app.core.domain.model.AppLanguage
import com.monic.app.di.SettingsDataStore
import com.monic.app.feature.settings.domain.model.AppThemeMode
import com.monic.app.ui.theme.md_theme_light_primary
import com.monic.app.ui.theme.toHex
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsPreferencesDataSource @Inject constructor(
    @param:SettingsDataStore private val dataStore: DataStore<Preferences>,
) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_color")
        val COLOR = stringPreferencesKey("accent_color")
        val LANGUAGE = stringPreferencesKey("language")
        val CURRENCY = stringPreferencesKey("currency")
        val NOTIFICATION_MASTER_ENABLED = booleanPreferencesKey("notification_master_enabled")
    }

    val settingsPreferences: Flow<SettingsPreferences> = dataStore.data.map {
        SettingsPreferences(
            themeMode = it[Keys.THEME] ?: AppThemeMode.LIGHT.raw,
            // Kosong kalau belum pernah memilih warna; presentation yang menentukan
            // warna bawaannya (PrimaryBlue) — lihat `String.toComposeColor()`.
            color = it[Keys.COLOR] ?: md_theme_light_primary.toHex(),
            // Default bahasa aplikasi adalah Inggris.
            languageCode = it[Keys.LANGUAGE] ?: defaultLanguageCode(),
            currency = it[Keys.CURRENCY] ?: defaultCurrencyCode(),
            notificationMasterEnabled = it[Keys.NOTIFICATION_MASTER_ENABLED] ?: false,
        )
    }

    suspend fun setThemeMode(mode: String) = dataStore.edit { it[Keys.THEME] = mode }

    suspend fun setColor(color: String) = dataStore.edit { it[Keys.COLOR] = color }

    suspend fun setLanguage(language: String) = dataStore.edit { it[Keys.LANGUAGE] = language }

    suspend fun setCurrency(currency: String) = dataStore.edit { it[Keys.CURRENCY] = currency }

    suspend fun setNotificationMasterEnabled(enabled: Boolean) =
        dataStore.edit { it[Keys.NOTIFICATION_MASTER_ENABLED] = enabled }

    /**
     * Default bahasa aplikasi adalah Inggris, dengan bahasa lain (seperti Indonesia) sebagai opsi.
     */
    private fun defaultLanguageCode(): String = AppLanguage.ENGLISH.code

    /**
     * Default mata uang mengikuti locale perangkat (HP), namun tetap dapat diubah kemudian.
     */
    private fun defaultCurrencyCode(): String =
        com.monic.app.core.domain.model.AppCurrency.defaultCurrency().code

}