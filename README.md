# Che tiempo fa

App Android di meteo per la sola Campania, con l'interfaccia interamente in napoletano.

*Android weather app for Campania (Italy), with an interface entirely in Neapolitan.*

- Meteo attuale, previsioni orarie per 24 ore e giornaliere per 7 giorni
- Ricerca dei comuni e delle frazioni campane, con lista dei preferiti
- Posizione GPS con il `LocationManager` di Android, senza Google Play Services
- Ultima previsione disponibile senza rete
- Tema chiaro e scuro
- Niente pubblicità, analytics o traccianti

## Compilare

Servono:

- JDK 17 o successivo
- Android SDK con la piattaforma 37. Il percorso va in `ANDROID_HOME` oppure in `local.properties` (`sdk.dir=…`)

Gradle si scarica da solo tramite il wrapper, che ne verifica il checksum.

```bash
./gradlew assembleRelease
```

Su Windows il comando è `.\gradlew assembleRelease`.

L'APK è in `app/build/outputs/apk/release/app-release-unsigned.apk`. **Non è firmato**, quindi non si può installare così com'è: la firma la mette F-Droid. Per provare l'app su un telefono o un emulatore collegato:

```bash
./gradlew installDebug
```

### Build riproducibile

A parità di sorgenti l'APK è identico byte per byte. Per questo:

- `versionCode` e `versionName` sono valori letterali in `app/build.gradle.kts`
- le versioni delle dipendenze sono fisse, in `gradle/libs.versions.toml`
- nell'APK non entrano hash git (`vcsInfo`), elenco delle dipendenze cifrato (`dependenciesInfo`) né baseline profile

### Pubblicare una versione

1. Aggiornare `versionCode` e `versionName` in `app/build.gradle.kts`.
2. Aggiungere `changelogs/<versionCode>.txt` in ogni lingua di `fastlane/metadata/android/`.
3. Creare il tag git `v<versionName>`, per esempio `v1.0.0`. F-Droid trova le nuove versioni dai tag.

`metadata/io.github.ale_cyber_hub.chetiempofa.yml` è la bozza per la prima merge request su [fdroiddata](https://gitlab.com/fdroid/fdroiddata).

## Struttura

Un solo modulo, `app`, con MVVM e dependency injection manuale (`AppContainer`):

| Package | Contenuto |
|---|---|
| `data.remote` | Client delle API Open-Meteo |
| `data.local` | Impostazioni, preferiti e cache |
| `data.location` | Posizione GPS |
| `data.repository` | Uniscono rete e dati locali |
| `domain` | Modelli, codici meteo WMO, confine della Campania |
| `ui` | Schermate Compose, una per package, con il loro ViewModel |

Tutti i testi sono in `app/src/main/res/values/strings.xml`.

## Privacy

L'app contatta solo Open-Meteo, per le previsioni e per la ricerca dei comuni. La posizione viene arrotondata a circa 1 km prima di essere inviata e resta fuori dai backup di Android. Nelle impostazioni si possono indicare i propri server, purché `https`.

## Dipendenze

Librerie incluse nell'app, comprese quelle portate dalle altre:

| Libreria | Licenza |
|---|---|
| AndroidX: Activity, Compose, Material 3, Lifecycle, Navigation, DataStore e librerie collegate | Apache-2.0 |
| Protocol Buffers, incluso in AndroidX DataStore | BSD-3-Clause |
| Kotlin standard library, JetBrains Annotations | Apache-2.0 |
| kotlinx.coroutines | Apache-2.0 |
| kotlinx.serialization | Apache-2.0 |
| OkHttp e Okio | Apache-2.0 |
| Public Suffix List, inclusa in OkHttp | MPL-2.0 |
| JSpecify | Apache-2.0 |
| Guava ListenableFuture | Apache-2.0 |

Solo per compilare: Gradle, Android Gradle Plugin e i plugin di Kotlin (tutti Apache-2.0).

L'elenco completo con le versioni:

```bash
./gradlew :app:dependencies --configuration releaseRuntimeClasspath
```

## Dati

- Meteo e ricerca dei comuni: [Open-Meteo.com](https://open-meteo.com/), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). La ricerca usa i nomi di [GeoNames](https://www.geonames.org/)
- Confine della Campania: [ISTAT](https://www.istat.it/), CC BY, tramite [openpolis/geojson-italy](https://github.com/openpolis/geojson-italy), semplificato

## Licenza

Copyright (C) 2026 ale-cyber-hub

Programma libero con licenza **GNU General Public License versione 3 o successiva** (`GPL-3.0-or-later`). Il testo è in [LICENSE](LICENSE). Le icone sono originali e hanno la stessa licenza.
