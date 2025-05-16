package no.uio.ifi.in2000.team5.data.savings

import no.uio.ifi.in2000.team5.model.savings.Savings

class SavingsRepository {

    // Calculates savings based on annual expected production (kWh)
    // and an average price per kWh (default 0.75 NOK).
    fun calculateSavings(
        // annualProductionKwh: Double,
        annualProductionKwh: Double = 7800.00,
        averagePricePerKwh: Double = 0.75
    ): Savings {
        // Total savings per year = production (kWh) * price (NOK/kWh)
        val annualSavings = annualProductionKwh * averagePricePerKwh
        // Savings per month
        val monthlySavings = annualSavings / 12.0

        return Savings(
            monthly = monthlySavings,
            annual = annualSavings
        )
    }
}
