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
package io.github.ale_cyber_hub.chetiempofa.ui.search

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ale_cyber_hub.chetiempofa.data.remote.OpenMeteoException
import io.github.ale_cyber_hub.chetiempofa.data.repository.PlacesRepository
import io.github.ale_cyber_hub.chetiempofa.domain.model.Place
import io.github.ale_cyber_hub.chetiempofa.ui.text
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

sealed interface SearchResult {
    /** Ancora troppo poche lettere. */
    data object Idle : SearchResult
    data object Loading : SearchResult
    data class Success(val places: List<Place>) : SearchResult
    data class Failure(@StringRes val text: Int) : SearchResult
}

class SearchViewModel(private val places: PlacesRepository) : ViewModel() {

    var query by mutableStateOf("")
        private set

    var result by mutableStateOf<SearchResult>(SearchResult.Idle)
        private set

    private var job: Job? = null

    fun onQueryChange(value: String) {
        val changed = value.trim() != query.trim()
        query = value
        // Aspetta che l'utente finisca di scrivere.
        if (changed) search(wait = TYPING_PAUSE)
    }

    fun retry() = search(wait = Duration.ZERO)

    private fun search(wait: Duration) {
        job?.cancel()
        if (query.trim().length < PlacesRepository.MIN_QUERY_LENGTH) {
            result = SearchResult.Idle
            return
        }
        job = viewModelScope.launch {
            delay(wait)
            result = SearchResult.Loading
            result = try {
                SearchResult.Success(places.search(query))
            } catch (e: OpenMeteoException) {
                SearchResult.Failure(e.text())
            }
        }
    }

    private companion object {
        val TYPING_PAUSE = 400.milliseconds
    }
}
