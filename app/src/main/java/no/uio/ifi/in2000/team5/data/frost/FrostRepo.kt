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

class FrostRepo(private val dataSource:FrostDataSource) {
    val locDataSrc = GeoLocDataSource()
    suspend fun getGeoLoc(address:String): AddressLocation? {
        return locDataSrc.getByAddress(address.lowercase().replace(" ","+"))

    }
    suspend fun getWeatherByAdress(lat:String,lon:String): List<no.uio.ifi.in2000.team5.model.FrostLocation.TSeries>? {

           val res:AddressFrostResponse? =dataSource.fetchByCoords(lat,lon)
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

        return null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getMeanTemp(loc:String): List<WeatherData>? {
        //val new:String  = loc.lowercase().replace(" ","+")

        val response = dataSource.getMeanAirTemp(loc)
        return response?.let { mapFrostResponseToWeatherData(it, "temp") }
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















