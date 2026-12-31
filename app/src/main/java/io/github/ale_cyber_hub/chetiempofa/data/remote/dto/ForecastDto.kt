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

/**
 * Risposta di `/v1/forecast`. Gli orari sono ISO 8601 locali (Europe/Rome),
 * senza fuso: "2026-12-31T13:15". Le liste di [HourlyDto] e [DailyDto] sono
 * parallele: l'elemento i-esimo di ognuna si riferisce a `time[i]`.
 *
 * I valori sono nullable perché alcuni modelli non li forniscono tutti: solo la
 * temperatura attuale è obbligatoria.
 */
@Serializable
data class ForecastDto(
    val latitude: Double,
    val longitude: Double,
    val current: CurrentDto,
    val hourly: HourlyDto,
    val daily: DailyDto,
)

@Serializable
data class CurrentDto(
    val time: String,
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("apparent_temperature") val apparentTemperature: Double? = null,
    @SerialName("relative_humidity_2m") val relativeHumidity: Int? = null,
    val precipitation: Double? = null,
    @SerialName("weather_code") val weatherCode: Int? = null,
    @SerialName("wind_speed_10m") val windSpeed: Double? = null,
    @SerialName("wind_direction_10m") val windDirection: Int? = null,
    /** 1 di giorno, 0 di notte. */
    @SerialName("is_day") val isDay: Int? = null,
) {
    companion object {
        /** Variabili da chiedere all'API: da tenere allineate ai campi qui sopra. */
        const val VARIABLES = "temperature_2m,apparent_temperature,relative_humidity_2m," +
            "precipitation,weather_code,wind_speed_10m,wind_direction_10m,is_day"
    }
}

@Serializable
data class HourlyDto(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature: List<Double?>,
    @SerialName("precipitation_probability") val precipitationProbability: List<Int?>,
    @SerialName("weather_code") val weatherCode: List<Int?>,
    @SerialName("is_day") val isDay: List<Int?>,
) {
    companion object {
        const val VARIABLES = "temperature_2m,precipitation_probability,weather_code,is_day"
    }
}

@Serializable
data class DailyDto(
    val time: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int?>,
    @SerialName("temperature_2m_max") val temperatureMax: List<Double?>,
    @SerialName("temperature_2m_min") val temperatureMin: List<Double?>,
    @SerialName("precipitation_sum") val precipitationSum: List<Double?>,
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?>,
    val sunrise: List<String>,
    val sunset: List<String>,
) {
    companion object {
        const val VARIABLES = "weather_code,temperature_2m_max,temperature_2m_min," +
            "precipitation_sum,precipitation_probability_max,sunrise,sunset"
    }
}
