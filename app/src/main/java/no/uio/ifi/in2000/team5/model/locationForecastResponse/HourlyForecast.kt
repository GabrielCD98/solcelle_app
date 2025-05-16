package no.uio.ifi.in2000.team5.model.locationForecastResponse

data class HourlyForecast(
    val time: String,
    val cloudFraction: Double,
    val airTemperature: Double
)