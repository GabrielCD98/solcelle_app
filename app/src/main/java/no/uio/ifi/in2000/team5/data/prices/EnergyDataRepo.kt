package no.uio.ifi.in2000.team5.data.prices
import android.util.Log
import no.uio.ifi.in2000.team5.model.energy.areaCodes
import no.uio.ifi.in2000.team5.model.energy.ApiResponse
import no.uio.ifi.in2000.team5.model.energy.EnergyPriceEntry
import no.uio.ifi.in2000.team5.model.energy.housesPerArea
class EnergyDataRepo {

    private val src = PriceDataSource()
    // Input: område (øst,sør,nord osv), skal også ta inn dato
    //Returnerer liste med lengde 24, et per time i et døgn med strømpriser per kWh medregnet mva og strømstøtte
    private suspend fun priceForDay(place: String): List<Double> {
        val mvaPros = 25
        val prices: List<EnergyPriceEntry> = src.fetchPrices(place) ?: return emptyList()
        Log.d("EnergyRepo","Prices: ${prices}")
        return prices.map { entry ->
            val limit = entry.NOK_per_kWh - 0.75
            val calculatedPrice = if (limit <= 0) {
                entry.NOK_per_kWh
            } else {
                val rest = entry.NOK_per_kWh - ((limit * 90) / 100)
                rest
            }
            //Nord-Norge har ikke MvA
            val priceWithMva =if (place!="Tromsø / Nord-Norge"){
                calculatedPrice + (calculatedPrice * mvaPros / 100)
            } else{
                calculatedPrice
            }
            priceWithMva
        }
    }

    // Hovedfunksjon: Beregner hvor mange prosent av strømregningen som kan dekkes av solcellepanel
    // Hovedfunksjon: Beregner hvor mye penger som kan spares med solcellepanel på ett år
    suspend fun calculateSavings(place: String): Double {
        // priser for hver time for en dag
        val pricesDay = priceForDay(place)
        // Gjennomsnittlig forbruk per måned per husholdning
        //val monthlyConsumption = getAvgConsumption(place)

        // Solcellepanel produksjon per år
        val solarProductionPerYear = 10_000.0 // kWh
        val solarProductionPerMonth = solarProductionPerYear / 12.0 // kWh per måned

        // Finner gjennomsnittlig strømpris (per kWh)
        val avgPricePerKwh = pricesDay.average()

        // Beregner hvor mye strøm solcellepanelene kan dekke

        // Penger spart per måned
        val monthlySavings = solarProductionPerMonth* avgPricePerKwh

        // Penger spart per år
        val yearlySavings = monthlySavings * 12

        return yearlySavings
    }
    //Beregner hvor mange år det vil ta før installasjonen blir lønnsom
     suspend fun savingsForNYears(place:String,kwm:Double): Int{
         if (kwm==0.0){
             return 0
         }
        // antar at enovastøtte = 32000
        val sparing = calculateSavings(place) // spart strøm for 1 år.
        Log.d("EnergyRepo","Sparing: $sparing")
        // vanlig pris er 3000 kr. per kwm
        val installKr = 3000*kwm
        var ar:Int =1
        //loop som tester år fra 1-60
        while (ar<100){
            Log.d("EnergyRepo","år: ${((sparing*ar)+32000)-installKr}")
            if(((sparing*ar)+32000)-installKr >0){
                return ar
            }
            ar++
        }
        return -1

    }

}














