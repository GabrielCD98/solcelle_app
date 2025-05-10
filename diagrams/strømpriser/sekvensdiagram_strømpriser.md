sequenceDiagram
    participant User
    participant EnergyPriceScreen
    participant PriceViewModel
    participant EnergyDataRepo
    participant PriceDataSource
    participant Hvakosterstrommen.no
    
    User ->> EnergyPriceScreen: Input kWh + valgt område
    User ->> EnergyPriceScreen: Click "Finn antall år"
    EnergyPriceScreen ->> PriceViewModel: getSavings(place, kwm)
    PriceViewModel ->> EnergyDataRepo: savingsForNYears(place, kwm)
    
    alt kwm == 0
        EnergyDataRepo -->> PriceViewModel: return 0
    else kwm > 0
        EnergyDataRepo ->> EnergyDataRepo: calculateSavings(place)
        EnergyDataRepo ->> PriceDataSource: fetchPrices(place)
        PriceDataSource ->> Hvakosterstrommen.no: GET strømpriser
        Hvakosterstrommen.no -->> PriceDataSource: JSON List<EnergyPriceEntry>
        PriceDataSource -->> EnergyDataRepo: Returner Liste med priser
        

        EnergyDataRepo ->> EnergyDataRepo: Beregner årlig besparelse
        EnergyDataRepo ->> EnergyDataRepo: Beregn antall år til lønnsomt
        EnergyDataRepo -->> PriceViewModel: Return antall år
    end

    PriceViewModel ->> PriceViewModel: oppdatere UIstate
    PriceViewModel -->> EnergyPriceScreen: oppdatere uiState
    EnergyPriceScreen -->> User: Resultat ( "X år" eller ikek lønnsomt)
