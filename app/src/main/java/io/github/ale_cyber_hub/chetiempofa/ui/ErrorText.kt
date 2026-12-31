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
package io.github.ale_cyber_hub.chetiempofa.ui

import androidx.annotation.StringRes
import io.github.ale_cyber_hub.chetiempofa.R
import io.github.ale_cyber_hub.chetiempofa.data.remote.OpenMeteoException

/** Il messaggio per l'utente di ogni errore di rete. */
@StringRes
fun OpenMeteoException.text(): Int = when (this) {
    is OpenMeteoException.InvalidBaseUrl -> R.string.error_url
    is OpenMeteoException.Network -> R.string.error_network
    is OpenMeteoException.Http -> R.string.error_server
    is OpenMeteoException.BadResponse -> R.string.error_response
}
