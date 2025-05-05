package no.uio.ifi.in2000.team5.data.frost
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.data.avarages.WeatherData
import no.uio.ifi.in2000.team5.data.avarages.mapFrostResponseToWeatherData
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.*
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries
import no.uio.ifi.in2000.team5.model.location.AddressLocation
import no.uio.ifi.in2000.team5.model.frostV0Response.V0ObservationResponse
import no.uio.ifi.in2000.team5.data.avarages.mapV0ResponseToWeatherData

class FrostRepo(private val dataSource:FrostDataSource = FrostDataSource(), private val geoSource: GeoLocDataSource = GeoLocDataSource()) {
    val locDataSrc = GeoLocDataSource()

    suspend fun getWeatherByAdress(address:String): List<TSeries>? {
        val new:String  = address.lowercase().replace(" ","+")

        val location: AddressLocation? = locDataSrc.getByAddress(new)
        Log.d("FrostRepo","Location retrieved , ${new},${location}")

        if (location != null){
            val res:AddressFrostResponse? =dataSource.fetchByCoords(location.lat,location.lon)
            if (res != null) {
                Log.d("FrostRepo","data retrieved,${res}")
                // Checks that the observation is of quality zero (good).
                return res.data.tseries.map { tSeries ->
                    tSeries.copy(
                        observations = tSeries.observations?.filter {
                            val q = it.body.qualitycode.toIntOrNull()
                            q == 0
                        }
                    )
                }
            }
        }
        return null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMeanTemp(address:String): List<WeatherData>? {
        val clean = address.lowercase().replace(" ","+")
        //geocode -> lat/ lon
        val loc = geoSource.getByAddress(clean) ?: return null
        //find nearest station id
        val stationId = dataSource.findNearestTempStationId(loc.lat.toDouble(), loc.lon.toDouble()) ?: return null
        //fetch v0 observation data
        val v0 = dataSource.getMeanTemp(stationId) ?: return null
        val list = mapV0ResponseToWeatherData(v0)
        Log.d("FrostRepo", "Parsed ${list.size} daily temps, first 5 = ${list.take(5)}")

        Log.d("FrostRepo", "Got V0 series count=${v0.data.size}")
        v0.data.firstOrNull()?.observations?.forEach {
            Log.d("FrostRepo", "  obs: offset=${it.timeOffset}, value=${it.value}")
        }
        return mapV0ResponseToWeatherData(v0)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMeanCloud(loc: String): List<WeatherData>? {
        val response = dataSource.getMeanCloudArea(loc)
        return response?.let { mapFrostResponseToWeatherData(it, "cloud") }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMeanSnow(loc: String): List<WeatherData>? {
        val response = dataSource.getSnowThickness(loc)
        return response?.let { mapFrostResponseToWeatherData(it, "snow") }
    }
}

















