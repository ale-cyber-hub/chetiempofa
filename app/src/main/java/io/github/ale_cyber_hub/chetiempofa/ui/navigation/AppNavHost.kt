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
package io.github.ale_cyber_hub.chetiempofa.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.ale_cyber_hub.chetiempofa.AppContainer
import io.github.ale_cyber_hub.chetiempofa.ui.home.HomeScreen
import io.github.ale_cyber_hub.chetiempofa.ui.home.HomeViewModel
import io.github.ale_cyber_hub.chetiempofa.ui.search.SearchScreen
import io.github.ale_cyber_hub.chetiempofa.ui.search.SearchViewModel
import io.github.ale_cyber_hub.chetiempofa.ui.settings.SettingsScreen
import io.github.ale_cyber_hub.chetiempofa.ui.settings.SettingsViewModel
import kotlinx.serialization.Serializable

@Serializable
private data object Home

@Serializable
private data object Search

@Serializable
private data object SettingsRoute

@Composable
fun AppNavHost(container: AppContainer) {
    val factory = viewModelFactory {
        initializer {
            HomeViewModel(
                weather = container.weatherRepository,
                places = container.placesRepository,
                location = container.locationProvider,
                clock = container.clock,
            )
        }
        initializer { SearchViewModel(container.placesRepository) }
        initializer { SettingsViewModel(container.settingsStore) }
    }
    val navController = rememberNavController()
    // Legato all'activity: anche la ricerca gli dice quale località mostrare.
    val homeViewModel = viewModel<HomeViewModel>(factory = factory)
    // Con la destinazione esplicita un doppio tocco non svuota lo schermo.
    val backToHome: () -> Unit = { navController.popBackStack(Home, inclusive = false) }

    NavHost(navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(
                viewModel = homeViewModel,
                onSearch = { navController.navigate(Search) { launchSingleTop = true } },
                onSettings = { navController.navigate(SettingsRoute) { launchSingleTop = true } },
            )
        }
        composable<Search> {
            SearchScreen(
                viewModel = viewModel(factory = factory),
                onBack = backToHome,
                onSelect = { place ->
                    homeViewModel.select(place)
                    backToHome()
                },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(viewModel = viewModel(factory = factory), onBack = backToHome)
        }
    }
}
