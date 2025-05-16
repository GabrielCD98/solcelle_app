package no.uio.ifi.in2000.team5.data.repository

import no.uio.ifi.in2000.team5.data.prices.PriceDataSource
import no.uio.ifi.in2000.team5.model.savings.Savings


class SavingsRepository(
    private val priceDataSource: PriceDataSource = PriceDataSource()
) {
    // Fetch today's spot price for `place`, calculate average price,
    // and compute savings based on annual production.
    suspend fun calculateSavings(
        place: String,
        annualProductionKwh: Double
    ): Savings {
        // Fetch hourly prices from PriceDataSource
        val entries = priceDataSource.fetchPrices(place).orEmpty()

        // Compute the average price (NOK/kWh)
        val avgPrice = if (entries.isNotEmpty()) {
            entries.map { it.NOK_per_kWh }.average()
        } else {
            // Fallback if API call fails
            throw IllegalStateException("Kunne ikke hente gjennomsnittspris for $place")
        }

        // Use the old (pure) calculation function
        return calculateSavings(annualProductionKwh, avgPrice)
    }

    // Original business logic (independent of where the price comes from).
    private fun calculateSavings(
        annualProductionKwh: Double,
        averagePricePerKwh: Double
    ): Savings {
        val annualSavings = annualProductionKwh * averagePricePerKwh
        val monthlySavings = annualSavings / 12.0
        return Savings(monthly = monthlySavings, annual = annualSavings)
    }
}
