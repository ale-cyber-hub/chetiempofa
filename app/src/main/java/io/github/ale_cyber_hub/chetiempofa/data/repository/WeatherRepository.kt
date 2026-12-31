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

import io.github.ale_cyber_hub.chetiempofa.data.local.CachedForecast
import io.github.ale_cyber_hub.chetiempofa.data.local.ForecastCache
import io.github.ale_cyber_hub.chetiempofa.data.local.SettingsStore
import io.github.ale_cyber_hub.chetiempofa.data.remote.OpenMeteoClient
import io.github.ale_cyber_hub.chetiempofa.data.remote.OpenMeteoException
import io.github.ale_cyber_hub.chetiempofa.domain.model.Forecast
import io.github.ale_cyber_hub.chetiempofa.domain.model.Place
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * Meteo dalla rete, con la cache per quando la rete non c'è.
 *
 * [clock] deve avere il fuso Europe/Rome, lo stesso degli orari dell'API.
 */
class WeatherRepository(
    private val client: OpenMeteoClient,
    private val cache: ForecastCache,
    private val settings: SettingsStore,
    private val clock: Clock,
) {
    /** Scarica il meteo e lo mette in cache. Lancia [OpenMeteoException]. */
    suspend fun refresh(place: Place): Forecast {
        val baseUrl = settings.settings.first().forecastUrl
        val dto = client.forecast(baseUrl, place.latitude, place.longitude)
        val entry = CachedForecast(place, clock.millis(), dto)
        val forecast = try {
            entry.toForecast()
        } catch (e: DateTimeException) {
            throw OpenMeteoException.BadResponse(e)
        }
        cache.write(entry)
        return forecast
    }

    /** L'ultimo meteo scaricato per [place], senza usare la rete. */
    suspend fun cached(place: Place): Forecast? = cache.read(place.id)?.toForecastOrNull()

    /** Il meteo dell'ultima località consultata. */
    suspend fun latest(): Forecast? = cache.latest()?.toForecastOrNull()

    private fun CachedForecast.toForecastOrNull(): Forecast? = try {
        toForecast()
    } catch (_: DateTimeException) {
        null
    }

    /** Salta le ore e i giorni già passati, che nella cache possono esserci. */
    private fun CachedForecast.toForecast(): Forecast {
        val thisHour = LocalDateTime.now(clock).truncatedTo(ChronoUnit.HOURS)
        val current = forecast.current
        val hourly = forecast.hourly
        val daily = forecast.daily
        return Forecast(
            place = place,
            fetchedAt = Instant.ofEpochMilli(fetchedAt),
            current = Forecast.Current(
                temperature = current.temperature,
                apparentTemperature = current.apparentTemperature,
                relativeHumidity = current.relativeHumidity,
                windSpeed = current.windSpeed,
                weatherCode = current.weatherCode,
                isDay = current.isDay != 0,
            ),
            hourly = hourly.time.mapIndexedNotNull { i, time ->
                Forecast.Hour(
                    time = LocalDateTime.parse(time),
                    temperature = hourly.temperature.getOrNull(i) ?: return@mapIndexedNotNull null,
                    precipitationProbability = hourly.precipitationProbability.getOrNull(i),
                    weatherCode = hourly.weatherCode.getOrNull(i),
                    isDay = hourly.isDay.getOrNull(i) != 0,
                )
            }.filter { it.time >= thisHour },
            daily = daily.time.mapIndexedNotNull { i, date ->
                Forecast.Day(
                    date = LocalDate.parse(date),
                    temperatureMin = daily.temperatureMin.getOrNull(i) ?: return@mapIndexedNotNull null,
                    temperatureMax = daily.temperatureMax.getOrNull(i) ?: return@mapIndexedNotNull null,
                    precipitationSum = daily.precipitationSum.getOrNull(i),
                    precipitationProbability = daily.precipitationProbabilityMax.getOrNull(i),
                    weatherCode = daily.weatherCode.getOrNull(i),
                    sunrise = daily.sunrise.getOrNull(i)?.let(LocalDateTime::parse),
                    sunset = daily.sunset.getOrNull(i)?.let(LocalDateTime::parse),
                )
            }.filter { it.date >= thisHour.toLocalDate() },
        )
    }
}
