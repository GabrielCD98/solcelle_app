package no.uio.ifi.in2000.team5.data.frost
import android.util.Log
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.*
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries
import no.uio.ifi.in2000.team5.model.location.AddressLocation

class FrostRepo(private val dataSource:FrostDataSource) {
    val locDataSrc = GeoLocDataSource()

    suspend fun getWeatherByAdress(address:String): List<no.uio.ifi.in2000.team5.model.FrostLocation.TSeries>? {
        val new:String  = address.lowercase().replace(" ","+")
        val location: AddressLocation? = locDataSrc.getByAddress(new)
        Log.d("FrostRepo","Location retrieved , ${new},${location}")

        if (location != null){
           val res:AddressFrostResponse? =dataSource.fetchByCoords(location.lat,location.lon)
            if (res != null) {
                Log.d("FrostRepo","data retrieved,${res}")

                return res.data.tseries
            }
        }
        return null
    }

    suspend fun getMeanTemp(loc:String): List<TSeries>? {
        return dataSource.getMeanAirTemp(loc)?.data?.tseries
    }

    suspend fun getMeanCloud(loc: String): List<TSeries>? {
        return dataSource.getMeanCloudArea(loc)?.data?.tseries
    }

    suspend fun getMeanSnow(loc: String): List<TSeries>? {
        return dataSource.getSnowThickness(loc)?.data?.tseries
    }
}















