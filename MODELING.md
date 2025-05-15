# Diagrams
This document presents diagrams for the main use cases of the Solar app.

## Sequence Diagrams
This part presents sequence diagrams for the main use cases of the Solar app.

### Sequence Diagram for showing FROST weather data
```mermaid
sequenceDiagram
    participant User
    participant UI as WeatherDataScreen
    participant VM as FrostViewModel
    participant Mapper as V0WeatherMapper
    participant WeatherRepo as WeatherRepo
    participant Repo as FrostRepo
    participant GeoLoc as GeoLocDataSource
    participant DataSrc as FrostDataSource
    participant FrostAPI as Frost API
    participant ExternalGeoAPI as Geo API

    User->>UI: Enter location and tap “Load”
    UI->>VM: setLoc(location)
    UI->>VM: getWeatherData()
    activate VM

    VM->>Repo: getWeatherByAddress(location)
    activate Repo
    Repo->>GeoLoc: fetchByAddress(location)
    activate GeoLoc
    GeoLoc->>ExternalGeoAPI: Geocode request
    alt Geocoding success
        ExternalGeoAPI-->>GeoLoc: AddressLocation
        GeoLoc-->>Repo: AddressLocation
    else Geocoding fails
        ExternalGeoAPI-->>GeoLoc: Error
        GeoLoc-->>Repo: throw GeocodeException
    end
    deactivate GeoLoc

    alt no exception
        Repo->>DataSrc: fetchByCoords(lat, lon)
        activate DataSrc
        DataSrc->>FrostAPI: GET /obs…&time=latest
        alt Response has data
            FrostAPI-->>DataSrc: AddressFrostResponse
            DataSrc-->>Repo: AddressFrostResponse
        else Empty or error
            FrostAPI-->>DataSrc: EmptyResponse/Error
            DataSrc-->>Repo: throw DataFetchException
        end
        deactivate DataSrc

        Repo-->>Repo: filter observations (qualityCode == 0)
        alt filtered list non-empty
            Repo-->>VM: List<TSeries>
        else no valid observations
            Repo-->>VM: throw NoDataException
        end
        deactivate Repo

        VM->>Repo: getMeanTemp(location)
        activate Repo
        Repo->>GeoLoc: fetchByAddress(location)
        activate GeoLoc
        GeoLoc-->>Repo: AddressLocation
        deactivate GeoLoc

        Repo->>DataSrc: findNearestTempStationId(lat, lon)
        activate DataSrc
        DataSrc->>FrostAPI: GET /sources/v0.jsonld?nearest…
        alt Station found
            FrostAPI-->>DataSrc: V0SourceListResponse
            DataSrc-->>Repo: V0SourceListResponse
            Repo->>DataSrc: fetchMeanTemp(stationId)
            DataSrc->>FrostAPI: GET /observations/v0.jsonld?sources=…
            FrostAPI-->>DataSrc: V0ObservationResponse
            DataSrc-->>Repo: V0ObservationResponse
        else no station
            FrostAPI-->>DataSrc: empty sources
            DataSrc-->>Repo: throw StationNotFoundException
        end
        deactivate DataSrc

        Repo->>Mapper: mapV0ResponseToWeatherData(v0Response)
        activate Mapper
        Mapper-->>Repo: List<WeatherData>
        deactivate Mapper

        Repo-->>VM: meanTempData List<WeatherData>
        deactivate Repo

        VM->>Repo: getMeanCloud(location)
        activate Repo
        Repo->>GeoLoc: fetchByAddress(location)
        activate GeoLoc
        GeoLoc-->>Repo: AddressLocation
        deactivate GeoLoc

        Repo->>DataSrc: fetchMeanCloudArea(lat, lon)
        activate DataSrc
        DataSrc->>FrostAPI: GET /obs…elementids=mean(cloud_area_fraction)
        FrostAPI-->>DataSrc: AddressFrostResponse
        DataSrc-->>Repo: AddressFrostResponse
        deactivate DataSrc

        Repo->>WeatherRepo: getMonthlyData(cloudData)
        activate WeatherRepo
        WeatherRepo-->>Repo: List<MonthlyData>
        deactivate WeatherRepo

        Repo-->>VM: meanCloud List<MonthlyData>
        deactivate Repo

        VM->>Repo: getMeanSnow(location)
        activate Repo
        Repo->>GeoLoc: fetchByAddress(location)
        activate GeoLoc
        GeoLoc-->>Repo: AddressLocation
        deactivate GeoLoc

        Repo->>DataSrc: fetchSnowThickness(lat, lon)
        activate DataSrc
        DataSrc->>FrostAPI: GET /obs…elementids=surface_snow_thickness
        FrostAPI-->>DataSrc: AddressFrostResponse
        DataSrc-->>Repo: AddressFrostResponse
        deactivate DataSrc

        Repo->>WeatherRepo: getMonthlyData(snowData)
        activate WeatherRepo
        WeatherRepo-->>Repo: List<MonthlyData>
        deactivate WeatherRepo

        Repo-->>VM: meanSnow List<MonthlyData>
        deactivate Repo

        VM-->>UI: update UI state (data, meanTemps, meanCloud, meanSnow)
    else exception occurred
        Repo-->>VM: onError(exception)
    end
    deactivate VM

    UI-->>User: render weather cards and tables or show error message
```

[//]: # (Mathias needs to approve)
### Sequence Diagram for showing energyproduction(electricity?) data
```mermaid
sequenceDiagram
    participant User
    participant UI as HomeProfileScreen
    participant VM as CalculationViewModel
    participant ProfilesRepo as ProfilesRepository
    participant PanelRepo as PanelRepository
    participant PanelSel as PanelSelection
    participant PanelTypes as SolarPanelTypes
    participant Profile as Profile
    participant Panel as SolarPanel
    participant PvgisApi as PvgisApi
    participant ForecastRepo as LocationForecastRepository
    participant SolarCalcRepo as SolarCalculationRepository
    participant SunLogger as SolarPositionLogger

    User->>UI: Select profile and tap “Last inn”
    UI->>VM: calculatePerRoof(profileName)
    activate VM

    alt profiles found
        VM->>ProfilesRepo: loadProfiles(context)
        activate ProfilesRepo
        ProfilesRepo-->>VM: List~Profile~
        deactivate ProfilesRepo
        VM-->>VM: select Profile by name
    else no profiles
        VM->>ProfilesRepo: loadProfiles(context)
        activate ProfilesRepo
        ProfilesRepo-->>VM: []
        deactivate ProfilesRepo
        VM-->>UI: showError("No profiles found")
    end

    alt panels found
        VM->>PanelRepo: loadPanels()
        activate PanelRepo
        PanelRepo-->>VM: List~SolarPanel~
        deactivate PanelRepo
        VM-->>VM: select SolarPanel for profile
        VM-->>VM: optionally apply PanelSelection and SolarPanelTypes
    else no panels
        VM->>PanelRepo: loadPanels()
        activate PanelRepo
        PanelRepo-->>VM: []
        deactivate PanelRepo
        VM-->>UI: showError("No panels available")
    end

    alt PVGIS OK
        VM->>PvgisApi: fetchSolarData(lat, lon, startYear, endYear)
        activate PvgisApi
        PvgisApi-->>VM: PVGIS JSON data
        deactivate PvgisApi
    else PVGIS error
        VM->>PvgisApi: fetchSolarData(lat, lon, startYear, endYear)
        activate PvgisApi
        PvgisApi-->>VM: error
        deactivate PvgisApi
        VM-->>UI: showError("Failed to fetch solar data")
    end

    alt forecast available
        VM->>SolarCalcRepo: fetchHourlyForecastWithSun(lat, lon, pvgisJson)
        activate SolarCalcRepo
        SolarCalcRepo->>ForecastRepo: getHourlyForecast(lat, lon)
        activate ForecastRepo
        ForecastRepo-->>SolarCalcRepo: List~HourlyForecast~
        deactivate ForecastRepo
        SolarCalcRepo->>SolarCalcRepo: map PVGIS + forecast → List~HourlyForecastWithSun~
        SolarCalcRepo->>SunLogger: getAzimuth(timeIso, lat, lon)
        SunLogger-->>SolarCalcRepo: azimuthDegrees
        SolarCalcRepo-->>VM: List~HourlyForecastWithSun~
        deactivate SolarCalcRepo
    else no forecast
        VM->>SolarCalcRepo: fetchHourlyForecastWithSun(lat, lon, pvgisJson)
        activate SolarCalcRepo
        SolarCalcRepo-->>VM: []
        deactivate SolarCalcRepo
        VM-->>UI: showError("No forecast data")
    end

    VM->>SolarCalcRepo: calculateHourlyProductionList(forecastWithSun, roof, panel, snowFraction, lat, lon)
    activate SolarCalcRepo
    SolarCalcRepo-->>VM: List~HourlyProduction~
    deactivate SolarCalcRepo

    VM-->>VM: aggregate production per day and year
    VM-->>UI: update state (hourlyProductionList, nextHour, restOfDay, etc.)
    deactivate VM

    UI-->>User: Display production forecast and optimal tilt correction
```

### Sequence Diagram for search address and map
```mermaid
sequenceDiagram
    participant User
    participant SearchScreen as SearchScreenAddress
    participant SearchVM as SearchViewModel
    participant AutofillAPI as AddressAutofill
    participant NavCtrl as NavController
    participant MainScreen as MainScreenWithMap

    participant MapComponent as MapWithPolygonClick2
    participant RoofVM as RoofViewModel

    

    %% Search flow %%
    User->>SearchScreen: Types address into text field
    SearchScreen->>SearchVM: onQueryChange(queryText)
    SearchVM->>AutofillAPI: suggestions(Query.create(queryText))
    AutofillAPI-->>SearchVM: list of AddressAutofillSuggestion
    SearchVM-->>SearchScreen: updates `suggestions`
    User->>SearchScreen: Selects a suggestion
    SearchScreen->>SearchVM: onSuggestionSelect(suggestion)
    SearchVM->>AutofillAPI: select(suggestion)
    AutofillAPI-->>SearchVM: sets SelectedPlace2
    SearchVM-->>SearchScreen: sets `selectedPlace`
    SearchScreen->>SearchScreen: “Find Home” button becomes enabled

    %% Navigation to map %%
    User->>SearchScreen: Clicks “Find Home”
    SearchScreen->>NavCtrl: navigate("map/${lat}/${lng}/${city}")
    SearchVM->>SearchVM: resetSearchVM()
    NavCtrl->>MainScreen: MainScreenWithMap(lat, lng, city)

    %% Map view and interaction %%
    MainScreen->>MapComponent: MapWithPolygonClick2(lat, lng, selectedRoofIds)
    User->>MapComponent: Clicks on a roof polygon
    MapComponent->>RoofVM: toggleRoof(roof)
    RoofVM-->>MapComponent: updates `roofMap` state
    MapComponent->>MapComponent: updates polygon style on the map
```   


## Class Diagrams
This part presents class diagrams for the main use cases of the Solar app.

### Class Diagram for the weather data
```mermaid
%%{init:{
  "flowchart": {
    "useMaxWidth": false,
    "htmlLabels":false
  }
}}%%
classDiagram
    %% UI layer
    class WeatherDataScreen {
      +setLoc(location: String)
      +getWeatherData(): Unit
      +render(data: List~TSeries~, meanTemps: List~WeatherData~, meanCloud: List~MonthlyData~, meanSnow: List~MonthlyData~)
    }

    %% ViewModel layer
    class FrostViewModel {
      -frostRepo: FrostRepo
      -weatherRepo: WeatherRepo
      +setLoc(location: String)
      +getWeatherData(): Unit
      +meanTempData: List~WeatherData~
      +meanCloudData: List~MonthlyData~
      +meanSnowData: List~MonthlyData~
    }

    %% Repository layer
    class FrostRepo {
      -geoLoc: GeoLocDataSource
      -dataSrc: FrostDataSource
      -mapper: V0WeatherMapper
      -weatherRepo: WeatherRepo
      +getWeatherByAddress(loc: String): List~TSeries~
      +getMeanTemp(loc: String): List~WeatherData~
      +getMeanCloud(loc: String): List~MonthlyData~
      +getMeanSnow(loc: String): List~MonthlyData~
    }

    class WeatherRepo {
      +getMonthlyData(weatherData: List~WeatherData~): List~MonthlyData~
    }

    %% Data sources & mappers
    class GeoLocDataSource {
      +fetchByAddress(location: String): AddressLocation
    }
    class FrostDataSource {
      +fetchByCoords(lat: Double, lon: Double): AddressFrostResponse
      +fetchMeanTemp(stationId: String): V0ObservationResponse
      +fetchMeanCloudArea(lat: Double, lon: Double): AddressFrostResponse
      +fetchSnowThickness(lat: Double, lon: Double): AddressFrostResponse
    }
    class V0WeatherMapper {
      +mapV0ResponseToWeatherData(resp: V0ObservationResponse): List~WeatherData~
    }
    class APIResponseConverted {
      +mapFrostResponseToWeatherData(response: AddressFrostResponse, type: String): List~WeatherData~
    }

    %% External APIs
    class FrostAPI {
      <<interface>>
      +getObservations(coords: Coordinates, time: String): AddressFrostResponse
      +getSources(lat: Double, lon: Double): V0SourceListResponse
      +getObservationsBySource(sourceId: String): V0ObservationResponse
    }
    class ExternalGeoAPI {
      <<interface>>
      +geocode(address: String): AddressLocation
    }

    %% Domain models
    class AddressFrostResponse {
      +data: Data
    }
    class Data {
      +tstype: String
      +tseries: List~TSeries~
    }
    class TSeries {
      +header: Header
      +observations: List~Observation~?
    }
    class Observation {
      +time: String
      +body: Body
    }
    class Body {
      +qualitycode: String
      +value: String
    }

    class V0ObservationResponse {
      +data: List~V0Series~
    }
    class V0Series {
      +sourceId: String
      +referenceTime: String
      +observations: List~V0Observation~
    }
    class V0Observation {
      +elementId: String
      +value: Double
      +unit: String
      +timeOffset: String
      +timeResolution: String
      +qualityCode: Int?
    }
    class V0SourceListResponse {
      +data: List~V0Source~
    }
    class V0Source {
      +id: String
    }

    class WeatherData {
      +date: LocalDate
      +value: Double
    }
    class MonthlyData {
      +month: String
      +sum: Double
      +count: Int
    }
    class AggregatedWeatherData {
      +temperatureAverages: List~MonthlyData~
      +cloudAverages: List~MonthlyData~
      +snowAverages: List~MonthlyData~
    }

    %% Associations
    WeatherDataScreen --> FrostViewModel
    FrostViewModel --> FrostRepo
    FrostViewModel --> WeatherRepo
    FrostRepo --> GeoLocDataSource
    FrostRepo --> FrostDataSource
    FrostRepo --> V0WeatherMapper
    FrostRepo --> WeatherRepo
    FrostDataSource --> FrostAPI
    GeoLocDataSource --> ExternalGeoAPI

    AddressFrostResponse --> Data
    Data --> TSeries
    TSeries --> Observation
    Observation --> Body

    V0ObservationResponse --> V0Series
    V0Series --> V0Observation
    V0SourceListResponse --> V0Source
```

### Class Diagram for the energy production data
```mermaid
%%{init:{
  "flowchart": {
    "useMaxWidth": false,
    "htmlLabels":false
  }
}}%%
classDiagram
    %% UI layer
    class HomeProfileScreen {
      +calculatePerRoof(profileName: String): Unit
    }

    %% ViewModel layer
    class CalculationViewModel {
      - profilesRepo: ProfilesRepository
      - panelRepo: PanelRepository
      - pvgisApi: PvgisApi
      - solarCalcRepo: SolarCalculationRepository
      - sunLogger: SolarPositionLogger
      + calculatePerRoof(profileName: String): Unit
      + hourlyProductionList: List~HourlyProduction~
      + nextHourProduction: HourlyProduction
      + restOfDayProduction: Double
    }

    %% Domain model classes
    class Profile {
      +name: String
      +latitude: Double
      +longitude: Double
      +roofTilt: Double
      +roofAzimuth: Double
      +roofArea: Double
    }
    class SolarPanel {
      +id: String
      +type: SolarPanelTypes
      +peakPowerW: Double
      +areaM2: Double
      +efficiency: Double
    }
    class SolarPanelTypes {
      <<enumeration>>
      +MONO_CRYSTALLINE
      +POLY_CRYSTALLINE
      +THIN_FILM
    }
    class PanelSelection {
      +selectedType: SolarPanelTypes
      +applySelection(panels: List~SolarPanel~): SolarPanel
    }

    %% Repository / API layer
    class ProfilesRepository {
      +loadProfiles(context: Context): List~Profile~
    }
    class PanelRepository {
      +loadPanels(): List~SolarPanel~
    }
    class PvgisApi {
      +fetchSolarData(lat: Double, lon: Double, startYear: Int, endYear: Int): JSONObject
    }
    class LocationForecastRepository {
      +getHourlyForecast(lat: Double, lon: Double): List~HourlyForecast~
    }
    class SolarCalculationRepository {
      +fetchHourlyForecastWithSun(lat: Double, lon: Double, pvgisJson: JSONObject): List~HourlyForecastWithSun~
      +calculateHourlyProductionList(
          forecastWithSun: List~HourlyForecastWithSun~, 
          roofTilt: Double, 
          panel: SolarPanel, 
          snowFraction: Double, 
          lat: Double, 
          lon: Double
        ): List~HourlyProduction~
    }
    class SolarPositionLogger {
      +getAzimuth(timeIso: String, lat: Double, lon: Double): Double
      +getAltitude(timeIso: String, lat: Double, lon: Double): Double
    }
    class SunPosition {
      +calculate(timeIso: String, lat: Double, lon: Double): (altitudeDeg: Double, azimuthDeg: Double)
    }

    %% Data transfer / domain classes
    class HourlyForecast {
      +timeIso: String
      +temperatureC: Double
      +cloudFraction: Double
    }
    class HourlyForecastWithSun {
      +forecast: HourlyForecast
      +sunAltitudeDeg: Double
      +sunAzimuthDeg: Double
      +dniIrradiance: Double
    }
    class HourlyProduction {
      +timeIso: String
      +energyWh: Double
    }

    %% Associations
    HomeProfileScreen --> CalculationViewModel
    CalculationViewModel --> ProfilesRepository
    CalculationViewModel --> PanelRepository
    CalculationViewModel --> PvgisApi
    CalculationViewModel --> SolarCalculationRepository
    CalculationViewModel --> SolarPositionLogger

    CalculationViewModel --> Profile
    CalculationViewModel --> SolarPanel
    CalculationViewModel --> HourlyForecastWithSun
    CalculationViewModel --> HourlyProduction

    ProfilesRepository --> Profile
    PanelRepository --> SolarPanel
    PanelSelection --> SolarPanel
    SolarCalculationRepository --> LocationForecastRepository
    SolarCalculationRepository --> SolarPositionLogger
    SolarPositionLogger --> SunPosition
```

### Class diagram for the address search
```mermaid
%%{init:{
  "flowchart": {
    "useMaxWidth": false,
    "htmlLabels":false
  }
}}%%
classDiagram
direction TB
    class MainActivity {
	    +onCreate(savedInstanceState: Bundle)
    }

    class SearchViewModel {
	    - addressAutofill: AddressAutofill
	    - _query: MutableStateFlow
	    + query: StateFlow
	    + suggestions: List
	    + selectedPlace2: LocationInfo?
	    + onQueryChange(queryText: String) : Unit
	    + onSuggestionSelect(suggestion: AddressAutofillSuggestion) : Unit
	    + resetSearchVM() : Unit
    }

    class RoofViewModel {
	    - _roofMap: MutableStateMap
	    + roofMap: Map
	    + toggleRoof(roof: Roof) : Unit
	    + loadProfile(profile: Profile) : Unit
    }

    class LocationInfo {
	    + addressName: String
	    + latitude: Double
	    + longitude: Double
	    + city: String
	    + postalCode: String
    }

    class Roof {
	    + fid: Int
	    + slopeMean: Double
	    + directionMean: Double
	    + suitability: Double
	    + coordPairs: List~
	    + panelMaxCount: Int
	    + area: Double
    }

    class AddressAutofillSuggestion {
	    + name: String
	    + formattedAddress: String
	    + coordinate: Point?
    }

    class Profile {
	    + name: String
	    + panelType: SolarPanel
	    + roofs: List
	    + latitude: Double
	    + longitude: Double
	    + city: String
    }

    MainActivity --> SearchViewModel
    MainActivity --> RoofViewModel
    SearchViewModel --> AddressAutofillSuggestion
    SearchViewModel --> LocationInfo
    RoofViewModel --> Profile
    RoofViewModel --> Roof


```
## Activity Diagram
```mermaid
%%{init:{
  "flowchart": {
    "useMaxWidth": false,
    "htmlLabels":false
  }
}}%%
flowchart LR
    %% Start
    Start((Start))
    Start --> OpenApp[Åpne app]
    OpenApp --> SearchScreen[Adresse-søk]
    SearchScreen --> InputAddress[Angi adresse og velg resultat]
    InputAddress -->|Sjekk profil| MapView{Finnes profil?}

    %% Kartvisning
    MapView -->|Nei| MapNoProf[Vis kart uten profil]
    MapView -->|Ja| MapWithProf[Vis kart med profil]

    subgraph Map uten profil
        MapNoProf --> SelectRoofTak[Velg takflate]
        MapNoProf --> WeatherIcon[Trykk værikon]
        MapNoProf --> NewSearchNav[Trykk ny søk]
        MapNoProf --> HomeIcon[Trykk hjem-ikon]
    end

    subgraph Map med profil
        MapWithProf --> SelectRoofTak2[Velg takflate]
        MapWithProf --> WeatherIcon2[Trykk værikon]
        MapWithProf --> NewSearchNav2[Trykk ny søk]
        MapWithProf --> HomeProfileNav[Trykk hjem-profil ikon]
    end

    %% Panelmeny (gjenbrukt)
    PanelOverlayStart([Panelmeny åpen])
    SelectRoofTak --> PanelOverlayStart
    SelectRoofTak2 --> PanelOverlayStart

    PanelOverlayStart --> EnterName[Skriv profilnavn]
    EnterName --> SelectType[Velg paneltype]
    SelectType --> SelectCount[Velg antall panel]
    SelectCount --> ActionBtns{Hva vil du gjøre?}
    ActionBtns -->|Lagre profil| SaveProfile[Lagre profil]
    ActionBtns -->|Til profiler| GoProfiles[Gå til profil-liste]
    ActionBtns -->|Se vær| GoWeather[Gå til værmeny]
    ActionBtns -->|Lukk| ClosePanel[Lukk panelmeny]
    SaveProfile --> PanelOverlayStart
    GoProfiles --> ProfilListe
    GoWeather --> WeatherOverlayStart
    ClosePanel --> MapNoProf
    ClosePanel --> MapWithProf

    %% Værmeny (gjenbrukt)
    WeatherOverlayStart([Værmeny åpen])
    WeatherIcon --> WeatherOverlayStart
    WeatherIcon2 --> WeatherOverlayStart
    WeatherOverlayStart --> ShowTemp[Vis temperatur]
    ShowTemp --> ShowCloud[Vis skydekke]
    ShowCloud --> ShowSnow[Vis snødekke]
    ShowSnow --> WeatherActions{Hva vil du gjøre?}
    WeatherActions -->|Se panel| PanelOverlayStart
    WeatherActions -->|Lukk| CloseWeather[Lukk værmeny]
    CloseWeather --> MapNoProf
    CloseWeather --> MapWithProf

    %% Profil-liste
    ProfilListe[Profil-liste skjerm] -->|Velg profil| MapWithProf
    ProfilListe -->|Hjem profil| HomeProfile[Profil-hjem skjerm]
    ProfilListe -->|Ny søk| SearchScreen

    %% Profil-hjem skjermer
    HomeProfile --> SelectRoofProfHome[Bytt takprofil]
    HomeProfile --> ChangeArea[Bytt område]
    HomeProfile --> SelectRoofTakHome[Velg takflate]
    HomeProfile --> PanelOverlayStart
    HomeProfile --> WeatherOverlayStart
    HomeProfile --> ViewHousing[Se bolig - produksjonsdata]
    HomeProfile --> OpenSettings[Åpne innstillinger]
    HomeProfile --> NewSearchNavHome[Trykk ny søk]
    HomeProfile --> HomeIconHome[Trykk hjem-ikon]

    HomeIconHome --> Start
    SelectRoofProfHome --> HomeProfile
    ChangeArea --> HomeProfile
    SelectRoofTakHome --> HomeProfile
    ViewHousing --> HousingDetail[Vis produksjonsdata]
    HousingDetail --> HomeProfile
    OpenSettings --> HomeProfile
    NewSearchNavHome --> SearchScreen
```

## Use Case Diagram

##Activity Diagram
```mermaid
%%{init:{
  "flowchart": {
    "useMaxWidth": false,
    "htmlLabels":false
  }
}}%%
flowchart TD
  %% Søke- og panelflyt
  A([Start Søkeside]) --> B[Bruker skriver inn adresse]
  B --> B1[Laster adresseforslag…]
  B1 --> C{Finnes adressen?}
  C -- Nei --> D[Vis feilmelding og tilbake til søk]
  D --> B
  C -- Ja --> B2[Laster kart…]
  B2 --> E[Vis kart med huset]
  E --> F[Bruker klikker på panel]

  %% Felles steg før panel
  F --> G[Åpne panel-UI]

  %% Opprett ny profil
  subgraph Opprett_ny_profil["Opprett ny profil"]
    G --> H1[Skriv profilnavn]
    H1 --> H2[Velg takflater]
    H2 --> H3[Dra slider: antall solceller]
    H3 --> H4[Velg solcelletype]
    H4 --> H5[Trykk Lagre profil]
    H5 --> I1[Profil lagret → bekreftelse]
    I1 --> M[Gå til Lagrede profiler / ProfileListScreen]
  end

  %% Rediger eksisterende profil
  %% Start rediger når bruker trykker profil i liste
  M --> E1
  subgraph Rediger_eksisterende_profil["Rediger eksisterende profil"]
    E1[Prefyll profilnavn] --> E2[Juster takflater]
    E2 --> E3[Juster slider: antall solceller]
    E3 --> E4[Bytt solcelletype]
    E4 --> E5[Trykk Lagre endringer]
    E5 --> I2[Endringer lagret → bekreftelse]
    I2 --> M
    E1 --> J
  end

  %% Værdata fra panel
  G --> J[Laster værdata…]
  J --> K[Vis gjennomsnitts værdata]

  %% ProfileListScreen-flyt
  M --> O[Slett profil]
  O --> M
  M --> P[Naviger til HomeProfileScreen]

  %% HomeProfileScreen-flyt
  P --> Q[Laster økonomisk oversikt…]
  P --> R[Laster strømproduksjon…]
  Q --> S[Vis økonomisk oversikt]
  R --> T[Vis strømproduksjon]
  P --> U[Naviger til WeatherDataScreen]
  P --> M[Lagrede profiler]
  P --> A[Tilbake til Start Søkeside]

  %% WeatherDataScreen-flyt
  U --> V[Laster værdata…]
  V --> W[Vis gjennomsnitts værdata]
  W --> P
```
