# SPDX-License-Identifier: GPL-3.0-or-later
#
# kotlinx.serialization, OkHttp, Compose e Navigation includono già le loro
# regole R8 nei rispettivi AAR/JAR. Qui vanno solo eventuali regole extra.

# Messaggi d'errore leggibili negli stack trace segnalati dagli utenti.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
