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
package io.github.ale_cyber_hub.chetiempofa.domain

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.ale_cyber_hub.chetiempofa.R

/** Testo e icona di un codice meteo WMO (tabella 4677, il sottoinsieme usato da Open-Meteo). */
data class WmoCode(@StringRes val description: Int, @DrawableRes val icon: Int) {
    companion object {
        fun of(code: Int?, isDay: Boolean): WmoCode = when (code) {
            0 -> if (isDay) {
                WmoCode(R.string.wmo_0_day, R.drawable.ic_wmo_clear_day)
            } else {
                WmoCode(R.string.wmo_0_night, R.drawable.ic_wmo_clear_night)
            }
            1 -> WmoCode(R.string.wmo_1, partly(isDay))
            2 -> WmoCode(R.string.wmo_2, partly(isDay))
            3 -> WmoCode(R.string.wmo_3, R.drawable.ic_wmo_cloudy)
            45 -> WmoCode(R.string.wmo_45, R.drawable.ic_wmo_fog)
            48 -> WmoCode(R.string.wmo_48, R.drawable.ic_wmo_fog)
            51 -> WmoCode(R.string.wmo_51, R.drawable.ic_wmo_drizzle)
            53 -> WmoCode(R.string.wmo_53, R.drawable.ic_wmo_drizzle)
            55 -> WmoCode(R.string.wmo_55, R.drawable.ic_wmo_drizzle)
            56 -> WmoCode(R.string.wmo_56, R.drawable.ic_wmo_freezing_rain)
            57 -> WmoCode(R.string.wmo_57, R.drawable.ic_wmo_freezing_rain)
            61 -> WmoCode(R.string.wmo_61, R.drawable.ic_wmo_rain)
            63 -> WmoCode(R.string.wmo_63, R.drawable.ic_wmo_rain)
            65 -> WmoCode(R.string.wmo_65, R.drawable.ic_wmo_rain)
            66 -> WmoCode(R.string.wmo_66, R.drawable.ic_wmo_freezing_rain)
            67 -> WmoCode(R.string.wmo_67, R.drawable.ic_wmo_freezing_rain)
            71 -> WmoCode(R.string.wmo_71, R.drawable.ic_wmo_snow)
            73 -> WmoCode(R.string.wmo_73, R.drawable.ic_wmo_snow)
            75 -> WmoCode(R.string.wmo_75, R.drawable.ic_wmo_snow)
            77 -> WmoCode(R.string.wmo_77, R.drawable.ic_wmo_snow)
            80 -> WmoCode(R.string.wmo_80, showers(isDay))
            81 -> WmoCode(R.string.wmo_81, showers(isDay))
            82 -> WmoCode(R.string.wmo_82, R.drawable.ic_wmo_rain)
            85 -> WmoCode(R.string.wmo_85, R.drawable.ic_wmo_snow)
            86 -> WmoCode(R.string.wmo_86, R.drawable.ic_wmo_snow)
            95 -> WmoCode(R.string.wmo_95, R.drawable.ic_wmo_thunder)
            96 -> WmoCode(R.string.wmo_96, R.drawable.ic_wmo_thunder_hail)
            99 -> WmoCode(R.string.wmo_99, R.drawable.ic_wmo_thunder_hail)
            else -> WmoCode(R.string.wmo_unknown, R.drawable.ic_wmo_unknown)
        }

        @DrawableRes
        private fun partly(isDay: Boolean): Int =
            if (isDay) R.drawable.ic_wmo_partly_day else R.drawable.ic_wmo_partly_night

        @DrawableRes
        private fun showers(isDay: Boolean): Int =
            if (isDay) R.drawable.ic_wmo_showers_day else R.drawable.ic_wmo_showers_night
    }
}
