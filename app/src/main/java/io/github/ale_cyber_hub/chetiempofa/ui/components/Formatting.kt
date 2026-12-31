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
package io.github.ale_cyber_hub.chetiempofa.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.ale_cyber_hub.chetiempofa.R
import io.github.ale_cyber_hub.chetiempofa.domain.model.Place
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val Rome: ZoneId = ZoneId.of("Europe/Rome")
internal val HourFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DateAndHourFormat = DateTimeFormatter.ofPattern("dd/MM, HH:mm")

@Composable
internal fun temperature(degrees: Double): String =
    stringResource(R.string.unit_temperature, degrees.roundToInt())

/** Solo l'ora se è di oggi, altrimenti anche la data. */
internal fun formatInstant(instant: Instant): String {
    val time = instant.atZone(Rome)
    val isToday = time.toLocalDate() == LocalDate.now(Rome)
    return time.format(if (isToday) HourFormat else DateAndHourFormat)
}

@Composable
internal fun dayName(date: LocalDate): String {
    val today = LocalDate.now(Rome)
    return stringResource(
        when (date) {
            today -> R.string.today
            today.plusDays(1) -> R.string.tomorrow
            else -> date.dayOfWeek.text
        },
    )
}

@Composable
internal fun placeName(place: Place): String =
    if (place.isGps) stringResource(R.string.location_here) else place.name

/** "Gragnano, Napoli" per le frazioni, solo la provincia per i comuni. */
internal fun placeDetails(place: Place): String? =
    listOfNotNull(place.municipality, place.province)
        .filter { it != place.name }
        .distinct()
        .joinToString()
        .ifEmpty { null }

@get:StringRes
private val DayOfWeek.text: Int
    get() = when (this) {
        DayOfWeek.MONDAY -> R.string.monday
        DayOfWeek.TUESDAY -> R.string.tuesday
        DayOfWeek.WEDNESDAY -> R.string.wednesday
        DayOfWeek.THURSDAY -> R.string.thursday
        DayOfWeek.FRIDAY -> R.string.friday
        DayOfWeek.SATURDAY -> R.string.saturday
        DayOfWeek.SUNDAY -> R.string.sunday
    }
