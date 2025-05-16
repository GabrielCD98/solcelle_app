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
  P --> A[Startskjerm med søkefelt]

  %% WeatherDataScreen-flyt
  U --> V[Laster værdata…]
  V --> W[Vis gjennomsnitts værdata]
  W --> P
```

## Use Case Diagram
### Use Case Diagram for "Sjekekr hvor mye strøm man kan spare i måneden"

<img src="docs/diagrams/UseCaseSjekkStrom.svg"
alt="Use Case Diagram"
width="600" height="400" />


<svg xmlns="http://www.w3.org/2000/svg"
style="background: transparent; background-color: transparent; color-scheme: light dark;"
xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" width="924px" height="1242px"
viewBox="-0.5 -0.5 924 1242"
content="&lt;mxfile host=&quot;app.diagrams.net&quot; agent=&quot;Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.3.1 Safari/605.1.15&quot; version=&quot;27.0.5&quot;&gt;&#10;  &lt;diagram name=&quot;Page-1&quot; id=&quot;xZ-W6pSbkuJ3D-HUZkHp&quot;&gt;&#10;    &lt;mxGraphModel dx=&quot;2076&quot; dy=&quot;1353&quot; grid=&quot;1&quot; gridSize=&quot;10&quot; guides=&quot;1&quot; tooltips=&quot;1&quot; connect=&quot;1&quot; arrows=&quot;1&quot; fold=&quot;1&quot; page=&quot;1&quot; pageScale=&quot;1&quot; pageWidth=&quot;827&quot; pageHeight=&quot;1169&quot; math=&quot;0&quot; shadow=&quot;0&quot;&gt;&#10;      &lt;root&gt;&#10;        &lt;mxCell id=&quot;0&quot; /&gt;&#10;        &lt;mxCell id=&quot;1&quot; parent=&quot;0&quot; /&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-1&quot; value=&quot;Bruker&quot; style=&quot;shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;70&quot; y=&quot;720&quot; width=&quot;30&quot; height=&quot;60&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-2&quot; value=&quot;Frost&quot; style=&quot;shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;920&quot; y=&quot;1440&quot; width=&quot;30&quot; height=&quot;60&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-3&quot; value=&quot;Mapbox&quot; style=&quot;shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;920&quot; y=&quot;400&quot; width=&quot;30&quot; height=&quot;60&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-4&quot; value=&quot;GeoCode&quot; style=&quot;shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;920&quot; y=&quot;1560&quot; width=&quot;30&quot; height=&quot;60&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-5&quot; value=&quot;Skriv inn adresse&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;330&quot; y=&quot;405&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-7&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.3333333333333333;exitDx=0;exitDy=0;exitPerimeter=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-5&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;110&quot; y=&quot;440&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;160&quot; y=&quot;400&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-9&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;&quot; parent=&quot;1&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;470&quot; y=&quot;440&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;920&quot; y=&quot;420&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-10&quot; value=&quot;Finn bolig&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;610&quot; y=&quot;475&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-11&quot; value=&quot;Velg takflate(r)&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;330&quot; y=&quot;600&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-12&quot; value=&quot;Trykker &amp;quot;panel&amp;quot;&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;330&quot; y=&quot;700&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-13&quot; value=&quot;Velg navn på profil&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;330&quot; y=&quot;800&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-14&quot; value=&quot;Bytt paneltype til bedre type&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;610&quot; y=&quot;700&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-15&quot; value=&quot;Lagre profil&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;610&quot; y=&quot;800&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-16&quot; value=&quot;Trykker &amp;quot;til profiler&amp;quot;&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;330&quot; y=&quot;910&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-17&quot; value=&quot;Leser beregnet sum / mnd&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;330&quot; y=&quot;1110&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-20&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.3333333333333333;exitDx=0;exitDy=0;exitPerimeter=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-11&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;100&quot; y=&quot;750&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;150&quot; y=&quot;700&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-21&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.3333333333333333;entryDx=0;entryDy=0;entryPerimeter=0;&quot; parent=&quot;1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-3&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;470&quot; y=&quot;630&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;850&quot; y=&quot;440&quot; as=&quot;targetPoint&quot; /&gt;&#10;            &lt;Array as=&quot;points&quot;&gt;&#10;              &lt;mxPoint x=&quot;470&quot; y=&quot;560&quot; /&gt;&#10;              &lt;mxPoint x=&quot;850&quot; y=&quot;560&quot; /&gt;&#10;            &lt;/Array&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-22&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;&quot; parent=&quot;1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-12&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;100&quot; y=&quot;740&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;150&quot; y=&quot;690&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-23&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;&quot; parent=&quot;1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-13&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;100&quot; y=&quot;740&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;150&quot; y=&quot;690&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-26&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;&quot; parent=&quot;1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-16&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;100&quot; y=&quot;740&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;150&quot; y=&quot;690&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-27&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;&quot; parent=&quot;1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-17&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;100&quot; y=&quot;740&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;150&quot; y=&quot;690&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-28&quot; value=&quot;MET-proxy&quot; style=&quot;shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;920&quot; y=&quot;1320&quot; width=&quot;30&quot; height=&quot;60&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-32&quot; value=&quot;Av-velg tak&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;610&quot; y=&quot;600&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-34&quot; value=&quot;Extends&quot; style=&quot;endArrow=block;endSize=16;endFill=0;html=1;rounded=0;entryX=1;entryY=0.5;entryDx=0;entryDy=0;exitX=0;exitY=0.5;exitDx=0;exitDy=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-32&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-11&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;160&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;600&quot; y=&quot;640&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;760&quot; y=&quot;640&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-36&quot; value=&quot;Includes&quot; style=&quot;endArrow=block;endSize=16;endFill=0;html=1;rounded=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-5&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-10&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;-0.0034&quot; width=&quot;160&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;400&quot; y=&quot;500&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;770&quot; y=&quot;510&quot; as=&quot;targetPoint&quot; /&gt;&#10;            &lt;mxPoint as=&quot;offset&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-37&quot; value=&quot;Includes&quot; style=&quot;endArrow=block;endSize=16;endFill=0;html=1;rounded=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-13&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-15&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;160&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;470&quot; y=&quot;830&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;330&quot; y=&quot;900&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-38&quot; value=&quot;Extends&quot; style=&quot;endArrow=block;endSize=16;endFill=0;html=1;rounded=0;exitX=0;exitY=0.5;exitDx=0;exitDy=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-14&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;160&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;610&quot; y=&quot;770&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;470&quot; y=&quot;830&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-39&quot; value=&quot;Endre antall solcellepanel&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;610&quot; y=&quot;900&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-40&quot; value=&quot;Extends&quot; style=&quot;endArrow=block;endSize=16;endFill=0;html=1;rounded=0;exitX=0;exitY=0.5;exitDx=0;exitDy=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-39&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;160&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;600&quot; y=&quot;990&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;470&quot; y=&quot;840&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-42&quot; value=&quot;Økonomisk beregning&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;600&quot; y=&quot;1169&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-43&quot; value=&quot;Includes&quot; style=&quot;endArrow=block;endSize=16;endFill=0;html=1;rounded=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-17&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-42&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;160&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;470&quot; y=&quot;1060&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;600&quot; y=&quot;1060&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-47&quot; value=&quot;Hent værdata&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; parent=&quot;1&quot; vertex=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;600&quot; y=&quot;1300&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-49&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;entryX=0;entryY=0.3333333333333333;entryDx=0;entryDy=0;entryPerimeter=0;&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-47&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-28&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;770&quot; y=&quot;1000&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;820&quot; y=&quot;950&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-51&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.3333333333333333;entryDx=0;entryDy=0;entryPerimeter=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;&quot; parent=&quot;1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-2&quot; edge=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-47&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;750&quot; y=&quot;1170&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;800&quot; y=&quot;1120&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;Ovrc20Ys81EOx8K-o4sq-52&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;&quot; parent=&quot;1&quot; edge=&quot;1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;750&quot; y=&quot;640&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;920&quot; y=&quot;420&quot; as=&quot;targetPoint&quot; /&gt;&#10;            &lt;Array as=&quot;points&quot;&gt;&#10;              &lt;mxPoint x=&quot;800&quot; y=&quot;630&quot; /&gt;&#10;            &lt;/Array&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-1&quot; value=&quot;Trykker &amp;quot;vis bolig&amp;quot; på profilen sin&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; vertex=&quot;1&quot; parent=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;330&quot; y=&quot;1020&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-4&quot; value=&quot;PVGIS&quot; style=&quot;shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;&quot; vertex=&quot;1&quot; parent=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;920&quot; y=&quot;1200&quot; width=&quot;30&quot; height=&quot;60&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-10&quot; value=&quot;Hent koordinater&quot; style=&quot;ellipse;whiteSpace=wrap;html=1;&quot; vertex=&quot;1&quot; parent=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;600&quot; y=&quot;1410&quot; width=&quot;140&quot; height=&quot;70&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-11&quot; value=&quot;Includes&quot; style=&quot;endArrow=block;endSize=16;endFill=0;html=1;rounded=0;entryX=0.5;entryY=0;entryDx=0;entryDy=0;&quot; edge=&quot;1&quot; parent=&quot;1&quot; target=&quot;Ovrc20Ys81EOx8K-o4sq-47&quot;&gt;&#10;          &lt;mxGeometry x=&quot;-0.3333&quot; width=&quot;160&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;670&quot; y=&quot;1240&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;830&quot; y=&quot;1240&quot; as=&quot;targetPoint&quot; /&gt;&#10;            &lt;mxPoint as=&quot;offset&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-12&quot; value=&quot;Includes&quot; style=&quot;endArrow=block;endSize=16;endFill=0;html=1;rounded=0;&quot; edge=&quot;1&quot; parent=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;-0.5&quot; width=&quot;160&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;670&quot; y=&quot;1370&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;670&quot; y=&quot;1410&quot; as=&quot;targetPoint&quot; /&gt;&#10;            &lt;mxPoint as=&quot;offset&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-13&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=1;entryY=0.5;entryDx=0;entryDy=0;exitX=0;exitY=0.3333333333333333;exitDx=0;exitDy=0;exitPerimeter=0;&quot; edge=&quot;1&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-4&quot; target=&quot;eZhF2mMQnL22DhucKvfE-10&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;690&quot; y=&quot;1500&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;740&quot; y=&quot;1450&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-14&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;exitX=0;exitY=0.5;exitDx=0;exitDy=0;&quot; edge=&quot;1&quot; parent=&quot;1&quot; source=&quot;eZhF2mMQnL22DhucKvfE-1&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;50&quot; y=&quot;790&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;100&quot; y=&quot;740&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-17&quot; value=&quot;HvaKosterStrømmen&quot; style=&quot;shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;&quot; vertex=&quot;1&quot; parent=&quot;1&quot;&gt;&#10;          &lt;mxGeometry x=&quot;920&quot; y=&quot;1080&quot; width=&quot;30&quot; height=&quot;60&quot; as=&quot;geometry&quot; /&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-23&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;entryX=0;entryY=0.3333333333333333;entryDx=0;entryDy=0;entryPerimeter=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;&quot; edge=&quot;1&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-42&quot; target=&quot;eZhF2mMQnL22DhucKvfE-17&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;750&quot; y=&quot;1200&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;880&quot; y=&quot;1180&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;        &lt;mxCell id=&quot;eZhF2mMQnL22DhucKvfE-24&quot; value=&quot;&quot; style=&quot;endArrow=none;html=1;rounded=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;entryX=0;entryY=0.3333333333333333;entryDx=0;entryDy=0;entryPerimeter=0;&quot; edge=&quot;1&quot; parent=&quot;1&quot; source=&quot;Ovrc20Ys81EOx8K-o4sq-42&quot; target=&quot;eZhF2mMQnL22DhucKvfE-4&quot;&gt;&#10;          &lt;mxGeometry width=&quot;50&quot; height=&quot;50&quot; relative=&quot;1&quot; as=&quot;geometry&quot;&gt;&#10;            &lt;mxPoint x=&quot;660&quot; y=&quot;1150&quot; as=&quot;sourcePoint&quot; /&gt;&#10;            &lt;mxPoint x=&quot;710&quot; y=&quot;1100&quot; as=&quot;targetPoint&quot; /&gt;&#10;          &lt;/mxGeometry&gt;&#10;        &lt;/mxCell&gt;&#10;      &lt;/root&gt;&#10;    &lt;/mxGraphModel&gt;&#10;  &lt;/diagram&gt;&#10;&lt;/mxfile&gt;&#10;">
<style type="text/css">
@media (prefers-color-scheme: dark) {
/* strokes */
*[stroke] {
stroke: #ddd !important;
}
/* fill */
*[fill] {
fill: #444 !important;
}
/* text */
text {
fill: #ddd !important;
}
/* background */
svg {
background: #1e1e1e !important;
}
</style>
<defs />
<g>
<g data-cell-id="0">
<g data-cell-id="1">
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-1">
<g>
<ellipse cx="17" cy="327.5" rx="7.5" ry="7.5" fill="#ffffff"
stroke="#000000" pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path
d="M 17 335 L 17 360 M 17 340 L 2 340 M 17 340 L 32 340 M 17 360 L 2 380 M 17 360 L 32 380"
fill="none" stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe flex-start; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 387px; margin-left: 17px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: nowrap; ">
Bruker
</div>
</div>
</div>
</foreignObject>
<text x="17" y="399" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Bruker
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-2">
<g>
<ellipse cx="867" cy="1047.5" rx="7.5" ry="7.5" fill="#ffffff"
stroke="#000000" pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path
d="M 867 1055 L 867 1080 M 867 1060 L 852 1060 M 867 1060 L 882 1060 M 867 1080 L 852 1100 M 867 1080 L 882 1100"
fill="none" stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe flex-start; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 1107px; margin-left: 867px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: nowrap; ">
Frost
</div>
</div>
</div>
</foreignObject>
<text x="867" y="1119" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Frost
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-3">
<g>
<ellipse cx="867" cy="7.5" rx="7.5" ry="7.5" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path
d="M 867 15 L 867 40 M 867 20 L 852 20 M 867 20 L 882 20 M 867 40 L 852 60 M 867 40 L 882 60"
fill="none" stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe flex-start; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 67px; margin-left: 867px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: nowrap; ">
Mapbox
</div>
</div>
</div>
</foreignObject>
<text x="867" y="79" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Mapbox
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-4">
<g>
<ellipse cx="867" cy="1167.5" rx="7.5" ry="7.5" fill="#ffffff"
stroke="#000000" pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path
d="M 867 1175 L 867 1200 M 867 1180 L 852 1180 M 867 1180 L 882 1180 M 867 1200 L 852 1220 M 867 1200 L 882 1220"
fill="none" stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe flex-start; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 1227px; margin-left: 867px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: nowrap; ">
GeoCode
</div>
</div>
</div>
</foreignObject>
<text x="867" y="1239" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">GeoCo...
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-5">
<g>
<ellipse cx="332" cy="40" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 40px; margin-left: 263px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Skriv inn adresse
</div>
</div>
</div>
</foreignObject>
<text x="332" y="44" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Skriv inn adresse
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-7">
<g>
<path d="M 32 340 L 262 40" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-9">
<g>
<path d="M 402 40 L 852 20" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-10">
<g>
<ellipse cx="612" cy="110" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 110px; margin-left: 543px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Finn bolig
</div>
</div>
</div>
</foreignObject>
<text x="612" y="114" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Finn bolig
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-11">
<g>
<ellipse cx="332" cy="235" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 235px; margin-left: 263px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Velg takflate(r)
</div>
</div>
</div>
</foreignObject>
<text x="332" y="239" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Velg takflate(r)
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-12">
<g>
<ellipse cx="332" cy="335" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 335px; margin-left: 263px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Trykker "panel"
</div>
</div>
</div>
</foreignObject>
<text x="332" y="339" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Trykker "panel"
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-13">
<g>
<ellipse cx="332" cy="435" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 435px; margin-left: 263px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Velg navn på profil
</div>
</div>
</div>
</foreignObject>
<text x="332" y="439" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Velg navn på profil
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-14">
<g>
<ellipse cx="612" cy="335" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 335px; margin-left: 543px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Bytt paneltype til bedre type
</div>
</div>
</div>
</foreignObject>
<text x="612" y="339" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Bytt paneltype til bedr...
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-15">
<g>
<ellipse cx="612" cy="435" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 435px; margin-left: 543px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Lagre profil
</div>
</div>
</div>
</foreignObject>
<text x="612" y="439" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Lagre profil
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-16">
<g>
<ellipse cx="332" cy="545" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 545px; margin-left: 263px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Trykker "til profiler"
</div>
</div>
</div>
</foreignObject>
<text x="332" y="549" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Trykker "til profiler"
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-17">
<g>
<ellipse cx="332" cy="745" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 745px; margin-left: 263px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Leser beregnet sum / mnd
</div>
</div>
</div>
</foreignObject>
<text x="332" y="749" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Leser beregnet sum / mnd
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-20">
<g>
<path d="M 32 340 L 262 235" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-21">
<g>
<path d="M 402 230 L 402 160 L 782 160 L 852 20" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-22">
<g>
<path d="M 32 340 L 262 335" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-23">
<g>
<path d="M 32 340 L 262 435" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-26">
<g>
<path d="M 32 340 L 262 545" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-27">
<g>
<path d="M 32 340 L 262 745" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-28">
<g>
<ellipse cx="867" cy="927.5" rx="7.5" ry="7.5" fill="#ffffff"
stroke="#000000" pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path
d="M 867 935 L 867 960 M 867 940 L 852 940 M 867 940 L 882 940 M 867 960 L 852 980 M 867 960 L 882 980"
fill="none" stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe flex-start; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 987px; margin-left: 867px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: nowrap; ">
MET-proxy
</div>
</div>
</div>
</foreignObject>
<text x="867" y="999" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">MET-p...
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-32">
<g>
<ellipse cx="612" cy="235" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 235px; margin-left: 543px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Av-velg tak
</div>
</div>
</div>
</foreignObject>
<text x="612" y="239" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Av-velg tak
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-34">
<g>
<path d="M 542 235 L 420.12 235" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path d="M 403.12 235 L 420.12 226.5 L 420.12 243.5 Z" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 235px; margin-left: 471px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; background-color: #ffffff; ">
<div
style="display: inline-block; font-size: 11px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; background-color: light-dark(#ffffff, var(--ge-dark-color, #121212)); white-space: nowrap; ">
Extends
</div>
</div>
</div>
</foreignObject>
<text x="471" y="238" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="11px"
text-anchor="middle">Extends
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-36">
<g>
<path d="M 402 40 L 525.79 101.9" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path d="M 541 109.5 L 521.99 109.5 L 529.6 94.29 Z" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 75px; margin-left: 471px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; background-color: #ffffff; ">
<div
style="display: inline-block; font-size: 11px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; background-color: light-dark(#ffffff, var(--ge-dark-color, #121212)); white-space: nowrap; ">
Includes
</div>
</div>
</div>
</foreignObject>
<text x="471" y="78" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="11px"
text-anchor="middle">Includes
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-37">
<g>
<path d="M 402 435 L 523.88 435" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path d="M 540.88 435 L 523.88 443.5 L 523.88 426.5 Z" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 435px; margin-left: 473px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; background-color: #ffffff; ">
<div
style="display: inline-block; font-size: 11px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; background-color: light-dark(#ffffff, var(--ge-dark-color, #121212)); white-space: nowrap; ">
Includes
</div>
</div>
</div>
</foreignObject>
<text x="473" y="438" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="11px"
text-anchor="middle">Includes
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-38">
<g>
<path d="M 542 335 L 416.99 419.83" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path d="M 402.93 429.37 L 412.22 412.79 L 421.76 426.86 Z" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 383px; margin-left: 472px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; background-color: #ffffff; ">
<div
style="display: inline-block; font-size: 11px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; background-color: light-dark(#ffffff, var(--ge-dark-color, #121212)); white-space: nowrap; ">
Extends
</div>
</div>
</div>
</foreignObject>
<text x="472" y="386" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="11px"
text-anchor="middle">Extends
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-39">
<g>
<ellipse cx="612" cy="535" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 535px; margin-left: 543px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Endre antall solcellepanel
</div>
</div>
</div>
</foreignObject>
<text x="612" y="539" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Endre antall solcellepa...
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-40">
<g>
<path d="M 542 535 L 416.99 450.17" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path d="M 402.93 440.63 L 421.76 443.14 L 412.22 457.21 Z" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 487px; margin-left: 472px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; background-color: #ffffff; ">
<div
style="display: inline-block; font-size: 11px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; background-color: light-dark(#ffffff, var(--ge-dark-color, #121212)); white-space: nowrap; ">
Extends
</div>
</div>
</div>
</foreignObject>
<text x="472" y="491" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="11px"
text-anchor="middle">Extends
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-42">
<g>
<ellipse cx="602" cy="804" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 804px; margin-left: 533px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Økonomisk beregning
</div>
</div>
</div>
</foreignObject>
<text x="602" y="808" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Økonomisk beregning
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-43">
<g>
<path d="M 402 745 L 515.5 796.51" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path d="M 530.98 803.54 L 511.99 804.25 L 519.01 788.77 Z" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 775px; margin-left: 467px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; background-color: #ffffff; ">
<div
style="display: inline-block; font-size: 11px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; background-color: light-dark(#ffffff, var(--ge-dark-color, #121212)); white-space: nowrap; ">
Includes
</div>
</div>
</div>
</foreignObject>
<text x="467" y="778" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="11px"
text-anchor="middle">Includes
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-47">
<g>
<ellipse cx="602" cy="935" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 935px; margin-left: 533px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Hent værdata
</div>
</div>
</div>
</foreignObject>
<text x="602" y="939" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Hent værdata
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-49">
<g>
<path d="M 672 935 L 852 940" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-51">
<g>
<path d="M 672 935 L 852 1060" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="Ovrc20Ys81EOx8K-o4sq-52">
<g>
<path d="M 682 240 L 732 230 L 852 20" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-1">
<g>
<ellipse cx="332" cy="655" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 655px; margin-left: 263px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Trykker "vis bolig" på profilen sin
</div>
</div>
</div>
</foreignObject>
<text x="332" y="659" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Trykker "vis bolig" på...
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-4">
<g>
<ellipse cx="867" cy="807.5" rx="7.5" ry="7.5" fill="#ffffff"
stroke="#000000" pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path
d="M 867 815 L 867 840 M 867 820 L 852 820 M 867 820 L 882 820 M 867 840 L 852 860 M 867 840 L 882 860"
fill="none" stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe flex-start; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 867px; margin-left: 867px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: nowrap; ">
PVGIS
</div>
</div>
</div>
</foreignObject>
<text x="867" y="879" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">PVGIS
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-10">
<g>
<ellipse cx="602" cy="1045" rx="70" ry="35" fill="#ffffff" stroke="#000000"
pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 138px; height: 1px; padding-top: 1045px; margin-left: 533px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: normal; word-wrap: normal; ">
Hent koordinater
</div>
</div>
</div>
</foreignObject>
<text x="602" y="1049" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">Hent koordinater
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-11">
<g>
<path d="M 602 840 L 602 881.88" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path d="M 602 898.88 L 593.5 881.88 L 610.5 881.88 Z" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 860px; margin-left: 602px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; background-color: #ffffff; ">
<div
style="display: inline-block; font-size: 11px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; background-color: light-dark(#ffffff, var(--ge-dark-color, #121212)); white-space: nowrap; ">
Includes
</div>
</div>
</div>
</foreignObject>
<text x="602" y="863" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="11px"
text-anchor="middle">Includes
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-12">
<g>
<path d="M 602 970 L 602 991.88" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path d="M 602 1008.88 L 593.5 991.88 L 610.5 991.88 Z" fill="none"
stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe center; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 981px; margin-left: 602px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; background-color: #ffffff; ">
<div
style="display: inline-block; font-size: 11px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; background-color: light-dark(#ffffff, var(--ge-dark-color, #121212)); white-space: nowrap; ">
Includes
</div>
</div>
</div>
</foreignObject>
<text x="602" y="984" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="11px"
text-anchor="middle">Includes
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-13">
<g>
<path d="M 852 1180 L 672 1045" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-14">
<g>
<path d="M 262 655 L 32 340" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-17">
<g>
<ellipse cx="867" cy="687.5" rx="7.5" ry="7.5" fill="#ffffff"
stroke="#000000" pointer-events="all"
style="fill: light-dark(#ffffff, var(--ge-dark-color, #121212)); stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
<path
d="M 867 695 L 867 720 M 867 700 L 852 700 M 867 700 L 882 700 M 867 720 L 852 740 M 867 720 L 882 740"
fill="none" stroke="#000000" stroke-miterlimit="10" pointer-events="all"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
<g>
<g transform="translate(-0.5 -0.5)">
<switch>
<foreignObject style="overflow: visible; text-align: left;"
pointer-events="none" width="100%" height="100%"
requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility">
<div xmlns="http://www.w3.org/1999/xhtml"
style="display: flex; align-items: unsafe flex-start; justify-content: unsafe center; width: 1px; height: 1px; padding-top: 747px; margin-left: 867px;">
<div
style="box-sizing: border-box; font-size: 0; text-align: center; color: #000000; ">
<div
style="display: inline-block; font-size: 12px; font-family: &quot;Helvetica&quot;; color: light-dark(#000000, #ffffff); line-height: 1.2; pointer-events: all; white-space: nowrap; ">
HvaKosterStrømmen
</div>
</div>
</div>
</foreignObject>
<text x="867" y="759" fill="light-dark(#000000, #ffffff)"
font-family="&quot;Helvetica&quot;" font-size="12px"
text-anchor="middle">HvaKo...
</text>
</switch>
</g>
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-23">
<g>
<path d="M 672 804 L 852 700" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
<g data-cell-id="eZhF2mMQnL22DhucKvfE-24">
<g>
<path d="M 672 804 L 852 820" fill="none" stroke="#000000"
stroke-miterlimit="10" pointer-events="stroke"
style="stroke: light-dark(rgb(0, 0, 0), rgb(255, 255, 255));" />
</g>
</g>
</g>
</g>
</g>
<switch>
<g requiredFeatures="http://www.w3.org/TR/SVG11/feature#Extensibility" />
<a transform="translate(0,-5)"
xlink:href="https://www.drawio.com/doc/faq/svg-export-text-problems" target="_blank">
<text text-anchor="middle" font-size="10px" x="50%" y="100%">Text is not SVG - cannot
display
</text>
</a>
</switch>
</svg>