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

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ale_cyber_hub.chetiempofa.R
import io.github.ale_cyber_hub.chetiempofa.data.local.Settings
import io.github.ale_cyber_hub.chetiempofa.data.local.ThemeMode
import io.github.ale_cyber_hub.chetiempofa.ui.components.Attribution
import io.github.ale_cyber_hub.chetiempofa.ui.components.openSafely

private const val SOURCE_URL = "https://github.com/ale-cyber-hub/chetiempofa"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        val current = settings ?: return@Scaffold
        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
        ) {
            ThemeChoice(current.themeMode, viewModel::setTheme)
            UrlField(
                label = R.string.settings_forecast_url,
                saved = current.forecastUrl,
                default = Settings.DEFAULT_FORECAST_URL,
                onSave = viewModel::setForecastUrl,
            )
            UrlField(
                label = R.string.settings_geocoding_url,
                saved = current.geocodingUrl,
                default = Settings.DEFAULT_GEOCODING_URL,
                onSave = viewModel::setGeocodingUrl,
            )
            About()
        }
    }
}

@Composable
private fun ThemeChoice(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Column(modifier = Modifier.selectableGroup()) {
        Text(
            text = stringResource(R.string.settings_theme),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        ThemeMode.entries.forEach { mode ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = mode == selected,
                        role = Role.RadioButton,
                        onClick = { onSelect(mode) },
                    )
                    .padding(vertical = 12.dp),
            ) {
                RadioButton(selected = mode == selected, onClick = null)
                Text(stringResource(mode.text))
            }
        }
    }
}

@get:StringRes
private val ThemeMode.text: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }

/** Un indirizzo modificabile: si salva solo se è valido. */
@Composable
private fun UrlField(
    @StringRes label: Int,
    saved: String,
    default: String,
    onSave: (String, (Boolean) -> Unit) -> Unit,
) {
    var text by rememberSaveable(saved) { mutableStateOf(saved) }
    // null finché non si prova a salvare
    var isValid by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val save = { onSave(text) { isValid = it } }
    Column {
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                isValid = null
            },
            label = { Text(stringResource(label)) },
            isError = isValid == false,
            supportingText = isValid?.let {
                { Text(stringResource(if (it) R.string.settings_saved else R.string.error_url)) }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { save() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.align(Alignment.End)) {
            TextButton(
                onClick = {
                    text = default
                    save()
                },
            ) { Text(stringResource(R.string.settings_reset)) }
            TextButton(onClick = save) { Text(stringResource(R.string.settings_save)) }
        }
    }
}

@Composable
private fun About() {
    val uriHandler = LocalUriHandler.current
    Column {
        Attribution(modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
        Text(
            text = stringResource(R.string.settings_border),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        Text(
            text = stringResource(R.string.settings_license),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = { uriHandler.openSafely(SOURCE_URL) }) {
            Text(stringResource(R.string.settings_source))
        }
    }
}
