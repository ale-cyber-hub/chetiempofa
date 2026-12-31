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

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ale_cyber_hub.chetiempofa.R
import io.github.ale_cyber_hub.chetiempofa.domain.model.Place
import io.github.ale_cyber_hub.chetiempofa.ui.components.Attribution
import io.github.ale_cyber_hub.chetiempofa.ui.components.CurrentCard
import io.github.ale_cyber_hub.chetiempofa.ui.components.DailyList
import io.github.ale_cyber_hub.chetiempofa.ui.components.HourlyRow
import io.github.ale_cyber_hub.chetiempofa.ui.components.MessageBanner
import io.github.ale_cyber_hub.chetiempofa.ui.components.formatInstant

private val ContentWidth = 600.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel, onSearch: () -> Unit, onSettings: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshIfNeeded()
        onPauseOrDispose {}
    }
    val listState = rememberLazyListState()
    LaunchedEffect(state.place?.id) { listState.scrollToItem(0) }
    val permissions = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { viewModel.locate() }
    val onLocate = {
        permissions.launch(
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onSearch) {
                        Icon(painterResource(R.drawable.ic_search), stringResource(R.string.search_title))
                    }
                    IconButton(onClick = onSettings) {
                        Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings_title))
                    }
                },
            )
        },
        bottomBar = {
            Attribution(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                    ),
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                state = listState,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "places") {
                    PlaceChips(state, viewModel::select, onLocate)
                }
                state.message?.let { message ->
                    item(key = "message") {
                        val text = message.savedAt
                            ?.let { stringResource(message.text, formatInstant(it)) }
                            ?: stringResource(message.text)
                        MessageBanner(
                            text = text,
                            onRetry = (if (message.isLocation) onLocate else viewModel::refresh)
                                .takeIf { !state.isLoading },
                            modifier = Modifier.content(),
                        )
                    }
                }
                val forecast = state.forecast
                if (forecast != null) {
                    item(key = "current") {
                        CurrentCard(
                            forecast = forecast,
                            isFavorite = state.isFavorite,
                            onToggleFavorite = (viewModel::toggleFavorite).takeIf { !forecast.place.isGps },
                            onRefresh = viewModel::refresh,
                            modifier = Modifier.content(),
                        )
                    }
                    if (forecast.hourly.isNotEmpty()) {
                        item(key = "hourly") { HourlyRow(forecast.hourly, Modifier.content()) }
                    }
                    if (forecast.daily.isNotEmpty()) {
                        item(key = "daily") { DailyList(forecast.daily, Modifier.content()) }
                    }
                } else if (state.place == null && !state.isLoading) {
                    item(key = "empty") { EmptyHome(onSearch, onLocate, Modifier.content()) }
                }
            }
        }
    }
}

/** Sui tablet e in orizzontale il contenuto non si allarga troppo. */
private fun Modifier.content(): Modifier =
    this
        .padding(horizontal = 16.dp)
        .widthIn(max = ContentWidth)
        .fillMaxWidth()

@Composable
private fun PlaceChips(state: HomeUiState, onSelect: (Place) -> Unit, onLocate: () -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .widthIn(max = ContentWidth)
            .fillMaxWidth(),
    ) {
        item(key = "gps") {
            FilterChip(
                selected = state.place?.isGps == true,
                onClick = onLocate,
                label = { Text(stringResource(R.string.location_find)) },
                leadingIcon = {
                    Icon(painterResource(R.drawable.ic_location), null, Modifier.size(18.dp))
                },
            )
        }
        items(state.favorites, key = { it.id }) { place ->
            FilterChip(
                selected = place.id == state.place?.id,
                onClick = { onSelect(place) },
                label = { Text(place.name) },
            )
        }
    }
}

@Composable
private fun EmptyHome(onSearch: () -> Unit, onLocate: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.padding(vertical = 48.dp),
    ) {
        Text(
            text = stringResource(R.string.home_empty),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onSearch) { Text(stringResource(R.string.search_title)) }
        OutlinedButton(onClick = onLocate) { Text(stringResource(R.string.location_find)) }
    }
}
