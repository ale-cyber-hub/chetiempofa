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
package io.github.ale_cyber_hub.chetiempofa.ui.home

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ale_cyber_hub.chetiempofa.R
import io.github.ale_cyber_hub.chetiempofa.data.location.LocationProvider
import io.github.ale_cyber_hub.chetiempofa.data.location.LocationResult
import io.github.ale_cyber_hub.chetiempofa.data.remote.OpenMeteoException
import io.github.ale_cyber_hub.chetiempofa.data.repository.PlacesRepository
import io.github.ale_cyber_hub.chetiempofa.data.repository.WeatherRepository
import io.github.ale_cyber_hub.chetiempofa.domain.model.Forecast
import io.github.ale_cyber_hub.chetiempofa.domain.model.Place
import io.github.ale_cyber_hub.chetiempofa.ui.text
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.Instant

data class HomeUiState(
    val favorites: List<Place> = emptyList(),
    val place: Place? = null,
    val forecast: Forecast? = null,
    val isLoading: Boolean = true,
    val message: HomeMessage? = null,
) {
    val isFavorite: Boolean get() = favorites.any { it.id == place?.id }
}

/** Avviso in cima alla Home. */
data class HomeMessage(
    @StringRes val text: Int,
    /** C'è solo se [text] vuole l'orario dei dati salvati. */
    val savedAt: Instant? = null,
    /** Riguarda il GPS e non il meteo: "riprova" deve cercare di nuovo la posizione. */
    val isLocation: Boolean = false,
)

class HomeViewModel(
    private val weather: WeatherRepository,
    private val places: PlacesRepository,
    private val location: LocationProvider,
    private val clock: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        viewModelScope.launch {
            places.favorites.collect { favorites -> _state.update { it.copy(favorites = favorites) } }
        }
        launchLatest {
            val place = places.favorites.first().firstOrNull() ?: weather.latest()?.place
            if (place != null) show(place)
        }
    }

    fun select(place: Place) = launchLatest { show(place) }

    fun refresh() {
        val place = _state.value.place ?: return
        launchLatest { load(place) }
    }

    /**
     * Al ritorno sulla Home: riprova se i dati sono vecchi o se il meteo non era arrivato.
     * Succede anche quando si chiude la richiesta del permesso: l'avviso sul GPS deve restare.
     */
    fun refreshIfNeeded() {
        val state = _state.value
        if (job?.isActive == true || state.place == null) return
        if (state.message?.isLocation == true) return
        if (state.message != null || !state.forecast.isFresh()) refresh()
    }

    /** Da chiamare dopo aver chiesto il permesso, qualunque sia stata la risposta. */
    fun locate() = launchLatest { loadHere() }

    fun toggleFavorite() {
        val state = _state.value
        val place = state.place ?: return
        viewModelScope.launch {
            if (state.isFavorite) places.removeFavorite(place) else places.addFavorite(place)
        }
    }

    /** Mostra subito i dati salvati e poi, se serve, scarica quelli nuovi. */
    private suspend fun show(place: Place) {
        val cached = weather.cached(place)
        _state.update { it.copy(place = place, forecast = cached, message = null) }
        if (!cached.isFresh()) load(place)
    }

    private suspend fun load(place: Place) = if (place.isGps) loadHere() else download(place)

    private suspend fun loadHere() {
        _state.update { it.copy(message = HomeMessage(R.string.location_searching, isLocation = true)) }
        val message = when (val result = location.current()) {
            is LocationResult.Found -> {
                val place = Place.gps(result.latitude, result.longitude)
                val cached = weather.cached(place)?.takeIf { it.place == place }
                _state.update { it.copy(place = place, forecast = cached, message = null) }
                return download(place)
            }
            LocationResult.OutsideCampania -> {
                // Il meteo dell'ultima posizione campana non vale più.
                _state.update { if (it.place?.isGps == true) it.copy(place = null, forecast = null) else it }
                R.string.location_outside
            }
            LocationResult.PermissionDenied -> R.string.location_denied
            LocationResult.Disabled -> R.string.location_disabled
            LocationResult.Unavailable -> R.string.location_unavailable
        }
        _state.update { it.copy(message = HomeMessage(message, isLocation = true)) }
    }

    private suspend fun download(place: Place) {
        try {
            val forecast = weather.refresh(place)
            _state.update { it.copy(forecast = forecast, message = null) }
        } catch (e: OpenMeteoException) {
            val saved = _state.value.forecast
            val message = if (e is OpenMeteoException.Network && saved != null) {
                HomeMessage(R.string.offline_notice, saved.fetchedAt)
            } else {
                HomeMessage(e.text())
            }
            _state.update { it.copy(message = message) }
        }
    }

    private fun Forecast?.isFresh(): Boolean =
        this != null && Duration.between(fetchedAt, clock.instant()).abs() < FRESH

    /** Una richiesta alla volta: la nuova annulla quella in corso e ne aspetta la fine. */
    private fun launchLatest(block: suspend CoroutineScope.() -> Unit) {
        val previous = job
        job = viewModelScope.launch {
            previous?.cancelAndJoin()
            _state.update { it.copy(isLoading = true) }
            try {
                block()
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private companion object {
        val FRESH: Duration = Duration.ofMinutes(15)
    }
}
