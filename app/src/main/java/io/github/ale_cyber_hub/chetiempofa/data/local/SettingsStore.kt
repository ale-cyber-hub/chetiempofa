/*
 * Che tiempo fa — previsioni meteo pe' 'a Campania
 * Copyright (C) 2026 ale-cyber-hub
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.ale_cyber_hub.chetiempofa.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.IOException

val Context.settingsDataStore by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Settings(
    val forecastUrl: String = DEFAULT_FORECAST_URL,
    val geocodingUrl: String = DEFAULT_GEOCODING_URL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    companion object {
        const val DEFAULT_FORECAST_URL = "https://api.open-meteo.com"
        const val DEFAULT_GEOCODING_URL = "https://geocoding-api.open-meteo.com"
    }
}

class SettingsStore(private val dataStore: DataStore<Preferences>) {

    val settings: Flow<Settings> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            Settings(
                forecastUrl = prefs[FORECAST_URL] ?: Settings.DEFAULT_FORECAST_URL,
                geocodingUrl = prefs[GEOCODING_URL] ?: Settings.DEFAULT_GEOCODING_URL,
                themeMode = ThemeMode.entries.find { it.name == prefs[THEME_MODE] }
                    ?: ThemeMode.SYSTEM,
            )
        }
        .distinctUntilChanged()

    /** Restituisce false, senza salvare, se [url] non è valido. Vuoto = torna al default. */
    suspend fun setForecastUrl(url: String): Boolean =
        setUrl(FORECAST_URL, url, Settings.DEFAULT_FORECAST_URL)

    /** Come [setForecastUrl], per la ricerca dei comuni. */
    suspend fun setGeocodingUrl(url: String): Boolean =
        setUrl(GEOCODING_URL, url, Settings.DEFAULT_GEOCODING_URL)

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    private suspend fun setUrl(key: Preferences.Key<String>, url: String, default: String): Boolean {
        val normalized = if (url.isBlank()) default else normalizeBaseUrl(url) ?: return false
        dataStore.edit { prefs ->
            // Il default non si salva, così un'eventuale modifica futura vale per tutti.
            if (normalized == default) prefs.remove(key) else prefs[key] = normalized
        }
        return true
    }

    private companion object {
        val FORECAST_URL = stringPreferencesKey("forecast_url")
        val GEOCODING_URL = stringPreferencesKey("geocoding_url")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }
}

/** Solo https (Android blocca il traffico in chiaro), senza query né barra finale. */
internal fun normalizeBaseUrl(url: String): String? =
    url.trim().toHttpUrlOrNull()
        ?.takeIf { it.isHttps && it.query == null && it.fragment == null }
        ?.toString()
        ?.trimEnd('/')
