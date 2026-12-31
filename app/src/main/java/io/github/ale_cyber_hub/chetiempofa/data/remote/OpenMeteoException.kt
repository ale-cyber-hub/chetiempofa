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

import java.io.IOException

/** Errori di [OpenMeteoClient]. I testi per l'utente li sceglie la UI in base al tipo. */
sealed class OpenMeteoException(message: String, cause: Throwable? = null) :
    Exception(message, cause) {

    /** L'URL base scritto nelle impostazioni non è valido. */
    class InvalidBaseUrl(url: String) : OpenMeteoException("Invalid base URL: $url")

    /** Niente rete, timeout o server irraggiungibile. */
    class Network(cause: IOException) : OpenMeteoException("Network error", cause)

    /** Il server ha risposto con un errore; [reason] è la spiegazione dell'API, se c'è. */
    class Http(val code: Int, val reason: String?) : OpenMeteoException("HTTP $code: $reason")

    /** La risposta non è il JSON che ci aspettiamo. */
    class BadResponse(cause: Throwable) : OpenMeteoException("Unexpected response", cause)
}
