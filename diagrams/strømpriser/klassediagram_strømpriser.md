classDiagram
    class PriceViewModel {
        - EnergyDataRepo repo
        - MutableStateFlow _uiState
        - StateFlow uiState
        - Boolean initialised
        + getSavings(place: String, kwm: Double): void
    }

    class EnergyDataRepo {
       
        - PriceDataSource src
        + calculateSavings(place: String): Double
        + savingsForNYears(place: String, kwm: Double): Int
    }

    class PriceDataSource {
        - HttpClient ktorHttpClient
        + fetchPrices(place: String): List~EnergyPriceEntry~?
    }

    

    class EnergyPriceEntry {
        + Double NOK_per_kWh
    }
    class ApiResponse {
        + attributes
    }
    

    PriceViewModel --> EnergyDataRepo
    EnergyDataRepo --> PriceDataSource
    
    PriceDataSource --> EnergyPriceEntry
    