package no.uio.ifi.in2000.team5.model.locationForecastResponse

data class HourlyProduction(
    val time: String,
    val cloudFraction: Double,
    val airTemperature: Double,
    val hSun: Double,
    val productionW: Double
)