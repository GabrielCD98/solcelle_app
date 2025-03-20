package no.uio.ifi.in2000.team5.data.frost
import android.util.Log
import no.uio.ifi.in2000.team5.model.*
class FrostRepo(private val dataSource:FrostDataSource) {
/*

    suspend fun getSampleData(): FrostResponse? {
        return dataSource.fetchTemperatureData()
    }
*/

suspend fun getExampleData(loc:String): List<TSeries>? {
    val data: FrostResponse?= dataSource.fetchTemperatureData(loc)
    //Log.d("datarepo","Getting stuff from api")
    return data?.data?.tseries
    }
}