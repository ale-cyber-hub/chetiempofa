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
package io.github.ale_cyber_hub.chetiempofa.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Risposta di `/v1/search`. Se non trova niente, l'API omette `results`. */
@Serializable
data class GeocodingDto(
    val results: List<GeocodingResultDto> = emptyList(),
)

@Serializable
data class GeocodingResultDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("country_code") val countryCode: String? = null,
    /** Codice GeoNames: "PPL…" per i centri abitati, "AIRP" aeroporto, "ISL" isola. */
    @SerialName("feature_code") val featureCode: String? = null,
    /** Regione. */
    val admin1: String? = null,
    /** Provincia. */
    val admin2: String? = null,
    /** Comune: distingue le località omonime. */
    val admin3: String? = null,
)
