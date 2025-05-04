package no.uio.ifi.in2000.team5.data.repository
object Co2Repository {
    // This is a simple utility class that provides methods for calculating CO₂ savings
    // based on the annual energy consumption and the grid emission factor.
    fun co2SavingsPerYear(
        annualKWh: Double,
        gridEmissionKgPerKWh: Double
    ): Double = annualKWh * gridEmissionKgPerKWh
}

