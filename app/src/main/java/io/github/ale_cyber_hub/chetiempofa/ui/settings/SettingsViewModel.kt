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
package io.github.ale_cyber_hub.chetiempofa.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ale_cyber_hub.chetiempofa.data.local.Settings
import io.github.ale_cyber_hub.chetiempofa.data.local.SettingsStore
import io.github.ale_cyber_hub.chetiempofa.data.local.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val store: SettingsStore) : ViewModel() {

    /** null finché non sono state lette dal disco. */
    val settings: StateFlow<Settings?> =
        store.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { store.setThemeMode(mode) }
    }

    /** [onResult] riceve false se l'indirizzo non è valido. */
    fun setForecastUrl(url: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(store.setForecastUrl(url)) }
    }

    fun setGeocodingUrl(url: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(store.setGeocodingUrl(url)) }
    }
}
