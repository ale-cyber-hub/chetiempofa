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
package io.github.ale_cyber_hub.chetiempofa

import android.content.Context
import io.github.ale_cyber_hub.chetiempofa.data.local.FavoritesStore
import io.github.ale_cyber_hub.chetiempofa.data.local.ForecastCache
import io.github.ale_cyber_hub.chetiempofa.data.local.SettingsStore
import io.github.ale_cyber_hub.chetiempofa.data.local.favoritesDataStore
import io.github.ale_cyber_hub.chetiempofa.data.local.settingsDataStore
import io.github.ale_cyber_hub.chetiempofa.data.location.LocationProvider
import io.github.ale_cyber_hub.chetiempofa.data.remote.OpenMeteoClient
import io.github.ale_cyber_hub.chetiempofa.data.repository.PlacesRepository
import io.github.ale_cyber_hub.chetiempofa.data.repository.WeatherRepository
import okhttp3.OkHttpClient
import java.io.File
import java.time.Clock
import java.time.ZoneId

/** Dependency injection manuale: un'istanza di tutto, creata al primo uso. */
class AppContainer(context: Context) {

    val clock: Clock = Clock.system(ZoneId.of("Europe/Rome"))

    val settingsStore by lazy { SettingsStore(context.settingsDataStore) }

    val locationProvider by lazy { LocationProvider(context) }

    val weatherRepository by lazy {
        WeatherRepository(
            client = client,
            cache = ForecastCache(File(context.noBackupFilesDir, "forecasts")),
            settings = settingsStore,
            clock = clock,
        )
    }

    val placesRepository by lazy {
        PlacesRepository(client, FavoritesStore(context.favoritesDataStore), settingsStore)
    }

    private val client by lazy { OpenMeteoClient(OkHttpClient()) }
}
