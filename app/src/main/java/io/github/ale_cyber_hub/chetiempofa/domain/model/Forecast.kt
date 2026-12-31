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

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

/** Meteo di una località. I valori null non sono stati forniti dal modello. */
data class Forecast(
    val place: Place,
    val fetchedAt: Instant,
    val current: Current,
    val hourly: List<Hour>,
    val daily: List<Day>,
) {
    data class Current(
        val temperature: Double,
        val apparentTemperature: Double?,
        val relativeHumidity: Int?,
        val windSpeed: Double?,
        val weatherCode: Int?,
        val isDay: Boolean,
    )

    data class Hour(
        val time: LocalDateTime,
        val temperature: Double,
        val precipitationProbability: Int?,
        val weatherCode: Int?,
        val isDay: Boolean,
    )

    data class Day(
        val date: LocalDate,
        val temperatureMin: Double,
        val temperatureMax: Double,
        val precipitationSum: Double?,
        val precipitationProbability: Int?,
        val weatherCode: Int?,
        val sunrise: LocalDateTime?,
        val sunset: LocalDateTime?,
    )
}
