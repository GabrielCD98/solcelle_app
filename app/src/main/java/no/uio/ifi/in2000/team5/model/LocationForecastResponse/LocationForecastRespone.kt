package no.uio.ifi.in2000.team5.model.LocationForecastResponse

data class LocationForecastResponse(
    val properties: Properties
)

data class Properties(
    val timeseries: List<TimeSeries>
)

data class TimeSeries(
    val time: String,
    val data: TimeSeriesData
)

data class TimeSeriesData(
    val instant: Instant
)

data class Instant(
    val details: InstantDetails
)

data class InstantDetails(
    val air_temperature: Double,
    val cloud_area_fraction: Double,
    val relative_humidity: Double,
    val wind_speed: Double,
    val wind_from_direction: Double,
    val air_pressure_at_sea_level: Double
)