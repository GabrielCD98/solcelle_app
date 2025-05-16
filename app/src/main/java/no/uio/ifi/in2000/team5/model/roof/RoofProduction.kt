package no.uio.ifi.in2000.team5.model.roof

import no.uio.ifi.in2000.team5.model.locationForecastResponse.HourlyProduction

// Holds hourly production and total energy output for a single roof.
data class RoofProduction(
    val roofId: Int,
    val hourly: List<HourlyProduction>,
    val totalWh: Double
)