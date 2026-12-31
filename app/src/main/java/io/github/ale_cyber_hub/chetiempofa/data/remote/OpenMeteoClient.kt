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
package io.github.ale_cyber_hub.chetiempofa.data.remote

import io.github.ale_cyber_hub.chetiempofa.data.remote.dto.CurrentDto
import io.github.ale_cyber_hub.chetiempofa.data.remote.dto.DailyDto
import io.github.ale_cyber_hub.chetiempofa.data.remote.dto.ForecastDto
import io.github.ale_cyber_hub.chetiempofa.data.remote.dto.GeocodingDto
import io.github.ale_cyber_hub.chetiempofa.data.remote.dto.GeocodingResultDto
import io.github.ale_cyber_hub.chetiempofa.data.remote.dto.HourlyDto
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Client per le API Forecast e Geocoding di Open-Meteo. Gli URL base arrivano
 * a ogni chiamata, perché l'utente li può cambiare nelle impostazioni.
 *
 * Tutti i metodi lanciano [OpenMeteoException] in caso di errore.
 */
class OpenMeteoClient(private val http: OkHttpClient) {

    private val json = Json { ignoreUnknownKeys = true }

    /** Meteo attuale, prossime 24 ore e 7 giorni, in unità metriche (default dell'API). */
    suspend fun forecast(baseUrl: String, latitude: Double, longitude: Double): ForecastDto {
        val url = endpoint(baseUrl, "v1/forecast")
            .addQueryParameter("latitude", latitude.toString())
            .addQueryParameter("longitude", longitude.toString())
            .addQueryParameter("timezone", "Europe/Rome")
            .addQueryParameter("current", CurrentDto.VARIABLES)
            .addQueryParameter("hourly", HourlyDto.VARIABLES)
            .addQueryParameter("daily", DailyDto.VARIABLES)
            .addQueryParameter("forecast_hours", "24")
            .addQueryParameter("forecast_days", "7")
            .build()
        return get(url, ForecastDto.serializer())
    }

    /** Località italiane con quel nome. Il filtro sulla Campania spetta al repository. */
    suspend fun search(baseUrl: String, name: String): List<GeocodingResultDto> {
        val url = endpoint(baseUrl, "v1/search")
            .addQueryParameter("name", name)
            // Il massimo: l'API non filtra per regione e i nomi comuni a mezza
            // Italia ("San Giorgio") lascerebbero fuori quelli campani.
            .addQueryParameter("count", "100")
            .addQueryParameter("language", "it")
            .addQueryParameter("countryCode", "IT")
            .build()
        return get(url, GeocodingDto.serializer()).results
    }

    /** Conserva l'eventuale percorso dell'URL base: `https://host/meteo` è valido. */
    private fun endpoint(baseUrl: String, path: String): HttpUrl.Builder =
        baseUrl.trim().toHttpUrlOrNull()?.newBuilder()?.addPathSegments(path)
            ?: throw OpenMeteoException.InvalidBaseUrl(baseUrl)

    private suspend fun <T> get(url: HttpUrl, deserializer: DeserializationStrategy<T>): T =
        suspendCancellableCoroutine { continuation ->
            val call = http.newCall(Request.Builder().url(url).build())
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resumeWithException(OpenMeteoException.Network(e))
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        continuation.resume(parse(response, deserializer))
                    } catch (e: OpenMeteoException) {
                        continuation.resumeWithException(e)
                    } catch (e: IOException) {
                        continuation.resumeWithException(OpenMeteoException.Network(e))
                    }
                }
            })
        }

    private fun <T> parse(response: Response, deserializer: DeserializationStrategy<T>): T {
        val body = response.use { it.body.string() }
        if (!response.isSuccessful) {
            throw OpenMeteoException.Http(response.code, errorReason(body))
        }
        return try {
            json.decodeFromString(deserializer, body)
        } catch (e: SerializationException) {
            throw OpenMeteoException.BadResponse(e)
        }
    }

    private fun errorReason(body: String): String? = try {
        json.decodeFromString(ErrorDto.serializer(), body).reason
    } catch (_: SerializationException) {
        // Per esempio la pagina HTML di un reverse proxy.
        null
    }

    @Serializable
    private data class ErrorDto(val reason: String? = null)
}
