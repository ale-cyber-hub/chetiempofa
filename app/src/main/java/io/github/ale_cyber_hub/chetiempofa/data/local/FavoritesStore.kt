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
import io.github.ale_cyber_hub.chetiempofa.domain.model.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException

val Context.favoritesDataStore by preferencesDataStore(
    name = "favorites",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** Comuni preferiti, nell'ordine in cui sono stati aggiunti. */
class FavoritesStore(private val dataStore: DataStore<Preferences>) {

    private val json = Json { ignoreUnknownKeys = true }

    val favorites: Flow<List<Place>> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map(::decode)
        .distinctUntilChanged()

    /** Non fa niente se il comune c'è già. La posizione GPS non è un preferito. */
    suspend fun add(place: Place) {
        if (place.isGps) return
        update { places -> if (places.any { it.id == place.id }) places else places + place }
    }

    suspend fun remove(placeId: Long) {
        update { places -> places.filterNot { it.id == placeId } }
    }

    private suspend fun update(transform: (List<Place>) -> List<Place>) {
        dataStore.edit { prefs ->
            prefs[FAVORITES] = json.encodeToString(transform(decode(prefs)))
        }
    }

    private fun decode(prefs: Preferences): List<Place> = try {
        prefs[FAVORITES]?.let { json.decodeFromString<List<Place>>(it) }.orEmpty()
    } catch (_: SerializationException) {
        emptyList()
    }

    private companion object {
        val FAVORITES = stringPreferencesKey("favorites")
    }
}
