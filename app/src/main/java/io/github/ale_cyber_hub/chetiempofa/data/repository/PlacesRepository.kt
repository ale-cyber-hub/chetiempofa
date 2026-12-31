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
package io.github.ale_cyber_hub.chetiempofa.data.repository

import io.github.ale_cyber_hub.chetiempofa.data.local.FavoritesStore
import io.github.ale_cyber_hub.chetiempofa.data.local.SettingsStore
import io.github.ale_cyber_hub.chetiempofa.data.remote.OpenMeteoClient
import io.github.ale_cyber_hub.chetiempofa.data.remote.OpenMeteoException
import io.github.ale_cyber_hub.chetiempofa.data.remote.dto.GeocodingResultDto
import io.github.ale_cyber_hub.chetiempofa.domain.model.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Ricerca dei comuni campani e preferiti. */
class PlacesRepository(
    private val client: OpenMeteoClient,
    private val favoritesStore: FavoritesStore,
    private val settings: SettingsStore,
) {
    val favorites: Flow<List<Place>> = favoritesStore.favorites

    suspend fun addFavorite(place: Place) = favoritesStore.add(place)

    suspend fun removeFavorite(place: Place) = favoritesStore.remove(place.id)

    /** Centri abitati della Campania, prima i comuni e poi le frazioni. Lancia [OpenMeteoException]. */
    suspend fun search(name: String): List<Place> {
        val query = name.trim()
        if (query.length < MIN_QUERY_LENGTH) return emptyList()
        return client.search(settings.settings.first().geocodingUrl, query)
            .filter { it.countryCode == "IT" && it.admin1 == "Campania" && it.isInhabited }
            .sortedByDescending { it.isMunicipality }
            .map { it.toPlace() }
    }

    // Codici GeoNames: PPLH e PPLQ sono centri storici o abbandonati, PPLA…
    // i capoluoghi di regione, provincia e comune.
    private val GeocodingResultDto.isInhabited: Boolean
        get() = featureCode.orEmpty().let { it.startsWith("PPL") && it != "PPLH" && it != "PPLQ" }

    private val GeocodingResultDto.isMunicipality: Boolean
        get() = featureCode.orEmpty().startsWith("PPLA")

    private fun GeocodingResultDto.toPlace() = Place(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        municipality = admin3?.removePrefix("Comune di "),
        province = admin2?.removePrefix("Provincia di "),
    )

    companion object {
        /** Con meno lettere l'API cerca solo corrispondenze esatte. */
        const val MIN_QUERY_LENGTH = 3
    }
}
