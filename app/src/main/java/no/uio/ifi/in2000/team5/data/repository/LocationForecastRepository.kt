package no.uio.ifi.in2000.team5.data.repository

import android.util.Log
import no.uio.ifi.in2000.team5.data.Remote.LocationForecastApi
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecast

/**
 * Repository for å hente timevis værdata (skydekke + temperatur).
 */
object LocationForecastRepository {
    private const val TAG = "LocationForecastRepo"

    /**
     * Henter time-for-time prognose fra LocationForecastApi.
     */
    suspend fun getHourlyForecast(
        lat: Double,
        lon: Double
    ): List<HourlyForecast> {
        val list = LocationForecastApi.fetchHourlyForecast(lat, lon)
        Log.d(TAG, "Hentet ${list.size} timeoppføringer fra LocationForecastApi")
        return list
    }
}

