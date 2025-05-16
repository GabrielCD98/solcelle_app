package no.uio.ifi.in2000.team5.data.avarages

data class AggregatedWeatherData(
    val temperatureAverages: List<MonthlyData>,
    val cloudAverages: List<MonthlyData>,
    val snowAverages: List<MonthlyData>
)
