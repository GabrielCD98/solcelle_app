# $olRik

SolRik er en Android-app som hjelper folk i Norge å finne ut om det lønner seg å installere solcellepaneler på boligen sin. Appen lar deg:

- Velg én eller flere takflater direkte på kartet
- Beregn plassering og antall solcellepaneler for valgte takflater
- Juster antall paneler og se estimert energiproduksjon i sanntid
- Lagre og administrer profiler med ulike paneloppsett
- Vis økonomisk lønnsomhet og sparepotensial for hver profil
- Hent historiske værdata og prognoser for valgt lokasjon

***

## Innholdsfortegnelse

1. [Avhengigheter](#1-avhengigheter)  
2. [Biblioteker](#2-biblioteker)  
3. [Bygge appen](#3-bygge-appen)  
4. [Installer applikasjonen](#4-installer-applikasjonen)  
5. [Starte applikasjon](#5-starte-applikasjon)  
6. [Navigere i appen](#6-navigere-i-appen)  
7. [Miljøvariabler og konfigurasjon](#7-miljøvariabler-og-konfigurasjon)  
8. [Testplan](#8-testplan)

***

## 1. Avhengigheter
- **Internettilgang** (`INTERNET`) for å hente kart- og værdata
- **Mapbox SDK**: krever at du har gyldig `MAPBOX_TOKEN` i `local.properties` eller som miljøvariabel
- **Gradle Wrapper** (via `./gradlew`)
- **JDK 11**, **Android SDK** (minSdk 26, targetSdk 35)


## 2. Biblioteker

- **Jetpack Compose** (UI-rammeverk)
- **Navigation Compose** (intern navigasjon)
- **Mapbox Search & Maps SDK** (kartvisning og adresseautofullfør)
- **Chris Banes’ Haze** (blur-effekter på bakgrunnsbilder i Compose)
- **Kotlin Coroutines & Flow** (asynkron dataflyt)
- **Solar Positioning** (beregner solens posisjon basert på tidspunkt og sted)
- **JTS Core** (Java-bibliotek for behandling av romlig geometri som punkter, linjer og polygoner)
- **Ktor Client** (bibliotek for HTTP-kommunikasjon med eksterne API-er)
- **MockWebServer, MockK & kotlinx-coroutines-test** (testing av API- og asynkron logikk)

***

## 3. Bygge appen
**Verktøy og forutsetnigner**
- Operativsystem: Windows, macOS eller Linux med minst 8 GB RAM.
- Android Studio
- JDK: Java 11
- Android SDK
    - compileSdkVersion 35
    - minSdkVersion 26
    - targetSdkVersion 35

**Kommando**
- cd team-5
- ./gradlew build

***

## 4. Installer applikasjonen
På en fysisk enhet eller emulator kjør:
    ./gradlew installDebug
Signering
Debug-APK signeres automatisk med Android Studio sitt debug sitt debug-sertifikat.

***

## 5. Starte applikasjon
**Standard Launcher-Activity**
Appen deklarerer **MainActivity** som **MAIN/LAUNCHER** i **AndroidManifest.xml**, så du kan også starte den med:
 adb shell am start -n "no.uio.ifi.in2000.team5/.MainActivity"
**Launch-intents / dypkoblinger**
Ingen spesielle dypkoblinger er definert; all navigasjon håndteres internt via Jetpack Navigation Compose.

***

## 6. Navigere i appen
 1. Adresse-søkesiden åpnes først (søkboks + “Finn bolig”).

 2. Kartvisning uten profil → her kan du legge til en profil eller bare se kartet.

 3. Profil-liste (Vis mine hjem) – viser alle lagrede profiler.

 4. Hjem-skjerm for en valgt profil – oversikt over produksjon og økonomi.

 5. Værdata – trykk på sky-ikonet i bunn‐bar for å hente historiske data og prognoser.

 ### Appens navigasjons-graph (i MainActivity → NavHost) ser slik ut:

 | Rute                                     | Beskrivelse                                         |
 | ---------------------------------------- | --------------------------------------------------- |
 | `SearchScreenAddress`                    | Startsiden — søk etter adresse                      |
 | `map/{lat}/{lng}/{city}`                 | Kart uten profil                                    |
 | `map/{lat}/{lng}/{city}/{profileName}`   | Kart med profil                                     |
 | `homeProfileScreen/{profileName}/{city}` | Hjem‐skjerm for valgt profil (produksjon + økonomi) |
 | `WeatherScreen`                          | Værdata‐skjerm (historiske og prognoser)            |
 | `profilesList`                           | Liste over lagrede profiler                         |

 ***

## 7. Miljøvariabler og konfigurasjon

### Mapbox API-nøkkel

Appen bruker **Mapbox SDK** for kartvisning og adressematching. For å aktivere dette må du angi en gyldig API-token enten i `app/local.properties` eller som en miljøvariabel:

- **Lokal fil (`app/local.properties`):**

    ```
    MAPBOX_TOKEN=din_token
    ```

- **Eller via CLI:**

    ```
    export MAPBOX_TOKEN=din_token
    ```

Tokenen blir tilgjengelig i prosjektet via en Gradle-variabel definert i `build.gradle.kts`.


***

## 8. Testplan

**Enhetstester (Unit Tests)**
Kjør alle unit-tester for prosjektet:
 ./gradlew testDebugUnitTest

Hvis du heller vil kjøre alle tester for alle varianter:
 ./gradlew test

Testklasser ligger i app/src/test/java/no/uio/ifi/in2000/team5/

Viktige testfiler:
- ExampleUnitTest.kt (eksempelkasse)
- TestSolarCalc.kt (solposisjonsberegninger)
- TestCo2Repository.kt (Repository-logging)
- TestAsyncFrost.kt, TestLocationForecastApi.kt, TestGGeoAPI.kt, TestAPICall.kt, TestGeolocDS.kt, TestTempFrostv0.kt, TestPvgisApi.kt (nettverks-APIer og datastrøm)

Rapport genereres i app/build/reports/tests/testDebugUnitTest/index.html

***

## Bidra til prosjektet

Hvis du finner feil eller har forslag til forbedringer, er du hjertelig velkommen til å opprette issues eller pull requests.

Takk for at du bidrar!
