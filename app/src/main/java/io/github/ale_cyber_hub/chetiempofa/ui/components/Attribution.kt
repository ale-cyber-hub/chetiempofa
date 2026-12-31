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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.ale_cyber_hub.chetiempofa.R

private const val OPEN_METEO_URL = "https://open-meteo.com/"

/** Attribuzione richiesta dalla licenza dei dati (CC BY 4.0). */
@Composable
fun Attribution(modifier: Modifier = Modifier, textAlign: TextAlign = TextAlign.Center) {
    val uriHandler = LocalUriHandler.current
    Text(
        text = stringResource(R.string.attribution),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
        modifier = modifier
            .clickable { uriHandler.openSafely(OPEN_METEO_URL) }
            .padding(vertical = 12.dp),
    )
}

/** Senza un browser installato openUri lancia un'eccezione: qui non succede niente. */
internal fun UriHandler.openSafely(url: String) {
    try {
        openUri(url)
    } catch (_: IllegalArgumentException) {
        // Nessuna app per aprire il link.
    }
}
