package no.uio.ifi.in2000.team5.data.frost

import android.util.Log
import no.uio.ifi.in2000.team5.data.avarages.WeatherData
import no.uio.ifi.in2000.team5.data.avarages.mapFrostResponseToWeatherData
import no.uio.ifi.in2000.team5.data.avarages.mapV0ResponseToWeatherData
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.frostLocation.AddressFrostResponse
import no.uio.ifi.in2000.team5.model.frostLocation.TSeries
import no.uio.ifi.in2000.team5.model.location.AddressLocation

// Repository class responsible for fetching and processing weather data from Frost API.
class FrostRepo(
    private val dataSource: FrostDataSource = FrostDataSource(),
    private val geoSource: GeoLocDataSource = GeoLocDataSource()
) {
    private val locDataSrc = GeoLocDataSource()

    // Fetches weather data by address.
    suspend fun getWeatherByAddress(address: String): List<TSeries>? {
        val new: String = address.lowercase().replace(" ", "+")

        val location: AddressLocation? = locDataSrc.fetchByAddress(new)
        Log.d("FrostRepo", "Location retrieved , ${new},${location}")

        if (location != null) {
            val res: AddressFrostResponse? = dataSource.fetchByCoords(location.lat, location.lon)
            if (res != null) {
                Log.d("FrostRepo", "data retrieved,${res}")
                // Checks that the observation is of quality zero (good).
                return res.data.tSeries.map { tSeries ->
                    tSeries.copy(
                        observations = tSeries.observations?.filter {
                            val q = it.body.qualityCode.toIntOrNull()
                            q == 0
                        }
                    )
                }
            }
        }
        return null
    }

    // Fetches mean temperature data by address.
    suspend fun getMeanTemp(address: String): List<WeatherData>? {
        val clean = address.lowercase().replace(" ", "+")
        //geocode -> lat/ lon
        val loc = geoSource.fetchByAddress(clean) ?: return null
        //find nearest station id
        val stationId = dataSource.findNearestTempStationId(loc.lat.toDouble(), loc.lon.toDouble())
            ?: return null
        //fetch v0 observation data
        val v0 = dataSource.fetchMeanTemp(stationId) ?: return null
        val list = mapV0ResponseToWeatherData(v0)
        Log.d("FrostRepo", "Parsed ${list.size} daily temps, first 5 = ${list.take(5)}")

        Log.d("FrostRepo", "Got V0 series count=${v0.data.size}")
        v0.data.firstOrNull()?.observations?.forEach {
            Log.d("FrostRepo", "  obs: offset=${it.timeOffset}, value=${it.value}")
        }
        return mapV0ResponseToWeatherData(v0)
    }

    // Fetches mean cloud area data by address.
    suspend fun getMeanCloud(loc: String): List<WeatherData>? {
        val response = dataSource.fetchMeanCloudArea(loc)
        return response?.let { mapFrostResponseToWeatherData(it, "cloud") }
    }

    // Fetches mean snow thickness data by address.
    suspend fun getMeanSnow(loc: String): List<WeatherData>? {
        val response = dataSource.fetchSnowThickness(loc)
        return response?.let { mapFrostResponseToWeatherData(it, "snow") }
    }
}

















