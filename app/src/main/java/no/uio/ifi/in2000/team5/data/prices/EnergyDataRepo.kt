package no.uio.ifi.in2000.team5.data.prices

import android.util.Log
import no.uio.ifi.in2000.team5.model.energy.EnergyPriceEntry

class EnergyDataRepo {

    private val src = PriceDataSource()

    // Input: area (east, south, north, etc.), should also accept a date
    // Returns a list with a length of 24, one for each hour of the day, containing electricity prices per kWh including VAT and electricity support.
    private suspend fun priceForDay(place: String): List<Double> {
        val mvaPros = 25
        val prices: List<EnergyPriceEntry> = src.fetchPrices(place) ?: return emptyList()
        Log.d("EnergyRepo", "Prices: $prices")
        return prices.map { entry ->
            val limit = entry.NOK_per_kWh - 0.75
            val calculatedPrice = if (limit <= 0) {
                entry.NOK_per_kWh
            } else {
                val rest = entry.NOK_per_kWh - ((limit * 90) / 100)
                rest
            }
            // Northern Norway does not have VAT
            val priceWithMva = if (place != "Tromsø / Nord-Norge") {
                calculatedPrice + (calculatedPrice * mvaPros / 100)
            } else {
                calculatedPrice
            }
            priceWithMva
        }
    }

    //Calculates what percentage of the electricity bill can be covered by solar panels
    //Calculates how much money can be saved with solar panels in one year
    private suspend fun calculateSavings(place: String): Double {
        // prices for each hour of a day
        val pricesDay = priceForDay(place)

        // Solar panel production per year
        val solarProductionPerYear = 10_000.0 // kWh
        val solarProductionPerMonth = solarProductionPerYear / 12.0 // kWh per måned

        // Finds the average electricity price (per kWh)
        val avgPricePerKwh = pricesDay.average()

        // Calculates how much electricity the solar panels can cover

        // Money saved per month
        val monthlySavings = solarProductionPerMonth * avgPricePerKwh

        // Money saved per year
        val yearlySavings = monthlySavings * 12

        return yearlySavings
    }

    // Calculates how many years it will take for the installation to become profitable
    suspend fun savingsForNYears(place: String, kwm: Double): Int {
        if (kwm == 0.0) {
            return 0
        }
        // assume Enova support = 32000
        val sparing = calculateSavings(place) // spart strøm for 1 år.
        Log.d("EnergyRepo", "Sparing: $sparing")
        // normal price is 3000 NOK per kwm
        val installKr = 3000 * kwm
        var ar = 1
        // Loop that tests years from 1 to 60
        while (ar < 100) {
            Log.d("EnergyRepo", "år: ${((sparing * ar) + 32000) - installKr}")
            if (((sparing * ar) + 32000) - installKr > 0) {
                return ar
            }
            ar++
        }
        return -1

    }

}














