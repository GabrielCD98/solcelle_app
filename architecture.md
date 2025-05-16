
# ARCHITECTURE.md

## 1. Formål og målgruppe
Dette dokumentet er tiltenkt for utviklere som skal **videreutvikle appen**, **sette seg inn i den** og **videreføre kodestil- og arkitekturpraksis**. Her beskrives:
- Hvordan prosjektet er strukturert
- Hvilke teknologier og rammeverk som benyttes
- Arkitekturvalg og prinsipper for drift, vedlikehold og videreutvikling

---

## 2. Plattform & API-nivå
- **Android SDK target 35 (Android 13)**
- **minSdk 26** for bred enhetstøtte
- **Begrunnelse:** API 35 gir tilgang til nyeste Jetpack-funksjoner (Compose, Material 3) samtidig som vi beholder dekning for de fleste brukere.
    API-nivå på 24 var ønsket, men lot seg ikke gjøre grunnet behov for visse funksjoner som krevde API-nivå 26.

---

## 3. Overordnet arkitektur
Applikasjonen følger en **lagdelt MVVM-arkitektur** med **Unidirectional Data Flow (UDF)**:

```text
UI (Compose)
  ↓ StateFlow
ViewModel
  ↓ Repository
DataSource (Ktor)
```

---


## 4. Objekt-orienterte prinsipper
- Lav kobling: Hver komponent kjenner kun sine nærmeste avhengigheter.
- Høy kohesjon: Klasser/pakker har klart avgrensede ansvar.

---

## 5. Pakke- og modulstruktur

```text
no.uio.ifi.in2000.team5/
├── data/               ← alle datakilder og repos
│   ├── frost/          – FrostRepo, FrostDataSource
│   ├── remote/         – Ktor-klienter (PvgisApi, NominatimApi…)
│   └── repository/     – PanelRepository, PriceRepository, SavingsRepository
│
├── model/              ← alle datamodeller
│   ├── Roof.kt
│   ├── SolarPanel.kt
│   ├── Profile.kt
│   └── …               (andre response- og domene-klasser)
│
├── ui/                 ← all UI-kode delt på features
│   ├── theme/          – Color.kt, Type.kt, Theme.kt
│   ├── search/         – SearchScreenAddress.kt, SearchViewModel.kt, autofill
│   ├── home/           – HomeProfileScreen.kt, WeatherDataScreen.kt, GuideScreen.kt
│   ├── frost/          – FrostViewModel.kt, WeatherCard.kt, MonthlyAverageTable.kt
│   ├── calculation/    – CalculationViewModel.kt, ProductionCard.kt
│   ├── profile/        – ProfileListScreen.kt
│   └── screens/        – samles under én mappe for hovedskjermer
│       └── main/
│           ├── MainScreenWithMap.kt
│           ├── common/   – RoofMenuSlideBar.kt, SegmentedBottomBar.kt
│           └── overlays/ – PanelMenuOverlay.kt, WeatherMenuOverlay.kt
│
├── utility/            ← hjelpeklasser/utregninger
│   └── calculations/   – SolarCalc.kt, NumberOfSolarPanels.kt, CostAnalysis.kt
│
└── MainActivity.kt     ← NavHost og generell oppstart
```

---

## 6. Teknologistack
- **UI**: Jetpack Compose, Material 3
- **Asynkront**: Kotlin Coroutines + StateFlow
- **Nettverk**: Ktor Client (core, Android, auth, serialization)
- **Kart & søk**: Mapbox Maps SDK, Mapbox Search SDK
- **Testing**: JUnit 5, MockK

---

## 7. Navigasjon
Bruker `androidx.navigation.compose` med rutemønster:
- `SearchScreenAddress`
- `map/{lat}/{lng}/{city}`
- `map/{lat}/{lng}/{city}/{profileName}`
- `homeProfileScreen/{profileName}`
- `WeatherScreen`
- `profilesList`

---

## 8. Data- og kontrollflyt
1. **Bruker → UI** (Compose)
2. **UI → ViewModel** (`viewModel()` + StateFlow)
3. **ViewModel → Repository** (API-kall)
4. **Repository → DataSource** (Ktor)
5. **Svar → ViewModel → UI** (StateFlow → Compose re‐render)

---

## 9. Arkitekturvalg & designmønstre
- **MVVM**: Tydelig ansvarsdeling og testbarhet
- **UDF**: Enkel sporing, deterministisk tilstandsflyt
- **Repository-pattern**: Abstraksjon av datakilder
- **Dependency Injection**: via `by viewModels()` i Composables (ingen ekstern DI-rammeverk)

---

## 10. Vedlikehold og videreutvikling
- Nye UI-funksjoner legges under `ui`
- Nye API-endepunkter legges under `data`
- Følg eksisterende pakke- og navnekonvensjoner

---

## 10. Arkitekturskisse

```mermaid
flowchart TD
    %% Brukergrensesnitt / Skjermbilder
    Bruker((Bruker))
    subgraph Compose_UI
        SearchScreen["SearchScreenAddress"]
        MainScreen["MainScreenWithMap"]
        ProfileListScreen
        HomeProfileScreen
        WeatherDataScreen
    end

    %% ViewModels (forenklet for oversikt)
    SearchVM["SearchViewModel"]
    MapVM["RoofViewModel"]
    CalcVM["CalculationViewModel"]
    ProfileVM["ProfileViewModel"]
    FrostVM["FrostViewModel"]

    %% Repositories og datalag
    subgraph DataRepos
        ProfilesRepo["ProfilesRepository (SharedPrefs)"]
        LocationForecastRepo["LocationForecastRepository"]
        FrostRepo
        PanelRepo
        SavingsRepo
        SolarCalcRepo["SolarCalculationRepository"]
    end

    %% Kalkulasjon og utils
    subgraph Kalkulasjon
        SolarCalc["SolarCalc"]
        GridPanelFitter
        CostAnalysis
    end

    %% Eksterne APIer
    subgraph Eksterne_APIer
        NominatimAPI
        MapboxAPI
        LocationForecastAPI
        FrostAPI
        PVGIS_API
        PriceAPI
    end

    %% Lokal lagring
    SharedPreferences

    %% Datamodeller
    subgraph Datamodeller
        Profile
        Roof
        SolarPanel
        WeatherData
        Savings
        HourlyProduction
    end

    %% Flyt mellom komponenter

    %% UI flyt
    Bruker --> SearchScreen
    SearchScreen --> SearchVM
    SearchVM --> NominatimAPI
    SearchScreen --> MainScreen
    MainScreen --> MapVM
    MainScreen --> CalcVM
    MainScreen --> MapboxAPI
    MainScreen --> PanelRepo
    MainScreen --> SolarCalc
    MainScreen --> ProfileVM
    MainScreen --> ProfileListScreen
    ProfileListScreen --> ProfileVM
    ProfileListScreen --> HomeProfileScreen
    HomeProfileScreen --> ProfileVM
    HomeProfileScreen --> FrostVM
    HomeProfileScreen --> WeatherDataScreen
    HomeProfileScreen --> SavingsRepo
    HomeProfileScreen --> SolarCalcRepo
    WeatherDataScreen --> FrostVM
    WeatherDataScreen --> WeatherData

    %% ViewModels til Repositories
    SearchVM --> ProfilesRepo
    ProfileVM --> ProfilesRepo
    FrostVM --> FrostRepo
    CalcVM --> SolarCalcRepo
    CalcVM --> LocationForecastRepo
    CalcVM --> SavingsRepo
    CalcVM --> PanelRepo
    SearchVM --> MapboxAPI
    MapVM --> Roof
    

    %% Repos til API/Lagring
    ProfilesRepo --> SharedPreferences
    FrostRepo --> FrostAPI
    LocationForecastRepo --> LocationForecastAPI
    SolarCalcRepo --> PVGIS_API
    SavingsRepo --> PriceAPI
    PanelRepo --> SolarPanel

    %% Kalkulasjon
    SolarCalcRepo --> SolarCalc
    SolarCalc --> GridPanelFitter
    SavingsRepo --> CostAnalysis

    %% Modellflyt
    ProfilesRepo --> Profile
    FrostRepo --> WeatherData
    LocationForecastRepo --> HourlyProduction
    SolarCalcRepo --> HourlyProduction
    SavingsRepo --> Savings
    PanelRepo --> SolarPanel
    MainScreen --> MapboxAPI
    Profile --> Roof
```
