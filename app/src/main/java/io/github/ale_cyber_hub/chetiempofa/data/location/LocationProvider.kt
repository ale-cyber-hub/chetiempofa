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
package io.github.ale_cyber_hub.chetiempofa.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import io.github.ale_cyber_hub.chetiempofa.domain.Campania
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds

sealed interface LocationResult {
    /** Coordinate arrotondate a circa 1 km: bastano per il meteo e proteggono la privacy. */
    data class Found(val latitude: Double, val longitude: Double) : LocationResult
    data object OutsideCampania : LocationResult
    data object PermissionDenied : LocationResult

    /** La posizione è spenta nelle impostazioni del telefono. */
    data object Disabled : LocationResult

    /** Nessun segnale entro il tempo massimo, per esempio al chiuso. */
    data object Unavailable : LocationResult
}

/** Posizione attuale con il solo LocationManager di Android, senza Google Play Services. */
class LocationProvider(private val context: Context) {

    private val manager = context.getSystemService(LocationManager::class.java)

    suspend fun current(): LocationResult {
        if (!hasPermission()) return LocationResult.PermissionDenied
        val providers = PROVIDERS.filter { it in manager.allProviders && manager.isProviderEnabled(it) }
        if (providers.isEmpty()) return LocationResult.Disabled

        val location = try {
            lastKnown(providers, FRESH)
                ?: withTimeoutOrNull(TIMEOUT) { firstUpdate(providers) }
                ?: lastKnown(providers, ACCEPTABLE)
        } catch (_: SecurityException) {
            // Permesso revocato nel frattempo.
            return LocationResult.PermissionDenied
        }
        return when {
            location == null -> LocationResult.Unavailable
            !Campania.contains(location.latitude, location.longitude) -> LocationResult.OutsideCampania
            else -> LocationResult.Found(round(location.latitude), round(location.longitude))
        }
    }

    /** Basta la posizione approssimativa. */
    private fun hasPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @Throws(SecurityException::class)
    private fun lastKnown(providers: List<String>, maxAge: Duration): Location? =
        providers.mapNotNull(manager::getLastKnownLocation)
            .minByOrNull(::age)
            ?.takeIf { age(it) <= maxAge }

    private fun age(location: Location): Duration =
        (SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos).nanoseconds

    /** Interroga insieme tutti i provider e prende la prima risposta. */
    @Throws(SecurityException::class)
    private suspend fun firstUpdate(providers: List<String>): Location =
        suspendCancellableCoroutine { continuation ->
            // Prima di Android 11 questi metodi non hanno un'implementazione
            // di default: senza override l'app andrebbe in crash.
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    if (continuation.isActive) continuation.resume(location)
                }

                override fun onProviderEnabled(provider: String) = Unit

                override fun onProviderDisabled(provider: String) = Unit

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            }
            continuation.invokeOnCancellation { manager.removeUpdates(listener) }
            providers.forEach {
                manager.requestLocationUpdates(it, 0L, 0f, listener, Looper.getMainLooper())
            }
        }

    private fun round(degrees: Double): Double = (degrees * 100).roundToInt() / 100.0

    private companion object {
        // Sui telefoni senza servizi Google NETWORK spesso manca.
        val PROVIDERS = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        val FRESH = 10.minutes
        val ACCEPTABLE = 1.hours
        val TIMEOUT = 30.seconds
    }
}
