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

import kotlin.math.cos
import kotlin.math.hypot

/**
 * Confine della Campania, semplificato con un errore massimo di circa 700 m.
 *
 * Dati: ISTAT, confini amministrativi al 1° gennaio 2026 (CC BY), tramite
 * https://github.com/openpolis/geojson-italy
 */
object Campania {
    /** Per porti, spiagge e scogli, e per l'imprecisione del GPS vicino al confine. */
    private const val MARGIN_KM = 2.0

    private const val KM_PER_DEGREE = 111.2
    private val LONGITUDE_SCALE = cos(Math.toRadians(40.8))

    fun contains(latitude: Double, longitude: Double): Boolean =
        BORDERS.any { isInside(it, latitude, longitude) || isNear(it, latitude, longitude) }

    /** Ray casting: dentro se una semiretta taglia il confine un numero dispari di volte. */
    private fun isInside(border: DoubleArray, latitude: Double, longitude: Double): Boolean {
        var inside = false
        forEachSide(border) { lat1, lon1, lat2, lon2 ->
            if ((lat1 > latitude) != (lat2 > latitude) &&
                longitude < lon1 + (latitude - lat1) / (lat2 - lat1) * (lon2 - lon1)
            ) {
                inside = !inside
            }
        }
        return inside
    }

    private fun isNear(border: DoubleArray, latitude: Double, longitude: Double): Boolean {
        var near = false
        forEachSide(border) { lat1, lon1, lat2, lon2 ->
            // Chilometri rispetto al punto: su queste distanze la Terra è piatta.
            val x1 = (lon1 - longitude) * KM_PER_DEGREE * LONGITUDE_SCALE
            val y1 = (lat1 - latitude) * KM_PER_DEGREE
            val dx = (lon2 - lon1) * KM_PER_DEGREE * LONGITUDE_SCALE
            val dy = (lat2 - lat1) * KM_PER_DEGREE
            val t = (-(x1 * dx + y1 * dy) / (dx * dx + dy * dy)).coerceIn(0.0, 1.0)
            if (hypot(x1 + t * dx, y1 + t * dy) <= MARGIN_KM) near = true
        }
        return near
    }

    private inline fun forEachSide(
        border: DoubleArray,
        action: (lat1: Double, lon1: Double, lat2: Double, lon2: Double) -> Unit,
    ) {
        for (i in border.indices step 2) {
            val next = (i + 2) % border.size
            action(border[i], border[i + 1], border[next], border[next + 1])
        }
    }

    /** Poligoni chiusi: latitudine e longitudine alternate. */
    private val BORDERS = listOf(
        // Terraferma
        doubleArrayOf(
            41.460, 14.087, 41.507, 14.121, 41.479, 14.165, 41.499, 14.172, 41.497, 14.241,
            41.485, 14.249, 41.486, 14.279, 41.476, 14.292, 41.472, 14.284, 41.453, 14.327,
            41.441, 14.413, 41.419, 14.477, 41.391, 14.489, 41.382, 14.505, 41.379, 14.551,
            41.392, 14.566, 41.364, 14.603, 41.394, 14.643, 41.394, 14.662, 41.407, 14.666,
            41.411, 14.700, 41.401, 14.717, 41.408, 14.748, 41.452, 14.785, 41.426, 14.864,
            41.445, 14.885, 41.456, 14.947, 41.486, 15.008, 41.453, 15.032, 41.430, 15.101,
            41.407, 15.087, 41.391, 15.098, 41.372, 15.058, 41.332, 15.072, 41.317, 15.131,
            41.303, 15.127, 41.280, 15.149, 41.286, 15.201, 41.265, 15.220, 41.270, 15.250,
            41.243, 15.279, 41.236, 15.246, 41.198, 15.262, 41.182, 15.224, 41.149, 15.211,
            41.140, 15.236, 41.097, 15.283, 41.104, 15.314, 41.085, 15.366, 41.107, 15.396,
            41.078, 15.446, 41.079, 15.478, 41.053, 15.548, 41.031, 15.563, 40.976, 15.568,
            40.908, 15.527, 40.890, 15.468, 40.874, 15.473, 40.867, 15.461, 40.880, 15.429,
            40.883, 15.354, 40.871, 15.355, 40.868, 15.378, 40.836, 15.377, 40.835, 15.335,
            40.811, 15.381, 40.800, 15.366, 40.793, 15.388, 40.724, 15.381, 40.692, 15.430,
            40.664, 15.504, 40.639, 15.467, 40.609, 15.449, 40.568, 15.539, 40.556, 15.529,
            40.532, 15.542, 40.522, 15.535, 40.509, 15.550, 40.500, 15.535, 40.488, 15.539,
            40.470, 15.576, 40.444, 15.587, 40.414, 15.648, 40.392, 15.663, 40.398, 15.671,
            40.384, 15.701, 40.376, 15.710, 40.342, 15.705, 40.315, 15.727, 40.299, 15.748,
            40.290, 15.790, 40.273, 15.806, 40.251, 15.804, 40.237, 15.788, 40.221, 15.795,
            40.202, 15.734, 40.178, 15.713, 40.170, 15.716, 40.158, 15.701, 40.118, 15.706,
            40.084, 15.677, 40.079, 15.652, 40.069, 15.672, 40.055, 15.676, 40.043, 15.645,
            40.056, 15.627, 40.074, 15.625, 40.072, 15.524, 40.030, 15.458, 39.990, 15.420,
            40.000, 15.355, 40.032, 15.315, 40.022, 15.271, 40.031, 15.268, 40.036, 15.285,
            40.074, 15.271, 40.123, 15.205, 40.128, 15.178, 40.171, 15.133, 40.177, 15.113,
            40.165, 15.066, 40.172, 15.035, 40.219, 14.991, 40.233, 14.951, 40.229, 14.935,
            40.244, 14.910, 40.253, 14.905, 40.278, 14.944, 40.336, 14.945, 40.354, 14.995,
            40.388, 14.999, 40.566, 14.894, 40.664, 14.791, 40.678, 14.749, 40.666, 14.718,
            40.634, 14.689, 40.648, 14.625, 40.613, 14.573, 40.607, 14.528, 40.627, 14.486,
            40.610, 14.419, 40.569, 14.325, 40.626, 14.339, 40.638, 14.400, 40.656, 14.404,
            40.666, 14.431, 40.688, 14.448, 40.695, 14.478, 40.729, 14.471, 40.753, 14.449,
            40.758, 14.400, 40.825, 14.316, 40.843, 14.270, 40.829, 14.247, 40.829, 14.223,
            40.794, 14.190, 40.793, 14.161, 40.802, 14.173, 40.815, 14.162, 40.831, 14.105,
            40.818, 14.072, 40.778, 14.089, 40.792, 14.039, 40.850, 14.047, 40.929, 14.016,
            41.026, 13.922, 41.090, 13.894, 41.167, 13.832, 41.223, 13.762, 41.242, 13.772,
            41.245, 13.815, 41.255, 13.834, 41.281, 13.828, 41.297, 13.890, 41.312, 13.895,
            41.336, 13.874, 41.365, 13.871, 41.400, 13.885, 41.419, 13.863, 41.426, 13.904,
            41.464, 13.961, 41.463, 13.975, 41.452, 14.007, 41.431, 14.001, 41.393, 14.042,
            41.400, 14.085, 41.386, 14.111, 41.422, 14.106, 41.447, 14.078,
        ),
        // Ischia
        doubleArrayOf(
            40.707, 13.954, 40.701, 13.954, 40.707, 13.940, 40.698, 13.924, 40.698, 13.873,
            40.710, 13.853, 40.740, 13.857, 40.761, 13.871, 40.747, 13.941, 40.732, 13.961,
            40.712, 13.965,
        ),
        // Capri
        doubleArrayOf(
            40.542, 14.231, 40.536, 14.197, 40.560, 14.198, 40.556, 14.242, 40.557, 14.266,
            40.543, 14.253,
        ),
        // Procida
        doubleArrayOf(
            40.768, 14.019, 40.762, 14.036, 40.749, 14.013, 40.739, 14.018, 40.748, 14.007,
            40.743, 13.990,
        ),
    )
}
