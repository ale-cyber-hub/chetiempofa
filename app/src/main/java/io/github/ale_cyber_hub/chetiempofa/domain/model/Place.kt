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
package io.github.ale_cyber_hub.chetiempofa.domain.model

import kotlinx.serialization.Serializable

/** Una località di cui mostrare il meteo. Si salva in locale: vedi FavoritesStore e ForecastCache. */
@Serializable
data class Place(
    /** Id GeoNames, oppure [GPS_ID] per la posizione attuale. */
    val id: Long,
    /** Vuoto per la posizione GPS: il testo lo mette la UI. */
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val municipality: String? = null,
    val province: String? = null,
) {
    val isGps: Boolean get() = id == GPS_ID

    companion object {
        const val GPS_ID = -1L

        fun gps(latitude: Double, longitude: Double) = Place(GPS_ID, "", latitude, longitude)
    }
}
