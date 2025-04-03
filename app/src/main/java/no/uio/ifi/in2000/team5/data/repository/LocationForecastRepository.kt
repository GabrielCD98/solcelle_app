package no.uio.ifi.in2000.team5.data.repository

import no.uio.ifi.in2000.team5.data.Remote.LocationForecastApi
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.ForecastData
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.LocationForecastResponse


object LocationForecastRepository {

    suspend fun getForecastData(lat: Double, lon: Double): ForecastData? {
        val response: LocationForecastResponse = LocationForecastApi.fetchLocationForecast(lat, lon)
        val timeSeriesList = response.properties.timeseries
        return if (timeSeriesList.size >= 2) {
            val second = timeSeriesList[3]
            ForecastData(
                cloudFraction = second.data.instant.details.cloud_area_fraction,
                airTemperature = second.data.instant.details.air_temperature
            )
        } else {
            null
        }
    }
}

