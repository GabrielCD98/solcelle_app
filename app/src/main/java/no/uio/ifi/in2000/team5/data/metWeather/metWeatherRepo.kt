package no.uio.ifi.in2000.team5.data.metWeather

import android.util.Log
import no.uio.ifi.in2000.team5.data.metWeather.MetWeatherDataSource
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.*
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries
import no.uio.ifi.in2000.team5.model.location.AddressLocation
import no.uio.ifi.in2000.team5.model.FrostLocation.SunTSeries

// This function retrieves sun data for a given latitude and longitude.
// It returns a list of TSeries objects containing the sun data.
class metWeatherRepo(private val dataSource: MetWeatherDataSource) {
    suspend fun getSun(lat: String, lon: String): List<SunTSeries> {
        // Retrieves sun data and casts to SunTSeries
        val sunResponse = dataSource.getSunData(lat, lon)
        return sunResponse?.data?.tseries as? List<SunTSeries> ?: emptyList()
    }
    suspend fun getSolarZenith(lat: String, lon: String): Double? {
        // Returns 90 - elevation for the first non-null solarnoon
        val tseries = dataSource.getSunData(lat, lon)?.data?.tseries as? List<SunTSeries> ?: return null
        val elevation = tseries.firstNotNullOfOrNull { it.properties.solarnoon?.elevation } ?: return null
        return 90.0 - elevation
    }
}