package no.uio.ifi.in2000.team5.data.savings

import no.uio.ifi.in2000.team5.model.savings.Savings


class SavingsRepository {

    /**
     * Beregner besparelse basert på årlig forventet produksjon (kWh),
     * og en gj.snittpris per kWh (default 0.75 NOK).
     */
    fun calculateSavings(
        // annualProductionKwh: Double,
        annualProductionKwh: Double = 7800.00,
        averagePricePerKwh: Double = 0.75
    ): Savings {
        // Totalt spart per år = prod (kWh) * pris (NOK/kWh)
        val annualSavings = annualProductionKwh * averagePricePerKwh
        // Spart per måned
        val monthlySavings = annualSavings / 12.0

        return Savings(
            monthly = monthlySavings,
            annual = annualSavings
        )
    }
}
