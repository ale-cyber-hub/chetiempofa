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
package io.github.ale_cyber_hub.chetiempofa.data.local

import io.github.ale_cyber_hub.chetiempofa.data.remote.dto.ForecastDto
import io.github.ale_cyber_hub.chetiempofa.domain.model.Place
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

@Serializable
data class CachedForecast(
    val place: Place,
    /** Quando è stato scaricato, in millisecondi dall'epoca Unix. */
    val fetchedAt: Long,
    val forecast: ForecastDto,
)

/**
 * Ultimo meteo scaricato per ogni località, un file JSON ciascuna.
 *
 * [directory] deve stare in `noBackupFilesDir`: la cache contiene anche la
 * posizione GPS, che non deve finire nei backup.
 */
class ForecastCache(private val directory: File) {

    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()

    suspend fun read(placeId: Long): CachedForecast? = locked { decode(file(placeId)) }

    /** L'ultima località consultata, per l'avvio senza preferiti. */
    suspend fun latest(): CachedForecast? = locked {
        entries().mapNotNull(::decode).maxByOrNull { it.fetchedAt }
    }

    /** Se il disco è pieno non lancia: il meteo appena scaricato si mostra lo stesso. */
    suspend fun write(entry: CachedForecast) {
        locked {
            try {
                Files.createDirectories(directory.toPath())
                // File temporaneo e poi rename: mai una cache scritta a metà.
                val temp = File(directory, "write.tmp")
                temp.writeText(json.encodeToString(entry))
                Files.move(
                    temp.toPath(),
                    file(entry.place.id).toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                )
                entries().sortedByDescending { it.lastModified() }
                    .drop(MAX_ENTRIES)
                    .forEach { it.delete() }
            } catch (_: IOException) {
                // Resta la versione precedente.
            }
        }
    }

    private fun file(placeId: Long) = File(directory, "$placeId.json")

    private fun entries(): List<File> =
        directory.listFiles { file -> file.extension == "json" }.orEmpty().toList()

    private fun decode(file: File): CachedForecast? = try {
        if (file.exists()) json.decodeFromString<CachedForecast>(file.readText()) else null
    } catch (_: IOException) {
        null
    } catch (_: SerializationException) {
        null
    }

    private suspend fun <T> locked(block: () -> T): T =
        withContext(Dispatchers.IO) { mutex.withLock { block() } }

    private companion object {
        const val MAX_ENTRIES = 50
    }
}
