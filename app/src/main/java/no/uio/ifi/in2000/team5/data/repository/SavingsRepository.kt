package no.uio.ifi.in2000.team5.data.repository

import no.uio.ifi.in2000.team5.data.prices.PriceDataSource
import no.uio.ifi.in2000.team5.model.savings.Savings


class SavingsRepository(
    private val priceDataSource: PriceDataSource = PriceDataSource()
) {

    /**
     * Henter dagens spot-pris for `place`, regner ut gjennomsnittspris,
     * og beregner sparing basert på årsproduksjon.
     */
    suspend fun calculateSavings(
        place: String,
        annualProductionKwh: Double
    ): Savings {
        // 1. Hent timepriser fra PriceDataSource
        val entries = priceDataSource.fetchPrices(place).orEmpty()

        // 2. Regn ut gjennomsnittspris (NOK/kWh)
        val avgPrice = if (entries.isNotEmpty()) {
            entries.map { it.NOK_per_kWh }.average()
        } else {
            // fallback hvis API-kall feiler
            throw IllegalStateException("Kunne ikke hente gjennomsnittspris for $place")
        }

        // 3. Bruk den gamle (rene) regnefunksjonen
        return calculateSavings(annualProductionKwh, avgPrice)
    }

    /**
     * Original forretningslogikk (uavhengig av hvor prisen kommer fra).
     */
    private fun calculateSavings(
        annualProductionKwh: Double,
        averagePricePerKwh: Double
    ): Savings {
        val annualSavings  = annualProductionKwh * averagePricePerKwh
        val monthlySavings = annualSavings / 12.0
        return Savings(monthly = monthlySavings, annual = annualSavings)
    }
}
