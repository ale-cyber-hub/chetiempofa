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
package io.github.ale_cyber_hub.chetiempofa.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = SeaBlue,
    onPrimary = Color.White,
    primaryContainer = SkyLight,
    onPrimaryContainer = DeepSea,
    secondary = SunDark,
    onSecondary = Color.White,
    secondaryContainer = SunYellow,
    onSecondaryContainer = Color(0xFF241A00),
    tertiary = Tufo,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightBackground,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF42474E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F4FA),
    surfaceContainer = Color(0xFFECEFF5),
    surfaceContainerHigh = Color(0xFFE6E9EF),
    surfaceContainerHighest = Color(0xFFE0E3EA),
    outline = Color(0xFF72777F),
    outlineVariant = Color(0xFFC2C7CF),
)

private val DarkColors = darkColorScheme(
    primary = SeaBlueLight,
    onPrimary = DeepSea,
    primaryContainer = SkyDark,
    onPrimaryContainer = SkyLight,
    secondary = SunYellow,
    onSecondary = Color(0xFF3F2E00),
    secondaryContainer = SunDark,
    onSecondaryContainer = SunYellow,
    tertiary = TufoLight,
    onTertiary = Color(0xFF442A20),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkBackground,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC2C7CF),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A),
    outline = Color(0xFF8C9199),
    outlineVariant = Color(0xFF42474E),
)

/**
 * Tema dell'app. [darkTheme] lo decide l'utente nelle impostazioni
 * (sistema / chiaro / scuro); di default segue il sistema.
 */
@Composable
fun CheTiempoFaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
