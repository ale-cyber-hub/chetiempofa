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
package io.github.ale_cyber_hub.chetiempofa.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.ale_cyber_hub.chetiempofa.R
import io.github.ale_cyber_hub.chetiempofa.domain.WmoCode
import io.github.ale_cyber_hub.chetiempofa.domain.model.Forecast
import kotlin.math.roundToInt

/** Meteo attuale. [onToggleFavorite] è null per la posizione GPS, che non è un preferito. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurrentCard(
    forecast: Forecast,
    isFavorite: Boolean,
    onToggleFavorite: (() -> Unit)?,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = forecast.current
    val weather = WmoCode.of(current.weatherCode, current.isDay)
    val refreshLabel = stringResource(R.string.refresh)
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = modifier
            .fillMaxWidth()
            // Con il lettore di schermo trascinare per aggiornare è scomodo.
            .semantics {
                customActions = listOf(CustomAccessibilityAction(refreshLabel) { onRefresh(); true })
            },
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = placeName(forecast.place), style = MaterialTheme.typography.titleLarge)
                    placeDetails(forecast.place)?.let {
                        Text(text = it, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (onToggleFavorite != null) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            painter = painterResource(
                                if (isFavorite) R.drawable.ic_star else R.drawable.ic_star_outline,
                            ),
                            contentDescription = stringResource(
                                if (isFavorite) R.string.favorite_remove else R.string.favorite_add,
                            ),
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = temperature(current.temperature),
                    style = MaterialTheme.typography.displayLarge,
                    modifier = Modifier.weight(1f),
                )
                Image(
                    painter = painterResource(weather.icon),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                )
            }
            Text(text = stringResource(weather.description), style = MaterialTheme.typography.titleLarge)
            current.apparentTemperature?.let {
                Text(
                    text = stringResource(R.string.feels_like, it.roundToInt()),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 20.dp),
            ) {
                current.relativeHumidity?.let {
                    Detail(stringResource(R.string.humidity), stringResource(R.string.unit_percent, it))
                }
                current.windSpeed?.let {
                    Detail(stringResource(R.string.wind), stringResource(R.string.unit_speed, it.roundToInt()))
                }
                val today = forecast.daily.firstOrNull()
                today?.precipitationSum?.let {
                    Detail(stringResource(R.string.rain), stringResource(R.string.unit_rain, it))
                }
                today?.sunrise?.let {
                    Detail(stringResource(R.string.sunrise), it.format(HourFormat))
                }
                today?.sunset?.let {
                    Detail(stringResource(R.string.sunset), it.format(HourFormat))
                }
            }
            Text(
                text = stringResource(R.string.updated_at, formatInstant(forecast.fetchedAt)),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Composable
private fun Detail(label: String, value: String) {
    Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Text(text = value, style = MaterialTheme.typography.titleMedium)
    }
}
